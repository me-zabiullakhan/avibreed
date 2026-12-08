package com.example.ui.more

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AviaryAlarm
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.AvibreedTopBar
import com.example.ui.components.DropdownSelector
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FormDialog
import com.example.ui.components.PillTone
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.avibreedFieldColors
import com.example.ui.theme.LocalAviBreedColors
import com.example.util.AlarmScheduler
import com.example.util.EssentialAlertManager
import com.example.util.NotificationHelper
import com.example.viewmodel.AviaryWorkspaceData

private val DAY_LABELS = listOf(
    1L to "Mon",
    2L to "Tue",
    3L to "Wed",
    4L to "Thu",
    5L to "Fri",
    6L to "Sat",
    7L to "Sun"
)

private val FREQUENT_HOURS_OPTIONS = listOf(3, 4, 6, 8, 12)

@Composable
fun RemindersScreen(
    data: AviaryWorkspaceData,
    onBack: () -> Unit,
    onSaveAlarm: (AviaryAlarm) -> Unit,
    onToggleAlarm: (AviaryAlarm, Boolean) -> Unit,
    onDeleteAlarm: (String) -> Unit,
    onRunEssentialCheckNow: () -> Unit,
) {
    val context = LocalContext.current
    val ext = LocalAviBreedColors.current
    var editingAlarm by remember { mutableStateOf<AviaryAlarm?>(null) }
    var showCreateAlarm by remember { mutableStateOf(false) }

    var essentialEnabled by remember { mutableStateOf(EssentialAlertManager.isEnabled(context)) }
    var sentToday by remember { mutableIntStateOf(EssentialAlertManager.getDailyEssentialCountToday(context)) }
    var notifGranted by remember { mutableStateOf(NotificationHelper.hasNotificationPermission(context)) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifGranted = granted || NotificationHelper.hasNotificationPermission(context)
    }

    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                AvibreedTopBar(
                    title = "Reminders & Alerts",
                    subtitle = "${data.alarms.count { it.enabled }} active reminders · ${sentToday}/${EssentialAlertManager.MAX_DAILY_ESSENTIAL_ALERTS} smart alerts today",
                    onBack = onBack
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        if (!NotificationHelper.hasNotificationPermission(context) &&
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                        ) {
                            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        showCreateAlarm = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("reminders_add_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add Reminder")
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 820.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!notifGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        item {
                            Surface(
                                color = ext.warningContainer,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(0.75.dp, ext.warning.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                                    .testTag("reminders_request_notif_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = ext.warning)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "Notifications Permission Required",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "Tap here to allow mobile alerts so reminders ring even when AVIBREED is closed.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (!AlarmScheduler.canScheduleExactAlarms(context) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        item {
                            Surface(
                                color = ext.secondarySurface,
                                shape = RoundedCornerShape(16.dp),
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
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.9.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("essential_alerts_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                "Smart Aviary Alerts",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                "Every 3–4 hrs · Max 5 essential alerts/day",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = essentialEnabled,
                                        onCheckedChange = { checked ->
                                            essentialEnabled = checked
                                            EssentialAlertManager.setEnabled(context, checked)
                                            if (checked && !NotificationHelper.hasNotificationPermission(context) &&
                                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                                            ) {
                                                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        },
                                        modifier = Modifier.testTag("essential_alerts_toggle")
                                    )
                                }

                                Text(
                                    "Runs in the background even when AVIBREED is closed (independent of your personal reminders): outdoor Temperature Variations, Eggs Check (candling/hatch), Chicks Ring Check (6–15 days), and Weaning Check (27–45 days).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill(
                                        text = "$sentToday / ${EssentialAlertManager.MAX_DAILY_ESSENTIAL_ALERTS} sent today",
                                        tone = if (sentToday >= EssentialAlertManager.MAX_DAILY_ESSENTIAL_ALERTS) PillTone.WARNING else PillTone.SUCCESS
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            if (!NotificationHelper.hasNotificationPermission(context) &&
                                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                                            ) {
                                                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                            onRunEssentialCheckNow()
                                            sentToday = EssentialAlertManager.getDailyEssentialCountToday(context)
                                        },
                                        enabled = essentialEnabled,
                                        modifier = Modifier.testTag("essential_alerts_check_now_btn")
                                    ) {
                                        Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Check Now")
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SectionHeader("Your Custom Reminders", "${data.alarms.size}")
                            TextButton(
                                onClick = { showCreateAlarm = true },
                                modifier = Modifier.testTag("reminders_inline_add_btn")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add Reminder")
                            }
                        }
                    }

                    if (data.alarms.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No Custom Reminders Yet",
                                subtitle = "Schedule frequent (every 3h–12h), daily, or one-time alerts for hand-feeding chicks, turning eggs, medication, or misting — delivered even when the app is closed.",
                                buttonLabel = "Set Reminder",
                                onButtonClick = { showCreateAlarm = true }
                            )
                        }
                    } else {
                        items(data.alarms, key = { it.id }) { alarm ->
                            ReminderItemCard(
                                alarm = alarm,
                                onEdit = { editingAlarm = alarm },
                                onToggle = { onToggleAlarm(alarm, it) },
                                onDelete = { onDeleteAlarm(alarm.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateAlarm || editingAlarm != null) {
        ReminderEditorDialog(
            base = editingAlarm,
            onDismiss = { showCreateAlarm = false; editingAlarm = null },
            onSave = { updated ->
                onSaveAlarm(updated)
                showCreateAlarm = false
                editingAlarm = null
            }
        )
    }
}

@Composable
private fun ReminderItemCard(
    alarm: AviaryAlarm,
    onEdit: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    val ext = LocalAviBreedColors.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, ext.divider),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .testTag("reminder_card_${alarm.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (alarm.enabled) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Alarm,
                    contentDescription = null,
                    tint = if (alarm.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (alarm.scheduleMode() == "Frequently") {
                        "${alarm.scheduleSummary()} · from ${alarm.formattedTime()}"
                    } else {
                        alarm.formattedTime()
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(alarm.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "${alarm.category} · ${alarm.scheduleSummary()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (alarm.notes.isNotBlank()) {
                    Text(
                        alarm.notes,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.Delete, contentDescription = "Delete Reminder", tint = MaterialTheme.colorScheme.error)
            }
            Switch(
                checked = alarm.enabled,
                onCheckedChange = onToggle
            )
        }
    }
}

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
                Text("Custom Reminders", style = MaterialTheme.typography.titleLarge)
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
                        "Set custom reminders (Frequently every 3–12h, Daily, or Once) for chick hand-feeding, egg turning, misting, medication, or cage cleaning.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    alarms.forEach { alarm ->
                        ReminderItemCard(
                            alarm = alarm,
                            onEdit = { editingAlarm = alarm },
                            onToggle = { onToggleAlarm(alarm, it) },
                            onDelete = { onDeleteAlarm(alarm.id) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )

    if (showCreateAlarm || editingAlarm != null) {
        ReminderEditorDialog(
            base = editingAlarm,
            onDismiss = { showCreateAlarm = false; editingAlarm = null },
            onSave = { updated ->
                onSaveAlarm(updated)
                showCreateAlarm = false
                editingAlarm = null
            }
        )
    }
}

@Composable
private fun ReminderEditorDialog(
    base: AviaryAlarm?,
    onDismiss: () -> Unit,
    onSave: (AviaryAlarm) -> Unit,
) {
    var title by remember(base) { mutableStateOf(base?.title.orEmpty()) }
    var category by remember(base) { mutableStateOf(base?.category ?: "Feeding") }
    var hour by remember(base) { mutableIntStateOf((base?.hour ?: 8L).toInt()) }
    var minute by remember(base) { mutableIntStateOf((base?.minute ?: 0L).toInt()) }
    var scheduleMode by remember(base) { mutableStateOf(base?.scheduleMode() ?: "Daily") }
    var intervalHours by remember(base) { mutableIntStateOf(base?.intervalHours() ?: 4) }
    var repeatDays by remember(base) {
        mutableStateOf(
            base?.repeatDays?.toSet()?.ifEmpty { setOf(1L, 2L, 3L, 4L, 5L, 6L, 7L) }
                ?: setOf(1L, 2L, 3L, 4L, 5L, 6L, 7L)
        )
    }
    var soundEnabled by remember(base) { mutableStateOf(base?.soundEnabled ?: true) }
    var vibrateEnabled by remember(base) { mutableStateOf(base?.vibrateEnabled ?: true) }
    var notes by remember(base) { mutableStateOf(base?.notes.orEmpty()) }

    FormDialog(
        title = if (base == null) "Set Aviary Reminder" else "Edit Reminder",
        onDismiss = onDismiss,
        saveEnabled = title.isNotBlank(),
        onSave = {
            val resolvedDays = when (scheduleMode) {
                "Frequently", "Daily" -> listOf(1L, 2L, 3L, 4L, 5L, 6L, 7L)
                "Once" -> emptyList()
                else -> repeatDays.sorted()
            }
            onSave(
                (base ?: AviaryAlarm()).copy(
                    title = title.trim(),
                    category = category,
                    hour = hour.toLong(),
                    minute = minute.toLong(),
                    repeatDays = resolvedDays,
                    enabled = true,
                    soundEnabled = soundEnabled,
                    vibrateEnabled = vibrateEnabled,
                    linkedEntityLabel = AviaryAlarm.encodeScheduleLabel(scheduleMode, intervalHours),
                    notes = notes.trim()
                )
            )
        }
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Reminder Title * (e.g. Hand-feed chicks)") },
            shape = AvibreedFieldShape,
            colors = avibreedFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("alarm_title_input")
        )
        DropdownSelector(
            "Category",
            category,
            listOf("Feeding", "Egg Turning", "Hand Feeding", "Medication", "Candling", "Weaning Check", "Cage Cleaning", "Misting", "Custom"),
            onSelect = { category = it }
        )

        Text("Frequency", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Frequently", "Daily", "Custom Days", "Once").forEach { mode ->
                FilterChip(
                    selected = scheduleMode == mode,
                    onClick = { scheduleMode = mode },
                    label = { Text(mode) },
                    modifier = Modifier.testTag("reminder_mode_${mode.lowercase().replace(" ", "_")}")
                )
            }
        }

        if (scheduleMode == "Frequently") {
            Text("Repeat Every", style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FREQUENT_HOURS_OPTIONS.forEach { hrs ->
                    FilterChip(
                        selected = intervalHours == hrs,
                        onClick = { intervalHours = hrs },
                        label = { Text("Every ${hrs}h") }
                    )
                }
            }
        }

        Text(
            if (scheduleMode == "Frequently") "Start Anchor Time" else "Reminder Time",
            style = MaterialTheme.typography.labelLarge
        )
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

        if (scheduleMode == "Custom Days") {
            Text("Repeat Days", style = MaterialTheme.typography.labelMedium)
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
