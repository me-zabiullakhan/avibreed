package com.example.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.StaffInvite
import com.example.ui.components.JoinAviaryAsStaffDialog
import com.example.ui.theme.HeroIndigoStart
import com.example.ui.theme.HeroPlumEnd
import com.example.ui.theme.LocalResolvedVisualTheme
import com.example.ui.theme.ResolvedVisualTheme
import com.example.ui.theme.TileBlueStart
import com.example.ui.theme.TileEmeraldStart

@Composable
fun ModeSelectionScreen(
    userName: String,
    isSavingMode: Boolean = false,
    pendingStaffInvites: List<StaffInvite> = emptyList(),
    defaultEmail: String = "",
    onSelectMode: (String) -> Unit,
    onJoinAsStaff: (
        aviaryCode: String,
        email: String,
        password: String,
        preloadedInvite: StaffInvite?,
        onDone: (Result<StaffInvite>) -> Unit,
    ) -> Unit = { _, _, _, _, _ -> },
) {
    var chosenMode by remember { mutableStateOf("Simple") }
    var showJoinStaffDialog by remember { mutableStateOf(false) }
    var selectedInvite by remember { mutableStateOf<StaffInvite?>(null) }
    val isDark = LocalResolvedVisualTheme.current != ResolvedVisualTheme.WHITE

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(HeroIndigoStart, HeroPlumEnd)))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "WELCOME TO AVIBREED",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = "Choose your workspace mode${if (userName.isNotBlank()) ", $userName" else ""}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Pick the view that fits how you manage your aviary. You can switch anytime from Profile settings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.86f)
                    )
                }
            }

            ModeOptionCard(
                title = "Simplified Mode",
                badge = "Recommended for fast daily breeding",
                description = "Focused 3-tab layout with only Birds, Pairs (with Clutches & Eggs), and Chicks. Clean, distraction-free breeding management.",
                highlights = listOf(
                    Icons.Rounded.Pets to "Birds registry & pedigree",
                    Icons.Rounded.Favorite to "Breeding pairs, clutches & eggs",
                    Icons.Rounded.Eco to "Chicks nursery & weaning"
                ),
                accentColor = TileEmeraldStart,
                selected = chosenMode == "Simple",
                isDark = isDark,
                testTag = "mode_simple_card",
                onClick = { chosenMode = "Simple" }
            )

            ModeOptionCard(
                title = "Advanced Mode",
                badge = "Full Aviary OS",
                description = "Unlock the complete workspace: Dashboard insights, Finance ledger, Sales & Invoices, Cages, Feed Stock, Health, Reports & AI Checklists.",
                highlights = listOf(
                    Icons.Rounded.DashboardCustomize to "Dashboard, breeding insights & charts",
                    Icons.Rounded.AutoAwesome to "Sales, expenses, cages & health logs"
                ),
                accentColor = TileBlueStart,
                selected = chosenMode == "Advanced",
                isDark = isDark,
                testTag = "mode_advanced_card",
                onClick = { chosenMode = "Advanced" }
            )

            if (pendingStaffInvites.isNotEmpty()) {
                pendingStaffInvites.forEach { inv ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Staff Invite: ${inv.aviaryName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Role: ${inv.role} • Code: ${inv.aviaryCode}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(onClick = {
                                selectedInvite = inv
                                showJoinStaffDialog = true
                            }) {
                                Text("Join Now")
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = { onSelectMode(chosenMode) },
                enabled = !isSavingMode,
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(vertical = 15.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mode_continue_button")
            ) {
                if (isSavingMode) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Saving mode...",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = if (chosenMode == "Simple") "Start in Simplified Mode" else "Start in Advanced Mode",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    selectedInvite = pendingStaffInvites.firstOrNull()
                    showJoinStaffDialog = true
                },
                enabled = !isSavingMode,
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(vertical = 13.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mode_join_staff_button")
            ) {
                Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Staff Member? Join Owner's Aviary", fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showJoinStaffDialog) {
        JoinAviaryAsStaffDialog(
            defaultEmail = defaultEmail,
            preloadedInvite = selectedInvite,
            onDismiss = {
                showJoinStaffDialog = false
                selectedInvite = null
            },
            onJoin = onJoinAsStaff
        )
    }
}

@Composable
private fun ModeOptionCard(
    title: String,
    badge: String,
    description: String,
    highlights: List<Pair<ImageVector, String>>,
    accentColor: Color,
    selected: Boolean,
    isDark: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    val containerColor = when {
        selected && isDark -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        selected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.32f)
        else -> MaterialTheme.colorScheme.surface
    }
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(2.dp))
                    Surface(
                        color = accentColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) accentColor.copy(alpha = 0.95f) else accentColor,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
                Icon(
                    imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (selected) "$title selected" else "Select $title",
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(26.dp)
                )
            }

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                highlights.forEach { (icon, text) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(14.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = text,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
