package com.example.ui.more

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.data.model.Aviary
import com.example.data.model.Cage
import com.example.data.model.HealthRecord
import com.example.data.model.InventoryItem
import com.example.data.model.Supplier
import com.example.domain.BreedingAnalytics
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.AvibreedTopBar
import com.example.ui.components.DatePickerField
import com.example.ui.components.DropdownSelector
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FormDialog
import com.example.ui.components.PhotoPickerRow
import com.example.ui.components.PhotoThumbnail
import com.example.ui.components.PillTone
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.avibreedFieldColors
import com.example.ui.components.toneForStatus
import com.example.ui.theme.LocalAviBreedColors
import com.example.util.ReportExporter
import com.example.viewmodel.AviaryWorkspaceData

@Composable
fun CagesScreen(
    data: AviaryWorkspaceData,
    highlightedCageId: String? = null,
    onBack: () -> Unit,
    onSaveCage: (Cage) -> Unit,
    onOpenQrScanner: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    var showCreate by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Cage?>(null) }
    val listState = rememberLazyListState()

    LaunchedEffect(highlightedCageId, data.cages) {
        if (!highlightedCageId.isNullOrBlank()) {
            val idx = data.cages.indexOfFirst { it.id == highlightedCageId }
            if (idx >= 0) {
                listState.animateScrollToItem(idx)
            }
        }
    }

    val ext = LocalAviBreedColors.current
    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                AvibreedTopBar(
                    title = "Cages & Housing",
                    subtitle = "${data.cages.size} cages",
                    onBack = onBack,
                    actions = {
                        if (onOpenQrScanner != null) {
                            IconButton(
                                onClick = onOpenQrScanner,
                                modifier = Modifier.testTag("cages_open_qr_scanner_btn")
                            ) {
                                Icon(Icons.Rounded.QrCodeScanner, contentDescription = "Scan Cage QR")
                            }
                        }
                    }
                )
            },
            floatingActionButton = {
                if (data.canManageBirds) {
                    FloatingActionButton(
                        shape = RoundedCornerShape(18.dp),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        onClick = { showCreate = true },
                        modifier = Modifier.testTag("add_cage_fab")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Cage")
                    }
                }
            }
        ) { innerPadding ->
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.widthIn(max = 820.dp).fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (data.cages.isEmpty()) {
                        item {
                            EmptyStateCard("No Cages Registered", "Add breeding cages, flights, or quarantine enclosures to track occupancy and cleaning.")
                        }
                    } else {
                        items(data.cages, key = { it.id }) { cage ->
                            val occupancy = BreedingAnalytics.resolveCageOccupancy(cage, data.birds, data.pairs)
                            val occupants = occupancy.totalBirds
                            val overcrowded = occupancy.totalCount > cage.capacity
                            val isHighlighted = !highlightedCageId.isNullOrBlank() && cage.id == highlightedCageId
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(
                                    width = if (isHighlighted) 2.dp else if (overcrowded) 1.dp else 0.75.dp,
                                    color = when {
                                        isHighlighted -> MaterialTheme.colorScheme.primary
                                        overcrowded -> ext.alert
                                        else -> ext.divider
                                    }
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = if (isHighlighted) 5.dp else 2.dp),
                                modifier = Modifier.fillMaxWidth().testTag("cage_card_${cage.id}")
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        PhotoThumbnail(cage.photoPath, cage.cageNumber, size = 48.dp)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${cage.cageNumber} • ${cage.sectionName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text("${cage.cageType} • ${cage.dimensionsCm.ifBlank { "Standard" }} • Nest Boxes: ${cage.nestBoxCount}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        StatusPill(
                                            "${occupancy.totalCount}/${cage.capacity}",
                                            if (overcrowded) PillTone.ALERT else PillTone.SUCCESS
                                        )
                                    }
                                    if (occupancy.assignedPairs.isNotEmpty()) {
                                        val pairText = occupancy.assignedPairs.joinToString(" · ") { p ->
                                            "${p.pairCode} (${p.maleLabel.ifBlank { "Male" }} × ${p.femaleLabel.ifBlank { "Female" }})"
                                        }
                                        Text(
                                            "Pair: $pairText",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    if (occupancy.singleBirds.isNotEmpty()) {
                                        val singleText = occupancy.singleBirds.take(3).joinToString(", ") { it.displayTitle() } +
                                            if (occupancy.singleBirds.size > 3) " +${occupancy.singleBirds.size - 3} more" else ""
                                        Text(
                                            "Single birds: $singleText",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (cage.quarantineZone) StatusPill("Quarantine Zone", PillTone.ALERT)
                                    if (cage.cleaningLogs.isNotEmpty()) {
                                        Text("Last Cleaned: ${cage.cleaningLogs.last()["date"]}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        if (data.canManageBirds) {
                                            OutlinedButton(
                                                shape = RoundedCornerShape(14.dp),
                                                onClick = {
                                                    val log = mapOf("date" to BreedingAnalytics.todayIso(), "note" to "Cleaned & disinfected")
                                                    onSaveCage(cage.copy(cleaningLogs = (cage.cleaningLogs + log).takeLast(200)))
                                                },
                                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                                            ) {
                                                Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Clean", fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                shape = RoundedCornerShape(14.dp),
                                                onClick = { editing = cage },
                                                modifier = Modifier.weight(0.8f).defaultMinSize(minHeight = 48.dp)
                                            ) {
                                                Text("Edit", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        OutlinedButton(
                                            shape = RoundedCornerShape(14.dp),
                                            onClick = {
                                                ReportExporter.exportCageLabelPdf(
                                                    context = context,
                                                    aviary = data.activeAviary ?: Aviary(name = "AVIBREED"),
                                                    cage = cage,
                                                    occupants = occupants,
                                                    assignedPairs = occupancy.assignedPairs
                                                )
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("print_cage_qr_${cage.id}")
                                        ) {
                                            Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Print QR", fontWeight = FontWeight.Bold)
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

    if (showCreate || editing != null) {
        val initial = editing
        var number by remember(initial) { mutableStateOf(initial?.cageNumber ?: "C-${data.cages.size + 1}") }
        var section by remember(initial) { mutableStateOf(initial?.sectionName ?: "Main Aviary") }
        var type by remember(initial) { mutableStateOf(initial?.cageType ?: "Breeding Cage") }
        var dims by remember(initial) { mutableStateOf(initial?.dimensionsCm ?: "80x50x50 cm") }
        var cap by remember(initial) { mutableStateOf(initial?.capacity?.toString() ?: "2") }
        var nests by remember(initial) { mutableStateOf(initial?.nestBoxCount?.toString() ?: "1") }
        var quarantine by remember(initial) { mutableStateOf(initial?.quarantineZone ?: false) }
        var photo by remember(initial) { mutableStateOf(initial?.photoPath.orEmpty()) }

        FormDialog(
            title = if (initial == null) "Add Cage" else "Edit ${initial.cageNumber}",
            onDismiss = { showCreate = false; editing = null },
            saveEnabled = number.isNotBlank(),
            onSave = {
                onSaveCage(
                    (initial ?: Cage()).copy(
                        cageNumber = number.trim(),
                        sectionName = section.trim(),
                        cageType = type,
                        dimensionsCm = dims.trim(),
                        capacity = cap.toLongOrNull() ?: 2L,
                        nestBoxCount = nests.toLongOrNull() ?: 1L,
                        quarantineZone = quarantine,
                        photoPath = photo
                    )
                )
                showCreate = false
                editing = null
            }
        ) {
            OutlinedTextField(value = number, onValueChange = { number = it }, label = { Text("Cage Number *") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = section, onValueChange = { section = it }, label = { Text("Aviary Section") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            DropdownSelector("Cage Type", type, listOf("Breeding Cage", "Flight Aviary", "Nursery / Weaning", "Quarantine Cage", "Hospital Cage"), onSelect = { type = it })
            OutlinedTextField(value = dims, onValueChange = { dims = it }, label = { Text("Dimensions") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = cap, onValueChange = { cap = it }, label = { Text("Bird Capacity") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.weight(1f))
                OutlinedTextField(value = nests, onValueChange = { nests = it }, label = { Text("Nest Boxes") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.weight(1f))
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Quarantine / Isolation Zone")
                Switch(checked = quarantine, onCheckedChange = { quarantine = it })
            }
            PhotoPickerRow(listOfNotNull(photo.takeIf { it.isNotBlank() }), { photo = it }, { photo = "" }, "Cage Photo")
        }
    }
}

@Composable
fun InventoryScreen(
    data: AviaryWorkspaceData,
    onBack: () -> Unit,
    onSaveItem: (InventoryItem) -> Unit,
    onSaveSupplier: (Supplier) -> Unit,
) {
    var showAddItem by remember { mutableStateOf(false) }
    var showAddSupplier by remember { mutableStateOf(false) }
    var consumeItem by remember { mutableStateOf<InventoryItem?>(null) }

    val totalValuation = data.inventory.sumOf { it.totalValue }

    val ext = LocalAviBreedColors.current
    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                AvibreedTopBar(
                    title = "Feed & Inventory",
                    subtitle = "Stock Value: ${BreedingAnalytics.formatCurrency(totalValuation, data.currencyCode)}",
                    onBack = onBack,
                    actions = {
                        if (data.canManageBirds) {
                            IconButton(onClick = { showAddSupplier = true }) {
                                Icon(Icons.Rounded.LocalShipping, contentDescription = "Add Supplier", tint = Color.White)
                            }
                        }
                    }
                )
            },
            floatingActionButton = {
                if (data.canManageBirds) {
                    FloatingActionButton(
                        shape = RoundedCornerShape(18.dp),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        onClick = { showAddItem = true },
                        modifier = Modifier.testTag("add_inventory_fab")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Inventory Item")
                    }
                }
            }
        ) { innerPadding ->
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.widthIn(max = 820.dp).fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (data.inventory.isEmpty()) {
                        item {
                            EmptyStateCard("Inventory Empty", "Track seeds, pellets, hand-feeding formula, supplements, medicines, and suppliers.")
                        }
                    } else {
                        items(data.inventory, key = { it.id }) { item ->
                            val forecast = BreedingAnalytics.feedForecast(item)
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(if (item.isLowStock) 1.dp else 0.75.dp, if (item.isLowStock) ext.alert else ext.divider),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${item.productName} (${item.category})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(
                                                "Qty: ${item.quantity} ${item.unit} • Value: ${BreedingAnalytics.formatCurrency(item.totalValue, data.currencyCode)} • Supplier: ${item.supplierName.ifBlank { "—" }}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        StatusPill(if (item.isLowStock) "Low Stock" else "In Stock", if (item.isLowStock) PillTone.ALERT else PillTone.SUCCESS)
                                    }
                                    if (item.expiryDate.isNotBlank()) {
                                        Text("Expires: ${item.expiryDate}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (forecast.dailyUsage > 0) {
                                        Text(
                                            "Usage: ${"%.2f".format(forecast.dailyUsage)}/day • ${"%.1f".format(forecast.weeklyUsage)}/wk • Est. ${forecast.estimatedDaysRemaining ?: "?"} days left",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    if (data.canManageBirds) {
                                        OutlinedButton(shape = RoundedCornerShape(14.dp), onClick = { consumeItem = item }, modifier = Modifier.fillMaxWidth()) {
                                            Text("Record Usage / Restock")
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (data.suppliers.isNotEmpty()) {
                        item { SectionHeader("Suppliers (${data.suppliers.size})") }
                        items(data.suppliers, key = { "sup_${it.id}" }) { sup ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(0.75.dp, ext.divider),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(sup.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${sup.phone} • ${sup.location}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddItem) {
        var category by remember { mutableStateOf("Bird seeds") }
        var name by remember { mutableStateOf("") }
        var qty by remember { mutableStateOf("10") }
        var unit by remember { mutableStateOf("kg") }
        var price by remember { mutableStateOf("5") }
        var minStock by remember { mutableStateOf("2") }
        var expiry by remember { mutableStateOf("") }
        var supName by remember { mutableStateOf(data.suppliers.firstOrNull()?.name.orEmpty()) }
        FormDialog(
            title = "Add Inventory Item",
            onDismiss = { showAddItem = false },
            saveEnabled = name.isNotBlank(),
            onSave = {
                val sup = data.suppliers.firstOrNull { it.name == supName }
                onSaveItem(
                    InventoryItem(
                        category = category,
                        productName = name.trim(),
                        quantity = qty.toDoubleOrNull() ?: 0.0,
                        unit = unit.trim(),
                        unitPrice = price.toDoubleOrNull() ?: 0.0,
                        minStockLevel = minStock.toDoubleOrNull() ?: 1.0,
                        purchaseDate = BreedingAnalytics.todayIso(),
                        expiryDate = expiry.trim(),
                        supplierId = sup?.id.orEmpty(),
                        supplierName = sup?.name ?: supName.trim()
                    )
                )
                showAddItem = false
            }
        ) {
            DropdownSelector("Category", category, listOf("Bird seeds", "Pellets", "Supplements", "Hand-feeding formula", "Medicines", "Nesting material", "Cages", "Other equipment"), onSelect = { category = it })
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name *") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("Quantity") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.weight(1f))
                OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unit") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Unit Price") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.weight(1f))
                OutlinedTextField(value = minStock, onValueChange = { minStock = it }, label = { Text("Min Alert Level") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.weight(1f))
            }
            DatePickerField(label = "Expiry Date (Optional)", value = expiry, onDateSelected = { expiry = it }, optional = true, modifier = Modifier.fillMaxWidth())
            if (data.suppliers.isNotEmpty()) {
                DropdownSelector("Supplier", supName, data.suppliers.map { it.name }, onSelect = { supName = it })
            }
        }
    }

    if (showAddSupplier) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var location by remember { mutableStateOf("") }
        FormDialog(
            title = "Add Supplier",
            onDismiss = { showAddSupplier = false },
            saveEnabled = name.isNotBlank(),
            onSave = {
                onSaveSupplier(Supplier(name = name.trim(), phone = phone.trim(), location = location.trim()))
                showAddSupplier = false
            }
        ) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Supplier Name *") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
        }
    }

    if (consumeItem != null) {
        val item = consumeItem!!
        var usedQty by remember { mutableStateOf("1") }
        var restockQty by remember { mutableStateOf("0") }
        FormDialog(
            title = "Update Stock (${item.productName})",
            onDismiss = { consumeItem = null },
            onSave = {
                val u = usedQty.toDoubleOrNull() ?: 0.0
                val r = restockQty.toDoubleOrNull() ?: 0.0
                val newQty = (item.quantity - u + r).coerceAtLeast(0.0)
                val newLogs = if (u > 0) item.consumptionLogs + mapOf("date" to BreedingAnalytics.todayIso(), "quantity" to u.toString()) else item.consumptionLogs
                onSaveItem(item.copy(quantity = newQty, consumptionLogs = newLogs.takeLast(300)))
                consumeItem = null
            }
        ) {
            OutlinedTextField(value = usedQty, onValueChange = { usedQty = it }, label = { Text("Daily / Batch Usage (${item.unit})") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = restockQty, onValueChange = { restockQty = it }, label = { Text("Restock Added (${item.unit})") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun HealthScreen(
    data: AviaryWorkspaceData,
    onBack: () -> Unit,
    onSaveHealthRecord: (HealthRecord, Boolean) -> Unit,
) {
    var showCreate by remember { mutableStateOf(false) }

    val ext = LocalAviBreedColors.current
    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                AvibreedTopBar(
                    title = "Health & Quarantine",
                    subtitle = "${data.metrics.quarantinedCount} quarantined • ${data.healthRecords.size} records",
                    onBack = onBack
                )
            },
            floatingActionButton = {
                if (data.canManageHealth) {
                    FloatingActionButton(
                        shape = RoundedCornerShape(18.dp),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        onClick = { showCreate = true },
                        modifier = Modifier.testTag("add_health_fab")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Log Health Record")
                    }
                }
            }
        ) { innerPadding ->
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.widthIn(max = 820.dp).fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (data.metrics.mortalityCauses.isNotEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = ext.alertContainer),
                                border = BorderStroke(0.75.dp, ext.alert.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Mortality Analytics", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ext.alert)
                                    data.metrics.mortalityCauses.forEach { (cause, cnt) ->
                                        Text("• $cause: $cnt", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                    if (data.healthRecords.isEmpty()) {
                        item {
                            EmptyStateCard("No Health Logs", "Record checkups, vet instructions, vaccinations, quarantine moves, and medical expenses.")
                        }
                    } else {
                        items(data.healthRecords, key = { it.id }) { hr ->
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(0.75.dp, ext.divider),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("${hr.subjectLabel} (${hr.recordDate})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        StatusPill(if (hr.quarantined) "Quarantined" else hr.recoveryStatus, toneForStatus(if (hr.quarantined) "Quarantined" else hr.recoveryStatus))
                                    }
                                    if (hr.symptoms.isNotBlank()) Text("Symptoms: ${hr.symptoms}", style = MaterialTheme.typography.bodySmall)
                                    if (hr.diagnosis.isNotBlank()) Text("Diagnosis: ${hr.diagnosis}", style = MaterialTheme.typography.bodySmall)
                                    if (hr.medication.isNotBlank()) Text("Medication (Vet ${hr.vetName}): ${hr.medication} — ${hr.dosageInstructions}", style = MaterialTheme.typography.bodySmall)
                                    if (hr.followUpDate.isNotBlank()) Text("Follow-up: ${hr.followUpDate}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        val birdChoices = data.birds.map { it.id to it.displayTitle() }
        var selectedLabel by remember { mutableStateOf(birdChoices.firstOrNull()?.second.orEmpty()) }
        var symptoms by remember { mutableStateOf("") }
        var diagnosis by remember { mutableStateOf("") }
        var vetName by remember { mutableStateOf("") }
        var medication by remember { mutableStateOf("") }
        var dosage by remember { mutableStateOf("") }
        var vaccination by remember { mutableStateOf("") }
        var followUp by remember { mutableStateOf("") }
        var recovery by remember { mutableStateOf("Under Observation") }
        var quarantined by remember { mutableStateOf(false) }
        var isolationCageName by remember { mutableStateOf(data.cages.firstOrNull { it.quarantineZone }?.cageNumber ?: data.cages.firstOrNull()?.cageNumber.orEmpty()) }
        var expense by remember { mutableStateOf("0") }
        var autoExpense by remember { mutableStateOf(true) }

        FormDialog(
            title = "Log Health / Vet Record",
            onDismiss = { showCreate = false },
            saveEnabled = birdChoices.isNotEmpty() && (symptoms.isNotBlank() || diagnosis.isNotBlank() || vaccination.isNotBlank()),
            onSave = {
                val (id, label) = birdChoices.first { it.second == selectedLabel }
                val isoCage = if (quarantined) data.cages.firstOrNull { it.cageNumber == isolationCageName } else null
                onSaveHealthRecord(
                    HealthRecord(
                        subjectId = id,
                        subjectType = "Bird",
                        subjectLabel = label,
                        recordDate = BreedingAnalytics.todayIso(),
                        symptoms = symptoms.trim(),
                        diagnosis = diagnosis.trim(),
                        vetName = vetName.trim(),
                        medication = medication.trim(),
                        dosageInstructions = dosage.trim(),
                        vaccination = vaccination.trim(),
                        followUpDate = followUp.trim(),
                        quarantined = quarantined,
                        isolationCageId = isoCage?.id.orEmpty(),
                        recoveryStatus = recovery,
                        medicalExpense = expense.toDoubleOrNull() ?: 0.0
                    ),
                    autoExpense
                )
                showCreate = false
            }
        ) {
            if (birdChoices.isEmpty()) {
                Text("Register a bird first.", style = MaterialTheme.typography.bodySmall)
            } else {
                DropdownSelector("Bird *", selectedLabel, birdChoices.map { it.second }, onSelect = { selectedLabel = it })
                OutlinedTextField(value = symptoms, onValueChange = { symptoms = it }, label = { Text("Symptoms") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = diagnosis, onValueChange = { diagnosis = it }, label = { Text("Diagnosis") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = vetName, onValueChange = { vetName = it }, label = { Text("Veterinarian Name") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = medication, onValueChange = { medication = it }, label = { Text("Vet-Prescribed Medication") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = dosage, onValueChange = { dosage = it }, label = { Text("Dosage Instructions") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = vaccination, onValueChange = { vaccination = it }, label = { Text("Vaccination") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                DatePickerField(label = "Follow-up Date (Optional)", value = followUp, onDateSelected = { followUp = it }, optional = true, modifier = Modifier.fillMaxWidth())
                DropdownSelector("Recovery Status", recovery, listOf("Under Observation", "In Treatment", "Critical", "Recovered"), onSelect = { recovery = it })
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Move to Quarantine")
                    Switch(checked = quarantined, onCheckedChange = { quarantined = it })
                }
                if (quarantined && data.cages.isNotEmpty()) {
                    DropdownSelector("Isolation Cage", isolationCageName, data.cages.map { it.cageNumber }, onSelect = { isolationCageName = it })
                }
                OutlinedTextField(value = expense, onValueChange = { expense = it }, label = { Text("Medical Expense (${data.currencyCode})") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = autoExpense, onCheckedChange = { autoExpense = it })
                    Text("Also log to Financial Expenses", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
