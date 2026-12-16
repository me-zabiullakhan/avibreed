package com.example.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.data.model.AviaryAlarm
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

object AlarmScheduler {
    private const val TAG = "AlarmScheduler"
    private const val PREFS_NAME = "avibreed_alarms_cache"
    private const val KEY_ALARMS_JSON = "cached_alarms_json"
    private const val KEY_DELETED_IDS = "deleted_alarm_ids"
    private const val KEY_FIRED_ONCE_IDS = "fired_once_alarm_ids"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun getIdSet(context: Context, key: String): Set<String> =
        runCatching { prefs(context).getStringSet(key, emptySet())?.toSet().orEmpty() }
            .getOrDefault(emptySet())

    private fun addIdToSet(context: Context, key: String, id: String) {
        if (id.isBlank()) return
        runCatching {
            val next = getIdSet(context, key).toMutableSet().apply { add(id) }
            prefs(context).edit().putStringSet(key, next).apply()
        }
    }

    private fun removeIdFromSet(context: Context, key: String, id: String) {
        if (id.isBlank()) return
        runCatching {
            val current = getIdSet(context, key)
            if (id !in current) return
            val next = current.toMutableSet().apply { remove(id) }
            prefs(context).edit().putStringSet(key, next).apply()
        }
    }

    fun isAlarmDeleted(context: Context, alarmId: String): Boolean =
        alarmId.isNotBlank() && alarmId in getIdSet(context, KEY_DELETED_IDS)

    fun wasOnceAlarmFired(context: Context, alarmId: String): Boolean =
        alarmId.isNotBlank() && alarmId in getIdSet(context, KEY_FIRED_ONCE_IDS)

    fun filterOutDeleted(context: Context, alarms: List<AviaryAlarm>): List<AviaryAlarm> {
        val deleted = getIdSet(context, KEY_DELETED_IDS)
        if (deleted.isEmpty()) return alarms
        return alarms.filterNot { it.id in deleted }
    }

    fun markAlarmDeleted(context: Context, alarmId: String) {
        addIdToSet(context, KEY_DELETED_IDS, alarmId)
        removeIdFromSet(context, KEY_FIRED_ONCE_IDS, alarmId)
        cancelAlarm(context, alarmId, removeFromCache = true)
    }

    fun markOnceAlarmFired(context: Context, alarmId: String) {
        addIdToSet(context, KEY_FIRED_ONCE_IDS, alarmId)
        disableOnceAlarmInCache(context, alarmId)
        cancelAlarm(context, alarmId, removeFromCache = false)
    }

    fun unblockAlarm(context: Context, alarmId: String) {
        removeIdFromSet(context, KEY_DELETED_IDS, alarmId)
        removeIdFromSet(context, KEY_FIRED_ONCE_IDS, alarmId)
    }

    fun scheduleAlarm(context: Context, alarm: AviaryAlarm, persistToCache: Boolean = true) {
        val idKey = alarm.id.ifBlank { "${alarm.title}_${alarm.hour}_${alarm.minute}" }
        if (isAlarmDeleted(context, idKey)) {
            cancelAlarm(context, idKey, removeFromCache = true)
            return
        }
        val mode = alarm.scheduleMode()
        if (mode == "Once" && wasOnceAlarmFired(context, idKey)) {
            disableOnceAlarmInCache(context, idKey)
            cancelAlarm(context, idKey, removeFromCache = false)
            return
        }
        val normalized = alarm.copy(id = idKey)
        if (persistToCache) {
            upsertCachedAlarm(context, normalized)
        }
        if (!normalized.enabled) {
            cancelAlarm(context, idKey, removeFromCache = false)
            return
        }
        val intervalHours = normalized.intervalHours()
        val triggerAtMillis = computeNextTriggerMillis(
            hour = normalized.hour.toInt().coerceIn(0, 23),
            minute = normalized.minute.toInt().coerceIn(0, 59),
            repeatDays = normalized.repeatDays,
            scheduleMode = mode,
            intervalHours = intervalHours
        )
        runCatching {
            val intent = Intent(context, AviaryAlarmReceiver::class.java).apply {
                putExtra(AviaryAlarmReceiver.EXTRA_ALARM_ID, idKey)
                putExtra(AviaryAlarmReceiver.EXTRA_TITLE, normalized.title)
                putExtra(AviaryAlarmReceiver.EXTRA_CATEGORY, normalized.category)
                putExtra(AviaryAlarmReceiver.EXTRA_HOUR, normalized.hour.toInt())
                putExtra(AviaryAlarmReceiver.EXTRA_MINUTE, normalized.minute.toInt())
                putExtra(AviaryAlarmReceiver.EXTRA_REPEAT_DAYS, normalized.repeatDays.toLongArray())
                putExtra(AviaryAlarmReceiver.EXTRA_SCHEDULE_LABEL, normalized.linkedEntityLabel)
                putExtra(AviaryAlarmReceiver.EXTRA_SOUND, normalized.soundEnabled)
                putExtra(AviaryAlarmReceiver.EXTRA_VIBRATE, normalized.vibrateEnabled)
            }
            val pending = PendingIntent.getBroadcast(
                context,
                idKey.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val mgr = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            mgr.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
        }.onFailure { err ->
            Log.e(TAG, "Failed scheduling alarm ${normalized.title}", err)
        }
    }

    fun cancelAlarm(context: Context, alarmId: String, removeFromCache: Boolean = true) {
        if (removeFromCache) {
            removeCachedAlarm(context, alarmId)
        }
        runCatching {
            val mgr = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(context, AviaryAlarmReceiver::class.java)
            val pending = PendingIntent.getBroadcast(
                context,
                alarmId.hashCode(),
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pending != null) {
                mgr.cancel(pending)
                pending.cancel()
            }
        }
    }

    fun syncAlarms(context: Context, alarms: List<AviaryAlarm>) {
        runCatching {
            val previous = loadCachedAlarms(context)
            val deletedIds = getIdSet(context, KEY_DELETED_IDS)
            val activeList = alarms
                .filterNot { it.id in deletedIds }
                .map { alarm ->
                    if (alarm.scheduleMode() == "Once" && wasOnceAlarmFired(context, alarm.id)) {
                        alarm.copy(enabled = false)
                    } else {
                        alarm
                    }
                }
            val incomingIds = activeList.map { it.id }.toSet()
            previous.forEach { old ->
                if (old.id.isNotBlank() && (old.id !in incomingIds || old.id in deletedIds)) {
                    cancelAlarm(context, old.id, removeFromCache = false)
                }
            }
            saveCachedAlarms(context, activeList)
            activeList.forEach { alarm ->
                if (alarm.enabled) scheduleAlarm(context, alarm, persistToCache = false)
                else cancelAlarm(context, alarm.id, removeFromCache = false)
            }
        }
    }

    fun rescheduleAllFromCache(context: Context) {
        runCatching {
            val deletedIds = getIdSet(context, KEY_DELETED_IDS)
            loadCachedAlarms(context)
                .filter {
                    it.enabled &&
                        it.id !in deletedIds &&
                        !(it.scheduleMode() == "Once" && wasOnceAlarmFired(context, it.id))
                }
                .forEach { alarm ->
                    scheduleAlarm(context, alarm, persistToCache = false)
                }
        }
    }

    fun disableOnceAlarmInCache(context: Context, alarmId: String) {
        val current = loadCachedAlarms(context).map {
            if (it.id == alarmId && it.scheduleMode() == "Once") it.copy(enabled = false) else it
        }
        saveCachedAlarms(context, current)
    }

    private fun saveCachedAlarms(context: Context, alarms: List<AviaryAlarm>) {
        runCatching {
            val arr = JSONArray()
            alarms.forEach { a ->
                arr.put(
                    JSONObject().apply {
                        put("id", a.id)
                        put("title", a.title)
                        put("category", a.category)
                        put("hour", a.hour)
                        put("minute", a.minute)
                        put("repeatDays", JSONArray(a.repeatDays))
                        put("enabled", a.enabled)
                        put("soundEnabled", a.soundEnabled)
                        put("vibrateEnabled", a.vibrateEnabled)
                        put("linkedEntityLabel", a.linkedEntityLabel)
                        put("notes", a.notes)
                    }
                )
            }
            prefs(context)
                .edit()
                .putString(KEY_ALARMS_JSON, arr.toString())
                .apply()
        }
    }

    private fun loadCachedAlarms(context: Context): List<AviaryAlarm> {
        return runCatching {
            val raw = prefs(context)
                .getString(KEY_ALARMS_JSON, null) ?: return emptyList()
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val daysArr = obj.optJSONArray("repeatDays")
                    val days = buildList {
                        if (daysArr != null) {
                            for (j in 0 until daysArr.length()) add(daysArr.getLong(j))
                        }
                    }
                    add(
                        AviaryAlarm(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            category = obj.optString("category", "Feeding"),
                            hour = obj.optLong("hour", 8L),
                            minute = obj.optLong("minute", 0L),
                            repeatDays = days,
                            enabled = obj.optBoolean("enabled", true),
                            soundEnabled = obj.optBoolean("soundEnabled", true),
                            vibrateEnabled = obj.optBoolean("vibrateEnabled", true),
                            linkedEntityLabel = obj.optString("linkedEntityLabel"),
                            notes = obj.optString("notes")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun upsertCachedAlarm(context: Context, alarm: AviaryAlarm) {
        val list = loadCachedAlarms(context).toMutableList()
        val idx = list.indexOfFirst { it.id == alarm.id }
        if (idx >= 0) list[idx] = alarm else list.add(alarm)
        saveCachedAlarms(context, list)
    }

    private fun removeCachedAlarm(context: Context, alarmId: String) {
        val filtered = loadCachedAlarms(context).filterNot { it.id == alarmId }
        saveCachedAlarms(context, filtered)
    }

    fun computeNextTriggerMillis(
        hour: Int,
        minute: Int,
        repeatDays: List<Long>,
        scheduleMode: String = if (repeatDays.isEmpty()) "Once" else "Daily",
        intervalHours: Int = 4,
        nowMillis: Long = System.currentTimeMillis(),
    ): Long {
        if (scheduleMode == "Frequently") {
            val stepMillis = intervalHours.coerceIn(1, 12) * 3_600_000L
            val anchor = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            var candidate = anchor.timeInMillis
            while (candidate > nowMillis) {
                candidate -= stepMillis
            }
            while (candidate <= nowMillis + 5_000L) {
                candidate += stepMillis
            }
            return candidate
        }

        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (repeatDays.isEmpty()) {
            if (cal.timeInMillis <= nowMillis + 2_000L) {
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
            return cal.timeInMillis
        }
        // repeatDays uses 1=Mon .. 7=Sun; Calendar uses Sunday=1, Monday=2 .. Saturday=7
        for (offset in 0..7) {
            val candidate = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
            val isoDay = when (candidate.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 1L
                Calendar.TUESDAY -> 2L
                Calendar.WEDNESDAY -> 3L
                Calendar.THURSDAY -> 4L
                Calendar.FRIDAY -> 5L
                Calendar.SATURDAY -> 6L
                Calendar.SUNDAY -> 7L
                else -> 1L
            }
            if (isoDay in repeatDays && candidate.timeInMillis > nowMillis + 2_000L) {
                return candidate.timeInMillis
            }
        }
        cal.add(Calendar.DAY_OF_YEAR, 1)
        return cal.timeInMillis
    }
}
