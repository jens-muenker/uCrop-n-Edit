package com.yalantis.ucrop.gif

/**
 * Frame reduced to a color table.
 *
 * @property colors opaque colors as `0xRRGGBB`
 * @property indices one entry of the table per pixel
 * @property transparentIndex entry that stands for transparent pixels, `null` if there are none
 */
internal class IndexedImage(
    val colors: IntArray,
    val indices: ByteArray,
    val transparentIndex: Int?,
)

/**
 * How the colors of a frame are reduced.
 *
 * @property maxColors largest size of the color table, from 2 to 256, transparency included
 * @property alphaThreshold pixels with less alpha (0 to 255) become transparent
 * @property dithering spreads the error of reduced colors to neighbors, which smooths gradients
 */
internal data class QuantizerSettings(
    val maxColors: Int = GifFormat.MAX_COLORS,
    val alphaThreshold: Int = DEFAULT_ALPHA_THRESHOLD,
    val dithering: Boolean = false,
) {
    companion object {
        /** Half transparent pixels are the dividing line by default. */
        const val DEFAULT_ALPHA_THRESHOLD: Int = 128
    }
}

/**
 * Reduces a frame to the at most 256 colors a GIF frame can hold.
 *
 * Frames with few colors stay exact. Others (after rotating, scaling or filtering) are reduced with the
 * median cut method, which gives frequent color ranges more entries of the table.
 */
internal object ColorQuantizer {
    private const val RGB_MASK = 0xFFFFFF
    private const val CHANNEL_MASK = 0xFF
    private val CHANNEL_SHIFTS = intArrayOf(16, 8, 0)

    /** Bits dropped per channel before counting, which bounds the number of distinct colors to 32768. */
    private const val REDUCTION = 3

    /** Weights of Floyd-Steinberg dithering, in sixteenths: right, below left, below, below right. */
    private const val WEIGHT_RIGHT = 7
    private const val WEIGHT_BELOW_LEFT = 3
    private const val WEIGHT_BELOW = 5
    private const val WEIGHT_BELOW_RIGHT = 1
    private const val WEIGHT_SUM = 16

    /**
     * Quantizes one frame.
     *
     * @param pixels non-premultiplied ARGB values, row by row
     * @param width width of the frame
     * @param settings number of colors, transparency and dithering
     * @return table and indices
     */
    fun quantize(
        pixels: IntArray,
        width: Int,
        settings: QuantizerSettings = QuantizerSettings(),
    ): IndexedImage {
        val opaque = BooleanArray(pixels.size) { (pixels[it] ushr 24) >= settings.alphaThreshold }
        val transparent = opaque.any { !it }
        val available = (settings.maxColors - if (transparent) 1 else 0).coerceAtLeast(1)
        val exact = LinkedHashMap<Int, Int>()
        for (i in pixels.indices) {
            if (!opaque[i]) continue
            exact.getOrPut(pixels[i] and RGB_MASK) { exact.size }
            if (exact.size > available) break
        }
        val reduced = exact.size > available
        val colors: IntArray
        val lookup: (Int) -> Int
        if (reduced) {
            val boxes = medianCut(histogram(pixels, opaque), available)
            colors = IntArray(boxes.size) { average(boxes[it]) }
            val indexOfReduced = HashMap<Int, Int>()
            boxes.forEachIndexed { index, box -> box.forEach { indexOfReduced[it.key] = index } }
            lookup = { indexOfReduced.getValue(reduce(it)) }
        } else {
            colors = exact.keys.toIntArray()
            lookup = { exact.getValue(it) }
        }
        val transparentIndex = if (transparent) colors.size else null
        val indices =
            if (reduced && settings.dithering) {
                dither(pixels, opaque, width, colors)
            } else {
                ByteArray(pixels.size) { (if (opaque[it]) lookup(pixels[it] and RGB_MASK) else colors.size).toByte() }
            }
        return IndexedImage(colors, indices, transparentIndex)
    }

    /** Floyd-Steinberg: every pixel passes the difference to its table color on to pixels not yet visited. */
    private fun dither(
        pixels: IntArray,
        opaque: BooleanArray,
        width: Int,
        colors: IntArray,
    ): ByteArray {
        val indices = ByteArray(pixels.size)
        val nearest = HashMap<Int, Int>()
        val channels = CHANNEL_SHIFTS.size
        // One column of padding on each side saves the checks at the edges.
        var current = IntArray((width + 2) * channels)
        var next = IntArray(current.size)
        val wanted = IntArray(channels)
        for (i in pixels.indices) {
            val x = i % width
            if (x == 0 && i > 0) {
                current = next.also { next = current }
                next.fill(0)
            }
            if (!opaque[i]) {
                indices[i] = colors.size.toByte()
                continue
            }
            val at = (x + 1) * channels
            for (c in 0 until channels) {
                wanted[c] = (((pixels[i] shr CHANNEL_SHIFTS[c]) and CHANNEL_MASK) + current[at + c] / WEIGHT_SUM).coerceIn(0, CHANNEL_MASK)
            }
            val rgb = (wanted[0] shl 16) or (wanted[1] shl 8) or wanted[2]
            val index = nearest.getOrPut(reduce(rgb)) { closest(colors, wanted) }
            indices[i] = index.toByte()
            for (c in 0 until channels) {
                val error = wanted[c] - ((colors[index] shr CHANNEL_SHIFTS[c]) and CHANNEL_MASK)
                current[at + channels + c] += error * WEIGHT_RIGHT
                next[at - channels + c] += error * WEIGHT_BELOW_LEFT
                next[at + c] += error * WEIGHT_BELOW
                next[at + channels + c] += error * WEIGHT_BELOW_RIGHT
            }
        }
        return indices
    }

    /** Index of the table color with the smallest squared distance. */
    private fun closest(
        colors: IntArray,
        wanted: IntArray,
    ): Int =
        colors.indices.minBy { index ->
            wanted.indices.sumOf { c ->
                val difference = wanted[c] - ((colors[index] shr CHANNEL_SHIFTS[c]) and CHANNEL_MASK)
                difference * difference
            }
        }

/** Merges similar colors by dropping the lowest bits of each channel. */
    private fun reduce(rgb: Int): Int = CHANNEL_SHIFTS.fold(0) { result, shift -> (result shl 5) or (((rgb shr shift) and CHANNEL_MASK) shr REDUCTION) }

    /** Counts the pixels per reduced color and keeps their exact sums for the averages. */
    private fun histogram(
        pixels: IntArray,
        opaque: BooleanArray,
    ): List<Bucket> {
        val buckets = HashMap<Int, Bucket>()
        for (i in pixels.indices) {
            if (!opaque[i]) continue
            val rgb = pixels[i] and RGB_MASK
            val key = reduce(rgb)
            buckets.getOrPut(key) { Bucket(key) }.add(rgb)
        }
        return buckets.values.toList()
    }

    /** Splits the box with the widest, most used color range until [count] boxes exist or none can be split. */
    private fun medianCut(
        buckets: List<Bucket>,
        count: Int,
    ): List<List<Bucket>> {
        val boxes = mutableListOf(Box(buckets))
        while (boxes.size < count) {
            val box = boxes.filter { it.buckets.size > 1 }.maxByOrNull { it.priority } ?: break
            boxes.remove(box)
            val sorted = box.buckets.sortedBy { it.channel(box.widestChannel) }
            var seen = 0L
            var split = 0
            while (split < sorted.size - 1 && seen < box.weight / 2) seen += sorted[split++].count
            split = split.coerceAtLeast(1)
            boxes.add(Box(sorted.subList(0, split)))
            boxes.add(Box(sorted.subList(split, sorted.size)))
        }
        return boxes.map { it.buckets }
    }

    /** Weighted mean color of a box, which represents all its pixels. */
    private fun average(buckets: List<Bucket>): Int {
        val weight = buckets.sumOf { it.count.toLong() }
        return CHANNEL_SHIFTS.indices.fold(0) { result, channel ->
            (result shl Byte.SIZE_BITS) or (buckets.sumOf { it.sums[channel] } / weight).toInt()
        }
    }

    /**
     * Pixels that share a reduced color.
     *
     * @property key the reduced color
     */
    private class Bucket(
        val key: Int,
    ) {
        /** Number of pixels. */
        var count: Int = 0

        /** Sum of red, green and blue. */
        val sums: LongArray = LongArray(CHANNEL_SHIFTS.size)

        /**
         * Counts a pixel.
         *
         * @param rgb its color
         */
        fun add(rgb: Int) {
            count++
            CHANNEL_SHIFTS.forEachIndexed { channel, shift -> sums[channel] += ((rgb shr shift) and CHANNEL_MASK).toLong() }
        }

        /**
         * Mean value of a channel.
         *
         * @param channel 0 for red, 1 for green, 2 for blue
         */
        fun channel(channel: Int): Long = sums[channel] / count
    }

    /**
     * Region of the color space during median cut.
     *
     * @property buckets the colors inside
     */
    private class Box(
        val buckets: List<Bucket>,
    ) {
        /** Number of pixels in the box. */
        val weight: Long = buckets.sumOf { it.count.toLong() }

        private val ranges = LongArray(CHANNEL_SHIFTS.size) { channel -> buckets.maxOf { it.channel(channel) } - buckets.minOf { it.channel(channel) } }

        /** Channel with the largest spread. */
        val widestChannel: Int = ranges.indices.maxByOrNull { ranges[it] } ?: 0

        /** Boxes with many pixels and a wide spread are split first. */
        val priority: Long = weight * (ranges[widestChannel] + 1)
    }
}
