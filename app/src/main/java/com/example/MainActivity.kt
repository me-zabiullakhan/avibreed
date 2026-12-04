package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.UiState
import com.example.data.repository.AviaryCoreRepository
import com.example.data.repository.FirestoreProvider
import com.example.data.repository.toUserFriendlyMessage
import com.example.ui.auth.AuthResult
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.CredentialAuthManager
import com.example.ui.auth.ModeSelectionScreen
import com.example.ui.auth.StaffAuthResult
import com.example.ui.birds.AnimalsScreen
import com.example.ui.birds.BirdDetailScreen
import com.example.ui.birds.BirdsScreen
import com.example.ui.breeding.BreedingScreen
import com.example.ui.breeding.ChicksScreen
import com.example.ui.breeding.PairDetailScreen
import com.example.ui.calendar.CalendarScreen
import com.example.ui.calendar.NotificationsScreen
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.more.CagesScreen
import com.example.ui.more.CustomersAndSalesScreen
import com.example.ui.more.FinanceScreen
import com.example.ui.more.HealthScreen
import com.example.ui.more.InventoryScreen
import com.example.ui.more.MoreHubScreen
import com.example.ui.more.ProfileAndSettingsScreen
import com.example.ui.more.ReportsScreen
import com.example.ui.more.ShowcaseScreen
import com.example.ui.more.TeamAndAviaryScreen
import com.example.ui.species.SpeciesScreen
import com.example.ui.theme.AvibreedTheme
import com.example.ui.theme.HeroIndigoStart
import com.example.ui.theme.HeroPlumEnd
import com.example.ui.theme.LocalResolvedVisualTheme
import com.example.ui.theme.ResolvedVisualTheme
import com.example.ui.theme.SunsetHeroEnd
import com.example.ui.theme.SunsetHeroStart
import androidx.compose.material3.OutlinedButton
import com.example.util.ApkInstallCheck
import com.example.util.ApkUpdateInfo
import com.example.util.ApkUpdateManager
import com.example.util.NotificationHelper
import com.example.util.configureAppCheck
import com.example.viewmodel.AviaryWorkspaceData
import com.example.viewmodel.AvibreedViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.io.File

sealed interface AppDestination {
    data object Dashboard : AppDestination
    data object Birds : AppDestination
    data class BirdDetail(val birdId: String) : AppDestination
    data object Breeding : AppDestination
    data class PairDetail(val pairId: String) : AppDestination
    data object Chicks : AppDestination
    data object Calendar : AppDestination
    data object Notifications : AppDestination
    data object Showcase : AppDestination
    data object Animals : AppDestination
    data object Profile : AppDestination
    data object More : AppDestination
    data object Species : AppDestination
    data object Cages : AppDestination
    data object Inventory : AppDestination
    data object Health : AppDestination
    data object CustomersSales : AppDestination
    data object Finance : AppDestination
    data object Reports : AppDestination
    data object Team : AppDestination
    data object Settings : AppDestination
}

private data class TopTab(
    val dest: AppDestination,
    val label: String,
    val icon: ImageVector,
    val tag: String,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        NotificationHelper.ensureChannel(this)
        setContent {
            AvibreedRoot()
        }
    }
}

@Composable
fun AvibreedRoot() {
    val context = LocalContext.current
    if (FirebaseApp.getApps(context).isEmpty()) {
        AvibreedTheme(themeMode = "White") {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                ) {
                    Text(
                        "Firebase configuration missing",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "The app cannot start because google-services.json was not included in this APK.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        return
    }

    val scope = rememberCoroutineScope()
    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
    var authChecked by remember { mutableStateOf(false) }
    var signInLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var aviaryProvisionedUid by remember { mutableStateOf<String?>(null) }
    var provisioningError by remember { mutableStateOf<String?>(null) }
    var activeThemeMode by remember { mutableStateOf("White") }
    var holdAuthScreenForFlow by remember { mutableStateOf(false) }

    var startupUpdateInfo by remember { mutableStateOf<ApkUpdateInfo?>(null) }
    var updateDialogDismissed by remember { mutableStateOf(false) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var downloadProgressPct by remember { mutableStateOf<Int?>(null) }
    var updateDialogError by remember { mutableStateOf<String?>(null) }
    var downloadedApkFile by remember { mutableStateOf<File?>(null) }
    var waitingForInstallPermission by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser == null) {
                aviaryProvisionedUid = null
                activeThemeMode = "White"
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    DisposableEffect(lifecycleOwner, waitingForInstallPermission, downloadedApkFile) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && waitingForInstallPermission) {
                val apk = downloadedApkFile
                if (apk != null && apk.exists() && ApkUpdateManager.canInstallPackages(context)) {
                    waitingForInstallPermission = false
                    updateDialogError = null
                    runCatching { ApkUpdateManager.installUpdate(context, apk) }
                        .onFailure { updateDialogError = "Could not open package installer." }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        launch {
            startupUpdateInfo = runCatching { ApkUpdateManager.checkForUpdate(context) }.getOrNull()
        }
        if (currentUser == null) {
            currentUser = CredentialAuthManager.attemptAutoSignIn(context)
        }
        authChecked = true
    }

    LaunchedEffect(currentUser?.uid, holdAuthScreenForFlow) {
        val user = currentUser
        if (user != null && !holdAuthScreenForFlow && aviaryProvisionedUid != user.uid) {
            provisioningError = null
            val db = FirestoreProvider.getDatabase(context)
            val coreRepo = AviaryCoreRepository(db)
            coreRepo.ensureUserAndDefaultAviary(user)
                .onSuccess { aviaryProvisionedUid = user.uid }
                .onFailure { err -> provisioningError = err.toUserFriendlyMessage() }
        }
    }

    AvibreedTheme(themeMode = activeThemeMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val user = currentUser
            when {
                !authChecked -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                user == null || holdAuthScreenForFlow -> {
                    AuthScreen(
                        isLoading = signInLoading,
                        errorMessage = authError,
                        onGoogleSignIn = {
                            scope.launch {
                                signInLoading = true
                                authError = null
                                holdAuthScreenForFlow = false
                                when (val res = CredentialAuthManager.onGoogleSignInClicked(context)) {
                                    is AuthResult.Success -> currentUser = res.user
                                    AuthResult.Cancelled -> Unit
                                    is AuthResult.Error -> authError = res.message
                                }
                                signInLoading = false
                            }
                        },
                        onEmailSignIn = { email, pass, onDone ->
                            scope.launch {
                                signInLoading = true
                                authError = null
                                holdAuthScreenForFlow = false
                                val res = CredentialAuthManager.signInWithEmail(email, pass)
                                when (res) {
                                    is AuthResult.Success -> {
                                        currentUser = res.user
                                        onDone(Result.success(res.user))
                                    }
                                    AuthResult.Cancelled -> Unit
                                    is AuthResult.Error -> {
                                        authError = res.message
                                        onDone(Result.failure(Exception(res.message)))
                                    }
                                }
                                signInLoading = false
                            }
                        },
                        onEmailSignUp = { name, email, pass, onDone ->
                            scope.launch {
                                signInLoading = true
                                authError = null
                                holdAuthScreenForFlow = true
                                val res = CredentialAuthManager.signUpWithEmail(name, email, pass)
                                when (res) {
                                    is AuthResult.Success -> {
                                        currentUser = res.user
                                        onDone(Result.success(res.user))
                                    }
                                    AuthResult.Cancelled -> {
                                        holdAuthScreenForFlow = false
                                    }
                                    is AuthResult.Error -> {
                                        holdAuthScreenForFlow = false
                                        authError = res.message
                                        onDone(Result.failure(Exception(res.message)))
                                    }
                                }
                                signInLoading = false
                            }
                        },
                        onForgotPassword = { email, onDone ->
                            scope.launch {
                                val res = CredentialAuthManager.sendPasswordReset(email)
                                onDone(res)
                            }
                        },
                        onStaffSignIn = { aviaryCode, email, pass, onDone ->
                            scope.launch {
                                signInLoading = true
                                authError = null
                                holdAuthScreenForFlow = true
                                when (val authRes = CredentialAuthManager.signInOrRegisterStaffWithEmail(email, pass)) {
                                    is StaffAuthResult.Error -> {
                                        holdAuthScreenForFlow = false
                                        authError = authRes.message
                                        onDone(Result.failure(Exception(authRes.message)))
                                    }
                                    is StaffAuthResult.Success -> {
                                        val authUser = authRes.user
                                        runCatching { authUser.getIdToken(true).await() }
                                        val db = FirestoreProvider.getDatabase(context)
                                        val coreRepo = AviaryCoreRepository(db)
                                        val claimRes = coreRepo.claimStaffInviteWithCredentials(aviaryCode, email, pass)
                                        claimRes.onSuccess { invite ->
                                            if (authUser.displayName.isNullOrBlank() && invite.displayName.isNotBlank()) {
                                                runCatching {
                                                    authUser.updateProfile(
                                                        userProfileChangeRequest { displayName = invite.displayName }
                                                    ).await()
                                                }
                                            }
                                            coreRepo.ensureUserAndDefaultAviary(authUser)
                                                .onSuccess { aviaryProvisionedUid = authUser.uid }
                                                .onFailure { err -> provisioningError = err.toUserFriendlyMessage() }
                                            currentUser = authUser
                                            holdAuthScreenForFlow = false
                                            onDone(Result.success(Unit))
                                        }.onFailure { err ->
                                            if (authRes.createdNewUser) {
                                                runCatching { authUser.delete().await() }
                                            }
                                            CredentialAuthManager.signOut(context)
                                            currentUser = null
                                            val friendly = err.toUserFriendlyMessage()
                                            authError = friendly
                                            holdAuthScreenForFlow = false
                                            onDone(Result.failure(Exception(friendly)))
                                        }
                                    }
                                }
                                signInLoading = false
                            }
                        },
                        onStaffGoogleSignIn = { aviaryCode, email, pass, onDone ->
                            scope.launch {
                                signInLoading = true
                                authError = null
                                holdAuthScreenForFlow = true
                                when (val gRes = CredentialAuthManager.onGoogleSignInClicked(context)) {
                                    is AuthResult.Cancelled -> {
                                        holdAuthScreenForFlow = false
                                    }
                                    is AuthResult.Error -> {
                                        holdAuthScreenForFlow = false
                                        authError = gRes.message
                                        onDone(Result.failure(Exception(gRes.message)))
                                    }
                                    is AuthResult.Success -> {
                                        val authUser = gRes.user
                                        runCatching { authUser.getIdToken(true).await() }
                                        val db = FirestoreProvider.getDatabase(context)
                                        val coreRepo = AviaryCoreRepository(db)
                                        val claimRes = coreRepo.claimStaffInviteWithCredentials(aviaryCode, email, pass)
                                        claimRes.onSuccess {
                                            coreRepo.ensureUserAndDefaultAviary(authUser)
                                                .onSuccess { aviaryProvisionedUid = authUser.uid }
                                                .onFailure { err -> provisioningError = err.toUserFriendlyMessage() }
                                            currentUser = authUser
                                            holdAuthScreenForFlow = false
                                            onDone(Result.success(Unit))
                                        }.onFailure { err ->
                                            CredentialAuthManager.signOut(context)
                                            currentUser = null
                                            val friendly = err.toUserFriendlyMessage()
                                            authError = friendly
                                            holdAuthScreenForFlow = false
                                            onDone(Result.failure(Exception(friendly)))
                                        }
                                    }
                                }
                                signInLoading = false
                            }
                        },
                        onOtpVerificationComplete = {
                            holdAuthScreenForFlow = false
                        }
                    )
                }
                provisioningError != null -> {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.widthIn(max = 420.dp)
                        ) {
                            Text("Unable to initialize aviary", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text(provisioningError.orEmpty(), style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(onClick = {
                                    scope.launch {
                                        provisioningError = null
                                        val db = FirestoreProvider.getDatabase(context)
                                        AviaryCoreRepository(db).ensureUserAndDefaultAviary(user)
                                            .onSuccess { aviaryProvisionedUid = user.uid }
                                            .onFailure { err -> provisioningError = err.toUserFriendlyMessage() }
                                    }
                                }) {
                                    Text("Retry")
                                }
                                OutlinedButton(onClick = {
                                    scope.launch {
                                        CredentialAuthManager.signOut(context)
                                        currentUser = null
                                        provisioningError = null
                                        aviaryProvisionedUid = null
                                        activeThemeMode = "White"
                                    }
                                }) {
                                    Text("Sign out")
                                }
                            }
                        }
                    }
                }
                aviaryProvisionedUid != user.uid -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(12.dp))
                            Text("Preparing your AVIBREED workspace...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                else -> {
                    key(user.uid) {
                        val vm: AvibreedViewModel = viewModel(factory = AvibreedViewModel.factory(context, user.uid))
                        AvibreedWorkspaceShell(
                            vm = vm,
                            onThemeResolved = { mode -> activeThemeMode = mode },
                            onSignOut = {
                                scope.launch {
                                    CredentialAuthManager.signOut(context)
                                    currentUser = null
                                    aviaryProvisionedUid = null
                                    activeThemeMode = "White"
                                }
                            }
                        )
                    }
                }
            }

            val update = startupUpdateInfo
            if (update != null && !updateDialogDismissed) {
                var apkSignatureMismatch by remember(update.versionName) { mutableStateOf(false) }
                StartupApkUpdateDialog(
                    update = update,
                    isDownloading = isDownloadingUpdate,
                    progressPct = downloadProgressPct,
                    errorMessage = updateDialogError,
                    hasDownloadedApk = downloadedApkFile?.exists() == true,
                    signatureMismatch = apkSignatureMismatch,
                    onUpdateNow = {
                        if (!isDownloadingUpdate) {
                            scope.launch {
                                updateDialogError = null
                                apkSignatureMismatch = false
                                val cachedApk = downloadedApkFile
                                val apk = if (cachedApk != null && cachedApk.exists()) {
                                    cachedApk
                                } else {
                                    isDownloadingUpdate = true
                                    downloadProgressPct = 0
                                    val result = runCatching {
                                        ApkUpdateManager.downloadUpdate(
                                            context = context,
                                            downloadUrl = update.downloadUrl,
                                            onProgress = { pct -> downloadProgressPct = pct }
                                        )
                                    }.getOrNull()
                                    isDownloadingUpdate = false
                                    result?.also { downloadedApkFile = it }
                                }
                                if (apk == null) {
                                    updateDialogError = "Download failed. Check your connection or open the release page."
                                } else {
                                    when (ApkUpdateManager.checkApkCompatibility(context, apk)) {
                                        ApkInstallCheck.SIGNATURE_MISMATCH -> {
                                            apkSignatureMismatch = true
                                            updateDialogError = "This installed copy uses a different signing key than the GitHub release. First tap Download APK to open the release page, then download app-release.apk and confirm it is saved to Downloads. Only then uninstall this app from App Info and install the saved APK from Downloads. Uninstalling removes this app's local data. Future updates from the GitHub release should install normally."
                                        }
                                        ApkInstallCheck.VERSION_DOWNGRADE -> {
                                            updateDialogError = "Installed build is already newer than or equal to v${update.versionName}."
                                        }
                                        ApkInstallCheck.INVALID_ARCHIVE -> {
                                            apk.delete()
                                            downloadedApkFile = null
                                            updateDialogError = "Downloaded APK was incomplete. Tap Update Now to download again."
                                        }
                                        ApkInstallCheck.READY -> {
                                            val launched = runCatching { ApkUpdateManager.installUpdate(context, apk) }.getOrElse { false }
                                            if (!launched) {
                                                waitingForInstallPermission = true
                                                updateDialogError = "Enable \"Install unknown apps\" in Settings, then return to install."
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    },
                    onOpenAppSettings = {
                        ApkUpdateManager.openAppSettings(context)
                    },
                    onOpenReleasePage = {
                        ApkUpdateManager.openReleasePage(context, update.releaseUrl)
                    },
                    onDismiss = {
                        if (!isDownloadingUpdate) {
                            updateDialogDismissed = true
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun StartupApkUpdateDialog(
    update: ApkUpdateInfo,
    isDownloading: Boolean,
    progressPct: Int?,
    errorMessage: String?,
    hasDownloadedApk: Boolean,
    signatureMismatch: Boolean,
    onUpdateNow: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenReleasePage: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.SystemUpdate,
                contentDescription = "App update available",
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "Update Available",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                Text(
                    text = "A newer AVIBREED release is available. Update now to get the latest fixes and features.",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (update.isDebugBuild && !signatureMismatch) {
                    Text(
                        text = "Note: If updating from a debug/test build to a GitHub Release APK, Android may ask you to uninstall the old build once.",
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
                if (isDownloading) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (progressPct != null) {
                            LinearProgressIndicator(
                                progress = { (progressPct / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "Downloading APK... $progressPct%",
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
                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (signatureMismatch) {
                Button(
                    onClick = onOpenAppSettings,
                    modifier = Modifier.testTag("update_app_settings_button")
                ) {
                    Text("App Info (Uninstall)")
                }
            } else {
                Button(
                    onClick = onUpdateNow,
                    enabled = !isDownloading,
                    modifier = Modifier.testTag("update_now_button")
                ) {
                    Text(
                        when {
                            isDownloading -> "Downloading..."
                            hasDownloadedApk -> "Install Update"
                            else -> "Update Now"
                        }
                    )
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (update.releaseUrl.isNotBlank() && !isDownloading) {
                    TextButton(onClick = onOpenReleasePage) {
                        Text(if (signatureMismatch) "Download APK" else "Release")
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    enabled = !isDownloading,
                    modifier = Modifier.testTag("update_later_button")
                ) {
                    Text("Later")
                }
            }
        },
        modifier = Modifier.testTag("app_update_dialog")
    )
}

@Composable
private fun AvibreedWorkspaceShell(
    vm: AvibreedViewModel,
    onThemeResolved: (String) -> Unit,
    onSignOut: () -> Unit,
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val aiChecklistLoading by vm.aiChecklistLoading.collectAsStateWithLifecycle()
    val weatherState by vm.weatherState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val resolvedData = (uiState as? UiState.Success<AviaryWorkspaceData>)?.data
    val resolvedThemeMode = resolvedData?.userProfile?.themeMode ?: "White"
    val needsModeSelection = resolvedData?.userProfile != null && !resolvedData.userProfile.modeSelected
    val isSimpleMode = resolvedData?.userProfile?.experienceMode == "Simple"

    LaunchedEffect(resolvedThemeMode) {
        onThemeResolved(resolvedThemeMode)
    }

    LaunchedEffect(vm) {
        vm.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    var breedingInitialTab by remember { mutableIntStateOf(0) }
    var breedingTabSeq by remember { mutableIntStateOf(0) }
    var isSavingMode by remember { mutableStateOf(false) }

    val backstack = remember { mutableStateListOf<AppDestination>(AppDestination.Dashboard) }
    val currentDest = backstack.lastOrNull() ?: if (isSimpleMode) AppDestination.Birds else AppDestination.Dashboard

    fun navigateTo(dest: AppDestination) {
        if (backstack.lastOrNull() != dest) {
            backstack.add(dest)
        }
    }

    fun switchTab(dest: AppDestination) {
        backstack.clear()
        backstack.add(dest)
    }

    fun openBreedingOverview() {
        breedingInitialTab = 0
        breedingTabSeq++
        switchTab(AppDestination.Breeding)
    }

    fun openPairs() {
        breedingInitialTab = 1
        breedingTabSeq++
        switchTab(AppDestination.Breeding)
    }

    fun navigateBack() {
        val homeTab = if (isSimpleMode) AppDestination.Birds else AppDestination.Dashboard
        if (backstack.size > 1) {
            backstack.removeAt(backstack.lastIndex)
        } else if (currentDest != homeTab) {
            switchTab(homeTab)
        }
    }

    LaunchedEffect(isSimpleMode, currentDest) {
        if (isSimpleMode && currentDest !in listOf(
                AppDestination.Birds,
                AppDestination.Breeding,
                AppDestination.Chicks,
                AppDestination.Showcase,
                AppDestination.Notifications,
                AppDestination.Profile,
                AppDestination.Settings,
                AppDestination.Team
            ) && currentDest !is AppDestination.BirdDetail && currentDest !is AppDestination.PairDetail
        ) {
            switchTab(AppDestination.Birds)
        }
    }

    val homeRootDest = if (isSimpleMode) AppDestination.Birds else AppDestination.Dashboard
    BackHandler(enabled = !needsModeSelection && (backstack.size > 1 || currentDest != homeRootDest)) {
        navigateBack()
    }

    val tabs = if (isSimpleMode) {
        listOf(
            TopTab(AppDestination.Birds, "Birds", Icons.Rounded.Pets, "nav_birds"),
            TopTab(AppDestination.Breeding, "Pairs", Icons.Rounded.Favorite, "nav_breeding"),
            TopTab(AppDestination.Chicks, "Chicks", Icons.Rounded.Eco, "nav_chicks"),
        )
    } else {
        listOf(
            TopTab(AppDestination.Dashboard, "Home", Icons.Rounded.Home, "nav_dashboard"),
            TopTab(AppDestination.Birds, "Birds", Icons.Rounded.Pets, "nav_birds"),
            TopTab(AppDestination.Breeding, "Pairs", Icons.Rounded.Favorite, "nav_breeding"),
            TopTab(AppDestination.Chicks, "Chicks", Icons.Rounded.Eco, "nav_chicks"),
            TopTab(AppDestination.More, "More", Icons.Rounded.GridView, "nav_more"),
        )
    }
    val isTopTab = !needsModeSelection && tabs.any { it.dest == currentDest }
    val useRail = LocalConfiguration.current.screenWidthDp >= 700

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = if (isTopTab && !useRail) {
                    Modifier.padding(bottom = 84.dp)
                } else {
                    Modifier
                }
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (isTopTab && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        tabs.forEach { tab ->
                            NavigationRailItem(
                                selected = currentDest == tab.dest,
                                onClick = {
                                    if (tab.dest == AppDestination.Breeding) openPairs()
                                    else switchTab(tab.dest)
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (val state = uiState) {
                        UiState.Loading -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                        is UiState.Error -> {
                            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Could not load aviary data", style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.height(6.dp))
                                    Text(state.message, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        is UiState.Success<AviaryWorkspaceData> -> {
                            val data = state.data
                            if (data.userProfile != null && !data.userProfile.modeSelected) {
                                ModeSelectionScreen(
                                    userName = data.userProfile.displayName,
                                    isSavingMode = isSavingMode,
                                    pendingStaffInvites = data.myPendingStaffInvites,
                                    defaultEmail = data.userProfile.email,
                                    onSelectMode = { mode ->
                                        if (!isSavingMode) {
                                            isSavingMode = true
                                            vm.updateExperienceMode(mode) { ok ->
                                                isSavingMode = false
                                                if (ok) {
                                                    switchTab(if (mode == "Simple") AppDestination.Birds else AppDestination.Dashboard)
                                                }
                                            }
                                        }
                                    },
                                    onJoinAsStaff = vm::joinAviaryAsStaff,
                                )
                            } else when (currentDest) {
                                AppDestination.Dashboard -> DashboardScreen(
                                    data = data,
                                    onSwitchAviary = vm::switchAviary,
                                    onSelectThemeMode = vm::updateThemeMode,
                                    onUpdateWidgets = { widgets ->
                                        vm.updatePreferences(data.currencyCode, data.useMetricUnits, widgets = widgets)
                                    },
                                    onOpenBirds = { switchTab(AppDestination.Birds) },
                                    onOpenBirdDetail = { id -> navigateTo(AppDestination.BirdDetail(id)) },
                                    onOpenBreeding = { openBreedingOverview() },
                                    onOpenPairs = { openPairs() },
                                    onOpenCalendar = { navigateTo(AppDestination.Calendar) },
                                    onOpenNotifications = { navigateTo(AppDestination.Notifications) },
                                    onOpenProfile = { navigateTo(AppDestination.Profile) },
                                    onOpenShowcase = { navigateTo(AppDestination.Showcase) },
                                    onOpenAnimals = { navigateTo(AppDestination.Animals) },
                                    onOpenSpecies = { navigateTo(AppDestination.Species) },
                                    onOpenFinance = { navigateTo(AppDestination.Finance) },
                                    onOpenHealth = { navigateTo(AppDestination.Health) },
                                    onOpenCages = { navigateTo(AppDestination.Cages) },
                                    onOpenInventory = { navigateTo(AppDestination.Inventory) },
                                    onOpenCustomers = { navigateTo(AppDestination.CustomersSales) },
                                    onOpenReports = { navigateTo(AppDestination.Reports) },
                                )
                                AppDestination.Birds -> BirdsScreen(
                                    data = data,
                                    onOpenProfile = if (isSimpleMode) ({ navigateTo(AppDestination.Profile) }) else null,
                                    onOpenShowcase = if (isSimpleMode) ({ navigateTo(AppDestination.Showcase) }) else null,
                                    onOpenNotifications = if (isSimpleMode) ({ navigateTo(AppDestination.Notifications) }) else null,
                                    onOpenBirdDetail = { id -> navigateTo(AppDestination.BirdDetail(id)) },
                                    onSaveBird = vm::saveBird,
                                    onBulkSaveBirds = vm::bulkSaveBirds,
                                    onDeleteBird = vm::deleteBird,
                                )
                                is AppDestination.BirdDetail -> BirdDetailScreen(
                                    birdId = currentDest.birdId,
                                    data = data,
                                    onBack = { navigateBack() },
                                    onSaveBird = vm::saveBird,
                                    onDeleteBird = vm::deleteBird,
                                    onTransferCage = vm::transferBirdCage,
                                    onTransferAviary = vm::transferBirdToAviary,
                                    onTransferByCode = vm::requestBirdTransferByCode,
                                    onCompleteSale = { sale, bird -> vm.completeSale(sale, bird = bird) },
                                    onSelectBird = { id -> navigateTo(AppDestination.BirdDetail(id)) },
                                    onOpenShowcase = { navigateTo(AppDestination.Showcase) },
                                    onOpenPairDetail = { id -> navigateTo(AppDestination.PairDetail(id)) },
                                    onSavePair = vm::savePair,
                                    onSaveShowcase = vm::saveShowcase,
                                )
                                AppDestination.Breeding -> BreedingScreen(
                                    data = data,
                                    initialTab = breedingInitialTab,
                                    tabSelectionSeq = breedingTabSeq,
                                    isSimpleMode = isSimpleMode,
                                    weatherState = weatherState,
                                    useMetricUnits = data.useMetricUnits,
                                    onRefreshLocationWeather = vm::refreshWeather,
                                    onSearchWeatherCity = vm::searchCityWeather,
                                    onOpenProfile = if (isSimpleMode) ({ navigateTo(AppDestination.Profile) }) else null,
                                    onOpenShowcase = if (isSimpleMode) ({ navigateTo(AppDestination.Showcase) }) else null,
                                    onOpenNotifications = if (isSimpleMode) ({ navigateTo(AppDestination.Notifications) }) else null,
                                    onOpenBirds = { switchTab(AppDestination.Birds) },
                                    onOpenCalendar = { navigateTo(AppDestination.Calendar) },
                                    onOpenAnimals = { navigateTo(AppDestination.Animals) },
                                    onOpenPairDetail = { id -> navigateTo(AppDestination.PairDetail(id)) },
                                    onSavePair = vm::savePair,
                                    onUpdatePairStatus = vm::updatePairStatus,
                                    onSaveClutch = vm::saveClutch,
                                    onSaveEgg = vm::saveEgg,
                                    onAddEggToPair = vm::addEggToPair,
                                    onHatchEggToChick = vm::hatchEggToChick,
                                    onSaveIncubator = vm::saveIncubator,
                                )
                                is AppDestination.PairDetail -> PairDetailScreen(
                                    pairId = currentDest.pairId,
                                    data = data,
                                    onBack = { navigateBack() },
                                    onOpenBirdDetail = { id -> navigateTo(AppDestination.BirdDetail(id)) },
                                    onSavePair = vm::savePair,
                                    onUpdatePairStatus = vm::updatePairStatus,
                                    onDeletePair = vm::deletePair,
                                    onSaveClutch = vm::saveClutch,
                                    onSaveEgg = vm::saveEgg,
                                    onAddEggToPair = vm::addEggToPair,
                                    onHatchEggToChick = vm::hatchEggToChick,
                                    onSaveIncome = vm::saveIncome,
                                    onSaveExpense = vm::saveExpense,
                                )
                                AppDestination.Chicks -> ChicksScreen(
                                    data = data,
                                    onOpenProfile = if (isSimpleMode) ({ navigateTo(AppDestination.Profile) }) else null,
                                    onOpenShowcase = if (isSimpleMode) ({ navigateTo(AppDestination.Showcase) }) else null,
                                    onOpenNotifications = if (isSimpleMode) ({ navigateTo(AppDestination.Notifications) }) else null,
                                    onSaveChick = vm::saveChick,
                                    onPromoteChick = vm::promoteChick,
                                )
                                AppDestination.Calendar -> CalendarScreen(
                                    data = data,
                                    onBack = { navigateBack() },
                                    onOpenNotifications = { navigateTo(AppDestination.Notifications) },
                                    onSaveTask = vm::saveTask,
                                    onToggleTask = vm::toggleTask,
                                    onLogNotification = vm::logNotification,
                                    onMarkNotificationRead = vm::markNotificationRead,
                                )
                                AppDestination.Notifications -> NotificationsScreen(
                                    data = data,
                                    aiChecklistLoading = aiChecklistLoading,
                                    onBack = { navigateBack() },
                                    onGenerateAiChecklist = vm::generateAiChecklist,
                                    onMarkRead = vm::markNotificationRead,
                                    onMarkAllRead = vm::markAllNotificationsRead,
                                    onConvertToTask = vm::convertNotificationToTask,
                                    onDeleteNotification = vm::deleteNotification,
                                    onRespondTransfer = vm::respondToBirdTransfer,
                                )
                                AppDestination.Showcase -> ShowcaseScreen(
                                    data = data,
                                    onBack = { navigateBack() },
                                    onSaveShowcase = vm::saveShowcase,
                                    onLookupPrivateShowcase = vm::lookupPrivateShowcase,
                                )
                                AppDestination.Animals -> AnimalsScreen(
                                    data = data,
                                    onBack = { navigateBack() },
                                    onSaveAnimal = vm::saveAnimal,
                                    onDeleteAnimal = vm::deleteAnimal,
                                )
                                AppDestination.More -> MoreHubScreen(
                                    data = data,
                                    onOpenNotifications = { navigateTo(AppDestination.Notifications) },
                                    onOpenShowcase = { navigateTo(AppDestination.Showcase) },
                                    onOpenAnimals = { navigateTo(AppDestination.Animals) },
                                    onOpenCalendar = { navigateTo(AppDestination.Calendar) },
                                    onOpenCages = { navigateTo(AppDestination.Cages) },
                                    onOpenInventory = { navigateTo(AppDestination.Inventory) },
                                    onOpenHealth = { navigateTo(AppDestination.Health) },
                                    onOpenCustomers = { navigateTo(AppDestination.CustomersSales) },
                                    onOpenFinance = { navigateTo(AppDestination.Finance) },
                                    onOpenReports = { navigateTo(AppDestination.Reports) },
                                    onOpenSpecies = { navigateTo(AppDestination.Species) },
                                    onOpenTeam = { navigateTo(AppDestination.Team) },
                                    onOpenSettings = { navigateTo(AppDestination.Profile) },
                                )
                                AppDestination.Species -> SpeciesScreen(
                                    data = data,
                                    onBack = { navigateBack() },
                                    onSaveSpecies = vm::saveSpecies,
                                    onDeleteSpecies = vm::deleteSpecies,
                                    onSyncCatalog = vm::syncSpeciesCatalog,
                                )
                                AppDestination.Cages -> CagesScreen(
                                    data = data,
                                    onBack = { navigateBack() },
                                    onSaveCage = vm::saveCage,
                                )
                                AppDestination.Inventory -> InventoryScreen(
                                    data = data,
                                    onBack = { navigateBack() },
                                    onSaveItem = vm::saveInventoryItem,
                                    onSaveSupplier = vm::saveSupplier,
                                )
                                AppDestination.Health -> HealthScreen(
                                    data = data,
                                    onBack = { navigateBack() },
                                    onSaveHealthRecord = vm::saveHealthRecord,
                                )
                                AppDestination.CustomersSales -> CustomersAndSalesScreen(
                                    data = data,
                                    onBack = { navigateBack() },
                                    onSaveCustomer = vm::saveCustomer,
                                    onCompleteSale = { sale, bird -> vm.completeSale(sale, bird = bird) },
                                    onAddPayment = vm::addSalePayment,
                                )
                                AppDestination.Finance -> FinanceScreen(
                                    data = data,
                                    onBack = { navigateBack() },
                                    onSaveExpense = vm::saveExpense,
                                    onSaveIncome = vm::saveIncome,
                                )
                                AppDestination.Reports -> ReportsScreen(
                                    data = data,
                                    onBack = { navigateBack() },
                                )
                                AppDestination.Team -> TeamAndAviaryScreen(
                                    data = data,
                                    onBack = { navigateBack() },
                                    onSwitchAviary = vm::switchAviary,
                                    onCreateAviary = vm::createNewAviary,
                                    onUpdateAviary = vm::updateActiveAviary,
                                    onSaveMember = vm::saveTeamMember,
                                    onCreateStaffInvite = vm::createStaffInvite,
                                    onResetStaffPassword = vm::resetStaffInvitePassword,
                                    onRevokeStaffInvite = vm::revokeStaffInvite,
                                    onJoinAsStaff = vm::joinAviaryAsStaff,
                                    onSyncTeamAccess = vm::syncTeamAccess,
                                )
                                AppDestination.Profile,
                                AppDestination.Settings -> ProfileAndSettingsScreen(
                                    data = data,
                                    onBack = { navigateBack() },
                                    onSelectThemeMode = vm::updateThemeMode,
                                    onSelectExperienceMode = { mode ->
                                        vm.updateExperienceMode(mode) { ok ->
                                            if (ok && mode == "Simple") {
                                                switchTab(AppDestination.Birds)
                                            }
                                        }
                                    },
                                    onUpdatePreferences = { cur, metric, notif ->
                                        vm.updatePreferences(cur, metric, notificationsEnabled = notif)
                                    },
                                    onUpdateProfileDetails = vm::updateUserProfileDetails,
                                    onSwitchAviary = vm::switchAviary,
                                    onOpenTeam = { navigateTo(AppDestination.Team) },
                                    onJoinAsStaff = vm::joinAviaryAsStaff,
                                    onSaveAlarm = vm::saveAlarm,
                                    onToggleAlarm = vm::toggleAlarm,
                                    onDeleteAlarm = vm::deleteAlarm,
                                    onExportBackup = vm::exportBackup,
                                    onRestoreBackup = vm::restoreBackup,
                                    onDeleteAccount = vm::deleteUserAccount,
                                    onSignOut = onSignOut,
                                )
                            }
                        }
                    }
                }
            }

            if (isTopTab && !useRail) {
                FloatingPillBottomBar(
                    tabs = tabs,
                    currentDest = currentDest,
                    onSelect = { dest ->
                        if (dest == AppDestination.Breeding) openPairs()
                        else switchTab(dest)
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun FloatingPillBottomBar(
    tabs: List<TopTab>,
    currentDest: AppDestination,
    onSelect: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val resolvedTheme = LocalResolvedVisualTheme.current
    val activeGradient = remember(resolvedTheme) {
        if (resolvedTheme == ResolvedVisualTheme.SUNSET) {
            Brush.horizontalGradient(listOf(SunsetHeroStart, SunsetHeroEnd))
        } else {
            Brush.horizontalGradient(listOf(HeroIndigoStart, HeroPlumEnd))
        }
    }

    Surface(
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 10.dp,
        modifier = modifier.widthIn(max = 520.dp).fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val selected = currentDest == tab.dest
                val interactionSource = remember { MutableInteractionSource() }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .then(
                            if (selected) Modifier.background(activeGradient)
                            else Modifier
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) { onSelect(tab.dest) }
                        .testTag(tab.tag)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            fontSize = 11.sp,
                            lineHeight = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
