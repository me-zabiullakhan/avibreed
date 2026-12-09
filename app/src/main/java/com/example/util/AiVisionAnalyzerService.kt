package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import com.example.domain.AvianGeneticsEngine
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

sealed interface AiVisionUiState<out T> {
    data object Idle : AiVisionUiState<Nothing>
    data object Loading : AiVisionUiState<Nothing>
    data class Success<T>(val result: T, val imagePath: String = "") : AiVisionUiState<T>
    data class Error(val message: String) : AiVisionUiState<Nothing>
}

data class BirdPhotoAnalysisResult(
    val detectedSpecies: String,
    val probableMorph: String,
    val visualTraits: List<String>,
    val matchedCatalogGenes: List<String>,
    val plumageAndBeakNotes: String,
    val wellnessObservations: String,
    val confidenceLevel: String,
)

data class EggCandlingAnalysisResult(
    val suggestedResult: String, // "Fertile", "Infertile", "Uncertain"
    val incubationStage: String,
    val vascularityDetail: String,
    val recommendedAction: String,
    val confidenceLevel: String,
)

object AiVisionAnalyzerService {
    private const val TAG = "AiVisionAnalyzerService"
    private const val PRIMARY_MODEL = "gemini-4-hydrogen"
    private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
    private const val PRIMARY_TIMEOUT_MS = 25_000L
    private const val FALLBACK_TIMEOUT_MS = 35_000L
    private const val MAX_IMAGE_DIM = 1024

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

    private val birdAnalysisSchema = Schema.obj(
        properties = mapOf(
            "detectedSpecies" to Schema.string(description = "Detected avian species name, e.g. Zebra Finch, Budgerigar, Cockatiel, Lovebirds"),
            "probableMorph" to Schema.string(description = "Concise compound color/mutation name visible in the plumage"),
            "visualTraits" to Schema.array(
                items = Schema.string(),
                description = "Individual visual mutation traits observed (e.g. Black Cheek, Fawn, Pied, Blue, Whiteface, Lutino)"
            ),
            "plumageAndBeakNotes" to Schema.string(description = "Concise observations on feather quality, cheek/breast/wing markings, beak, and eye rings"),
            "wellnessObservations" to Schema.string(description = "Objective visual posture, feather condition, beak/cere neatness, and alert note if any issue appears"),
            "confidenceLevel" to Schema.enumeration(
                values = listOf("High", "Medium", "Low"),
                description = "Visual certainty based on image clarity and framing"
            )
        )
    )

    private val eggCandlingSchema = Schema.obj(
        properties = mapOf(
            "suggestedResult" to Schema.enumeration(
                values = listOf("Fertile", "Infertile", "Uncertain"),
                description = "Suggested candling fertility verdict"
            ),
            "incubationStage" to Schema.string(description = "Estimated embryo growth stage (e.g. Early vascular spidering Day 3-5, Active dark embryo Day 8-12, Clear yolk, Air cell drawdown)"),
            "vascularityDetail" to Schema.string(description = "What blood vessels, dark embryo shadow, air cell, or glowing clear yolk are visible"),
            "recommendedAction" to Schema.string(description = "Practical next step for the breeder (e.g. Keep incubating, Re-candle in 3 days, Remove if still clear after Day 7)"),
            "confidenceLevel" to Schema.enumeration(
                values = listOf("High", "Medium", "Low"),
                description = "Visual certainty based on candling lighting and focus"
            )
        )
    )

    private fun birdConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = birdAnalysisSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun eggConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = eggCandlingSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryBirdModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = birdConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackBirdModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = birdConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primaryEggModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = eggConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackEggModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = eggConfig(ThinkingLevel.MINIMAL)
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

    private fun formatAiError(e: Exception, fallback: String): String {
        val raw = e.localizedMessage?.trim().orEmpty()
        val lower = raw.lowercase()
        val isAccessDenied = "access denied" in lower ||
            "permission denied" in lower ||
            "app check" in lower ||
            NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(lower) && ("403" in lower || "401" in lower)
        return if (isAccessDenied) {
            "Firebase AI Logic access denied ($raw). Enable Firebase AI Logic & App Check in Firebase setup for this project to use AI Photo Check."
        } else {
            raw.ifBlank { fallback }
        }
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary vision model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary vision model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun analyzeBirdPhoto(
        context: Context,
        imageUri: Uri? = null,
        imagePath: String? = null,
        speciesHint: String = "",
    ): Result<Pair<BirdPhotoAnalysisResult, String>> {
        val loaded = withContext(Dispatchers.IO) {
            loadScaledBitmap(context, imageUri, imagePath)
        } ?: return Result.failure(IllegalArgumentException("Unable to load the selected bird photo."))

        val (bitmap, resolvedPath) = loaded
        return try {
            val speciesGuide = if (speciesHint.isNotBlank()) {
                val genes = AvianGeneticsEngine.genesForSpecies(speciesHint).joinToString(", ") { it.name }
                "Species hint: $speciesHint. Known genetic traits for this species: $genes."
            } else {
                "Identify the companion/aviary bird species and visible color mutations."
            }
            val promptText = """
                You are an expert avian genetics and husbandry specialist inspecting a photo of a pet or breeding bird.
                $speciesGuide
                Return strictly structured JSON describing the bird's probable species, compound morph name, individual visual mutation traits (matching standard avian genetics naming where applicable), plumage & beak observations, and visual wellness signs (feather neatness, posture, eyes, beak/cere). Do not fabricate clinical diagnoses; note clearly if lighting/angle limits certainty.
            """.trimIndent()

            val jsonText = runWithFallback(primaryBirdModel, fallbackBirdModel) { model ->
                val input = content {
                    image(bitmap)
                    text(promptText)
                }
                val buffer = StringBuilder()
                model.generateContentStream(input).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }

            if (jsonText.isBlank()) {
                return Result.failure(IllegalStateException("AI returned an empty analysis."))
            }

            val root = JSONObject(jsonText)
            val detectedSpecies = root.optString("detectedSpecies").trim().ifBlank { speciesHint.ifBlank { "Companion Bird" } }
            val probableMorph = root.optString("probableMorph").trim().ifBlank { "Normal / Wild Type" }
            val traitsJson = root.optJSONArray("visualTraits")
            val rawTraits = buildList {
                if (traitsJson != null) {
                    for (i in 0 until traitsJson.length()) {
                        val t = traitsJson.optString(i).trim()
                        if (t.isNotBlank()) add(t)
                    }
                }
            }
            val plumageNotes = root.optString("plumageAndBeakNotes").trim()
            val wellnessNotes = root.optString("wellnessObservations").trim()
            val confidence = root.optString("confidenceLevel").trim().ifBlank { "Medium" }

            val matchedCatalogGenes = matchToCatalogGenes(
                speciesName = speciesHint.ifBlank { detectedSpecies },
                rawTraits = rawTraits + probableMorph
            )

            Result.success(
                BirdPhotoAnalysisResult(
                    detectedSpecies = detectedSpecies,
                    probableMorph = probableMorph,
                    visualTraits = rawTraits,
                    matchedCatalogGenes = matchedCatalogGenes,
                    plumageAndBeakNotes = plumageNotes,
                    wellnessObservations = wellnessNotes,
                    confidenceLevel = confidence
                ) to resolvedPath
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Bird photo analysis timed out", e)
            Result.failure(Exception("Bird photo analysis timed out. Please check your connection and try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Bird photo analysis failed", e)
            Result.failure(Exception(formatAiError(e, "Failed to analyze bird photo.")))
        } finally {
            bitmap.recycle()
        }
    }

    suspend fun analyzeEggCandlingPhoto(
        context: Context,
        imageUri: Uri? = null,
        imagePath: String? = null,
        speciesHint: String = "",
        daysIncubated: Long? = null,
    ): Result<Pair<EggCandlingAnalysisResult, String>> {
        val loaded = withContext(Dispatchers.IO) {
            loadScaledBitmap(context, imageUri, imagePath)
        } ?: return Result.failure(IllegalArgumentException("Unable to load the selected candling photo."))

        val (bitmap, resolvedPath) = loaded
        return try {
            val contextLines = buildString {
                if (speciesHint.isNotBlank()) append("Species: $speciesHint. ")
                if (daysIncubated != null && daysIncubated >= 0L) append("Days since laying: $daysIncubated days.")
            }
            val promptText = """
                You are an avian incubation and egg candling specialist.
                Analyze this candled egg photo carefully. $contextLines
                Classify suggestedResult strictly as "Fertile", "Infertile", or "Uncertain".
                Look for radiating blood vessel spidering, dark embryo spot, air cell definition, or a completely clear glowing yolk.
                If image clarity or darkness makes it ambiguous, choose "Uncertain" and advise re-candling rather than guessing.
            """.trimIndent()

            val jsonText = runWithFallback(primaryEggModel, fallbackEggModel) { model ->
                val input = content {
                    image(bitmap)
                    text(promptText)
                }
                val buffer = StringBuilder()
                model.generateContentStream(input).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }

            if (jsonText.isBlank()) {
                return Result.failure(IllegalStateException("AI returned an empty candling analysis."))
            }

            val root = JSONObject(jsonText)
            val suggested = root.optString("suggestedResult").trim().takeIf {
                it in listOf("Fertile", "Infertile", "Uncertain")
            } ?: "Uncertain"
            val stage = root.optString("incubationStage").trim()
            val vascularity = root.optString("vascularityDetail").trim()
            val action = root.optString("recommendedAction").trim()
            val confidence = root.optString("confidenceLevel").trim().ifBlank { "Medium" }

            Result.success(
                EggCandlingAnalysisResult(
                    suggestedResult = suggested,
                    incubationStage = stage,
                    vascularityDetail = vascularity,
                    recommendedAction = action,
                    confidenceLevel = confidence
                ) to resolvedPath
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Egg candling analysis timed out", e)
            Result.failure(Exception("Egg candling analysis timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Egg candling analysis failed", e)
            Result.failure(Exception(formatAiError(e, "Failed to analyze candling photo.")))
        } finally {
            bitmap.recycle()
        }
    }

    internal fun matchToCatalogGenes(speciesName: String, rawTraits: List<String>): List<String> {
        val catalog = AvianGeneticsEngine.genesForSpecies(speciesName)
        if (catalog.isEmpty() || rawTraits.isEmpty()) return emptyList()
        val combined = rawTraits.joinToString(" ").lowercase()
        val matched = mutableListOf<String>()
        for (gene in catalog) {
            val gLower = gene.name.lowercase()
            val baseName = gLower.substringBefore("(").trim()
            val hit = rawTraits.any { t ->
                val tl = t.trim().lowercase()
                tl == gLower || tl == gene.id.lowercase() ||
                    (baseName.length >= 4 && (tl.contains(baseName) || baseName.contains(tl)))
            } || (baseName.length >= 4 && combined.contains(baseName))
            if (hit) matched.add(gene.name)
        }
        return matched.distinct()
    }

    private fun loadScaledBitmap(
        context: Context,
        imageUri: Uri?,
        imagePath: String?,
    ): Pair<Bitmap, String>? {
        return runCatching {
            val resolvedFile = imagePath?.takeIf { it.isNotBlank() }?.let { PhotoStorageHelper.resolvePhotoFile(it) }
            val (rawBmp, orientation, storedPath) = when {
                resolvedFile != null -> {
                    val orient = runCatching {
                        ExifInterface(resolvedFile.absolutePath).getAttributeInt(
                            ExifInterface.TAG_ORIENTATION,
                            ExifInterface.ORIENTATION_NORMAL
                        )
                    }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
                    val bmp = decodeSampledFromFile(resolvedFile.absolutePath, MAX_IMAGE_DIM) ?: return null
                    Triple(bmp, orient, resolvedFile.absolutePath)
                }
                imageUri != null -> {
                    val savedPath = PhotoStorageHelper.savePickedPhoto(context, imageUri).orEmpty()
                    if (savedPath.isNotBlank()) {
                        val bmp = decodeSampledFromFile(savedPath, MAX_IMAGE_DIM) ?: return null
                        Triple(bmp, ExifInterface.ORIENTATION_NORMAL, savedPath)
                    } else {
                        val orient = runCatching {
                            context.contentResolver.openInputStream(imageUri)?.use { s ->
                                ExifInterface(s).getAttributeInt(
                                    ExifInterface.TAG_ORIENTATION,
                                    ExifInterface.ORIENTATION_NORMAL
                                )
                            } ?: ExifInterface.ORIENTATION_NORMAL
                        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
                        val bmp = context.contentResolver.openInputStream(imageUri)?.use { s ->
                            BitmapFactory.decodeStream(s)
                        } ?: return null
                        Triple(bmp, orient, "")
                    }
                }
                else -> return null
            }

            val rotated = rotateIfNeeded(rawBmp, orientation)
            if (rotated !== rawBmp) rawBmp.recycle()

            val finalBmp = if (rotated.width > MAX_IMAGE_DIM || rotated.height > MAX_IMAGE_DIM) {
                val ratio = minOf(MAX_IMAGE_DIM.toFloat() / rotated.width, MAX_IMAGE_DIM.toFloat() / rotated.height)
                val scaled = Bitmap.createScaledBitmap(
                    rotated,
                    (rotated.width * ratio).toInt().coerceAtLeast(1),
                    (rotated.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
                if (scaled !== rotated) rotated.recycle()
                scaled
            } else {
                rotated
            }
            finalBmp to storedPath
        }.getOrNull()
    }

    private fun decodeSampledFromFile(path: String, maxDim: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        var sample = 1
        while (bounds.outWidth / sample > maxDim * 2 || bounds.outHeight / sample > maxDim * 2) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeFile(path, opts)
    }

    private fun rotateIfNeeded(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}
