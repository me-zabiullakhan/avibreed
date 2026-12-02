package com.example.ui.more

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.BreedingAnalytics
import com.example.ui.components.AvibreedTopBar
import com.example.ui.components.SectionHeader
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
) {
    Scaffold(
        topBar = {
            AvibreedTopBar(
                title = "Aviary Operations",
                subtitle = "${data.activeAviary?.name ?: "AVIBREED"} • Role: ${data.currentMember?.role ?: "Owner"}"
            )
        }
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 820.dp).fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { SectionHeader("Community & Notifications") }
                item {
                    val unread = data.notifications.count { !it.read }
                    val pendingTransfers = data.incomingTransfers.count { it.status == "Pending" }
                    HubMenuItem(
                        title = "Notifications & Transfers",
                        subtitle = "$unread unread • $pendingTransfers incoming bird transfers • AI checklist",
                        icon = Icons.Rounded.NotificationsActive,
                        testTag = "hub_notifications_btn",
                        onClick = onOpenNotifications
                    )
                }
                item {
                    val vis = data.myShowcase?.visibility ?: "Off"
                    val itemCount = data.myShowcase?.items?.size ?: 0
                    HubMenuItem(
                        title = "Aviary Showcase Sharing",
                        subtitle = "Visibility: $vis • $itemCount featured birds • Browse & Share",
                        icon = Icons.Rounded.Public,
                        testTag = "hub_showcase_btn",
                        onClick = onOpenShowcase
                    )
                }

                item { SectionHeader("Tasks, Housing & Health") }
                item {
                    HubMenuItem(
                        title = "Calendar, Tasks & Alerts",
                        subtitle = "${data.metrics.todaysTasksCount} due today • ${data.notifications.count { !it.read }} unread alerts",
                        icon = Icons.Rounded.CalendarMonth,
                        testTag = "hub_calendar_btn",
                        onClick = onOpenCalendar
                    )
                }
                item {
                    HubMenuItem(
                        title = "Cages & Aviary Housing",
                        subtitle = "${data.cages.size} cages • ${data.metrics.overcrowdedCages.size} overcrowded",
                        icon = Icons.Rounded.GridView,
                        testTag = "hub_cages_btn",
                        onClick = onOpenCages
                    )
                }
                item {
                    HubMenuItem(
                        title = "Feed, Inventory & Suppliers",
                        subtitle = "${data.inventory.size} items • ${data.metrics.lowStockItems.size} low stock • ${data.suppliers.size} suppliers",
                        icon = Icons.Rounded.Inventory2,
                        testTag = "hub_inventory_btn",
                        onClick = onOpenInventory
                    )
                }
                item {
                    HubMenuItem(
                        title = "Health, Quarantine & Mortality",
                        subtitle = "${data.healthRecords.size} records • ${data.metrics.quarantinedCount} quarantined",
                        icon = Icons.Rounded.MedicalServices,
                        testTag = "hub_health_btn",
                        onClick = onOpenHealth
                    )
                }

                item { SectionHeader("Sales, Finance & Reports") }
                item {
                    HubMenuItem(
                        title = "Customers & Sales Invoices",
                        subtitle = "${data.customers.size} customers • ${data.sales.size} sales completed",
                        icon = Icons.Rounded.Storefront,
                        testTag = "hub_customers_btn",
                        onClick = onOpenCustomers
                    )
                }
                item {
                    HubMenuItem(
                        title = "Financial Analytics & Ledger",
                        subtitle = "Net Profit: ${BreedingAnalytics.formatCurrency(data.metrics.netProfit, data.currencyCode)}",
                        icon = Icons.Rounded.AccountBalanceWallet,
                        testTag = "hub_finance_btn",
                        onClick = onOpenFinance
                    )
                }
                item {
                    HubMenuItem(
                        title = "14 Exportable Reports (PDF/CSV/Excel)",
                        subtitle = "Date-filtered & consolidated aviary reports",
                        icon = Icons.Rounded.Assessment,
                        testTag = "hub_reports_btn",
                        onClick = onOpenReports
                    )
                }

                item { SectionHeader("Catalog, Team & Profile") }
                item {
                    HubMenuItem(
                        title = "Bird Species & Mutations Catalog",
                        subtitle = "${data.species.size} bird species (incl. Jumbo Finch)",
                        icon = Icons.Rounded.Category,
                        testTag = "hub_species_btn",
                        onClick = onOpenSpecies
                    )
                }
                item {
                    HubMenuItem(
                        title = "Team, Multi-Aviary & Activity Logs",
                        subtitle = "${data.aviaries.size} aviaries • ${data.members.size} team members",
                        icon = Icons.Rounded.Group,
                        testTag = "hub_team_btn",
                        onClick = onOpenTeam
                    )
                }
                item {
                    val activeAlarms = data.alarms.count { it.enabled }
                    HubMenuItem(
                        title = "Profile, Custom Alarms & Settings",
                        subtitle = "${data.currencyCode} • $activeAlarms alarms • ${data.userProfile?.themeMode ?: "White"} theme",
                        icon = Icons.Rounded.Settings,
                        testTag = "hub_settings_btn",
                        onClick = onOpenSettings
                    )
                }
            }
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
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
