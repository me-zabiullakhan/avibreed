package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.StaffInvite

private fun defaultPermsForRole(role: String): Map<String, Boolean> = when (role) {
    "Owner", "Admin" -> mapOf(
        "canManageBirds" to true,
        "canManageBreeding" to true,
        "canManageHealth" to true,
        "canManageFinance" to true,
        "canManageTeam" to true
    )
    "Manager" -> mapOf(
        "canManageBirds" to true,
        "canManageBreeding" to true,
        "canManageHealth" to true,
        "canManageFinance" to true,
        "canManageTeam" to false
    )
    "Staff" -> mapOf(
        "canManageBirds" to true,
        "canManageBreeding" to true,
        "canManageHealth" to true,
        "canManageFinance" to false,
        "canManageTeam" to false
    )
    else -> mapOf(
        "canManageBirds" to false,
        "canManageBreeding" to false,
        "canManageHealth" to false,
        "canManageFinance" to false,
        "canManageTeam" to false
    )
}

private fun generateReadablePassword(): String {
    val letters = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz"
    val digits = "23456789"
    val part1 = (1..4).map { letters.random() }.joinToString("")
    val part2 = (1..4).map { digits.random() }.joinToString("")
    return "$part1$part2"
}

@Composable
fun CreateStaffCredentialDialog(
    aviaryCode: String,
    onDismiss: () -> Unit,
    onCreateInvite: (
        displayName: String,
        email: String,
        password: String,
        role: String,
        perms: Map<String, Boolean>,
        onDone: (Result<StaffInvite>) -> Unit,
    ) -> Unit,
    onSaveByUid: (
        uid: String,
        displayName: String,
        email: String,
        role: String,
        perms: Map<String, Boolean>,
    ) -> Unit,
) {
    var mode by remember { mutableStateOf("EmailPassword") }
    var memberUid by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var role by remember { mutableStateOf("Staff") }
    var perms by remember { mutableStateOf(defaultPermsForRole("Staff")) }
    var submitting by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val emailTrimmed = email.trim()
    val isEmailValid = emailTrimmed.contains("@") && emailTrimmed.contains(".")
    val canSave = if (mode == "EmailPassword") {
        !submitting && name.isNotBlank() && isEmailValid && password.length >= 6
    } else {
        !submitting && memberUid.isNotBlank() && name.isNotBlank()
    }

    FormDialog(
        title = "Create Staff Account",
        subtitle = "Set staff email, password & access role",
        onDismiss = onDismiss,
        saveLabel = if (submitting) "Creating..." else if (mode == "EmailPassword") "Create Staff" else "Save Member",
        saveEnabled = canSave,
        onSave = {
            errorMsg = null
            if (mode == "EmailPassword") {
                submitting = true
                onCreateInvite(name.trim(), emailTrimmed, password, role, perms) { res ->
                    submitting = false
                    res.onSuccess { onDismiss() }
                        .onFailure { err -> errorMsg = err.localizedMessage ?: "Could not create staff access." }
                }
            } else {
                onSaveByUid(memberUid.trim(), name.trim(), emailTrimmed, role, perms)
                onDismiss()
            }
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("EmailPassword" to "Email & Password", "Uid" to "Firebase UID").forEach { (key, label) ->
                val selected = mode == key
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(
                        1.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { mode = key; errorMsg = null }
                        .testTag("staff_mode_${key.lowercase()}")
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        if (errorMsg != null) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorMsg.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        if (mode == "Uid") {
            OutlinedTextField(
                value = memberUid,
                onValueChange = { memberUid = it },
                label = { Text("User Firebase UID *") },
                leadingIcon = { Icon(Icons.Rounded.Key, contentDescription = null) },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("staff_uid_input")
            )
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Staff Full Name *") },
            leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
            singleLine = true,
            shape = AvibreedFieldShape,
            colors = avibreedFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("staff_name_input")
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(if (mode == "EmailPassword") "Staff Email *" else "Email") },
            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            shape = AvibreedFieldShape,
            colors = avibreedFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("staff_email_input")
        )

        if (mode == "EmailPassword") {
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Set Password * (min 6 chars)") },
                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password"
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                supportingText = {
                    Text(
                        if (password.isNotEmpty() && password.length < 6) "Password must be at least 6 characters"
                        else "Staff enters this email & password after signing in with Google"
                    )
                },
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("staff_password_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (aviaryCode.isNotBlank()) {
                    Text(
                        text = "Aviary Code: $aviaryCode",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Spacer(Modifier.width(1.dp))
                }
                AssistChip(
                    onClick = {
                        password = generateReadablePassword()
                        passwordVisible = true
                    },
                    label = { Text("Generate Password") },
                    leadingIcon = {
                        Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier.testTag("generate_staff_password_chip")
                )
            }
        }

        DropdownSelector(
            label = "Role",
            selectedValue = role,
            options = if (mode == "Uid") listOf("Owner", "Admin", "Manager", "Staff", "Viewer")
            else listOf("Staff", "Manager", "Admin", "Viewer"),
            onSelect = { chosen ->
                role = chosen
                perms = defaultPermsForRole(chosen)
            }
        )

        FormSectionCard(title = "Permissions", subtitle = "Customize what this staff member can edit") {
            val entries = listOf(
                "canManageBirds" to "Manage Birds & Chicks",
                "canManageBreeding" to "Manage Pairs, Clutches & Eggs",
                "canManageHealth" to "Manage Health & Checkups",
                "canManageFinance" to "Manage Sales & Finance",
                "canManageTeam" to "Manage Team & Invites"
            )
            entries.forEach { (key, label) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, style = MaterialTheme.typography.bodySmall)
                    Switch(
                        checked = perms[key] ?: false,
                        onCheckedChange = { checked ->
                            perms = perms.toMutableMap().apply { put(key, checked) }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ResetStaffPasswordDialog(
    invite: StaffInvite,
    onDismiss: () -> Unit,
    onSavePassword: (newPassword: String, onDone: (Result<Unit>) -> Unit) -> Unit,
) {
    var password by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    FormDialog(
        title = "Update Staff Password",
        subtitle = "${invite.displayName} • ${invite.email}",
        onDismiss = onDismiss,
        saveLabel = if (saving) "Updating..." else "Update Password",
        saveEnabled = !saving && password.length >= 6,
        onSave = {
            saving = true
            errorMsg = null
            onSavePassword(password) { res ->
                saving = false
                res.onSuccess { onDismiss() }
                    .onFailure { err -> errorMsg = err.localizedMessage ?: "Failed to update password." }
            }
        }
    ) {
        if (errorMsg != null) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorMsg.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("New Password * (min 6 chars)") },
            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { visible = !visible }) {
                    Icon(
                        imageVector = if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (visible) "Hide password" else "Show password"
                    )
                }
            },
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            shape = AvibreedFieldShape,
            colors = avibreedFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("reset_staff_password_input")
        )
        AssistChip(
            onClick = {
                password = generateReadablePassword()
                visible = true
            },
            label = { Text("Generate Password") },
            leadingIcon = {
                Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        )
    }
}

@Composable
fun JoinAviaryAsStaffDialog(
    defaultEmail: String = "",
    preloadedInvite: StaffInvite? = null,
    onDismiss: () -> Unit,
    onJoin: (
        aviaryCode: String,
        email: String,
        password: String,
        preloadedInvite: StaffInvite?,
        onDone: (Result<StaffInvite>) -> Unit,
    ) -> Unit,
) {
    var aviaryCode by remember(preloadedInvite) { mutableStateOf(preloadedInvite?.aviaryCode.orEmpty()) }
    var email by remember(preloadedInvite, defaultEmail) {
        mutableStateOf(preloadedInvite?.email?.ifBlank { defaultEmail } ?: defaultEmail)
    }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var joining by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val sameSignedInEmail = defaultEmail.isNotBlank() &&
        email.trim().equals(defaultEmail.trim(), ignoreCase = true)

    FormDialog(
        title = "Join Aviary as Staff",
        subtitle = preloadedInvite?.let { "${it.aviaryName} • Role: ${it.role}" }
            ?: "Enter credentials created by the aviary owner",
        onDismiss = onDismiss,
        saveLabel = if (joining) "Joining..." else "Join Aviary",
        saveEnabled = !joining && email.trim().contains("@") && password.isNotBlank() &&
            (preloadedInvite != null || sameSignedInEmail || aviaryCode.trim().length >= 4),
        onSave = {
            joining = true
            errorMsg = null
            onJoin(aviaryCode.trim(), email.trim(), password, preloadedInvite) { res ->
                joining = false
                res.onSuccess { onDismiss() }
                    .onFailure { err -> errorMsg = err.localizedMessage ?: "Unable to verify staff credentials." }
            }
        }
    ) {
        if (errorMsg != null) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorMsg.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        if (preloadedInvite != null) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Invite for ${preloadedInvite.aviaryName}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Role: ${preloadedInvite.role} • Aviary Code: ${preloadedInvite.aviaryCode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            OutlinedTextField(
                value = aviaryCode,
                onValueChange = { aviaryCode = it.uppercase() },
                label = {
                    Text(
                        if (sameSignedInEmail) "Aviary Code (Optional if invited to your email)"
                        else "Aviary Code * (e.g. AV-7K4M9Q)"
                    )
                },
                leadingIcon = { Icon(Icons.Rounded.Key, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("join_staff_code_input")
            )
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            readOnly = preloadedInvite != null,
            label = { Text("Staff Email *") },
            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            shape = AvibreedFieldShape,
            colors = avibreedFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("join_staff_email_input")
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Staff Password *") },
            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password"
                    )
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            shape = AvibreedFieldShape,
            colors = avibreedFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("join_staff_password_input")
        )

        if (joining) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Text("Verifying staff credentials...", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
