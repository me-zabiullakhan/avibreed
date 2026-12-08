package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object PhotoStorageHelper {
    fun savePickedPhoto(context: Context, uri: Uri): String? {
        return runCatching {
            val dir = File(context.filesDir, "photos").apply { mkdirs() }
            val outFile = File(dir, "avi_${UUID.randomUUID()}.jpg")

            val exifOrientation = runCatching {
                context.contentResolver.openInputStream(uri)?.use { exifStream ->
                    ExifInterface(exifStream).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                } ?: ExifInterface.ORIENTATION_NORMAL
            }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

            val rawBmp = context.contentResolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input)
            } ?: return null

            val orientedBmp = applyExifOrientation(rawBmp, exifOrientation)
            if (orientedBmp !== rawBmp) {
                rawBmp.recycle()
            }

            val maxDim = 1280
            val scaled = if (orientedBmp.width > maxDim || orientedBmp.height > maxDim) {
                val ratio = minOf(maxDim.toFloat() / orientedBmp.width, maxDim.toFloat() / orientedBmp.height)
                Bitmap.createScaledBitmap(
                    orientedBmp,
                    (orientedBmp.width * ratio).toInt().coerceAtLeast(1),
                    (orientedBmp.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                orientedBmp
            }

            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 88, fos)
            }
            if (scaled !== orientedBmp) scaled.recycle()
            orientedBmp.recycle()
            outFile.absolutePath
        }.getOrNull()
    }

    private fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    fun resolvePhotoFile(path: String): File? {
        if (path.isBlank() || path.startsWith("data:image/")) return null
        val file = File(path)
        return if (file.exists()) file else null
    }

    fun decodeBase64ImageBitmap(dataUrl: String): ImageBitmap? {
        if (!dataUrl.startsWith("data:image/")) return null
        return runCatching {
            val base64Part = dataUrl.substringAfter("base64,", "")
            if (base64Part.isBlank()) return null
            val bytes = Base64.decode(base64Part, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }

    fun encodeThumbnailBase64(path: String, maxDim: Int = 260, maxBytes: Int = 14_000): String {
        val file = resolvePhotoFile(path) ?: return ""
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            var sample = 1
            while (bounds.outWidth / sample > maxDim * 2 || bounds.outHeight / sample > maxDim * 2) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val bmp = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return ""
            val ratio = minOf(1f, minOf(maxDim.toFloat() / bmp.width, maxDim.toFloat() / bmp.height))
            val scaled = if (ratio < 1f) {
                Bitmap.createScaledBitmap(
                    bmp,
                    (bmp.width * ratio).toInt().coerceAtLeast(1),
                    (bmp.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
            } else bmp
            val baos = ByteArrayOutputStream()
            var quality = 72
            do {
                baos.reset()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
                quality -= 12
            } while (baos.size() > maxBytes && quality >= 30)
            if (scaled !== bmp) scaled.recycle()
            bmp.recycle()
            val encoded = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
            "data:image/jpeg;base64,$encoded"
        }.getOrDefault("")
    }

    fun savePickedDocument(context: Context, uri: Uri, prefix: String = "doc"): Pair<String, String>? {
        return runCatching {
            val resolver = context.contentResolver
            val mime = resolver.getType(uri).orEmpty()
            var displayName = ""
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    displayName = cursor.getString(0).orEmpty()
                }
            }
            val ext = when {
                displayName.contains('.') -> displayName.substringAfterLast('.').lowercase().take(6)
                mime.contains("pdf", ignoreCase = true) -> "pdf"
                mime.contains("png", ignoreCase = true) -> "png"
                mime.contains("jpeg", ignoreCase = true) || mime.contains("jpg", ignoreCase = true) -> "jpg"
                else -> "dat"
            }
            val cleanTitle = displayName.ifBlank { "${prefix.uppercase()}.${ext}" }.take(60)
            val dir = File(context.filesDir, "docs").apply { mkdirs() }
            val fileName = "${prefix}_${UUID.randomUUID().toString().take(8)}.$ext"
            val outFile = File(dir, fileName)
            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { out -> input.copyTo(out) }
            } ?: return null
            cleanTitle to "docs/$fileName"
        }.getOrNull()
    }

    fun resolveDocumentFile(context: Context, storedRef: String): File? {
        if (storedRef.isBlank()) return null
        val direct = File(storedRef)
        if (direct.exists()) return direct
        val rel = File(context.filesDir, storedRef)
        return if (rel.exists()) rel else null
    }

    fun openStoredDocument(context: Context, storedRef: String): Boolean {
        val file = resolveDocumentFile(context, storedRef) ?: return false
        return runCatching {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val mime = when (file.extension.lowercase()) {
                "pdf" -> "application/pdf"
                "jpg", "jpeg" -> "image/jpeg"
                "png" -> "image/png"
                "webp" -> "image/webp"
                else -> "*/*"
            }
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mime)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Open Document"))
            true
        }.getOrDefault(false)
    }
}
