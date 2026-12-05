package com.yalantis.ucrop.util

import android.content.Context
import android.net.Uri
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException

/**
 * File helpers.
 */
internal object FileUtils {
    /**
     * Copies one file into another. If both Uris are equal nothing happens, because copying a file onto
     * itself would empty both.
     *
     * @param context context for the ContentResolver
     * @param uriFrom source
     * @param uriTo destination
     * @throws IOException if reading or writing fails
     * @throws IllegalArgumentException if source or destination is not a file (only files are supported)
     */
    @Throws(IOException::class)
    fun copyFile(
        context: Context,
        uriFrom: Uri,
        uriTo: Uri,
    ) {
        if (uriFrom == uriTo) return
        context.contentResolver.openInputStream(uriFrom).use { input ->
            context.contentResolver.openOutputStream(uriTo).use { output ->
                require(input is FileInputStream && output is FileOutputStream) {
                    "The input or output URI don't represent a file. uCrop requires then to represent files in order to work properly."
                }
                input.channel.transferTo(0, input.channel.size(), output.channel)
            }
        }
    }
}
