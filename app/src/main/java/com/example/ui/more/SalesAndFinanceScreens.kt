package com.example.ui.more

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Bird
import com.example.data.model.Customer
import com.example.data.model.LedgerEntry
import com.example.data.model.Sale
import com.example.domain.BreedingAnalytics
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.AvibreedTopBar
import com.example.ui.components.ChartPalette
import com.example.ui.components.ChartSlice
import com.example.ui.components.DatePickerField
import com.example.ui.components.DropdownSelector
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FormDialog
import com.example.ui.components.InteractiveBarChartCard
import com.example.ui.components.InteractiveDualBarChartCard
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.PhotoThumbnail
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.avibreedFieldColors
import com.example.ui.components.toneForStatus
import com.example.ui.theme.LocalAviBreedColors
import com.example.util.ReportExporter
import com.example.viewmodel.AviaryWorkspaceData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomersAndSalesScreen(
    data: AviaryWorkspaceData,
    onBack: () -> Unit,
    onSaveCustomer: (Customer) -> Unit,
    onCompleteSale: (Sale, Bird?) -> Unit,
    onAddPayment: (Sale, Double, String, String) -> Unit,
) {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var showAddCustomer by remember { mutableStateOf(false) }
    var showNewSale by remember { mutableStateOf(false) }
    var paymentTarget by remember { mutableStateOf<Sale?>(null) }

    val ext = LocalAviBreedColors.current
    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                AvibreedTopBar(
                    title = "Customers & Sales",
                    subtitle = "${data.customers.size} customers • ${data.sales.size} invoices",
                    onBack = onBack
                )
            },
            floatingActionButton = {
                if (data.canManageFinance) {
                    FloatingActionButton(
                        shape = RoundedCornerShape(18.dp),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        onClick = { if (tab == 0) showNewSale = true else showAddCustomer = true },
                        modifier = Modifier.testTag("sales_or_customer_fab")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Sale or Customer")
                    }
                }
            }
        ) { innerPadding ->
            Column(Modifier.fillMaxSize().padding(innerPadding), horizontalAlignment = Alignment.CenterHorizontally) {
                androidx.compose.material3.Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.75.dp, ext.divider),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .widthIn(max = 820.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    PrimaryTabRow(
                        selectedTabIndex = tab,
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.primary
                    ) {
                        Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Sales (${data.sales.size})", fontWeight = FontWeight.SemiBold) })
                        Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Customers (${data.customers.size})", fontWeight = FontWeight.SemiBold) })
                    }
                }
                Box(Modifier.widthIn(max = 820.dp).fillMaxSize()) {
                    AnimatedContent(
                        targetState = tab,
                        transitionSpec = {
                            val dir = if (targetState >= initialState) 1 else -1
                            (fadeIn(tween(220)) + slideInHorizontally(tween(240)) { dir * it / 8 }) togetherWith
                                (fadeOut(tween(160)) + slideOutHorizontally(tween(200)) { -dir * it / 8 })
                        },
                        label = "sales_customers_tab"
                    ) { currentTab ->
                    if (currentTab == 0) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (data.sales.isEmpty()) {
                                item {
                                    EmptyStateCard(
                                        title = "No Sales Yet",
                                        subtitle = "Complete a bird sale to generate a PDF invoice with bird photo, track partial payments, and sync income automatically."
                                    )
                                }
                            } else {
                                items(data.sales, key = { it.id }) { sale ->
                                    Card(
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(0.75.dp, ext.divider),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                PhotoThumbnail(sale.photoPath, sale.speciesName, size = 48.dp)
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("${sale.invoiceNumber} • ${sale.customerName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                    Text("${sale.speciesName} (${sale.ringNumber.ifBlank { sale.subjectType }}) • ${sale.saleDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text(
                                                        "Price: ${BreedingAnalytics.formatCurrency(sale.sellingPrice, data.currencyCode)} • Paid: ${BreedingAnalytics.formatCurrency(sale.amountPaid, data.currencyCode)} • Due: ${BreedingAnalytics.formatCurrency(sale.balanceDue, data.currencyCode)}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                                StatusPill(sale.paymentStatus, toneForStatus(sale.paymentStatus))
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                OutlinedButton(
                                                    shape = RoundedCornerShape(14.dp),
                                                    onClick = {
                                                        data.activeAviary?.let { av ->
                                                            ReportExporter.exportSaleInvoicePdf(context, av, sale, data.currencyCode)
                                                        }
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Invoice PDF")
                                                }
                                                OutlinedButton(
                                                    shape = RoundedCornerShape(14.dp),
                                                    onClick = {
                                                        val msg = "Invoice ${sale.invoiceNumber} from ${data.activeAviary?.name ?: "AVIBREED"}\nCustomer: ${sale.customerName}\nBird: ${sale.speciesName} (${sale.ringNumber})\nTotal: ${BreedingAnalytics.formatCurrency(sale.sellingPrice, data.currencyCode)}\nPaid: ${BreedingAnalytics.formatCurrency(sale.amountPaid, data.currencyCode)}\nBalance: ${BreedingAnalytics.formatCurrency(sale.balanceDue, data.currencyCode)}"
                                                        ReportExporter.shareTextMessage(context, msg, "Share Invoice via WhatsApp / Apps")
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Icon(Icons.Rounded.Share, contentDescription = null)
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Share")
                                                }
                                                if (sale.balanceDue > 0.01 && data.canManageFinance) {
                                                    Button(shape = RoundedCornerShape(14.dp), onClick = { paymentTarget = sale }, modifier = Modifier.weight(1f)) {
                                                        Text("Pay")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (data.customers.isEmpty()) {
                                item {
                                    EmptyStateCard("No Customers Added", "Add buyers and bird enthusiasts to track enquiries and purchase history.")
                                }
                            } else {
                                items(data.customers, key = { it.id }) { cust ->
                                    val purchaseCount = data.sales.count { it.customerId == cust.id }
                                    Card(
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(0.75.dp, ext.divider),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(cust.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text("${cust.phone.ifBlank { "No phone" }} • ${cust.location.ifBlank { "No location" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("Purchases: $purchaseCount • Enquiries: ${cust.enquiries.size}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                            if (cust.notes.isNotBlank()) Text(cust.notes, style = MaterialTheme.typography.bodySmall)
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

    if (showAddCustomer) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var location by remember { mutableStateOf("") }
        var enquiry by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        FormDialog(
            title = "Add Customer / Buyer",
            onDismiss = { showAddCustomer = false },
            saveEnabled = name.isNotBlank(),
            onSave = {
                val enqList = if (enquiry.isNotBlank()) listOf(mapOf("date" to BreedingAnalytics.todayIso(), "interest" to enquiry.trim())) else emptyList()
                onSaveCustomer(Customer(name = name.trim(), phone = phone.trim(), location = location.trim(), enquiries = enqList, notes = notes.trim()))
                showAddCustomer = false
            }
        ) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Customer Name *") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone / WhatsApp") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("City / Location") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = enquiry, onValueChange = { enquiry = it }, label = { Text("Enquiry / Interested Species") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
        }
    }

    if (showNewSale) {
        val sellableBirds = data.birds.filter { it.availabilityStatus in listOf("Available", "Reserved") }
        var selectedBirdTitle by remember { mutableStateOf(sellableBirds.firstOrNull()?.displayTitle().orEmpty()) }
        var customerName by remember { mutableStateOf(data.customers.firstOrNull()?.name.orEmpty()) }
        var price by remember { mutableStateOf(sellableBirds.firstOrNull()?.sellingPrice?.takeIf { it > 0 }?.toString() ?: "100") }
        var paid by remember { mutableStateOf(price) }
        var saleDate by remember { mutableStateOf(BreedingAnalytics.todayIso()) }
        var method by remember { mutableStateOf("Cash") }

        FormDialog(
            title = "Record Bird Sale",
            onDismiss = { showNewSale = false },
            saveEnabled = sellableBirds.isNotEmpty() && (price.toDoubleOrNull() ?: 0.0) > 0.0,
            onSave = {
                val bird = sellableBirds.firstOrNull { it.displayTitle() == selectedBirdTitle } ?: return@FormDialog
                val p = price.toDoubleOrNull() ?: 0.0
                val pd = (paid.toDoubleOrNull() ?: 0.0).coerceAtMost(p)
                val status = when {
                    pd >= p -> "Paid"
                    pd > 0.0 -> "Partially Paid"
                    else -> "Pending"
                }
                val cust = data.customers.firstOrNull { it.name.equals(customerName, true) }
                val sale = Sale(
                    invoiceNumber = "INV-${System.currentTimeMillis().toString().takeLast(6)}",
                    subjectId = bird.id,
                    subjectType = "Bird",
                    speciesId = bird.speciesId,
                    speciesName = bird.speciesName,
                    ringNumber = bird.ringNumber,
                    photoPath = bird.photoPaths.firstOrNull().orEmpty(),
                    customerId = cust?.id ?: "walk_in",
                    customerName = customerName.ifBlank { "Walk-in Buyer" },
                    sellingPrice = p,
                    amountPaid = pd,
                    purchaseCost = bird.purchasePrice,
                    saleDate = saleDate,
                    paymentStatus = status,
                    paymentMethod = method
                )
                onCompleteSale(sale, bird)
                showNewSale = false
            }
        ) {
            if (sellableBirds.isEmpty()) {
                Text("No available or reserved birds to sell right now.", style = MaterialTheme.typography.bodySmall)
            } else {
                DropdownSelector("Bird *", selectedBirdTitle, sellableBirds.map { it.displayTitle() }, onSelect = { selectedBirdTitle = it })
                if (data.customers.isNotEmpty()) {
                    DropdownSelector("Existing Customer", customerName, data.customers.map { it.name }, onSelect = { customerName = it })
                }
                OutlinedTextField(value = customerName, onValueChange = { customerName = it }, label = { Text("Customer Name") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Selling Price (${data.currencyCode})") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = paid, onValueChange = { paid = it }, label = { Text("Amount Paid Now") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                DatePickerField(label = "Sale Date", value = saleDate, onDateSelected = { saleDate = it }, modifier = Modifier.fillMaxWidth())
                DropdownSelector("Payment Method", method, listOf("Cash", "Bank Transfer", "Card", "Mobile Money"), onSelect = { method = it })
            }
        }
    }

    if (paymentTarget != null) {
        val sale = paymentTarget!!
        var amount by remember { mutableStateOf(sale.balanceDue.toString()) }
        var paymentDate by remember { mutableStateOf(BreedingAnalytics.todayIso()) }
        var method by remember { mutableStateOf(sale.paymentMethod) }
        FormDialog(
            title = "Record Payment (${sale.invoiceNumber})",
            onDismiss = { paymentTarget = null },
            saveEnabled = (amount.toDoubleOrNull() ?: 0.0) > 0.0,
            onSave = {
                onAddPayment(sale, amount.toDoubleOrNull() ?: 0.0, method, paymentDate)
                paymentTarget = null
            }
        ) {
            Text("Remaining Balance: ${BreedingAnalytics.formatCurrency(sale.balanceDue, data.currencyCode)}", style = MaterialTheme.typography.bodyMedium)
            OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Payment Amount") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            DatePickerField(label = "Payment Date", value = paymentDate, onDateSelected = { paymentDate = it }, modifier = Modifier.fillMaxWidth())
            DropdownSelector("Payment Method", method, listOf("Cash", "Bank Transfer", "Card", "Mobile Money"), onSelect = { method = it })
        }
    }
}

@Composable
fun FinanceScreen(
    data: AviaryWorkspaceData,
    onBack: () -> Unit,
    onSaveExpense: (LedgerEntry) -> Unit,
    onSaveIncome: (LedgerEntry) -> Unit,
) {
    val m = data.metrics
    val currency = data.currencyCode
    var showAddExpense by remember { mutableStateOf(false) }
    var showAddIncome by remember { mutableStateOf(false) }

    val ext = LocalAviBreedColors.current
    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                AvibreedTopBar(
                    title = "Financial Analytics",
                    subtitle = "Net Profit: ${BreedingAnalytics.formatCurrency(m.netProfit, currency)}",
                    onBack = onBack
                )
            }
        ) { innerPadding ->
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.widthIn(max = 820.dp).fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                KpiMetricCard("Total Revenue", BreedingAnalytics.formatCurrency(m.totalRevenue, currency), Icons.Rounded.AccountBalanceWallet, Modifier.weight(1f), accentColor = ext.success)
                                KpiMetricCard("Total Expenses", BreedingAnalytics.formatCurrency(m.totalExpenses, currency), Icons.Rounded.AccountBalanceWallet, Modifier.weight(1f), accentColor = ext.alert)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                KpiMetricCard("Gross Profit", BreedingAnalytics.formatCurrency(m.grossProfit, currency), Icons.Rounded.Sell, Modifier.weight(1f), accentColor = ext.accent)
                                KpiMetricCard("Net Profit", BreedingAnalytics.formatCurrency(m.netProfit, currency), Icons.Rounded.Sell, Modifier.weight(1f), accentColor = if (m.netProfit >= 0) ext.success else ext.alert)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                KpiMetricCard("Cost / Egg", BreedingAnalytics.formatCurrency(m.costPerEgg, currency), Icons.Rounded.AccountBalanceWallet, Modifier.weight(1f))
                                KpiMetricCard("Cost / Chick", BreedingAnalytics.formatCurrency(m.costPerSurvivingChick, currency), Icons.Rounded.AccountBalanceWallet, Modifier.weight(1f), subtitle = "Avg Sale ${BreedingAnalytics.formatCurrency(m.avgSellingPrice, currency)}")
                            }
                        }
                    }

                    if (data.canManageFinance) {
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(shape = RoundedCornerShape(14.dp), onClick = { showAddIncome = true }, modifier = Modifier.weight(1f).testTag("add_income_btn")) {
                                    Icon(Icons.Rounded.Add, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Add Income")
                                }
                                OutlinedButton(shape = RoundedCornerShape(14.dp), onClick = { showAddExpense = true }, modifier = Modifier.weight(1f).testTag("add_expense_btn")) {
                                    Icon(Icons.Rounded.Add, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Add Expense")
                                }
                            }
                        }
                    }

                    item {
                        InteractiveDualBarChartCard(
                            title = "Income vs Expenses",
                            subtitle = "Monthly ledger comparison ($currency)",
                            labels = m.monthlySeries.map { it.label },
                            seriesAName = "Income",
                            seriesA = m.monthlySeries.map { it.income.toFloat() },
                            seriesBName = "Expenses",
                            seriesB = m.monthlySeries.map { it.expenses.toFloat() },
                            valueFormatter = { BreedingAnalytics.formatCurrency(it.toDouble(), currency) }
                        )
                    }

                    item {
                        InteractiveBarChartCard(
                            title = "Species Profitability",
                            subtitle = "Net profit by species ($currency)",
                            items = m.speciesFinancials.filter { it.revenue > 0 || it.expenses > 0 }.mapIndexed { idx, s ->
                                ChartSlice(s.speciesName, s.netProfit.toFloat().coerceAtLeast(0f), ChartPalette[idx % ChartPalette.size])
                            },
                            valueFormatter = { BreedingAnalytics.formatCurrency(it.toDouble(), currency) }
                        )
                    }

                    item { SectionHeader("Recent Transactions (${data.income.size + data.expenses.size})") }
                    val combined = (data.income.map { true to it } + data.expenses.map { false to it })
                        .sortedByDescending { it.second.date }
                        .take(25)
                    items(combined, key = { "${it.first}_${it.second.id}" }) { (isIncome, entry) ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${entry.date} • ${entry.category}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = (if (isIncome) "+" else "-") + BreedingAnalytics.formatCurrency(entry.amount, currency),
                                    color = if (isIncome) ext.success else ext.alert,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddExpense) {
        var cat by remember { mutableStateOf("Feed purchases") }
        var title by remember { mutableStateOf("") }
        var amount by remember { mutableStateOf("") }
        var date by remember { mutableStateOf(BreedingAnalytics.todayIso()) }
        var speciesName by remember { mutableStateOf("None") }
        var pairCode by remember { mutableStateOf("None") }
        FormDialog(
            title = "Record Expense",
            onDismiss = { showAddExpense = false },
            saveEnabled = title.isNotBlank() && (amount.toDoubleOrNull() ?: 0.0) > 0.0,
            onSave = {
                val spId = data.species.firstOrNull { it.name == speciesName }?.id.orEmpty()
                val pId = data.pairs.firstOrNull { it.pairCode == pairCode }?.id.orEmpty()
                onSaveExpense(LedgerEntry(category = cat, title = title.trim(), amount = amount.toDoubleOrNull() ?: 0.0, date = date.trim(), speciesId = spId, pairId = pId))
                showAddExpense = false
            }
        ) {
            DropdownSelector("Category", cat, listOf("Bird purchases", "Feed purchases", "Supplements", "Medicines", "Cages and equipment", "Incubator/electricity/maintenance", "Veterinary expenses", "Staff/operational expenses"), onSelect = { cat = it })
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Description *") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount ($currency) *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            DatePickerField(label = "Expense Date", value = date, onDateSelected = { date = it }, modifier = Modifier.fillMaxWidth())
            DropdownSelector("Link Species (Optional)", speciesName, listOf("None") + data.species.map { it.name }, onSelect = { speciesName = it })
            DropdownSelector("Link Pair (Optional)", pairCode, listOf("None") + data.pairs.map { it.pairCode }, onSelect = { pairCode = it })
        }
    }

    if (showAddIncome) {
        var cat by remember { mutableStateOf("Bird sales") }
        var title by remember { mutableStateOf("") }
        var amount by remember { mutableStateOf("") }
        var date by remember { mutableStateOf(BreedingAnalytics.todayIso()) }
        FormDialog(
            title = "Record Income",
            onDismiss = { showAddIncome = false },
            saveEnabled = title.isNotBlank() && (amount.toDoubleOrNull() ?: 0.0) > 0.0,
            onSave = {
                onSaveIncome(LedgerEntry(category = cat, title = title.trim(), amount = amount.toDoubleOrNull() ?: 0.0, date = date.trim()))
                showAddIncome = false
            }
        ) {
            DropdownSelector("Category", cat, listOf("Bird sales", "Chick sales", "Egg sales", "Other income"), onSelect = { cat = it })
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Description *") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount ($currency) *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            DatePickerField(label = "Income Date", value = date, onDateSelected = { date = it }, modifier = Modifier.fillMaxWidth())
        }
    }
}
