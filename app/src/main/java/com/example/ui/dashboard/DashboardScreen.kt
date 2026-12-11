package com.example.ui.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.UserProfile
import com.example.domain.BreedingAnalytics
import androidx.compose.ui.graphics.Color
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.ChartPalette
import com.example.ui.components.ChartSlice
import com.example.ui.components.InteractiveBarChartCard
import com.example.ui.components.InteractiveDonutChartCard
import com.example.ui.components.InteractiveDualBarChartCard
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.PillTone
import com.example.ui.components.SearchFilterBar
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.monetization.AdMobBannerCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.LocalAviBreedColors
import com.example.ui.theme.TerracottaAlert
import com.example.viewmodel.AviaryWorkspaceData
import java.util.Calendar

@Composable
fun DashboardScreen(
    data: AviaryWorkspaceData,
    onSwitchAviary: (String) -> Unit,
    onSelectThemeMode: (String) -> Unit,
    onUpdateWidgets: (List<String>) -> Unit,
    onOpenBirds: () -> Unit,
    onOpenBirdDetail: (String) -> Unit,
    onOpenBreeding: () -> Unit,
    onOpenPairs: () -> Unit = onOpenBreeding,
    onQuickAddBird: () -> Unit = onOpenBirds,
    onQuickAddPair: () -> Unit = onOpenPairs,
    onOpenCalendar: () -> Unit,
    onOpenNotifications: () -> Unit = onOpenCalendar,
    onOpenProfile: () -> Unit = {},
    onOpenShowcase: () -> Unit = {},
    onOpenAnimals: () -> Unit = {},
    onOpenSpecies: () -> Unit,
    onOpenFinance: () -> Unit,
    onOpenHealth: () -> Unit,
    onOpenCages: () -> Unit,
    onOpenInventory: () -> Unit,
    onOpenCustomers: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenTeam: () -> Unit = {},
    onOpenReminders: () -> Unit = onOpenCalendar,
    onOpenGenetics: () -> Unit = {},
    onOpenSmartMate: () -> Unit = {},
    onOpenAiPhotoCheck: () -> Unit = {},
    onOpenQrScanner: () -> Unit = {},
    isProSubscribed: Boolean = false,
    onOpenSubscription: () -> Unit = {},
    onCreateAviary: (String, String, String, String, String, Boolean, String) -> Unit = { _, _, _, _, _, _, _ -> },
) {
    val s = LocalAppStrings.current
    val metrics = data.metrics
    val currency = data.currencyCode
    var showGlobalSearch by remember { mutableStateOf(false) }
    var showAviaryPicker by remember { mutableStateOf(false) }
    var showWidgetCustomizer by remember { mutableStateOf(false) }
    var showConsolidated by remember { mutableStateOf(false) }

    val ext = LocalAviBreedColors.current
    val rawWidgets = data.userProfile?.dashboardWidgets ?: UserProfile.DEFAULT_WIDGETS
    val enabledWidgets = remember(rawWidgets) {
        if (rawWidgets == UserProfile.LEGACY_DEFAULT_WIDGETS) UserProfile.DEFAULT_WIDGETS else rawWidgets
    }
    val currentThemeMode = data.userProfile?.themeMode ?: "White"

    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                DashboardGreetingHeader(
                    displayName = data.userProfile?.displayName ?: "Aviary Keeper",
                    photoUrl = data.userProfile?.photoUrl.orEmpty(),
                    themeMode = currentThemeMode,
                    unreadAlertsCount = data.notifications.count { !it.read },
                    onSelectThemeMode = onSelectThemeMode,
                    onOpenProfile = onOpenProfile,
                    onOpenCalendarAlerts = onOpenNotifications
                )
            }

            if (data.activeAviary == null) {
                item {
                    var showCreateDialog by remember { mutableStateOf(false) }
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showCreateDialog = true }
                            .testTag("dashboard_set_aviary_name_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Home, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Welcome to AVIBREED!",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "No aviary initialized yet. Tap here to set your aviary name and start tracking your flock.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { showCreateDialog = true },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Set Name", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (showCreateDialog) {
                        var nameInput by remember { mutableStateOf("") }
                        AlertDialog(
                            onDismissRequest = { showCreateDialog = false },
                            title = { Text("Set Aviary Name") },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Enter your aviary name to get started:")
                                    OutlinedTextField(
                                        value = nameInput,
                                        onValueChange = { nameInput = it },
                                        label = { Text("Aviary Name") },
                                        placeholder = { Text("e.g. My Aviary") },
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
                                            onCreateAviary(nameInput.trim(), "", "", "", "USD", true, "")
                                            showCreateDialog = false
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Save", fontWeight = FontWeight.Bold)
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel", fontWeight = FontWeight.Bold) }
                            }
                        )
                    }
                }
            }

            item {
                Box {
                    HeroFinanceFlockCard(
                        data = data,
                        onOpenFinance = onOpenFinance,
                        onOpenBirds = onOpenBirds,
                        onOpenBreeding = onOpenPairs,
                        onOpenSales = onOpenCustomers,
                        onAviaryPillClick = { showAviaryPicker = true }
                    )
                    DropdownMenu(expanded = showAviaryPicker, onDismissRequest = { showAviaryPicker = false }) {
                        val currentUid = data.userProfile?.userId.orEmpty()
                        data.aviaries.forEach { av ->
                            val isActive = av.id == data.activeAviary?.id
                            val roleLabel = if (av.ownerId == currentUid) "Owner" else "Staff"
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = if (isActive) "✓ ${av.name}" else av.name,
                                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                                        )
                                        Text(
                                            text = "$roleLabel${if (av.aviaryCode.isNotBlank()) " · Code: ${av.aviaryCode}" else ""}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                onClick = {
                                    onSwitchAviary(av.id)
                                    showAviaryPicker = false
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Manage / Join Aviary as Staff...",
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            },
                            onClick = {
                                showAviaryPicker = false
                                onOpenTeam()
                            }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, ext.divider),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clickable { showGlobalSearch = true }
                            .testTag("global_search_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Search,
                                contentDescription = "Global Search",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                s.searchPlaceholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ext.secondarySurface,
                        border = BorderStroke(0.8.dp, ext.divider),
                        modifier = Modifier
                            .size(52.dp)
                            .clickable { showWidgetCustomizer = true }
                            .testTag("customize_widgets_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.DashboardCustomize,
                                contentDescription = "Customize Dashboard",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            if (data.canManageBirds || data.canManageBreeding) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (data.canManageBirds) {
                            Button(
                                onClick = onQuickAddBird,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("dashboard_quick_add_bird")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Add Bird", fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                        if (data.canManageBreeding) {
                            Button(
                                onClick = onQuickAddPair,
                                shape = RoundedCornerShape(16.dp),
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("dashboard_quick_add_pair")
                            ) {
                                Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Add Pair", fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }
            }

            if (data.aviaries.size > 1) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Consolidated Multi-Aviary View", style = MaterialTheme.typography.titleSmall)
                                Text("Combined totals across ${data.consolidated.aviaryCount} aviaries", style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(
                                checked = showConsolidated,
                                onCheckedChange = { showConsolidated = it },
                                modifier = Modifier.testTag("consolidated_toggle")
                            )
                        }
                    }
                }
            }

            item {
                AnimatedVisibility(
                    visible = showConsolidated,
                    enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)) + fadeIn(tween(220)),
                    exit = shrinkVertically(tween(180)) + fadeOut(tween(150))
                ) {
                    ConsolidatedSummaryCard(data)
                }
            }

            item {
                AccentSectionHeader(s.yourAviary)
            }

            item {
                BentoAviaryGrid(
                    onOpenBreeding = onOpenBreeding,
                    onOpenBirds = onOpenBirds,
                    onOpenSales = onOpenCustomers,
                    onOpenFinance = onOpenFinance
                )
            }

            item {
                DashboardOperationsGrid(
                    data = data,
                    onOpenShowcase = onOpenShowcase,
                    onOpenInventory = onOpenInventory,
                    onOpenHealth = onOpenHealth,
                    onOpenReports = onOpenReports,
                    onOpenGenetics = onOpenGenetics,
                    onOpenSmartMate = onOpenSmartMate,
                    onOpenAiPhotoCheck = onOpenAiPhotoCheck,
                    onOpenQrScanner = onOpenQrScanner
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = false,
                        onClick = onOpenSmartMate,
                        leadingIcon = { Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary) },
                        label = { Text("Smart Mate", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("quick_smart_mate_btn")
                    )
                    FilterChip(
                        selected = false,
                        onClick = onOpenAiPhotoCheck,
                        leadingIcon = { Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary) },
                        label = { Text("AI Photo Check", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("quick_ai_photo_btn")
                    )
                    FilterChip(
                        selected = false,
                        onClick = onOpenQrScanner,
                        leadingIcon = { Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary) },
                        label = { Text("QR Scan", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("quick_qr_scan_btn")
                    )
                    FilterChip(
                        selected = false,
                        onClick = onOpenGenetics,
                        leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary) },
                        label = { Text("Genetics Calculator", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("quick_genetics_btn")
                    )
                    FilterChip(
                        selected = false,
                        onClick = onOpenReminders,
                        leadingIcon = { Icon(Icons.Rounded.Alarm, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Reminders (${data.alarms.count { it.enabled }})", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("quick_reminders_btn")
                    )
                    FilterChip(selected = false, onClick = onOpenNotifications, label = { Text("Smart Alerts", fontWeight = FontWeight.Bold) }, modifier = Modifier.testTag("quick_notifications_btn"))
                    FilterChip(selected = false, onClick = onOpenSpecies, label = { Text("${s.speciesCatalog.substringBefore(" ")} (${data.species.size})", fontWeight = FontWeight.Bold) }, modifier = Modifier.testTag("quick_species_btn"))
                    FilterChip(selected = false, onClick = onOpenCages, label = { Text("${s.cagesHousing.substringBefore(" ")} (${data.cages.size})", fontWeight = FontWeight.Bold) })
                    FilterChip(selected = false, onClick = onOpenCalendar, label = { Text("Calendar (${metrics.todaysTasksCount})", fontWeight = FontWeight.Bold) }, modifier = Modifier.testTag("quick_calendar_btn"))
                }
            }

            if (!isProSubscribed) {
                item {
                    AdMobBannerCard(
                        isProSubscribed = isProSubscribed,
                        onUpgradeClick = onOpenSubscription
                    )
                }
            }

            if ("INSIGHTS_RINGS" in enabledWidgets) {
                item {
                    AccentSectionHeader("Insights", "Reports >", onOpenReports)
                }

                item {
                    InsightsRingsCard(data = data, onOpenBreeding = onOpenBreeding, onOpenFinance = onOpenFinance)
                }
            }

            if ("KPI_OVERVIEW" in enabledWidgets) {
                item {
                    val currentYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
                    AccentSectionHeader("Breeding insights", "Season · $currentYear >", onOpenBreeding)
                    AviaryStatisticsCard(
                        data = data,
                        onOpenBirds = onOpenBirds,
                        onOpenBreeding = onOpenBreeding,
                        onOpenPairs = onOpenPairs,
                        onOpenClutches = onOpenBreeding
                    )
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiMetricCard(
                                label = "Monthly Income",
                                value = BreedingAnalytics.formatCurrency(metrics.monthlyIncome, currency),
                                subtitle = "Exp: ${BreedingAnalytics.formatCurrency(metrics.monthlyExpenses, currency)}",
                                icon = Icons.Rounded.AccountBalanceWallet,
                                accentColor = ext.accent,
                                onClick = onOpenFinance,
                                modifier = Modifier.weight(1f)
                            )
                            KpiMetricCard(
                                label = "Adults & Juveniles",
                                value = "${metrics.adultBirds} / ${metrics.juvenileBirds}",
                                subtitle = "${metrics.totalChicks} nursery chicks",
                                icon = Icons.Rounded.ChildCare,
                                accentColor = MaterialTheme.colorScheme.primary,
                                onClick = onOpenBirds,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiMetricCard(
                                label = "Available for Sale",
                                value = metrics.availableForSale.toString(),
                                subtitle = "${metrics.reservedBirds} reserved",
                                icon = Icons.Rounded.Storefront,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                onClick = onOpenCustomers,
                                modifier = Modifier.weight(1f)
                            )
                            KpiMetricCard(
                                label = "Needs Attention",
                                value = metrics.birdsRequiringAttention.toString(),
                                subtitle = "${metrics.quarantinedCount} quarantined • ${metrics.lowStockItems.size} low feed",
                                icon = Icons.Rounded.Warning,
                                accentColor = if (metrics.birdsRequiringAttention > 0) ext.alert else ext.success,
                                onClick = onOpenHealth,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if ("ATTENTION_ALERTS" in enabledWidgets &&
                (metrics.overcrowdedCages.isNotEmpty() || metrics.lowStockItems.isNotEmpty() || metrics.birdsRequiringAttention > 0)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = ext.alertContainer.copy(alpha = 0.72f)),
                        border = BorderStroke(0.8.dp, ext.alert.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (metrics.birdsRequiringAttention > 0) {
                                Row(Modifier.fillMaxWidth().clickable { onOpenHealth() }, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${metrics.birdsRequiringAttention} bird(s) under health observation or quarantine", style = MaterialTheme.typography.bodyMedium)
                                    StatusPill("Health", PillTone.ALERT)
                                }
                            }
                            if (metrics.overcrowdedCages.isNotEmpty()) {
                                Row(Modifier.fillMaxWidth().clickable { onOpenCages() }, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${metrics.overcrowdedCages.size} cage(s) over capacity", style = MaterialTheme.typography.bodyMedium)
                                    StatusPill("Cages", PillTone.WARNING)
                                }
                            }
                            if (metrics.lowStockItems.isNotEmpty()) {
                                Row(Modifier.fillMaxWidth().clickable { onOpenInventory() }, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${metrics.lowStockItems.size} feed/supply item(s) low stock", style = MaterialTheme.typography.bodyMedium)
                                    StatusPill("Stock", PillTone.WARNING)
                                }
                            }
                        }
                    }
                }
            }

            if ("UPCOMING_HATCHES" in enabledWidgets) {
                item {
                    TodayTasksPreviewCard(data = data, onOpenCalendar = onOpenCalendar)
                }
                item {
                    ThisWeekPreviewCard(data = data, onOpenCalendar = onOpenCalendar)
                }
            }

            if ("CHARTS_BREEDING" in enabledWidgets) {
                item {
                    AccentSectionHeader("Egg pipeline", "${metrics.totalEggs} eggs", onOpenBreeding)
                    EggPipelineCard(data = data)
                }
            }

            if ("TOP_PAIRS" in enabledWidgets) {
                item {
                    TopPairsAndFlockMixCards(data = data, onOpenBreeding = onOpenBreeding, onOpenBirds = onOpenBirds)
                }
            }

            if ("CHARTS_POPULATION" in enabledWidgets) {
                item {
                    AccentSectionHeader("Population analytics")
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        InteractiveBarChartCard(
                            title = "Species-wise Bird Population",
                            subtitle = "Tap any bar to inspect count",
                            items = metrics.speciesPopulation.entries.mapIndexed { idx, (sp, cnt) ->
                                ChartSlice(sp, cnt.toFloat(), ChartPalette[idx % ChartPalette.size])
                            }
                        )
                        InteractiveDonutChartCard(
                            title = "Egg Fertility & Chick Survival",
                            subtitle = "Fertility ${"%.1f".format(metrics.fertilityRatePct)}% • Survival ${"%.1f".format(metrics.chickSurvivalRatePct)}%",
                            slices = listOf(
                                ChartSlice("Hatched", metrics.hatchedEggs.toFloat(), ext.success),
                                ChartSlice("Fertile / Incub.", (metrics.incubatingEggs + metrics.activeFertileEggs).toFloat(), MaterialTheme.colorScheme.secondary),
                                ChartSlice("Infertile", metrics.infertileEggs.toFloat(), MaterialTheme.colorScheme.primary),
                                ChartSlice("Dead in shell", metrics.deadInShellEggs.toFloat(), AmberGold),
                                ChartSlice("Broken / Failed", metrics.brokenEggs.toFloat(), ext.alert)
                            )
                        )
                    }
                }
            }

            if ("CHARTS_FINANCE" in enabledWidgets) {
                item {
                    AccentSectionHeader("Sales & financial charts", "Finance >", onOpenFinance)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        InteractiveDualBarChartCard(
                            title = "Income vs Expenses",
                            subtitle = "Last 6 months financial performance ($currency)",
                            labels = metrics.monthlySeries.map { it.label },
                            seriesAName = "Income",
                            seriesA = metrics.monthlySeries.map { it.income.toFloat() },
                            seriesAColor = ext.success,
                            seriesBName = "Expenses",
                            seriesB = metrics.monthlySeries.map { it.expenses.toFloat() },
                            seriesBColor = MaterialTheme.colorScheme.primary,
                            valueFormatter = { BreedingAnalytics.formatCurrency(it.toDouble(), currency) }
                        )
                        InteractiveBarChartCard(
                            title = "Monthly Bird Sales",
                            subtitle = "Completed sales per month",
                            items = metrics.monthlySeries.mapIndexed { idx, m ->
                                ChartSlice(m.label, m.salesCount.toFloat(), ChartPalette[idx % ChartPalette.size])
                            }
                        )
                        InteractiveBarChartCard(
                            title = "Species-wise Revenue Distribution",
                            subtitle = "Sales revenue by species ($currency)",
                            items = metrics.speciesRevenue.entries.mapIndexed { idx, (sp, rev) ->
                                ChartSlice(sp, rev.toFloat(), ChartPalette[idx % ChartPalette.size])
                            },
                            valueFormatter = { BreedingAnalytics.formatCurrency(it.toDouble(), currency) }
                        )
                    }
                }
            }
        }
    }
    }

    if (showGlobalSearch) {
        GlobalSearchDialog(
            data = data,
            onDismiss = { showGlobalSearch = false },
            onSelectBird = { id -> showGlobalSearch = false; onOpenBirdDetail(id) },
            onOpenBreeding = { showGlobalSearch = false; onOpenBreeding() },
            onOpenCustomers = { showGlobalSearch = false; onOpenCustomers() },
            onOpenCages = { showGlobalSearch = false; onOpenCages() }
        )
    }

    if (showWidgetCustomizer) {
        val allWidgetOptions = listOf(
            "INSIGHTS_RINGS" to "Insights & Progress Rings",
            "KPI_OVERVIEW" to "Aviary Statistics & KPIs",
            "ATTENTION_ALERTS" to "Attention & Stock Alerts",
            "UPCOMING_HATCHES" to "Today's Tasks & This Week",
            "CHARTS_BREEDING" to "Egg Pipeline & Incubators",
            "TOP_PAIRS" to "Top Pairs & Flock Mix",
            "CHARTS_POPULATION" to "Population & Fertility Charts",
            "CHARTS_FINANCE" to "Sales & Finance Charts"
        )
        var selected by remember(showWidgetCustomizer, enabledWidgets) { mutableStateOf(enabledWidgets.toSet()) }
        AlertDialog(
            onDismissRequest = { showWidgetCustomizer = false },
            title = { Text("Customize Dashboard Widgets") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = { selected = allWidgetOptions.map { it.first }.toSet() }) {
                            Text("Select All", fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = { selected = UserProfile.DEFAULT_WIDGETS.toSet() }) {
                            Text("Reset Default", fontWeight = FontWeight.Bold)
                        }
                    }
                    allWidgetOptions.forEach { (key, label) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selected = if (key in selected) selected - key else selected + key }
                                .padding(vertical = 4.dp)
                        ) {
                            Checkbox(
                                checked = key in selected,
                                onCheckedChange = { checked -> selected = if (checked) selected + key else selected - key }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateWidgets(allWidgetOptions.map { it.first }.filter { it in selected })
                        showWidgetCustomizer = false
                    },
                    modifier = Modifier.testTag("apply_widgets_button")
                ) { Text("Apply", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showWidgetCustomizer = false }) { Text("Cancel", fontWeight = FontWeight.Bold) }
            }
        )
    }
}

@Composable
private fun ConsolidatedSummaryCard(data: AviaryWorkspaceData) {
    val c = data.consolidated
    val ext = LocalAviBreedColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, ext.divider),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("All Aviaries Consolidated (${c.aviaryCount})", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(
                "${c.totalBirds} Birds • ${c.totalPairs} Active Pairs • ${c.totalEggs} Eggs • ${c.totalChicks} Chicks",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            c.perAviaryRows.forEach { row ->
                Surface(color = ext.secondarySurface, shape = RoundedCornerShape(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(row.aviaryName, style = MaterialTheme.typography.titleSmall)
                            Text("${row.birdCount} birds • ${row.activePairs} pairs", style = MaterialTheme.typography.bodySmall)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("+${BreedingAnalytics.formatCurrency(row.totalIncome, row.currencyCode)}", color = ext.success, style = MaterialTheme.typography.labelMedium)
                            Text("-${BreedingAnalytics.formatCurrency(row.totalExpenses, row.currencyCode)}", color = ext.alert, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlobalSearchDialog(
    data: AviaryWorkspaceData,
    onDismiss: () -> Unit,
    onSelectBird: (String) -> Unit,
    onOpenBreeding: () -> Unit,
    onOpenCustomers: () -> Unit,
    onOpenCages: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Global Aviary Search") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SearchFilterBar(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = "Search ring, bird, pair, cage, buyer, invoice..."
                )
                if (q.isNotBlank()) {
                    val birdHits = data.birds.filter {
                        it.displayTitle().lowercase().contains(q) ||
                            it.speciesName.lowercase().contains(q) ||
                            it.mutation.lowercase().contains(q) ||
                            it.birdCode.lowercase().contains(q)
                    }.take(5)
                    val pairHits = data.pairs.filter {
                        it.pairCode.lowercase().contains(q) || it.speciesName.lowercase().contains(q)
                    }.take(3)
                    val cageHits = data.cages.filter {
                        it.cageNumber.lowercase().contains(q) || it.sectionName.lowercase().contains(q)
                    }.take(3)
                    val customerHits = data.customers.filter {
                        it.name.lowercase().contains(q) || it.phone.lowercase().contains(q)
                    }.take(3)
                    val saleHits = data.sales.filter {
                        it.invoiceNumber.lowercase().contains(q) || it.customerName.lowercase().contains(q)
                    }.take(3)

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        birdHits.forEach { b ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth().clickable { onSelectBird(b.id) }
                            ) {
                                Text("Bird: ${b.displayTitle()} (${b.speciesName})", modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        pairHits.forEach { p ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth().clickable { onOpenBreeding() }
                            ) {
                                Text("Pair: ${p.pairCode} (${p.status})", modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        cageHits.forEach { c ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth().clickable { onOpenCages() }
                            ) {
                                Text("Cage: ${c.cageNumber} • ${c.sectionName}", modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        customerHits.forEach { cu ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth().clickable { onOpenCustomers() }
                            ) {
                                Text("Customer: ${cu.name} • ${cu.phone}", modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        saleHits.forEach { s ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth().clickable { onOpenCustomers() }
                            ) {
                                Text("Invoice: ${s.invoiceNumber} (${s.customerName})", modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (birdHits.isEmpty() && pairHits.isEmpty() && cageHits.isEmpty() && customerHits.isEmpty() && saleHits.isEmpty()) {
                            Text("No matching records found.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    Text("Type any ring number, bird name, pair code, cage, customer, or invoice.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
