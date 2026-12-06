package com.yalantis.ucrop.gif

import java.io.IOException

/**
 * A GIF exceeds a limit that protects the memory of the app. Kept apart from other errors because the
 * caller may choose to save a still image instead.
 *
 * @param message which limit was exceeded
 */
internal class GifTooLargeException(
    message: String,
) : IOException(message)
