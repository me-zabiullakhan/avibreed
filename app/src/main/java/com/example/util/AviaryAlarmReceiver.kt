package com.example.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.model.AviaryAlarm

class AviaryAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getStringExtra(EXTRA_ALARM_ID) ?: return
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty().ifBlank { "Aviary Reminder" }
        val category = intent.getStringExtra(EXTRA_CATEGORY).orEmpty().ifBlank { "Reminder" }
        val hour = intent.getIntExtra(EXTRA_HOUR, 8)
        val minute = intent.getIntExtra(EXTRA_MINUTE, 0)
        val repeatDays = intent.getLongArrayExtra(EXTRA_REPEAT_DAYS)?.toList().orEmpty()
        val scheduleLabel = intent.getStringExtra(EXTRA_SCHEDULE_LABEL).orEmpty()
        val soundEnabled = intent.getBooleanExtra(EXTRA_SOUND, true)
        val vibrateEnabled = intent.getBooleanExtra(EXTRA_VIBRATE, true)

        NotificationHelper.showAlarmNotification(
            context = context,
            notificationId = alarmId.hashCode(),
            title = title,
            category = category,
            soundEnabled = soundEnabled,
            vibrateEnabled = vibrateEnabled
        )

        val firedAlarm = AviaryAlarm(
            id = alarmId,
            title = title,
            category = category,
            hour = hour.toLong(),
            minute = minute.toLong(),
            repeatDays = repeatDays,
            enabled = true,
            soundEnabled = soundEnabled,
            vibrateEnabled = vibrateEnabled,
            linkedEntityLabel = scheduleLabel
        )

        if (firedAlarm.scheduleMode() == "Once") {
            AlarmScheduler.disableOnceAlarmInCache(context, alarmId)
        } else {
            AlarmScheduler.scheduleAlarm(context, firedAlarm, persistToCache = false)
        }
    }

    companion object {
        const val EXTRA_ALARM_ID = "alarm_id"
        const val EXTRA_TITLE = "alarm_title"
        const val EXTRA_CATEGORY = "alarm_category"
        const val EXTRA_HOUR = "alarm_hour"
        const val EXTRA_MINUTE = "alarm_minute"
        const val EXTRA_REPEAT_DAYS = "alarm_repeat_days"
        const val EXTRA_SCHEDULE_LABEL = "alarm_schedule_label"
        const val EXTRA_SOUND = "alarm_sound"
        const val EXTRA_VIBRATE = "alarm_vibrate"
    }
}
