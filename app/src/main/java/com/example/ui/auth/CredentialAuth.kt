package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.avibreedFieldColors
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.SUPPORTED_LANGUAGES
import com.example.ui.i18n.languageDisplayLabel
import com.example.ui.i18n.normalizeLanguageKey
import com.example.ui.more.AVIBREED_PRIVACY_SECTIONS
import com.example.ui.more.AVIBREED_TERMS_SECTIONS
import com.example.ui.theme.LocalAviBreedColors
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.TimeUnit

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

sealed interface AuthResult {
    data class Success(val user: FirebaseUser) : AuthResult
    data object Cancelled : AuthResult
    data class Error(val message: String) : AuthResult
}

sealed interface StaffAuthResult {
    data class Success(val user: FirebaseUser, val createdNewUser: Boolean) : StaffAuthResult
    data class Error(val message: String) : StaffAuthResult
}

object CredentialAuthManager {
    private const val FALLBACK_WEB_CLIENT_ID =
        "1088035285993-42l7vf8qg9cmb47fbtvml04agt0bgmgf.apps.googleusercontent.com"

    private fun getServerClientId(context: Context): String {
        val viaDirect = runCatching { context.getString(R.string.default_web_client_id) }.getOrDefault("")
        if (viaDirect.isNotBlank()) return viaDirect
        val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        val viaLookup = if (resId != 0) runCatching { context.getString(resId) }.getOrDefault("") else ""
        return viaLookup.ifBlank { FALLBACK_WEB_CLIENT_ID }
    }

    private fun extractGoogleIdToken(cred: Credential): String? {
        return when {
            cred is GoogleIdTokenCredential -> cred.idToken
            cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL ->
                GoogleIdTokenCredential.createFrom(cred.data).idToken
            else -> null
        }
    }

    suspend fun attemptAutoSignIn(context: Context): FirebaseUser? = withTimeoutOrNull(2500L) {
        try {
            Firebase.auth.currentUser?.let { return@withTimeoutOrNull it }
            val activity = context.findActivity() ?: return@withTimeoutOrNull null
            val serverClientId = getServerClientId(activity)
            if (serverClientId.isBlank()) return@withTimeoutOrNull null
            val option = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setAutoSelectEnabled(true)
                .setServerClientId(serverClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build()
            val response = CredentialManager.create(activity).getCredential(activity, request)
            val idToken = extractGoogleIdToken(response.credential) ?: return@withTimeoutOrNull null
            val firebaseCred = GoogleAuthProvider.getCredential(idToken, null)
            Firebase.auth.signInWithCredential(firebaseCred).await().user
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            null
        }
    }

    suspend fun onGoogleSignInClicked(context: Context): AuthResult {
        val activity = context.findActivity() ?: context
        val serverClientId = getServerClientId(activity)
        if (serverClientId.isBlank()) {
            return AuthResult.Error("Google Sign-In is not configured for this Firebase project yet. Please sign in with Email, Phone OTP, or configure SHA-1 / Web client in Firebase Console.")
        }
        val credentialManager = CredentialManager.create(activity)
        val signInWithGoogleRequest = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(serverClientId).build())
            .build()

        val response = try {
            credentialManager.getCredential(activity, signInWithGoogleRequest)
        } catch (e: GetCredentialCancellationException) {
            Log.w("CredentialAuthManager", "Google Sign-In cancelled", e)
            return AuthResult.Cancelled
        } catch (e: CancellationException) {
            throw e
        } catch (primaryErr: Exception) {
            Log.w("CredentialAuthManager", "GetSignInWithGoogleOption failed, trying GetGoogleIdOption fallback", primaryErr)
            try {
                val fallbackOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setAutoSelectEnabled(false)
                    .setServerClientId(serverClientId)
                    .build()
                val fallbackRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(fallbackOption)
                    .build()
                credentialManager.getCredential(activity, fallbackRequest)
            } catch (e: GetCredentialCancellationException) {
                return AuthResult.Cancelled
            } catch (_: NoCredentialException) {
                return AuthResult.Error("No Google account found on this device. Please add a Google account or sign in with Email or Phone Number.")
            } catch (e: CancellationException) {
                throw e
            } catch (fallbackErr: Exception) {
                return AuthResult.Error(
                    fallbackErr.localizedMessage
                        ?: primaryErr.localizedMessage
                        ?: "Google Sign-In failed. Ensure Google Sign-In is enabled in Firebase Authentication and SHA-1 matches."
                )
            }
        }

        return try {
            val idToken = extractGoogleIdToken(response.credential)
                ?: return AuthResult.Error("Unsupported credential type returned.")
            val firebaseCred = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = Firebase.auth.signInWithCredential(firebaseCred).await()
            val user = authResult.user ?: Firebase.auth.currentUser
                ?: return AuthResult.Error("Sign-in succeeded but no user profile was returned.")
            AuthResult.Success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("CredentialAuthManager", "Firebase signInWithCredential(Google) failed", e)
            AuthResult.Error(e.localizedMessage ?: "Google Sign-In failed while authenticating with Firebase.")
        }
    }

    fun startPhoneVerification(
        context: Context,
        e164PhoneNumber: String,
        resendToken: PhoneAuthProvider.ForceResendingToken? = null,
        onCodeSent: (verificationId: String, token: PhoneAuthProvider.ForceResendingToken) -> Unit,
        onAutoVerified: (FirebaseUser) -> Unit,
        onError: (String) -> Unit,
    ) {
        val activity = context.findActivity()
        if (activity == null) {
            onError("Unable to open verification screen from current context.")
            return
        }
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                Firebase.auth.signInWithCredential(credential)
                    .addOnSuccessListener { result ->
                        val user = result.user ?: Firebase.auth.currentUser
                        if (user != null) {
                            onAutoVerified(user)
                        } else {
                            onError("Phone verification completed, but user session was empty.")
                        }
                    }
                    .addOnFailureListener { err ->
                        onError(err.localizedMessage ?: "Failed to complete automatic phone verification.")
                    }
            }

            override fun onVerificationFailed(e: FirebaseException) {
                Log.w("CredentialAuthManager", "Phone verification failed: ${e.localizedMessage}", e)
                val friendly = when {
                    e is FirebaseAuthException && e.errorCode == "ERROR_OPERATION_NOT_ALLOWED" ->
                        "Phone Number sign-in is not enabled on Firebase project '${activeProjectId()}'. Enable Phone provider in Firebase Console > Authentication > Sign-in method."
                    e.localizedMessage?.contains("BILLING_NOT_ENABLED", ignoreCase = true) == true ->
                        "SMS sending requires Phone Auth / billing setup or a configured Firebase test phone number."
                    e.localizedMessage?.contains("INVALID_PHONE_NUMBER", ignoreCase = true) == true ->
                        "Invalid phone number format. Check your country code and number."
                    else -> e.localizedMessage ?: "Phone verification failed. Please check the number and try again."
                }
                onError(friendly)
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                onCodeSent(verificationId, token)
            }
        }

        val builder = PhoneAuthOptions.newBuilder(Firebase.auth)
            .setPhoneNumber(e164PhoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
        if (resendToken != null) {
            builder.setForceResendingToken(resendToken)
        }
        PhoneAuthProvider.verifyPhoneNumber(builder.build())
    }

    suspend fun verifyPhoneOtpCode(
        verificationId: String,
        code: String,
        displayName: String = "",
    ): AuthResult = withContext(Dispatchers.IO) {
        try {
            val cred = PhoneAuthProvider.getCredential(verificationId, code.trim())
            val res = Firebase.auth.signInWithCredential(cred).await()
            val user = res.user ?: Firebase.auth.currentUser
                ?: return@withContext AuthResult.Error("Phone sign-in succeeded but no user session was returned.")
            if (displayName.isNotBlank() && user.displayName.isNullOrBlank()) {
                runCatching {
                    user.updateProfile(userProfileChangeRequest { this.displayName = displayName.trim() }).await()
                }
            }
            AuthResult.Success(user)
        } catch (e: FirebaseAuthException) {
            val msg = when (e.errorCode) {
                "ERROR_INVALID_VERIFICATION_CODE" -> "Invalid 6-digit OTP code. Please check the SMS and try again."
                "ERROR_SESSION_EXPIRED" -> "Verification code expired. Tap 'Resend OTP' for a new code."
                else -> e.localizedMessage ?: "OTP verification failed."
            }
            AuthResult.Error(msg)
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "OTP verification failed.")
        }
    }

    private fun activeProjectId(): String =
        runCatching { Firebase.auth.app.options.projectId }.getOrNull().orEmpty().ifBlank { "default" }

    private fun isOperationNotAllowed(e: Throwable): Boolean {
        if (e is FirebaseAuthException && e.errorCode == "ERROR_OPERATION_NOT_ALLOWED") return true
        val msg = e.localizedMessage.orEmpty()
        return msg.contains("operation is not allowed", ignoreCase = true) ||
            msg.contains("sign-in provider is disabled", ignoreCase = true) ||
            msg.contains("OPERATION_NOT_ALLOWED", ignoreCase = true)
    }

    private fun operationNotAllowedMessage(): String =
        "Email/Password sign-in is not enabled on Firebase project '${activeProjectId()}'. Enable 'Email/Password' in Firebase Console > Authentication > Sign-in method, or tap Continue with Google below."

    suspend fun signInWithEmail(email: String, pass: String): AuthResult = withContext(Dispatchers.IO) {
        try {
            val cleanEmail = email.trim()
            val result = Firebase.auth.signInWithEmailAndPassword(cleanEmail, pass).await()
            val user = result.user ?: return@withContext AuthResult.Error("Sign in succeeded but no user session returned.")
            AuthResult.Success(user)
        } catch (e: FirebaseAuthException) {
            Log.w("CredentialAuthManager", "signInWithEmail failed [${e.errorCode}] project=${activeProjectId()}: ${e.localizedMessage}")
            val msg = when (e.errorCode) {
                "ERROR_OPERATION_NOT_ALLOWED" -> operationNotAllowedMessage()
                "ERROR_INVALID_CREDENTIAL", "ERROR_WRONG_PASSWORD" ->
                    "Incorrect email or password. If you previously signed in with Google, tap 'Continue with Google' below or use 'Forgot Password?' to create an email password."
                "ERROR_USER_NOT_FOUND" ->
                    "No account found with this email. Please check spelling or switch to Sign Up."
                "ERROR_INVALID_EMAIL" ->
                    "Invalid email address format."
                "ERROR_USER_DISABLED" ->
                    "This account has been disabled."
                "ERROR_TOO_MANY_REQUESTS" ->
                    "Too many failed login attempts. Please wait a moment or reset your password."
                else -> if (isOperationNotAllowed(e)) operationNotAllowedMessage()
                else "${e.localizedMessage ?: "Sign-in failed."} (${e.errorCode})"
            }
            AuthResult.Error(msg)
        } catch (e: Exception) {
            Log.w("CredentialAuthManager", "signInWithEmail error: ${e.localizedMessage}", e)
            AuthResult.Error(
                if (isOperationNotAllowed(e)) operationNotAllowedMessage()
                else e.localizedMessage ?: "Sign-in failed."
            )
        }
    }

    suspend fun signUpWithEmail(name: String, email: String, pass: String): AuthResult = withContext(Dispatchers.IO) {
        try {
            val cleanEmail = email.trim()
            val result = Firebase.auth.createUserWithEmailAndPassword(cleanEmail, pass).await()
            val user = result.user ?: return@withContext AuthResult.Error("Account created but no user session returned.")

            if (name.isNotBlank()) {
                val profileUpdates = userProfileChangeRequest {
                    displayName = name.trim()
                }
                runCatching { user.updateProfile(profileUpdates).await() }
            }

            // Dispatch verification email and ensure auth claims are settled
            runCatching { user.sendEmailVerification().await() }
            runCatching { user.getIdToken(true).await() }

            AuthResult.Success(user)
        } catch (e: FirebaseAuthException) {
            Log.w("CredentialAuthManager", "signUpWithEmail failed [${e.errorCode}] project=${activeProjectId()}: ${e.localizedMessage}")
            val msg = when (e.errorCode) {
                "ERROR_OPERATION_NOT_ALLOWED" -> operationNotAllowedMessage()
                "ERROR_EMAIL_ALREADY_IN_USE" ->
                    "An account with this email already exists. Switch to Sign In, tap 'Forgot Password?' if you previously joined via Google, or use Continue with Google."
                "ERROR_WEAK_PASSWORD" ->
                    "Password is too weak. Please use at least 6 characters."
                "ERROR_INVALID_EMAIL" ->
                    "Invalid email address format."
                else -> if (isOperationNotAllowed(e)) operationNotAllowedMessage()
                else "${e.localizedMessage ?: "Sign-up failed."} (${e.errorCode})"
            }
            AuthResult.Error(msg)
        } catch (e: Exception) {
            Log.w("CredentialAuthManager", "signUpWithEmail error: ${e.localizedMessage}", e)
            AuthResult.Error(
                if (isOperationNotAllowed(e)) operationNotAllowedMessage()
                else e.localizedMessage ?: "Sign-up failed."
            )
        }
    }

    suspend fun signInOrRegisterStaffWithEmail(email: String, pass: String): StaffAuthResult = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim()
        try {
            val res = Firebase.auth.signInWithEmailAndPassword(cleanEmail, pass).await()
            val user = res.user ?: return@withContext StaffAuthResult.Error("Sign-in succeeded but no user session returned.")
            StaffAuthResult.Success(user, createdNewUser = false)
        } catch (signInErr: FirebaseAuthException) {
            when (signInErr.errorCode) {
                "ERROR_USER_NOT_FOUND", "ERROR_INVALID_CREDENTIAL" -> {
                    try {
                        val createRes = Firebase.auth.createUserWithEmailAndPassword(cleanEmail, pass).await()
                        val newUser = createRes.user ?: return@withContext StaffAuthResult.Error("Account setup succeeded but no session returned.")
                        StaffAuthResult.Success(newUser, createdNewUser = true)
                    } catch (createErr: FirebaseAuthException) {
                        val msg = when (createErr.errorCode) {
                            "ERROR_EMAIL_ALREADY_IN_USE" ->
                                "This email already has a different login password. Tap 'Verify & Sign In with Google (Staff)' below, or ask your owner to verify your credentials."
                            "ERROR_OPERATION_NOT_ALLOWED" ->
                                "Email/Password sign-in is disabled in Firebase Console. Tap 'Verify & Sign In with Google (Staff)' below."
                            "ERROR_WEAK_PASSWORD" ->
                                "Staff password must be at least 6 characters."
                            "ERROR_INVALID_EMAIL" ->
                                "Invalid staff email address format."
                            else -> createErr.localizedMessage ?: "Staff sign-in failed. Please check credentials."
                        }
                        StaffAuthResult.Error(msg)
                    } catch (e: Exception) {
                        StaffAuthResult.Error(
                            if (isOperationNotAllowed(e)) "Email/Password sign-in is disabled in Firebase Console. Tap 'Verify & Sign In with Google (Staff)' below."
                            else e.localizedMessage ?: "Staff sign-in failed."
                        )
                    }
                }
                "ERROR_OPERATION_NOT_ALLOWED" ->
                    StaffAuthResult.Error("Email/Password sign-in is disabled in Firebase Console. Tap 'Verify & Sign In with Google (Staff)' below.")
                "ERROR_INVALID_EMAIL" ->
                    StaffAuthResult.Error("Invalid staff email address format.")
                "ERROR_USER_DISABLED" ->
                    StaffAuthResult.Error("This account has been disabled.")
                "ERROR_TOO_MANY_REQUESTS" ->
                    StaffAuthResult.Error("Too many attempts. Wait a moment or sign in with Google below.")
                else ->
                    StaffAuthResult.Error(
                        if (isOperationNotAllowed(signInErr)) "Email/Password sign-in is disabled in Firebase Console. Tap 'Verify & Sign In with Google (Staff)' below."
                        else signInErr.localizedMessage ?: "Staff sign-in failed."
                    )
            }
        } catch (e: Exception) {
            StaffAuthResult.Error(
                if (isOperationNotAllowed(e)) "Email/Password sign-in is disabled in Firebase Console. Tap 'Verify & Sign In with Google (Staff)' below."
                else e.localizedMessage ?: "Staff sign-in failed."
            )
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val cleanEmail = email.trim()
            if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
                return@withContext Result.failure(IllegalArgumentException("Please enter a valid email address."))
            }
            Firebase.auth.sendPasswordResetEmail(cleanEmail).await()
            Result.success(Unit)
        } catch (e: FirebaseAuthException) {
            val msg = when (e.errorCode) {
                "ERROR_USER_NOT_FOUND" -> "No account found with this email address."
                "ERROR_INVALID_EMAIL" -> "Invalid email address format."
                "ERROR_OPERATION_NOT_ALLOWED" -> "Password reset is not enabled on this project."
                else -> e.localizedMessage ?: "Could not send password reset email."
            }
            Result.failure(Exception(msg))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendEmailVerification(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val user = Firebase.auth.currentUser ?: return@withContext Result.failure(IllegalStateException("Not signed in."))
            user.sendEmailVerification().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun reloadUser(): FirebaseUser? = withContext(Dispatchers.IO) {
        try {
            val user = Firebase.auth.currentUser ?: return@withContext null
            user.reload().await()
            Firebase.auth.currentUser
        } catch (_: Exception) {
            Firebase.auth.currentUser
        }
    }

    suspend fun signOut(context: Context) {
        withContext(NonCancellable) {
            Firebase.auth.signOut()
            runCatching {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            }
        }
    }
}

@Composable
fun AuthScreen(
    isLoading: Boolean,
    errorMessage: String?,
    selectedLanguage: String = "English",
    onSelectLanguage: (String) -> Unit = {},
    onClearError: () -> Unit = {},
    onGoogleSignIn: (phone: String) -> Unit,
    onEmailSignIn: (email: String, pass: String, phone: String, onDone: (Result<FirebaseUser>) -> Unit) -> Unit = { _, _, _, _ -> },
    onEmailSignUp: (name: String, email: String, pass: String, phone: String, onDone: (Result<FirebaseUser>) -> Unit) -> Unit = { _, _, _, _, _ -> },
    onPhoneAuthSuccess: (user: FirebaseUser, e164Phone: String) -> Unit = { _, _ -> },
    onForgotPassword: (email: String, onDone: (Result<Unit>) -> Unit) -> Unit = { _, _ -> },
    onStaffSignIn: (aviaryCode: String, email: String, pass: String, onDone: (Result<Unit>) -> Unit) -> Unit = { _, _, _, _ -> },
    onStaffGoogleSignIn: (aviaryCode: String, email: String, pass: String, onDone: (Result<Unit>) -> Unit) -> Unit = { _, _, _, _ -> },
    onOtpVerificationComplete: () -> Unit = {},
    onOpenTour: (() -> Unit)? = null,
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showLanguageMenu by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Sign In, 1: Sign Up, 2: Staff Login
    var usePhoneAuth by remember { mutableStateOf(false) }

    var selectedCountry by remember { mutableStateOf(defaultCountryDialCode()) }
    var signInEmail by remember { mutableStateOf("") }
    var signInPhone by remember { mutableStateOf("") }
    var signInPassword by remember { mutableStateOf("") }
    var signInPasswordVisible by remember { mutableStateOf(false) }

    var signUpName by remember { mutableStateOf("") }
    var signUpEmail by remember { mutableStateOf("") }
    var signUpPhone by remember { mutableStateOf("") }
    var signUpPassword by remember { mutableStateOf("") }
    var signUpConfirmPassword by remember { mutableStateOf("") }
    var signUpPasswordVisible by remember { mutableStateOf(false) }

    var phoneOtpVerificationId by remember { mutableStateOf<String?>(null) }
    var phoneResendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var phoneOtpCode by remember { mutableStateOf("") }
    var phoneAuthBusy by remember { mutableStateOf(false) }
    var phoneSentToDisplay by remember { mutableStateOf("") }
    var phoneCooldownSec by remember { mutableIntStateOf(0) }

    LaunchedEffect(phoneCooldownSec) {
        if (phoneCooldownSec > 0) {
            delay(1000L)
            phoneCooldownSec -= 1
        }
    }

    var staffAviaryCode by remember { mutableStateOf("") }
    var staffEmail by remember { mutableStateOf("") }
    var staffPassword by remember { mutableStateOf("") }
    var staffPasswordVisible by remember { mutableStateOf(false) }

    var localError by remember { mutableStateOf<String?>(null) }
    var showForgotDialog by remember { mutableStateOf(false) }
    var pendingVerificationUser by remember { mutableStateOf<FirebaseUser?>(null) }
    var showOtpDialog by remember { mutableStateOf(false) }
    var otpTargetEmail by remember { mutableStateOf("") }

    val focusManager = LocalFocusManager.current
    val ext = LocalAviBreedColors.current
    val effectiveBusy = isLoading || phoneAuthBusy

    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.75.dp, ext.divider),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (onOpenTour != null) Arrangement.SpaceBetween else Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onOpenTour != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ext.secondarySurface,
                                border = BorderStroke(1.25.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .clickable { onOpenTour() }
                                    .testTag("auth_view_tour_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = stringResource(R.string.onboarding_view_tour),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.onboarding_view_tour),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        Box {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ext.secondarySurface,
                                border = BorderStroke(0.75.dp, ext.divider),
                                modifier = Modifier
                                    .clickable { showLanguageMenu = true }
                                    .testTag("auth_language_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Language,
                                        contentDescription = s.language,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = languageDisplayLabel(selectedLanguage),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = showLanguageMenu,
                                onDismissRequest = { showLanguageMenu = false }
                            ) {
                                SUPPORTED_LANGUAGES.forEach { opt ->
                                    val active = normalizeLanguageKey(selectedLanguage) == opt.key
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = if (active) "✓ ${opt.displayLabel}" else opt.displayLabel,
                                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            showLanguageMenu = false
                                            onSelectLanguage(opt.key)
                                        }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Image(
                        painter = painterResource(id = R.drawable.img_aviary_hero),
                        contentDescription = "AVIBREED botanical aviary illustration",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(MaterialTheme.shapes.large)
                    )
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        color = ext.secondarySurface,
                        border = BorderStroke(0.75.dp, ext.divider),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Eco,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = s.authTagline,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = s.authHeadline,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))

                    // Tab selector: Sign In vs Sign Up vs Staff Login
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = ext.secondarySurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = {
                                selectedTab = 0
                                localError = null
                                onClearError()
                            },
                            text = { Text(s.signIn, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("tab_sign_in")
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = {
                                selectedTab = 1
                                localError = null
                                onClearError()
                            },
                            text = { Text(s.signUp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("tab_sign_up")
                        )
                        Tab(
                            selected = selectedTab == 2,
                            onClick = {
                                selectedTab = 2
                                localError = null
                                onClearError()
                            },
                            text = { Text(s.staff, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("tab_staff_login")
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    val activeError = localError ?: errorMessage
                    if (!activeError.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = activeError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                if (selectedTab != 2 && (
                                        activeError.contains("not enabled", ignoreCase = true) ||
                                            activeError.contains("disabled", ignoreCase = true) ||
                                            activeError.contains("Continue with Google", ignoreCase = true)
                                        )
                                ) {
                                    Button(
                                        onClick = {
                                            localError = null
                                            val enteredPhone = if (selectedTab == 0) signInPhone else signUpPhone
                                            onGoogleSignIn(formatFullPhoneNumber(selectedCountry, enteredPhone))
                                        },
                                        enabled = !isLoading,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("error_banner_google_sign_in_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AccountCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(s.continueWithGoogle, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    if (selectedTab != 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                false to "Email & Password",
                                true to "Phone OTP"
                            ).forEach { (isPhoneMode, labelText) ->
                                val selected = usePhoneAuth == isPhoneMode
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else ext.secondarySurface,
                                    border = BorderStroke(
                                        width = if (selected) 1.25.dp else 0.75.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else ext.divider
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clickable {
                                            usePhoneAuth = isPhoneMode
                                            localError = null
                                            onClearError()
                                        }
                                        .testTag(if (isPhoneMode) "auth_mode_phone" else "auth_mode_email")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isPhoneMode) Icons.Rounded.Phone else Icons.Rounded.Email,
                                            contentDescription = labelText,
                                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = labelText,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                    }

                    if (selectedTab != 2 && usePhoneAuth) {
                        // ----------------- PHONE OTP LOGIN / SIGN UP -----------------
                        val currentPhone = if (selectedTab == 0) signInPhone else signUpPhone
                        if (selectedTab == 1) {
                            OutlinedTextField(
                                value = signUpName,
                                onValueChange = {
                                    signUpName = it
                                    localError = null
                                },
                                label = { Text(s.fullNameLabel) },
                                placeholder = { Text("Aviary Owner / Breeder") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                                shape = AvibreedFieldShape,
                                colors = avibreedFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("phone_sign_up_name_input")
                            )
                            Spacer(Modifier.height(10.dp))
                        }

                        CountryPhoneNumberField(
                            selectedCountry = selectedCountry,
                            onCountrySelected = { selectedCountry = it },
                            phoneNumber = currentPhone,
                            onPhoneNumberChange = { newPhone ->
                                if (selectedTab == 0) signInPhone = newPhone else signUpPhone = newPhone
                                localError = null
                                onClearError()
                            },
                            label = "Mobile Number (OTP Verification)",
                            testTagPrefix = "phone_auth",
                            required = true,
                            imeAction = if (phoneOtpVerificationId != null) ImeAction.Next else ImeAction.Done
                        )

                        AnimatedVisibility(visible = phoneOtpVerificationId != null) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "SMS OTP sent to $phoneSentToDisplay",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = phoneOtpCode,
                                    onValueChange = { input ->
                                        if (input.length <= 6) {
                                            phoneOtpCode = input.filter(Char::isDigit)
                                            localError = null
                                        }
                                    },
                                    label = { Text("Enter 6-Digit SMS OTP *") },
                                    placeholder = { Text("123456") },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Sms, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                    shape = AvibreedFieldShape,
                                    colors = avibreedFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("phone_otp_code_input")
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        if (phoneOtpVerificationId == null) {
                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    localError = null
                                    onClearError()
                                    val phoneErr = validatePhoneForCountry(selectedCountry, currentPhone, required = true)
                                    if (phoneErr != null) {
                                        localError = phoneErr
                                        return@Button
                                    }
                                    val digits = currentPhone.filter { it.isDigit() }
                                    val e164 = "${selectedCountry.dialCode}$digits"
                                    phoneAuthBusy = true
                                    CredentialAuthManager.startPhoneVerification(
                                        context = context,
                                        e164PhoneNumber = e164,
                                        resendToken = null,
                                        onCodeSent = { verId, token ->
                                            phoneOtpVerificationId = verId
                                            phoneResendToken = token
                                            phoneSentToDisplay = e164
                                            phoneOtpCode = ""
                                            phoneCooldownSec = 30
                                            phoneAuthBusy = false
                                        },
                                        onAutoVerified = { verifiedUser ->
                                            phoneAuthBusy = false
                                            onPhoneAuthSuccess(verifiedUser, e164)
                                        },
                                        onError = { msg ->
                                            phoneAuthBusy = false
                                            localError = msg
                                        }
                                    )
                                },
                                enabled = !effectiveBusy,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("send_phone_otp_button")
                            ) {
                                if (phoneAuthBusy) {
                                    CircularProgressIndicator(strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Sending OTP...")
                                } else {
                                    Text("Send OTP Code", fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    val verId = phoneOtpVerificationId.orEmpty()
                                    if (phoneOtpCode.length < 6) {
                                        localError = "Please enter the full 6-digit OTP code."
                                        return@Button
                                    }
                                    phoneAuthBusy = true
                                    localError = null
                                    onClearError()
                                    coroutineScope.launch {
                                        val res = CredentialAuthManager.verifyPhoneOtpCode(
                                            verificationId = verId,
                                            code = phoneOtpCode,
                                            displayName = if (selectedTab == 1) signUpName else ""
                                        )
                                        phoneAuthBusy = false
                                        when (res) {
                                            is AuthResult.Success -> onPhoneAuthSuccess(res.user, phoneSentToDisplay)
                                            AuthResult.Cancelled -> Unit
                                            is AuthResult.Error -> localError = res.message
                                        }
                                    }
                                },
                                enabled = !effectiveBusy,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("verify_phone_otp_button")
                            ) {
                                if (phoneAuthBusy) {
                                    CircularProgressIndicator(strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Verifying OTP...")
                                } else {
                                    Text("Verify OTP & Enter Workspace", fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        phoneOtpVerificationId = null
                                        phoneOtpCode = ""
                                        localError = null
                                    },
                                    enabled = !effectiveBusy
                                ) {
                                    Text("Change Number")
                                }
                                TextButton(
                                    onClick = {
                                        val digits = currentPhone.filter { it.isDigit() }
                                        val e164 = "${selectedCountry.dialCode}$digits"
                                        phoneAuthBusy = true
                                        CredentialAuthManager.startPhoneVerification(
                                            context = context,
                                            e164PhoneNumber = e164,
                                            resendToken = phoneResendToken,
                                            onCodeSent = { verId, token ->
                                                phoneOtpVerificationId = verId
                                                phoneResendToken = token
                                                phoneCooldownSec = 30
                                                phoneAuthBusy = false
                                            },
                                            onAutoVerified = { verifiedUser ->
                                                phoneAuthBusy = false
                                                onPhoneAuthSuccess(verifiedUser, e164)
                                            },
                                            onError = { msg ->
                                                phoneAuthBusy = false
                                                localError = msg
                                            }
                                        )
                                    },
                                    enabled = !effectiveBusy && phoneCooldownSec <= 0
                                ) {
                                    Text(if (phoneCooldownSec > 0) "Resend in ${phoneCooldownSec}s" else "Resend OTP")
                                }
                            }
                        }
                    } else if (selectedTab == 0) {
                        // ----------------- SIGN IN FORM -----------------
                        OutlinedTextField(
                            value = signInEmail,
                            onValueChange = {
                                signInEmail = it
                                localError = null
                            },
                            label = { Text(s.emailLabel) },
                            placeholder = { Text("name@example.com") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Email, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                            shape = AvibreedFieldShape,
                            colors = avibreedFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sign_in_email_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        CountryPhoneNumberField(
                            selectedCountry = selectedCountry,
                            onCountrySelected = { selectedCountry = it },
                            phoneNumber = signInPhone,
                            onPhoneNumberChange = {
                                signInPhone = it
                                localError = null
                            },
                            label = s.mobileOptionalLabel,
                            testTagPrefix = "sign_in",
                            imeAction = ImeAction.Next
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = signInPassword,
                            onValueChange = {
                                signInPassword = it
                                localError = null
                            },
                            label = { Text(s.passwordLabel) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            trailingIcon = {
                                IconButton(onClick = { signInPasswordVisible = !signInPasswordVisible }) {
                                    Icon(
                                        imageVector = if (signInPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = "Toggle password visibility"
                                    )
                                }
                            },
                            visualTransformation = if (signInPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                            shape = AvibreedFieldShape,
                            colors = avibreedFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sign_in_password_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = {
                                    localError = null
                                    showForgotDialog = true
                                },
                                modifier = Modifier.testTag("forgot_password_btn")
                            ) {
                                Text(s.forgotPassword, style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                val cleanEmail = signInEmail.trim()
                                val formattedPhone = formatFullPhoneNumber(selectedCountry, signInPhone)
                                if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
                                    localError = "Please enter a valid email address."
                                    return@Button
                                }
                                val phoneErr = validatePhoneForCountry(selectedCountry, signInPhone, required = false)
                                if (phoneErr != null) {
                                    localError = phoneErr
                                    return@Button
                                }
                                if (signInPassword.length < 6) {
                                    localError = "Password must be at least 6 characters."
                                    return@Button
                                }
                                onEmailSignIn(cleanEmail, signInPassword, formattedPhone) { res ->
                                    res.onFailure { err ->
                                        localError = err.localizedMessage ?: "Sign-in failed."
                                    }
                                }
                            },
                            enabled = !effectiveBusy,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("email_sign_in_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Signing in...")
                            } else {
                                Text(s.signInWithEmail, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else if (selectedTab == 1) {
                        // ----------------- SIGN UP FORM -----------------
                        OutlinedTextField(
                            value = signUpName,
                            onValueChange = {
                                signUpName = it
                                localError = null
                            },
                            label = { Text(s.fullNameLabel) },
                            placeholder = { Text("Aviary Owner / Breeder") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                            shape = AvibreedFieldShape,
                            colors = avibreedFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sign_up_name_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = signUpEmail,
                            onValueChange = {
                                signUpEmail = it
                                localError = null
                            },
                            label = { Text(s.emailLabel) },
                            placeholder = { Text("name@example.com") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Email, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                            shape = AvibreedFieldShape,
                            colors = avibreedFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sign_up_email_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        CountryPhoneNumberField(
                            selectedCountry = selectedCountry,
                            onCountrySelected = { selectedCountry = it },
                            phoneNumber = signUpPhone,
                            onPhoneNumberChange = {
                                signUpPhone = it
                                localError = null
                            },
                            label = s.mobileRequiredLabel,
                            testTagPrefix = "sign_up",
                            imeAction = ImeAction.Next
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = signUpPassword,
                            onValueChange = {
                                signUpPassword = it
                                localError = null
                            },
                            label = { Text("${s.passwordLabel} (min 6)") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            trailingIcon = {
                                IconButton(onClick = { signUpPasswordVisible = !signUpPasswordVisible }) {
                                    Icon(
                                        imageVector = if (signUpPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = "Toggle password visibility"
                                    )
                                }
                            },
                            visualTransformation = if (signUpPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                            shape = AvibreedFieldShape,
                            colors = avibreedFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sign_up_password_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = signUpConfirmPassword,
                            onValueChange = {
                                signUpConfirmPassword = it
                                localError = null
                            },
                            label = { Text(s.confirmPasswordLabel) },
                            leadingIcon = {
                                Icon(Icons.Rounded.LockReset, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            visualTransformation = if (signUpPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                            shape = AvibreedFieldShape,
                            colors = avibreedFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sign_up_confirm_password_input")
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                val cleanName = signUpName.trim()
                                val cleanEmail = signUpEmail.trim()
                                val formattedPhone = formatFullPhoneNumber(selectedCountry, signUpPhone)
                                if (cleanName.isBlank()) {
                                    localError = "Please enter your name."
                                    return@Button
                                }
                                if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
                                    localError = "Please enter a valid email address."
                                    return@Button
                                }
                                val phoneErr = validatePhoneForCountry(selectedCountry, signUpPhone, required = true)
                                if (phoneErr != null) {
                                    localError = phoneErr
                                    return@Button
                                }
                                if (signUpPassword.length < 6) {
                                    localError = "Password must be at least 6 characters."
                                    return@Button
                                }
                                if (signUpPassword != signUpConfirmPassword) {
                                    localError = "Passwords do not match."
                                    return@Button
                                }
                                onEmailSignUp(cleanName, cleanEmail, signUpPassword, formattedPhone) { res ->
                                    res.onSuccess { user ->
                                        pendingVerificationUser = user
                                        otpTargetEmail = cleanEmail
                                        showOtpDialog = true
                                    }.onFailure { err ->
                                        localError = err.localizedMessage ?: "Sign-up failed."
                                    }
                                }
                            },
                            enabled = !effectiveBusy,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("email_sign_up_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Creating Account...")
                            } else {
                                Text(s.signUpVerifyEmail, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        // ----------------- STAFF LOGIN FORM -----------------
                        Surface(
                            color = ext.secondarySurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.75.dp, ext.divider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Badge,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Enter the Aviary Code, Staff Email & Password created by your aviary owner.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = staffAviaryCode,
                            onValueChange = {
                                staffAviaryCode = it.uppercase()
                                localError = null
                            },
                            label = { Text("Aviary Code * (e.g. AV-7K4M9Q)") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Key, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Next
                            ),
                            shape = AvibreedFieldShape,
                            colors = avibreedFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("landing_staff_code_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = staffEmail,
                            onValueChange = {
                                staffEmail = it
                                localError = null
                            },
                            label = { Text("Staff Email *") },
                            placeholder = { Text("staff@example.com") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Email, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                            shape = AvibreedFieldShape,
                            colors = avibreedFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("landing_staff_email_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = staffPassword,
                            onValueChange = {
                                staffPassword = it
                                localError = null
                            },
                            label = { Text("Staff Password *") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            trailingIcon = {
                                IconButton(onClick = { staffPasswordVisible = !staffPasswordVisible }) {
                                    Icon(
                                        imageVector = if (staffPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = "Toggle password visibility"
                                    )
                                }
                            },
                            visualTransformation = if (staffPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                            shape = AvibreedFieldShape,
                            colors = avibreedFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("landing_staff_password_input")
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                val cleanCode = staffAviaryCode.trim().uppercase()
                                val cleanEmail = staffEmail.trim()
                                if (cleanCode.length < 4) {
                                    localError = "Please enter the Aviary Code (e.g. AV-7K4M9Q)."
                                    return@Button
                                }
                                if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
                                    localError = "Please enter your staff email address."
                                    return@Button
                                }
                                if (staffPassword.length < 6) {
                                    localError = "Please enter your staff password (at least 6 characters)."
                                    return@Button
                                }
                                onStaffSignIn(cleanCode, cleanEmail, staffPassword) { res ->
                                    res.onFailure { err ->
                                        localError = err.localizedMessage ?: "Staff sign-in failed."
                                    }
                                }
                            },
                            enabled = !isLoading,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("landing_staff_sign_in_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Signing in as Staff...")
                            } else {
                                Text("Sign In as Staff", fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                focusManager.clearFocus()
                                val cleanCode = staffAviaryCode.trim().uppercase()
                                val cleanEmail = staffEmail.trim()
                                if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
                                    localError = "Enter your invited staff email before verifying with Google."
                                    return@OutlinedButton
                                }
                                if (staffPassword.isBlank()) {
                                    localError = "Enter the staff password set by your owner."
                                    return@OutlinedButton
                                }
                                onStaffGoogleSignIn(cleanCode, cleanEmail, staffPassword) { res ->
                                    res.onFailure { err ->
                                        localError = err.localizedMessage ?: "Staff Google sign-in failed."
                                    }
                                }
                            },
                            enabled = !isLoading,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(0.75.dp, ext.divider),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("landing_staff_google_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Verify & Sign In with Google (Staff)", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    if (selectedTab != 2) {
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HorizontalDivider(modifier = Modifier.weight(1f), color = ext.divider)
                            Text(
                                text = "  ${s.orLabel}  ",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            HorizontalDivider(modifier = Modifier.weight(1f), color = ext.divider)
                        }
                        Spacer(Modifier.height(16.dp))

                        if (!activeError.isNullOrBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = activeError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                        }

                        // Instant Google Sign In
                        OutlinedButton(
                            onClick = {
                                val enteredPhone = if (selectedTab == 0) signInPhone else signUpPhone
                                onGoogleSignIn(formatFullPhoneNumber(selectedCountry, enteredPhone))
                            },
                            enabled = !effectiveBusy,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = ext.secondarySurface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            border = BorderStroke(0.75.dp, ext.divider),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("google_sign_in_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(10.dp))
                                Text("Signing in with Google...", fontWeight = FontWeight.SemiBold)
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AccountCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(s.continueWithGoogle, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        TextButton(
                            onClick = {
                                selectedTab = 2
                                localError = null
                            },
                            modifier = Modifier.testTag("switch_to_staff_login_btn")
                        ) {
                            Icon(Icons.Rounded.Badge, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.staffMemberPrompt, fontWeight = FontWeight.SemiBold)
                        }

                        var showAuthLegalTitle by remember { mutableStateOf<String?>(null) }
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { showAuthLegalTitle = "Terms of Service" },
                                modifier = Modifier.testTag("auth_terms_btn")
                            ) {
                                Text(
                                    "Terms of Service",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                "·",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(
                                onClick = { showAuthLegalTitle = "Privacy Policy" },
                                modifier = Modifier.testTag("auth_privacy_btn")
                            ) {
                                Text(
                                    "Privacy Policy",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        if (showAuthLegalTitle != null) {
                            val sections = if (showAuthLegalTitle == "Terms of Service") {
                                AVIBREED_TERMS_SECTIONS
                            } else {
                                AVIBREED_PRIVACY_SECTIONS
                            }
                            AlertDialog(
                                onDismissRequest = { showAuthLegalTitle = null },
                                title = { Text(showAuthLegalTitle.orEmpty(), fontWeight = FontWeight.Bold) },
                                text = {
                                    Column(
                                        modifier = Modifier.verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        sections.forEach { sec ->
                                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Text(
                                                    sec.heading,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    sec.body,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                },
                                confirmButton = {
                                    Button(onClick = { showAuthLegalTitle = null }) {
                                        Text("Close", fontWeight = FontWeight.Bold)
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

    // ----------------- FORGOT PASSWORD DIALOG -----------------
    if (showForgotDialog) {
        var resetEmail by remember { mutableStateOf(signInEmail.ifBlank { signUpEmail }) }
        var resetSending by remember { mutableStateOf(false) }
        var resetError by remember { mutableStateOf<String?>(null) }
        var resetSentSuccess by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!resetSending) showForgotDialog = false },
            icon = {
                Icon(Icons.Rounded.LockReset, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            },
            title = {
                Text("Reset Password", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (resetSentSuccess) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Reset Email Dispatched!", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                }
                                Text(
                                    "A password reset link has been sent to $resetEmail. Please open the link in your inbox to enter a new password, then return here to sign in.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    } else {
                        Text(
                            "Enter the email address registered with your account. We will send you an official password reset link immediately.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        OutlinedTextField(
                            value = resetEmail,
                            onValueChange = {
                                resetEmail = it
                                resetError = null
                            },
                            label = { Text("Email Address") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = AvibreedFieldShape,
                            colors = avibreedFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reset_email_input")
                        )
                        if (!resetError.isNullOrBlank()) {
                            Text(resetError.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {
                if (resetSentSuccess) {
                    Button(
                        onClick = { showForgotDialog = false },
                        modifier = Modifier.testTag("reset_done_button")
                    ) {
                        Text("Back to Sign In")
                    }
                } else {
                    Button(
                        onClick = {
                            val clean = resetEmail.trim()
                            if (clean.isBlank() || !clean.contains("@")) {
                                resetError = "Please enter a valid email address."
                                return@Button
                            }
                            resetSending = true
                            resetError = null
                            onForgotPassword(clean) { res ->
                                resetSending = false
                                res.onSuccess {
                                    resetSentSuccess = true
                                }.onFailure { err ->
                                    resetError = err.localizedMessage ?: "Could not send reset email."
                                }
                            }
                        },
                        enabled = !resetSending,
                        modifier = Modifier.testTag("send_reset_button")
                    ) {
                        if (resetSending) {
                            CircularProgressIndicator(strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Sending...")
                        } else {
                            Text("Send Reset Link")
                        }
                    }
                }
            },
            dismissButton = {
                if (!resetSentSuccess) {
                    TextButton(onClick = { showForgotDialog = false }) {
                        Text("Cancel")
                    }
                }
            }
        )
    }

    // ----------------- EMAIL OTP & VERIFICATION DIALOG -----------------
    if (showOtpDialog) {
        var otpCode by remember { mutableStateOf("") }
        var isCheckingVerification by remember { mutableStateOf(false) }
        var verificationNotice by remember { mutableStateOf<String?>(null) }
        var isEmailVerified by remember { mutableStateOf(pendingVerificationUser?.isEmailVerified == true) }
        val scope = rememberCoroutineScope()

        AlertDialog(
            onDismissRequest = {
                showOtpDialog = false
                onOtpVerificationComplete()
            },
            icon = {
                Icon(
                    imageVector = if (isEmailVerified) Icons.Rounded.CheckCircle else Icons.Rounded.MarkEmailRead,
                    contentDescription = null,
                    tint = if (isEmailVerified) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(if (isEmailVerified) "Email Verified!" else "Verify Your Email", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Sent to: $otpTargetEmail",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    if (isEmailVerified) {
                        Text(
                            "Your email has been verified successfully! You can now start using AVIBREED.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        Text(
                            "A verification link has been sent to your email. Tap the link in your inbox then press 'Check Link Status', or enter your 6-digit verification code if configured.",
                            style = MaterialTheme.typography.bodySmall
                        )

                        OutlinedTextField(
                            value = otpCode,
                            onValueChange = { if (it.length <= 6) otpCode = it.filter(Char::isDigit) },
                            label = { Text("6-Digit OTP Code (Optional)") },
                            placeholder = { Text("123456") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = AvibreedFieldShape,
                            colors = avibreedFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("otp_code_input")
                        )

                        if (!verificationNotice.isNullOrBlank()) {
                            Text(verificationNotice.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    scope.launch {
                                        verificationNotice = "Resending verification email..."
                                        CredentialAuthManager.sendEmailVerification()
                                            .onSuccess { verificationNotice = "Verification link resent to your inbox!" }
                                            .onFailure { verificationNotice = it.localizedMessage ?: "Could not resend email." }
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Resend Email")
                            }

                            TextButton(
                                onClick = {
                                    scope.launch {
                                        isCheckingVerification = true
                                        val refreshed = CredentialAuthManager.reloadUser()
                                        isCheckingVerification = false
                                        if (refreshed?.isEmailVerified == true) {
                                            isEmailVerified = true
                                            verificationNotice = "Email verified!"
                                        } else {
                                            verificationNotice = "Not yet verified. Please tap the link sent to your inbox."
                                        }
                                    }
                                }
                            ) {
                                if (isCheckingVerification) {
                                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(14.dp))
                                } else {
                                    Text("Check Link Status")
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isEmailVerified || otpCode.length == 6) {
                            showOtpDialog = false
                            onOtpVerificationComplete()
                        } else {
                            scope.launch {
                                isCheckingVerification = true
                                val refreshed = CredentialAuthManager.reloadUser()
                                isCheckingVerification = false
                                if (refreshed?.isEmailVerified == true) {
                                    isEmailVerified = true
                                    showOtpDialog = false
                                    onOtpVerificationComplete()
                                } else {
                                    verificationNotice = "Click the link in your email inbox, then tap Verify & Continue (or tap 'Skip for Now' to enter)."
                                }
                            }
                        }
                    },
                    enabled = !isCheckingVerification,
                    modifier = Modifier.testTag("verify_otp_continue_button")
                ) {
                    if (isCheckingVerification) {
                        CircularProgressIndicator(strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Checking...")
                    } else {
                        Text(if (isEmailVerified) "Continue to Workspace" else "Verify & Continue")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showOtpDialog = false
                        onOtpVerificationComplete()
                    },
                    modifier = Modifier.testTag("skip_otp_continue_button")
                ) {
                    Text("Skip for Now")
                }
            }
        )
    }
}
