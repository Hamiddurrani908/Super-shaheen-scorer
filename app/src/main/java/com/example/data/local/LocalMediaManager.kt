package com.example.data.local

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class LocalMediaManager(private val context: Context) {

    private val mediaDir: File
        get() = File(context.filesDir, "media").apply { if (!exists()) mkdirs() }

    suspend fun savePickedImage(uri: Uri, prefix: String): String? = withContext(Dispatchers.IO) {
        try {
            val fileName = "${prefix}_${UUID.randomUUID()}.jpg"
            val destFile = File(mediaDir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            if (destFile.exists() && destFile.length() > 0) destFile.absolutePath else null
        } catch (_: Exception) {
            null
        }
    }

    fun saveBytes(bytes: ByteArray, fileNameHint: String): String? {
        return try {
            val destFile = File(mediaDir, fileNameHint)
            FileOutputStream(destFile).use { it.write(bytes) }
            destFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }
}
