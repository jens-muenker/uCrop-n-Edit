package com.yalantis.ucrop.gif

import java.io.ByteArrayOutputStream
import java.io.OutputStream

/**
 * Compresses color indices with the LZW variant of GIF.
 */
internal object LzwEncoder {
    /**
     * Compresses one image and writes it as a chain of sub-blocks, preceded by the minimum code size.
     *
     * @param indices one color index per pixel, not empty
     * @param minCodeSize number of bits of the largest index, at least 2
     * @param output destination
     */
    fun encode(
        indices: ByteArray,
        minCodeSize: Int,
        output: OutputStream,
    ) {
        val clearCode = 1 shl minCodeSize
        val endCode = clearCode + 1
        val writer = BitWriter()
        // Key: code of the known string and the following index.
        val table = HashMap<Int, Int>()
        var codeSize = minCodeSize + 1
        var nextCode = endCode + 1

        writer.write(clearCode, codeSize)
        var current = indices[0].toInt() and 0xFF
        for (i in 1 until indices.size) {
            val index = indices[i].toInt() and 0xFF
            val key = (current shl Byte.SIZE_BITS) or index
            val known = table[key]
            if (known != null) {
                current = known
                continue
            }
            writer.write(current, codeSize)
            if (nextCode < GifFormat.MAX_CODES) {
                table[key] = nextCode
                if (nextCode == (1 shl codeSize) && codeSize < GifFormat.MAX_CODE_BITS) codeSize++
                nextCode++
            } else {
                writer.write(clearCode, codeSize)
                table.clear()
                codeSize = minCodeSize + 1
                nextCode = endCode + 1
            }
            current = index
        }
        writer.write(current, codeSize)
        // The decoder adds one more entry after the last string and may widen its codes before the end code.
        if (nextCode == (1 shl codeSize) && codeSize < GifFormat.MAX_CODE_BITS) codeSize++
        writer.write(endCode, codeSize)

        output.write(minCodeSize)
        val data = writer.finish()
        var offset = 0
        while (offset < data.size) {
            val size = minOf(GifFormat.MAX_SUB_BLOCK, data.size - offset)
            output.write(size)
            output.write(data, offset, size)
            offset += size
        }
        output.write(0)
    }

    /** Collects codes of varying length, least significant bit first. */
    private class BitWriter {
        private val bytes = ByteArrayOutputStream()
        private var buffer = 0
        private var bits = 0

        /**
         * Appends a code.
         *
         * @param code the value
         * @param size length in bits
         */
        fun write(
            code: Int,
            size: Int,
        ) {
            buffer = buffer or (code shl bits)
            bits += size
            while (bits >= Byte.SIZE_BITS) {
                bytes.write(buffer)
                buffer = buffer ushr Byte.SIZE_BITS
                bits -= Byte.SIZE_BITS
            }
        }

        /** Pads the last byte and returns everything written. */
        fun finish(): ByteArray {
            if (bits > 0) bytes.write(buffer)
            return bytes.toByteArray()
        }
    }
}
