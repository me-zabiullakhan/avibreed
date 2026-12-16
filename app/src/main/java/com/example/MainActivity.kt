package com.example

import android.Manifest
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.example.ui.ai.AiPhotoCheckScreen
import com.example.ui.auth.AuthResult
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.CredentialAuthManager
import com.example.ui.auth.FeatureOnboardingScreen
import com.example.ui.auth.ModeSelectionScreen
import com.example.ui.auth.StaffAuthResult
import com.example.ui.auth.findActivity
import com.example.ui.birds.AnimalsScreen
import com.example.ui.birds.BirdDetailScreen
import com.example.ui.birds.BirdsScreen
import com.example.ui.breeding.BreedingScreen
import com.example.ui.breeding.ChickDetailScreen
import com.example.ui.breeding.ChicksScreen
import com.example.ui.breeding.PairDetailScreen
import com.example.ui.breeding.SmartMateFinderScreen
import com.example.ui.calendar.CalendarScreen
import com.example.ui.calendar.NotificationsScreen
import com.example.ui.components.AviBirdVector
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.appStringsFor
import com.example.ui.i18n.layoutDirectionForLanguage
import com.example.ui.i18n.normalizeLanguageKey
import com.example.ui.genetics.GeneticsCalculatorScreen
import com.example.ui.more.CagesScreen
import com.example.ui.more.CustomersAndSalesScreen
import com.example.ui.more.FinanceScreen
import com.example.ui.more.HealthScreen
import com.example.ui.more.InventoryScreen
import com.example.ui.more.MoreHubScreen
import com.example.ui.more.PrivacyPolicyScreen
import com.example.ui.more.ProfileAndSettingsScreen
import com.example.ui.more.QrScannerScreen
import com.example.ui.more.RemindersScreen
import com.example.ui.more.ReportsScreen
import com.example.ui.more.ShowcaseScreen
import com.example.ui.more.TeamAndAviaryScreen
import com.example.ui.more.TermsOfServiceScreen
import com.example.monetization.BillingSubscriptionManager
import com.example.ui.monetization.SubscriptionScreen
import com.example.ui.species.SpeciesScreen
import com.example.ui.theme.AvibreedTheme
import com.example.ui.theme.LocalAviBreedColors
import com.example.ui.theme.ManropeFontFamily
import com.example.util.EssentialAlertManager
import com.example.util.NotificationHelper
import com.example.util.WeatherService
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
import kotlinx.coroutines.withTimeoutOrNull

sealed interface AppDestination {
    data object Dashboard : AppDestination
    data object Birds : AppDestination
    data class BirdDetail(val birdId: String) : AppDestination
    data object Breeding : AppDestination
    data class PairDetail(val pairId: String) : AppDestination
    data object Chicks : AppDestination
    data class ChickDetail(val chickId: String) : AppDestination
    data object Calendar : AppDestination
    data object Notifications : AppDestination
    data object Reminders : AppDestination
    data class GeneticsCalculator(
        val preselectedMaleBirdId: String? = null,
        val preselectedFemaleBirdId: String? = null,
        val initialSpecies: String = "",
    ) : AppDestination
    data class SmartMateFinder(val preselectedBirdId: String? = null) : AppDestination
    data class AiPhotoCheck(val preselectedBirdId: String? = null) : AppDestination
    data object QrScanner : AppDestination
    data object Showcase : AppDestination
    data object Animals : AppDestination
    data object Profile : AppDestination
    data object More : AppDestination
    data object Species : AppDestination
    data class Cages(val highlightedCageId: String? = null) : AppDestination
    data object Inventory : AppDestination
    data object Health : AppDestination
    data object CustomersSales : AppDestination
    data object Finance : AppDestination
    data object Reports : AppDestination
    data object Team : AppDestination
    data object Settings : AppDestination
    data object Subscription : AppDestination
    data object TermsOfService : AppDestination
    data object PrivacyPolicy : AppDestination
}

private data class TopTab(
    val dest: AppDestination,
    val label: String,
    val icon: ImageVector,
    val tag: String,
)

private fun SharedPreferences.safeString(key: String, default: String): String =
    runCatching { getString(key, default) }.getOrNull() ?: default

private fun SharedPreferences.safeBoolean(key: String, default: Boolean): Boolean =
    runCatching { getBoolean(key, default) }.getOrDefault(default)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        runCatching { NotificationHelper.ensureChannel(this) }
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

    val prefs = remember(context) { context.getSharedPreferences("avibreed_prefs", Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    var currentUser by remember {
        mutableStateOf<FirebaseUser?>(runCatching { Firebase.auth.currentUser }.getOrNull())
    }
    var authChecked by remember { mutableStateOf(false) }
    var signInLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var aviaryProvisionedUid by remember { mutableStateOf<String?>(null) }
    var provisionError by remember { mutableStateOf<String?>(null) }
    var provisionRetrySeq by remember { mutableIntStateOf(0) }
    var activeThemeMode by remember {
        mutableStateOf(prefs.safeString("preferred_theme_mode", "White"))
    }
    var activeLanguage by remember {
        mutableStateOf(normalizeLanguageKey(prefs.safeString("preferred_language", "English")))
    }
    var pendingPhoneNumber by remember { mutableStateOf("") }
    var holdAuthScreenForFlow by remember { mutableStateOf(false) }
    var onboardingCompleted by remember {
        mutableStateOf(prefs.safeBoolean("onboarding_completed_v1", false))
    }
    var showFeatureOnboarding by remember {
        mutableStateOf(!onboardingCompleted)
    }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser == null) {
                aviaryProvisionedUid = null
                provisionError = null
                activeThemeMode = "White"
            }
        }
        runCatching { Firebase.auth.addAuthStateListener(listener) }
        onDispose { runCatching { Firebase.auth.removeAuthStateListener(listener) } }
    }

    LaunchedEffect(Unit) {
        try {
            if (currentUser == null) {
                currentUser = withTimeoutOrNull(3000L) {
                    CredentialAuthManager.attemptAutoSignIn(context)
                }
            }
        } catch (_: Throwable) {
            // Non-fatal: if auto sign-in throws or is unavailable, proceed to onboarding/auth
        } finally {
            authChecked = true
        }
    }

    LaunchedEffect(currentUser?.uid, holdAuthScreenForFlow, provisionRetrySeq) {
        val user = currentUser
        if (user != null && !holdAuthScreenForFlow && aviaryProvisionedUid != user.uid) {
            provisionError = null
            val db = FirestoreProvider.getDatabase(context)
            val coreRepo = AviaryCoreRepository(db)
            val provisionRes = withTimeoutOrNull(25_000L) {
                coreRepo.ensureUserAndDefaultAviary(user, pendingPhoneNumber)
            }
            if (provisionRes == null) {
                provisionError = "Workspace setup timed out. Please check your connection and try again."
            } else {
                provisionRes.onSuccess {
                    aviaryProvisionedUid = user.uid
                    pendingPhoneNumber = ""
                    provisionError = null
                }.onFailure { err ->
                    provisionError = err.toUserFriendlyMessage()
                }
            }
        }
    }

    CompositionLocalProvider(
        LocalAppStrings provides appStringsFor(activeLanguage),
        LocalLayoutDirection provides layoutDirectionForLanguage(activeLanguage),
    ) {
        AvibreedTheme(themeMode = activeThemeMode) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                val user = currentUser
                when {
                    !authChecked -> {
                        AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    user == null || holdAuthScreenForFlow -> {
                        AnimatedContent(
                            targetState = showFeatureOnboarding && !holdAuthScreenForFlow,
                            transitionSpec = {
                                if (targetState) {
                                    (fadeIn(tween(260)) + slideInHorizontally(tween(300)) { -it / 5 }) togetherWith
                                        (fadeOut(tween(200)) + slideOutHorizontally(tween(240)) { it / 5 })
                                } else {
                                    (fadeIn(tween(280)) + slideInHorizontally(tween(320)) { it / 5 }) togetherWith
                                        (fadeOut(tween(220)) + slideOutHorizontally(tween(260)) { -it / 5 })
                                }
                            },
                            label = "onboarding_to_auth_transition"
                        ) { showTour ->
                            if (showTour) {
                                FeatureOnboardingScreen(
                                    onFinished = {
                                        prefs.edit().putBoolean("onboarding_completed_v1", true).apply()
                                        onboardingCompleted = true
                                        showFeatureOnboarding = false
                                    }
                                )
                            } else {
                                AuthScreen(
                                    isLoading = signInLoading,
                                    errorMessage = authError,
                                    selectedLanguage = activeLanguage,
                                    onSelectLanguage = { lang ->
                                        val norm = normalizeLanguageKey(lang)
                                        activeLanguage = norm
                                        prefs.edit().putString("preferred_language", norm).apply()
                                    },
                            onClearError = { authError = null },
                            onGoogleSignIn = { phone ->
                                scope.launch {
                                    signInLoading = true
                                    authError = null
                                    pendingPhoneNumber = phone
                                    holdAuthScreenForFlow = false
                                    val hostActivity = context.findActivity() ?: context
                                    when (val res = CredentialAuthManager.onGoogleSignInClicked(hostActivity)) {
                                        is AuthResult.Success -> currentUser = res.user
                                        AuthResult.Cancelled -> Unit
                                        is AuthResult.Error -> authError = res.message
                                    }
                                    signInLoading = false
                                }
                            },
                            onEmailSignIn = { email, pass, phone, onDone ->
                                scope.launch {
                                    signInLoading = true
                                    authError = null
                                    pendingPhoneNumber = phone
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
                            onEmailSignUp = { name, email, pass, phone, onDone ->
                                scope.launch {
                                    signInLoading = true
                                    authError = null
                                    pendingPhoneNumber = phone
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
                            onPhoneAuthSuccess = { user, e164Phone ->
                                authError = null
                                pendingPhoneNumber = e164Phone
                                holdAuthScreenForFlow = false
                                currentUser = user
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
                                                coreRepo.ensureUserAndDefaultAviary(authUser, pendingPhoneNumber)
                                                    .onSuccess {
                                                        aviaryProvisionedUid = authUser.uid
                                                        pendingPhoneNumber = ""
                                                        provisionError = null
                                                    }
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
                                                coreRepo.ensureUserAndDefaultAviary(authUser, pendingPhoneNumber)
                                                    .onSuccess {
                                                        aviaryProvisionedUid = authUser.uid
                                                        pendingPhoneNumber = ""
                                                        provisionError = null
                                                    }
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
                            },
                            onOpenTour = {
                                showFeatureOnboarding = true
                            }
                        )
                            }
                        }
                    }
                    aviaryProvisionedUid != user.uid -> {
                        AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val err = provisionError
                                if (err == null) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.height(12.dp))
                                        Text(
                                            "Preparing your AVIBREED workspace...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                } else {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.widthIn(max = 360.dp)
                                    ) {
                                        Text(
                                            "Could not prepare your workspace",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            err,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            OutlinedButton(
                                                onClick = {
                                                    scope.launch {
                                                        CredentialAuthManager.signOut(context)
                                                        currentUser = null
                                                        aviaryProvisionedUid = null
                                                        provisionError = null
                                                    }
                                                },
                                                modifier = Modifier.testTag("provision_sign_out_btn")
                                            ) {
                                                Text("Sign Out")
                                            }
                                            Button(
                                                onClick = {
                                                    provisionError = null
                                                    provisionRetrySeq++
                                                },
                                                modifier = Modifier.testTag("retry_provisioning_btn")
                                            ) {
                                                Text("Retry Setup")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        key(user.uid) {
                            val vm: AvibreedViewModel = viewModel(factory = AvibreedViewModel.factory(context, user.uid))
                            AvibreedWorkspaceShell(
                                vm = vm,
                                onThemeResolved = { mode ->
                                    activeThemeMode = mode
                                    prefs.edit().putString("preferred_theme_mode", mode).apply()
                                },
                                onLanguageResolved = { lang ->
                                    val norm = normalizeLanguageKey(lang)
                                    activeLanguage = norm
                                    prefs.edit().putString("preferred_language", norm).apply()
                                },
                                onSignOut = {
                                    scope.launch {
                                        CredentialAuthManager.signOut(context)
                                        currentUser = null
                                        aviaryProvisionedUid = null
                                        activeThemeMode = "White"
                                        prefs.edit().remove("preferred_theme_mode").apply()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AvibreedWorkspaceShell(
    vm: AvibreedViewModel,
    onThemeResolved: (String) -> Unit,
    onLanguageResolved: (String) -> Unit,
    onSignOut: () -> Unit,
) {
    val s = LocalAppStrings.current
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val weatherState by vm.weatherState.collectAsStateWithLifecycle()
    val birdPhotoAnalysisState by vm.birdPhotoAnalysisState.collectAsStateWithLifecycle()
    val eggCandlingAnalysisState by vm.eggCandlingAnalysisState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val resolvedData = (uiState as? UiState.Success<AviaryWorkspaceData>)?.data
    val rawProfileTheme = resolvedData?.userProfile?.themeMode
    val rawProfileLang = resolvedData?.userProfile?.preferredLanguage
    val needsModeSelection = resolvedData?.userProfile != null && !resolvedData.userProfile.modeSelected
    val isSimpleMode = resolvedData?.userProfile?.experienceMode == "Simple"

    var syncedProfileTheme by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(rawProfileTheme) {
        if (!rawProfileTheme.isNullOrBlank() && syncedProfileTheme != rawProfileTheme) {
            syncedProfileTheme = rawProfileTheme
            onThemeResolved(rawProfileTheme)
        }
    }

    val selectThemeMode: (String) -> Unit = { mode ->
        syncedProfileTheme = mode
        onThemeResolved(mode)
        vm.updateThemeMode(mode)
    }

    var syncedProfileLang by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(rawProfileLang) {
        if (!rawProfileLang.isNullOrBlank()) {
            val norm = normalizeLanguageKey(rawProfileLang)
            if (syncedProfileLang != null || norm != "English") {
                onLanguageResolved(norm)
            }
            syncedProfileLang = norm
        }
    }

    LaunchedEffect(vm) {
        vm.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val workspaceContext = LocalContext.current
    val billingManager = remember(workspaceContext) {
        BillingSubscriptionManager.getInstance(workspaceContext)
    }
    val subscriptionState by billingManager.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, billingManager) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                runCatching { billingManager.refreshPurchasesAndProducts() }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val workspacePrefs = remember(workspaceContext) {
        workspaceContext.getSharedPreferences("avibreed_prefs", Context.MODE_PRIVATE)
    }
    var showStartupPermissions by remember { mutableStateOf(false) }
    val startupPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        runCatching { workspacePrefs.edit().putBoolean("startup_permissions_prompted", true).apply() }
        showStartupPermissions = false
        val locGranted = results[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            WeatherService.hasLocationPermission(workspaceContext)
        if (locGranted) {
            vm.refreshWeather()
        }
        if (NotificationHelper.hasNotificationPermission(workspaceContext)) {
            EssentialAlertManager.ensureScheduled(workspaceContext)
        }
    }

    LaunchedEffect(resolvedData?.userProfile?.userId, needsModeSelection) {
        if (resolvedData?.userProfile != null && !needsModeSelection) {
            if (NotificationHelper.hasNotificationPermission(workspaceContext)) {
                EssentialAlertManager.ensureScheduled(workspaceContext)
            }
            val alreadyPrompted = workspacePrefs.safeBoolean("startup_permissions_prompted", false)
            val missingNotif = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !NotificationHelper.hasNotificationPermission(workspaceContext)
            val missingLoc = !WeatherService.hasLocationPermission(workspaceContext)
            if (!alreadyPrompted && (missingNotif || missingLoc)) {
                showStartupPermissions = true
            }
        }
    }

    var breedingInitialTab by remember { mutableIntStateOf(0) }
    var breedingTabSeq by remember { mutableIntStateOf(0) }
    var openCreateBirdSeq by remember { mutableIntStateOf(0) }
    var openCreatePairSeq by remember { mutableIntStateOf(0) }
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
                AppDestination.Reminders,
                AppDestination.Profile,
                AppDestination.Settings,
                AppDestination.Subscription,
                AppDestination.TermsOfService,
                AppDestination.PrivacyPolicy,
                AppDestination.Team
            ) && currentDest !is AppDestination.BirdDetail && currentDest !is AppDestination.PairDetail && currentDest !is AppDestination.ChickDetail && currentDest !is AppDestination.GeneticsCalculator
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
            TopTab(AppDestination.Birds, s.navBirds, AviBirdVector, "nav_birds"),
            TopTab(AppDestination.Breeding, s.navPairs, Icons.Rounded.Favorite, "nav_breeding"),
            TopTab(AppDestination.Chicks, s.navChicks, Icons.Rounded.Eco, "nav_chicks"),
        )
    } else {
        listOf(
            TopTab(AppDestination.Dashboard, s.navHome, Icons.Rounded.Home, "nav_dashboard"),
            TopTab(AppDestination.Birds, s.navBirds, AviBirdVector, "nav_birds"),
            TopTab(AppDestination.Breeding, s.navPairs, Icons.Rounded.Favorite, "nav_breeding"),
            TopTab(AppDestination.Chicks, s.navChicks, Icons.Rounded.Eco, "nav_chicks"),
            TopTab(AppDestination.More, s.navMenu, Icons.Rounded.Menu, "nav_more"),
        )
    }
    val hasLoadedData = resolvedData != null
    val isTopTab = hasLoadedData && !needsModeSelection && tabs.any { it.dest == currentDest }
    val useRail = LocalConfiguration.current.screenWidthDp >= 700

    Scaffold(
        containerColor = Color.Transparent,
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
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = ManropeFontFamily,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                },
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
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.widthIn(max = 360.dp)
                                ) {
                                    Text(
                                        "Could not load aviary data",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        state.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        OutlinedButton(
                                            onClick = onSignOut,
                                            modifier = Modifier.testTag("error_sign_out_btn")
                                        ) {
                                            Text("Sign Out")
                                        }
                                        Button(
                                            onClick = vm::retryWorkspaceLoad,
                                            modifier = Modifier.testTag("retry_load_btn")
                                        ) {
                                            Text("Retry")
                                        }
                                    }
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
                            } else {
                                val tabIndices = remember(tabs) { tabs.mapIndexed { idx, t -> t.dest to idx }.toMap() }
                                AnimatedContent(
                                    targetState = currentDest,
                                    transitionSpec = {
                                        val fromTab = tabIndices[initialState]
                                        val toTab = tabIndices[targetState]
                                        when {
                                            fromTab != null && toTab != null -> {
                                                val dir = if (toTab >= fromTab) 1 else -1
                                                (fadeIn(tween(220)) + slideInHorizontally(tween(240)) { dir * it / 8 }) togetherWith
                                                    (fadeOut(tween(160)) + slideOutHorizontally(tween(200)) { -dir * it / 8 })
                                            }
                                            toTab != null && fromTab == null -> {
                                                (fadeIn(tween(240)) + slideInHorizontally(tween(260)) { -it / 6 }) togetherWith
                                                    (fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { it / 6 })
                                            }
                                            else -> {
                                                (fadeIn(tween(240)) + slideInHorizontally(tween(260)) { it / 6 }) togetherWith
                                                    (fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { -it / 6 })
                                            }
                                        }
                                    },
                                    label = "app_destination_transition"
                                ) { dest ->
                                    when (dest) {
                                AppDestination.Dashboard -> DashboardScreen(
                                    data = data,
                                    onSwitchAviary = vm::switchAviary,
                                    onSelectThemeMode = selectThemeMode,
                                    onUpdateWidgets = vm::updateDashboardWidgets,
                                    onOpenBirds = { switchTab(AppDestination.Birds) },
                                    onOpenBirdDetail = { id -> navigateTo(AppDestination.BirdDetail(id)) },
                                    onOpenBreeding = { openBreedingOverview() },
                                    onOpenPairs = { openPairs() },
                                    onQuickAddBird = {
                                        openCreateBirdSeq++
                                        switchTab(AppDestination.Birds)
                                    },
                                    onQuickAddPair = {
                                        breedingInitialTab = 1
                                        breedingTabSeq++
                                        openCreatePairSeq++
                                        switchTab(AppDestination.Breeding)
                                    },
                                    onOpenCalendar = { navigateTo(AppDestination.Calendar) },
                                    onOpenNotifications = { navigateTo(AppDestination.Notifications) },
                                    onOpenProfile = { navigateTo(AppDestination.Profile) },
                                    onOpenShowcase = { navigateTo(AppDestination.Showcase) },
                                    onOpenAnimals = { navigateTo(AppDestination.Animals) },
                                    onOpenSpecies = { navigateTo(AppDestination.Species) },
                                    onOpenFinance = { navigateTo(AppDestination.Finance) },
                                    onOpenHealth = { navigateTo(AppDestination.Health) },
                                    onOpenCages = { navigateTo(AppDestination.Cages()) },
                                    onOpenInventory = { navigateTo(AppDestination.Inventory) },
                                    onOpenCustomers = { navigateTo(AppDestination.CustomersSales) },
                                    onOpenReports = { navigateTo(AppDestination.Reports) },
                                    onOpenTeam = { navigateTo(AppDestination.Team) },
                                    onOpenReminders = { navigateTo(AppDestination.Reminders) },
                                    onOpenGenetics = { navigateTo(AppDestination.GeneticsCalculator()) },
                                    onOpenSmartMate = { navigateTo(AppDestination.SmartMateFinder()) },
                                    onOpenAiPhotoCheck = { navigateTo(AppDestination.AiPhotoCheck()) },
                                    onOpenQrScanner = { navigateTo(AppDestination.QrScanner) },
                                    isProSubscribed = subscriptionState.isProSubscribed,
                                    onOpenSubscription = { navigateTo(AppDestination.Subscription) },
                                    onCreateAviary = vm::createNewAviary,
                                )
                                AppDestination.Birds -> BirdsScreen(
                                    data = data,
                                    openCreateBirdSeq = openCreateBirdSeq,
                                    onOpenProfile = if (isSimpleMode) ({ navigateTo(AppDestination.Profile) }) else null,
                                    onOpenShowcase = if (isSimpleMode) ({ navigateTo(AppDestination.Showcase) }) else null,
                                    onOpenNotifications = if (isSimpleMode) ({ navigateTo(AppDestination.Notifications) }) else null,
                                    onOpenBirdDetail = { id -> navigateTo(AppDestination.BirdDetail(id)) },
                                    onSaveBird = vm::saveBird,
                                    onSaveBirdWithMate = vm::saveBirdWithMate,
                                    onBulkSaveBirds = vm::bulkSaveBirds,
                                    onDeleteBird = vm::deleteBird,
                                    isProSubscribed = subscriptionState.isProSubscribed,
                                    onOpenSubscription = { navigateTo(AppDestination.Subscription) },
                                )
                                is AppDestination.BirdDetail -> BirdDetailScreen(
                                    birdId = dest.birdId,
                                    data = data,
                                    onBack = { navigateBack() },
                                    onSaveBird = vm::saveBird,
                                    onSaveBirdWithMate = vm::saveBirdWithMate,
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
                                    onOpenGenetics = { bId ->
                                        val b = data.birds.firstOrNull { it.id == bId }
                                        val isMale = b?.gender.equals("Male", ignoreCase = true)
                                        navigateTo(
                                            AppDestination.GeneticsCalculator(
                                                preselectedMaleBirdId = if (isMale) b?.id else null,
                                                preselectedFemaleBirdId = if (!isMale) b?.id else null,
                                                initialSpecies = b?.speciesName.orEmpty()
                                            )
                                        )
                                    },
                                    onOpenSmartMate = { bId -> navigateTo(AppDestination.SmartMateFinder(bId)) },
                                    onOpenAiPhotoCheck = { bId -> navigateTo(AppDestination.AiPhotoCheck(bId)) },
                                )
                                AppDestination.Breeding -> BreedingScreen(
                                    data = data,
                                    initialTab = breedingInitialTab,
                                    tabSelectionSeq = breedingTabSeq,
                                    openCreatePairSeq = openCreatePairSeq,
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
                                    eggCandlingState = eggCandlingAnalysisState,
                                    onAnalyzeEggCandlingPhoto = vm::analyzeEggCandlingPhoto,
                                    onClearEggCandlingAnalysis = vm::clearEggCandlingAnalysis,
                                )
                                is AppDestination.PairDetail -> PairDetailScreen(
                                    pairId = dest.pairId,
                                    data = data,
                                    onBack = { navigateBack() },
                                    onOpenBirdDetail = { id -> navigateTo(AppDestination.BirdDetail(id)) },
                                    onOpenChickDetail = { id -> navigateTo(AppDestination.ChickDetail(id)) },
                                    onSaveBird = vm::saveBird,
                                    onSavePair = vm::savePair,
                                    onUpdatePairStatus = vm::updatePairStatus,
                                    onDeletePair = vm::deletePair,
                                    onSaveClutch = vm::saveClutch,
                                    onSaveEgg = vm::saveEgg,
                                    onDeleteEgg = vm::deleteEgg,
                                    onAddEggToPair = vm::addEggToPair,
                                    onHatchEggToChick = vm::hatchEggToChick,
                                    onSaveIncome = vm::saveIncome,
                                    onSaveExpense = vm::saveExpense,
                                    onOpenGenetics = { mId, fId, sp ->
                                        navigateTo(
                                            AppDestination.GeneticsCalculator(
                                                preselectedMaleBirdId = mId,
                                                preselectedFemaleBirdId = fId,
                                                initialSpecies = sp
                                            )
                                        )
                                    },
                                    onOpenSmartMate = { bId -> navigateTo(AppDestination.SmartMateFinder(bId)) },
                                    eggCandlingState = eggCandlingAnalysisState,
                                    onAnalyzeEggCandlingPhoto = vm::analyzeEggCandlingPhoto,
                                    onClearEggCandlingAnalysis = vm::clearEggCandlingAnalysis,
                                )
                                AppDestination.Chicks -> ChicksScreen(
                                    data = data,
                                    onOpenProfile = if (isSimpleMode) ({ navigateTo(AppDestination.Profile) }) else null,
                                    onOpenShowcase = if (isSimpleMode) ({ navigateTo(AppDestination.Showcase) }) else null,
                                    onOpenNotifications = if (isSimpleMode) ({ navigateTo(AppDestination.Notifications) }) else null,
                                    onOpenChickDetail = { id -> navigateTo(AppDestination.ChickDetail(id)) },
                                    onSaveChick = vm::saveChick,
                                    onPromoteChick = vm::promoteChick,
                                )
                                is AppDestination.ChickDetail -> ChickDetailScreen(
                                    chickId = dest.chickId,
                                    data = data,
                                    onBack = { navigateBack() },
                                    onSaveChick = vm::saveChick,
                                    onDeleteChick = vm::deleteChick,
                                    onPromoteChick = vm::promoteChick,
                                    onOpenBirdDetail = { id -> navigateTo(AppDestination.BirdDetail(id)) },
                                )
                                AppDestination.Calendar -> CalendarScreen(
                                    data = data,
                                    onBack = { navigateBack() },
                                    onOpenNotifications = { navigateTo(AppDestination.Notifications) },
                                    onOpenReminders = { navigateTo(AppDestination.Reminders) },
                                    onSaveTask = vm::saveTask,
                                    onToggleTask = vm::toggleTask,
                                    onLogNotification = vm::logNotification,
                                    onMarkNotificationRead = vm::markNotificationRead,
                                )
                                AppDestination.Notifications -> NotificationsScreen(
                                    data = data,
                                    onBack = { navigateBack() },
                                    onRefreshSmartAlerts = vm::refreshSmartDailyNotifications,
                                    onMarkRead = vm::markNotificationRead,
                                    onMarkAllRead = vm::markAllNotificationsRead,
                                    onConvertToTask = vm::convertNotificationToTask,
                                    onDeleteNotification = vm::deleteNotification,
                                    onRespondTransfer = vm::respondToBirdTransfer,
                                    onOpenReminders = { navigateTo(AppDestination.Reminders) },
                                )
                                AppDestination.Reminders -> RemindersScreen(
                                    data = data,
                                    onBack = { navigateBack() },
                                    onSaveAlarm = vm::saveAlarm,
                                    onToggleAlarm = vm::toggleAlarm,
                                    onDeleteAlarm = vm::deleteAlarm,
                                    onRunEssentialCheckNow = vm::runEssentialAlertCheckNow,
                                )
                                is AppDestination.GeneticsCalculator -> GeneticsCalculatorScreen(
                                    data = data,
                                    initialSpecies = dest.initialSpecies,
                                    preselectedMaleBirdId = dest.preselectedMaleBirdId,
                                    preselectedFemaleBirdId = dest.preselectedFemaleBirdId,
                                    onBack = { navigateBack() },
                                    onOpenBirdDetail = { id -> navigateTo(AppDestination.BirdDetail(id)) }
                                )
                                is AppDestination.SmartMateFinder -> SmartMateFinderScreen(
                                    data = data,
                                    preselectedBirdId = dest.preselectedBirdId,
                                    onBack = { navigateBack() },
                                    onOpenBirdDetail = { id -> navigateTo(AppDestination.BirdDetail(id)) },
                                    onSavePair = vm::savePair,
                                    onOpenBreeding = { openBreedingOverview() }
                                )
                                is AppDestination.AiPhotoCheck -> AiPhotoCheckScreen(
                                    data = data,
                                    preselectedBirdId = dest.preselectedBirdId,
                                    birdPhotoState = birdPhotoAnalysisState,
                                    eggCandlingState = eggCandlingAnalysisState,
                                    onAnalyzeBirdPhoto = vm::analyzeBirdPhoto,
                                    onAnalyzeEggCandlingPhoto = vm::analyzeEggCandlingPhoto,
                                    onClearBirdAnalysis = vm::clearBirdPhotoAnalysis,
                                    onClearEggAnalysis = vm::clearEggCandlingAnalysis,
                                    onSaveBird = vm::saveBird,
                                    onBack = { navigateBack() },
                                    onOpenBirdDetail = { id -> navigateTo(AppDestination.BirdDetail(id)) }
                                )
                                AppDestination.QrScanner -> QrScannerScreen(
                                    data = data,
                                    onBack = { navigateBack() },
                                    onOpenBirdDetail = { id -> navigateTo(AppDestination.BirdDetail(id)) },
                                    onOpenPairDetail = { id -> navigateTo(AppDestination.PairDetail(id)) },
                                    onOpenSmartMate = { id -> navigateTo(AppDestination.SmartMateFinder(id)) },
                                    onOpenCage = { cageId -> navigateTo(AppDestination.Cages(cageId)) },
                                    onSaveCage = vm::saveCage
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
                                    onOpenCages = { navigateTo(AppDestination.Cages()) },
                                    onOpenInventory = { navigateTo(AppDestination.Inventory) },
                                    onOpenHealth = { navigateTo(AppDestination.Health) },
                                    onOpenCustomers = { navigateTo(AppDestination.CustomersSales) },
                                    onOpenFinance = { navigateTo(AppDestination.Finance) },
                                    onOpenReports = { navigateTo(AppDestination.Reports) },
                                    onOpenSpecies = { navigateTo(AppDestination.Species) },
                                    onOpenTeam = { navigateTo(AppDestination.Team) },
                                    onOpenSettings = { navigateTo(AppDestination.Profile) },
                                    onOpenReminders = { navigateTo(AppDestination.Reminders) },
                                    onOpenGenetics = { navigateTo(AppDestination.GeneticsCalculator()) },
                                    isProSubscribed = subscriptionState.isProSubscribed,
                                    planName = subscriptionState.planName,
                                    trialDaysRemaining = subscriptionState.trialDaysRemaining,
                                    isTrialActive = subscriptionState.isTrialActive,
                                    onOpenSubscription = { navigateTo(AppDestination.Subscription) },
                                    onSwitchAviary = vm::switchAviary,
                                    onUpdateAviary = vm::updateActiveAviary,
                                    onCreateAviary = vm::createNewAviary,
                                )
                                AppDestination.Species -> SpeciesScreen(
                                    data = data,
                                    onBack = { navigateBack() },
                                    onSaveSpecies = vm::saveSpecies,
                                    onDeleteSpecies = vm::deleteSpecies,
                                    onSyncCatalog = vm::syncSpeciesCatalog,
                                )
                                is AppDestination.Cages -> CagesScreen(
                                    data = data,
                                    highlightedCageId = dest.highlightedCageId,
                                    onBack = { navigateBack() },
                                    onSaveCage = vm::saveCage,
                                    onOpenQrScanner = { navigateTo(AppDestination.QrScanner) }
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
                                    isProSubscribed = subscriptionState.isProSubscribed,
                                    onOpenSubscription = { navigateTo(AppDestination.Subscription) },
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
                                    isProSubscribed = subscriptionState.isProSubscribed,
                                    onOpenSubscription = { navigateTo(AppDestination.Subscription) },
                                )
                                AppDestination.Profile,
                                AppDestination.Settings -> ProfileAndSettingsScreen(
                                    data = data,
                                    onBack = { navigateBack() },
                                    onSelectThemeMode = selectThemeMode,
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
                                    onUpdateAviary = vm::updateActiveAviary,
                                    onCreateAviary = vm::createNewAviary,
                                    onOpenTermsOfService = { navigateTo(AppDestination.TermsOfService) },
                                    onOpenPrivacyPolicy = { navigateTo(AppDestination.PrivacyPolicy) },
                                    isProSubscribed = subscriptionState.isProSubscribed,
                                    planName = subscriptionState.planName,
                                    trialDaysRemaining = subscriptionState.trialDaysRemaining,
                                    isTrialActive = subscriptionState.isTrialActive,
                                    onOpenSubscription = { navigateTo(AppDestination.Subscription) },
                                    onSignOut = onSignOut,
                                )
                                AppDestination.Subscription -> SubscriptionScreen(
                                    state = subscriptionState,
                                    onRefreshPlans = billingManager::refreshPurchasesAndProducts,
                                    onPurchaseOffer = { offer ->
                                        workspaceContext.findActivity()?.let { activity ->
                                            billingManager.launchPurchase(activity, offer)
                                        }
                                    },
                                    onRestorePurchases = billingManager::restorePurchases,
                                    onManageSubscriptions = { billingManager.openManageSubscriptions(workspaceContext) },
                                    onOpenTermsOfService = { navigateTo(AppDestination.TermsOfService) },
                                    onOpenPrivacyPolicy = { navigateTo(AppDestination.PrivacyPolicy) },
                                    onBack = { navigateBack() },
                                    onApplyCoupon = billingManager::applyCoupon,
                                    onRemoveCoupon = billingManager::removeCoupon,
                                    onActivateTerm = billingManager::activateProTerm,
                                    onClaimReferralReward = billingManager::claimReferralMonth,
                                    onApplyFriendCode = billingManager::applyFriendReferralCode,
                                    onSimulateFriendJoined = billingManager::simulateFriendJoinedPro,
                                )
                                AppDestination.TermsOfService -> TermsOfServiceScreen(
                                    onBack = { navigateBack() }
                                )
                                AppDestination.PrivacyPolicy -> PrivacyPolicyScreen(
                                    onBack = { navigateBack() }
                                )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = isTopTab && !useRail,
                enter = slideInVertically(
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
                ) { it } + fadeIn(tween(200)),
                exit = slideOutVertically(tween(180)) { it } + fadeOut(tween(150)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                FloatingPillBottomBar(
                    tabs = tabs,
                    currentDest = currentDest,
                    onSelect = { dest ->
                        if (dest == AppDestination.Breeding) openPairs()
                        else switchTab(dest)
                    }
                )
            }

            if (showStartupPermissions) {
                AlertDialog(
                    onDismissRequest = {
                        workspacePrefs.edit().putBoolean("startup_permissions_prompted", true).apply()
                        showStartupPermissions = false
                    },
                    title = {
                        Text(
                            "Enable Aviary Essentials",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                "Grant quick access so AVIBREED can send timely mobile alerts and fetch local weather.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            StartupPermissionRow(
                                icon = Icons.Rounded.NotificationsActive,
                                title = "Mobile Notifications",
                                subtitle = "Custom reminders plus essential alerts (temperature changes, eggs, ringing & weaning) even when app is closed."
                            )
                            StartupPermissionRow(
                                icon = Icons.Rounded.LocationOn,
                                title = "Approximate Location",
                                subtitle = "Local outdoor weather and temperature variation checks for your aviary."
                            )
                            StartupPermissionRow(
                                icon = Icons.Rounded.PhotoLibrary,
                                title = "Photos & Gallery (Private Picker)",
                                subtitle = "Uses Android's built-in Photo Picker when adding bird or logo photos — no broad storage access needed."
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val toRequest = buildList {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        !NotificationHelper.hasNotificationPermission(workspaceContext)
                                    ) {
                                        add(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    if (!WeatherService.hasLocationPermission(workspaceContext)) {
                                        add(Manifest.permission.ACCESS_COARSE_LOCATION)
                                    }
                                }.toTypedArray()
                                if (toRequest.isNotEmpty()) {
                                    startupPermLauncher.launch(toRequest)
                                } else {
                                    workspacePrefs.edit().putBoolean("startup_permissions_prompted", true).apply()
                                    showStartupPermissions = false
                                }
                            },
                            modifier = Modifier.testTag("startup_permissions_allow_btn")
                        ) {
                            Text("Allow Permissions")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                workspacePrefs.edit().putBoolean("startup_permissions_prompted", true).apply()
                                showStartupPermissions = false
                            },
                            modifier = Modifier.testTag("startup_permissions_skip_btn")
                        ) {
                            Text("Not Now")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun StartupPermissionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    val ext = LocalAviBreedColors.current
    val activeBrush = Brush.horizontalGradient(
        listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.88f)
        )
    )

    Surface(
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
        border = BorderStroke(0.8.dp, ext.divider),
        shadowElevation = 8.dp,
        modifier = modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth()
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
                val contentTint by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(200),
                    label = "nav_tab_tint"
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.08f else 1f,
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
                    label = "nav_tab_scale"
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .then(
                            if (selected) Modifier.background(activeBrush)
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
                            tint = contentTint,
                            modifier = Modifier
                                .size(20.dp)
                                .scale(iconScale)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = ManropeFontFamily),
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                            color = contentTint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
