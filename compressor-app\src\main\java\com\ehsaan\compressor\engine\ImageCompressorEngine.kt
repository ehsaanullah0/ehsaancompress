package com.ehsaan.compressor.engine

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import com.ehsaan.compressor.model.CompressedImageResult
import com.ehsaan.compressor.model.CompressionMode
import com.ehsaan.compressor.model.CompressionSettings
import com.ehsaan.compressor.model.OutputFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.roundToInt

object ImageCompressorEngine {

    suspend fun compress(
        context: Context,
        uri: Uri,
        settings: CompressionSettings,
        onProgress: (Float) -> Unit
    ): CompressedImageResult = withContext(Dispatchers.IO) {
        onProgress(0.15f)
        val resolver = context.contentResolver
        val fileName = queryFileName(context, uri)
        val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Unable to read selected image")
        val originalSize = rawBytes.size.toLong()

        val originalBitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
            ?: throw IllegalStateException("Unsupported or corrupted image")

        onProgress(0.35f)
        val (targetW, targetH) = calculateDimensions(originalBitmap.width, originalBitmap.height, settings.maxDimension)
        val scaledBitmap = if (targetW != originalBitmap.width || targetH != originalBitmap.height) {
            Bitmap.createScaledBitmap(originalBitmap, targetW, targetH, true)
        } else {
            originalBitmap
        }

        onProgress(0.60f)
        val compressFormat = when (settings.format) {
            OutputFormat.PNG -> Bitmap.CompressFormat.PNG
            OutputFormat.WEBP -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                @Suppress("DEPRECATION")
                Bitmap.CompressFormat.WEBP
            }
            OutputFormat.JPEG, OutputFormat.ORIGINAL -> Bitmap.CompressFormat.JPEG
        }

        val compressedBytes = when (settings.mode) {
            CompressionMode.QUALITY -> encodeBitmap(scaledBitmap, compressFormat, settings.quality.coerceIn(10, 100))
            CompressionMode.PERCENTAGE -> {
                val targetBytes = (originalSize * (100 - settings.reducePercentage) / 100f).toInt().coerceAtLeast(1024)
                binarySearchQuality(scaledBitmap, compressFormat, targetBytes)
            }
            CompressionMode.TARGET_SIZE -> {
                val targetBytes = (settings.targetSizeKb * 1024).coerceAtLeast(1024)
                binarySearchQuality(scaledBitmap, compressFormat, targetBytes)
            }
        }

        onProgress(0.90f)
        val compressedBitmap = BitmapFactory.decodeByteArray(compressedBytes, 0, compressedBytes.size) ?: scaledBitmap

        onProgress(1.0f)
        CompressedImageResult(
            sourceUri = uri,
            fileName = fileName,
            originalBytes = originalSize,
            originalWidth = originalBitmap.width,
            originalHeight = originalBitmap.height,
            originalBitmap = originalBitmap,
            compressedBytes = compressedBytes,
            compressedWidth = compressedBitmap.width,
            compressedHeight = compressedBitmap.height,
            compressedBitmap = compressedBitmap,
            outputFormat = settings.format
        )
    }

    private fun encodeBitmap(bitmap: Bitmap, format: Bitmap.CompressFormat, quality: Int): ByteArray {
        val out = ByteArrayOutputStream()
        bitmap.compress(format, quality, out)
        return out.toByteArray()
    }

    private fun binarySearchQuality(bitmap: Bitmap, format: Bitmap.CompressFormat, targetBytes: Int): ByteArray {
        var currentBitmap = bitmap
        var scale = 1.0f
        var best = encodeBitmap(currentBitmap, format, 80)

        for (attempt in 0..7) {
            if (format == Bitmap.CompressFormat.PNG) {
                val candidate = encodeBitmap(currentBitmap, format, 100)
                best = candidate
                if (candidate.size <= targetBytes) return candidate
            } else {
                var low = 10
                var high = 95
                var closestUnder: ByteArray? = null
                while (low <= high) {
                    val mid = (low + high) / 2
                    val candidate = encodeBitmap(currentBitmap, format, mid)
                    if (candidate.size <= targetBytes) {
                        closestUnder = candidate
                        low = mid + 1
                    } else {
                        best = candidate
                        high = mid - 1
                    }
                }
                if (closestUnder != null) return closestUnder
            }
            scale *= 0.78f
            val newW = (bitmap.width * scale).roundToInt().coerceAtLeast(64)
            val newH = (bitmap.height * scale).roundToInt().coerceAtLeast(64)
            currentBitmap = Bitmap.createScaledBitmap(bitmap, newW, newH, true)
        }
        return best
    }

    private fun calculateDimensions(origW: Int, origH: Int, maxDimension: Int): Pair<Int, Int> {
        if (maxDimension <= 0 || (origW <= maxDimension && origH <= maxDimension)) return origW to origH
        return if (origW >= origH) {
            maxDimension to ((origH.toFloat() * maxDimension) / origW).roundToInt().coerceAtLeast(1)
        } else {
            ((origW.toFloat() * maxDimension) / origH).roundToInt().coerceAtLeast(1) to maxDimension
        }
    }

    private fun queryFileName(context: Context, uri: Uri): String {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIdx >= 0) return cursor.getString(nameIdx)
        }
        return "compressed_image.jpg"
    }

    suspend fun saveToGallery(context: Context, result: CompressedImageResult): Uri? =
        withContext(Dispatchers.IO) {
            val baseName = result.fileName.substringBeforeLast('.')
            val outName = "${baseName}_compressed.${result.outputFormat.extension}"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, outName)
                put(MediaStore.Images.Media.MIME_TYPE, result.outputFormat.mimeType)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/EhsaanCompressor")
                }
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return@withContext null
            context.contentResolver.openOutputStream(uri)?.use { it.write(result.compressedBytes) }
            uri
        }

    fun formatBytes(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024) return String.format("%.1f KB", kb)
        return String.format("%.2f MB", kb / 1024.0)
    }
}
