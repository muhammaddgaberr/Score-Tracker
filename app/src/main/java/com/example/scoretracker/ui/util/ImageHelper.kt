package com.example.scoretracker.ui.util

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Copies a picked gallery URI into the app's internal storage so the image
 * persists even if the user removes the original from the gallery.
 *
 * Returns the absolute path string of the saved file, or null on failure.
 */
object ImageHelper {

    private const val DIR = "player_photos"

    fun saveToInternal(context: Context, sourceUri: Uri): String? {
        return try {
            val ext = getExtension(context, sourceUri) ?: "jpg"
            val fileName = "${UUID.randomUUID()}.$ext"
            val dir = File(context.filesDir, DIR).also { it.mkdirs() }
            val dest = File(dir, fileName)

            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            }
            dest.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun deleteFromInternal(path: String?) {
        path ?: return
        try { File(path).delete() } catch (_: Exception) {}
    }

    private fun getExtension(context: Context, uri: Uri): String? {
        val mime = context.contentResolver.getType(uri) ?: return null
        return MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)
    }
}
