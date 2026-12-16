package com.example.ui.more

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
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
import androidx.compose.material.icons.rounded.Description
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
import com.example.ui.auth.CountryDialCode
import com.example.ui.auth.CountryPhoneNumberField
import com.example.ui.auth.formatFullPhoneNumber
import com.example.ui.auth.parsePhoneWithCountry
import com.example.ui.auth.validatePhoneForCountry
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.DropdownSelector
import com.example.ui.components.FormDialog
import com.example.ui.components.JoinAviaryAsStaffDialog
import com.example.ui.components.MinimalScreenHeader
import com.example.ui.components.avibreedFieldColors
import com.example.ui.dashboard.AccentSectionHeader
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.SUPPORTED_LANGUAGES
import com.example.ui.i18n.languageDisplayLabel
import com.example.ui.i18n.normalizeLanguageKey
import com.example.ui.monetization.ProSubscriptionSummaryCard
import com.example.ui.theme.LocalAviBreedColors
import com.example.util.NotificationHelper
import com.example.util.PhotoStorageHelper
import com.example.util.WeatherService
import com.example.viewmodel.AviaryWorkspaceData
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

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
    onUpdateAviary: (String, String, String, String, String, Boolean, String) -> Unit = { _, _, _, _, _, _, _ -> },
    onCreateAviary: (String, String, String, String, String, Boolean, String) -> Unit = { _, _, _, _, _, _, _ -> },
    onOpenTermsOfService: () -> Unit = {},
    onOpenPrivacyPolicy: () -> Unit = {},
    isProSubscribed: Boolean = false,
    planName: String = "AVIBREED PRO · 60-Day Free Trial",
    trialDaysRemaining: Int = 60,
    isTrialActive: Boolean = true,
    onOpenSubscription: () -> Unit = {},
    onSignOut: () -> Unit,
) {
    val s = LocalAppStrings.current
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
    var showSwitchAviaryDialog by remember { mutableStateOf(false) }
    var showEditAviaryDialog by remember { mutableStateOf(false) }
    var pendingInviteToJoin by remember { mutableStateOf<StaffInvite?>(null) }
    var pendingBackupJson by remember { mutableStateOf<String?>(null) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var updateStatus by remember { mutableStateOf<String?>(null) }
    var updateDownloadedReady by remember { mutableStateOf(false) }
    val appUpdateManager = remember(context) {
        runCatching { AppUpdateManagerFactory.create(context) }.getOrNull()
    }

    DisposableEffect(appUpdateManager) {
        val mgr = appUpdateManager
        if (mgr == null) {
            onDispose { }
        } else {
            val listener = InstallStateUpdatedListener { state ->
                when (state.installStatus()) {
                    InstallStatus.DOWNLOADING -> {
                        updateStatus = "Downloading update from Google Play..."
                    }
                    InstallStatus.DOWNLOADED -> {
                        updateDownloadedReady = true
                        updateStatus = "Update downloaded. Tap above to restart and install."
                    }
                    InstallStatus.FAILED -> {
                        updateStatus = "Update failed. Please try again on Google Play."
                    }
                    else -> Unit
                }
            }
            runCatching { mgr.registerListener(listener) }
            onDispose { runCatching { mgr.unregisterListener(listener) } }
        }
    }

    val playUpdateLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) {
            updateStatus = "Update cancelled"
        }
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
    val grantedDots = listOf(true, notifGranted, locGranted).count { it }
    val ext = LocalAviBreedColors.current

    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize()
            ) {
                MinimalScreenHeader(title = s.profile, onBack = onBack)

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 40.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Avatar, Identity & Edit Profile Card
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(20.dp),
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
                                                .background(ext.secondarySurface)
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
                                            tint = MaterialTheme.colorScheme.onPrimary,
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
                                Spacer(Modifier.height(12.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ext.secondarySurface,
                                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                                    modifier = Modifier
                                        .clickable { showEditProfile = true }
                                        .testTag("edit_profile_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                                        Text(s.editProfile, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }

                    // Active Aviary Summary Banner
                    item {
                        val clipboard = LocalClipboardManager.current
                        val avCode = data.activeAviary?.aviaryCode.orEmpty()
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenTeam)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(ext.warningContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = ext.warning, modifier = Modifier.size(19.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        data.activeAviary?.name ?: "My Aviary",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "${data.aviaries.size} aviaries · ${if (data.activeAviary?.ownerId == profile?.userId) "Owner" else (data.currentMember?.role ?: "Staff")}${if (avCode.isNotBlank()) " · Code: $avCode" else ""}",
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
                                    if (data.aviaries.size > 1) "Switch / Manage >" else "Manage >",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // AVIBREED Pro Subscription Card
                    item {
                        ProSubscriptionSummaryCard(
                            isProSubscribed = isProSubscribed,
                            planName = planName,
                            trialDaysRemaining = trialDaysRemaining,
                            isTrialActive = isTrialActive,
                            onClick = onOpenSubscription
                        )
                    }

                    // Preferences Section
                    item { AccentSectionHeader(s.preferences) }
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                // Appearance row with 4 segmented pills: White / Black / Sunset / Auto
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        ProfileLeadingBadge(Icons.Rounded.BrightnessMedium, ext.secondarySurface, MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(s.appearance, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                s.appearanceHint,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(50))
                                            .background(ext.secondarySurface)
                                            .padding(4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        listOf(
                                            "White" to s.themeWhite,
                                            "Black" to s.themeBlack,
                                            "Sunset" to s.themeSunset,
                                            "Auto" to s.themeAuto
                                        ).forEach { (mode, label) ->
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

                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        ProfileLeadingBadge(Icons.Rounded.Tune, ext.successContainer, ext.success)
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(s.workspaceMode, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                s.workspaceModeHint,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(50))
                                            .background(ext.secondarySurface)
                                            .padding(4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        listOf("Simple" to s.modeSimplified, "Advanced" to s.modeAdvanced).forEach { (modeKey, label) ->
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
                                    badgeBg = MaterialTheme.colorScheme.secondaryContainer,
                                    badgeTint = MaterialTheme.colorScheme.secondary,
                                    title = s.language,
                                    trailingText = languageDisplayLabel(profile?.preferredLanguage),
                                    testTag = "profile_language_button",
                                    onClick = { showLanguageDialog = true }
                                )
                                ProfileDivider()

                                ProfileActionRow(
                                    icon = Icons.Rounded.AttachMoney,
                                    badgeBg = ext.warningContainer,
                                    badgeTint = ext.warning,
                                    title = s.currency,
                                    trailingText = data.currencyCode,
                                    onClick = { showCurrencyDialog = true }
                                )
                                ProfileDivider()

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ProfileLeadingBadge(Icons.Rounded.Straighten, ext.secondarySurface, ext.accent)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(s.measurementUnits, style = MaterialTheme.typography.titleSmall)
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
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ProfileLeadingBadge(Icons.Rounded.NotificationsNone, ext.successContainer, ext.success)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(s.notificationsAiChecklist, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            if (profile?.notificationsEnabled != false) s.allOn else s.muted,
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
                                    badgeBg = ext.secondarySurface,
                                    badgeTint = MaterialTheme.colorScheme.primary,
                                    title = s.customAlarms,
                                    trailingText = "${data.alarms.count { it.enabled }} active",
                                    onClick = { showAlarmsDialog = true },
                                    testTag = "open_custom_alarms_button"
                                )
                                ProfileDivider()

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showPermissionsDialog = true }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ProfileLeadingBadge(Icons.Rounded.Security, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.secondary)
                                    Spacer(Modifier.width(12.dp))
                                    Text(s.managePermissions, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                                        repeat(3) { i ->
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(if (i < grantedDots) ext.success else ext.divider)
                                            )
                                        }
                                        Spacer(Modifier.width(6.dp))
                                        Text("$grantedDots of 3", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }

                    // Account & help
                    item { AccentSectionHeader(s.accountAndHelp) }
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ProfileActionRow(
                                    icon = Icons.Rounded.SwapHoriz,
                                    badgeBg = ext.secondarySurface,
                                    badgeTint = MaterialTheme.colorScheme.primary,
                                    title = "Switch Active Aviary",
                                    trailingText = "${data.activeAviary?.name ?: "Select"} (${data.aviaries.size})",
                                    testTag = "profile_switch_aviary_button",
                                    onClick = { showSwitchAviaryDialog = true }
                                )
                                ProfileDivider()
                                ProfileActionRow(
                                    icon = Icons.Rounded.Group,
                                    badgeBg = ext.successContainer,
                                    badgeTint = ext.success,
                                    title = s.teamAndMultiAviary,
                                    trailingText = "${data.aviaries.size} aviaries",
                                    onClick = onOpenTeam
                                )
                                ProfileDivider()
                                ProfileActionRow(
                                    icon = Icons.Rounded.Key,
                                    badgeBg = MaterialTheme.colorScheme.secondaryContainer,
                                    badgeTint = MaterialTheme.colorScheme.secondary,
                                    title = s.joinOwnerAviary,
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
                                    badgeBg = ext.warningContainer,
                                    badgeTint = ext.warning,
                                    title = s.contactSupport,
                                    onClick = { showSupportDialog = true }
                                )
                            }
                        }
                    }

                    // Data & privacy
                    item { AccentSectionHeader(s.dataAndPrivacy) }
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ProfileActionRow(
                                    icon = Icons.Rounded.Backup,
                                    badgeBg = ext.successContainer,
                                    badgeTint = ext.success,
                                    title = s.downloadDataBackup,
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
                                    badgeBg = ext.secondarySurface,
                                    badgeTint = MaterialTheme.colorScheme.primary,
                                    title = s.restoreBackup,
                                    onClick = { openFileLauncher.launch(arrayOf("application/json", "*/*")) },
                                    testTag = "restore_backup_btn"
                                )
                                ProfileDivider()
                                ProfileActionRow(
                                    icon = Icons.Rounded.Description,
                                    badgeBg = ext.secondarySurface,
                                    badgeTint = MaterialTheme.colorScheme.primary,
                                    title = "Terms of Service",
                                    onClick = onOpenTermsOfService,
                                    testTag = "open_terms_of_service_btn"
                                )
                                ProfileDivider()
                                ProfileActionRow(
                                    icon = Icons.Rounded.Security,
                                    badgeBg = ext.successContainer,
                                    badgeTint = ext.success,
                                    title = "Privacy Policy",
                                    onClick = onOpenPrivacyPolicy,
                                    testTag = "open_privacy_policy_btn"
                                )
                                ProfileDivider()
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = ext.warningContainer.copy(alpha = 0.5f),
                                    border = BorderStroke(1.dp, ext.warning.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp, vertical = 6.dp)
                                        .testTag("inactivity_cleanup_policy_card")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Alarm,
                                            contentDescription = null,
                                            tint = ext.warning,
                                            modifier = Modifier.size(20.dp).padding(top = 2.dp)
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = "Automatic Account Cleanup Policy",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Accounts with no active sign-in or aviary synchronization for 60 consecutive days will be automatically deleted to maintain database hygiene and protect dormant aviary records.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                ProfileDivider()
                                ProfileActionRow(
                                    icon = Icons.Rounded.DeleteForever,
                                    badgeBg = ext.alertContainer,
                                    badgeTint = ext.alert,
                                    title = s.deleteAccount,
                                    titleColor = ext.alert,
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
                                    tint = ext.alert,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    s.signOut,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ext.alert
                                )
                            }
                            val packageVersion = context.packageManager
                                .getPackageInfo(context.packageName, 0)
                                .versionName
                            OutlinedButton(
                                onClick = {
                                    if (updateDownloadedReady) {
                                        runCatching { appUpdateManager?.completeUpdate() }
                                        return@OutlinedButton
                                    }
                                    val mgr = appUpdateManager
                                    if (mgr == null) {
                                        val opened = openPlayStoreListing(context)
                                        updateStatus = if (opened) {
                                            "Opened Google Play Store to check for updates"
                                        } else {
                                            "Google Play Services unavailable on this device"
                                        }
                                        return@OutlinedButton
                                    }
                                    isCheckingUpdate = true
                                    updateStatus = null
                                    mgr.appUpdateInfo
                                        .addOnSuccessListener { info ->
                                            isCheckingUpdate = false
                                            when {
                                                info.installStatus() == InstallStatus.DOWNLOADED -> {
                                                    updateDownloadedReady = true
                                                    updateStatus = "Update downloaded. Tap above to restart and install."
                                                }
                                                info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE ||
                                                    info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> {
                                                    val updateType = when {
                                                        info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> AppUpdateType.IMMEDIATE
                                                        info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> AppUpdateType.FLEXIBLE
                                                        else -> null
                                                    }
                                                    if (updateType != null) {
                                                        val launched = runCatching {
                                                            mgr.startUpdateFlowForResult(
                                                                info,
                                                                playUpdateLauncher,
                                                                AppUpdateOptions.newBuilder(updateType).build()
                                                            )
                                                        }.getOrDefault(false)
                                                        if (!launched) {
                                                            openPlayStoreListing(context)
                                                        }
                                                    } else {
                                                        openPlayStoreListing(context)
                                                    }
                                                }
                                                else -> {
                                                    updateStatus = "You are using the latest version"
                                                }
                                            }
                                        }
                                        .addOnFailureListener {
                                            isCheckingUpdate = false
                                            val opened = openPlayStoreListing(context)
                                            updateStatus = if (opened) {
                                                "Opened Google Play Store to check for updates"
                                            } else {
                                                "Google Play Services unavailable on this device"
                                            }
                                        }
                                },
                                enabled = !isCheckingUpdate,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("check_app_update_button")
                            ) {
                                Icon(
                                    Icons.Rounded.SystemUpdate,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    when {
                                        isCheckingUpdate -> s.checking
                                        updateDownloadedReady -> "Restart to Install Update"
                                        else -> s.checkForUpdate
                                    }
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
    }

    if (showEditProfile) {
        var nameInput by remember(profile) { mutableStateOf(profile?.displayName.orEmpty()) }
        val (initialCountry, initialLocalPhone) = remember(profile?.phoneNumber) {
            parsePhoneWithCountry(profile?.phoneNumber.orEmpty())
        }
        var selectedCountry by remember(profile) { mutableStateOf(initialCountry) }
        var phoneInput by remember(profile) { mutableStateOf(initialLocalPhone) }
        var bioInput by remember(profile) { mutableStateOf(profile?.bio.orEmpty()) }
        var langInput by remember(profile) { mutableStateOf(languageDisplayLabel(profile?.preferredLanguage)) }

        val phoneValidationError = remember(selectedCountry, phoneInput) {
            validatePhoneForCountry(selectedCountry, phoneInput, required = false)
        }

        FormDialog(
            title = s.editProfile,
            onDismiss = { showEditProfile = false },
            saveEnabled = nameInput.isNotBlank() && phoneValidationError == null,
            onSave = {
                val fullPhone = formatFullPhoneNumber(selectedCountry, phoneInput)
                onUpdateProfileDetails(
                    nameInput.trim(),
                    fullPhone,
                    bioInput.trim(),
                    profile?.photoUrl.orEmpty(),
                    normalizeLanguageKey(langInput)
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
                modifier = Modifier.fillMaxWidth().testTag("edit_profile_name_input")
            )
            CountryPhoneNumberField(
                selectedCountry = selectedCountry,
                onCountrySelected = { selectedCountry = it },
                phoneNumber = phoneInput,
                onPhoneNumberChange = { phoneInput = it },
                label = "Phone / WhatsApp Number",
                testTagPrefix = "profile_edit",
                required = false
            )
            OutlinedTextField(
                value = bioInput,
                onValueChange = { bioInput = it },
                label = { Text("Breeder Bio / Specialties") },
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("edit_profile_bio_input")
            )
            DropdownSelector(
                s.language,
                langInput,
                SUPPORTED_LANGUAGES.map { it.displayLabel },
                onSelect = { langInput = it }
            )
        }
    }

    if (showLanguageDialog) {
        var lang by remember(profile) { mutableStateOf(languageDisplayLabel(profile?.preferredLanguage)) }
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(s.selectLanguage) },
            text = {
                DropdownSelector(
                    s.preferredLanguage,
                    lang,
                    SUPPORTED_LANGUAGES.map { it.displayLabel },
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
                        normalizeLanguageKey(lang)
                    )
                    showLanguageDialog = false
                }) { Text(s.save) }
            },
            dismissButton = {
                TextButton(onClick = { showLanguageDialog = false }) { Text(s.cancel) }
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
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Your aviary records sync securely to Cloud Firestore across your devices. Use JSON Backup anytime before major flock transfers.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "Support Email: help.avibreed@gmail.com",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:help.avibreed@gmail.com"))
                            )
                        }
                        showSupportDialog = false
                    }
                ) {
                    Text("Email Support")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSupportDialog = false }) { Text("Close") }
            }
        )
    }

    if (showDeleteAccountDialog) {
        var confirmText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            title = { Text("Delete Account?", color = ext.alert) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "This permanently removes your user profile and signs you out. Type DELETE below to confirm.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "Note: Inactive accounts with no sign-in or aviary sync activity for 60 consecutive days are also automatically scheduled for permanent deletion.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = confirmText,
                        onValueChange = { confirmText = it },
                        label = { Text("Type DELETE") },
                        singleLine = true,
                        shape = AvibreedFieldShape,
                        colors = avibreedFieldColors(),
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
                    colors = ButtonDefaults.buttonColors(containerColor = ext.alert)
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

    if (showSwitchAviaryDialog) {
        val currentUid = profile?.userId.orEmpty()
        AlertDialog(
            onDismissRequest = { showSwitchAviaryDialog = false },
            title = { Text("Switch Active Aviary", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    data.aviaries.forEach { av ->
                        val isActive = av.id == data.activeAviary?.id
                        val roleLabel = if (av.ownerId == currentUid) "Owner" else "Staff"
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isActive) MaterialTheme.colorScheme.primaryContainer else ext.secondarySurface,
                            border = BorderStroke(
                                width = if (isActive) 1.25.dp else 0.75.dp,
                                color = if (isActive) MaterialTheme.colorScheme.primary else ext.divider
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSwitchAviary(av.id)
                                    showSwitchAviaryDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(av.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        "$roleLabel${if (av.aviaryCode.isNotBlank()) " · Code: ${av.aviaryCode}" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = if (isActive) "Active" else "Switch",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showSwitchAviaryDialog = false
                    showJoinStaffDialog = true
                }) {
                    Text("Join Aviary as Staff")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSwitchAviaryDialog = false }) { Text("Close") }
            }
        )
    }

    if (showEditAviaryDialog) {
        EditAviaryNameDialog(
            currentName = data.activeAviary?.name ?: "My Aviary",
            onDismiss = { showEditAviaryDialog = false },
            onSave = { newName ->
                val active = data.activeAviary
                if (active != null) {
                    onUpdateAviary(newName, active.address, active.contactPhone, active.contactEmail, active.currencyCode, active.useMetricUnits, active.logoPath)
                } else {
                    onCreateAviary(newName, "", "", "", "USD", true, "")
                }
            }
        )
    }
}

@Composable
private fun EditAviaryNameDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var nameInput by remember { mutableStateOf(currentName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set / Change Aviary Name") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Enter the name for your aviary:")
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Aviary Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nameInput.isNotBlank()) {
                        onSave(nameInput.trim())
                        onDismiss()
                    }
                },
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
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
            .padding(horizontal = 16.dp, vertical = 12.dp),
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
    val ext = LocalAviBreedColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(0.75.dp)
            .background(ext.divider)
    )
}

@Composable
private fun PermissionStatusLine(
    label: String,
    status: String,
    granted: Boolean,
    onAction: (() -> Unit)? = null,
) {
    val ext = LocalAviBreedColors.current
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
                .background(if (granted) ext.success else ext.warning)
        )
    }
}

private fun openPlayStoreListing(context: Context): Boolean {
    val pkg = context.packageName
    val marketIntent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("market://details?id=$pkg")
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    if (runCatching { context.startActivity(marketIntent) }.isSuccess) {
        return true
    }
    val webIntent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("https://play.google.com/store/apps/details?id=$pkg")
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return runCatching { context.startActivity(webIntent) }.isSuccess
}
