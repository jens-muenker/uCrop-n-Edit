package com.yalantis.ucrop.ui

import androidx.compose.ui.graphics.Matrix
import com.yalantis.ucrop.geometry.Transform2D

/**
 * Converts the transformation into a Compose matrix (4x4, column-major).
 */
internal fun Transform2D.toComposeMatrix(): Matrix =
    Matrix(
        floatArrayOf(
            a, b, 0f, 0f,
            c, d, 0f, 0f,
            0f, 0f, 1f, 0f,
            tx, ty, 0f, 1f,
        ),
    )
