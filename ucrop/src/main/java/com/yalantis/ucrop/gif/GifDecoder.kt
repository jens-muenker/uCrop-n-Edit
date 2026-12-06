package com.yalantis.ucrop.gif

import java.io.IOException

/**
 * Reads a GIF frame by frame.
 *
 * Android decodes only the first frame of a GIF, so animations need an own decoder. Frames are composed
 * one at a time to keep the memory use independent of the length of the animation.
 *
 * @property data the complete file
 * @param maxPixels largest canvas that is accepted, protects against files claiming a huge size
 * @throws IOException if the header is not a GIF or the canvas is too large
 */
internal class GifDecoder(
    private val data: ByteArray,
    maxPixels: Int = DEFAULT_MAX_PIXELS,
) {
    /** Width of the canvas. */
    val width: Int

    /** Height of the canvas. */
    val height: Int

    /** Number of repetitions (0 for endless), `null` if the file has no loop information. */
    var loopCount: Int? = null
        private set

    private var position = 0
    private val globalColors: IntArray?
    private val canvas: IntArray
    private var control = GraphicControl()
    private var finished = false

    init {
        if (!isGif(data)) throw IOException("Not a GIF file")
        position = SIGNATURE_LENGTH
        width = readShort()
        height = readShort()
        if (width <= 0 || height <= 0) throw IOException("Unsupported GIF size ${width}x$height")
        if (width.toLong() * height > maxPixels) throw GifTooLargeException("GIF canvas ${width}x$height exceeds $maxPixels pixels")
        val packed = readByte()
        position += 2 // background color index and aspect ratio are not needed
        globalColors = if (packed and COLOR_TABLE_FLAG != 0) readColorTable(packed) else null
        canvas = IntArray(width * height)
    }

    /**
     * Decodes the next frame.
     *
     * @return the composed canvas, or `null` after the last frame
     * @throws IOException if the file is damaged
     */
    fun nextFrame(): GifFrame? {
        while (!finished) {
            // Some files lack the trailer; the end of the data is accepted instead.
            if (position >= data.size) break
            when (readByte()) {
                GifFormat.EXTENSION -> readExtension()
                GifFormat.IMAGE -> return readImage()
                GifFormat.TRAILER -> break
                else -> throw IOException("Unknown GIF block at offset ${position - 1}")
            }
        }
        finished = true
        return null
    }

    /** Takes over delay, transparency, disposal and loop count; other extensions do not affect the picture. */
    private fun readExtension() {
        when (readByte()) {
            GifFormat.GRAPHIC_CONTROL -> {
                val block = readSubBlocks()
                if (block.size < CONTROL_LENGTH) return
                val packed = block[0].toInt() and BYTE_MASK
                control =
                    GraphicControl(
                        disposal = (packed shr 2) and DISPOSAL_MASK,
                        delay = littleEndian(block, 1),
                        transparentIndex = if (packed and 1 != 0) block[3].toInt() and BYTE_MASK else null,
                    )
            }
            GifFormat.APPLICATION -> {
                val block = readSubBlocks()
                val name = GifFormat.LOOP_APPLICATION
                if (block.size >= name.length + LOOP_LENGTH && String(block, 0, name.length, Charsets.US_ASCII) == name) {
                    loopCount = littleEndian(block, name.length + 1)
                }
            }
            else -> readSubBlocks()
        }
    }

    /** Reads an image block, composes it onto the canvas and prepares the canvas for the next frame. */
    private fun readImage(): GifFrame {
        val left = readShort()
        val top = readShort()
        val frameWidth = readShort()
        val frameHeight = readShort()
        val packed = readByte()
        val colors =
            (if (packed and COLOR_TABLE_FLAG != 0) readColorTable(packed) else globalColors)
                ?: throw IOException("GIF frame without color table")
        if (frameWidth.toLong() * frameHeight > width.toLong() * height * MAX_FRAME_OVERSIZE) {
            throw IOException("GIF frame ${frameWidth}x$frameHeight is much larger than the canvas")
        }
        val minCodeSize = readByte()
        val indices = LzwDecoder.decode(readSubBlocks(), minCodeSize, frameWidth * frameHeight)

        val current = control
        control = GraphicControl()
        val backup = if (current.disposal == GifFormat.DISPOSE_PREVIOUS) canvas.copyOf() else null
        draw(indices, colors, current.transparentIndex, left, top, frameWidth, frameHeight, packed and INTERLACE_FLAG != 0)
        val frame = GifFrame(canvas.copyOf(), width, height, current.delay)
        when {
            backup != null -> backup.copyInto(canvas)
            current.disposal == GifFormat.DISPOSE_BACKGROUND -> clear(left, top, frameWidth, frameHeight)
        }
        return frame
    }

    /** Draws the indices of a frame; transparent pixels keep what is below, so partial updates work. */
    private fun draw(
        indices: ByteArray,
        colors: IntArray,
        transparentIndex: Int?,
        left: Int,
        top: Int,
        frameWidth: Int,
        frameHeight: Int,
        interlaced: Boolean,
    ) {
        val rows = if (interlaced) interlacedRows(frameHeight) else null
        for (line in 0 until frameHeight) {
            val y = top + (rows?.get(line) ?: line)
            if (y >= height) continue
            for (x in 0 until minOf(frameWidth, width - left)) {
                val index = indices[line * frameWidth + x].toInt() and BYTE_MASK
                if (index != transparentIndex && index < colors.size) canvas[y * width + left + x] = colors[index]
            }
        }
    }

    /** Maps the order of the lines in the file to the rows of an interlaced frame. */
    private fun interlacedRows(frameHeight: Int): IntArray {
        val rows = IntArray(frameHeight)
        var line = 0
        for ((start, step) in INTERLACE_PASSES) {
            var row = start
            while (row < frameHeight) {
                rows[line++] = row
                row += step
            }
        }
        return rows
    }

    /** Makes the area of a frame transparent again, limited to the canvas. */
    private fun clear(
        left: Int,
        top: Int,
        frameWidth: Int,
        frameHeight: Int,
    ) {
        if (left >= width) return
        for (y in top until minOf(top + frameHeight, height)) {
            canvas.fill(0, y * width + left, y * width + minOf(left + frameWidth, width))
        }
    }

    /** Reads a color table whose size is encoded in the flags, as opaque ARGB values. */
    private fun readColorTable(packed: Int): IntArray {
        val size = 2 shl (packed and COLOR_SIZE_MASK)
        return IntArray(size) {
            val red = readByte()
            val green = readByte()
            val blue = readByte()
            OPAQUE or (red shl 16) or (green shl 8) or blue
        }
    }

    /** Reads a chain of data sub-blocks up to the terminator and joins their payload. */
    private fun readSubBlocks(): ByteArray {
        var result = ByteArray(0)
        var length = 0
        while (true) {
            val size = readByte()
            if (size == 0) break
            if (position + size > data.size) throw IOException("Truncated GIF data")
            if (length + size > result.size) result = result.copyOf(maxOf(result.size * 2, length + size))
            data.copyInto(result, length, position, position + size)
            position += size
            length += size
        }
        return result.copyOf(length)
    }

    /** Reads one unsigned byte and reports a truncated file as an error. */
    private fun readByte(): Int {
        if (position >= data.size) throw IOException("Truncated GIF data")
        return data[position++].toInt() and BYTE_MASK
    }

    /** Reads two bytes in the little endian order of the format. */
    private fun readShort(): Int = readByte() or (readByte() shl 8)

    /** Reads a little endian number from within a sub-block. */
    private fun littleEndian(
        block: ByteArray,
        offset: Int,
    ): Int = (block[offset].toInt() and BYTE_MASK) or ((block[offset + 1].toInt() and BYTE_MASK) shl 8)

    /**
     * Settings of the graphic control extension that apply to the following frame only.
     *
     * @property disposal what happens to the frame before the next one is drawn
     * @property delay visible time in hundredths of a second
     * @property transparentIndex color index that is not drawn
     */
    private data class GraphicControl(
        val disposal: Int = 0,
        val delay: Int = 0,
        val transparentIndex: Int? = null,
    )

    companion object {
        /** Default canvas limit: 16 megapixels take 64 MB per frame. */
        const val DEFAULT_MAX_PIXELS: Int = 4096 * 4096

        private const val SIGNATURE_LENGTH = 6
        private const val BYTE_MASK = 0xFF
        private const val COLOR_TABLE_FLAG = 0x80
        private const val INTERLACE_FLAG = 0x40
        private const val COLOR_SIZE_MASK = 0x07
        private const val DISPOSAL_MASK = 0x07
        private const val CONTROL_LENGTH = 4
        private const val LOOP_LENGTH = 3
        private const val MAX_FRAME_OVERSIZE = 4
        private const val OPAQUE = 0xFF shl 24

        /** Start row and step of the four passes of interlaced images. */
        private val INTERLACE_PASSES = listOf(0 to 8, 4 to 8, 2 to 4, 1 to 2)

        /**
         * Checks the signature.
         *
         * @param data start of a file
         * @return `true` for GIF87a and GIF89a
         */
        fun isGif(data: ByteArray): Boolean {
            if (data.size < SIGNATURE_LENGTH) return false
            val signature = String(data, 0, SIGNATURE_LENGTH, Charsets.US_ASCII)
            return signature == "GIF87a" || signature == "GIF89a"
        }
    }
}
