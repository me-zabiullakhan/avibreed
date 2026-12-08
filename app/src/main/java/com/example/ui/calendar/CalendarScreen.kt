package com.example.ui.calendar

import android.Manifest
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.model.AviaryTask
import com.example.domain.BreedingAnalytics
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.AvibreedTopBar
import com.example.ui.components.DatePickerField
import com.example.ui.components.DropdownSelector
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FormDialog
import com.example.ui.components.PillTone
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.avibreedFieldColors
import com.example.ui.components.toneForStatus
import com.example.ui.theme.LocalAviBreedColors
import com.example.util.NotificationHelper
import com.example.viewmodel.AviaryWorkspaceData
import java.util.Calendar

@Composable
fun CalendarScreen(
    data: AviaryWorkspaceData,
    onBack: (() -> Unit)? = null,
    onOpenNotifications: (() -> Unit)? = null,
    onOpenReminders: (() -> Unit)? = null,
    onSaveTask: (AviaryTask) -> Unit,
    onToggleTask: (String, Boolean) -> Unit,
    onLogNotification: (String, String, String) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
) {
    val context = LocalContext.current
    var showCreateTask by remember { mutableStateOf(false) }
    var priorityFilter by remember { mutableStateOf("All") }
    var selectedDayIso by remember { mutableStateOf("") }
    var showNotifications by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val next = data.metrics.autoMilestones.firstOrNull()
            NotificationHelper.showReminderNotification(
                context,
                1001,
                next?.title ?: "AVIBREED Reminders Active",
                next?.subtitle ?: "You will receive local aviary reminders."
            )
            onLogNotification(
                next?.title ?: "Reminders Enabled",
                next?.subtitle ?: "Local aviary notifications active.",
                "Reminder"
            )
        }
    }

    val monthPrefix = remember { BreedingAnalytics.currentMonthPrefix() }
    val cal = remember { Calendar.getInstance() }
    val daysInMonth = remember { cal.getActualMaximum(Calendar.DAY_OF_MONTH) }

    val filteredAuto = remember(data.metrics.autoMilestones, priorityFilter, selectedDayIso) {
        data.metrics.autoMilestones.filter { m ->
            (priorityFilter == "All" || m.priority == priorityFilter) &&
                (selectedDayIso.isBlank() || m.dueDate == selectedDayIso)
        }
    }
    val filteredTasks = remember(data.tasks, priorityFilter, selectedDayIso) {
        data.tasks.filter { t ->
            (priorityFilter == "All" || t.priority == priorityFilter) &&
                (selectedDayIso.isBlank() || t.dueDate == selectedDayIso)
        }.sortedWith(compareBy<AviaryTask> { it.completed }.thenBy { it.dueDate })
    }

    val ext = LocalAviBreedColors.current

    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            AvibreedTopBar(
                title = "Calendar & Tasks",
                subtitle = "${data.metrics.todaysTasksCount} due today • ${data.notifications.count { !it.read }} unread alerts",
                onBack = onBack,
                actions = {
                    if (onOpenReminders != null) {
                        IconButton(
                            onClick = onOpenReminders,
                            modifier = Modifier.testTag("calendar_reminders_button")
                        ) {
                            Icon(Icons.Rounded.Alarm, contentDescription = "Open Reminders")
                        }
                    }
                    IconButton(
                        onClick = {
                            if (NotificationHelper.hasNotificationPermission(context)) {
                                val first = data.metrics.autoMilestones.firstOrNull()
                                val title = first?.title ?: "AVIBREED Daily Check"
                                val body = first?.subtitle ?: "Check active pairs, chicks, and feed stock."
                                NotificationHelper.showReminderNotification(context, 1001, title, body)
                                onLogNotification(title, body, "Reminder")
                            } else {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        modifier = Modifier.testTag("trigger_notification_button")
                    ) {
                        Icon(
                            Icons.Rounded.NotificationsActive,
                            contentDescription = "Send Reminder Notification",
                            tint = Color.White
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (!data.isReadOnlyViewer) {
                FloatingActionButton(
                    onClick = { showCreateTask = true },
                    shape = RoundedCornerShape(18.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_task_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add Task")
                }
            }
        }
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 820.dp).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Monthly Strip / Grid
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(0.75.dp, ext.divider),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Month Overview ($monthPrefix)", style = MaterialTheme.typography.titleSmall)
                                if (selectedDayIso.isNotBlank()) {
                                    FilterChip(selected = true, onClick = { selectedDayIso = "" }, label = { Text("Showing $selectedDayIso (Clear)") })
                                }
                            }
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                (1..daysInMonth).forEach { day ->
                                    val iso = "$monthPrefix-${day.toString().padStart(2, '0')}"
                                    val hasEvents = data.tasks.any { !it.completed && it.dueDate == iso } ||
                                        data.metrics.autoMilestones.any { it.dueDate == iso }
                                    val isSelected = selectedDayIso == iso
                                    val isToday = iso == BreedingAnalytics.todayIso()
                                    Card(
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = when {
                                                isSelected -> MaterialTheme.colorScheme.primary
                                                isToday -> ext.secondarySurface
                                                else -> MaterialTheme.colorScheme.surface
                                            }
                                        ),
                                        border = BorderStroke(
                                            0.75.dp,
                                            if (isSelected) MaterialTheme.colorScheme.primary else ext.divider
                                        ),
                                        modifier = Modifier.clickable {
                                            selectedDayIso = if (isSelected) "" else iso
                                        }
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = day.toString(),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (hasEvents) {
                                                            if (isSelected) MaterialTheme.colorScheme.onPrimary else ext.accent
                                                        } else Color.Transparent
                                                    )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Filters + Notifications History toggle
                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", "Urgent", "High", "Medium", "Low").forEach { p ->
                            val isSelected = priorityFilter == p
                            FilterChip(
                                selected = isSelected,
                                onClick = { priorityFilter = p },
                                label = { Text(p, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = MaterialTheme.colorScheme.onSurface,
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = ext.divider
                                )
                            )
                        }
                        FilterChip(
                            selected = showNotifications,
                            onClick = {
                                if (onOpenNotifications != null) onOpenNotifications()
                                else showNotifications = !showNotifications
                            },
                            label = {
                                Text(
                                    "Notifications (${data.notifications.count { !it.read }} unread)",
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = MaterialTheme.colorScheme.onSurface,
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = showNotifications,
                                borderColor = ext.divider
                            )
                        )
                    }
                }

                if (showNotifications && data.notifications.isNotEmpty()) {
                    item { SectionHeader("Notification History") }
                    items(data.notifications, key = { "n_${it.id}" }) { n ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth().clickable { onMarkNotificationRead(n.id) }
                        ) {
                            Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(n.title, style = MaterialTheme.typography.titleSmall, fontWeight = if (!n.read) FontWeight.Bold else FontWeight.Normal)
                                    Text(n.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusPill(if (n.read) "Read" else "New", if (n.read) PillTone.NEUTRAL else PillTone.PRIMARY)
                            }
                        }
                    }
                }

                item { SectionHeader("Automated Aviary Milestones (${filteredAuto.size})") }
                if (filteredAuto.isEmpty()) {
                    item {
                        Text("No automatic milestones for the selected filter.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    items(filteredAuto, key = { it.id }) { m ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = ext.secondarySurface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(m.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${m.dueDate} • ${m.category} • ${m.subtitle}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusPill(m.priority, toneForStatus(m.priority))
                            }
                        }
                    }
                }

                item { SectionHeader("Custom & Recurring Tasks (${filteredTasks.size})") }
                if (filteredTasks.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No Custom Tasks",
                            subtitle = "Create feeding, cage cleaning, medication, or customer follow-up tasks and assign staff.",
                            buttonLabel = if (!data.isReadOnlyViewer) "Add Task" else null,
                            onButtonClick = if (!data.isReadOnlyViewer) ({ showCreateTask = true }) else null
                        )
                    }
                } else {
                    items(filteredTasks, key = { it.id }) { task ->
                        val assignee = data.members.firstOrNull { it.userId == task.assignedToUid }?.displayName
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = task.completed,
                                    onCheckedChange = { checked ->
                                        if (!data.isReadOnlyViewer) onToggleTask(task.id, checked)
                                    }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = if (task.completed) TextDecoration.LineThrough else null
                                    )
                                    Text(
                                        "${task.dueDate} • ${task.category} • ${task.recurrence}${if (!assignee.isNullOrBlank()) " • $assignee" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusPill(task.priority, toneForStatus(task.priority))
                            }
                        }
                    }
                }
            }
        }
    }
    }

    if (showCreateTask) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Feeding") }
        var dueDate by remember { mutableStateOf(selectedDayIso.ifBlank { BreedingAnalytics.todayIso() }) }
        var priority by remember { mutableStateOf("Medium") }
        var recurrence by remember { mutableStateOf("None") }
        var assigneeName by remember { mutableStateOf(data.members.firstOrNull()?.displayName.orEmpty()) }
        var notes by remember { mutableStateOf("") }

        FormDialog(
            title = "Create Aviary Task",
            onDismiss = { showCreateTask = false },
            saveEnabled = title.isNotBlank(),
            onSave = {
                val member = data.members.firstOrNull { it.displayName == assigneeName }
                onSaveTask(
                    AviaryTask(
                        title = title.trim(),
                        category = category,
                        dueDate = dueDate.trim(),
                        priority = priority,
                        recurrence = recurrence,
                        assignedToUid = member?.userId.orEmpty(),
                        notes = notes.trim()
                    )
                )
                showCreateTask = false
            }
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Task Title *") },
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            DropdownSelector("Category", category, listOf("Feeding", "Cleaning", "Candling", "Hatching", "Medication", "Weighing", "Sales Follow-up", "General"), onSelect = { category = it })
            DatePickerField(
                label = "Due Date",
                value = dueDate,
                onDateSelected = { dueDate = it },
                modifier = Modifier.fillMaxWidth()
            )
            DropdownSelector("Priority", priority, listOf("Low", "Medium", "High", "Urgent"), onSelect = { priority = it })
            DropdownSelector("Recurrence", recurrence, listOf("None", "Daily", "Weekly", "Monthly"), onSelect = { recurrence = it })
            if (data.members.isNotEmpty()) {
                DropdownSelector("Assign Staff", assigneeName, data.members.map { it.displayName }, onSelect = { assigneeName = it })
            }
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
