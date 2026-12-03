package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream
import java.io.File

data class CompactVideoPayload(
    val videoBase64: String,
    val thumbnailBase64: String?
)

object ImageUtils {
    private const val MAX_VIDEO_RAW_BYTES = 320_000

    fun uriToCompactBase64(context: Context, uri: Uri, maxDimension: Int = 900): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val original = inputStream.use { BitmapFactory.decodeStream(it) } ?: return null
            val scaled = scaleBitmap(original, maxDimension)
            var quality = 76
            var bytes: ByteArray
            do {
                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                bytes = out.toByteArray()
                quality -= 10
            } while (bytes.size > 300_000 && quality >= 30)
            if (scaled !== original) scaled.recycle()
            original.recycle()
            Base64.encodeToString(bytes, Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }

    fun uriToCompactVideoBase64(context: Context, uri: Uri): CompactVideoPayload? {
        return try {
            val rawBytes = context.contentResolver.openInputStream(uri)?.use { stream ->
                val out = ByteArrayOutputStream()
                val buf = ByteArray(8192)
                var total = 0
                while (true) {
                    val read = stream.read(buf)
                    if (read <= 0) break
                    total += read
                    if (total > MAX_VIDEO_RAW_BYTES) return null
                    out.write(buf, 0, read)
                }
                out.toByteArray()
            } ?: return null
            if (rawBytes.isEmpty()) return null

            val thumbBase64 = extractVideoThumbnailBase64(context, uri)
            CompactVideoPayload(
                videoBase64 = Base64.encodeToString(rawBytes, Base64.NO_WRAP),
                thumbnailBase64 = thumbBase64
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun extractVideoThumbnailBase64(context: Context, uri: Uri): String? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val frame = retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: return null
            val scaled = scaleBitmap(frame, 540)
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 70, out)
            if (scaled !== frame) scaled.recycle()
            frame.recycle()
            Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    fun decodeBase64ToTempVideoFile(context: Context, key: String, base64: String?): File? {
        if (base64.isNullOrBlank()) return null
        return try {
            val safeKey = key.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val file = File(context.cacheDir, "story_video_$safeKey.mp4")
            if (!file.exists() || file.length() == 0L) {
                val bytes = Base64.decode(base64, Base64.DEFAULT)
                file.writeBytes(bytes)
            }
            file
        } catch (_: Exception) {
            null
        }
    }

    fun decodeBase64ToImageBitmap(base64: String?): ImageBitmap? {
        if (base64.isNullOrBlank()) return null
        return try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    private fun scaleBitmap(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDim && h <= maxDim) return bitmap
        val ratio = w.toFloat() / h.toFloat()
        val (targetW, targetH) = if (w > h) {
            maxDim to (maxDim / ratio).toInt().coerceAtLeast(1)
        } else {
            (maxDim * ratio).toInt().coerceAtLeast(1) to maxDim
        }
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }
}
