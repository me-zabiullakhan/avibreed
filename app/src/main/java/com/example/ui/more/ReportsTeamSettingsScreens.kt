package com.example.ui.more

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Aviary
import com.example.domain.BreedingAnalytics
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.AvibreedTopBar
import com.example.ui.components.DatePickerField
import com.example.ui.components.DropdownSelector
import com.example.ui.components.FormDialog
import com.example.ui.components.PhotoPickerRow
import com.example.ui.components.PhotoThumbnail
import com.example.ui.components.PillTone
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.avibreedFieldColors
import com.example.util.ReportExporter
import com.example.viewmodel.AviaryWorkspaceData

private data class ReportPayload(
    val title: String,
    val headers: List<String>,
    val rows: List<List<String>>,
)

@Composable
fun ReportsScreen(
    data: AviaryWorkspaceData,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var startDate by remember { mutableStateOf("2025-01-01") }
    var endDate by remember { mutableStateOf(BreedingAnalytics.todayIso()) }
    var consolidatedMode by remember { mutableStateOf(false) }

    fun inRange(dateStr: String): Boolean {
        if (dateStr.isBlank()) return true
        val d = dateStr.take(10)
        return d >= startDate && d <= endDate
    }

    val reports = remember(data, startDate, endDate, consolidatedMode) {
        val m = data.metrics
        val cur = data.currencyCode
        if (consolidatedMode && data.consolidated.perAviaryRows.isNotEmpty()) {
            listOf(
                ReportPayload(
                    "Consolidated Multi-Aviary Report",
                    listOf("Aviary", "Currency", "Birds", "Active Pairs", "Income", "Expenses"),
                    data.consolidated.perAviaryRows.map {
                        listOf(it.aviaryName, it.currencyCode, it.birdCount.toString(), it.activePairs.toString(), it.totalIncome.toString(), it.totalExpenses.toString())
                    }
                )
            )
        } else {
            listOf(
                ReportPayload("1. Bird Inventory Report", listOf("Code", "Name", "Ring", "Species", "Gender", "Cage", "Status"),
                    data.birds.filter { inRange(it.purchaseDate.ifBlank { it.birthDate }) }.map { listOf(it.birdCode, it.name, it.ringNumber, it.speciesName, it.gender, it.cageLabel, it.availabilityStatus) }),
                ReportPayload("2. Breeding Pair Performance", listOf("Pair", "Species", "Status", "Clutches", "Eggs", "Hatched", "Chicks", "Score"),
                    m.pairRankings.map { listOf(it.pair.pairCode, it.pair.speciesName, it.pair.status, it.clutches.toString(), it.totalEggs.toString(), it.hatchedEggs.toString(), it.survivingChicks.toString(), it.productivityScore.toInt().toString()) }),
                ReportPayload("3. Egg Production & Fertility", listOf("Egg#", "Laid", "Weight", "Mode", "Candling", "Hatch Date", "Status"),
                    data.eggs.filter { inRange(it.layingDate) }.map { listOf(it.eggNumber, it.layingDate, it.weightGrams.toString(), it.incubationMode, it.candlingResult, it.expectedHatchDate, it.status) }),
                ReportPayload("4. Hatchery & Incubator Report", listOf("Incubator", "Capacity", "Target Temp", "Target RH%", "Hatch Rate%"),
                    data.incubators.map { listOf(it.name, it.capacity.toString(), it.targetTempC.toString(), it.targetHumidityPct.toString(), "%.1f".format(BreedingAnalytics.incubatorHatchRatePct(it.id, data.eggs))) }),
                ReportPayload("5. Chick Survival & Growth", listOf("Code", "Species", "Hatched", "Birth g", "Current g", "Status"),
                    data.chicks.filter { inRange(it.hatchDate) }.map { listOf(it.chickCode, it.speciesName, it.hatchDate, it.birthWeightGrams.toString(), it.currentWeightGrams.toString(), it.status) }),
                ReportPayload("6. Species Population Report", listOf("Species", "Birds", "Pairs", "Eggs", "Hatched", "Net Profit"),
                    m.speciesFinancials.map { listOf(it.speciesName, it.birdCount.toString(), it.pairCount.toString(), it.eggCount.toString(), it.hatchedCount.toString(), BreedingAnalytics.formatCurrency(it.netProfit, cur)) }),
                ReportPayload("7. Health & Treatment Report", listOf("Date", "Subject", "Diagnosis", "Vet", "Medication", "Status"),
                    data.healthRecords.filter { inRange(it.recordDate) }.map { listOf(it.recordDate, it.subjectLabel, it.diagnosis, it.vetName, it.medication, it.recoveryStatus) }),
                ReportPayload("8. Mortality Report", listOf("Cause / Reason", "Count"),
                    m.mortalityCauses.entries.map { listOf(it.key, it.value.toString()) }),
                ReportPayload("9. Sales & Customer Report", listOf("Invoice", "Date", "Customer", "Species", "Price", "Paid", "Status"),
                    data.sales.filter { inRange(it.saleDate) }.map { listOf(it.invoiceNumber, it.saleDate, it.customerName, it.speciesName, it.sellingPrice.toString(), it.amountPaid.toString(), it.paymentStatus) }),
                ReportPayload("10. Financial Income & Expense", listOf("Type", "Date", "Category", "Title", "Amount"),
                    (data.income.filter { inRange(it.date) }.map { listOf("Income", it.date, it.category, it.title, it.amount.toString()) } +
                        data.expenses.filter { inRange(it.date) }.map { listOf("Expense", it.date, it.category, it.title, it.amount.toString()) })),
                ReportPayload("11. Profit & Loss Summary", listOf("Metric", "Value"),
                    listOf(
                        listOf("Total Revenue", BreedingAnalytics.formatCurrency(m.totalRevenue, cur)),
                        listOf("Total Expenses", BreedingAnalytics.formatCurrency(m.totalExpenses, cur)),
                        listOf("Gross Profit", BreedingAnalytics.formatCurrency(m.grossProfit, cur)),
                        listOf("Net Profit", BreedingAnalytics.formatCurrency(m.netProfit, cur)),
                        listOf("Cost per Egg", BreedingAnalytics.formatCurrency(m.costPerEgg, cur)),
                        listOf("Cost per Surviving Chick", BreedingAnalytics.formatCurrency(m.costPerSurvivingChick, cur))
                    )),
                ReportPayload("12. Feed & Inventory Valuation", listOf("Product", "Category", "Qty", "Unit", "Unit Price", "Total Value"),
                    data.inventory.map { listOf(it.productName, it.category, it.quantity.toString(), it.unit, it.unitPrice.toString(), it.totalValue.toString()) }),
                ReportPayload("13. Cage Utilization Report", listOf("Cage", "Section", "Type", "Capacity", "Occupants", "Quarantine"),
                    data.cages.map { c ->
                        val occ = data.birds.count { !it.archived && it.availabilityStatus !in listOf("Sold", "Deceased") && it.cageId == c.id }
                        listOf(c.cageNumber, c.sectionName, c.cageType, c.capacity.toString(), occ.toString(), c.quarantineZone.toString())
                    }),
                ReportPayload("14. Task & Activity Audit", listOf("Action", "Entity", "Actor", "Summary"),
                    data.activityLogs.take(50).map { listOf(it.action, it.entityType, it.actorName, it.summary) })
            )
        }
    }

    Scaffold(
        topBar = { AvibreedTopBar("14 Aviary Reports", "PDF, CSV & Excel (.xls) exports", onBack = onBack) }
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 820.dp).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Date Filter Range", style = MaterialTheme.typography.titleSmall)
                            DatePickerField(
                                label = "Start Date",
                                value = startDate,
                                onDateSelected = { startDate = it },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "reports_start_date"
                            )
                            DatePickerField(
                                label = "End Date",
                                value = endDate,
                                onDateSelected = { endDate = it },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "reports_end_date"
                            )
                            if (data.aviaries.size > 1) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("Consolidated Multi-Aviary Report")
                                    Switch(checked = consolidatedMode, onCheckedChange = { consolidatedMode = it })
                                }
                            }
                        }
                    }
                }
                items(reports) { rep ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(rep.title, style = MaterialTheme.typography.titleSmall)
                                StatusPill("${rep.rows.size} rows", PillTone.PRIMARY)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = {
                                        ReportExporter.exportTablePdf(
                                            context = context,
                                            fileName = "${rep.title}.pdf",
                                            title = "${data.activeAviary?.name ?: "AVIBREED"} — ${rep.title}",
                                            subtitle = "Range: $startDate to $endDate",
                                            headers = rep.headers,
                                            rows = rep.rows
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("PDF")
                                }
                                OutlinedButton(
                                    onClick = { ReportExporter.exportCsv(context, "${rep.title}.csv", rep.headers, rep.rows) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("CSV")
                                }
                                OutlinedButton(
                                    onClick = { ReportExporter.exportExcelXml(context, "${rep.title}.xls", rep.title, rep.headers, rep.rows) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.TableChart, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Excel")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TeamAndAviaryScreen(
    data: AviaryWorkspaceData,
    onBack: () -> Unit,
    onSwitchAviary: (String) -> Unit,
    onCreateAviary: (String, String, String, String, String, Boolean, String) -> Unit,
    onUpdateAviary: (String, String, String, String, String, Boolean, String) -> Unit,
    onSaveMember: (String, String, String, String, Map<String, Boolean>) -> Unit,
) {
    var showCreateAviary by remember { mutableStateOf(false) }
    var showEditAviary by remember { mutableStateOf(false) }
    var showAddMember by remember { mutableStateOf(false) }
    val aviary = data.activeAviary

    Scaffold(
        topBar = { AvibreedTopBar("Team & Multi-Aviary", "${data.aviaries.size} aviaries • ${data.members.size} members", onBack = onBack) }
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 820.dp).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    val clipboard = LocalClipboardManager.current
                    SectionHeader("My Aviaries", actionLabel = "+ New Aviary", onAction = { showCreateAviary = true })
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        data.aviaries.forEach { av ->
                            val isActive = av.id == aviary?.id
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(1.dp, if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    PhotoThumbnail(av.logoPath, av.name, size = 46.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(av.name, style = MaterialTheme.typography.titleSmall)
                                        Text("${av.address.ifBlank { "No address" }} • ${av.currencyCode}", style = MaterialTheme.typography.bodySmall)
                                        if (av.aviaryCode.isNotBlank()) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    "Code: ${av.aviaryCode}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                IconButton(
                                                    onClick = { clipboard.setText(AnnotatedString(av.aviaryCode)) },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Aviary Code", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                                }
                                            }
                                        }
                                    }
                                    if (isActive) {
                                        OutlinedButton(onClick = { showEditAviary = true }) { Text("Edit") }
                                    } else {
                                        Button(onClick = { onSwitchAviary(av.id) }) { Text("Switch") }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    SectionHeader(
                        "Team Roles & Access (${data.members.size})",
                        actionLabel = if (data.canManageTeam) "+ Member" else null,
                        onAction = if (data.canManageTeam) ({ showAddMember = true }) else null
                    )
                }
                items(data.members, key = { it.id }) { m ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(m.displayName, style = MaterialTheme.typography.titleSmall)
                                StatusPill(m.role, PillTone.PRIMARY)
                            }
                            Text("${m.email.ifBlank { m.userId }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "Perms: Birds=${m.canManageBirds}, Breeding=${m.canManageBreeding}, Health=${m.canManageHealth}, Finance=${m.canManageFinance}, Team=${m.canManageTeam}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }

                item { SectionHeader("Immutable Activity Logs (${data.activityLogs.size})") }
                items(data.activityLogs.take(30), key = { it.id }) { log ->
                    Card(
                        shape = MaterialTheme.shapes.small,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("${log.action} ${log.entityType} • ${log.actorName}", style = MaterialTheme.typography.labelMedium)
                            Text(log.summary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }

    if (showCreateAviary || (showEditAviary && aviary != null)) {
        val editing = if (showEditAviary) aviary else null
        var name by remember(editing) { mutableStateOf(editing?.name.orEmpty()) }
        var address by remember(editing) { mutableStateOf(editing?.address.orEmpty()) }
        var phone by remember(editing) { mutableStateOf(editing?.contactPhone.orEmpty()) }
        var email by remember(editing) { mutableStateOf(editing?.contactEmail.orEmpty()) }
        var logo by remember(editing) { mutableStateOf(editing?.logoPath.orEmpty()) }
        FormDialog(
            title = if (editing == null) "Create New Aviary" else "Edit Aviary Details",
            onDismiss = { showCreateAviary = false; showEditAviary = false },
            saveEnabled = name.isNotBlank(),
            onSave = {
                if (editing == null) {
                    onCreateAviary(name.trim(), address.trim(), phone.trim(), email.trim(), data.currencyCode, data.useMetricUnits, logo)
                } else {
                    onUpdateAviary(name.trim(), address.trim(), phone.trim(), email.trim(), editing.currencyCode, editing.useMetricUnits, logo)
                }
                showCreateAviary = false
                showEditAviary = false
            }
        ) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Aviary Name *") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Contact Phone") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Contact Email") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            PhotoPickerRow(listOfNotNull(logo.takeIf { it.isNotBlank() }), { logo = it }, { logo = "" }, "Aviary Logo")
        }
    }

    if (showAddMember) {
        var memberUid by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var role by remember { mutableStateOf("Staff") }
        FormDialog(
            title = "Add / Update Team Member",
            onDismiss = { showAddMember = false },
            saveEnabled = memberUid.isNotBlank() && name.isNotBlank(),
            onSave = {
                val perms = when (role) {
                    "Owner", "Admin" -> mapOf("canManageBirds" to true, "canManageBreeding" to true, "canManageHealth" to true, "canManageFinance" to true, "canManageTeam" to true)
                    "Manager" -> mapOf("canManageBirds" to true, "canManageBreeding" to true, "canManageHealth" to true, "canManageFinance" to true, "canManageTeam" to false)
                    "Staff" -> mapOf("canManageBirds" to true, "canManageBreeding" to true, "canManageHealth" to true, "canManageFinance" to false, "canManageTeam" to false)
                    else -> mapOf("canManageBirds" to false, "canManageBreeding" to false, "canManageHealth" to false, "canManageFinance" to false, "canManageTeam" to false)
                }
                onSaveMember(memberUid.trim(), name.trim(), email.trim(), role, perms)
                showAddMember = false
            }
        ) {
            OutlinedTextField(value = memberUid, onValueChange = { memberUid = it }, label = { Text("User Firebase UID *") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Display Name *") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            DropdownSelector("Role", role, listOf("Owner", "Admin", "Manager", "Staff", "Viewer"), onSelect = { role = it })
        }
    }
}

@Composable
fun SettingsScreen(
    data: AviaryWorkspaceData,
    onBack: () -> Unit,
    onSelectThemeMode: (String) -> Unit,
    onUpdatePreferences: (String, Boolean, Boolean) -> Unit,
    onExportBackup: ((String) -> Unit) -> Unit,
    onRestoreBackup: (String) -> Unit,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    var currency by remember(data.currencyCode) { mutableStateOf(data.currencyCode) }
    var useMetric by remember(data.useMetricUnits) { mutableStateOf(data.useMetricUnits) }
    var notifEnabled by remember(data.userProfile?.notificationsEnabled) { mutableStateOf(data.userProfile?.notificationsEnabled ?: true) }
    val currentThemeMode = data.userProfile?.themeMode ?: "White"
    var pendingBackupJson by remember { mutableStateOf<String?>(null) }

    val saveFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val json = pendingBackupJson
        if (uri != null && json != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }
        }
        pendingBackupJson = null
    }

    val openFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()?.let { json ->
                onRestoreBackup(json)
            }
        }
    }

    Scaffold(
        topBar = { AvibreedTopBar("Settings & Backup", data.userProfile?.email, onBack = onBack) }
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    val themeChoices = listOf(
                        Triple("White", "White (Day)", "Crisp daylight canvas"),
                        Triple("Black", "Black (Night)", "True AMOLED dark mode"),
                        Triple("Sunset", "Sunset (Evening)", "Warm dusk palette"),
                        Triple("Auto", "Auto Schedule", "Day · Sunset · Night")
                    )
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Appearance & Theme", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Auto switches cleanly across Day (06–17 White), Evening (17–20 Sunset), and Night (20–06 Black).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                themeChoices.chunked(2).forEach { pair ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        pair.forEach { (modeKey, label, desc) ->
                                            val selected = currentThemeMode == modeKey
                                            val icon = when (modeKey) {
                                                "White" -> Icons.Rounded.LightMode
                                                "Black" -> Icons.Rounded.DarkMode
                                                "Sunset" -> Icons.Rounded.WbTwilight
                                                else -> Icons.Rounded.AutoAwesome
                                            }
                                            Card(
                                                shape = RoundedCornerShape(14.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                                ),
                                                border = BorderStroke(
                                                    width = if (selected) 1.5.dp else 1.dp,
                                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable { onSelectThemeMode(modeKey) }
                                                    .testTag("theme_option_${modeKey.lowercase()}")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = icon,
                                                        contentDescription = label,
                                                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Column {
                                                        Text(label, style = MaterialTheme.typography.labelLarge)
                                                        Text(desc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Currency & Measurement Units", style = MaterialTheme.typography.titleMedium)
                            DropdownSelector(
                                "Preferred Currency",
                                currency,
                                listOf("USD", "EUR", "GBP", "INR", "AUD", "CAD", "AED", "ZAR", "JPY"),
                                onSelect = { currency = it }
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Column {
                                    Text("Metric Units (g, °C, cm)", style = MaterialTheme.typography.bodyMedium)
                                    Text("Switch off for Imperial (oz, °F)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(checked = useMetric, onCheckedChange = { useMetric = it })
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Local Aviary Reminders", style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = notifEnabled, onCheckedChange = { notifEnabled = it })
                            }
                            Button(
                                onClick = { onUpdatePreferences(currency, useMetric, notifEnabled) },
                                modifier = Modifier.fillMaxWidth().testTag("save_preferences_button")
                            ) {
                                Text("Save Preferences")
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Aviary Backup & Restore", style = MaterialTheme.typography.titleMedium)
                            Text("Export all aviary collections to JSON or restore into your active aviary.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = {
                                        onExportBackup { json ->
                                            pendingBackupJson = json
                                            saveFileLauncher.launch("avibreed_backup_${BreedingAnalytics.todayIso()}.json")
                                        }
                                    },
                                    modifier = Modifier.weight(1f).testTag("export_backup_btn")
                                ) {
                                    Icon(Icons.Rounded.Backup, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Backup JSON")
                                }
                                OutlinedButton(
                                    onClick = { openFileLauncher.launch(arrayOf("application/json", "*/*")) },
                                    modifier = Modifier.weight(1f).testTag("restore_backup_btn")
                                ) {
                                    Icon(Icons.Rounded.Restore, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Restore JSON")
                                }
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = onSignOut,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Sign Out")
                    }
                }
            }
        }
    }
}
