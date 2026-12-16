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
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Aviary
import com.example.data.model.StaffInvite
import com.example.domain.BreedingAnalytics
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.AvibreedTopBar
import com.example.ui.components.CreateStaffCredentialDialog
import com.example.ui.components.DatePickerField
import com.example.ui.components.DropdownSelector
import com.example.ui.components.FormDialog
import com.example.ui.components.JoinAviaryAsStaffDialog
import com.example.ui.components.PhotoPickerRow
import com.example.ui.components.PhotoThumbnail
import com.example.ui.components.PillTone
import com.example.ui.components.ResetStaffPasswordDialog
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.avibreedFieldColors
import com.example.ui.theme.LocalAviBreedColors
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
    isProSubscribed: Boolean = true,
    onOpenSubscription: () -> Unit = {},
) {
    val context = LocalContext.current
    var showProPdfDialog by remember { mutableStateOf(false) }
    val aviary = data.activeAviary
    val resolvedOwnerName = remember(data.members, aviary, data.userProfile) {
        data.members.firstOrNull { it.role == "Owner" || it.userId == aviary?.ownerId }?.displayName
            ?.ifBlank { data.userProfile?.displayName.orEmpty() }
            ?: data.userProfile?.displayName.orEmpty()
    }
    var letterAviaryName by remember(aviary) { mutableStateOf(aviary?.name?.ifBlank { "AVIBREED Aviary" } ?: "AVIBREED Aviary") }
    var letterOwnerName by remember(resolvedOwnerName) { mutableStateOf(resolvedOwnerName) }
    var letterPhone by remember(aviary, data.userProfile) {
        mutableStateOf(aviary?.contactPhone?.ifBlank { data.userProfile?.phoneNumber.orEmpty() } ?: data.userProfile?.phoneNumber.orEmpty())
    }
    var letterEmail by remember(aviary, data.userProfile) {
        mutableStateOf(aviary?.contactEmail?.ifBlank { data.userProfile?.email.orEmpty() } ?: data.userProfile?.email.orEmpty())
    }
    var letterAddress by remember(aviary) { mutableStateOf(aviary?.address.orEmpty()) }
    var editLetterhead by remember { mutableStateOf(false) }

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
                        val occ = BreedingAnalytics.resolveCageOccupancy(c, data.birds, data.pairs).totalCount
                        listOf(c.cageNumber, c.sectionName, c.cageType, c.capacity.toString(), occ.toString(), c.quarantineZone.toString())
                    })
            )
        }
    }

    val ext = LocalAviBreedColors.current
    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { AvibreedTopBar("13 Aviary Reports", "PDF, CSV & Excel (.xls) exports", onBack = onBack) }
        ) { innerPadding ->
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.widthIn(max = 820.dp).fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth().testTag("reports_letterhead_card")
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                        PhotoThumbnail(
                                            path = aviary?.logoPath.orEmpty(),
                                            contentDescription = letterAviaryName,
                                            size = 44.dp,
                                            circle = true,
                                            isBird = false
                                        )
                                        Column {
                                            Text(letterAviaryName.ifBlank { "AVIBREED Aviary" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            if (letterOwnerName.isNotBlank()) {
                                                Text("Owner: $letterOwnerName", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                    TextButton(onClick = { editLetterhead = !editLetterhead }) {
                                        Text(if (editLetterhead) "Done" else "Edit Letterhead")
                                    }
                                }
                                val contactSummary = listOfNotNull(
                                    letterPhone.takeIf { it.isNotBlank() }?.let { "Tel: $it" },
                                    letterEmail.takeIf { it.isNotBlank() }
                                ).joinToString("  •  ")
                                if (contactSummary.isNotBlank()) {
                                    Text(contactSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (letterAddress.isNotBlank()) {
                                    Text(letterAddress, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (editLetterhead) {
                                    OutlinedTextField(value = letterAviaryName, onValueChange = { letterAviaryName = it }, label = { Text("Aviary Name") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = letterOwnerName, onValueChange = { letterOwnerName = it }, label = { Text("Owner Name") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(value = letterPhone, onValueChange = { letterPhone = it }, label = { Text("Phone") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.weight(1f))
                                        OutlinedTextField(value = letterEmail, onValueChange = { letterEmail = it }, label = { Text("Email") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.weight(1f))
                                    }
                                    OutlinedTextField(value = letterAddress, onValueChange = { letterAddress = it }, label = { Text("Address / Location") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                                }
                            }
                        }
                    }
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Date Filter Range", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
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
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(rep.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    StatusPill("${rep.rows.size} rows", PillTone.PRIMARY)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        shape = RoundedCornerShape(14.dp),
                                        onClick = {
                                            if (!isProSubscribed) {
                                                showProPdfDialog = true
                                            } else {
                                                ReportExporter.exportTablePdf(
                                                    context = context,
                                                    fileName = "${rep.title}.pdf",
                                                    title = rep.title,
                                                    subtitle = "Range: $startDate to $endDate",
                                                    headers = rep.headers,
                                                    rows = rep.rows,
                                                    aviaryName = letterAviaryName,
                                                    ownerName = letterOwnerName,
                                                    contactPhone = letterPhone,
                                                    contactEmail = letterEmail,
                                                    aviaryAddress = letterAddress,
                                                    aviaryLogoPath = aviary?.logoPath.orEmpty()
                                                )
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("PDF")
                                    }
                                    OutlinedButton(
                                        shape = RoundedCornerShape(14.dp),
                                        onClick = { ReportExporter.exportCsv(context, "${rep.title}.csv", rep.headers, rep.rows) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("CSV")
                                    }
                                    OutlinedButton(
                                        shape = RoundedCornerShape(14.dp),
                                        onClick = {
                                            ReportExporter.exportExcelXml(
                                                context = context,
                                                fileName = "${rep.title}.xls",
                                                sheetTitle = rep.title,
                                                headers = rep.headers,
                                                rows = rep.rows,
                                                aviaryName = letterAviaryName,
                                                ownerName = letterOwnerName,
                                                contactPhone = letterPhone,
                                                contactEmail = letterEmail,
                                                aviaryAddress = letterAddress
                                            )
                                        },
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

    if (showProPdfDialog) {
        AlertDialog(
            onDismissRequest = { showProPdfDialog = false },
            title = { Text("AVIBREED Pro Feature") },
            text = {
                Text("High-resolution branded PDF report exports are included in AVIBREED Pro. Upgrade to export unlimited PDF pedigrees, invoices, and aviary reports.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showProPdfDialog = false
                        onOpenSubscription()
                    }
                ) {
                    Text("View Pro Plans")
                }
            },
            dismissButton = {
                TextButton(onClick = { showProPdfDialog = false }) {
                    Text("Close")
                }
            }
        )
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
    onCreateStaffInvite: (
        displayName: String,
        email: String,
        password: String,
        role: String,
        perms: Map<String, Boolean>,
        onDone: (Result<StaffInvite>) -> Unit,
    ) -> Unit = { _, _, _, _, _, _ -> },
    onResetStaffPassword: (
        invite: StaffInvite,
        newPassword: String,
        onDone: (Result<Unit>) -> Unit,
    ) -> Unit = { _, _, _ -> },
    onRevokeStaffInvite: (StaffInvite) -> Unit = {},
    onJoinAsStaff: (
        aviaryCode: String,
        email: String,
        password: String,
        preloadedInvite: StaffInvite?,
        onDone: (Result<StaffInvite>) -> Unit,
    ) -> Unit = { _, _, _, _, _ -> },
    onSyncTeamAccess: () -> Unit = {},
    isProSubscribed: Boolean = true,
    onOpenSubscription: () -> Unit = {},
) {
    var showCreateAviary by remember { mutableStateOf(false) }
    var showProMultiAviaryDialog by remember { mutableStateOf(false) }
    var showEditAviary by remember { mutableStateOf(false) }
    var showAddMember by remember { mutableStateOf(false) }
    var showJoinStaff by remember { mutableStateOf(false) }
    var preloadedJoinInvite by remember { mutableStateOf<StaffInvite?>(null) }
    var inviteForPasswordReset by remember { mutableStateOf<StaffInvite?>(null) }
    val aviary = data.activeAviary

    val ext = LocalAviBreedColors.current
    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { AvibreedTopBar("Team & Multi-Aviary", "${data.aviaries.size} aviaries • ${data.members.size} members", onBack = onBack) }
        ) { innerPadding ->
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.widthIn(max = 820.dp).fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (data.myPendingStaffInvites.isNotEmpty()) {
                        item {
                            SectionHeader("Pending Staff Invites For You (${data.myPendingStaffInvites.size})")
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                data.myPendingStaffInvites.forEach { inv ->
                                    Card(
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(inv.aviaryName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                Text(
                                                    "Role: ${inv.role} • Code: ${inv.aviaryCode}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Button(
                                                shape = RoundedCornerShape(14.dp),
                                                onClick = {
                                                    preloadedJoinInvite = inv
                                                    showJoinStaff = true
                                                }
                                            ) {
                                                Text("Join")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        val clipboard = LocalClipboardManager.current
                        SectionHeader(
                            "My Aviaries",
                            actionLabel = "+ New Aviary",
                            onAction = {
                                if (!isProSubscribed && data.aviaries.isNotEmpty()) {
                                    showProMultiAviaryDialog = true
                                } else {
                                    showCreateAviary = true
                                }
                            }
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val currentUid = data.userProfile?.userId.orEmpty()
                            data.aviaries.forEach { av ->
                                val isActive = av.id == aviary?.id
                                val isOwner = av.ownerId == currentUid
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isActive) ext.secondarySurface else MaterialTheme.colorScheme.surface
                                    ),
                                    border = BorderStroke(if (isActive) 1.2.dp else 0.75.dp, if (isActive) MaterialTheme.colorScheme.primary else ext.divider),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !isActive) { onSwitchAviary(av.id) }
                                ) {
                                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        PhotoThumbnail(av.logoPath, av.name, size = 46.dp, isBird = false)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text(av.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                StatusPill(
                                                    text = if (isOwner) "Owner" else "Staff",
                                                    tone = if (isOwner) PillTone.PRIMARY else PillTone.WARNING
                                                )
                                            }
                                            Text("${av.address.ifBlank { "No address" }} • ${av.currencyCode}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                            OutlinedButton(shape = RoundedCornerShape(14.dp), onClick = { showEditAviary = true }) { Text("Edit") }
                                        } else {
                                            Button(shape = RoundedCornerShape(14.dp), onClick = { onSwitchAviary(av.id) }) { Text("Switch") }
                                        }
                                    }
                                }
                            }
                            OutlinedButton(
                                shape = RoundedCornerShape(16.dp),
                                onClick = {
                                    preloadedJoinInvite = null
                                    showJoinStaff = true
                                },
                                modifier = Modifier.fillMaxWidth().testTag("team_join_staff_button")
                            ) {
                                Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Join Another Aviary as Staff (Email & Password)")
                            }
                        }
                    }

                    item {
                        SectionHeader(
                            "Team Roles & Access (${data.members.size})",
                            actionLabel = if (data.canManageTeam) "+ Staff" else null,
                            onAction = if (data.canManageTeam) ({ showAddMember = true }) else null
                        )
                        if (data.canManageTeam && data.members.size > 1) {
                            OutlinedButton(
                                shape = RoundedCornerShape(14.dp),
                                onClick = onSyncTeamAccess,
                                modifier = Modifier.fillMaxWidth().testTag("sync_team_access_button")
                            ) {
                                Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sync Team Access Across Records")
                            }
                        }
                    }
                    items(data.members, key = { "member_${it.id}" }) { m ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(m.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    StatusPill(m.role, PillTone.PRIMARY)
                                }
                                Text(m.email.ifBlank { m.userId }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    "Perms: Birds=${m.canManageBirds}, Breeding=${m.canManageBreeding}, Health=${m.canManageHealth}, Finance=${m.canManageFinance}, Team=${m.canManageTeam}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (data.canManageTeam || data.staffInvites.isNotEmpty()) {
                        item {
                            SectionHeader(
                                "Staff Email Credentials & Invites (${data.staffInvites.size})",
                                actionLabel = if (data.canManageTeam) "+ Create Staff" else null,
                                onAction = if (data.canManageTeam) ({ showAddMember = true }) else null
                            )
                        }
                        if (data.staffInvites.isEmpty()) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(0.75.dp, ext.divider),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Rounded.GroupAdd, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Text(
                                            "No staff email accounts yet. Tap + Create Staff to set an email & password for your staff.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            items(data.staffInvites, key = { "invite_${it.id}" }) { inv ->
                                val statusTone = when (inv.status) {
                                    "Active" -> PillTone.SUCCESS
                                    "Revoked" -> PillTone.ALERT
                                    else -> PillTone.WARNING
                                }
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(0.75.dp, ext.divider),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(inv.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                StatusPill(inv.role, PillTone.PRIMARY)
                                                StatusPill(inv.status, statusTone)
                                            }
                                        }
                                        Text(
                                            "${inv.email} • Aviary Code: ${inv.aviaryCode}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (data.canManageTeam && inv.status != "Revoked") {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedButton(
                                                    shape = RoundedCornerShape(14.dp),
                                                    onClick = { inviteForPasswordReset = inv },
                                                    modifier = Modifier.testTag("reset_password_${inv.id}")
                                                ) {
                                                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text("Reset Password")
                                                }
                                                TextButton(
                                                    onClick = { onRevokeStaffInvite(inv) },
                                                    modifier = Modifier.testTag("revoke_invite_${inv.id}")
                                                ) {
                                                    Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp), tint = ext.alert)
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Remove", color = ext.alert)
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
        CreateStaffCredentialDialog(
            aviaryCode = aviary?.aviaryCode.orEmpty(),
            onDismiss = { showAddMember = false },
            onCreateInvite = onCreateStaffInvite,
            onSaveByUid = onSaveMember
        )
    }

    inviteForPasswordReset?.let { targetInvite ->
        ResetStaffPasswordDialog(
            invite = targetInvite,
            onDismiss = { inviteForPasswordReset = null },
            onSavePassword = { newPassword, onDone ->
                onResetStaffPassword(targetInvite, newPassword, onDone)
            }
        )
    }

    if (showJoinStaff) {
        JoinAviaryAsStaffDialog(
            defaultEmail = data.userProfile?.email.orEmpty(),
            preloadedInvite = preloadedJoinInvite,
            onDismiss = {
                showJoinStaff = false
                preloadedJoinInvite = null
            },
            onJoin = onJoinAsStaff
        )
    }

    if (showProMultiAviaryDialog) {
        AlertDialog(
            onDismissRequest = { showProMultiAviaryDialog = false },
            title = { Text("Multi-Aviary Requires Pro") },
            text = {
                Text("Free tier includes 1 active aviary. Upgrade to AVIBREED Pro to create and manage unlimited aviaries with consolidated multi-aviary tracking and team roles.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showProMultiAviaryDialog = false
                        onOpenSubscription()
                    }
                ) {
                    Text("View Pro Plans")
                }
            },
            dismissButton = {
                TextButton(onClick = { showProMultiAviaryDialog = false }) {
                    Text("Cancel")
                }
            }
        )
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
    onOpenTermsOfService: () -> Unit = {},
    onOpenPrivacyPolicy: () -> Unit = {},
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

    val ext = LocalAviBreedColors.current
    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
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
                            Triple("Black", "Black (Night)", "True dark violet mode"),
                            Triple("Sunset", "Sunset (Evening)", "Warm dusk palette"),
                            Triple("Auto", "Auto Schedule", "Day · Sunset · Night")
                        )
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Appearance & Theme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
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
                                                    shape = RoundedCornerShape(16.dp),
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = if (selected) ext.secondarySurface else MaterialTheme.colorScheme.surface
                                                    ),
                                                    border = BorderStroke(
                                                        width = if (selected) 1.5.dp else 0.75.dp,
                                                        color = if (selected) MaterialTheme.colorScheme.primary else ext.divider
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
                                                            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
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
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Currency & Measurement Units", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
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
                                    shape = RoundedCornerShape(14.dp),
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
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Aviary Backup & Restore", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Export all aviary collections to JSON or restore into your active aviary.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        shape = RoundedCornerShape(14.dp),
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
                                        shape = RoundedCornerShape(14.dp),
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
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Legal & Privacy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        shape = RoundedCornerShape(14.dp),
                                        onClick = onOpenTermsOfService,
                                        modifier = Modifier.weight(1f).testTag("settings_terms_btn")
                                    ) {
                                        Text("Terms of Service")
                                    }
                                    OutlinedButton(
                                        shape = RoundedCornerShape(14.dp),
                                        onClick = onOpenPrivacyPolicy,
                                        modifier = Modifier.weight(1f).testTag("settings_privacy_btn")
                                    ) {
                                        Text("Privacy Policy")
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            shape = RoundedCornerShape(16.dp),
                            onClick = onSignOut,
                            colors = ButtonDefaults.buttonColors(containerColor = ext.alert),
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
}
