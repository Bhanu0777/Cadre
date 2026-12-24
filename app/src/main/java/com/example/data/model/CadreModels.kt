package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

enum class AppScreen {
    CAMERA,
    ROLL,
    LOOKS,
    EDITOR,
    DETAIL
}

enum class CaptureMode(val label: String) {
    PHOTO("PHOTO"),
    VIDEO("VIDEO")
}

enum class AspectRatioPreset(val label: String, val ratio: Float) {
    RATIO_4_5("4:5", 4f / 5f),
    RATIO_3_4("3:4", 3f / 4f),
    RATIO_1_1("1:1", 1f),
    RATIO_16_9("16:9", 16f / 9f),
    RATIO_CINEMA("2.39:1", 2.39f)
}

enum class GridMode(val label: String) {
    OFF("Off"),
    THIRDS("Thirds"),
    GOLDEN("Golden"),
    DIAGONALS("Cross")
}

enum class FilmLook(
    val id: String,
    val displayName: String,
    val shortCode: String,
    val subtitle: String,
    val characteristic: String,
    val warmth: Float,
    val contrast: Float,
    val saturation: Float,
    val fade: Float,
    val grain: Float,
    val vignette: Float,
    val tintRed: Float = 0f,
    val tintGreen: Float = 0f,
    val tintBlue: Float = 0f
) {
    ORIGINAL(
        id = "ORIGINAL",
        displayName = "Natural",
        shortCode = "RAW",
        subtitle = "Clean sensor baseline",
        characteristic = "True-to-life color balance with zero emulation.",
        warmth = 0f, contrast = 0f, saturation = 0f, fade = 0f, grain = 0f, vignette = 0f
    ),
    PORTRA(
        id = "PORTRA",
        displayName = "Portra 400",
        shortCode = "P400",
        subtitle = "Warm skin & creamy light",
        characteristic = "Soft golden highlights with gently lifted shadows and delicate grain.",
        warmth = 18f, contrast = -6f, saturation = -8f, fade = 16f, grain = 18f, vignette = 12f,
        tintRed = 6f, tintGreen = 2f, tintBlue = -4f
    ),
    GOLD(
        id = "GOLD",
        displayName = "Gold 200",
        shortCode = "G200",
        subtitle = "Sun-drenched nostalgia",
        characteristic = "Rich amber midtones built for golden hour architecture and coastlines.",
        warmth = 32f, contrast = 10f, saturation = 14f, fade = 10f, grain = 22f, vignette = 16f,
        tintRed = 10f, tintGreen = 4f, tintBlue = -10f
    ),
    CINESTILL(
        id = "CINESTILL",
        displayName = "Cine 800T",
        shortCode = "800T",
        subtitle = "Tungsten dusk & teal",
        characteristic = "Cool slate shadows contrasted against warm glowing lantern highlights.",
        warmth = -22f, contrast = 18f, saturation = 6f, fade = 8f, grain = 30f, vignette = 24f,
        tintRed = -8f, tintGreen = 4f, tintBlue = 14f
    ),
    EKTACHROME(
        id = "EKTACHROME",
        displayName = "Ekta E100",
        shortCode = "E100",
        subtitle = "Crisp editorial slide",
        characteristic = "Vivid azure blues, micro-contrast clarity, and clean neutral whites.",
        warmth = -8f, contrast = 22f, saturation = 18f, fade = 0f, grain = 10f, vignette = 14f,
        tintRed = -2f, tintGreen = 0f, tintBlue = 8f
    ),
    VELVIA(
        id = "VELVIA",
        displayName = "Velvia 50",
        shortCode = "V50",
        subtitle = "Lush saturated drama",
        characteristic = "Deep velvet blacks and saturated foliage for sunlit landscapes.",
        warmth = 10f, contrast = 28f, saturation = 34f, fade = 0f, grain = 8f, vignette = 18f,
        tintRed = 4f, tintGreen = 2f, tintBlue = 2f
    ),
    MONO(
        id = "MONO",
        displayName = "Tri-X 400",
        shortCode = "TX400",
        subtitle = "Silver-gelatin monochrome",
        characteristic = "Punchy classic black & white with tactile analog silver grain.",
        warmth = 0f, contrast = 32f, saturation = -100f, fade = 14f, grain = 36f, vignette = 22f
    ),
    MATTE_SAGE(
        id = "MATTE_SAGE",
        displayName = "Matte Sage",
        shortCode = "MS04",
        subtitle = "Quiet editorial calm",
        characteristic = "Low-contrast muted earth tones inspired by print monographs.",
        warmth = 8f, contrast = -14f, saturation = -24f, fade = 26f, grain = 16f, vignette = 10f,
        tintRed = -2f, tintGreen = 6f, tintBlue = -2f
    );

    companion object {
        fun fromId(id: String?): FilmLook =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: ORIGINAL
    }
}

enum class FrameStyle(val id: String, val label: String, val caption: String) {
    NONE("NONE", "None", "Full bleed"),
    GALLERY("GALLERY", "Gallery", "Museum ivory mat"),
    INSTANT("INSTANT", "Instant", "Classic film border"),
    FILM_STRIP("FILM_STRIP", "35mm", "Sprocket film edge"),
    CONTACT("CONTACT", "Contact", "EXIF print margin"),
    SPLIT_MAT("SPLIT_MAT", "Obsidian", "Darkroom mount");

    companion object {
        fun fromId(id: String?): FrameStyle =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: NONE
    }
}

enum class SampleScene(
    val id: String,
    val title: String,
    val location: String,
    @param:DrawableRes val drawableRes: Int,
    val focalLength: String,
    val aperture: String,
    val shutterSpeed: String,
    val iso: String,
    val defaultLook: FilmLook,
    val defaultFrame: FrameStyle,
    val initialAnalysis: SceneAnalysis
) {
    CAFE(
        id = "scene_cafe",
        title = "Morning Pour",
        location = "Nakagyo, Kyoto",
        drawableRes = R.drawable.img_scene_cafe,
        focalLength = "35mm",
        aperture = "f/1.8",
        shutterSpeed = "1/250s",
        iso = "ISO 400",
        defaultLook = FilmLook.PORTRA,
        defaultFrame = FrameStyle.GALLERY,
        initialAnalysis = SceneAnalysis(
            subject = "Speckled ceramic cup & window shadow",
            lightQuality = "Directional warm morning key light",
            lightScore = 94,
            compositionRule = "Rule of Thirds · Diagonal lead",
            compositionScore = 91,
            recommendedZoom = 1.25f,
            suggestedFrame = FrameRect(0.08f, 0.24f, 0.88f, 0.90f),
            moveDirection = "LEFT",
            moveInstruction = "Drift slightly left to align cup on intersection",
            shutterMoment = "Shadows crisp — shoot before glare shifts",
            recommendedFilmLook = "PORTRA",
            rationale = "Window slats draw the eye straight from the walnut edge to the ceramic cup."
        )
    ),
    COAST(
        id = "scene_coast",
        title = "Limestone Arch",
        location = "Amalfi Coast",
        drawableRes = R.drawable.img_scene_coast,
        focalLength = "28mm",
        aperture = "f/4.0",
        shutterSpeed = "1/1000s",
        iso = "ISO 200",
        defaultLook = FilmLook.GOLD,
        defaultFrame = FrameStyle.CONTACT,
        initialAnalysis = SceneAnalysis(
            subject = "Coastal sea framed by natural stone arch",
            lightQuality = "Late golden hour backlight with soft haze",
            lightScore = 92,
            compositionRule = "Frame within a Frame",
            compositionScore = 95,
            recommendedZoom = 1.15f,
            suggestedFrame = FrameRect(0.06f, 0.14f, 0.94f, 0.86f),
            moveDirection = "UP",
            moveInstruction = "Lift camera slightly to balance horizon inside arch",
            shutterMoment = "Peak golden rim light on stone cliff",
            recommendedFilmLook = "GOLD",
            rationale = "The rugged limestone arch creates rich dark borders around the glowing sea."
        )
    ),
    STREET(
        id = "scene_street",
        title = "Rain Lanterns",
        location = "Gion, Kyoto",
        drawableRes = R.drawable.img_scene_street,
        focalLength = "50mm",
        aperture = "f/1.4",
        shutterSpeed = "1/60s",
        iso = "ISO 800",
        defaultLook = FilmLook.CINESTILL,
        defaultFrame = FrameStyle.FILM_STRIP,
        initialAnalysis = SceneAnalysis(
            subject = "Solitary walker along wet cobblestones",
            lightQuality = "Mixed tungsten lantern & cool dusk ambient",
            lightScore = 89,
            compositionRule = "One-Point Leading Lines",
            compositionScore = 96,
            recommendedZoom = 1.45f,
            suggestedFrame = FrameRect(0.14f, 0.22f, 0.86f, 0.88f),
            moveDirection = "CLOSER",
            moveInstruction = "Zoom to 1.5x to isolate figure between lanterns",
            shutterMoment = "Steady hands — hold breath for 1/60s",
            recommendedFilmLook = "CINESTILL",
            rationale = "Wet stone reflections pull warm amber into the deep cyan shadows."
        )
    ),
    TERRACE(
        id = "scene_terrace",
        title = "Ochre Silence",
        location = "Oaxaca Courtyard",
        drawableRes = R.drawable.img_scene_terrace,
        focalLength = "40mm",
        aperture = "f/2.8",
        shutterSpeed = "1/500s",
        iso = "ISO 100",
        defaultLook = FilmLook.MATTE_SAGE,
        defaultFrame = FrameStyle.INSTANT,
        initialAnalysis = SceneAnalysis(
            subject = "Olive branch shadow & stone bench",
            lightQuality = "Hard afternoon sunlight across warm stucco",
            lightScore = 93,
            compositionRule = "Negative Space · Geometry",
            compositionScore = 90,
            recommendedZoom = 1.2f,
            suggestedFrame = FrameRect(0.05f, 0.18f, 0.88f, 0.86f),
            moveDirection = "RIGHT",
            moveInstruction = "Pan slightly right to anchor the arched doorway",
            shutterMoment = "Clean leaf shadows across plaster wall",
            recommendedFilmLook = "MATTE_SAGE",
            rationale = "Balancing the sunlit clay wall with the shaded arch creates quiet tension."
        )
    )
}

data class FrameRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = (right - left).coerceAtLeast(0.12f)
    val height: Float get() = (bottom - top).coerceAtLeast(0.12f)
    val centerX: Float get() = (left + right) / 2f
    val centerY: Float get() = (top + bottom) / 2f

    fun normalized(): FrameRect {
        val l = left.coerceIn(0.02f, 0.88f)
        val t = top.coerceIn(0.02f, 0.88f)
        val r = right.coerceIn(l + 0.12f, 0.98f)
        val b = bottom.coerceIn(t + 0.12f, 0.98f)
        return FrameRect(l, t, r, b)
    }
}

data class SceneAnalysis(
    val subject: String,
    val lightQuality: String,
    val lightScore: Int,
    val compositionRule: String,
    val compositionScore: Int,
    val recommendedZoom: Float,
    val suggestedFrame: FrameRect,
    val moveDirection: String,
    val moveInstruction: String,
    val shutterMoment: String,
    val recommendedFilmLook: String,
    val rationale: String
)

data class EditRecipe(
    val filmLook: FilmLook = FilmLook.ORIGINAL,
    val lookIntensity: Float = 1f,
    val exposure: Float = 0f,
    val contrast: Float = 0f,
    val warmth: Float = 0f,
    val saturation: Float = 0f,
    val highlights: Float = 0f,
    val fade: Float = 0f,
    val grain: Float = 0f,
    val vignette: Float = 0f,
    val frameStyle: FrameStyle = FrameStyle.NONE,
    val aspectRatio: AspectRatioPreset = AspectRatioPreset.RATIO_3_4,
    val showDateStamp: Boolean = false,
    val frameCaption: String = "",
    val rotationDegrees: Int = 0,
    val flipHorizontal: Boolean = false
)

enum class AdjustParameter(
    val label: String,
    val min: Float,
    val max: Float
) {
    EXPOSURE("Exposure", -100f, 100f),
    CONTRAST("Contrast", -100f, 100f),
    WARMTH("Warmth", -100f, 100f),
    SATURATION("Saturation", -100f, 100f),
    HIGHLIGHTS("Highlights", -100f, 100f),
    FADE("Fade", 0f, 100f),
    GRAIN("Grain", 0f, 100f),
    VIGNETTE("Vignette", 0f, 100f)
}

enum class EditorTab(val label: String) {
    LOOKS("Looks"),
    ADJUST("Adjust"),
    FRAMES("Frames"),
    CROP("Crop")
}

enum class RollFilter(val label: String) {
    ALL("All"),
    PHOTOS("Photos"),
    VIDEOS("Videos"),
    FAVORITES("Favorites")
}

data class PhotoShot(
    val id: Long,
    val title: String,
    val location: String,
    val isVideo: Boolean,
    val videoDurationSeconds: Int,
    val sourceUri: String, // "drawable:img_scene_cafe" or absolute file path
    val renderedPath: String?, // saved rendered bitmap path if exported
    val aspectRatio: AspectRatioPreset,
    val filmLook: FilmLook,
    val lookIntensity: Float,
    val frameStyle: FrameStyle,
    val exposure: Float,
    val contrast: Float,
    val warmth: Float,
    val saturation: Float,
    val highlights: Float,
    val fade: Float,
    val grain: Float,
    val vignette: Float,
    val showDateStamp: Boolean,
    val frameCaption: String,
    val rotationDegrees: Int,
    val flipHorizontal: Boolean,
    val focalLength: String,
    val aperture: String,
    val shutterSpeed: String,
    val iso: String,
    val scanSubject: String?,
    val scanLight: String?,
    val scanComposition: String?,
    val scanRationale: String?,
    val scanScore: Int?,
    val isFavorite: Boolean,
    val createdAtMillis: Long
) {
    fun toRecipe(): EditRecipe = EditRecipe(
        filmLook = filmLook,
        lookIntensity = lookIntensity,
        exposure = exposure,
        contrast = contrast,
        warmth = warmth,
        saturation = saturation,
        highlights = highlights,
        fade = fade,
        grain = grain,
        vignette = vignette,
        frameStyle = frameStyle,
        aspectRatio = aspectRatio,
        showDateStamp = showDateStamp,
        frameCaption = frameCaption,
        rotationDegrees = rotationDegrees,
        flipHorizontal = flipHorizontal
    )
}

data class UserSettings(
    val defaultGrid: GridMode = GridMode.THIRDS,
    val defaultAspectRatio: AspectRatioPreset = AspectRatioPreset.RATIO_3_4,
    val autoOpenEditor: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val showHistogramHint: Boolean = true
)

sealed interface ScanUiState {
    data object Idle : ScanUiState
    data class Scanning(val phaseLabel: String) : ScanUiState
    data class Ready(val analysis: SceneAnalysis) : ScanUiState
    data class Error(val message: String) : ScanUiState
}
