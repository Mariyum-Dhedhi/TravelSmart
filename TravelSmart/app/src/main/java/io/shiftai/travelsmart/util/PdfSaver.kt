package io.shiftai.travelsmart.util

import android.content.ContentValues
import android.content.Context
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream

/**
 * Saves a PDF where the user can find it.
 * Android 10+ does not allow writing straight into the public Downloads folder, so it goes through
 * MediaStore there; older versions use the app's own documents folder, which needs no permission.
 */
object PdfSaver {

    /** Returns where the file was saved, or null if saving failed. */
    fun save(context: Context, document: PdfDocument, fileName: String): String? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            val written = uri != null && resolver.openOutputStream(uri)?.use { document.writeTo(it); true } == true
            if (written) "Downloads/$fileName" else null
        } else {
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
            val file = File(dir, fileName)
            FileOutputStream(file).use { document.writeTo(it) }
            file.absolutePath
        }
    } catch (e: Exception) {
        null
    }
}
