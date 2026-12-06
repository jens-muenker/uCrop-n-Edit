package com.yalantis.ucrop.crop

import com.yalantis.ucrop.geometry.FRect

/**
 * Calculates the guide lines of the crop grid.
 */
internal object GridLines {
    /**
     * Returns the lines as a coordinate array `[x0, y0, x1, y1, ...]`: horizontal lines first, then vertical ones.
     *
     * @param rect crop frame
     * @param rows number of horizontal lines
     * @param columns number of vertical lines
     * @return coordinates, `rows * 4 + columns * 4` values
     */
    fun compute(
        rect: FRect,
        rows: Int,
        columns: Int,
    ): FloatArray {
        val points = FloatArray(rows * 4 + columns * 4)
        var index = 0
        for (i in 0 until rows) {
            val y = rect.height * ((i + 1f) / (rows + 1f)) + rect.top
            points[index++] = rect.left
            points[index++] = y
            points[index++] = rect.right
            points[index++] = y
        }
        for (i in 0 until columns) {
            val x = rect.width * ((i + 1f) / (columns + 1f)) + rect.left
            points[index++] = x
            points[index++] = rect.top
            points[index++] = x
            points[index++] = rect.bottom
        }
        return points
    }
}
