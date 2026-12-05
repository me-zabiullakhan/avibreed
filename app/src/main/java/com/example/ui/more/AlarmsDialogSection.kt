package com.example.ui.more

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AviaryAlarm
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.DropdownSelector
import com.example.ui.components.FormDialog
import com.example.ui.components.avibreedFieldColors
import com.example.ui.theme.LocalAviBreedColors
import com.example.util.AlarmScheduler
import com.example.util.NotificationHelper

private val DAY_LABELS = listOf(
    1L to "Mon",
    2L to "Tue",
    3L to "Wed",
    4L to "Thu",
    5L to "Fri",
    6L to "Sat",
    7L to "Sun"
)

@Composable
fun AlarmsManagerDialog(
    alarms: List<AviaryAlarm>,
    onDismiss: () -> Unit,
    onSaveAlarm: (AviaryAlarm) -> Unit,
    onToggleAlarm: (AviaryAlarm, Boolean) -> Unit,
    onDeleteAlarm: (String) -> Unit,
) {
    val context = LocalContext.current
    val ext = LocalAviBreedColors.current
    var editingAlarm by remember { mutableStateOf<AviaryAlarm?>(null) }
    var showCreateAlarm by remember { mutableStateOf(false) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Custom Alarms", style = MaterialTheme.typography.titleLarge)
                OutlinedButton(
                    onClick = {
                        if (!NotificationHelper.hasNotificationPermission(context) &&
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                        ) {
                            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        showCreateAlarm = true
                    },
                    modifier = Modifier.testTag("add_alarm_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("New")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!AlarmScheduler.canScheduleExactAlarms(context) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Surface(
                        color = ext.secondarySurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.75.dp, ext.divider),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                runCatching {
                                    context.startActivity(
                                        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                            }
                    ) {
                        Text(
                            "Tap to allow Exact Alarms in Android Settings for down-to-the-minute feeding & incubation reminders.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                if (alarms.isEmpty()) {
                    Text(
                        "Set custom alarms for chick hand-feeding, egg turning, misting, medication, cage cleaning, or anything in your aviary.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    alarms.forEach { alarm ->
                        val repeatSummary = if (alarm.repeatDays.isEmpty()) {
                            "Once (next occurrence)"
                        } else if (alarm.repeatDays.size == 7) {
                            "Every day"
                        } else {
                            alarm.repeatDays.mapNotNull { d -> DAY_LABELS.firstOrNull { it.first == d }?.second }
                                .joinToString(" · ")
                        }
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { editingAlarm = alarm }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.Alarm,
                                    contentDescription = null,
                                    tint = if (alarm.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = alarm.formattedTime(),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(alarm.title, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        "${alarm.category} · $repeatSummary",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteAlarm(alarm.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete Alarm", tint = MaterialTheme.colorScheme.error)
                                }
                                Switch(
                                    checked = alarm.enabled,
                                    onCheckedChange = { onToggleAlarm(alarm, it) }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )

    if (showCreateAlarm || editingAlarm != null) {
        val base = editingAlarm
        var title by remember(base) { mutableStateOf(base?.title.orEmpty()) }
        var category by remember(base) { mutableStateOf(base?.category ?: "Feeding") }
        var hour by remember(base) { mutableIntStateOf((base?.hour ?: 8L).toInt()) }
        var minute by remember(base) { mutableIntStateOf((base?.minute ?: 0L).toInt()) }
        var repeatDays by remember(base) { mutableStateOf(base?.repeatDays?.toSet() ?: setOf(1L, 2L, 3L, 4L, 5L, 6L, 7L)) }
        var soundEnabled by remember(base) { mutableStateOf(base?.soundEnabled ?: true) }
        var vibrateEnabled by remember(base) { mutableStateOf(base?.vibrateEnabled ?: true) }
        var notes by remember(base) { mutableStateOf(base?.notes.orEmpty()) }

        FormDialog(
            title = if (base == null) "Set Custom Alarm" else "Edit Alarm",
            onDismiss = { showCreateAlarm = false; editingAlarm = null },
            saveEnabled = title.isNotBlank(),
            onSave = {
                onSaveAlarm(
                    (base ?: AviaryAlarm()).copy(
                        title = title.trim(),
                        category = category,
                        hour = hour.toLong(),
                        minute = minute.toLong(),
                        repeatDays = repeatDays.sorted(),
                        enabled = true,
                        soundEnabled = soundEnabled,
                        vibrateEnabled = vibrateEnabled,
                        notes = notes.trim()
                    )
                )
                showCreateAlarm = false
                editingAlarm = null
            }
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Alarm Title * (e.g. Hand-feed chicks)") },
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("alarm_title_input")
            )
            DropdownSelector(
                "Category",
                category,
                listOf("Feeding", "Egg Turning", "Hand Feeding", "Medication", "Candling", "Cage Cleaning", "Misting", "Custom"),
                onSelect = { category = it }
            )
            Text("Time", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(onClick = { hour = (hour + 23) % 24 }) { Text("-") }
                    Text("%02d hr".format(hour), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = { hour = (hour + 1) % 24 }) { Text("+") }
                }
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(onClick = { minute = (minute + 55) % 60 }) { Text("-5") }
                    Text("%02d min".format(minute), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = { minute = (minute + 5) % 60 }) { Text("+5") }
                }
            }
            Text("Repeat Days (leave all off for one-time)", style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DAY_LABELS.forEach { (dayNum, shortName) ->
                    val picked = dayNum in repeatDays
                    FilterChip(
                        selected = picked,
                        onClick = {
                            repeatDays = if (picked) repeatDays - dayNum else repeatDays + dayNum
                        },
                        label = { Text(shortName.take(2)) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Alarm Sound")
                Switch(checked = soundEnabled, onCheckedChange = { soundEnabled = it })
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Vibration")
                Switch(checked = vibrateEnabled, onCheckedChange = { vibrateEnabled = it })
            }
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
