package com.example.ui.components

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.util.ApkInstallCheck
import com.example.util.ApkUpdateInfo
import com.example.util.ApkUpdateManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.io.File

@Stable
class AppUpdateController(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    var updateInfo by mutableStateOf<ApkUpdateInfo?>(null)
        private set
    var isDialogOpen by mutableStateOf(false)
        private set
    var isDownloading by mutableStateOf(false)
        private set
    var progressPct by mutableStateOf<Int?>(null)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var downloadedApkFile by mutableStateOf<File?>(null)
        private set
    var signatureMismatch by mutableStateOf(false)
        private set
    var savedDownloadFileName by mutableStateOf<String?>(null)
        private set
    var isSavingToDownloads by mutableStateOf(false)
        private set
    var waitingForInstallPermission by mutableStateOf(false)
        private set

    fun openForUpdate(info: ApkUpdateInfo) {
        val versionChanged = updateInfo?.versionName != info.versionName
        updateInfo = info
        if (versionChanged) {
            errorMessage = null
            signatureMismatch = false
            savedDownloadFileName = null
            downloadedApkFile = null
        }
        isDialogOpen = true
    }

    fun dismiss() {
        if (!isDownloading && !isSavingToDownloads) {
            isDialogOpen = false
        }
    }

    fun onAppResumed() {
        if (waitingForInstallPermission) {
            val apk = downloadedApkFile
            if (apk != null && apk.exists() && ApkUpdateManager.canInstallPackages(context)) {
                waitingForInstallPermission = false
                errorMessage = null
                runCatching { ApkUpdateManager.installUpdate(context, apk) }
                    .onFailure { errorMessage = "Could not open package installer." }
            }
        }
    }

    fun startDownloadOrInstall() {
        val update = updateInfo ?: return
        if (isDownloading || isSavingToDownloads) return

        scope.launch {
            errorMessage = null
            signatureMismatch = false
            val cachedApk = downloadedApkFile
            val apk = if (cachedApk != null && cachedApk.exists()) {
                cachedApk
            } else {
                isDownloading = true
                progressPct = 0
                val result = runCatching {
                    ApkUpdateManager.downloadUpdate(
                        context = context,
                        downloadUrl = update.downloadUrl,
                        onProgress = { pct -> progressPct = pct }
                    )
                }.getOrNull()
                isDownloading = false
                result?.also { downloadedApkFile = it }
            }

            if (apk == null) {
                errorMessage = "Download failed. Check your connection or download directly in your browser."
                return@launch
            }

            when (ApkUpdateManager.checkApkCompatibility(context, apk)) {
                ApkInstallCheck.SIGNATURE_MISMATCH -> {
                    signatureMismatch = true
                    if (savedDownloadFileName == null && ApkUpdateManager.canAutoSaveToDownloads()) {
                        isSavingToDownloads = true
                        val saved = runCatching {
                            ApkUpdateManager.saveApkToDownloads(context, apk, update.versionName)
                        }.getOrNull()
                        isSavingToDownloads = false
                        if (saved != null) {
                            savedDownloadFileName = saved.fileName
                        }
                    }
                    errorMessage = null
                }
                ApkInstallCheck.VERSION_DOWNGRADE -> {
                    errorMessage = "Installed build is already newer than or equal to v${update.versionName}."
                }
                ApkInstallCheck.INVALID_ARCHIVE -> {
                    apk.delete()
                    downloadedApkFile = null
                    errorMessage = "Downloaded APK was incomplete. Tap Update Now to download again."
                }
                ApkInstallCheck.READY -> {
                    val launched = runCatching { ApkUpdateManager.installUpdate(context, apk) }.getOrElse { false }
                    if (!launched) {
                        waitingForInstallPermission = true
                        errorMessage = "Enable \"Install unknown apps\" in Settings, then return to install."
                    }
                }
            }
        }
    }

    fun saveApkToDownloadsOrLaunchSaf(launchSafCreateDocument: (String) -> Unit) {
        val update = updateInfo ?: return
        val apk = downloadedApkFile
        val suggestedName = ApkUpdateManager.suggestedApkFileName(update.versionName)

        if (apk == null || !apk.exists()) {
            ApkUpdateManager.openDirectApkDownload(context, update.downloadUrl, update.releaseUrl)
            return
        }

        if (ApkUpdateManager.canAutoSaveToDownloads()) {
            scope.launch {
                isSavingToDownloads = true
                errorMessage = null
                val saved = runCatching {
                    ApkUpdateManager.saveApkToDownloads(context, apk, update.versionName)
                }.getOrNull()
                isSavingToDownloads = false
                if (saved != null) {
                    savedDownloadFileName = saved.fileName
                } else {
                    launchSafCreateDocument(suggestedName)
                }
            }
        } else {
            launchSafCreateDocument(suggestedName)
        }
    }

    fun onSafDocumentCreated(uri: Uri?) {
        val update = updateInfo ?: return
        val apk = downloadedApkFile ?: return
        if (uri == null) return
        scope.launch {
            isSavingToDownloads = true
            errorMessage = null
            val ok = runCatching {
                ApkUpdateManager.writeApkToUri(context, apk, uri)
            }.getOrDefault(false)
            isSavingToDownloads = false
            if (ok) {
                savedDownloadFileName = ApkUpdateManager.suggestedApkFileName(update.versionName)
            } else {
                errorMessage = "Could not save APK file. Try Browser Download instead."
            }
        }
    }

    fun openDirectBrowserDownload() {
        val update = updateInfo ?: return
        ApkUpdateManager.openDirectApkDownload(context, update.downloadUrl, update.releaseUrl)
    }

    fun openAppInfoToUninstall() {
        ApkUpdateManager.openAppSettings(context)
    }

    fun openDownloadsFolder() {
        ApkUpdateManager.openDownloadsFolder(context)
    }

    fun openReleasePage() {
        val update = updateInfo ?: return
        ApkUpdateManager.openReleasePage(context, update.releaseUrl)
    }
}

@Composable
fun rememberAppUpdateController(): AppUpdateController {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val controller = remember(context, scope) {
        AppUpdateController(context, scope)
    }

    DisposableEffect(lifecycleOwner, controller) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                controller.onAppResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    return controller
}

@Composable
fun AppUpdateDialog(controller: AppUpdateController) {
    val update = controller.updateInfo ?: return
    if (!controller.isDialogOpen) return

    val safCreateApkLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.android.package-archive")
    ) { uri ->
        controller.onSafDocumentCreated(uri)
    }

    val suggestedFileName = ApkUpdateManager.suggestedApkFileName(update.versionName)
    val savedFileName = controller.savedDownloadFileName

    AlertDialog(
        onDismissRequest = { controller.dismiss() },
        icon = {
            Icon(
                imageVector = Icons.Rounded.SystemUpdate,
                contentDescription = "App update available",
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = if (controller.signatureMismatch) "Switch to Release Build" else "Update Available",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                ) {
                    Text(
                        text = "New: v${update.versionName}  •  Installed: v${update.currentVersionName.ifBlank { "1.0" }}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                if (controller.signatureMismatch) {
                    Text(
                        text = "Your currently installed app (e.g. an AI Studio or debug build) uses a different signing key than GitHub Release v${update.versionName}. GitHub Releases always keep the same release key, so future updates will install directly once you switch.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (savedFileName != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Saved to Downloads",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Saved to Downloads: $savedFileName\nThis file stays on your phone after you uninstall.",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = "Save the new APK to Downloads (or download it in your browser) BEFORE uninstalling, so you still have the installer once this app is removed.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Steps to update safely:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "1. Confirm $suggestedFileName is in Downloads (or tap Browser Download).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "2. Tap App Info to uninstall this old build (your cloud data stays synced).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "3. Open Files / Downloads and tap $suggestedFileName to install.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (savedFileName == null) {
                        Button(
                            onClick = {
                                controller.saveApkToDownloadsOrLaunchSaf { fileName ->
                                    safCreateApkLauncher.launch(fileName)
                                }
                            },
                            enabled = !controller.isSavingToDownloads,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_apk_downloads_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(if (controller.isSavingToDownloads) "Saving to Downloads..." else "Save APK to Downloads")
                        }
                    } else {
                        OutlinedButton(
                            onClick = { controller.openDownloadsFolder() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_downloads_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderOpen,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("View Downloads Folder")
                        }
                    }

                    OutlinedButton(
                        onClick = { controller.openDirectBrowserDownload() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("browser_download_apk_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInBrowser,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Download APK in Browser")
                    }
                } else {
                    Text(
                        text = "A newer AVIBREED release is available. Update now to get the latest fixes and features.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (update.isDebugBuild) {
                        Text(
                            text = "Note: If updating from an AI Studio/debug build to a GitHub Release APK, we'll save the new APK to Downloads first so you can uninstall once safely.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (update.releaseNotes.isNotBlank()) {
                        Text(
                            text = update.releaseNotes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (controller.isDownloading) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val pct = controller.progressPct
                        if (pct != null) {
                            LinearProgressIndicator(
                                progress = { (pct / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "Downloading APK... $pct%",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Text(
                                text = "Downloading APK...",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                val err = controller.errorMessage
                if (!err.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (controller.signatureMismatch) {
                if (savedFileName != null) {
                    Button(
                        onClick = { controller.openAppInfoToUninstall() },
                        modifier = Modifier.testTag("update_app_settings_button")
                    ) {
                        Text("App Info (Uninstall)")
                    }
                } else {
                    OutlinedButton(
                        onClick = { controller.openAppInfoToUninstall() },
                        modifier = Modifier.testTag("update_app_settings_button")
                    ) {
                        Text("App Info (Uninstall)")
                    }
                }
            } else {
                Button(
                    onClick = { controller.startDownloadOrInstall() },
                    enabled = !controller.isDownloading && !controller.isSavingToDownloads,
                    modifier = Modifier.testTag("update_now_button")
                ) {
                    Text(
                        when {
                            controller.isDownloading -> "Downloading..."
                            controller.downloadedApkFile?.exists() == true -> "Install Update"
                            else -> "Update Now"
                        }
                    )
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (!controller.signatureMismatch && update.releaseUrl.isNotBlank() && !controller.isDownloading) {
                    TextButton(
                        onClick = { controller.openReleasePage() },
                        modifier = Modifier.testTag("update_release_page_button")
                    ) {
                        Text("Release")
                    }
                }
                TextButton(
                    onClick = { controller.dismiss() },
                    enabled = !controller.isDownloading && !controller.isSavingToDownloads,
                    modifier = Modifier.testTag("update_later_button")
                ) {
                    Text("Later")
                }
            }
        },
        modifier = Modifier.testTag("app_update_dialog")
    )
}
