package com.example.ui.more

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.BreedingAnalytics
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.AvibreedTopBar
import com.example.ui.dashboard.AccentSectionHeader
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.monetization.AdMobBannerCard
import com.example.ui.monetization.ProSubscriptionSummaryCard
import com.example.ui.theme.LocalAviBreedColors
import com.example.viewmodel.AviaryWorkspaceData

@Composable
fun MoreHubScreen(
    data: AviaryWorkspaceData,
    onOpenNotifications: () -> Unit,
    onOpenShowcase: () -> Unit,
    onOpenAnimals: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenCages: () -> Unit,
    onOpenInventory: () -> Unit,
    onOpenHealth: () -> Unit,
    onOpenCustomers: () -> Unit,
    onOpenFinance: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenSpecies: () -> Unit,
    onOpenTeam: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenReminders: () -> Unit = {},
    onOpenGenetics: () -> Unit = {},
    isProSubscribed: Boolean = false,
    planName: String = "AVIBREED PRO · 60-Day Free Trial",
    trialDaysRemaining: Int = 60,
    isTrialActive: Boolean = true,
    onOpenSubscription: () -> Unit = {},
    onSwitchAviary: (String) -> Unit = {},
    onUpdateAviary: (String, String, String, String, String, Boolean, String) -> Unit = { _, _, _, _, _, _, _ -> },
    onCreateAviary: (String, String, String, String, String, Boolean, String) -> Unit = { _, _, _, _, _, _, _ -> },
) {
    val s = LocalAppStrings.current
    val ext = LocalAviBreedColors.current
    var showEditAviaryDialog by remember { mutableStateOf(false) }
    var showSwitchAviaryDialog by remember { mutableStateOf(false) }

    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                AvibreedTopBar(
                    title = s.aviaryOperations,
                    subtitle = "${data.activeAviary?.name ?: "AVIBREED"} • ${data.currentMember?.role ?: "Owner"}"
                )
            }
        ) { innerPadding ->
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.widthIn(max = 820.dp).fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        val activeName = data.activeAviary?.name ?: "No Aviary Set Yet"
                        val currentUid = data.userProfile?.userId.orEmpty()
                        val roleLabel = when {
                            data.activeAviary == null -> "Setup"
                            data.activeAviary.ownerId == currentUid -> "Owner"
                            else -> data.currentMember?.role?.ifBlank { "Staff" } ?: "Staff"
                        }
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showEditAviaryDialog = true }
                                .testTag("hub_aviary_name_card")
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(ext.warningContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = ext.warning, modifier = Modifier.size(22.dp))
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = activeName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (data.activeAviary != null) {
                                                "$roleLabel · ${data.aviaries.size} aviaries available"
                                            } else {
                                                "Tap to set aviary name & get started"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = ext.secondarySurface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                            Text(
                                                text = if (data.activeAviary != null) "Rename" else "Set Name",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                                if (data.aviaries.size > 1 || data.activeAviary?.ownerId != currentUid) {
                                    OutlinedButton(
                                        onClick = { showSwitchAviaryDialog = true },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("hub_switch_aviary_button")
                                    ) {
                                        Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Switch Aviary (Owned / Staff)", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        ProSubscriptionSummaryCard(
                            isProSubscribed = isProSubscribed,
                            planName = planName,
                            trialDaysRemaining = trialDaysRemaining,
                            isTrialActive = isTrialActive,
                            onClick = onOpenSubscription
                        )
                    }

                    if (!isProSubscribed) {
                        item {
                            AdMobBannerCard(
                                isProSubscribed = isProSubscribed,
                                onUpgradeClick = onOpenSubscription
                            )
                        }
                    }

                    item { AccentSectionHeader(s.communityAndAlerts) }
                    item {
                        val unread = data.notifications.count { !it.read }
                        val pendingTransfers = data.incomingTransfers.count { it.status == "Pending" }
                        HubMenuItem(
                            title = s.notificationsAndTransfers,
                            subtitle = "$unread unread • $pendingTransfers incoming bird transfers • Smart daily alerts",
                            icon = Icons.Rounded.NotificationsActive,
                            testTag = "hub_notifications_btn",
                            onClick = onOpenNotifications
                        )
                    }
                    item {
                        val vis = data.myShowcase?.visibility ?: "Off"
                        val itemCount = data.myShowcase?.items?.size ?: 0
                        HubMenuItem(
                            title = s.showcaseSharing,
                            subtitle = "Visibility: $vis • $itemCount featured birds • Browse & Share",
                            icon = Icons.Rounded.Public,
                            testTag = "hub_showcase_btn",
                            onClick = onOpenShowcase
                        )
                    }

                    item { AccentSectionHeader(s.tasksHousingHealth) }
                    item {
                        HubMenuItem(
                            title = "Birds Genetics Calculator",
                            subtitle = "Predict chick mutations & Punnett Square for all species",
                            icon = Icons.Rounded.AutoAwesome,
                            testTag = "hub_genetics_btn",
                            onClick = onOpenGenetics
                        )
                    }
                    item {
                        HubMenuItem(
                            title = "Reminders & Smart Alerts",
                            subtitle = "${data.alarms.count { it.enabled }} active reminders • Frequent, Daily & Smart alerts",
                            icon = Icons.Rounded.Alarm,
                            testTag = "hub_reminders_btn",
                            onClick = onOpenReminders
                        )
                    }
                    item {
                        HubMenuItem(
                            title = s.calendarTasksAlerts,
                            subtitle = "${data.metrics.todaysTasksCount} due today • ${data.notifications.count { !it.read }} unread alerts",
                            icon = Icons.Rounded.CalendarMonth,
                            testTag = "hub_calendar_btn",
                            onClick = onOpenCalendar
                        )
                    }
                    item {
                        HubMenuItem(
                            title = s.cagesHousing,
                            subtitle = "${data.cages.size} cages • ${data.metrics.overcrowdedCages.size} overcrowded",
                            icon = Icons.Rounded.GridView,
                            testTag = "hub_cages_btn",
                            onClick = onOpenCages
                        )
                    }
                    item {
                        HubMenuItem(
                            title = s.feedInventory,
                            subtitle = "${data.inventory.size} items • ${data.metrics.lowStockItems.size} low stock • ${data.suppliers.size} suppliers",
                            icon = Icons.Rounded.Inventory2,
                            testTag = "hub_inventory_btn",
                            onClick = onOpenInventory
                        )
                    }
                    item {
                        HubMenuItem(
                            title = s.healthQuarantine,
                            subtitle = "${data.healthRecords.size} records • ${data.metrics.quarantinedCount} quarantined",
                            icon = Icons.Rounded.MedicalServices,
                            testTag = "hub_health_btn",
                            onClick = onOpenHealth
                        )
                    }

                    item { AccentSectionHeader(s.salesFinanceReports) }
                    item {
                        HubMenuItem(
                            title = s.customersInvoices,
                            subtitle = "${data.customers.size} customers • ${data.sales.size} sales completed",
                            icon = Icons.Rounded.Storefront,
                            testTag = "hub_customers_btn",
                            onClick = onOpenCustomers
                        )
                    }
                    item {
                        HubMenuItem(
                            title = s.financialLedger,
                            subtitle = "${s.finance}: ${BreedingAnalytics.formatCurrency(data.metrics.netProfit, data.currencyCode)}",
                            icon = Icons.Rounded.AccountBalanceWallet,
                            testTag = "hub_finance_btn",
                            onClick = onOpenFinance
                        )
                    }
                    item {
                        HubMenuItem(
                            title = s.exportableReports,
                            subtitle = "Date-filtered & consolidated aviary reports",
                            icon = Icons.Rounded.Assessment,
                            testTag = "hub_reports_btn",
                            onClick = onOpenReports
                        )
                    }

                    item { AccentSectionHeader(s.catalogTeamProfile) }
                    item {
                        HubMenuItem(
                            title = s.speciesCatalog,
                            subtitle = "${data.species.size} bird species (incl. Jumbo Finch)",
                            icon = Icons.Rounded.Category,
                            testTag = "hub_species_btn",
                            onClick = onOpenSpecies
                        )
                    }
                    item {
                        HubMenuItem(
                            title = s.teamMultiAviary,
                            subtitle = "${data.aviaries.size} aviaries • ${data.members.size} team members",
                            icon = Icons.Rounded.Group,
                            testTag = "hub_team_btn",
                            onClick = onOpenTeam
                        )
                    }
                    item {
                        val activeAlarms = data.alarms.count { it.enabled }
                        HubMenuItem(
                            title = s.profileAlarmsSettings,
                            subtitle = "${data.currencyCode} • $activeAlarms alarms • ${data.userProfile?.themeMode ?: "White"} theme",
                            icon = Icons.Rounded.Settings,
                            testTag = "hub_settings_btn",
                            onClick = onOpenSettings
                        )
                    }
                }
            }
        }

        if (showEditAviaryDialog) {
            var nameInput by remember { mutableStateOf(data.activeAviary?.name ?: "") }
            AlertDialog(
                onDismissRequest = { showEditAviaryDialog = false },
                title = { Text(if (data.activeAviary != null) "Change Aviary Name" else "Set Aviary Name") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Enter the name for your aviary:")
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("Aviary Name") },
                            placeholder = { Text("e.g. Royal Aviary") },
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
                                val active = data.activeAviary
                                if (active != null) {
                                    onUpdateAviary(nameInput.trim(), active.address, active.contactPhone, active.contactEmail, active.currencyCode, active.useMetricUnits, active.logoPath)
                                } else {
                                    onCreateAviary(nameInput.trim(), "", "", "", "USD", true, "")
                                }
                                showEditAviaryDialog = false
                            }
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditAviaryDialog = false }) { Text("Cancel") }
                }
            )
        }

        if (showSwitchAviaryDialog) {
            val currentUid = data.userProfile?.userId.orEmpty()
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
                                            text = "$roleLabel${if (av.aviaryCode.isNotBlank()) " · Code: ${av.aviaryCode}" else ""}",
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
                        onOpenTeam()
                    }) {
                        Text("Join / Manage Team")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSwitchAviaryDialog = false }) { Text("Close") }
                }
            )
        }
    }
}

@Composable
private fun HubMenuItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
) {
    val ext = LocalAviBreedColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, ext.divider),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ext.secondarySurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
