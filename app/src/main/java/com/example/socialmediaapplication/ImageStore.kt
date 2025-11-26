package com.example.socialmediaapplication

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import java.io.File
import java.io.IOException

//antisipasi error path
object ImageStore {

    @Throws(IOException::class)
    fun copyToAppFiles(context: Context, src: Uri): String {
        val cr: ContentResolver = context.contentResolver
        val dst = File(
            context.filesDir,
            "img_${System.currentTimeMillis()}.jpg"
        )
        cr.openInputStream(src)?.use { input ->
            dst.outputStream().use { out -> input.copyTo(out) }
        } ?: error("Cannot open input stream from $src")
        return dst.absolutePath
    }

    fun deleteByPath(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching { File(path).takeIf { it.exists() }?.delete() }
    }
}
