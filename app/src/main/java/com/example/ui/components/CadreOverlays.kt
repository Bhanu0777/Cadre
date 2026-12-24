package com.example.ui.components

import android.content.Context
import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.media.ImageRenderEngine
import com.example.data.model.EditRecipe
import com.example.data.model.FrameRect
import com.example.data.model.FrameStyle
import com.example.data.model.GridMode
import com.example.ui.theme.AnalogSage
import com.example.ui.theme.BrassGold
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MatObsidian
import com.example.ui.theme.MatWarmWhite
import com.example.ui.theme.Obsidian
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PolaroidCream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

fun resolveImageModel(context: Context, sourceUri: String): Any {
    return when {
        sourceUri.startsWith("drawable:") -> {
            val name = sourceUri.removePrefix("drawable:")
            val resId = context.resources.getIdentifier(name, "drawable", context.packageName)
            if (resId != 0) resId else sourceUri
        }
        sourceUri.startsWith("content://") || sourceUri.startsWith("file://") -> Uri.parse(sourceUri)
        else -> File(sourceUri)
    }
}

@Composable
fun CompositionGridOverlay(
    gridMode: GridMode,
    modifier: Modifier = Modifier
) {
    if (gridMode == GridMode.OFF) return
    Canvas(modifier = modifier.fillMaxSize()) {
        val lineColor = Color.White.copy(alpha = 0.24f)
        val stroke = 1.dp.toPx()

        when (gridMode) {
            GridMode.THIRDS -> {
                val x1 = size.width / 3f
                val x2 = x1 * 2f
                val y1 = size.height / 3f
                val y2 = y1 * 2f
                drawLine(lineColor, Offset(x1, 0f), Offset(x1, size.height), stroke)
                drawLine(lineColor, Offset(x2, 0f), Offset(x2, size.height), stroke)
                drawLine(lineColor, Offset(0f, y1), Offset(size.width, y1), stroke)
                drawLine(lineColor, Offset(0f, y2), Offset(size.width, y2), stroke)
                // Intersection subtle dots
                val dotColor = IvoryPaper.copy(alpha = 0.45f)
                val dotR = 2.dp.toPx()
                listOf(x1 to y1, x2 to y1, x1 to y2, x2 to y2).forEach { (x, y) ->
                    drawCircle(dotColor, dotR, Offset(x, y))
                }
            }
            GridMode.GOLDEN -> {
                val phi1 = 0.382f
                val phi2 = 0.618f
                drawLine(lineColor, Offset(size.width * phi1, 0f), Offset(size.width * phi1, size.height), stroke)
                drawLine(lineColor, Offset(size.width * phi2, 0f), Offset(size.width * phi2, size.height), stroke)
                drawLine(lineColor, Offset(0f, size.height * phi1), Offset(size.width, size.height * phi1), stroke)
                drawLine(lineColor, Offset(0f, size.height * phi2), Offset(size.width, size.height * phi2), stroke)
            }
            GridMode.DIAGONALS -> {
                drawLine(lineColor, Offset(0f, 0f), Offset(size.width, size.height), stroke)
                drawLine(lineColor, Offset(size.width, 0f), Offset(0f, size.height), stroke)
                drawLine(
                    lineColor.copy(alpha = 0.16f),
                    Offset(size.width / 2f, 0f),
                    Offset(size.width / 2f, size.height),
                    stroke
                )
                drawLine(
                    lineColor.copy(alpha = 0.16f),
                    Offset(0f, size.height / 2f),
                    Offset(size.width, size.height / 2f),
                    stroke
                )
            }
            GridMode.OFF -> Unit
        }
    }
}

@Composable
fun ScanSweepOverlay(
    phaseLabel: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scan_sweep")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_pulse"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = Color.Black.copy(alpha = 0.18f))

            val y = size.height * progress
            val glowHeight = 96.dp.toPx()
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        BrassGold.copy(alpha = 0.24f),
                        Color.Transparent
                    ),
                    startY = y - glowHeight / 2f,
                    endY = y + glowHeight / 2f
                ),
                topLeft = Offset(0f, (y - glowHeight / 2f).coerceAtLeast(0f)),
                size = Size(size.width, glowHeight)
            )
            drawLine(
                color = BrassGold.copy(alpha = 0.92f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 2.dp.toPx()
            )

            // Outer corner brackets pulsing
            val m = 24.dp.toPx()
            val len = 28.dp.toPx()
            drawCornerBrackets(
                left = m,
                top = m,
                right = size.width - m,
                bottom = size.height - m,
                length = len,
                strokeWidth = 2.5.dp.toPx(),
                color = BrassGold.copy(alpha = pulseAlpha)
            )
        }

        Surface(
            color = Obsidian.copy(alpha = 0.84f),
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier
                .align(Alignment.Center)
                .border(1.dp, BrassGold.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(BrassGold.copy(alpha = pulseAlpha))
                )
                Text(
                    text = phaseLabel.uppercase(Locale.US),
                    style = MaterialTheme.typography.labelMedium,
                    color = IvoryPaper
                )
            }
        }
    }
}

@Composable
fun DrawableFrameOverlay(
    existingFrame: FrameRect?,
    isDrawMode: Boolean,
    onFrameUpdated: (FrameRect) -> Unit,
    onDrawCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    var dragStart by remember { mutableStateOf<Offset?>(null) }
    var dragCurrent by remember { mutableStateOf<Offset?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (isDrawMode) {
                    Modifier.pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { start ->
                                dragStart = start
                                dragCurrent = start
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                dragCurrent = change.position
                                val s = dragStart
                                val e = dragCurrent
                                if (s != null && e != null && size.width > 0 && size.height > 0) {
                                    val l = min(s.x, e.x) / size.width
                                    val t = min(s.y, e.y) / size.height
                                    val r = max(s.x, e.x) / size.width
                                    val b = max(s.y, e.y) / size.height
                                    if (r - l > 0.08f && b - t > 0.08f) {
                                        onFrameUpdated(FrameRect(l, t, r, b).normalized())
                                    }
                                }
                            },
                            onDragEnd = {
                                dragStart = null
                                dragCurrent = null
                                onDrawCompleted()
                            },
                            onDragCancel = {
                                dragStart = null
                                dragCurrent = null
                            }
                        )
                    }
                } else {
                    Modifier
                }
            )
    ) {
        if (isDrawMode && existingFrame == null) {
            Surface(
                color = Obsidian.copy(alpha = 0.78f),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .align(Alignment.Center)
                    .border(1.dp, IvoryPaper.copy(alpha = 0.25f), RoundedCornerShape(999.dp))
            ) {
                Text(
                    text = "DRAG TO DRAW YOUR FRAME",
                    style = MaterialTheme.typography.labelMedium,
                    color = IvoryPaper,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                )
            }
        }
    }
}

@Composable
fun GuidanceFrameOverlay(
    frameRect: FrameRect,
    isLocked: Boolean,
    tiltX: Float,
    tiltY: Float,
    isCustomDrawn: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = if (isLocked) AnalogSage else BrassGold
    val infiniteTransition = rememberInfiniteTransition(label = "guide_pulse")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val norm = frameRect.normalized()
        val l = norm.left * size.width
        val t = norm.top * size.height
        val r = norm.right * size.width
        val b = norm.bottom * size.height
        val rectW = r - l
        val rectH = b - t

        // Dim outer scrim cleanly using Path fillType or 4 rects
        val scrim = Color.Black.copy(alpha = 0.44f)
        drawRect(scrim, Offset(0f, 0f), Size(size.width, t))
        drawRect(scrim, Offset(0f, b), Size(size.width, size.height - b))
        drawRect(scrim, Offset(0f, t), Size(l, rectH))
        drawRect(scrim, Offset(r, t), Size(size.width - r, rectH))

        // Inner hairline rule of thirds inside target frame
        val gridPaint = IvoryPaper.copy(alpha = 0.18f)
        drawLine(gridPaint, Offset(l + rectW / 3f, t), Offset(l + rectW / 3f, b), 1.dp.toPx())
        drawLine(gridPaint, Offset(l + rectW * 2f / 3f, t), Offset(l + rectW * 2f / 3f, b), 1.dp.toPx())
        drawLine(gridPaint, Offset(l, t + rectH / 3f), Offset(r, t + rectH / 3f), 1.dp.toPx())
        drawLine(gridPaint, Offset(l, t + rectH * 2f / 3f), Offset(r, t + rectH * 2f / 3f), 1.dp.toPx())

        // Frame border
        drawRoundRect(
            color = accent.copy(alpha = if (isLocked) glowAlpha else 0.78f),
            topLeft = Offset(l, t),
            size = Size(rectW, rectH),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
            style = Stroke(
                width = (if (isLocked) 2.2.dp else 1.5.dp).toPx(),
                pathEffect = if (isCustomDrawn) null else PathEffect.dashPathEffect(floatArrayOf(18f, 10f))
            )
        )

        // Heavy optical corner brackets
        drawCornerBrackets(
            left = l - 1.dp.toPx(),
            top = t - 1.dp.toPx(),
            right = r + 1.dp.toPx(),
            bottom = b + 1.dp.toPx(),
            length = 22.dp.toPx(),
            strokeWidth = 3.2.dp.toPx(),
            color = accent
        )

        // Center target crosshair + live aim bubble
        val cx = (l + r) / 2f
        val cy = (t + b) / 2f
        val aimX = (cx + (tiltX.coerceIn(-4f, 4f) / 4f) * 34.dp.toPx())
        val aimY = (cy + (tiltY.coerceIn(-4f, 4f) / 4f) * 34.dp.toPx())

        // Connecting guidance vector line when off-center
        if (!isLocked) {
            drawLine(
                color = accent.copy(alpha = 0.5f),
                start = Offset(aimX, aimY),
                end = Offset(cx, cy),
                strokeWidth = 1.4.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Target ring
        drawCircle(
            color = accent.copy(alpha = 0.85f),
            radius = 12.dp.toPx(),
            center = Offset(cx, cy),
            style = Stroke(width = 1.6.dp.toPx())
        )
        // Live aim dot
        drawCircle(
            color = if (isLocked) AnalogSage else IvoryPaper,
            radius = 5.dp.toPx(),
            center = Offset(aimX, aimY)
        )

        // Horizon level ticks at frame center edges
        val levelOffset = (tiltX.coerceIn(-5f, 5f) / 5f) * 14.dp.toPx()
        val levelColor = if (abs(tiltX) < 0.7f) AnalogSage else IvoryPaper.copy(alpha = 0.65f)
        val tickW = 14.dp.toPx()
        drawLine(levelColor, Offset(l - tickW - 4.dp.toPx(), cy), Offset(l - 4.dp.toPx(), cy), 1.8.dp.toPx())
        drawLine(levelColor, Offset(r + 4.dp.toPx(), cy), Offset(r + tickW + 4.dp.toPx(), cy), 1.8.dp.toPx())
        drawLine(
            levelColor,
            Offset(cx - 28.dp.toPx(), cy + levelOffset),
            Offset(cx + 28.dp.toPx(), cy + levelOffset),
            1.2.dp.toPx()
        )
    }
}

private fun DrawScope.drawCornerBrackets(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    length: Float,
    strokeWidth: Float,
    color: Color
) {
    val path = Path().apply {
        // Top-left
        moveTo(left, top + length); lineTo(left, top); lineTo(left + length, top)
        // Top-right
        moveTo(right - length, top); lineTo(right, top); lineTo(right, top + length)
        // Bottom-left
        moveTo(left, bottom - length); lineTo(left, bottom); lineTo(left + length, bottom)
        // Bottom-right
        moveTo(right - length, bottom); lineTo(right, bottom); lineTo(right, bottom - length)
    }
    drawPath(path = path, color = color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
}

@Composable
fun CadreFramedPhoto(
    sourceUri: String,
    recipe: EditRecipe,
    exifLine: String,
    createdAtMillis: Long,
    modifier: Modifier = Modifier,
    contentDescription: String = "Photo preview",
    isComparingOriginal: Boolean = false,
    showFrameChrome: Boolean = true,
    cornerRadius: Dp = 0.dp
) {
    val context = LocalContext.current
    val effectiveRecipe = if (isComparingOriginal) {
        EditRecipe(
            frameStyle = if (showFrameChrome) recipe.frameStyle else FrameStyle.NONE,
            aspectRatio = recipe.aspectRatio,
            rotationDegrees = recipe.rotationDegrees,
            flipHorizontal = recipe.flipHorizontal,
            frameCaption = recipe.frameCaption
        )
    } else {
        recipe
    }

    val colorFilter = remember(
        effectiveRecipe.filmLook,
        effectiveRecipe.lookIntensity,
        effectiveRecipe.exposure,
        effectiveRecipe.contrast,
        effectiveRecipe.warmth,
        effectiveRecipe.saturation,
        effectiveRecipe.highlights,
        effectiveRecipe.fade,
        isComparingOriginal
    ) {
        if (isComparingOriginal) null
        else ColorFilter.colorMatrix(
            androidx.compose.ui.graphics.ColorMatrix(
                ImageRenderEngine.buildColorMatrix(effectiveRecipe).array
            )
        )
    }

    val grainStrength = remember(effectiveRecipe, isComparingOriginal) {
        if (isComparingOriginal) 0f else ImageRenderEngine.effectiveGrain(effectiveRecipe) / 100f
    }
    val vignetteStrength = remember(effectiveRecipe, isComparingOriginal) {
        if (isComparingOriginal) 0f else ImageRenderEngine.effectiveVignette(effectiveRecipe) / 100f
    }
    val grainSeeds = remember {
        val rng = Random(17)
        List(720) { Triple(rng.nextFloat(), rng.nextFloat(), rng.nextBoolean()) }
    }

    val frame = if (showFrameChrome) recipe.frameStyle else FrameStyle.NONE
    val drawableResId = remember(sourceUri) {
        if (sourceUri.startsWith("drawable:")) {
            context.resources.getIdentifier(
                sourceUri.removePrefix("drawable:"),
                "drawable",
                context.packageName
            )
        } else 0
    }
    val previewPainter = if (LocalInspectionMode.current && drawableResId != 0) {
        painterResource(drawableResId)
    } else null

    val dateFormatted = remember(createdAtMillis) {
        SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(createdAtMillis))
    }
    val stampFormatted = remember(createdAtMillis) {
        SimpleDateFormat("''yy MM dd", Locale.US).format(Date(createdAtMillis))
    }

    val photoContent: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(recipe.aspectRatio.ratio.coerceIn(0.6f, 2.4f))
                .clip(RoundedCornerShape(if (frame == FrameStyle.NONE) cornerRadius else 2.dp))
                .background(Obsidian)
        ) {
            AsyncImage(
                model = resolveImageModel(context, sourceUri),
                contentDescription = contentDescription,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                colorFilter = colorFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationZ = recipe.rotationDegrees.toFloat()
                        scaleX = if (recipe.flipHorizontal) -1f else 1f
                    }
            )

            // Vignette + procedural film grain overlay
            if (vignetteStrength > 0.01f || grainStrength > 0.02f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (vignetteStrength > 0.01f) {
                        val radius = max(size.width, size.height) * 0.72f
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = vignetteStrength * 0.62f)
                                ),
                                center = Offset(size.width / 2f, size.height / 2f),
                                radius = radius
                            )
                        )
                    }
                    if (grainStrength > 0.02f) {
                        val count = (grainStrength * grainSeeds.size).toInt().coerceAtMost(grainSeeds.size)
                        val alpha = (grainStrength * 0.20f).coerceIn(0.03f, 0.22f)
                        for (i in 0 until count) {
                            val (x, y, bright) = grainSeeds[i]
                            drawCircle(
                                color = if (bright) Color.White.copy(alpha = alpha) else Color.Black.copy(alpha = alpha),
                                radius = 1.dp.toPx(),
                                center = Offset(x * size.width, y * size.height)
                            )
                        }
                    }
                }
            }

            if (recipe.showDateStamp && !isComparingOriginal) {
                Text(
                    text = stampFormatted,
                    color = Color(0xFFFFB552),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .background(Color.Black.copy(alpha = 0.22f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }

    when (frame) {
        FrameStyle.NONE -> {
            Box(modifier = modifier.clip(RoundedCornerShape(cornerRadius))) {
                photoContent()
            }
        }
        FrameStyle.GALLERY -> {
            Surface(
                color = MatWarmWhite,
                shape = RoundedCornerShape(cornerRadius.coerceAtLeast(3.dp)),
                shadowElevation = 6.dp,
                modifier = modifier
            ) {
                Box(modifier = Modifier.padding(16.dp)) {
                    photoContent()
                }
            }
        }
        FrameStyle.INSTANT -> {
            Surface(
                color = PolaroidCream,
                shape = RoundedCornerShape(4.dp),
                shadowElevation = 8.dp,
                modifier = modifier
            ) {
                Column(
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    photoContent()
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = recipe.frameCaption.ifBlank { dateFormatted },
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 16.sp,
                        color = Color(0xFF1F1C18),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${recipe.filmLook.displayName.uppercase(Locale.US)} · CADRE",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        letterSpacing = 1.2.sp,
                        color = Color(0xFF7D786F)
                    )
                }
            }
        }
        FrameStyle.FILM_STRIP -> {
            Surface(
                color = Color(0xFF101013),
                shape = RoundedCornerShape(4.dp),
                shadowElevation = 8.dp,
                modifier = modifier.border(1.dp, Color(0xFF28282F), RoundedCornerShape(4.dp))
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilmSprocketColumn(modifier = Modifier.width(20.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            photoContent()
                        }
                        FilmSprocketColumn(modifier = Modifier.width(20.dp))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "CADRE ${recipe.filmLook.shortCode}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = BrassGold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "▸ 24A",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            color = BrassGold.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
        FrameStyle.CONTACT -> {
            Surface(
                color = Color(0xFFF6F3EC),
                shape = RoundedCornerShape(3.dp),
                shadowElevation = 6.dp,
                modifier = modifier
            ) {
                Column(modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 12.dp)) {
                    photoContent()
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = recipe.frameCaption.ifBlank { recipe.filmLook.displayName }.uppercase(Locale.US),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF23211E),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = exifLine,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 8.5.sp,
                            color = Color(0xFF7B766C),
                            maxLines = 1
                        )
                    }
                }
            }
        }
        FrameStyle.SPLIT_MAT -> {
            Surface(
                color = MatObsidian,
                shape = RoundedCornerShape(4.dp),
                shadowElevation = 8.dp,
                modifier = modifier.border(1.dp, Color(0xFF2E2E35), RoundedCornerShape(4.dp))
            ) {
                Box(
                    modifier = Modifier
                        .padding(14.dp)
                        .border(1.dp, IvoryPaper.copy(alpha = 0.72f))
                        .padding(5.dp)
                ) {
                    photoContent()
                }
            }
        }
    }
}

@Composable
private fun FilmSprocketColumn(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(7) {
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .height(11.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF27272E))
            )
        }
    }
}
