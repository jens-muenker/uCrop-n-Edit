package com.yalantis.ucrop.gif

import java.io.IOException

/**
 * Decompresses the LZW variant of GIF into color indices.
 */
internal object LzwDecoder {
    private const val NO_CODE = -1
    private const val MIN_CODE_SIZE = 1
    private const val MAX_MIN_CODE_SIZE = 8

    /**
     * Decompresses one image.
     *
     * Data that ends early leaves the remaining indices at 0, as browsers do with slightly damaged files.
     *
     * @param data payload of the image sub-blocks
     * @param minCodeSize minimum code size stored in front of the data
     * @param pixelCount number of expected indices
     * @return one color index per pixel
     * @throws IOException if a code cannot occur at its position
     */
    fun decode(
        data: ByteArray,
        minCodeSize: Int,
        pixelCount: Int,
    ): ByteArray {
        if (minCodeSize !in MIN_CODE_SIZE..MAX_MIN_CODE_SIZE) throw IOException("Invalid LZW code size $minCodeSize")
        val clearCode = 1 shl minCodeSize
        val endCode = clearCode + 1
        val output = ByteArray(pixelCount)
        val prefix = IntArray(GifFormat.MAX_CODES)
        val suffix = ByteArray(GifFormat.MAX_CODES) { if (it < clearCode) it.toByte() else 0 }
        // The characters of a code are collected back to front.
        val stack = ByteArray(GifFormat.MAX_CODES + 1)
        val reader = BitReader(data)

        var codeSize = minCodeSize + 1
        var nextCode = endCode + 1
        var previous = NO_CODE
        var first: Byte = 0
        var written = 0
        while (written < pixelCount) {
            val code = reader.read(codeSize) ?: break
            if (code == endCode) break
            if (code == clearCode) {
                codeSize = minCodeSize + 1
                nextCode = endCode + 1
                previous = NO_CODE
                continue
            }
            if (code > nextCode || (code == nextCode && previous == NO_CODE)) throw IOException("Invalid LZW code $code")

            var depth = 0
            var current = code
            if (code == nextCode) {
                // The code is defined by this very step: previous string plus its own first character.
                stack[depth++] = first
                current = previous
            }
            while (current > endCode) {
                stack[depth++] = suffix[current]
                current = prefix[current]
            }
            first = suffix[current]
            stack[depth++] = first
            while (depth > 0 && written < pixelCount) output[written++] = stack[--depth]

            if (previous != NO_CODE && nextCode < GifFormat.MAX_CODES) {
                prefix[nextCode] = previous
                suffix[nextCode] = first
                nextCode++
                if (nextCode == (1 shl codeSize) && codeSize < GifFormat.MAX_CODE_BITS) codeSize++
            }
            previous = code
        }
        return output
    }

    /**
     * Reads codes of varying length, least significant bit first.
     *
     * @property data the compressed bytes
     */
    private class BitReader(
        private val data: ByteArray,
    ) {
        private var position = 0
        private var buffer = 0
        private var bits = 0

        /**
         * Reads the next code.
         *
         * @param size length in bits
         * @return the code, or `null` if the data is exhausted
         */
        fun read(size: Int): Int? {
            while (bits < size) {
                if (position >= data.size) return null
                buffer = buffer or ((data[position++].toInt() and 0xFF) shl bits)
                bits += Byte.SIZE_BITS
            }
            val code = buffer and ((1 shl size) - 1)
            buffer = buffer ushr size
            bits -= size
            return code
        }
    }
}
