package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

enum class ImageCompressionPreset(val maxDimPx: Int, val quality: Int) {
    AVATAR(512, 82),
    BANNER(1080, 80),
    PRODUCT(900, 82),
    COMMUNITY(1080, 80),
    DOCUMENT(1280, 84),
    RECEIPT(1280, 84),
    QR(800, 88)
}

object ImageCompressor {

    /**
     * Comprime cualquier Uri o archivo local a formato ligero WebP (o JPEG fallback),
     * redimensionando al máximo razonable sin perder calidad visible, estilo WordPress.
     */
    fun compressUriToWebpFile(
        context: Context,
        sourceUri: Uri,
        preset: ImageCompressionPreset,
        prefix: String = "cuido_img"
    ): String? {
        return try {
            val tempFile = File(context.cacheDir, "src_${System.currentTimeMillis()}.tmp")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(tempFile).use { output -> input.copyTo(output) }
            } ?: return null

            val orientation = try {
                ExifInterface(tempFile.absolutePath).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } catch (_: Exception) {
                ExifInterface.ORIENTATION_NORMAL
            }

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(tempFile.absolutePath, bounds)
            var sample = 1
            while (bounds.outWidth / sample > preset.maxDimPx * 2 || bounds.outHeight / sample > preset.maxDimPx * 2) {
                sample *= 2
            }
            val decoded = BitmapFactory.decodeFile(
                tempFile.absolutePath,
                BitmapFactory.Options().apply { inSampleSize = sample }
            )
            tempFile.delete()
            if (decoded == null) return null

            val oriented = applyExifOrientation(decoded, orientation)
            val saved = saveCompressedBitmap(context, oriented, preset, prefix)
            if (oriented !== decoded) decoded.recycle()
            oriented.recycle()
            saved
        } catch (_: Exception) {
            null
        }
    }

    fun saveCompressedBitmap(
        context: Context,
        source: Bitmap,
        preset: ImageCompressionPreset,
        prefix: String = "cuido_img"
    ): String? {
        return try {
            val resized = resizeIfNeeded(source, preset.maxDimPx)
            val ext = "webp"
            val outFile = File(context.filesDir, "${prefix}_${System.currentTimeMillis()}.$ext")
            FileOutputStream(outFile).use { fos ->
                compressBitmapToStream(resized, preset.quality, fos)
            }
            if (resized !== source) resized.recycle()
            outFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun compressFileToBytes(pathOrUri: String, maxBytesDim: Int = 1080, quality: Int = 80): ByteArray? {
        return try {
            val file = File(pathOrUri)
            if (!file.exists()) return null
            val bmp = BitmapFactory.decodeFile(file.absolutePath) ?: return file.readBytes()
            val resized = resizeIfNeeded(bmp, maxBytesDim)
            val baos = ByteArrayOutputStream()
            compressBitmapToStream(resized, quality, baos)
            if (resized !== bmp) resized.recycle()
            bmp.recycle()
            baos.toByteArray()
        } catch (_: Exception) {
            null
        }
    }

    private fun compressBitmapToStream(bitmap: Bitmap, quality: Int, out: java.io.OutputStream) {
        val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Bitmap.CompressFormat.WEBP_LOSSY
        } else {
            @Suppress("DEPRECATION")
            Bitmap.CompressFormat.WEBP
        }
        bitmap.compress(format, quality, out)
    }

    private fun resizeIfNeeded(bmp: Bitmap, maxDim: Int): Bitmap {
        val largest = max(bmp.width, bmp.height)
        if (largest <= maxDim) return bmp
        val ratio = maxDim.toFloat() / largest.toFloat()
        val targetW = (bmp.width * ratio).roundToInt().coerceAtLeast(1)
        val targetH = (bmp.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bmp, targetW, targetH, true)
    }

    private fun applyExifOrientation(decoded: Bitmap, orientation: Int): Bitmap {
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
        }
        return if (!matrix.isIdentity) {
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        } else {
            decoded
        }
    }
}

/**
 * Genera una matriz determinística visual tipo código QR (25x25 con marcadores de posición)
 * para tokens temporales de verificación y referencias de pago Nequi/Nu/Bancolombia.
 */
object QrMatrixBuilder {
    fun buildMatrix(payload: String, size: Int = 25): Array<BooleanArray> {
        val grid = Array(size) { BooleanArray(size) }

        fun drawFinder(top: Int, left: Int) {
            for (r in 0 until 7) {
                for (c in 0 until 7) {
                    val isBorder = r == 0 || r == 6 || c == 0 || c == 6
                    val isCenter = r in 2..4 && c in 2..4
                    grid[top + r][left + c] = isBorder || isCenter
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(0, size - 7)
        drawFinder(size - 7, 0)

        for (i in 8 until size - 8) {
            grid[6][i] = i % 2 == 0
            grid[i][6] = i % 2 == 0
        }

        var seed = payload.hashCode() * 31 + 17
        for (r in 0 until size) {
            for (c in 0 until size) {
                val inTopLeft = r < 8 && c < 8
                val inTopRight = r < 8 && c >= size - 8
                val inBottomLeft = r >= size - 8 && c < 8
                val inTiming = r == 6 || c == 6
                if (!inTopLeft && !inTopRight && !inBottomLeft && !inTiming) {
                    seed = (seed * 1103515245 + 12345)
                    grid[r][c] = ((seed ushr 16) and 1) == 1
                }
            }
        }
        return grid
    }
}
