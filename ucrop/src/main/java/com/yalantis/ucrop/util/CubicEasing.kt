package com.yalantis.ucrop.util

/**
 * Cubic easing curves for animations (after Robert Penner).
 *
 * All functions return the value at time [time] of an animation from `start` to `start + end` over
 * `duration` milliseconds.
 */
internal object CubicEasing {
    /**
     * Starts fast and decelerates.
     *
     * @param time elapsed time
     * @param start start value
     * @param end change of the value over the whole duration
     * @param duration total duration
     */
    fun easeOut(
        time: Float,
        start: Float,
        end: Float,
        duration: Float,
    ): Float {
        val t = time / duration - 1f
        return end * (t * t * t + 1f) + start
    }

    /**
     * Starts slowly and accelerates.
     *
     * @param time elapsed time
     * @param start start value
     * @param end change of the value over the whole duration
     * @param duration total duration
     */
    fun easeIn(
        time: Float,
        start: Float,
        end: Float,
        duration: Float,
    ): Float {
        val t = time / duration
        return end * t * t * t + start
    }

    /**
     * Accelerates in the first half and decelerates in the second.
     *
     * @param time elapsed time
     * @param start start value
     * @param end change of the value over the whole duration
     * @param duration total duration
     */
    fun easeInOut(
        time: Float,
        start: Float,
        end: Float,
        duration: Float,
    ): Float {
        var t = time / (duration / 2f)
        if (t < 1f) return end / 2f * t * t * t + start
        t -= 2f
        return end / 2f * (t * t * t + 2f) + start
    }
}
