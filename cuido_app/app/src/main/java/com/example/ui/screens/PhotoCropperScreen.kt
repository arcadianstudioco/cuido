package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.ui.theme.CuidoCoral
import com.example.ui.theme.CuidoTrustGreen
import com.example.ui.theme.CuidoWhite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.os.Build
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

@Composable
fun PhotoCropperScreen(
    sourceUri: Uri,
    isCircular: Boolean = true,
    title: String = "Encuadra tu foto de perfil",
    onCancel: () -> Unit,
    onCropped: (savedFilePath: String) -> Unit
) {
    BackHandler(onBack = onCancel)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var sourceBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var loadError by remember { mutableStateOf(false) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var rotationDegrees by remember { mutableIntStateOf(0) }
    var cropBoxSize by remember { mutableStateOf(IntSize(720, 720)) }
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(sourceUri) {
        loadError = false
        val loaded = withContext(Dispatchers.IO) {
            loadSampledBitmapWithExif(context, sourceUri, 1400)
        }
        sourceBitmap = loaded
        loadError = loaded == null
        scale = 1f
        offset = Offset.Zero
        rotationDegrees = 0
    }

    val activeBitmap = remember(sourceBitmap, rotationDegrees) {
        val base = sourceBitmap ?: return@remember null
        if (rotationDegrees % 360 == 0) base else rotateBitmap(base, rotationDegrees)
    }

    fun clampOffset(raw: Offset, currentScale: Float, bmp: Bitmap?, boxSize: IntSize): Offset {
        if (bmp == null || boxSize.width <= 0 || boxSize.height <= 0) return Offset.Zero
        val boxSide = minOf(boxSize.width, boxSize.height).toFloat()
        val baseScale = max(boxSide / bmp.width.toFloat(), boxSide / bmp.height.toFloat())
        val displayedW = bmp.width * baseScale * currentScale
        val displayedH = bmp.height * baseScale * currentScale
        val maxPanX = ((displayedW - boxSide) / 2f).coerceAtLeast(0f)
        val maxPanY = ((displayedH - boxSide) / 2f).coerceAtLeast(0f)
        return Offset(
            x = raw.x.coerceIn(-maxPanX, maxPanX),
            y = raw.y.coerceIn(-maxPanY, maxPanY)
        )
    }

    Scaffold(
        containerColor = Color(0xFF161413),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onCancel,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Cancelar",
                        tint = CuidoWhite
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = CuidoWhite
                )
                IconButton(
                    onClick = {
                        scale = 1f
                        offset = Offset.Zero
                        rotationDegrees = 0
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reiniciar encuadre",
                        tint = CuidoWhite
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isCircular) {
                    "Arrastra o haz zoom para centrar tu foto dentro del círculo."
                } else {
                    "Arrastra con el dedo, pellizca o usa el deslizador para centrar en formato 1:1."
                },
                style = MaterialTheme.typography.bodySmall,
                color = CuidoWhite.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )

            // Responsive Square/Circular Viewport that never overflows or cuts off controls
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val viewportSide = min(maxWidth, maxHeight)

                Box(
                    modifier = Modifier
                        .size(viewportSide)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black)
                        .clipToBounds()
                        .onSizeChanged { newSize ->
                            cropBoxSize = newSize
                            offset = clampOffset(offset, scale, activeBitmap, newSize)
                        }
                        .pointerInput(activeBitmap) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = (scale * zoom).coerceIn(1f, 3.8f)
                                scale = newScale
                                offset = clampOffset(offset + pan, newScale, activeBitmap, cropBoxSize)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = activeBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Vista previa para recortar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    translationX = offset.x
                                    translationY = offset.y
                                }
                        )
                    } else if (loadError) {
                        Text(
                            text = "No pudimos abrir esa imagen.\nIntenta seleccionar otra foto.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CuidoWhite.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp)
                        )
                    } else {
                        CircularProgressIndicator(color = CuidoCoral)
                    }

                    // Circular or Square Mask & Guide Overlay
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        if (isCircular) {
                            val maskPath = Path().apply {
                                fillType = PathFillType.EvenOdd
                                addRect(Rect(0f, 0f, w, h))
                                addOval(Rect(0f, 0f, w, h))
                            }
                            drawPath(
                                path = maskPath,
                                color = Color.Black.copy(alpha = 0.68f)
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.95f),
                                radius = (w / 2f) - 1.5.dp.toPx(),
                                style = Stroke(width = 2.5.dp.toPx())
                            )
                            val guideColor = Color.White.copy(alpha = 0.25f)
                            drawLine(guideColor, Offset(w / 2f, h * 0.12f), Offset(w / 2f, h * 0.88f), strokeWidth = 1.dp.toPx())
                            drawLine(guideColor, Offset(w * 0.12f, h / 2f), Offset(w * 0.88f, h / 2f), strokeWidth = 1.dp.toPx())
                        } else {
                            val lineColor = Color.White.copy(alpha = 0.45f)
                            drawLine(lineColor, Offset(w / 3f, 0f), Offset(w / 3f, h), strokeWidth = 1.5f)
                            drawLine(lineColor, Offset(2 * w / 3f, 0f), Offset(2 * w / 3f, h), strokeWidth = 1.5f)
                            drawLine(lineColor, Offset(0f, h / 3f), Offset(w, h / 3f), strokeWidth = 1.5f)
                            drawLine(lineColor, Offset(0f, 2 * h / 3f), Offset(w, 2 * h / 3f), strokeWidth = 1.5f)
                        }
                    }
                }
            }

            // Controls: Zoom Slider + Rotate + Confirm
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ZoomIn,
                        contentDescription = "Zoom",
                        tint = CuidoWhite
                    )
                    Slider(
                        value = scale,
                        onValueChange = { newScale ->
                            scale = newScale
                            offset = clampOffset(offset, newScale, activeBitmap, cropBoxSize)
                        },
                        valueRange = 1f..3.8f,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cropper_zoom_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = CuidoCoral,
                            activeTrackColor = CuidoCoral
                        )
                    )
                    Text(
                        text = String.format(java.util.Locale.US, "%.1fx", scale),
                        style = MaterialTheme.typography.labelMedium,
                        color = CuidoWhite
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            rotationDegrees = (rotationDegrees + 90) % 360
                            offset = Offset.Zero
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("cropper_rotate_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, CuidoWhite.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CuidoWhite)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.RotateRight, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Girar 90°")
                    }

                    Button(
                        enabled = activeBitmap != null && !isSaving,
                        onClick = {
                            val bmp = activeBitmap ?: return@Button
                            isSaving = true
                            scope.launch {
                                val savedPath = withContext(Dispatchers.IO) {
                                    renderAndSaveSquareCrop(
                                        context = context,
                                        source = bmp,
                                        boxSize = cropBoxSize,
                                        scale = scale,
                                        offset = offset
                                    )
                                }
                                isSaving = false
                                if (savedPath != null) {
                                    onCropped(savedPath)
                                } else {
                                    loadError = true
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .height(54.dp)
                            .testTag("cropper_confirm_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isSaving) "Guardando..." else "Confirmar",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

private fun loadSampledBitmapWithExif(context: Context, uri: Uri, maxDim: Int): Bitmap? {
    return try {
        val tempFile = File(context.cacheDir, "cuido_picker_src_${System.currentTimeMillis()}.img")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(tempFile).use { output ->
                input.copyTo(output)
            }
        } ?: return null

        val exifOrientation = try {
            ExifInterface(tempFile.absolutePath).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }

        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(tempFile.absolutePath, opts)
        var sample = 1
        while (opts.outWidth / sample > maxDim || opts.outHeight / sample > maxDim) {
            sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = BitmapFactory.decodeFile(tempFile.absolutePath, decodeOpts)
        tempFile.delete()
        if (decoded == null) return null

        val matrix = Matrix()
        when (exifOrientation) {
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
        if (!matrix.isIdentity) {
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        } else {
            decoded
        }
    } catch (_: Exception) {
        null
    }
}

private fun rotateBitmap(source: Bitmap, degrees: Int): Bitmap {
    val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
    return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
}

private fun renderAndSaveSquareCrop(
    context: Context,
    source: Bitmap,
    boxSize: IntSize,
    scale: Float,
    offset: Offset
): String? {
    return try {
        val outputPx = 720
        val result = Bitmap.createBitmap(outputPx, outputPx, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(result)
        canvas.drawColor(android.graphics.Color.WHITE)

        val viewSide = max(1, minOf(boxSize.width, boxSize.height)).toFloat()
        val ratioToOutput = outputPx / viewSide

        val matrix = Matrix()
        matrix.postTranslate(-source.width / 2f, -source.height / 2f)
        val baseScale = max(
            outputPx.toFloat() / source.width.toFloat(),
            outputPx.toFloat() / source.height.toFloat()
        )
        matrix.postScale(baseScale * scale, baseScale * scale)
        matrix.postTranslate(
            outputPx / 2f + offset.x * ratioToOutput,
            outputPx / 2f + offset.y * ratioToOutput
        )

        val paint = android.graphics.Paint(
            android.graphics.Paint.ANTI_ALIAS_FLAG or android.graphics.Paint.FILTER_BITMAP_FLAG
        )
        canvas.drawBitmap(source, matrix, paint)

        val outFile = File(context.filesDir, "cuido_crop_${System.currentTimeMillis()}.webp")
        FileOutputStream(outFile).use { fos ->
            val fmt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                @Suppress("DEPRECATION")
                Bitmap.CompressFormat.WEBP
            }
            result.compress(fmt, 82, fos)
        }
        outFile.absolutePath
    } catch (_: Exception) {
        null
    }
}
