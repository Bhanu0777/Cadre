package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.configureAppCheck
import com.example.data.model.AppScreen
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.screens.CameraScreen
import com.example.ui.screens.DetailScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.LooksScreen
import com.example.ui.screens.RollScreen
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CadreTheme
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.Obsidian
import com.example.ui.viewmodel.CadreViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            CadreTheme {
                val viewModel: CadreViewModel = viewModel()
                val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
                val cameraState by viewModel.cameraState.collectAsStateWithLifecycle()
                val editorState by viewModel.editorState.collectAsStateWithLifecycle()
                val shots by viewModel.shots.collectAsStateWithLifecycle()
                val settings by viewModel.settings.collectAsStateWithLifecycle()
                val selectedShotId by viewModel.selectedShotId.collectAsStateWithLifecycle()
                val rollFilter by viewModel.rollFilter.collectAsStateWithLifecycle()
                val showSettings by viewModel.showSettingsSheet.collectAsStateWithLifecycle()
                val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(toastMessage) {
                    val msg = toastMessage
                    if (!msg.isNullOrBlank()) {
                        snackbarHostState.showSnackbar(msg)
                        viewModel.consumeToast()
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Obsidian)
                ) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "cadre_screen_nav"
                    ) { screen ->
                        when (screen) {
                            AppScreen.CAMERA -> CameraScreen(
                                state = cameraState,
                                settings = settings,
                                latestShot = shots.firstOrNull(),
                                onSetCaptureMode = viewModel::setCaptureMode,
                                onCycleAspectRatio = viewModel::cycleAspectRatio,
                                onCycleGridMode = viewModel::cycleGridMode,
                                onSetZoom = viewModel::setZoomLevel,
                                onToggleFlash = viewModel::toggleFlash,
                                onToggleFrontCamera = viewModel::toggleFrontCamera,
                                onSetUseLiveCamera = viewModel::setUseLiveCamera,
                                onSelectSampleScene = viewModel::selectSampleScene,
                                onImportPhotoUri = viewModel::setImportedSceneUri,
                                onScanScene = viewModel::scanActiveScene,
                                onQuickGuide = viewModel::applySampleQuickGuide,
                                onToggleDrawMode = viewModel::toggleDrawMode,
                                onCustomFrameUpdated = viewModel::setCustomFrame,
                                onFinishDrawFrame = viewModel::finishDrawingFrame,
                                onClearGuidance = viewModel::clearGuidance,
                                onApplyGuidedZoom = viewModel::applyGuidedZoom,
                                onCaptureSample = viewModel::captureFromActiveScene,
                                onLivePhotoSaved = viewModel::onLiveCameraPhotoSaved,
                                onToggleVideoRecording = viewModel::toggleVideoRecording,
                                onSetCameraLook = viewModel::setCameraFilmLook,
                                onOpenRoll = viewModel::openRoll,
                                onOpenLooks = viewModel::openLooks,
                                onOpenSettings = { viewModel.setSettingsSheetVisible(true) },
                                computeAlignment = viewModel::computeAlignmentScore
                            )

                            AppScreen.ROLL -> RollScreen(
                                shots = shots,
                                activeFilter = rollFilter,
                                onFilterChange = viewModel::setRollFilter,
                                onShotClick = viewModel::openShotDetail,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onOpenCamera = viewModel::clearBackStackAndGoCamera,
                                onOpenLooks = viewModel::openLooks,
                                onOpenSettings = { viewModel.setSettingsSheetVisible(true) }
                            )

                            AppScreen.LOOKS -> LooksScreen(
                                activeCameraLook = cameraState.activeFilmLook,
                                onShootWithLook = viewModel::shootWithLook,
                                onOpenCamera = viewModel::clearBackStackAndGoCamera,
                                onOpenRoll = viewModel::openRoll
                            )

                            AppScreen.EDITOR -> EditorScreen(
                                state = editorState,
                                onBack = viewModel::navigateBack,
                                onSetTab = viewModel::setEditorTab,
                                onSelectAdjustParam = viewModel::selectAdjustParam,
                                onComparingChange = viewModel::setComparingOriginal,
                                onSelectFilmLook = viewModel::updateFilmLook,
                                onIntensityChange = viewModel::updateLookIntensity,
                                onAdjustChange = viewModel::updateAdjustValue,
                                onSelectFrame = viewModel::updateFrameStyle,
                                onDateStampChange = viewModel::updateDateStamp,
                                onCaptionChange = viewModel::updateFrameCaption,
                                onSelectAspect = viewModel::updateEditorAspect,
                                onRotate90 = viewModel::rotateEditor90,
                                onFlipHorizontal = viewModel::toggleFlipHorizontal,
                                onReset = viewModel::resetRecipe,
                                onSave = viewModel::saveEditorChanges,
                                onShare = {
                                    editorState.shot?.let { shot ->
                                        viewModel.shareShot(shot, editorState.recipe)
                                    }
                                }
                            )

                            AppScreen.DETAIL -> {
                                val shot = shots.firstOrNull { it.id == selectedShotId }
                                if (shot != null) {
                                    DetailScreen(
                                        shot = shot,
                                        onBack = viewModel::navigateBack,
                                        onEdit = { viewModel.openEditor(shot) },
                                        onToggleFavorite = { viewModel.toggleFavorite(shot) },
                                        onShare = { viewModel.shareShot(shot) },
                                        onExport = { viewModel.exportShotToGallery(shot) },
                                        onDelete = { viewModel.deleteShot(shot) }
                                    )
                                } else {
                                    LaunchedEffect(Unit) { viewModel.navigateBack() }
                                }
                            }
                        }
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 56.dp, start = 20.dp, end = 20.dp)
                    ) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = CharcoalElevated,
                            contentColor = IvoryPaper,
                            actionColor = BrassGold,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }

                    if (showSettings) {
                        SettingsBottomSheet(
                            settings = settings,
                            onDismiss = { viewModel.setSettingsSheetVisible(false) },
                            onDefaultGridChange = viewModel::setDefaultGrid,
                            onDefaultAspectChange = viewModel::setDefaultAspect,
                            onAutoOpenEditorChange = viewModel::setAutoOpenEditor,
                            onHapticsChange = viewModel::setHapticsEnabled,
                            onHistogramHintChange = viewModel::setShowHistogramHint
                        )
                    }
                }
            }
        }
    }
}
