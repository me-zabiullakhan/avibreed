package com.example.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.data.model.AviaryAlarm
import java.util.Calendar

object AlarmScheduler {
    private const val TAG = "AlarmScheduler"

    fun canScheduleExactAlarms(context: Context): Boolean {
        val mgr = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            mgr.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun scheduleAlarm(context: Context, alarm: AviaryAlarm) {
        val idKey = alarm.id.ifBlank { "${alarm.title}_${alarm.hour}_${alarm.minute}" }
        if (!alarm.enabled) {
            cancelAlarm(context, idKey)
            return
        }
        val triggerAtMillis = computeNextTriggerMillis(
            hour = alarm.hour.toInt().coerceIn(0, 23),
            minute = alarm.minute.toInt().coerceIn(0, 59),
            repeatDays = alarm.repeatDays
        )
        val intent = Intent(context, AviaryAlarmReceiver::class.java).apply {
            putExtra(AviaryAlarmReceiver.EXTRA_ALARM_ID, idKey)
            putExtra(AviaryAlarmReceiver.EXTRA_TITLE, alarm.title)
            putExtra(AviaryAlarmReceiver.EXTRA_CATEGORY, alarm.category)
            putExtra(AviaryAlarmReceiver.EXTRA_HOUR, alarm.hour.toInt())
            putExtra(AviaryAlarmReceiver.EXTRA_MINUTE, alarm.minute.toInt())
            putExtra(AviaryAlarmReceiver.EXTRA_REPEAT_DAYS, alarm.repeatDays.toLongArray())
            putExtra(AviaryAlarmReceiver.EXTRA_SOUND, alarm.soundEnabled)
            putExtra(AviaryAlarmReceiver.EXTRA_VIBRATE, alarm.vibrateEnabled)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            idKey.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val mgr = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        runCatching {
            if (canScheduleExactAlarms(context)) {
                mgr.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
            } else {
                mgr.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
            }
        }.onFailure { err ->
            Log.e(TAG, "Failed scheduling alarm ${alarm.title}", err)
        }
    }

    fun cancelAlarm(context: Context, alarmId: String) {
        val mgr = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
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

    fun syncAlarms(context: Context, alarms: List<AviaryAlarm>) {
        alarms.forEach { alarm ->
            if (alarm.enabled) scheduleAlarm(context, alarm) else cancelAlarm(context, alarm.id)
        }
    }

    fun computeNextTriggerMillis(
        hour: Int,
        minute: Int,
        repeatDays: List<Long>,
        nowMillis: Long = System.currentTimeMillis(),
    ): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (repeatDays.isEmpty()) {
            if (cal.timeInMillis <= nowMillis) {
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
            if (isoDay in repeatDays && candidate.timeInMillis > nowMillis) {
                return candidate.timeInMillis
            }
        }
        cal.add(Calendar.DAY_OF_YEAR, 1)
        return cal.timeInMillis
    }
}
