package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Patterns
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

private tailrec fun Context.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

private fun isEmailCollision(e: Exception): Boolean {
    val code = (e as? FirebaseAuthException)?.errorCode.orEmpty()
    val msg = e.localizedMessage.orEmpty()
    return e is FirebaseAuthUserCollisionException ||
        code == "ERROR_EMAIL_ALREADY_IN_USE" ||
        msg.contains("already in use", ignoreCase = true)
}

private fun formatAuthException(e: Exception): String {
    val code = (e as? FirebaseAuthException)?.errorCode.orEmpty()
    val msg = e.localizedMessage.orEmpty()
    return when {
        code == "ERROR_OPERATION_NOT_ALLOWED" || msg.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ->
            "This sign-in provider is not enabled yet in Firebase Console Authentication > Sign-in method. Enable it or use Continue with Google."
        code == "ERROR_INVALID_EMAIL" ->
            "Please enter a valid email address."
        code == "ERROR_INVALID_CREDENTIAL" || code == "ERROR_WRONG_PASSWORD" ->
            "Invalid email or password. If you created your account with Google, tap Continue with Google — or tap Forgot password? to set a password."
        code == "ERROR_USER_NOT_FOUND" ->
            "No account found for that email. Switch to Register to create one."
        isEmailCollision(e) ->
            "An account with this email already exists. Sign in with your password, tap Forgot password?, or use Continue with Google."
        code == "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" ->
            "An account with this email already exists using another sign-in method. Please use Continue with Google."
        code == "ERROR_WEAK_PASSWORD" ->
            "Please use a stronger password (at least 6 characters)."
        code == "ERROR_TOO_MANY_REQUESTS" ->
            "Too many attempts. Please wait a moment and try again."
        code == "ERROR_NETWORK_REQUEST_FAILED" ->
            "Network error. Check your internet connection and try again."
        msg.isNotBlank() -> msg
        else -> "Authentication failed. Please try again."
    }
}

@Composable
fun EmailPasswordAuthForm(
    isLoading: Boolean,
    onLoadingChange: (Boolean) -> Unit,
    onStatusMessage: (String?, Boolean) -> Unit,
    onSignedIn: (FirebaseUser) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var isRegisterMode by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(false to "Sign In", true to "Register").forEach { (reg, label) ->
                val selected = isRegisterMode == reg
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(
                        1.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            isRegisterMode = reg
                            onStatusMessage(null, false)
                        }
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 9.dp)
                    )
                }
            }
        }

        if (isRegisterMode) {
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Full / Aviary Keeper Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("email_auth_name_input")
            )
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("email_auth_email_input")
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = "Toggle password"
                    )
                }
            },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("email_auth_password_input")
        )

        if (!isRegisterMode) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(
                    enabled = !isLoading,
                    onClick = {
                        val cleanEmail = email.trim()
                        if (cleanEmail.isBlank()) {
                            onStatusMessage("Enter your email address above to receive a reset link.", true)
                            return@TextButton
                        }
                        scope.launch {
                            onLoadingChange(true)
                            try {
                                Firebase.auth.sendPasswordResetEmail(cleanEmail).await()
                                onStatusMessage("Password reset link sent to $cleanEmail.", false)
                            } catch (e: Exception) {
                                onStatusMessage(formatAuthException(e), true)
                            } finally {
                                onLoadingChange(false)
                            }
                        }
                    },
                    modifier = Modifier.testTag("forgot_password_button")
                ) {
                    Text("Forgot password?")
                }
            }
        }

        Button(
            onClick = {
                val cleanEmail = email.trim()
                if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() || password.length < 6) {
                    onStatusMessage("Enter a valid email address and a password of at least 6 characters.", true)
                    return@Button
                }
                scope.launch {
                    onLoadingChange(true)
                    onStatusMessage(null, false)
                    try {
                        val user = if (isRegisterMode) {
                            try {
                                val result = Firebase.auth.createUserWithEmailAndPassword(cleanEmail, password).await()
                                val created = result.user ?: throw IllegalStateException("Account created but user unavailable.")
                                if (fullName.isNotBlank()) {
                                    runCatching {
                                        created.updateProfile(
                                            UserProfileChangeRequest.Builder()
                                                .setDisplayName(fullName.trim())
                                                .build()
                                        ).await()
                                    }
                                }
                                runCatching { created.sendEmailVerification().await() }
                                created
                            } catch (e: Exception) {
                                if (isEmailCollision(e)) {
                                    try {
                                        val signInResult = Firebase.auth.signInWithEmailAndPassword(cleanEmail, password).await()
                                        signInResult.user ?: throw e
                                    } catch (_: Exception) {
                                        isRegisterMode = false
                                        onStatusMessage(
                                            "An account for $cleanEmail already exists. Switched to Sign In — enter your password, tap Forgot password?, or use Continue with Google.",
                                            true
                                        )
                                        return@launch
                                    }
                                } else {
                                    throw e
                                }
                            }
                        } else {
                            val result = Firebase.auth.signInWithEmailAndPassword(cleanEmail, password).await()
                            result.user ?: throw IllegalStateException("Sign-in failed.")
                        }
                        onSignedIn(user)
                    } catch (e: Exception) {
                        onStatusMessage(formatAuthException(e), true)
                    } finally {
                        onLoadingChange(false)
                    }
                }
            },
            enabled = !isLoading,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("email_auth_submit_button")
        ) {
            if (isLoading) {
                CircularProgressIndicator(strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = if (isRegisterMode) "Create Account & Verify Email" else "Sign In with Email",
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun PhoneOtpAuthForm(
    isLoading: Boolean,
    onLoadingChange: (Boolean) -> Unit,
    onStatusMessage: (String?, Boolean) -> Unit,
    onSignedIn: (FirebaseUser) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var phoneInput by remember { mutableStateOf("+91") }
    var otpCode by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = phoneInput,
            onValueChange = { phoneInput = it },
            label = { Text("Mobile Number with Country Code (e.g. +91...)") },
            leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("phone_auth_input")
        )

        if (verificationId == null) {
            Button(
                onClick = {
                    val cleanPhone = phoneInput.trim().replace(" ", "")
                    if (!cleanPhone.startsWith("+") || cleanPhone.length < 10) {
                        onStatusMessage("Include country code starting with + (e.g. +919876543210).", true)
                        return@Button
                    }
                    val activity = context.findHostActivity()
                    if (activity == null) {
                        onStatusMessage("Unable to launch phone verification from current window.", true)
                        return@Button
                    }
                    onLoadingChange(true)
                    onStatusMessage(null, false)
                    val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                            scope.launch {
                                try {
                                    val user = Firebase.auth.signInWithCredential(credential).await().user
                                    if (user != null) onSignedIn(user)
                                } catch (e: Exception) {
                                    onStatusMessage(formatAuthException(e), true)
                                } finally {
                                    onLoadingChange(false)
                                }
                            }
                        }

                        override fun onVerificationFailed(e: FirebaseException) {
                            onLoadingChange(false)
                            onStatusMessage(formatAuthException(e), true)
                        }

                        override fun onCodeSent(verId: String, token: PhoneAuthProvider.ForceResendingToken) {
                            verificationId = verId
                            onLoadingChange(false)
                            onStatusMessage("SMS verification code sent to $cleanPhone.", false)
                        }
                    }

                    val options = PhoneAuthOptions.newBuilder(Firebase.auth)
                        .setPhoneNumber(cleanPhone)
                        .setTimeout(60L, TimeUnit.SECONDS)
                        .setActivity(activity)
                        .setCallbacks(callbacks)
                        .build()
                    PhoneAuthProvider.verifyPhoneNumber(options)
                },
                enabled = !isLoading,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("phone_send_otp_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text("Send SMS OTP", fontWeight = FontWeight.SemiBold)
            }
        } else {
            OutlinedTextField(
                value = otpCode,
                onValueChange = { otpCode = it },
                label = { Text("6-Digit OTP Code") },
                leadingIcon = { Icon(Icons.Rounded.Sms, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("phone_otp_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { verificationId = null; otpCode = "" },
                    modifier = Modifier.weight(1f)
                ) { Text("Change Number") }
                Button(
                    onClick = {
                        val verId = verificationId ?: return@Button
                        if (otpCode.trim().length < 6) {
                            onStatusMessage("Enter the 6-digit OTP sent to your phone.", true)
                            return@Button
                        }
                        scope.launch {
                            onLoadingChange(true)
                            try {
                                val cred = PhoneAuthProvider.getCredential(verId, otpCode.trim())
                                val user = Firebase.auth.signInWithCredential(cred).await().user
                                    ?: throw IllegalStateException("OTP verified but user unavailable.")
                                onSignedIn(user)
                            } catch (e: Exception) {
                                onStatusMessage(formatAuthException(e), true)
                            } finally {
                                onLoadingChange(false)
                            }
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("phone_verify_otp_button")
                ) {
                    Text("Verify OTP")
                }
            }
        }
    }
}

@Composable
fun EmailVerificationGateScreen(
    email: String,
    onVerified: (FirebaseUser) -> Unit,
    onSignOut: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.Rounded.MarkEmailRead,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(56.dp)
                )
                Text("Verify Your Email", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    "We sent a verification link to $email. Please open the link in your email to activate your account.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                if (!status.isNullOrBlank()) {
                    Text(status.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
                }
                Button(
                    onClick = {
                        scope.launch {
                            busy = true
                            try {
                                val u = Firebase.auth.currentUser
                                u?.reload()?.await()
                                val refreshed = Firebase.auth.currentUser
                                if (refreshed != null && refreshed.isEmailVerified) {
                                    onVerified(refreshed)
                                } else {
                                    status = "Email is not marked verified yet. Please tap the link in your inbox and retry."
                                }
                            } catch (e: Exception) {
                                status = e.localizedMessage ?: "Failed to refresh verification status."
                            } finally {
                                busy = false
                            }
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("check_email_verified_button")
                ) {
                    Text(if (busy) "Checking..." else "I've Verified — Continue")
                }
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            busy = true
                            try {
                                Firebase.auth.currentUser?.sendEmailVerification()?.await()
                                status = "Verification email re-sent to $email."
                            } catch (e: Exception) {
                                status = e.localizedMessage ?: "Could not resend email right now."
                            } finally {
                                busy = false
                            }
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Resend Verification Email")
                }
                TextButton(onClick = onSignOut) {
                    Text("Use Another Account")
                }
            }
        }
    }
}
