package com.example.ui.more

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AviaryAlarm
import com.example.data.model.StaffInvite
import com.example.domain.BreedingAnalytics
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Tune
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.DropdownSelector
import com.example.ui.components.FormDialog
import com.example.ui.components.JoinAviaryAsStaffDialog
import com.example.ui.components.MinimalScreenHeader
import com.example.ui.components.avibreedFieldColors
import com.example.ui.dashboard.AccentSectionHeader
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.TerracottaAlert
import com.example.util.AlarmScheduler
import com.example.util.ApkInstallCheck
import com.example.util.ApkUpdateManager
import com.example.util.ApkUpdateInfo
import com.example.util.NotificationHelper
import com.example.util.PhotoStorageHelper
import com.example.util.WeatherService
import com.example.viewmodel.AviaryWorkspaceData
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun ProfileAndSettingsScreen(
    data: AviaryWorkspaceData,
    onBack: () -> Unit,
    onSelectThemeMode: (String) -> Unit,
    onSelectExperienceMode: (String) -> Unit = {},
    onUpdatePreferences: (String, Boolean, Boolean) -> Unit,
    onUpdateProfileDetails: (String, String, String, String, String) -> Unit,
    onSwitchAviary: (String) -> Unit,
    onOpenTeam: () -> Unit,
    onJoinAsStaff: (
        aviaryCode: String,
        email: String,
        password: String,
        preloadedInvite: StaffInvite?,
        onDone: (Result<StaffInvite>) -> Unit,
    ) -> Unit = { _, _, _, _, _ -> },
    onSaveAlarm: (AviaryAlarm) -> Unit,
    onToggleAlarm: (AviaryAlarm, Boolean) -> Unit,
    onDeleteAlarm: (String) -> Unit,
    onExportBackup: ((String) -> Unit) -> Unit,
    onRestoreBackup: (String) -> Unit,
    onDeleteAccount: (() -> Unit) -> Unit,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    val profile = data.userProfile
    val displayName = profile?.displayName?.ifBlank { "Aviary Keeper" } ?: "Aviary Keeper"
    val currentThemeMode = profile?.themeMode ?: "White"
    val currentExperienceMode = profile?.experienceMode ?: "Advanced"
    val initials = displayName.trim().split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "AV" }

    var showEditProfile by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showAlarmsDialog by remember { mutableStateOf(false) }
    var showPermissionsDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var showJoinStaffDialog by remember { mutableStateOf(false) }
    var pendingInviteToJoin by remember { mutableStateOf<StaffInvite?>(null) }
    var pendingBackupJson by remember { mutableStateOf<String?>(null) }
    var updateInfo by remember { mutableStateOf<ApkUpdateInfo?>(null) }
    var updateStatus by remember { mutableStateOf<String?>(null) }
    var isCheckingForUpdate by remember { mutableStateOf(false) }
    val updateScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        isCheckingForUpdate = true
        updateInfo = runCatching { ApkUpdateManager.checkForUpdate(context) }.getOrNull()
        isCheckingForUpdate = false
    }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            PhotoStorageHelper.savePickedPhoto(context, uri)?.let { savedPath ->
                onUpdateProfileDetails(
                    displayName,
                    profile?.phoneNumber.orEmpty(),
                    profile?.bio.orEmpty(),
                    savedPath,
                    profile?.preferredLanguage ?: "English"
                )
            }
        }
    }

    val saveFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val json = pendingBackupJson
        if (uri != null && json != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }
        }
        pendingBackupJson = null
    }

    val openFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()?.let(onRestoreBackup)
        }
    }

    val notifGranted = NotificationHelper.hasNotificationPermission(context)
    val locGranted = WeatherService.hasLocationPermission(context)
    val exactAlarmGranted = AlarmScheduler.canScheduleExactAlarms(context)
    val grantedDots = listOf(true, notifGranted, locGranted, exactAlarmGranted).count { it }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
        ) {
            MinimalScreenHeader(title = "Profile", onBack = onBack)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Avatar, Identity & Edit Profile Pill
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clickable {
                                    avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                                .testTag("profile_avatar_button")
                        ) {
                            val localFile = remember(profile?.photoUrl) {
                                profile?.photoUrl?.let { PhotoStorageHelper.resolvePhotoFile(it) }
                            }
                            if (localFile != null) {
                                AsyncImage(
                                    model = localFile,
                                    contentDescription = "Profile photo",
                                    modifier = Modifier
                                        .size(88.dp)
                                        .clip(CircleShape)
                                        .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(88.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surface)
                                        .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initials,
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.CameraAlt,
                                    contentDescription = "Change avatar",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Text(displayName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        val contactLine = listOfNotNull(
                            profile?.email?.takeIf { it.isNotBlank() },
                            profile?.phoneNumber?.takeIf { it.isNotBlank() }
                        ).joinToString(" · ")
                        if (contactLine.isNotBlank()) {
                            Text(
                                text = contactLine,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!profile?.memberSince.isNullOrBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "MEMBER SINCE ${profile?.memberSince}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier
                                .clickable { showEditProfile = true }
                                .testTag("edit_profile_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                                Text("Edit profile", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                // Active Aviary Summary Banner
                item {
                    val clipboard = LocalClipboardManager.current
                    val avCode = data.activeAviary?.aviaryCode.orEmpty()
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenTeam)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(AmberContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = AmberGold, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    data.activeAviary?.name ?: "My Aviary",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "${data.aviaries.size} aviaries · ${data.currentMember?.role ?: "Owner"}${if (avCode.isNotBlank()) " · Code: $avCode" else ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (avCode.isNotBlank()) {
                                IconButton(onClick = { clipboard.setText(AnnotatedString(avCode)) }) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Aviary Code", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                            Text(
                                "Manage >",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Preferences Section
                item { AccentSectionHeader("Preferences") }
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Appearance row with 4 segmented pills: White / Black / Sunset / Auto
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ProfileLeadingBadge(Icons.Rounded.BrightnessMedium, Color(0xFFEDE9FE), Color(0xFF6D28D9))
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Appearance", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "Auto shifts Day (White) · Evening (Sunset) · Night (Black)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(50))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf("White", "Black", "Sunset", "Auto").forEach { mode ->
                                        val selected = currentThemeMode == mode
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                                            shadowElevation = if (selected) 2.dp else 0.dp,
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { onSelectThemeMode(mode) }
                                                .testTag("profile_theme_${mode.lowercase()}")
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = mode,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            ProfileDivider()

                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ProfileLeadingBadge(Icons.Rounded.Tune, Color(0xFFDCFCE7), Color(0xFF15803D))
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Workspace Mode", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "Simple shows Birds, Pairs & Chicks · Advanced unlocks full tools",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(50))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf("Simple" to "Simplified", "Advanced" to "Advanced").forEach { (modeKey, label) ->
                                        val selected = currentExperienceMode == modeKey
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                                            shadowElevation = if (selected) 2.dp else 0.dp,
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { onSelectExperienceMode(modeKey) }
                                                .testTag("profile_mode_${modeKey.lowercase()}")
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            ProfileDivider()

                            ProfileActionRow(
                                icon = Icons.Rounded.Language,
                                badgeBg = Color(0xFFFCE7F3),
                                badgeTint = Color(0xFFBE185D),
                                title = "Language",
                                trailingText = profile?.preferredLanguage ?: "English",
                                onClick = { showLanguageDialog = true }
                            )
                            ProfileDivider()

                            ProfileActionRow(
                                icon = Icons.Rounded.AttachMoney,
                                badgeBg = Color(0xFFFEF3C7),
                                badgeTint = AmberGold,
                                title = "Currency",
                                trailingText = data.currencyCode,
                                onClick = { showCurrencyDialog = true }
                            )
                            ProfileDivider()

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProfileLeadingBadge(Icons.Rounded.Straighten, Color(0xFFE0F2FE), Color(0xFF0284C7))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Measurement units", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        if (data.useMetricUnits) "Metric (g, °C, cm)" else "Imperial (oz, °F)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = data.useMetricUnits,
                                    onCheckedChange = { metric ->
                                        onUpdatePreferences(data.currencyCode, metric, profile?.notificationsEnabled ?: true)
                                    }
                                )
                            }
                            ProfileDivider()

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProfileLeadingBadge(Icons.Rounded.NotificationsNone, Color(0xFFD1FAE5), EmeraldSuccess)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Notifications & AI checklist", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        if (profile?.notificationsEnabled != false) "All on" else "Muted",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = profile?.notificationsEnabled ?: true,
                                    onCheckedChange = { enabled ->
                                        onUpdatePreferences(data.currencyCode, data.useMetricUnits, enabled)
                                    }
                                )
                            }
                            ProfileDivider()

                            ProfileActionRow(
                                icon = Icons.Rounded.Alarm,
                                badgeBg = Color(0xFFEDE9FE),
                                badgeTint = Color(0xFF5B21B6),
                                title = "Custom alarms (set alarm for anything)",
                                trailingText = "${data.alarms.count { it.enabled }} active",
                                onClick = { showAlarmsDialog = true },
                                testTag = "open_custom_alarms_button"
                            )
                            ProfileDivider()

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showPermissionsDialog = true }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProfileLeadingBadge(Icons.Rounded.Security, Color(0xFFE2E8F0), Color(0xFF334155))
                                Spacer(Modifier.width(12.dp))
                                Text("Manage permissions", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                                    repeat(4) { i ->
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(if (i < grantedDots) EmeraldSuccess else MaterialTheme.colorScheme.outline)
                                        )
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text("$grantedDots of 4", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                // Account & help
                item { AccentSectionHeader("Account & help") }
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            ProfileActionRow(
                                icon = Icons.Rounded.Group,
                                badgeBg = Color(0xFFEDE9FE),
                                badgeTint = Color(0xFF6D28D9),
                                title = "Team & multi-aviary management",
                                trailingText = "${data.aviaries.size} aviaries",
                                onClick = onOpenTeam
                            )
                            ProfileDivider()
                            ProfileActionRow(
                                icon = Icons.Rounded.Key,
                                badgeBg = Color(0xFFDCFCE7),
                                badgeTint = Color(0xFF15803D),
                                title = "Join owner aviary (Staff email & password)",
                                trailingText = if (data.myPendingStaffInvites.isNotEmpty()) "${data.myPendingStaffInvites.size} invite" else "Enter code",
                                testTag = "profile_join_staff_button",
                                onClick = {
                                    pendingInviteToJoin = data.myPendingStaffInvites.firstOrNull()
                                    showJoinStaffDialog = true
                                }
                            )
                            ProfileDivider()
                            ProfileActionRow(
                                icon = Icons.Rounded.HelpOutline,
                                badgeBg = Color(0xFFFCE7F3),
                                badgeTint = Color(0xFFBE185D),
                                title = "Contact support & aviary guide",
                                onClick = { showSupportDialog = true }
                            )
                        }
                    }
                }

                // Data & privacy
                item { AccentSectionHeader("Data & privacy") }
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            ProfileActionRow(
                                icon = Icons.Rounded.Backup,
                                badgeBg = Color(0xFFD1FAE5),
                                badgeTint = EmeraldSuccess,
                                title = "Download my data (JSON backup)",
                                onClick = {
                                    onExportBackup { json ->
                                        pendingBackupJson = json
                                        saveFileLauncher.launch("avibreed_backup_${BreedingAnalytics.todayIso()}.json")
                                    }
                                },
                                testTag = "export_backup_btn"
                            )
                            ProfileDivider()
                            ProfileActionRow(
                                icon = Icons.Rounded.Restore,
                                badgeBg = Color(0xFFE0F2FE),
                                badgeTint = Color(0xFF0284C7),
                                title = "Restore aviary backup (JSON)",
                                onClick = { openFileLauncher.launch(arrayOf("application/json", "*/*")) },
                                testTag = "restore_backup_btn"
                            )
                            ProfileDivider()
                            ProfileActionRow(
                                icon = Icons.Rounded.DeleteForever,
                                badgeBg = Color(0xFFFEE2E2),
                                badgeTint = TerracottaAlert,
                                title = "Delete account",
                                titleColor = TerracottaAlert,
                                onClick = { showDeleteAccountDialog = true },
                                testTag = "delete_account_button"
                            )
                        }
                    }
                }

                // Sign out + Version footer
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                tint = TerracottaAlert,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Sign out",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TerracottaAlert
                            )
                        }
                        val packageVersion = context.packageManager
                            .getPackageInfo(context.packageName, 0)
                            .versionName
                        OutlinedButton(
                            onClick = {
                                updateScope.launch {
                                    if (updateInfo == null) {
                                        isCheckingForUpdate = true
                                        updateStatus = null
                                        updateInfo = ApkUpdateManager.checkForUpdate(context)
                                        isCheckingForUpdate = false
                                        if (updateInfo == null) updateStatus = "You are using the latest version"
                                    } else {
                                        updateStatus = "Downloading update..."
                                        val apk = ApkUpdateManager.downloadUpdate(
                                            context,
                                            updateInfo!!.downloadUrl
                                        )
                                        if (apk != null) {
                                            when (ApkUpdateManager.checkApkCompatibility(context, apk)) {
                                                ApkInstallCheck.SIGNATURE_MISMATCH -> {
                                                    updateStatus = "This installed copy uses a different signing key. Download app-release.apk from the release page and confirm it is saved to Downloads before uninstalling. Then install the saved APK. Uninstalling removes this app's local data."
                                                    ApkUpdateManager.openReleasePage(context, updateInfo!!.releaseUrl)
                                                }
                                                ApkInstallCheck.VERSION_DOWNGRADE -> {
                                                    updateStatus = "Installed version is already newer than v${updateInfo!!.versionName}."
                                                }
                                                ApkInstallCheck.INVALID_ARCHIVE -> {
                                                    apk.delete()
                                                    updateStatus = "Downloaded APK was incomplete. Please try again."
                                                }
                                                ApkInstallCheck.READY -> {
                                                    val installed = runCatching {
                                                        ApkUpdateManager.installUpdate(context, apk)
                                                    }.getOrElse { false }
                                                    updateStatus = if (installed) {
                                                        "Opening Android installer..."
                                                    } else {
                                                        "Enable 'Install unknown apps' in Settings, then tap again."
                                                    }
                                                }
                                            }
                                        } else {
                                            updateStatus = "Download failed. Check your connection."
                                        }
                                    }
                                }
                            },
                            enabled = !isCheckingForUpdate,
                            modifier = Modifier.testTag("check_app_update_button")
                        ) {
                            Icon(
                                Icons.Rounded.SystemUpdate,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (isCheckingForUpdate) "Checking..."
                                else if (updateInfo != null) "Update to ${updateInfo!!.versionName}"
                                else "Check for update"
                            )
                        }
                        updateStatus?.let {
                            Text(
                                it,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "AVIBREED Version $packageVersion",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showEditProfile) {
        var nameInput by remember(profile) { mutableStateOf(profile?.displayName.orEmpty()) }
        var phoneInput by remember(profile) { mutableStateOf(profile?.phoneNumber.orEmpty()) }
        var bioInput by remember(profile) { mutableStateOf(profile?.bio.orEmpty()) }
        var langInput by remember(profile) { mutableStateOf(profile?.preferredLanguage ?: "English") }

        FormDialog(
            title = "Edit Profile",
            onDismiss = { showEditProfile = false },
            saveEnabled = nameInput.isNotBlank(),
            onSave = {
                onUpdateProfileDetails(
                    nameInput.trim(),
                    phoneInput.trim(),
                    bioInput.trim(),
                    profile?.photoUrl.orEmpty(),
                    langInput
                )
                showEditProfile = false
            }
        ) {
            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text("Display Name *") },
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = phoneInput,
                onValueChange = { phoneInput = it },
                label = { Text("Phone / WhatsApp Number") },
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = bioInput,
                onValueChange = { bioInput = it },
                label = { Text("Breeder Bio / Specialties") },
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            DropdownSelector(
                "Language",
                langInput,
                listOf("English", "Hindi", "Kannada", "Tamil", "Telugu", "Marathi"),
                onSelect = { langInput = it }
            )
        }
    }

    if (showLanguageDialog) {
        var lang by remember(profile) { mutableStateOf(profile?.preferredLanguage ?: "English") }
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("Select Language") },
            text = {
                DropdownSelector(
                    "Preferred Language",
                    lang,
                    listOf("English", "Hindi", "Kannada", "Tamil", "Telugu", "Marathi"),
                    onSelect = { lang = it }
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateProfileDetails(
                        displayName,
                        profile?.phoneNumber.orEmpty(),
                        profile?.bio.orEmpty(),
                        profile?.photoUrl.orEmpty(),
                        lang
                    )
                    showLanguageDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showLanguageDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showCurrencyDialog) {
        var cur by remember(data.currencyCode) { mutableStateOf(data.currencyCode) }
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            title = { Text("Preferred Currency") },
            text = {
                DropdownSelector(
                    "Currency",
                    cur,
                    listOf("INR", "USD", "EUR", "GBP", "AED", "AUD", "CAD", "ZAR", "JPY"),
                    onSelect = { cur = it }
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdatePreferences(cur, data.useMetricUnits, profile?.notificationsEnabled ?: true)
                    showCurrencyDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showCurrencyDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showAlarmsDialog) {
        AlarmsManagerDialog(
            alarms = data.alarms,
            onDismiss = { showAlarmsDialog = false },
            onSaveAlarm = onSaveAlarm,
            onToggleAlarm = onToggleAlarm,
            onDeleteAlarm = onDeleteAlarm
        )
    }

    if (showPermissionsDialog) {
        val locLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
        val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
        AlertDialog(
            onDismissRequest = { showPermissionsDialog = false },
            title = { Text("App Permissions") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PermissionStatusLine("Photo Picker", "Zero-permission Android Photo Picker enabled", true)
                    PermissionStatusLine("Notifications", if (notifGranted) "Allowed" else "Tap to grant", notifGranted) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                    PermissionStatusLine("Approximate Location", if (locGranted) "Allowed for live weather" else "Tap to grant", locGranted) {
                        locLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                    PermissionStatusLine("Exact Alarms", if (exactAlarmGranted) "Allowed" else "Best-effort active", exactAlarmGranted)
                }
            },
            confirmButton = {
                TextButton(onClick = { showPermissionsDialog = false }) { Text("Done") }
            }
        )
    }

    if (showSupportDialog) {
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            title = { Text("AVIBREED Support") },
            text = {
                Text(
                    "Your aviary records sync securely to Cloud Firestore across your devices. Use JSON Backup anytime before major flock transfers, or reach out to aviary support inside Team & Settings.",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                TextButton(onClick = { showSupportDialog = false }) { Text("Close") }
            }
        )
    }

    if (showDeleteAccountDialog) {
        var confirmText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            title = { Text("Delete Account?", color = TerracottaAlert) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "This removes your user profile and signs you out. Type DELETE below to confirm.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = confirmText,
                        onValueChange = { confirmText = it },
                        label = { Text("Type DELETE") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountDialog = false
                        onDeleteAccount { onSignOut() }
                    },
                    enabled = confirmText.trim().equals("DELETE", ignoreCase = true),
                    colors = ButtonDefaults.buttonColors(containerColor = TerracottaAlert)
                ) {
                    Text("Delete Account")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showJoinStaffDialog) {
        JoinAviaryAsStaffDialog(
            defaultEmail = profile?.email.orEmpty(),
            preloadedInvite = pendingInviteToJoin,
            onDismiss = {
                showJoinStaffDialog = false
                pendingInviteToJoin = null
            },
            onJoin = onJoinAsStaff
        )
    }
}

@Composable
private fun ProfileLeadingBadge(icon: ImageVector, bg: Color, tint: Color) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun ProfileActionRow(
    icon: ImageVector,
    badgeBg: Color,
    badgeTint: Color,
    title: String,
    trailingText: String? = null,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    testTag: String = "",
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileLeadingBadge(icon, badgeBg, badgeTint)
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = titleColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (!trailingText.isNullOrBlank()) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(4.dp))
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ProfileDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}

@Composable
private fun PermissionStatusLine(
    label: String,
    status: String,
    granted: Boolean,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (!granted && onAction != null) Modifier.clickable(onClick = onAction) else Modifier),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.titleSmall)
            Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(if (granted) EmeraldSuccess else AmberGold)
        )
    }
}
