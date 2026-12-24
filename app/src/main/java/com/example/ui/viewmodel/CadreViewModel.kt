package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.SceneAnalyzerRepository
import com.example.data.media.ImageRenderEngine
import com.example.data.model.AdjustParameter
import com.example.data.model.AppScreen
import com.example.data.model.AspectRatioPreset
import com.example.data.model.CaptureMode
import com.example.data.model.EditRecipe
import com.example.data.model.EditorTab
import com.example.data.model.FilmLook
import com.example.data.model.FrameRect
import com.example.data.model.FrameStyle
import com.example.data.model.GridMode
import com.example.data.model.PhotoShot
import com.example.data.model.RollFilter
import com.example.data.model.SampleScene
import com.example.data.model.ScanUiState
import com.example.data.model.SceneAnalysis
import com.example.data.model.UserSettings
import com.example.data.repository.CadreRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs

private const val TAG = "CadreViewModel"

data class CameraState(
    val captureMode: CaptureMode = CaptureMode.PHOTO,
    val aspectRatio: AspectRatioPreset = AspectRatioPreset.RATIO_3_4,
    val gridMode: GridMode = GridMode.THIRDS,
    val activeFilmLook: FilmLook = FilmLook.ORIGINAL,
    val zoomLevel: Float = 1.0f,
    val useLiveCamera: Boolean = false,
    val isFrontCamera: Boolean = false,
    val flashEnabled: Boolean = false,
    val activeScene: SampleScene = SampleScene.CAFE,
    val importedSourceUri: String? = null,
    val isDrawMode: Boolean = false,
    val customFrame: FrameRect? = null,
    val scanState: ScanUiState = ScanUiState.Idle,
    val guideTargetFrame: FrameRect? = null,
    val guideTargetZoom: Float? = null,
    val isRecordingVideo: Boolean = false,
    val recordingSeconds: Int = 0,
    val shutterFlashTick: Int = 0,
    val statusMessage: String? = null
)

data class EditorState(
    val shot: PhotoShot? = null,
    val recipe: EditRecipe = EditRecipe(),
    val activeTab: EditorTab = EditorTab.LOOKS,
    val selectedAdjustParam: AdjustParameter = AdjustParameter.EXPOSURE,
    val isComparingOriginal: Boolean = false,
    val isSaving: Boolean = false,
    val hasChanges: Boolean = false
)

class CadreViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CadreRepository(application)
    private val sceneAnalyzer = SceneAnalyzerRepository()

    val shots: StateFlow<List<PhotoShot>> = repository.allShots
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val settings: StateFlow<UserSettings> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSettings())

    private val _currentScreen = MutableStateFlow(AppScreen.CAMERA)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val backStack = ArrayDeque<AppScreen>()

    private val _cameraState = MutableStateFlow(CameraState())
    val cameraState: StateFlow<CameraState> = _cameraState.asStateFlow()

    private val _editorState = MutableStateFlow(EditorState())
    val editorState: StateFlow<EditorState> = _editorState.asStateFlow()

    private val _selectedShotId = MutableStateFlow<Long?>(null)
    val selectedShotId: StateFlow<Long?> = _selectedShotId.asStateFlow()

    private val _rollFilter = MutableStateFlow(RollFilter.ALL)
    val rollFilter: StateFlow<RollFilter> = _rollFilter.asStateFlow()

    private val _showSettingsSheet = MutableStateFlow(false)
    val showSettingsSheet: StateFlow<Boolean> = _showSettingsSheet.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private var scanJob: Job? = null
    private var recordingJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
        }
        viewModelScope.launch {
            repository.settings.collect { prefs ->
                _cameraState.update { current ->
                    current.copy(
                        gridMode = prefs.defaultGrid,
                        aspectRatio = prefs.defaultAspectRatio
                    )
                }
            }
        }
    }

    // Navigation helpers
    fun navigateTo(screen: AppScreen, pushToBackStack: Boolean = true) {
        if (screen == _currentScreen.value) return
        if (pushToBackStack) {
            backStack.addLast(_currentScreen.value)
        }
        _currentScreen.value = screen
    }

    fun navigateBack() {
        val prev = backStack.removeLastOrNull()
        _currentScreen.value = prev ?: AppScreen.CAMERA
    }

    fun clearBackStackAndGoCamera() {
        backStack.clear()
        _currentScreen.value = AppScreen.CAMERA
    }

    fun openRoll() {
        backStack.clear()
        backStack.addLast(AppScreen.CAMERA)
        _currentScreen.value = AppScreen.ROLL
    }

    fun openLooks() {
        backStack.clear()
        backStack.addLast(AppScreen.CAMERA)
        _currentScreen.value = AppScreen.LOOKS
    }

    fun openShotDetail(shot: PhotoShot) {
        _selectedShotId.value = shot.id
        navigateTo(AppScreen.DETAIL)
    }

    fun openEditor(shot: PhotoShot) {
        _editorState.value = EditorState(
            shot = shot,
            recipe = shot.toRecipe(),
            activeTab = EditorTab.LOOKS,
            hasChanges = false
        )
        navigateTo(AppScreen.EDITOR)
    }

    fun shootWithLook(look: FilmLook) {
        _cameraState.update { it.copy(activeFilmLook = look) }
        showToast("${look.displayName} loaded on viewfinder")
        clearBackStackAndGoCamera()
    }

    fun setRollFilter(filter: RollFilter) {
        _rollFilter.value = filter
    }

    fun setSettingsSheetVisible(visible: Boolean) {
        _showSettingsSheet.value = visible
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    private fun showToast(message: String) {
        _toastMessage.value = message
    }

    // Camera controls
    fun setCaptureMode(mode: CaptureMode) {
        if (_cameraState.value.isRecordingVideo) return
        _cameraState.update {
            it.copy(
                captureMode = mode,
                aspectRatio = if (mode == CaptureMode.VIDEO && it.aspectRatio == AspectRatioPreset.RATIO_1_1) {
                    AspectRatioPreset.RATIO_16_9
                } else it.aspectRatio
            )
        }
    }

    fun cycleAspectRatio() {
        val list = AspectRatioPreset.entries
        val next = list[(list.indexOf(_cameraState.value.aspectRatio) + 1) % list.size]
        _cameraState.update { it.copy(aspectRatio = next) }
    }

    fun setAspectRatio(aspect: AspectRatioPreset) {
        _cameraState.update { it.copy(aspectRatio = aspect) }
    }

    fun cycleGridMode() {
        val list = GridMode.entries
        val next = list[(list.indexOf(_cameraState.value.gridMode) + 1) % list.size]
        _cameraState.update { it.copy(gridMode = next) }
    }

    fun setZoomLevel(zoom: Float) {
        _cameraState.update { it.copy(zoomLevel = zoom.coerceIn(0.5f, 3.0f)) }
    }

    fun setCameraFilmLook(look: FilmLook) {
        _cameraState.update { it.copy(activeFilmLook = look) }
    }

    fun toggleFlash() {
        _cameraState.update { it.copy(flashEnabled = !it.flashEnabled) }
    }

    fun toggleFrontCamera() {
        _cameraState.update { it.copy(isFrontCamera = !it.isFrontCamera) }
    }

    fun setUseLiveCamera(useLive: Boolean) {
        _cameraState.update {
            it.copy(
                useLiveCamera = useLive,
                importedSourceUri = if (useLive) null else it.importedSourceUri,
                scanState = ScanUiState.Idle,
                guideTargetFrame = null,
                guideTargetZoom = null,
                customFrame = null,
                isDrawMode = false
            )
        }
    }

    fun selectSampleScene(scene: SampleScene) {
        _cameraState.update {
            it.copy(
                activeScene = scene,
                importedSourceUri = null,
                useLiveCamera = false,
                scanState = ScanUiState.Idle,
                guideTargetFrame = null,
                guideTargetZoom = null,
                customFrame = null,
                isDrawMode = false,
                zoomLevel = 1.0f
            )
        }
    }

    fun setImportedSceneUri(uriString: String) {
        _cameraState.update {
            it.copy(
                importedSourceUri = uriString,
                useLiveCamera = false,
                scanState = ScanUiState.Idle,
                guideTargetFrame = null,
                guideTargetZoom = null,
                customFrame = null,
                isDrawMode = false,
                zoomLevel = 1.0f
            )
        }
    }

    fun toggleDrawMode() {
        _cameraState.update {
            val enabling = !it.isDrawMode
            it.copy(
                isDrawMode = enabling,
                scanState = if (enabling) ScanUiState.Idle else it.scanState,
                guideTargetFrame = if (enabling) it.customFrame else it.guideTargetFrame
            )
        }
    }

    fun setCustomFrame(rect: FrameRect?) {
        val normalized = rect?.normalized()
        _cameraState.update {
            it.copy(
                customFrame = normalized,
                guideTargetFrame = normalized,
                guideTargetZoom = normalized?.let { r -> (1f / maxOf(r.width, r.height)).coerceIn(1.0f, 2.5f) },
                scanState = ScanUiState.Idle
            )
        }
    }

    fun finishDrawingFrame() {
        _cameraState.update { it.copy(isDrawMode = false) }
    }

    fun clearGuidance() {
        scanJob?.cancel()
        _cameraState.update {
            it.copy(
                scanState = ScanUiState.Idle,
                customFrame = null,
                guideTargetFrame = null,
                guideTargetZoom = null,
                isDrawMode = false
            )
        }
    }

    fun applyGuidedZoom() {
        val target = _cameraState.value.guideTargetZoom ?: return
        _cameraState.update { it.copy(zoomLevel = target) }
    }

    fun computeAlignmentScore(tiltX: Float, tiltY: Float): Int {
        val state = _cameraState.value
        val targetFrame = state.guideTargetFrame ?: return 0
        val centerOffset = abs(targetFrame.centerX - 0.5f) * 0.4f + abs(targetFrame.centerY - 0.5f) * 0.4f
        val tiltPenalty = (abs(tiltX) * 4.5f + abs(tiltY) * 4.5f).coerceAtMost(42f)
        val zoomTarget = state.guideTargetZoom ?: 1.0f
        val zoomPenalty = (abs(state.zoomLevel - zoomTarget) * 34f).coerceAtMost(36f)
        return (100f - tiltPenalty - zoomPenalty - centerOffset * 18f).toInt().coerceIn(38, 99)
    }

    // Real Firebase AI Logic scene scanning
    fun scanActiveScene(liveBitmapProvider: (() -> Bitmap?)?) {
        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            _cameraState.update {
                it.copy(
                    isDrawMode = false,
                    customFrame = null,
                    scanState = ScanUiState.Scanning("Reading light…")
                )
            }
            try {
                val state = _cameraState.value
                val context = getApplication<Application>()
                val bitmap: Bitmap? = when {
                    state.useLiveCamera -> liveBitmapProvider?.invoke()
                    state.importedSourceUri != null -> ImageRenderEngine.loadBitmap(
                        context,
                        state.importedSourceUri,
                        maxEdge = 1024
                    )
                    else -> ImageRenderEngine.loadBitmap(
                        context,
                        "drawable:${getDrawableName(state.activeScene)}",
                        maxEdge = 1024
                    )
                }

                if (bitmap == null) {
                    _cameraState.update {
                        it.copy(scanState = ScanUiState.Error("Couldn't read viewfinder frame. Try switching scenes."))
                    }
                    return@launch
                }

                val analysis = sceneAnalyzer.analyzeScene(
                    bitmap = bitmap,
                    targetAspectRatio = state.aspectRatio.ratio,
                    onProgressPhase = { phase ->
                        _cameraState.update { current ->
                            if (current.scanState is ScanUiState.Scanning) {
                                current.copy(scanState = ScanUiState.Scanning(phase))
                            } else current
                        }
                    }
                )

                _cameraState.update {
                    it.copy(
                        scanState = ScanUiState.Ready(analysis),
                        guideTargetFrame = analysis.suggestedFrame,
                        guideTargetZoom = analysis.recommendedZoom
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Scene scan timed out", e)
                _cameraState.update {
                    it.copy(scanState = ScanUiState.Error("Scan timed out. Please try again."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Scene scan failed", e)
                _cameraState.update {
                    it.copy(
                        scanState = ScanUiState.Error(
                            e.localizedMessage ?: "Couldn't analyze scene right now. Check connection and try again."
                        )
                    )
                }
            }
        }
    }

    fun applySampleQuickGuide() {
        val analysis = _cameraState.value.activeScene.initialAnalysis
        _cameraState.update {
            it.copy(
                scanState = ScanUiState.Ready(analysis),
                guideTargetFrame = analysis.suggestedFrame,
                guideTargetZoom = analysis.recommendedZoom,
                isDrawMode = false
            )
        }
    }

    private fun getDrawableName(scene: SampleScene): String = when (scene) {
        SampleScene.CAFE -> "img_scene_cafe"
        SampleScene.COAST -> "img_scene_coast"
        SampleScene.STREET -> "img_scene_street"
        SampleScene.TERRACE -> "img_scene_terrace"
    }

    // Photo capture from Sample/Imported Scene (saves cropped bitmap!)
    fun captureFromActiveScene(liveBitmap: Bitmap? = null) {
        val state = _cameraState.value
        val activeAnalysis = (state.scanState as? ScanUiState.Ready)?.analysis
        _cameraState.update { it.copy(shutterFlashTick = it.shutterFlashTick + 1) }

        viewModelScope.launch {
            val context = getApplication<Application>()
            val sourceBitmap = liveBitmap ?: when {
                state.importedSourceUri != null -> ImageRenderEngine.loadBitmap(context, state.importedSourceUri, 1440)
                else -> ImageRenderEngine.loadBitmap(context, "drawable:${getDrawableName(state.activeScene)}", 1440)
            } ?: return@launch

            val savedPath = ImageRenderEngine.captureCroppedSceneToFile(
                context = context,
                sourceBitmap = sourceBitmap,
                cropRect = state.guideTargetFrame,
                targetAspect = state.aspectRatio.ratio,
                zoomFactor = state.zoomLevel
            )

            val title = if (state.importedSourceUri != null) {
                activeAnalysis?.subject?.take(22) ?: "Imported Frame"
            } else {
                state.activeScene.title
            }
            val location = if (state.useLiveCamera) {
                "Live Capture"
            } else if (state.importedSourceUri != null) {
                "Library Import"
            } else {
                state.activeScene.location
            }

            val shot = repository.insertCapture(
                title = title,
                location = location,
                sourceUri = savedPath,
                isVideo = false,
                videoDurationSeconds = 0,
                aspectRatio = state.aspectRatio,
                filmLook = state.activeFilmLook,
                focalLength = state.activeScene.focalLength,
                aperture = state.activeScene.aperture,
                shutterSpeed = state.activeScene.shutterSpeed,
                iso = state.activeScene.iso,
                analysis = activeAnalysis
            )

            if (settings.value.autoOpenEditor) {
                openEditor(shot)
            } else {
                showToast("Saved to Film Roll")
            }
        }
    }

    fun onLiveCameraPhotoSaved(filePath: String) {
        val state = _cameraState.value
        val activeAnalysis = (state.scanState as? ScanUiState.Ready)?.analysis
        _cameraState.update { it.copy(shutterFlashTick = it.shutterFlashTick + 1) }
        viewModelScope.launch {
            val shot = repository.insertCapture(
                title = activeAnalysis?.subject?.take(24) ?: "Framed Capture",
                location = "Live Camera",
                sourceUri = filePath,
                isVideo = false,
                videoDurationSeconds = 0,
                aspectRatio = state.aspectRatio,
                filmLook = state.activeFilmLook,
                focalLength = "${(26 * state.zoomLevel).toInt()}mm",
                aperture = "f/1.8",
                shutterSpeed = "1/125s",
                iso = "ISO 200",
                analysis = activeAnalysis
            )
            if (settings.value.autoOpenEditor) {
                openEditor(shot)
            } else {
                showToast("Saved to Film Roll")
            }
        }
    }

    fun toggleVideoRecording() {
        if (_cameraState.value.isRecordingVideo) {
            recordingJob?.cancel()
            val duration = _cameraState.value.recordingSeconds.coerceAtLeast(1)
            val state = _cameraState.value
            val activeAnalysis = (state.scanState as? ScanUiState.Ready)?.analysis
            _cameraState.update { it.copy(isRecordingVideo = false, recordingSeconds = 0) }
            viewModelScope.launch {
                val source = if (state.importedSourceUri != null) {
                    state.importedSourceUri
                } else {
                    "drawable:${getDrawableName(state.activeScene)}"
                }
                repository.insertCapture(
                    title = "${state.activeScene.title} Reel",
                    location = if (state.useLiveCamera) "Live Reel" else state.activeScene.location,
                    sourceUri = source,
                    isVideo = true,
                    videoDurationSeconds = duration,
                    aspectRatio = state.aspectRatio,
                    filmLook = state.activeFilmLook,
                    focalLength = state.activeScene.focalLength,
                    aperture = state.activeScene.aperture,
                    shutterSpeed = "1/48s",
                    iso = state.activeScene.iso,
                    analysis = activeAnalysis
                )
                showToast("Saved ${duration}s reel to Film Roll")
            }
        } else {
            _cameraState.update { it.copy(isRecordingVideo = true, recordingSeconds = 0) }
            recordingJob?.cancel()
            recordingJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    _cameraState.update { it.copy(recordingSeconds = it.recordingSeconds + 1) }
                }
            }
        }
    }

    // Editor mutations
    fun setEditorTab(tab: EditorTab) {
        _editorState.update { it.copy(activeTab = tab) }
    }

    fun selectAdjustParam(param: AdjustParameter) {
        _editorState.update { it.copy(selectedAdjustParam = param) }
    }

    fun setComparingOriginal(comparing: Boolean) {
        _editorState.update { it.copy(isComparingOriginal = comparing) }
    }

    fun updateFilmLook(look: FilmLook) {
        _editorState.update {
            it.copy(
                recipe = it.recipe.copy(filmLook = look),
                hasChanges = true
            )
        }
    }

    fun updateLookIntensity(intensity: Float) {
        _editorState.update {
            it.copy(
                recipe = it.recipe.copy(lookIntensity = intensity.coerceIn(0f, 1f)),
                hasChanges = true
            )
        }
    }

    fun updateAdjustValue(param: AdjustParameter, value: Float) {
        _editorState.update { state ->
            val r = state.recipe
            val updated = when (param) {
                AdjustParameter.EXPOSURE -> r.copy(exposure = value)
                AdjustParameter.CONTRAST -> r.copy(contrast = value)
                AdjustParameter.WARMTH -> r.copy(warmth = value)
                AdjustParameter.SATURATION -> r.copy(saturation = value)
                AdjustParameter.HIGHLIGHTS -> r.copy(highlights = value)
                AdjustParameter.FADE -> r.copy(fade = value)
                AdjustParameter.GRAIN -> r.copy(grain = value)
                AdjustParameter.VIGNETTE -> r.copy(vignette = value)
            }
            state.copy(recipe = updated, hasChanges = true)
        }
    }

    fun updateFrameStyle(frame: FrameStyle) {
        _editorState.update {
            it.copy(
                recipe = it.recipe.copy(frameStyle = frame),
                hasChanges = true
            )
        }
    }

    fun updateDateStamp(enabled: Boolean) {
        _editorState.update {
            it.copy(
                recipe = it.recipe.copy(showDateStamp = enabled),
                hasChanges = true
            )
        }
    }

    fun updateFrameCaption(caption: String) {
        _editorState.update {
            it.copy(
                recipe = it.recipe.copy(frameCaption = caption),
                hasChanges = true
            )
        }
    }

    fun updateEditorAspect(aspect: AspectRatioPreset) {
        _editorState.update {
            it.copy(
                recipe = it.recipe.copy(aspectRatio = aspect),
                hasChanges = true
            )
        }
    }

    fun rotateEditor90() {
        _editorState.update {
            val next = (it.recipe.rotationDegrees + 90) % 360
            it.copy(recipe = it.recipe.copy(rotationDegrees = next), hasChanges = true)
        }
    }

    fun toggleFlipHorizontal() {
        _editorState.update {
            it.copy(
                recipe = it.recipe.copy(flipHorizontal = !it.recipe.flipHorizontal),
                hasChanges = true
            )
        }
    }

    fun resetRecipe() {
        _editorState.update {
            it.copy(
                recipe = EditRecipe(
                    aspectRatio = it.shot?.aspectRatio ?: AspectRatioPreset.RATIO_3_4,
                    frameCaption = it.shot?.title.orEmpty()
                ),
                hasChanges = true
            )
        }
        showToast("Edits reset to original")
    }

    fun saveEditorChanges(exportToGallery: Boolean = false) {
        val state = _editorState.value
        val shot = state.shot ?: return
        if (state.isSaving) return
        _editorState.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            val context = getApplication<Application>()
            val exif = "${shot.focalLength} · ${shot.aperture} · ${shot.shutterSpeed} · ${shot.iso}"
            val renderedFile = ImageRenderEngine.renderFinalPhoto(
                context = context,
                sourceUri = shot.sourceUri,
                recipe = state.recipe,
                exifLine = exif,
                createdAtMillis = shot.createdAtMillis,
                targetWidth = 1280
            )
            val savedShot = repository.saveEditedShot(
                shot = shot,
                recipe = state.recipe,
                renderedPath = renderedFile?.absolutePath
            )
            var savedPublic = false
            if (exportToGallery && renderedFile != null) {
                savedPublic = ImageRenderEngine.saveToSystemGallery(context, renderedFile, shot.title)
            }
            _editorState.update {
                it.copy(
                    shot = savedShot,
                    isSaving = false,
                    hasChanges = false
                )
            }
            showToast(
                when {
                    exportToGallery && savedPublic -> "Saved to Photo Library & Film Roll"
                    exportToGallery -> "Saved to Film Roll"
                    else -> "Changes saved"
                }
            )
            if (!exportToGallery) {
                _selectedShotId.value = savedShot.id
                navigateBack()
            }
        }
    }

    fun shareShot(shot: PhotoShot, recipe: EditRecipe = shot.toRecipe()) {
        viewModelScope.launch {
            val context = getApplication<Application>()
            val exif = "${shot.focalLength} · ${shot.aperture} · ${shot.shutterSpeed} · ${shot.iso}"
            val rendered = ImageRenderEngine.renderFinalPhoto(
                context = context,
                sourceUri = shot.sourceUri,
                recipe = recipe,
                exifLine = exif,
                createdAtMillis = shot.createdAtMillis,
                targetWidth = 1280
            )
            if (rendered != null) {
                ImageRenderEngine.shareFile(context, rendered, shot.title)
            } else {
                showToast("Couldn't prepare photo to share")
            }
        }
    }

    fun exportShotToGallery(shot: PhotoShot) {
        viewModelScope.launch {
            val context = getApplication<Application>()
            val exif = "${shot.focalLength} · ${shot.aperture} · ${shot.shutterSpeed} · ${shot.iso}"
            val rendered = ImageRenderEngine.renderFinalPhoto(
                context = context,
                sourceUri = shot.sourceUri,
                recipe = shot.toRecipe(),
                exifLine = exif,
                createdAtMillis = shot.createdAtMillis,
                targetWidth = 1280
            )
            if (rendered != null && ImageRenderEngine.saveToSystemGallery(context, rendered, shot.title)) {
                showToast("Saved to your photo library")
            } else {
                showToast("Couldn't save photo")
            }
        }
    }

    fun toggleFavorite(shot: PhotoShot) {
        viewModelScope.launch {
            repository.toggleFavorite(shot.id, shot.isFavorite)
        }
    }

    fun deleteShot(shot: PhotoShot) {
        viewModelScope.launch {
            repository.deleteShot(shot)
            showToast("Removed from Film Roll")
            if (_currentScreen.value == AppScreen.DETAIL) {
                navigateBack()
            }
        }
    }

    // Settings updates
    fun setDefaultGrid(mode: GridMode) {
        viewModelScope.launch { repository.setDefaultGrid(mode) }
    }

    fun setDefaultAspect(aspect: AspectRatioPreset) {
        viewModelScope.launch { repository.setDefaultAspect(aspect) }
    }

    fun setAutoOpenEditor(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoOpenEditor(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    }

    fun setShowHistogramHint(enabled: Boolean) {
        viewModelScope.launch { repository.setShowHistogramHint(enabled) }
    }
}
