package com.example.data.repository

import android.content.Context
import com.example.data.local.CadreDatabase
import com.example.data.local.SettingsStore
import com.example.data.local.ShotEntity
import com.example.data.local.toEntity
import com.example.data.local.toModel
import com.example.data.model.AspectRatioPreset
import com.example.data.model.EditRecipe
import com.example.data.model.FilmLook
import com.example.data.model.FrameStyle
import com.example.data.model.GridMode
import com.example.data.model.PhotoShot
import com.example.data.model.SampleScene
import com.example.data.model.SceneAnalysis
import com.example.data.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File

class CadreRepository(context: Context) {

    private val database = CadreDatabase.getInstance(context)
    private val dao = database.shotDao()
    private val settingsStore = SettingsStore(context)

    val allShots: Flow<List<PhotoShot>> = dao.observeAll().map { entities ->
        entities.map { it.toModel() }
    }

    val settings: Flow<UserSettings> = settingsStore.settings

    suspend fun ensureSeedData() {
        if (dao.count() > 0) return
        val now = System.currentTimeMillis()
        val hour = 3_600_000L

        val seeds = listOf(
            ShotEntity(
                title = "Morning Pour",
                location = "Nakagyo, Kyoto",
                isVideo = false,
                videoDurationSeconds = 0,
                sourceUri = "drawable:img_scene_cafe",
                renderedPath = null,
                aspectRatioName = AspectRatioPreset.RATIO_3_4.name,
                filmLookId = FilmLook.PORTRA.id,
                lookIntensity = 0.85f,
                frameStyleId = FrameStyle.GALLERY.id,
                exposure = 4f,
                contrast = 6f,
                warmth = 10f,
                saturation = -4f,
                highlights = -8f,
                fade = 12f,
                grain = 14f,
                vignette = 10f,
                showDateStamp = false,
                frameCaption = "Morning Pour · Kyoto",
                rotationDegrees = 0,
                flipHorizontal = false,
                focalLength = "35mm",
                aperture = "f/1.8",
                shutterSpeed = "1/250s",
                iso = "ISO 400",
                scanSubject = SampleScene.CAFE.initialAnalysis.subject,
                scanLight = SampleScene.CAFE.initialAnalysis.lightQuality,
                scanComposition = SampleScene.CAFE.initialAnalysis.compositionRule,
                scanRationale = SampleScene.CAFE.initialAnalysis.rationale,
                scanScore = 94,
                isFavorite = true,
                createdAtMillis = now - 2 * hour
            ),
            ShotEntity(
                title = "Limestone Arch",
                location = "Amalfi Coast",
                isVideo = false,
                videoDurationSeconds = 0,
                sourceUri = "drawable:img_scene_coast",
                renderedPath = null,
                aspectRatioName = AspectRatioPreset.RATIO_3_4.name,
                filmLookId = FilmLook.GOLD.id,
                lookIntensity = 0.90f,
                frameStyleId = FrameStyle.CONTACT.id,
                exposure = 0f,
                contrast = 8f,
                warmth = 12f,
                saturation = 6f,
                highlights = -12f,
                fade = 6f,
                grain = 12f,
                vignette = 12f,
                showDateStamp = true,
                frameCaption = "AMALFI · LATE LIGHT",
                rotationDegrees = 0,
                flipHorizontal = false,
                focalLength = "28mm",
                aperture = "f/4.0",
                shutterSpeed = "1/1000s",
                iso = "ISO 200",
                scanSubject = SampleScene.COAST.initialAnalysis.subject,
                scanLight = SampleScene.COAST.initialAnalysis.lightQuality,
                scanComposition = SampleScene.COAST.initialAnalysis.compositionRule,
                scanRationale = SampleScene.COAST.initialAnalysis.rationale,
                scanScore = 95,
                isFavorite = true,
                createdAtMillis = now - 9 * hour
            ),
            ShotEntity(
                title = "Rain Lanterns",
                location = "Gion, Kyoto",
                isVideo = true,
                videoDurationSeconds = 14,
                sourceUri = "drawable:img_scene_street",
                renderedPath = null,
                aspectRatioName = AspectRatioPreset.RATIO_3_4.name,
                filmLookId = FilmLook.CINESTILL.id,
                lookIntensity = 0.95f,
                frameStyleId = FrameStyle.FILM_STRIP.id,
                exposure = -4f,
                contrast = 12f,
                warmth = -8f,
                saturation = 4f,
                highlights = -6f,
                fade = 8f,
                grain = 20f,
                vignette = 18f,
                showDateStamp = false,
                frameCaption = "Rain Lanterns · Gion",
                rotationDegrees = 0,
                flipHorizontal = false,
                focalLength = "50mm",
                aperture = "f/1.4",
                shutterSpeed = "1/60s",
                iso = "ISO 800",
                scanSubject = SampleScene.STREET.initialAnalysis.subject,
                scanLight = SampleScene.STREET.initialAnalysis.lightQuality,
                scanComposition = SampleScene.STREET.initialAnalysis.compositionRule,
                scanRationale = SampleScene.STREET.initialAnalysis.rationale,
                scanScore = 96,
                isFavorite = false,
                createdAtMillis = now - 26 * hour
            ),
            ShotEntity(
                title = "Ochre Silence",
                location = "Oaxaca Courtyard",
                isVideo = false,
                videoDurationSeconds = 0,
                sourceUri = "drawable:img_scene_terrace",
                renderedPath = null,
                aspectRatioName = AspectRatioPreset.RATIO_4_5.name,
                filmLookId = FilmLook.MATTE_SAGE.id,
                lookIntensity = 0.78f,
                frameStyleId = FrameStyle.INSTANT.id,
                exposure = 2f,
                contrast = -4f,
                warmth = 6f,
                saturation = -6f,
                highlights = -10f,
                fade = 18f,
                grain = 12f,
                vignette = 8f,
                showDateStamp = false,
                frameCaption = "Ochre Silence, 4pm",
                rotationDegrees = 0,
                flipHorizontal = false,
                focalLength = "40mm",
                aperture = "f/2.8",
                shutterSpeed = "1/500s",
                iso = "ISO 100",
                scanSubject = SampleScene.TERRACE.initialAnalysis.subject,
                scanLight = SampleScene.TERRACE.initialAnalysis.lightQuality,
                scanComposition = SampleScene.TERRACE.initialAnalysis.compositionRule,
                scanRationale = SampleScene.TERRACE.initialAnalysis.rationale,
                scanScore = 92,
                isFavorite = false,
                createdAtMillis = now - 52 * hour
            )
        )
        dao.insertAll(seeds)
    }

    suspend fun insertCapture(
        title: String,
        location: String,
        sourceUri: String,
        isVideo: Boolean,
        videoDurationSeconds: Int,
        aspectRatio: AspectRatioPreset,
        filmLook: FilmLook,
        focalLength: String,
        aperture: String,
        shutterSpeed: String,
        iso: String,
        analysis: SceneAnalysis?
    ): PhotoShot {
        val entity = ShotEntity(
            title = title,
            location = location,
            isVideo = isVideo,
            videoDurationSeconds = videoDurationSeconds,
            sourceUri = sourceUri,
            renderedPath = null,
            aspectRatioName = aspectRatio.name,
            filmLookId = filmLook.id,
            lookIntensity = if (filmLook == FilmLook.ORIGINAL) 1f else 0.88f,
            frameStyleId = FrameStyle.NONE.id,
            exposure = 0f,
            contrast = 0f,
            warmth = 0f,
            saturation = 0f,
            highlights = 0f,
            fade = 0f,
            grain = 0f,
            vignette = 0f,
            showDateStamp = false,
            frameCaption = title,
            rotationDegrees = 0,
            flipHorizontal = false,
            focalLength = focalLength,
            aperture = aperture,
            shutterSpeed = shutterSpeed,
            iso = iso,
            scanSubject = analysis?.subject,
            scanLight = analysis?.lightQuality,
            scanComposition = analysis?.compositionRule,
            scanRationale = analysis?.rationale,
            scanScore = analysis?.let { (it.lightScore + it.compositionScore) / 2 },
            isFavorite = false,
            createdAtMillis = System.currentTimeMillis()
        )
        val id = dao.insert(entity)
        return entity.copy(id = id).toModel()
    }

    suspend fun saveEditedShot(shot: PhotoShot, recipe: EditRecipe, renderedPath: String?): PhotoShot {
        val updated = shot.copy(
            aspectRatio = recipe.aspectRatio,
            filmLook = recipe.filmLook,
            lookIntensity = recipe.lookIntensity,
            frameStyle = recipe.frameStyle,
            exposure = recipe.exposure,
            contrast = recipe.contrast,
            warmth = recipe.warmth,
            saturation = recipe.saturation,
            highlights = recipe.highlights,
            fade = recipe.fade,
            grain = recipe.grain,
            vignette = recipe.vignette,
            showDateStamp = recipe.showDateStamp,
            frameCaption = recipe.frameCaption,
            rotationDegrees = recipe.rotationDegrees,
            flipHorizontal = recipe.flipHorizontal,
            renderedPath = renderedPath ?: shot.renderedPath
        )
        dao.update(updated.toEntity())
        return updated
    }

    suspend fun toggleFavorite(id: Long, current: Boolean) {
        dao.setFavorite(id, !current)
    }

    suspend fun deleteShot(shot: PhotoShot) {
        dao.deleteById(shot.id)
        if (!shot.sourceUri.startsWith("drawable:") && !shot.sourceUri.startsWith("content://")) {
            runCatching { File(shot.sourceUri).delete() }
        }
        shot.renderedPath?.let { path ->
            runCatching { File(path).delete() }
        }
    }

    suspend fun setDefaultGrid(mode: GridMode) = settingsStore.setDefaultGrid(mode)
    suspend fun setDefaultAspect(aspect: AspectRatioPreset) = settingsStore.setDefaultAspect(aspect)
    suspend fun setAutoOpenEditor(enabled: Boolean) = settingsStore.setAutoOpenEditor(enabled)
    suspend fun setHapticsEnabled(enabled: Boolean) = settingsStore.setHapticsEnabled(enabled)
    suspend fun setShowHistogramHint(enabled: Boolean) = settingsStore.setShowHistogramHint(enabled)
}
