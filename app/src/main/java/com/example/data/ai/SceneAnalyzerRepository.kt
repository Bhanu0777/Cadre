package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.FrameRect
import com.example.data.model.SceneAnalysis
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.roundToInt

private const val TAG = "SceneAnalyzer"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class SceneAnalyzerRepository {

    private val sceneSchema = Schema.obj(
        properties = mapOf(
            "subject" to Schema.string(description = "Primary focal subject, max 6 words"),
            "lightQuality" to Schema.string(description = "Direction and mood of the light, max 8 words"),
            "lightScore" to Schema.integer(description = "Lighting quality score from 50 to 99"),
            "compositionRule" to Schema.string(description = "Strongest composition rule, e.g. Rule of Thirds or Leading Lines"),
            "compositionScore" to Schema.integer(description = "Composition score from 50 to 99"),
            "recommendedZoom" to Schema.double(description = "Target zoom multiplier between 1.0 and 2.5"),
            "frameLeft" to Schema.double(description = "Normalized left edge 0.04 to 0.45"),
            "frameTop" to Schema.double(description = "Normalized top edge 0.04 to 0.45"),
            "frameRight" to Schema.double(description = "Normalized right edge 0.55 to 0.96"),
            "frameBottom" to Schema.double(description = "Normalized bottom edge 0.55 to 0.96"),
            "moveDirection" to Schema.enumeration(
                values = listOf("LEFT", "RIGHT", "UP", "DOWN", "CLOSER", "BACK", "HOLD"),
                description = "Primary camera move to improve framing"
            ),
            "moveInstruction" to Schema.string(description = "Actionable movement tip under 10 words"),
            "shutterMoment" to Schema.string(description = "Timing cue for when to shoot, under 9 words"),
            "recommendedFilmLook" to Schema.enumeration(
                values = listOf("ORIGINAL", "PORTRA", "GOLD", "CINESTILL", "EKTACHROME", "VELVIA", "MONO", "MATTE_SAGE"),
                description = "Best analog film look matching the light and subject"
            ),
            "rationale" to Schema.string(description = "One concise editorial sentence explaining why this frame works")
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = sceneSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun analyzeScene(
        bitmap: Bitmap,
        targetAspectRatio: Float,
        onProgressPhase: (String) -> Unit
    ): SceneAnalysis {
        val scaledBitmap = scaleDownForVision(bitmap, maxEdge = 960)
        onProgressPhase("Reading light & subject…")

        val promptText = buildString {
            append("You are Cadre's editorial director of photography analyzing a live viewfinder image. ")
            append("Target frame aspect ratio is %.2f (width/height). ".format(targetAspectRatio))
            append("Identify the single strongest visual subject, read the light direction and contrast, ")
            append("recommend a balanced crop rectangle inside normalized [0..1] coordinates that removes clutter ")
            append("and elevates the shot, tell the photographer how to move and zoom, when to press the shutter, ")
            append("and which analog film stock matches the mood best. Keep every phrase crisp and poetic.")
        }

        val inputContent = content {
            image(scaledBitmap)
            text(promptText)
        }

        val rawJson = runWithFallback { model ->
            val buffer = StringBuilder()
            var switchedToComposition = false
            model.generateContentStream(inputContent).collect { chunk ->
                val text = chunk.text
                if (!text.isNullOrEmpty()) {
                    buffer.append(text)
                    if (!switchedToComposition && buffer.length > 60) {
                        switchedToComposition = true
                        onProgressPhase("Finding the frame…")
                    }
                }
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("Scene scanner returned an empty reading.")
        }

        val json = JSONObject(rawJson)
        val rect = FrameRect(
            left = json.optDouble("frameLeft", 0.08).toFloat(),
            top = json.optDouble("frameTop", 0.14).toFloat(),
            right = json.optDouble("frameRight", 0.90).toFloat(),
            bottom = json.optDouble("frameBottom", 0.88).toFloat()
        ).normalized()

        return SceneAnalysis(
            subject = json.optString("subject", "Primary focal point").trim(),
            lightQuality = json.optString("lightQuality", "Natural balanced light").trim(),
            lightScore = json.optInt("lightScore", 86).coerceIn(50, 99),
            compositionRule = json.optString("compositionRule", "Rule of Thirds").trim(),
            compositionScore = json.optInt("compositionScore", 88).coerceIn(50, 99),
            recommendedZoom = json.optDouble("recommendedZoom", 1.25).toFloat().coerceIn(1.0f, 2.5f),
            suggestedFrame = rect,
            moveDirection = json.optString("moveDirection", "HOLD").uppercase(),
            moveInstruction = json.optString("moveInstruction", "Hold steady and align subject").trim(),
            shutterMoment = json.optString("shutterMoment", "Balanced light — ready to capture").trim(),
            recommendedFilmLook = json.optString("recommendedFilmLook", "PORTRA").uppercase(),
            rationale = json.optString("rationale", "Strong separation between subject and background.").trim()
        )
    }

    private fun scaleDownForVision(source: Bitmap, maxEdge: Int): Bitmap {
        val largest = max(source.width, source.height)
        if (largest <= maxEdge) return source
        val scale = maxEdge.toFloat() / largest.toFloat()
        val width = (source.width * scale).roundToInt().coerceAtLeast(64)
        val height = (source.height * scale).roundToInt().coerceAtLeast(64)
        return Bitmap.createScaledBitmap(source, width, height, true)
    }
}
