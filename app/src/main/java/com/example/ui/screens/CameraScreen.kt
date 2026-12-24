package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.FlashOff
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.FilterVintage
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.R
import com.example.data.media.ImageRenderEngine
import com.example.data.model.CaptureMode
import com.example.data.model.EditRecipe
import com.example.data.model.FilmLook
import com.example.data.model.FrameRect
import com.example.data.model.GridMode
import com.example.data.model.PhotoShot
import com.example.data.model.SampleScene
import com.example.data.model.ScanUiState
import com.example.data.model.UserSettings
import com.example.ui.components.CompositionGridOverlay
import com.example.ui.components.DrawableFrameOverlay
import com.example.ui.components.GuidanceFrameOverlay
import com.example.ui.components.ScanSweepOverlay
import com.example.ui.components.resolveImageModel
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PixelBlack
import com.example.ui.theme.PixelBlue
import com.example.ui.theme.PixelBlueContainer
import com.example.ui.theme.PixelContainer
import com.example.ui.theme.PixelContainerHigh
import com.example.ui.theme.PixelGreen
import com.example.ui.theme.PixelOutline
import com.example.ui.theme.PixelPureWhite
import com.example.ui.theme.PixelRed
import com.example.ui.theme.PixelSilver
import com.example.ui.theme.PixelSurface
import com.example.ui.theme.PixelWhite
import com.example.ui.viewmodel.CameraState
import kotlinx.coroutines.delay
import java.io.File
import java.util.Locale
import kotlin.math.abs

@Composable
fun CameraScreen(
    state: CameraState,
    settings: UserSettings,
    latestShot: PhotoShot?,
    onSetCaptureMode: (CaptureMode) -> Unit,
    onCycleAspectRatio: () -> Unit,
    onCycleGridMode: () -> Unit,
    onSetZoom: (Float) -> Unit,
    onToggleFlash: () -> Unit,
    onToggleFrontCamera: () -> Unit,
    onSetUseLiveCamera: (Boolean) -> Unit,
    onSelectSampleScene: (SampleScene) -> Unit,
    onImportPhotoUri: (String) -> Unit,
    onScanScene: ((() -> Bitmap?)?) -> Unit,
    onQuickGuide: () -> Unit,
    onToggleDrawMode: () -> Unit,
    onCustomFrameUpdated: (FrameRect?) -> Unit,
    onFinishDrawFrame: () -> Unit,
    onClearGuidance: () -> Unit,
    onApplyGuidedZoom: () -> Unit,
    onCaptureSample: (Bitmap?) -> Unit,
    onLivePhotoSaved: (String) -> Unit,
    onToggleVideoRecording: () -> Unit,
    onSetCameraLook: (FilmLook) -> Unit,
    onOpenRoll: () -> Unit,
    onOpenLooks: () -> Unit,
    onOpenSettings: () -> Unit,
    computeAlignment: (Float, Float) -> Int
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = LocalHapticFeedback.current

    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var imageCaptureRef by remember { mutableStateOf<ImageCapture?>(null) }
    var showShutterFlash by remember { mutableStateOf(false) }
    var showFilmLookStrip by remember { mutableStateOf(false) }
    var manualPanX by remember { mutableFloatStateOf(0f) }
    var manualPanY by remember { mutableFloatStateOf(0f) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (granted) onSetUseLiveCamera(true)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImportPhotoUri(uri.toString())
        }
    }

    LaunchedEffect(state.shutterFlashTick) {
        if (state.shutterFlashTick > 0) {
            showShutterFlash = true
            delay(120L)
            showShutterFlash = false
        }
    }

    // Real accelerometer tilt sensor honoring DisplayManager rotation
    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }
    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val accel = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation
                    ?: Surface.ROTATION_0
                val rawX = event.values[0]
                val rawY = event.values[1]
                val mappedX = when (rotation) {
                    Surface.ROTATION_90 -> -rawY
                    Surface.ROTATION_180 -> -rawX
                    Surface.ROTATION_270 -> rawY
                    else -> rawX
                }
                val mappedY = when (rotation) {
                    Surface.ROTATION_90 -> rawX
                    Surface.ROTATION_180 -> -rawY
                    Surface.ROTATION_270 -> -rawX
                    else -> rawY
                }
                tiltX = (mappedX * 0.28f + tiltX * 0.72f)
                tiltY = ((mappedY - 6.8f) * 0.22f + tiltY * 0.78f)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (accel != null) {
            sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    val effectiveTiltX = (tiltX + manualPanX).coerceIn(-5f, 5f)
    val effectiveTiltY = (tiltY + manualPanY).coerceIn(-5f, 5f)
    val hasGuidance = state.guideTargetFrame != null
    val alignmentScore = if (hasGuidance) computeAlignment(effectiveTiltX, effectiveTiltY) else 0
    val isLocked = hasGuidance && alignmentScore >= 86

    var wasLocked by remember { mutableStateOf(false) }
    LaunchedEffect(isLocked) {
        if (isLocked && !wasLocked && settings.hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasLocked = isLocked
    }

    val liveFilter = remember(state.activeFilmLook) {
        if (state.activeFilmLook == FilmLook.ORIGINAL) null
        else ColorFilter.colorMatrix(
            ColorMatrix(
                ImageRenderEngine.buildColorMatrix(
                    EditRecipe(filmLook = state.activeFilmLook, lookIntensity = 0.85f)
                ).array
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PixelBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // 1. Minimal Pixel Camera Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Quick settings circle button (classic Pixel Camera left anchor)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PixelContainer)
                        .clickable(onClick = onOpenSettings)
                        .testTag("settings_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = PixelWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Live / Studio pill
                Surface(
                    onClick = {
                        if (state.useLiveCamera) {
                            onSetUseLiveCamera(false)
                        } else if (hasCameraPermission) {
                            onSetUseLiveCamera(true)
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    shape = RoundedCornerShape(999.dp),
                    color = if (state.useLiveCamera) PixelBlueContainer else PixelContainer,
                    modifier = Modifier.testTag("toggle_live_camera")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (state.useLiveCamera) PixelGreen else PixelBlue)
                        )
                        Text(
                            text = if (state.useLiveCamera) "Live" else "Studio",
                            style = MaterialTheme.typography.labelMedium,
                            color = PixelWhite
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Aspect Ratio pill
                Surface(
                    onClick = onCycleAspectRatio,
                    shape = RoundedCornerShape(999.dp),
                    color = PixelContainer,
                    modifier = Modifier.testTag("aspect_ratio_button")
                ) {
                    Text(
                        text = state.aspectRatio.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = PixelWhite,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)
                    )
                }

                // Grid toggle circle
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (state.gridMode == GridMode.OFF) PixelContainer else PixelBlueContainer)
                        .clickable(onClick = onCycleGridMode)
                        .testTag("grid_toggle_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.GridOn,
                        contentDescription = stringResource(R.string.cd_grid_toggle),
                        tint = if (state.gridMode == GridMode.OFF) PixelSilver else PixelBlue,
                        modifier = Modifier.size(19.dp)
                    )
                }

                // Import photo from library circle
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PixelContainer)
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("import_photo_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoLibrary,
                        contentDescription = stringResource(R.string.cd_import_photo),
                        tint = PixelWhite,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        // 2. Signature Pixel Rounded Viewfinder Stage
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            val animatedZoom by animateFloatAsState(
                targetValue = state.zoomLevel,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "zoom_anim"
            )

            val containerRatio = if (maxHeight > 0.dp) maxWidth / maxHeight else 0.65f
            val targetRatio = state.aspectRatio.ratio.coerceIn(0.62f, 2.4f)
            val viewfinderModifier = if (targetRatio > containerRatio) {
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(targetRatio)
            } else {
                Modifier
                    .height(maxHeight)
                    .aspectRatio(targetRatio)
            }

            Box(
                modifier = viewfinderModifier
                    .clip(RoundedCornerShape(28.dp))
                    .background(PixelSurface)
                    .border(
                        width = if (isLocked) 2.dp else 0.dp,
                        color = if (isLocked) PixelGreen else Color.Transparent,
                        shape = RoundedCornerShape(28.dp)
                    )
                    .pointerInput(state.isDrawMode) {
                        if (!state.isDrawMode) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                if (zoom != 1f) {
                                    onSetZoom(state.zoomLevel * zoom)
                                }
                                if (state.guideTargetFrame != null) {
                                    manualPanX = (manualPanX - pan.x * 0.012f).coerceIn(-3f, 3f)
                                    manualPanY = (manualPanY - pan.y * 0.012f).coerceIn(-3f, 3f)
                                }
                            }
                        }
                    }
            ) {
                // Live CameraX OR Curated Sample / Imported Scene
                if (state.useLiveCamera && hasCameraPermission) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            val view = PreviewView(ctx).apply {
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                            }
                            previewViewRef = view
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                            cameraProviderFuture.addListener({
                                val provider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = view.surfaceProvider
                                }
                                val capture = ImageCapture.Builder()
                                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                                    .setFlashMode(
                                        if (state.flashEnabled) ImageCapture.FLASH_MODE_ON
                                        else ImageCapture.FLASH_MODE_OFF
                                    )
                                    .build()
                                imageCaptureRef = capture
                                val selector = if (state.isFrontCamera) {
                                    CameraSelector.DEFAULT_FRONT_CAMERA
                                } else {
                                    CameraSelector.DEFAULT_BACK_CAMERA
                                }
                                runCatching {
                                    provider.unbindAll()
                                    provider.bindToLifecycle(lifecycleOwner, selector, preview, capture)
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                            view
                        }
                    )
                } else {
                    val activeSource = state.importedSourceUri
                        ?: "drawable:${
                            when (state.activeScene) {
                                SampleScene.CAFE -> "img_scene_cafe"
                                SampleScene.COAST -> "img_scene_coast"
                                SampleScene.STREET -> "img_scene_street"
                                SampleScene.TERRACE -> "img_scene_terrace"
                            }
                        }"
                    val previewPainter = if (LocalInspectionMode.current && state.importedSourceUri == null) {
                        painterResource(state.activeScene.drawableRes)
                    } else null

                    AsyncImage(
                        model = resolveImageModel(context, activeSource),
                        contentDescription = state.activeScene.title,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        colorFilter = liveFilter,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = animatedZoom
                                scaleY = animatedZoom
                            }
                    )
                }

                // Grid Overlay
                if (!hasGuidance && state.scanState !is ScanUiState.Scanning) {
                    CompositionGridOverlay(gridMode = state.gridMode)
                }

                // Guided Target Frame + Horizon Level
                state.guideTargetFrame?.let { target ->
                    GuidanceFrameOverlay(
                        frameRect = target,
                        isLocked = isLocked,
                        tiltX = effectiveTiltX,
                        tiltY = effectiveTiltY,
                        isCustomDrawn = state.customFrame != null
                    )
                }

                // Custom Draw Frame canvas
                if (state.isDrawMode) {
                    DrawableFrameOverlay(
                        existingFrame = state.customFrame,
                        isDrawMode = state.isDrawMode,
                        onFrameUpdated = onCustomFrameUpdated,
                        onDrawCompleted = onFinishDrawFrame
                    )
                }

                // AI Scan Sweep
                if (state.scanState is ScanUiState.Scanning) {
                    ScanSweepOverlay(phaseLabel = state.scanState.phaseLabel)
                }

                // Top-in-viewfinder subtle pill row (Recording timer, Flash/Active Look, Studio scene switcher)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.42f), Color.Transparent)
                            )
                        )
                        .padding(top = 10.dp, start = 12.dp, end = 12.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (state.isRecordingVideo) {
                            Surface(
                                color = PixelRed,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(PixelPureWhite)
                                    )
                                    Text(
                                        text = String.format(
                                            Locale.US,
                                            "%02d:%02d",
                                            state.recordingSeconds / 60,
                                            state.recordingSeconds % 60
                                        ),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        color = PixelPureWhite
                                    )
                                }
                            }
                        } else if (settings.showHistogramHint) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.44f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = "${state.activeScene.focalLength} · ${state.activeScene.aperture} · ${state.activeScene.iso}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 9.5.sp,
                                    color = PixelWhite.copy(alpha = 0.90f),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (state.activeFilmLook != FilmLook.ORIGINAL) {
                                Surface(
                                    color = PixelBlueContainer.copy(alpha = 0.88f),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = state.activeFilmLook.shortCode,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 9.5.sp,
                                        color = PixelBlue,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (state.useLiveCamera) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.50f))
                                        .clickable(onClick = onToggleFlash),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (state.flashEnabled) Icons.Outlined.FlashOn else Icons.Outlined.FlashOff,
                                        contentDescription = "Toggle flash",
                                        tint = if (state.flashEnabled) PixelBlue else PixelWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            if (hasGuidance || state.scanState is ScanUiState.Error) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.60f))
                                        .clickable {
                                            manualPanX = 0f
                                            manualPanY = 0f
                                            onClearGuidance()
                                        }
                                        .testTag("clear_guidance_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.cd_close),
                                        tint = PixelWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Slim translucent scene selector chips inside Studio viewfinder
                    if (!state.useLiveCamera && !hasGuidance && state.scanState !is ScanUiState.Scanning) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(SampleScene.entries) { scene ->
                                val selected = scene == state.activeScene && state.importedSourceUri == null
                                Surface(
                                    onClick = { onSelectSampleScene(scene) },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) PixelPureWhite.copy(alpha = 0.92f)
                                    else Color.Black.copy(alpha = 0.45f),
                                    modifier = Modifier.testTag("scene_chip_${scene.id}")
                                ) {
                                    Text(
                                        text = scene.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (selected) PixelBlack else PixelWhite,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom-in-viewfinder Pixel Guidance Coach + Floating Zoom Pill Row
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Optional live film look chips strip above zoom pill
                    AnimatedVisibility(
                        visible = showFilmLookStrip,
                        enter = fadeIn() + slideInVertically { it / 2 },
                        exit = fadeOut() + slideOutVertically { it / 2 }
                    ) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            items(FilmLook.entries) { look ->
                                val active = look == state.activeFilmLook
                                Surface(
                                    onClick = { onSetCameraLook(look) },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (active) PixelBlue else Color.Black.copy(alpha = 0.65f)
                                ) {
                                    Text(
                                        text = look.shortCode,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        color = if (active) Color(0xFF062E6F) else PixelWhite,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Scan error banner
                    AnimatedVisibility(
                        visible = state.scanState is ScanUiState.Error,
                        enter = fadeIn() + slideInVertically { it / 2 },
                        exit = fadeOut() + slideOutVertically { it / 2 }
                    ) {
                        val message = (state.scanState as? ScanUiState.Error)?.message.orEmpty()
                        Surface(
                            color = PixelSurface.copy(alpha = 0.94f),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, PixelRed.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PixelWhite,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    onClick = onQuickGuide,
                                    color = PixelBlue,
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = "Guide",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF062E6F),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Pixel Framing Coach Card
                    AnimatedVisibility(
                        visible = hasGuidance,
                        enter = fadeIn() + slideInVertically { it / 2 },
                        exit = fadeOut() + slideOutVertically { it / 2 }
                    ) {
                        val analysis = (state.scanState as? ScanUiState.Ready)?.analysis
                        PixelCoachCard(
                            alignmentScore = alignmentScore,
                            isLocked = isLocked,
                            moveDirection = analysis?.moveDirection ?: "HOLD",
                            moveInstruction = analysis?.moveInstruction
                                ?: "Align reticle center & match zoom target",
                            shutterMoment = analysis?.shutterMoment
                                ?: if (isLocked) "Level — tap shutter now" else "Steady the frame to lock",
                            lightScore = analysis?.lightScore,
                            currentZoom = state.zoomLevel,
                            targetZoom = state.guideTargetZoom,
                            onApplyZoom = {
                                manualPanX = 0f
                                manualPanY = 0f
                                onApplyGuidedZoom()
                            }
                        )
                    }

                    // Signature Google Camera Floating Bottom Row: [Look Circle] [1x | 1.5x | 2x Zoom Pill] [Scan Pill]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Look filter circle
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (showFilmLookStrip || state.activeFilmLook != FilmLook.ORIGINAL)
                                        PixelBlueContainer.copy(alpha = 0.90f)
                                    else Color.Black.copy(alpha = 0.56f)
                                )
                                .clickable { showFilmLookStrip = !showFilmLookStrip },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FilterVintage,
                                contentDescription = "Film looks",
                                tint = if (showFilmLookStrip || state.activeFilmLook != FilmLook.ORIGINAL)
                                    PixelBlue else PixelWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Classic Google Camera Zoom Selector Capsule
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.Black.copy(alpha = 0.58f))
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            listOf(1.0f to "1×", 1.5f to "1.5×", 2.0f to "2×").forEach { (zoom, label) ->
                                val selected = abs(state.zoomLevel - zoom) < 0.18f
                                val pillBg by animateColorAsState(
                                    if (selected) PixelContainerHigh.copy(alpha = 0.95f) else Color.Transparent,
                                    label = "zoom_pill_bg"
                                )
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .background(pillBg)
                                        .border(
                                            width = if (selected) 1.dp else 0.dp,
                                            color = if (selected) PixelWhite.copy(alpha = 0.35f) else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { onSetZoom(zoom) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (selected) label else label.removeSuffix("×"),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (selected) PixelPureWhite else PixelWhite.copy(alpha = 0.80f)
                                    )
                                }
                            }
                        }

                        // Floating AI Scan pill (Pixel Magic sparkle accent!)
                        Surface(
                            onClick = { onScanScene { previewViewRef?.bitmap } },
                            shape = RoundedCornerShape(999.dp),
                            color = if (state.scanState is ScanUiState.Ready || state.scanState is ScanUiState.Scanning)
                                PixelBlue else Color.Black.copy(alpha = 0.62f),
                            modifier = Modifier
                                .border(
                                    1.dp,
                                    PixelBlue.copy(alpha = 0.65f),
                                    RoundedCornerShape(999.dp)
                                )
                                .testTag("scan_scene_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = stringResource(R.string.cd_scan_scene),
                                    tint = if (state.scanState is ScanUiState.Ready || state.scanState is ScanUiState.Scanning)
                                        Color(0xFF062E6F) else PixelBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Scan",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (state.scanState is ScanUiState.Ready || state.scanState is ScanUiState.Scanning)
                                        Color(0xFF062E6F) else PixelWhite
                                )
                            }
                        }
                    }
                }

                // Shutter flash feedback
                val flashAlpha by animateFloatAsState(
                    targetValue = if (showShutterFlash) 0.80f else 0f,
                    animationSpec = tween(durationMillis = 110),
                    label = "shutter_flash"
                )
                if (flashAlpha > 0.01f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(flashAlpha)
                            .background(PixelPureWhite)
                    )
                }
            }
        }

        // 3. Signature Google Camera Bottom Deck (Pure True Black)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PixelBlack)
                .padding(top = 18.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Iconic Pixel 3-Button Row: [Circular Roll Thumb]  ( SHUTTER )  [Circular Switch/Draw]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 36.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Circular Gallery Roll Thumbnail (Iconic Pixel Camera!)
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(PixelContainerHigh)
                        .border(2.dp, PixelOutline, CircleShape)
                        .clickable(onClick = onOpenRoll)
                        .testTag("open_roll_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (latestShot != null) {
                        AsyncImage(
                            model = resolveImageModel(context, latestShot.sourceUri),
                            contentDescription = stringResource(R.string.cd_open_roll),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = stringResource(R.string.cd_open_roll),
                            tint = PixelWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Iconic Large Google Camera Shutter Button
                val shutterRingColor by animateColorAsState(
                    targetValue = when {
                        state.captureMode == CaptureMode.VIDEO && state.isRecordingVideo -> PixelRed
                        isLocked -> PixelGreen
                        else -> PixelPureWhite
                    },
                    label = "shutter_ring"
                )
                val innerSize by animateDpAsState(
                    targetValue = if (state.isRecordingVideo) 28.dp else 64.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    label = "shutter_inner_size"
                )
                val innerCorner by animateDpAsState(
                    targetValue = if (state.isRecordingVideo) 8.dp else 32.dp,
                    label = "shutter_inner_corner"
                )

                Box(
                    modifier = Modifier
                        .size(82.dp)
                        .clip(CircleShape)
                        .border(3.5.dp, shutterRingColor, CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, radius = 44.dp)
                        ) {
                            if (settings.hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            if (state.captureMode == CaptureMode.VIDEO) {
                                onToggleVideoRecording()
                            } else if (state.useLiveCamera && imageCaptureRef != null) {
                                val capture = imageCaptureRef!!
                                val shotsDir = File(context.filesDir, "cadre_shots").apply { mkdirs() }
                                val photoFile = File(shotsDir, "CADRE_LIVE_${System.currentTimeMillis()}.jpg")
                                val options = ImageCapture.OutputFileOptions.Builder(photoFile).build()
                                capture.takePicture(
                                    options,
                                    ContextCompat.getMainExecutor(context),
                                    object : ImageCapture.OnImageSavedCallback {
                                        override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                            onLivePhotoSaved(photoFile.absolutePath)
                                        }

                                        override fun onError(exception: ImageCaptureException) {
                                            onCaptureSample(previewViewRef?.bitmap)
                                        }
                                    }
                                )
                            } else {
                                onCaptureSample(null)
                            }
                        }
                        .testTag("shutter_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(innerSize)
                            .clip(RoundedCornerShape(innerCorner))
                            .background(
                                when {
                                    state.captureMode == CaptureMode.VIDEO -> PixelRed
                                    isLocked -> PixelGreen
                                    else -> PixelPureWhite
                                }
                            )
                    )
                }

                // Right Circular Tonal Button (Flip Camera in Live, or Draw Frame in Studio!)
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            if (state.isDrawMode) PixelBlue else PixelContainerHigh
                        )
                        .clickable {
                            if (state.useLiveCamera) onToggleFrontCamera()
                            else onToggleDrawMode()
                        }
                        .testTag(if (state.useLiveCamera) "switch_camera_button" else "draw_frame_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (state.useLiveCamera) Icons.Rounded.Cameraswitch else Icons.Rounded.Draw,
                        contentDescription = if (state.useLiveCamera)
                            stringResource(R.string.cd_switch_camera)
                        else stringResource(R.string.cd_draw_frame),
                        tint = if (state.isDrawMode) Color(0xFF062E6F) else PixelWhite,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }

            // Signature Google Camera Mode Carousel Pill Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PixelModePill(
                    label = "Draw",
                    selected = state.isDrawMode,
                    highlightBlue = true,
                    onClick = onToggleDrawMode,
                    testTag = "carousel_draw"
                )
                Spacer(modifier = Modifier.width(6.dp))
                PixelModePill(
                    label = "Photo",
                    selected = state.captureMode == CaptureMode.PHOTO && !state.isDrawMode,
                    onClick = { onSetCaptureMode(CaptureMode.PHOTO) },
                    testTag = "mode_photo"
                )
                Spacer(modifier = Modifier.width(6.dp))
                PixelModePill(
                    label = "Video",
                    selected = state.captureMode == CaptureMode.VIDEO && !state.isDrawMode,
                    onClick = { onSetCaptureMode(CaptureMode.VIDEO) },
                    testTag = "mode_video"
                )
                Spacer(modifier = Modifier.width(6.dp))
                PixelModePill(
                    label = "Looks",
                    selected = false,
                    onClick = onOpenLooks,
                    testTag = "open_looks_button"
                )
            }
        }
    }
}

@Composable
private fun PixelModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    highlightBlue: Boolean = false
) {
    val bgColor = when {
        selected && highlightBlue -> PixelBlueContainer
        selected -> PixelContainerHigh
        else -> Color.Transparent
    }
    val textColor = when {
        selected && highlightBlue -> PixelBlue
        selected -> PixelPureWhite
        else -> PixelSilver
    }
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(999.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = textColor
        )
    }
}

@Composable
private fun PixelCoachCard(
    alignmentScore: Int,
    isLocked: Boolean,
    moveDirection: String,
    moveInstruction: String,
    shutterMoment: String,
    lightScore: Int?,
    currentZoom: Float,
    targetZoom: Float?,
    onApplyZoom: () -> Unit
) {
    val accent = if (isLocked) PixelGreen else PixelBlue
    val moveIcon = when (moveDirection.uppercase(Locale.US)) {
        "LEFT" -> Icons.AutoMirrored.Rounded.ArrowBack
        "RIGHT" -> Icons.AutoMirrored.Rounded.ArrowForward
        "UP" -> Icons.Rounded.ArrowUpward
        "DOWN" -> Icons.Rounded.ArrowDownward
        "CLOSER" -> Icons.Rounded.ZoomIn
        "BACK" -> Icons.Rounded.ZoomOut
        else -> Icons.Rounded.CheckCircle
    }

    Surface(
        color = PixelSurface.copy(alpha = 0.90f),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Circular alignment gauge ring
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { (alignmentScore / 100f).coerceIn(0.1f, 1f) },
                    color = accent,
                    trackColor = PixelOutline,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(38.dp)
                )
                if (isLocked) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = PixelGreen,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Icon(
                        imageVector = moveIcon,
                        contentDescription = null,
                        tint = PixelBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isLocked) "Ready · Shoot now" else moveInstruction,
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isLocked) PixelGreen else PixelPureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isLocked) shutterMoment else buildString {
                        append("Match $alignmentScore%")
                        if (lightScore != null) append(" · Light $lightScore")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = PixelSilver,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (targetZoom != null && abs(currentZoom - targetZoom) > 0.1f) {
                Surface(
                    onClick = onApplyZoom,
                    color = PixelBlue,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.testTag("apply_guided_zoom_button")
                ) {
                    Text(
                        text = String.format(Locale.US, "%.1f×", targetZoom),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF062E6F),
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
