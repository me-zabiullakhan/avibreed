package com.example.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.domain.BreedingAnalytics
import com.example.viewmodel.AviaryWorkspaceData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

data class SmartDailyCandidate(
    val signature: String,
    val title: String,
    val message: String,
    val category: String = "Smart Daily",
    val priority: String = "Medium",
)

object EssentialAlertManager {
    private const val PREFS_NAME = "avibreed_essential_alerts"
    private const val KEY_ENABLED = "essential_alerts_enabled"
    private const val KEY_SNAPSHOT = "aviary_snapshot_json"
    private const val KEY_LAST_TEMP_C = "last_ambient_temp_c"
    private const val KEY_LAST_ALERT_TYPE = "last_alert_type"
    private const val KEY_LAST_ALERT_AT = "last_alert_at_ms"
    private const val REQUEST_CODE = 77_350
    private const val INTERVAL_MILLIS = 3 * 3_600_000L + 30 * 60_000L // 3.5 hours (3–4h window)
    const val MAX_DAILY_ESSENTIAL_ALERTS = 5

    fun buildSmartDailyAlerts(
        data: AviaryWorkspaceData,
        weatherInfo: WeatherAirInfo?,
    ): List<SmartDailyCandidate> {
        val today = BreedingAnalytics.todayIso()
        val aviaryName = data.activeAviary?.name?.ifBlank { "Aviary" } ?: "Aviary"
        val hatchedEggIds = data.chicks.mapNotNull { it.eggId.takeIf(String::isNotBlank) }.toSet()
        val list = mutableListOf<SmartDailyCandidate>()

        val hatchDue = data.eggs.filter { egg ->
            val st = egg.status.trim().lowercase()
            st in setOf("incubation", "incubating", "fertile", "newly laid") &&
                egg.actualHatchDate.isBlank() &&
                egg.chickId.isBlank() &&
                egg.id !in hatchedEggIds &&
                (BreedingAnalytics.daysBetween(today, egg.expectedHatchDate) ?: 99L) in -2L..2L
        }
        if (hatchDue.isNotEmpty()) {
            val sample = hatchDue.take(3).joinToString(", ") { "Egg ${it.eggNumber}" }
            list += SmartDailyCandidate(
                signature = "hatch_$today",
                title = "Hatch Watch · ${hatchDue.size} Egg(s) Due",
                message = "$sample nearing hatch window. Verify nest moisture, lockdown humidity, and avoid disturbing sitting parents.",
                category = "Smart Daily",
                priority = "High"
            )
        }

        val candlingDue = data.eggs.filter { egg ->
            val st = egg.status.trim().lowercase()
            val pendingCandle = egg.candlingResult.isBlank() ||
                egg.candlingResult.equals("Pending", ignoreCase = true) ||
                egg.candlingResult.equals("Not Checked", ignoreCase = true)
            st in setOf("incubation", "incubating", "newly laid", "uncertain") &&
                pendingCandle &&
                egg.candlingDate.isBlank() &&
                egg.actualHatchDate.isBlank() &&
                egg.chickId.isBlank() &&
                egg.id !in hatchedEggIds &&
                (BreedingAnalytics.daysBetween(egg.layingDate, today) ?: 0L) >= 6L
        }
        if (candlingDue.isNotEmpty()) {
            val sample = candlingDue.take(3).joinToString(", ") { "Egg ${it.eggNumber}" }
            list += SmartDailyCandidate(
                signature = "candle_$today",
                title = "Candling Due · ${candlingDue.size} Egg(s)",
                message = "Check fertility for $sample to confirm vein development and clear out infertile eggs.",
                category = "Smart Daily",
                priority = "Medium"
            )
        }

        val ringDue = data.chicks.filter { chick ->
            val ageDays = BreedingAnalytics.daysBetween(chick.hatchDate, today) ?: -1L
            chick.ringNumber.isBlank() &&
                chick.status !in listOf("Deceased", "Sold", "Promoted to Bird") &&
                ageDays in 6L..15L
        }
        if (ringDue.isNotEmpty()) {
            val sample = ringDue.take(3).joinToString(", ") { it.chickCode }
            list += SmartDailyCandidate(
                signature = "ring_$today",
                title = "Leg Ringing Window · ${ringDue.size} Chick(s)",
                message = "$sample aged 6–15 days are ready for closed leg ringing before legs grow too large.",
                category = "Smart Daily",
                priority = "High"
            )
        }

        val weanDue = data.chicks.filter { chick ->
            val ageDays = BreedingAnalytics.daysBetween(chick.hatchDate, today) ?: -1L
            chick.status in listOf("Chick", "Hand-feeding", "Hand Feeding", "Hatchling") &&
                ageDays in 27L..45L
        }
        if (weanDue.isNotEmpty()) {
            val sample = weanDue.take(3).joinToString(", ") { it.chickCode }
            list += SmartDailyCandidate(
                signature = "wean_$today",
                title = "Weaning Check · ${weanDue.size} Chick(s)",
                message = "$sample are in weaning stage (27–45d). Offer soaked seed, millet sprays, and monitor weight.",
                category = "Smart Daily",
                priority = "Medium"
            )
        }

        val careCount = data.metrics.birdsRequiringAttention + data.metrics.quarantinedCount
        if (careCount > 0) {
            list += SmartDailyCandidate(
                signature = "health_$today",
                title = "Health & Quarantine Follow-Up",
                message = "$careCount bird(s) are flagged for treatment, observation, or quarantine. Review medication schedule and droppings.",
                category = "Smart Daily",
                priority = "High"
            )
        }

        if (data.metrics.lowStockItems.isNotEmpty()) {
            val names = data.metrics.lowStockItems.take(3).joinToString(", ") { it.productName }
            list += SmartDailyCandidate(
                signature = "stock_$today",
                title = "Low Aviary Stock · ${data.metrics.lowStockItems.size} Item(s)",
                message = "Restock $names soon to avoid seed, calcium, or hand-feeding formula shortages.",
                category = "Smart Daily",
                priority = "Medium"
            )
        }

        if (weatherInfo != null) {
            val tempC = weatherInfo.temperatureC
            val hum = weatherInfo.humidityPct
            when {
                tempC >= 34.0 -> list += SmartDailyCandidate(
                    signature = "weather_heat_$today",
                    title = "Warm Weather Care · ${weatherInfo.locationName}",
                    message = "Outdoor temperature is ${"%.1f".format(tempC)}°C. Refresh cool drinking water, add shade, and check aviary airflow.",
                    category = "Smart Daily",
                    priority = "High"
                )
                tempC <= 14.0 -> list += SmartDailyCandidate(
                    signature = "weather_cold_$today",
                    title = "Cool Weather Care · ${weatherInfo.locationName}",
                    message = "Outdoor temperature is ${"%.1f".format(tempC)}°C. Shield breeding cages from cold drafts and check brooder warmth.",
                    category = "Smart Daily",
                    priority = "High"
                )
                hum < 35 -> list += SmartDailyCandidate(
                    signature = "weather_dry_$today",
                    title = "Dry Air Guidance · ${weatherInfo.humidityPct}% Humidity",
                    message = "Air is dry (${weatherInfo.humidityPct}% RH). Provide bathing dishes or mist lightly for incubating nests.",
                    category = "Smart Daily",
                    priority = "Medium"
                )
            }
        }

        if (data.metrics.todaysTasksCount > 0) {
            list += SmartDailyCandidate(
                signature = "tasks_$today",
                title = "Daily Aviary Tasks (${data.metrics.todaysTasksCount})",
                message = "$aviaryName has ${data.metrics.todaysTasksCount} scheduled task(s) today across ${data.metrics.activeEggs} active egg(s) and ${data.metrics.activePairs} pair(s).",
                category = "Smart Daily",
                priority = "Low"
            )
        }

        list += SmartDailyCandidate(
            signature = "checkin_$today",
            title = "$aviaryName · Daily Aviary Check-In",
            message = "Active eggs: ${data.metrics.activeEggs} · Total birds: ${data.metrics.totalBirds} · Aviary health score: ${data.metrics.aviaryHealthScore}%.",
            category = "Smart Daily",
            priority = "Low"
        )

        return list.distinctBy { it.signature }
    }

    private fun todayKey(): String {
        val day = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        return "daily_essential_count_$day"
    }

    fun isEnabled(context: Context): Boolean {
        return runCatching {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_ENABLED, true)
        }.getOrDefault(true)
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        runCatching {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_ENABLED, enabled)
                .apply()
        }
        if (enabled) scheduleNextRun(context) else cancel(context)
    }

    fun getDailyEssentialCountToday(context: Context): Int {
        return runCatching {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(todayKey(), 0)
        }.getOrDefault(0)
    }

    private fun incrementDailyCount(context: Context) {
        runCatching {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val key = todayKey()
            val next = (prefs.getInt(key, 0) + 1).coerceAtMost(MAX_DAILY_ESSENTIAL_ALERTS)
            prefs.edit().putInt(key, next).apply()
        }
    }

    fun updateAviarySnapshot(
        context: Context,
        data: AviaryWorkspaceData,
        weatherInfo: WeatherAirInfo?,
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val enabledByProfile = data.userProfile?.notificationsEnabled ?: true
        val nowMs = System.currentTimeMillis()
        val today = BreedingAnalytics.todayIso()

        val hatchedEggIds = data.chicks.mapNotNull { it.eggId.takeIf(String::isNotBlank) }.toSet()
        val eggsCandlingDue = data.eggs.count { egg ->
            val st = egg.status.trim().lowercase()
            val pendingCandle = egg.candlingResult.isBlank() ||
                egg.candlingResult.equals("Pending", ignoreCase = true) ||
                egg.candlingResult.equals("Not Checked", ignoreCase = true)
            st in setOf("incubation", "incubating", "newly laid", "uncertain") &&
                pendingCandle &&
                egg.candlingDate.isBlank() &&
                egg.actualHatchDate.isBlank() &&
                egg.chickId.isBlank() &&
                egg.id !in hatchedEggIds &&
                (BreedingAnalytics.daysBetween(egg.layingDate, today) ?: 0) >= 6
        }
        val eggsHatchSoon = data.eggs.count { egg ->
            if (egg.status.trim().lowercase() !in setOf("incubation", "incubating", "fertile", "newly laid")) return@count false
            if (egg.actualHatchDate.isNotBlank() || egg.chickId.isNotBlank() || egg.id in hatchedEggIds) return@count false
            val daysLeft = BreedingAnalytics.daysBetween(today, egg.expectedHatchDate) ?: return@count false
            daysLeft in -2..2
        }
        val chicksRingDue = data.chicks.filter { chick ->
            val ageDays = BreedingAnalytics.daysBetween(chick.hatchDate, today) ?: -1
            chick.ringNumber.isBlank() &&
                chick.status !in listOf("Deceased", "Sold", "Promoted to Bird") &&
                ageDays in 6..15
        }
        val chicksWeaningDue = data.chicks.filter { chick ->
            val ageDays = BreedingAnalytics.daysBetween(chick.hatchDate, today) ?: -1
            chick.status in listOf("Chick", "Hand-feeding", "Hatchling") &&
                ageDays in 27..45
        }
        val activeIncubators = data.incubators.filter { it.targetTempC > 0 }
        val minTargetC = activeIncubators.minOfOrNull { it.targetTempC } ?: 0.0
        val maxTargetC = activeIncubators.maxOfOrNull { it.targetTempC } ?: 0.0

        val snap = JSONObject().apply {
            put("aviaryName", data.activeAviary?.name?.ifBlank { "AVIBREED" } ?: "AVIBREED")
            put("profileNotificationsEnabled", enabledByProfile)
            put("useMetric", data.useMetricUnits)
            put("eggsCandlingDue", eggsCandlingDue)
            put("eggsHatchSoon", eggsHatchSoon)
            put("chicksRingCount", chicksRingDue.size)
            put("chicksRingSample", chicksRingDue.firstOrNull()?.chickCode.orEmpty())
            put("chicksWeaningCount", chicksWeaningDue.size)
            put("chicksWeaningSample", chicksWeaningDue.firstOrNull()?.chickCode.orEmpty())
            put("incubatorCount", activeIncubators.size)
            put("minIncubatorTempC", minTargetC)
            put("maxIncubatorTempC", maxTargetC)
            put("activePairs", data.metrics.activePairs)
            put("snapshotAtMs", nowMs)
        }

        runCatching {
            val editor = prefs.edit().putString(KEY_SNAPSHOT, snap.toString())
            if (weatherInfo != null && !prefs.contains(KEY_LAST_TEMP_C)) {
                editor.putFloat(KEY_LAST_TEMP_C, weatherInfo.temperatureC.toFloat())
            }
            editor.apply()
        }

        if (enabledByProfile && isEnabled(context)) {
            ensureScheduled(context)
        }
    }

    fun ensureScheduled(context: Context) {
        if (!isEnabled(context)) return
        runCatching {
            val existing = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE,
                Intent(context, EssentialAlertReceiver::class.java),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (existing == null) {
                scheduleNextRun(context)
            }
        }
    }

    fun scheduleNextRun(context: Context) {
        if (!isEnabled(context)) return
        runCatching {
            val triggerAt = System.currentTimeMillis() + INTERVAL_MILLIS
            val pending = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE,
                Intent(context, EssentialAlertReceiver::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val mgr = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            mgr.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    fun cancel(context: Context) {
        runCatching {
            val mgr = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val pending = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE,
                Intent(context, EssentialAlertReceiver::class.java),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pending != null) {
                mgr.cancel(pending)
                pending.cancel()
            }
        }
    }

    /**
     * Evaluates aviary conditions & weather variations and sends at most ONE essential alert
     * per 3-4h window, strictly capped at 5 automated notifications per calendar day.
     */
    suspend fun evaluateAndNotify(context: Context, forceCheck: Boolean = false): Boolean {
        if (!isEnabled(context)) return false
        if (!NotificationHelper.hasNotificationPermission(context)) return false
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (getDailyEssentialCountToday(context) >= MAX_DAILY_ESSENTIAL_ALERTS) return false

        val lastSentAt = runCatching { prefs.getLong(KEY_LAST_ALERT_AT, 0L) }.getOrDefault(0L)
        if (!forceCheck && System.currentTimeMillis() - lastSentAt < 2 * 3_600_000L) {
            return false
        }

        val rawSnap = runCatching { prefs.getString(KEY_SNAPSHOT, null) }.getOrNull() ?: return false
        val snap = runCatching { JSONObject(rawSnap) }.getOrNull() ?: return false
        if (!snap.optBoolean("profileNotificationsEnabled", true)) return false

        val aviaryName = snap.optString("aviaryName", "AVIBREED")
        val useMetric = snap.optBoolean("useMetric", true)
        val eggsCandling = snap.optInt("eggsCandlingDue", 0)
        val eggsHatch = snap.optInt("eggsHatchSoon", 0)
        val chicksRing = snap.optInt("chicksRingCount", 0)
        val ringSample = snap.optString("chicksRingSample")
        val chicksWean = snap.optInt("chicksWeaningCount", 0)
        val weanSample = snap.optString("chicksWeaningSample")
        val incCount = snap.optInt("incubatorCount", 0)

        fun fmtTemp(tempC: Double): String {
            return if (useMetric) "${"%.1f".format(tempC)}°C" else "${"%.1f".format(tempC * 9.0 / 5.0 + 32.0)}°F"
        }

        // Check live weather if location granted
        var tempAlert: Triple<String, String, String>? = null
        if (WeatherService.hasLocationPermission(context)) {
            val state = runCatching { WeatherService.fetchCurrentLocationWeather(context) }.getOrNull()
            if (state is WeatherUiState.Ready) {
                val nowC = state.info.temperatureC
                val prevC = runCatching { prefs.getFloat(KEY_LAST_TEMP_C, Float.NaN) }.getOrDefault(Float.NaN)
                val delta = if (!prevC.isNaN()) abs(nowC - prevC.toDouble()) else 0.0
                prefs.edit().putFloat(KEY_LAST_TEMP_C, nowC.toFloat()).apply()
                when {
                    !prevC.isNaN() && delta >= 3.5 -> {
                        val dir = if (nowC > prevC) "rose" else "dropped"
                        tempAlert = Triple(
                            "TEMP",
                            "$aviaryName · Temperature Variation",
                            "Outdoor temp $dir by ${"%.1f".format(delta)}°C (now ${fmtTemp(nowC)}) in ${state.info.locationName}. Check ventilation, brooders & incubators."
                        )
                    }
                    nowC >= 35.0 || nowC <= 13.0 -> {
                        val cond = if (nowC >= 35.0) "High heat (${fmtTemp(nowC)})" else "Cold alert (${fmtTemp(nowC)})"
                        tempAlert = Triple(
                            "TEMP",
                            "$aviaryName · Weather Check",
                            "$cond in ${state.info.locationName}. Monitor aviary drafts, water & chick warmth."
                        )
                    }
                }
            }
        }

        val candidates = mutableListOf<Triple<String, String, String>>()
        if (tempAlert != null) candidates += tempAlert
        if (eggsHatch > 0 || eggsCandling > 0) {
            val parts = buildList {
                if (eggsHatch > 0) add("$eggsHatch egg(s) nearing hatch")
                if (eggsCandling > 0) add("$eggsCandling egg(s) due for candling")
            }
            candidates += Triple(
                "EGGS",
                "$aviaryName · Eggs Check",
                "${parts.joinToString(" & ")}. Inspect humidity, turning & candling progress."
            )
        }
        if (chicksRing > 0) {
            val sampleTxt = if (ringSample.isNotBlank()) " (e.g. $ringSample)" else ""
            candidates += Triple(
                "RING",
                "$aviaryName · Chicks Ring Check",
                "$chicksRing chick(s)$sampleTxt aged 6–15 days are ready for closed leg ringing."
            )
        }
        if (chicksWean > 0) {
            val sampleTxt = if (weanSample.isNotBlank()) " (e.g. $weanSample)" else ""
            candidates += Triple(
                "WEAN",
                "$aviaryName · Weaning Check",
                "$chicksWean chick(s)$sampleTxt are in weaning age (27–45 days). Monitor self-feeding & weight."
            )
        }
        if (incCount > 0 && candidates.isEmpty()) {
            candidates += Triple(
                "INCUBATOR",
                "$aviaryName · Incubator & Temp Check",
                "Verify $incCount incubator temperature/humidity readings and water trays."
            )
        }

        if (candidates.isEmpty()) return false

        val lastType = runCatching { prefs.getString(KEY_LAST_ALERT_TYPE, "") }.getOrNull().orEmpty()
        val chosen = candidates.firstOrNull { it.first != lastType } ?: candidates.first()

        val notifId = 55_000 + getDailyEssentialCountToday(context)
        NotificationHelper.showReminderNotification(
            context = context,
            notificationId = notifId,
            title = chosen.second,
            message = chosen.third
        )
        incrementDailyCount(context)
        runCatching {
            prefs.edit()
                .putString(KEY_LAST_ALERT_TYPE, chosen.first)
                .putLong(KEY_LAST_ALERT_AT, System.currentTimeMillis())
                .apply()
        }
        return true
    }
}

class EssentialAlertReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        runCatching { EssentialAlertManager.scheduleNextRun(context) }
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                runCatching { EssentialAlertManager.evaluateAndNotify(context, forceCheck = false) }
            } finally {
                runCatching { pendingResult.finish() }
            }
        }
    }
}
