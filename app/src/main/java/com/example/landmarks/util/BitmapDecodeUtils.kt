package com.example.landmarks.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.FileInputStream

fun decodeBitmapFromUri(context: Context, uri: Uri): Pair<Bitmap, Int>? {
    val rotation = exifRotationDegrees(context, uri)
    val bitmap = when (uri.scheme) {
        "file" -> {
            val path = uri.path ?: return null
            val file = File(path)
            if (!file.exists()) return null
            FileInputStream(file).use { BitmapFactory.decodeStream(it) }
        }
        "content" -> {
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
        }
        else -> {
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
        }
    } ?: return null
    return Pair(bitmap, rotation)
}

private fun exifRotationDegrees(context: Context, uri: Uri): Int {
    return try {
        when (uri.scheme) {
            "file" -> {
                val path = uri.path ?: return 0
                ExifInterface(File(path)).rotationDegrees
            }
            else -> {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    ExifInterface(input).rotationDegrees
                } ?: 0
            }
        }
    } catch (_: Exception) {
        0
    }
}
