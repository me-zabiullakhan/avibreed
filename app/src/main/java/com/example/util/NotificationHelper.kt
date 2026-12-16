package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.R

object NotificationHelper {
    private const val CHANNEL_REMINDERS = "avibreed_reminders"
    const val CHANNEL_ALARMS = "avibreed_alarms"
    private const val CHANNEL_AI = "avibreed_ai_checklist"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching {
                val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    ?: return
                if (mgr.getNotificationChannel(CHANNEL_REMINDERS) == null) {
                    mgr.createNotificationChannel(
                        NotificationChannel(
                            CHANNEL_REMINDERS,
                            "Aviary Reminders & Alerts",
                            NotificationManager.IMPORTANCE_DEFAULT
                        ).apply {
                            description = "Hatch dates, candling reminders, chick care, medications, and low stock alerts."
                        }
                    )
                }
                if (mgr.getNotificationChannel(CHANNEL_AI) == null) {
                    mgr.createNotificationChannel(
                        NotificationChannel(
                            CHANNEL_AI,
                            "AI Daily Checklists",
                            NotificationManager.IMPORTANCE_DEFAULT
                        ).apply {
                            description = "Automated daily care checklists generated from your aviary and weather data."
                        }
                    )
                }
                if (mgr.getNotificationChannel(CHANNEL_ALARMS) == null) {
                    val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    val attrs = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                    mgr.createNotificationChannel(
                        NotificationChannel(
                            CHANNEL_ALARMS,
                            "Custom Aviary Alarms",
                            NotificationManager.IMPORTANCE_HIGH
                        ).apply {
                            description = "Scheduled feeding, turning, medication, and custom aviary alarms."
                            enableVibration(true)
                            vibrationPattern = longArrayOf(0, 450, 250, 450)
                            setSound(alarmUri, attrs)
                        }
                    )
                }
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else true
    }

    fun showReminderNotification(context: Context, notificationId: Int, title: String, message: String) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }

    fun showAiChecklistNotification(context: Context, notificationId: Int, title: String, message: String) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_AI)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }

    fun showAlarmNotification(
        context: Context,
        notificationId: Int,
        title: String,
        category: String,
        soundEnabled: Boolean,
        vibrateEnabled: Boolean,
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)
        val builder = NotificationCompat.Builder(context, CHANNEL_ALARMS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Alarm • $category")
            .setContentText(title)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$title ($category)"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)

        if (!soundEnabled) {
            builder.setSilent(true)
        } else {
            val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            builder.setSound(alarmUri)
        }
        if (vibrateEnabled) {
            builder.setVibrate(longArrayOf(0, 450, 250, 450))
        }

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        }
    }
}
