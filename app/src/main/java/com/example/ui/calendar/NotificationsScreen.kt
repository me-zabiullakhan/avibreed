package com.example.ui.calendar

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
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Aviary
import com.example.data.model.BirdTransferRequest
import com.example.data.model.NotificationItem
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.DropdownSelector
import com.example.ui.components.HeaderCircleButton
import com.example.ui.components.MinimalScreenHeader
import com.example.ui.components.PillTone
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalAviBreedColors
import com.example.viewmodel.AviaryWorkspaceData
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationsScreen(
    data: AviaryWorkspaceData,
    aiChecklistLoading: Boolean,
    onBack: () -> Unit,
    onGenerateAiChecklist: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onConvertToTask: (NotificationItem) -> Unit,
    onDeleteNotification: (String) -> Unit,
    onRespondTransfer: (BirdTransferRequest, Aviary, Boolean) -> Unit = { _, _, _ -> },
    onOpenReminders: (() -> Unit)? = null,
) {
    var selectedFilter by remember { mutableStateOf("All") }
    val unreadCount = data.notifications.count { !it.read }
    val pendingTransfers = remember(data.incomingTransfers) {
        data.incomingTransfers.filter { it.status == "Pending" }
    }

    val filtered = remember(data.notifications, selectedFilter) {
        data.notifications
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
            .filter { item ->
                when (selectedFilter) {
                    "Unread" -> !item.read
                    "Breeding" -> item.category in listOf("Breeding", "Reminder", "Health", "Inventory")
                    "AI Checklist" -> item.category == "AI Checklist"
                    "Account" -> item.category == "Account"
                    else -> true
                }
            }
    }

    val ext = LocalAviBreedColors.current

    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize()
        ) {
            MinimalScreenHeader(
                title = "Notifications",
                onBack = onBack,
                rightActions = {
                    HeaderCircleButton(
                        icon = Icons.Rounded.DoneAll,
                        contentDescription = "Mark all notifications read",
                        onClick = onMarkAllRead,
                        testTag = "mark_all_read_button"
                    )
                }
            )

            // Filter pills + AI Checklist & Reminders shortcuts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onOpenReminders != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.75.dp, ext.divider),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .clickable(onClick = onOpenReminders)
                            .testTag("notifications_reminders_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Alarm,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                "Reminders",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.75.dp, ext.divider),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .clickable(enabled = !aiChecklistLoading, onClick = onGenerateAiChecklist)
                        .testTag("generate_ai_checklist_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (aiChecklistLoading) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                        } else {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = if (aiChecklistLoading) "Generating..." else "AI Checklist",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                val chips = listOf(
                    "All" to null,
                    "Unread" to unreadCount,
                    "Breeding" to null,
                    "AI Checklist" to null,
                    "Account" to null
                )
                chips.forEach { (key, badgeCount) ->
                    val selected = selectedFilter == key
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) MaterialTheme.colorScheme.surface else Color.White.copy(alpha = 0.22f),
                        border = if (selected) null else BorderStroke(1.dp, Color.White.copy(alpha = 0.36f)),
                        shadowElevation = if (selected) 2.dp else 0.dp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedFilter = key }
                            .testTag("notif_filter_${key.lowercase().replace(" ", "_")}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = key,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (selected) MaterialTheme.colorScheme.primary else Color.White
                            )
                            if (badgeCount != null && badgeCount > 0) {
                                Surface(
                                    color = if (selected) ext.secondarySurface else Color.White.copy(alpha = 0.26f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = badgeCount.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) MaterialTheme.colorScheme.primary else Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (pendingTransfers.isNotEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            border = BorderStroke(0.75.dp, ext.divider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "INCOMING BIRD TRANSFERS",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${pendingTransfers.size} pending",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    items(pendingTransfers, key = { "tr_${it.id}" }) { transfer ->
                        IncomingTransferCard(
                            transfer = transfer,
                            aviaries = data.aviaries,
                            activeAviary = data.activeAviary,
                            onRespond = onRespondTransfer
                        )
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        border = BorderStroke(0.75.dp, ext.divider),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "EARLIER",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "$unreadCount new",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                if (filtered.isEmpty() && pendingTransfers.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.NotificationsNone,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(40.dp)
                                )
                                Text("No notifications in this view", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Generate a Gemini AI daily checklist tailored to your active birds, clutches, chicks, and local weather.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = onGenerateAiChecklist,
                                    enabled = !aiChecklistLoading
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (aiChecklistLoading) "Generating..." else "Generate AI Checklist")
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                filtered.forEachIndexed { idx, notif ->
                                    NotificationRowItem(
                                        notif = notif,
                                        onClick = { if (!notif.read) onMarkRead(notif.id) },
                                        onConvertToTask = { onConvertToTask(notif) },
                                        onDelete = { onDeleteNotification(notif.id) }
                                    )
                                    if (idx < filtered.lastIndex) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp)
                                                .height(0.75.dp)
                                                .background(ext.divider)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun IncomingTransferCard(
    transfer: BirdTransferRequest,
    aviaries: List<Aviary>,
    activeAviary: Aviary?,
    onRespond: (BirdTransferRequest, Aviary, Boolean) -> Unit,
) {
    val defaultTarget = remember(transfer, aviaries, activeAviary) {
        aviaries.firstOrNull { it.id == transfer.targetAviaryId } ?: activeAviary ?: aviaries.firstOrNull()
    }
    var selectedAviaryId by remember(transfer.id, defaultTarget) { mutableStateOf(defaultTarget?.id.orEmpty()) }
    val chosenAviary = aviaries.firstOrNull { it.id == selectedAviaryId } ?: defaultTarget

    val ext = LocalAviBreedColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.25.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().testTag("incoming_transfer_${transfer.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ext.secondarySurface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(transfer.birdTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        listOfNotNull(
                            transfer.speciesName.takeIf { it.isNotBlank() },
                            transfer.gender.takeIf { it.isNotBlank() },
                            transfer.ringNumber.takeIf { it.isNotBlank() }?.let { "#$it" }
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill("Transfer", PillTone.PRIMARY)
            }
            Text(
                "From: ${transfer.sourceAviaryName}${if (transfer.sourceAviaryCode.isNotBlank()) " (${transfer.sourceAviaryCode})" else ""}${if (transfer.fromName.isNotBlank()) " · ${transfer.fromName}" else ""}",
                style = MaterialTheme.typography.bodySmall
            )
            if (transfer.note.isNotBlank()) {
                Text(transfer.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (aviaries.size > 1 && chosenAviary != null) {
                DropdownSelector(
                    label = "Receive Into Aviary",
                    selectedValue = chosenAviary.name,
                    options = aviaries.map { it.name },
                    onSelect = { name ->
                        aviaries.firstOrNull { it.name == name }?.let { selectedAviaryId = it.id }
                    }
                )
            }
            if (chosenAviary != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { onRespond(transfer, chosenAviary, false) },
                        modifier = Modifier.weight(1f).testTag("decline_transfer_${transfer.id}")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Decline")
                    }
                    Button(
                        onClick = { onRespond(transfer, chosenAviary, true) },
                        modifier = Modifier.weight(1f).testTag("accept_transfer_${transfer.id}")
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Accept Bird")
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationRowItem(
    notif: NotificationItem,
    onClick: () -> Unit,
    onConvertToTask: () -> Unit,
    onDelete: () -> Unit,
) {
    var showMenu by remember { mutableStateOf(false) }
    val dateLabel = remember(notif.createdAt) {
        val sec = notif.createdAt?.seconds
        if (sec != null && sec > 0L) {
            SimpleDateFormat("MMM d", Locale.US).format(Date(sec * 1000L))
        } else "Today"
    }
    val icon = when (notif.category) {
        "AI Checklist" -> Icons.Rounded.AutoAwesome
        "Account" -> Icons.Rounded.AccountCircle
        "Breeding" -> Icons.Rounded.Eco
        else -> Icons.Rounded.Notifications
    }

    val ext = LocalAviBreedColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ext.secondarySurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${notif.category} · $dateLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!notif.read) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
            Text(
                text = notif.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = notif.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box {
                    IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            Icons.Rounded.MoreHoriz,
                            contentDescription = "Notification options",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        if (!notif.read) {
                            DropdownMenuItem(
                                text = { Text("Mark as read") },
                                onClick = { showMenu = false; onClick() }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Add to Today's Tasks") },
                            onClick = { showMenu = false; onConvertToTask() }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                            onClick = { showMenu = false; onDelete() }
                        )
                    }
                }
            }
        }
    }
}
