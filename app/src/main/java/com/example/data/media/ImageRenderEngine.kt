package com.example.data.media

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import com.example.R
import com.example.data.model.EditRecipe
import com.example.data.model.FilmLook
import com.example.data.model.FrameRect
import com.example.data.model.FrameStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

object ImageRenderEngine {

    fun buildColorMatrix(recipe: EditRecipe): ColorMatrix {
        val look = recipe.filmLook
        val intensity = recipe.lookIntensity.coerceIn(0f, 1f)

        val totalExposure = recipe.exposure / 100f // -1..1
        val totalContrast = (recipe.contrast + look.contrast * intensity) / 100f // -1..1
        val totalWarmth = (recipe.warmth + look.warmth * intensity) / 100f // -1..1
        val totalSatRaw = (recipe.saturation + look.saturation * intensity) / 100f
        val totalHighlights = recipe.highlights / 100f
        val totalFade = (recipe.fade + look.fade * intensity).coerceIn(0f, 100f) / 100f

        val result = ColorMatrix()

        // 1. Saturation
        val satValue = (1f + totalSatRaw).coerceIn(0f, 2.2f)
        val satMatrix = ColorMatrix().apply { setSaturation(satValue) }
        result.postConcat(satMatrix)

        // 2. Exposure + Contrast + Fade (black lift) + Highlights
        val exposureScale = Math.pow(2.0, (totalExposure * 0.85).toDouble()).toFloat()
        val contrastScale = (1f + totalContrast * 0.48f).coerceIn(0.45f, 1.85f)
        val scale = exposureScale * contrastScale
        val contrastOffset = (-0.5f * contrastScale + 0.5f) * 255f
        val fadeLift = totalFade * 36f
        val highlightShift = totalHighlights * 18f

        // 3. Warmth & film tint
        val rGain = (1f + totalWarmth * 0.14f + (look.tintRed * intensity) / 180f).coerceIn(0.75f, 1.32f)
        val gGain = (1f + (look.tintGreen * intensity) / 180f).coerceIn(0.80f, 1.25f)
        val bGain = (1f - totalWarmth * 0.16f + (look.tintBlue * intensity) / 180f).coerceIn(0.72f, 1.35f)

        val toneMatrix = ColorMatrix(
            floatArrayOf(
                scale * rGain, 0f, 0f, 0f, contrastOffset + fadeLift + highlightShift * 0.4f,
                0f, scale * gGain, 0f, 0f, contrastOffset + fadeLift + highlightShift * 0.4f,
                0f, 0f, scale * bGain, 0f, contrastOffset + fadeLift + highlightShift * 0.35f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        result.postConcat(toneMatrix)
        return result
    }

    fun effectiveGrain(recipe: EditRecipe): Float =
        (recipe.grain + recipe.filmLook.grain * recipe.lookIntensity).coerceIn(0f, 100f)

    fun effectiveVignette(recipe: EditRecipe): Float =
        (recipe.vignette + recipe.filmLook.vignette * recipe.lookIntensity).coerceIn(0f, 100f)

    suspend fun loadBitmap(context: Context, sourceUri: String, maxEdge: Int = 1440): Bitmap? =
        withContext(Dispatchers.IO) {
            try {
                if (sourceUri.startsWith("drawable:")) {
                    val name = sourceUri.removePrefix("drawable:")
                    val resId = context.resources.getIdentifier(name, "drawable", context.packageName)
                    if (resId == 0) return@withContext null
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeResource(context.resources, resId, bounds)
                    val sample = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxEdge)
                    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                    BitmapFactory.decodeResource(context.resources, resId, opts)
                } else if (sourceUri.startsWith("content://") || sourceUri.startsWith("file://")) {
                    val uri = Uri.parse(sourceUri)
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, bounds)
                    }
                    val sample = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxEdge)
                    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                    context.contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, opts)
                    }
                } else {
                    val file = File(sourceUri)
                    if (!file.exists()) return@withContext null
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(file.absolutePath, bounds)
                    val sample = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxEdge)
                    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                    BitmapFactory.decodeFile(file.absolutePath, opts)
                }
            } catch (_: Exception) {
                null
            }
        }

    private fun calculateInSampleSize(width: Int, height: Int, maxEdge: Int): Int {
        var sample = 1
        val largest = max(width, height)
        while (largest / sample > maxEdge * 1.6f) {
            sample *= 2
        }
        return sample
    }

    suspend fun captureCroppedSceneToFile(
        context: Context,
        sourceBitmap: Bitmap,
        cropRect: FrameRect? = null,
        targetAspect: Float? = null,
        zoomFactor: Float = 1f
    ): String = withContext(Dispatchers.IO) {
        val w = sourceBitmap.width
        val h = sourceBitmap.height

        var leftPx = 0
        var topPx = 0
        var cropW = w
        var cropH = h

        if (cropRect != null) {
            val norm = cropRect.normalized()
            leftPx = (norm.left * w).roundToInt().coerceIn(0, w - 16)
            topPx = (norm.top * h).roundToInt().coerceIn(0, h - 16)
            cropW = (norm.width * w).roundToInt().coerceIn(16, w - leftPx)
            cropH = (norm.height * h).roundToInt().coerceIn(16, h - topPx)
        } else {
            val zoom = zoomFactor.coerceIn(1f, 3f)
            cropW = (w / zoom).roundToInt().coerceIn(16, w)
            cropH = (h / zoom).roundToInt().coerceIn(16, h)

            if (targetAspect != null && targetAspect > 0f) {
                val currentAspect = cropW.toFloat() / cropH.toFloat()
                if (currentAspect > targetAspect) {
                    cropW = (cropH * targetAspect).roundToInt().coerceIn(16, w)
                } else {
                    cropH = (cropW / targetAspect).roundToInt().coerceIn(16, h)
                }
            }

            leftPx = ((w - cropW) / 2f).roundToInt().coerceIn(0, w - cropW)
            topPx = ((h - cropH) / 2f).roundToInt().coerceIn(0, h - cropH)
        }

        val cropped = Bitmap.createBitmap(sourceBitmap, leftPx, topPx, cropW, cropH)
        val shotsDir = File(context.filesDir, "cadre_shots").apply { mkdirs() }
        val file = File(shotsDir, "CADRE_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out ->
            cropped.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        if (cropped !== sourceBitmap) cropped.recycle()
        file.absolutePath
    }

    suspend fun renderFinalPhoto(
        context: Context,
        sourceUri: String,
        recipe: EditRecipe,
        exifLine: String,
        createdAtMillis: Long,
        targetWidth: Int = 1280
    ): File? = withContext(Dispatchers.IO) {
        val raw = loadBitmap(context, sourceUri, maxEdge = targetWidth) ?: return@withContext null
        val transformed = applyTransformAndCrop(raw, recipe)

        val photoW = targetWidth
        val photoH = (photoW * (transformed.height.toFloat() / transformed.width.toFloat()))
            .roundToInt()
            .coerceIn(320, 2200)

        // Frame padding calculation
        val frame = recipe.frameStyle
        val sidePad: Int
        val topPad: Int
        val bottomPad: Int
        val bgColor: Int

        when (frame) {
            FrameStyle.NONE -> {
                sidePad = 0; topPad = 0; bottomPad = 0
                bgColor = Color.BLACK
            }
            FrameStyle.GALLERY -> {
                val p = (photoW * 0.085f).roundToInt()
                sidePad = p; topPad = p; bottomPad = p
                bgColor = Color.parseColor("#FAF8F3")
            }
            FrameStyle.INSTANT -> {
                sidePad = (photoW * 0.065f).roundToInt()
                topPad = (photoW * 0.065f).roundToInt()
                bottomPad = (photoW * 0.22f).roundToInt()
                bgColor = Color.parseColor("#F6F2E8")
            }
            FrameStyle.FILM_STRIP -> {
                sidePad = (photoW * 0.095f).roundToInt()
                topPad = (photoW * 0.045f).roundToInt()
                bottomPad = (photoW * 0.045f).roundToInt()
                bgColor = Color.parseColor("#111114")
            }
            FrameStyle.CONTACT -> {
                sidePad = (photoW * 0.045f).roundToInt()
                topPad = (photoW * 0.045f).roundToInt()
                bottomPad = (photoW * 0.11f).roundToInt()
                bgColor = Color.parseColor("#F6F3EC")
            }
            FrameStyle.SPLIT_MAT -> {
                val p = (photoW * 0.075f).roundToInt()
                sidePad = p; topPad = p; bottomPad = p
                bgColor = Color.parseColor("#151518")
            }
        }

        val outW = photoW + sidePad * 2
        val outH = photoH + topPad + bottomPad
        val output = createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        canvas.drawColor(bgColor)

        val photoRect = RectF(
            sidePad.toFloat(),
            topPad.toFloat(),
            (sidePad + photoW).toFloat(),
            (topPad + photoH).toFloat()
        )

        if (frame == FrameStyle.SPLIT_MAT) {
            val matPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#EFECE4")
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
            canvas.drawRect(
                photoRect.left - 10f,
                photoRect.top - 10f,
                photoRect.right + 10f,
                photoRect.bottom + 10f,
                matPaint
            )
        }

        // Draw photo with ColorMatrix film look + adjustments
        val imagePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(buildColorMatrix(recipe))
        }
        canvas.drawBitmap(
            transformed,
            Rect(0, 0, transformed.width, transformed.height),
            photoRect,
            imagePaint
        )

        // Subtle vignette
        val vignetteAmount = effectiveVignette(recipe) / 100f
        if (vignetteAmount > 0.01f) {
            val radius = max(photoRect.width(), photoRect.height()) * 0.72f
            val vigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    photoRect.centerX(),
                    photoRect.centerY(),
                    radius,
                    intArrayOf(
                        Color.TRANSPARENT,
                        Color.argb((vignetteAmount * 145).roundToInt(), 0, 0, 0)
                    ),
                    floatArrayOf(0.42f, 1.0f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(photoRect, vigPaint)
        }

        // Procedural film grain
        val grainAmount = effectiveGrain(recipe) / 100f
        if (grainAmount > 0.02f) {
            val rng = Random(42)
            val grainPaint = Paint().apply { strokeWidth = 2f }
            val specks = (grainAmount * 9000).roundToInt()
            val alpha = (grainAmount * 46).roundToInt().coerceIn(8, 52)
            for (i in 0 until specks) {
                val x = photoRect.left + rng.nextFloat() * photoRect.width()
                val y = photoRect.top + rng.nextFloat() * photoRect.height()
                val bright = rng.nextBoolean()
                grainPaint.color = if (bright) Color.argb(alpha, 255, 250, 238) else Color.argb(alpha, 15, 14, 12)
                canvas.drawPoint(x, y, grainPaint)
            }
        }

        // Date stamp (optional vintage amber quartz stamp)
        if (recipe.showDateStamp) {
            val mono = ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE
            val dateText = SimpleDateFormat("''yy MM dd", Locale.US).format(Date(createdAtMillis))
            val stampPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FFB552")
                textSize = photoW * 0.036f
                typeface = mono
                setShadowLayer(8f, 0f, 0f, Color.argb(180, 255, 110, 30))
            }
            val x = photoRect.right - stampPaint.measureText(dateText) - photoW * 0.045f
            val y = photoRect.bottom - photoW * 0.045f
            canvas.drawText(dateText, x, y, stampPaint)
        }

        // Film strip sprockets
        if (frame == FrameStyle.FILM_STRIP) {
            val sprocketPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#2A2A31")
            }
            val sw = sidePad * 0.36f
            val sh = sw * 1.38f
            val step = sh * 1.85f
            var y = topPad.toFloat() + sh * 0.3f
            while (y + sh < outH - bottomPad * 0.4f) {
                val leftX = (sidePad - sw) / 2f
                val rightX = photoRect.right + (sidePad - sw) / 2f
                canvas.drawRoundRect(leftX, y, leftX + sw, y + sh, 8f, 8f, sprocketPaint)
                canvas.drawRoundRect(rightX, y, rightX + sw, y + sh, 8f, 8f, sprocketPaint)
                y += step
            }
            val mono = ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE
            val codePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#E5B567")
                textSize = bottomPad * 0.40f
                typeface = mono
            }
            val filmLabel = "CADRE ${recipe.filmLook.shortCode}   ▸ 24A"
            canvas.drawText(filmLabel, photoRect.left, outH - bottomPad * 0.32f, codePaint)
        }

        // Instant caption
        if (frame == FrameStyle.INSTANT) {
            val serif = ResourcesCompat.getFont(context, R.font.playfair_display) ?: Typeface.SERIF
            val mono = ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE
            val caption = recipe.frameCaption.ifBlank {
                SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(createdAtMillis))
            }
            val capPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1D1B18")
                textSize = bottomPad * 0.22f
                typeface = serif
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(caption, outW / 2f, photoRect.bottom + bottomPad * 0.50f, capPaint)

            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#7A756C")
                textSize = bottomPad * 0.105f
                typeface = mono
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(
                "${recipe.filmLook.displayName.uppercase(Locale.US)} · CADRE",
                outW / 2f,
                photoRect.bottom + bottomPad * 0.72f,
                subPaint
            )
        }

        // Contact EXIF strip
        if (frame == FrameStyle.CONTACT) {
            val mono = ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE
            val capPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#2A2825")
                textSize = bottomPad * 0.22f
                typeface = mono
            }
            canvas.drawText(
                recipe.frameCaption.ifBlank { recipe.filmLook.displayName.uppercase(Locale.US) },
                photoRect.left,
                photoRect.bottom + bottomPad * 0.56f,
                capPaint
            )
            val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#7A756C")
                textSize = bottomPad * 0.18f
                typeface = mono
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(exifLine, photoRect.right, photoRect.bottom + bottomPad * 0.56f, metaPaint)
        }

        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportsDir, "CADRE_EXPORT_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out ->
            output.compress(Bitmap.CompressFormat.JPEG, 94, out)
        }

        if (transformed !== raw) transformed.recycle()
        raw.recycle()
        output.recycle()
        file
    }

    private fun applyTransformAndCrop(source: Bitmap, recipe: EditRecipe): Bitmap {
        val matrix = Matrix()
        if (recipe.rotationDegrees % 360 != 0) {
            matrix.postRotate(recipe.rotationDegrees.toFloat())
        }
        if (recipe.flipHorizontal) {
            matrix.postScale(-1f, 1f)
        }
        val rotated = if (!matrix.isIdentity) {
            Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
        } else {
            source
        }

        val targetRatio = recipe.aspectRatio.ratio
        val currentRatio = rotated.width.toFloat() / rotated.height.toFloat()
        if (abs(currentRatio - targetRatio) < 0.02f) return rotated

        val cropW: Int
        val cropH: Int
        if (currentRatio > targetRatio) {
            cropH = rotated.height
            cropW = min(rotated.width, (cropH * targetRatio).roundToInt())
        } else {
            cropW = rotated.width
            cropH = min(rotated.height, (cropW / targetRatio).roundToInt())
        }
        val left = ((rotated.width - cropW) / 2f).roundToInt().coerceAtLeast(0)
        val top = ((rotated.height - cropH) / 2f).roundToInt().coerceAtLeast(0)
        val cropped = Bitmap.createBitmap(rotated, left, top, cropW, cropH)
        if (rotated !== source) rotated.recycle()
        return cropped
    }

    suspend fun saveToSystemGallery(context: Context, file: File, title: String): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, "${title.replace(" ", "_")}_${System.currentTimeMillis()}.jpg")
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Cadre")
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return@withContext false
                resolver.openOutputStream(uri)?.use { out ->
                    file.inputStream().use { input -> input.copyTo(out) }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                }
                true
            } catch (_: Exception) {
                false
            }
        }

    fun shareFile(context: Context, file: File, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "$title — framed with Cadre")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share photo"))
    }
}
