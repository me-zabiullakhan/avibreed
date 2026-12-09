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

    private fun todayKey(): String {
        val day = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        return "daily_essential_count_$day"
    }

    fun isEnabled(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLED, true)
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, enabled)
            .apply()
        if (enabled) scheduleNextRun(context) else cancel(context)
    }

    fun getDailyEssentialCountToday(context: Context): Int {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(todayKey(), 0)
    }

    private fun incrementDailyCount(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = todayKey()
        val next = (prefs.getInt(key, 0) + 1).coerceAtMost(MAX_DAILY_ESSENTIAL_ALERTS)
        prefs.edit().putInt(key, next).apply()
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

        val editor = prefs.edit().putString(KEY_SNAPSHOT, snap.toString())
        if (weatherInfo != null && !prefs.contains(KEY_LAST_TEMP_C)) {
            editor.putFloat(KEY_LAST_TEMP_C, weatherInfo.temperatureC.toFloat())
        }
        editor.apply()

        if (enabledByProfile && isEnabled(context)) {
            ensureScheduled(context)
        }
    }

    fun ensureScheduled(context: Context) {
        if (!isEnabled(context)) return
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

    fun scheduleNextRun(context: Context) {
        if (!isEnabled(context)) return
        val triggerAt = System.currentTimeMillis() + INTERVAL_MILLIS
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            Intent(context, EssentialAlertReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val mgr = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        runCatching {
            mgr.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    fun cancel(context: Context) {
        val mgr = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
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

    /**
     * Evaluates aviary conditions & weather variations and sends at most ONE essential alert
     * per 3-4h window, strictly capped at 5 automated notifications per calendar day.
     */
    suspend fun evaluateAndNotify(context: Context, forceCheck: Boolean = false): Boolean {
        if (!isEnabled(context)) return false
        if (!NotificationHelper.hasNotificationPermission(context)) return false
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (getDailyEssentialCountToday(context) >= MAX_DAILY_ESSENTIAL_ALERTS) return false

        val lastSentAt = prefs.getLong(KEY_LAST_ALERT_AT, 0L)
        if (!forceCheck && System.currentTimeMillis() - lastSentAt < 2 * 3_600_000L) {
            return false
        }

        val rawSnap = prefs.getString(KEY_SNAPSHOT, null) ?: return false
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
                val prevC = prefs.getFloat(KEY_LAST_TEMP_C, Float.NaN)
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

        val lastType = prefs.getString(KEY_LAST_ALERT_TYPE, "").orEmpty()
        val chosen = candidates.firstOrNull { it.first != lastType } ?: candidates.first()

        val notifId = 55_000 + getDailyEssentialCountToday(context)
        NotificationHelper.showReminderNotification(
            context = context,
            notificationId = notifId,
            title = chosen.second,
            message = chosen.third
        )
        incrementDailyCount(context)
        prefs.edit()
            .putString(KEY_LAST_ALERT_TYPE, chosen.first)
            .putLong(KEY_LAST_ALERT_AT, System.currentTimeMillis())
            .apply()
        return true
    }
}

class EssentialAlertReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        EssentialAlertManager.scheduleNextRun(context)
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                EssentialAlertManager.evaluateAndNotify(context, forceCheck = false)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
