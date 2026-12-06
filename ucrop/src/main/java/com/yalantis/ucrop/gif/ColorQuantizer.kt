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
 * Reduces a frame to the at most 256 colors a GIF frame can hold.
 *
 * Frames with few colors stay exact. Others (after rotating, scaling or filtering) are reduced with the
 * median cut method, which gives frequent color ranges more entries of the table.
 */
internal object ColorQuantizer {
    private const val ALPHA_THRESHOLD = 128
    private const val RGB_MASK = 0xFFFFFF
    private const val CHANNEL_MASK = 0xFF
    private val CHANNEL_SHIFTS = intArrayOf(16, 8, 0)

    /** Bits dropped per channel before counting, which bounds the number of distinct colors to 32768. */
    private const val REDUCTION = 3

    /**
     * Quantizes one frame.
     *
     * @param pixels non-premultiplied ARGB values; pixels less than half opaque become transparent
     * @return table and indices
     */
    fun quantize(pixels: IntArray): IndexedImage {
        val transparent = pixels.any { !isOpaque(it) }
        val available = GifFormat.MAX_COLORS - if (transparent) 1 else 0
        val exact = LinkedHashMap<Int, Int>()
        for (pixel in pixels) {
            if (!isOpaque(pixel)) continue
            exact.getOrPut(pixel and RGB_MASK) { exact.size }
            if (exact.size > available) break
        }
        val colors: IntArray
        val lookup: (Int) -> Int
        if (exact.size <= available) {
            colors = exact.keys.toIntArray()
            lookup = { exact.getValue(it) }
        } else {
            val boxes = medianCut(histogram(pixels), available)
            colors = IntArray(boxes.size) { average(boxes[it]) }
            val indexOfReduced = HashMap<Int, Int>()
            boxes.forEachIndexed { index, box -> box.forEach { indexOfReduced[it.key] = index } }
            lookup = { indexOfReduced.getValue(reduce(it)) }
        }
        val transparentIndex = if (transparent) colors.size else null
        val indices = ByteArray(pixels.size) { (if (isOpaque(pixels[it])) lookup(pixels[it] and RGB_MASK) else colors.size).toByte() }
        return IndexedImage(colors, indices, transparentIndex)
    }

    /** GIF knows no partial transparency, so half opaque is the dividing line. */
    private fun isOpaque(pixel: Int): Boolean = (pixel ushr 24) >= ALPHA_THRESHOLD

    /** Merges similar colors by dropping the lowest bits of each channel. */
    private fun reduce(rgb: Int): Int = CHANNEL_SHIFTS.fold(0) { result, shift -> (result shl 5) or (((rgb shr shift) and CHANNEL_MASK) shr REDUCTION) }

    /** Counts the pixels per reduced color and keeps their exact sums for the averages. */
    private fun histogram(pixels: IntArray): List<Bucket> {
        val buckets = HashMap<Int, Bucket>()
        for (pixel in pixels) {
            if (!isOpaque(pixel)) continue
            val rgb = pixel and RGB_MASK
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
