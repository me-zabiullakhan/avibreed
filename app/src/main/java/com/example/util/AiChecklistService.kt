package com.example.util

import android.util.Log
import com.example.domain.BreedingAnalytics
import com.example.viewmodel.AviaryWorkspaceData
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class AiChecklistItem(
    val title: String,
    val message: String,
    val priority: String,
    val actionCategory: String,
)

object AiChecklistService {
    private const val TAG = "AiChecklistService"

    private val checklistSchema = Schema.obj(
        properties = mapOf(
            "items" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Short actionable notification title (max 65 chars)"),
                        "message" to Schema.string(description = "Specific checklist guidance referencing actual flock, egg, chick, or weather data"),
                        "priority" to Schema.enumeration(
                            values = listOf("Urgent", "High", "Medium", "Low"),
                            description = "Urgency of this item"
                        ),
                        "actionCategory" to Schema.enumeration(
                            values = listOf("Breeding", "Incubation", "Health", "Inventory", "Weather", "Animals"),
                            description = "Operational category"
                        )
                    )
                ),
                description = "4 to 6 prioritized daily aviary checklist items"
            )
        )
    )

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = checklistSchema
            }
        )
    }

    suspend fun generateDailyChecklist(
        data: AviaryWorkspaceData,
        weather: WeatherAirInfo?,
    ): Result<List<AiChecklistItem>> {
        return try {
            val today = BreedingAnalytics.todayIso()
            val prompt = buildPrompt(data, weather, today)
            val response = withTimeout(60_000L) {
                model.generateContent(prompt)
            }
            val rawJson = response.text ?: throw IllegalStateException("AI returned an empty checklist.")
            val root = JSONObject(rawJson)
            val arr = root.getJSONArray("items")
            val parsed = buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val title = obj.optString("title").trim().take(110)
                    val message = obj.optString("message").trim().take(480)
                    val priority = obj.optString("priority", "Medium")
                    val actionCategory = obj.optString("actionCategory", "Breeding")
                    if (title.isNotBlank() && message.isNotBlank()) {
                        add(
                            AiChecklistItem(
                                title = title,
                                message = message,
                                priority = priority,
                                actionCategory = actionCategory
                            )
                        )
                    }
                }
            }
            if (parsed.isEmpty()) {
                Result.failure(IllegalStateException("AI generated zero actionable checklist items."))
            } else {
                Result.success(parsed)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI checklist generation timed out", e)
            Result.failure(Exception("AI checklist generation timed out after 60 seconds. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI checklist generation failed", e)
            Result.failure(Exception(e.localizedMessage ?: "Failed to generate AI checklist."))
        }
    }

    private fun buildPrompt(
        data: AviaryWorkspaceData,
        weather: WeatherAirInfo?,
        today: String,
    ): String {
        val activeBirds = data.birds.filter { !it.archived }
        val activePairs = data.pairs.filter { it.status in listOf("Newly Paired", "Bonding", "Breeding") }
        val incubatingEggs = data.eggs.filter {
            it.status in listOf("Incubation", "Newly Laid", "Under Observation", "Fertile", "Incubating") &&
                it.chickId.isBlank() &&
                it.actualHatchDate.isBlank()
        }
        val dueTodayEggs = incubatingEggs.filter { it.expectedHatchDate == today }
        val overdueEggs = incubatingEggs.filter { it.expectedHatchDate.isNotBlank() && it.expectedHatchDate < today }
        val youngChicks = data.chicks.filter { it.status in listOf("Newly Hatched", "Hand Feeding", "Weaning") }
        val unbandedChicks = youngChicks.filter { it.ringNumber.isBlank() }
        val quarantinedCount = data.healthRecords.count { it.quarantined && it.recoveryStatus != "Recovered" }
        val lowStock = data.inventory.filter { it.isLowStock }.map { "${it.productName} (${it.quantity} ${it.unit})" }
        val openTasks = data.tasks.filter { !it.completed }.take(6).map { "${it.title} (due ${it.dueDate}, ${it.priority})" }
        val animalsCount = data.animals.count { !it.archived }

        val weatherText = if (weather != null) {
            "${weather.locationName}: ${weather.temperatureC.toInt()}C (${weather.conditionLabel}), " +
                "Humidity ${weather.humidityPct}%, Rain prob ${weather.rainChancePct}%, " +
                "AQI ${weather.aqiValue} (${weather.aqiLabel})"
        } else {
            "Local weather unavailable"
        }

        return """
            You are an avian & pet aviary care specialist assisting "${data.activeAviary?.name ?: "My Aviary"}" on $today.
            Generate 4 to 6 concise, practical daily checklist notifications tailored to this real aviary state:
            - Active birds: ${activeBirds.size}; Companion animals: $animalsCount
            - Active breeding pairs: ${activePairs.size} (${activePairs.take(4).joinToString { it.pairCode }})
            - Incubating/active eggs: ${incubatingEggs.size}; Due today: ${dueTodayEggs.size}; Overdue: ${overdueEggs.size}
            - Young chicks: ${youngChicks.size}; Chicks needing rings: ${unbandedChicks.size}
            - Quarantined/treatment subjects: $quarantinedCount
            - Low stock supplies: ${if (lowStock.isEmpty()) "None" else lowStock.joinToString()}
            - Open tasks: ${if (openTasks.isEmpty()) "None" else openTasks.joinToString()}
            - Current local weather & air: $weatherText
            Prioritize hatch-day checks, chick banding/hand-feeding, quarantine checks, weather-specific aviary protection, and restocking.
        """.trimIndent()
    }
}
