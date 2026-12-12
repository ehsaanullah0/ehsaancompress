package com.ehsaan.compressor.model

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.ui.graphics.Color

enum class CompressorStage {
    HOME,
    CONFIGURE,
    PROCESSING,
    RESULT,
    SETTINGS,
    SETTINGS_CHANGELOG,
    SETTINGS_APPEARANCE,
    SETTINGS_DEFAULTS,
    SETTINGS_DEVELOPER
}

enum class CompressionMode(val label: String) {
    TARGET_SIZE("Target KB"),
    PERCENTAGE("% Reduce"),
    QUALITY("Quality")
}

enum class OutputFormat(val label: String, val mimeType: String, val extension: String) {
    ORIGINAL("Original", "image/jpeg", "jpg"),
    JPEG("JPEG", "image/jpeg", "jpg"),
    PNG("PNG", "image/png", "png"),
    WEBP("WEBP", "image/webp", "webp")
}

enum class ThemeAccent(
    val label: String,
    val swatch: Color,
    val container: Color,
    val defaultSecondary: Color,
    val defaultSecondaryContainer: Color
) {
    LAVENDER("Lavender", Color(0xFF7B4DB8), Color(0xFFDFBFFF), Color(0xFFD83179), Color(0xFFFFBBD8)),
    OLIVE("Olive", Color(0xFF6B7B32), Color(0xFFD6E6A0), Color(0xFFE56717), Color(0xFFFFCCB0)),
    ORANGE("Orange", Color(0xFFE56717), Color(0xFFFFCCB0), Color(0xFF6B7B32), Color(0xFFD6E6A0)),
    YELLOW("Deep Yellow", Color(0xFFD49600), Color(0xFFFFE082), Color(0xFF7B4DB8), Color(0xFFDFBFFF)),
    PINK("Pink", Color(0xFFD83179), Color(0xFFFFBBD8), Color(0xFF7B4DB8), Color(0xFFDFBFFF))
}

data class CompressionSettings(
    val mode: CompressionMode = CompressionMode.TARGET_SIZE,
    val reducePercentage: Int = 50,
    val targetSizeKb: Int = 40,
    val quality: Int = 80,
    val format: OutputFormat = OutputFormat.JPEG,
    val maxDimension: Int = 0,
    val stripMetadata: Boolean = true
)

data class CompressedImageResult(
    val sourceUri: Uri,
    val fileName: String,
    val originalBytes: Long,
    val originalWidth: Int,
    val originalHeight: Int,
    val originalBitmap: Bitmap,
    val compressedBytes: ByteArray,
    val compressedWidth: Int,
    val compressedHeight: Int,
    val compressedBitmap: Bitmap,
    val outputFormat: OutputFormat
) {
    val savedBytes: Long
        get() = (originalBytes - compressedBytes.size).coerceAtLeast(0L)

    val savedPercentage: Float
        get() = if (originalBytes > 0) {
            ((originalBytes - compressedBytes.size).toFloat() / originalBytes) * 100f
        } else 0f
}
