package com.example.ui.breeding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Chick
import com.example.domain.BreedingAnalytics
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.CuteBabyChickAvatar
import com.example.ui.components.DatePickerField
import com.example.ui.components.DropdownSelector
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FormDialog
import com.example.ui.components.HeaderCircleButton
import com.example.ui.components.InteractiveGrowthCurveChart
import com.example.ui.components.MinimalScreenHeader
import com.example.ui.components.PhotoPickerRow
import com.example.ui.components.PhotoThumbnail
import com.example.ui.components.SearchWithTuneBar
import com.example.ui.components.StatusPill
import com.example.ui.components.avibreedFieldColors
import com.example.ui.components.toneForStatus
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.MutedInk
import com.example.ui.theme.PinkFemaleRose
import com.example.ui.theme.SkyMaleBlue
import com.example.viewmodel.AviaryWorkspaceData

@Composable
fun ChicksScreen(
    data: AviaryWorkspaceData,
    onOpenProfile: (() -> Unit)? = null,
    onOpenShowcase: (() -> Unit)? = null,
    onOpenNotifications: (() -> Unit)? = null,
    onSaveChick: (Chick) -> Unit,
    onPromoteChick: (Chick, String, String, String, Double) -> Unit,
) {
    val s = LocalAppStrings.current
    val alertBadgeCount = remember(data.notifications, data.incomingTransfers) {
        data.notifications.count { !it.read } + data.incomingTransfers.count { it.status == "Pending" }
    }
    var search by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("All") }
    var seasonFilter by remember { mutableStateOf("2026") }
    var showFilters by remember { mutableStateOf(false) }
    var showSeasonMenu by remember { mutableStateOf(false) }

    var showCreateChick by remember { mutableStateOf(false) }
    var selectedChickDetail by remember { mutableStateOf<Chick?>(null) }
    var weighChick by remember { mutableStateOf<Chick?>(null) }
    var editChick by remember { mutableStateOf<Chick?>(null) }
    var promoteTarget by remember { mutableStateOf<Chick?>(null) }

    val availableSeasons = remember(data.chicks) {
        val years = data.chicks.mapNotNull { it.hatchDate.take(4).takeIf { y -> y.length == 4 } }.distinct().sortedDescending()
        (listOf("All", "2026") + years).distinct()
    }

    val filteredChicks = remember(data.chicks, search, statusFilter, seasonFilter) {
        val q = search.trim().lowercase()
        data.chicks.filter { ch ->
            val matchQ = q.isBlank() ||
                ch.chickCode.lowercase().contains(q) ||
                ch.speciesName.lowercase().contains(q) ||
                ch.ringNumber.lowercase().contains(q)
            val matchStatus = statusFilter == "All" || ch.status == statusFilter
            val matchSeason = seasonFilter == "All" || ch.hatchDate.isBlank() || ch.hatchDate.startsWith(seasonFilter)
            matchQ && matchStatus && matchSeason
        }.sortedByDescending { it.createdAt?.seconds ?: 0L }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize()
        ) {
            MinimalScreenHeader(
                title = s.chicks,
                leftAction = if (onOpenProfile != null) ({
                    HeaderCircleButton(
                        icon = Icons.Rounded.Person,
                        contentDescription = "Profile & Mode Settings",
                        onClick = onOpenProfile,
                        testTag = "simple_mode_profile_btn"
                    )
                }) else null,
                rightActions = {
                    if (onOpenShowcase != null) {
                        HeaderCircleButton(
                            icon = Icons.Rounded.Storefront,
                            contentDescription = "Aviary Showcase",
                            onClick = onOpenShowcase,
                            testTag = "simple_mode_showcase_btn"
                        )
                    }
                    if (onOpenNotifications != null) {
                        Box {
                            HeaderCircleButton(
                                icon = Icons.Rounded.Notifications,
                                contentDescription = "Notifications & Bird Transfers",
                                onClick = onOpenNotifications,
                                testTag = "simple_mode_notifications_btn"
                            )
                            if (alertBadgeCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.error)
                                )
                            }
                        }
                    }
                    if (data.canManageBreeding) {
                        HeaderCircleButton(
                            icon = Icons.Rounded.Add,
                            contentDescription = "Add Chick",
                            onClick = { showCreateChick = true },
                            testTag = "add_chick_btn"
                        )
                    }
                }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SearchWithTuneBar(
                        query = search,
                        onQueryChange = { search = it },
                        placeholder = "Search by name or ring...",
                        tuneActive = showFilters || statusFilter != "All",
                        onTuneClick = { showFilters = !showFilters }
                    )
                }

                item {
                    AnimatedVisibility(visible = showFilters) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("All", "Newly Hatched", "Growing", "Weaned", "Juvenile", "Sold", "Deceased").forEach { st ->
                                FilterChip(selected = statusFilter == st, onClick = { statusFilter = st }, label = { Text(st) })
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(3.5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)))
                            )
                            Spacer(Modifier.height(6.dp))
                            Text("${filteredChicks.size} ${s.chicks}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                        Box {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { showSeasonMenu = true }.padding(4.dp)
                            ) {
                                Text("Season · $seasonFilter", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                            DropdownMenu(expanded = showSeasonMenu, onDismissRequest = { showSeasonMenu = false }) {
                                availableSeasons.forEach { s ->
                                    DropdownMenuItem(
                                        text = { Text(if (s == "All") "All Seasons" else "Season · $s") },
                                        onClick = { seasonFilter = s; showSeasonMenu = false }
                                    )
                                }
                            }
                        }
                    }
                }

                if (filteredChicks.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No Chicks Yet",
                            subtitle = "Hatch an egg in Pairs → Clutches & Eggs or register a nursery chick directly.",
                            buttonLabel = if (data.canManageBreeding) "Add Chick" else null,
                            onButtonClick = if (data.canManageBreeding) ({ showCreateChick = true }) else null
                        )
                    }
                } else {
                    items(filteredChicks, key = { it.id }) { chick ->
                        ChickNurseryCard(
                            chick = chick,
                            useMetric = data.useMetricUnits,
                            onClick = { selectedChickDetail = chick }
                        )
                    }
                }
            }
        }
    }

    if (selectedChickDetail != null) {
        val chick = selectedChickDetail!!
        val growthPoints = chick.growthLogs.mapNotNull { log ->
            val d = log["date"].orEmpty()
            val w = log["weight"]?.toFloatOrNull() ?: return@mapNotNull null
            d to w
        }
        AlertDialog(
            onDismissRequest = { selectedChickDetail = null },
            title = { Text("${chick.chickCode} • ${chick.speciesName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatusPill(chick.status, toneForStatus(chick.status))
                    Text(
                        "Hatched: ${chick.hatchDate} • Weight: ${BreedingAnalytics.formatWeight(chick.currentWeightGrams, data.useMetricUnits)}\nRing: ${chick.ringNumber.ifBlank { "No ring" }} • Sex: ${chick.gender}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (growthPoints.isNotEmpty()) {
                        InteractiveGrowthCurveChart(
                            title = "Weight Growth Curve",
                            points = growthPoints,
                            unitLabel = if (data.useMetricUnits) "g" else "g"
                        )
                    }
                    if (data.canManageBreeding) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    selectedChickDetail = null
                                    weighChick = chick
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.MonitorWeight, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Weigh")
                            }
                            OutlinedButton(
                                onClick = {
                                    selectedChickDetail = null
                                    editChick = chick
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Update")
                            }
                        }
                        if (chick.adultBirdId.isBlank() && chick.status != "Deceased" && chick.status != "Sold") {
                            Button(
                                onClick = {
                                    selectedChickDetail = null
                                    promoteTarget = chick
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.Upgrade, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Graduate to Bird Registry")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedChickDetail = null }) { Text("Close") }
            }
        )
    }

    if (showCreateChick) {
        val defaultSpecies = data.species.firstOrNull()
        var chickCode by remember { mutableStateOf("CHICK ${data.chicks.size + 1}") }
        var speciesName by remember { mutableStateOf(defaultSpecies?.name.orEmpty()) }
        var hatchDate by remember { mutableStateOf(BreedingAnalytics.todayIso()) }
        var weight by remember { mutableStateOf("3.5") }
        var ring by remember { mutableStateOf("") }
        var selectedPairCode by remember { mutableStateOf(data.pairs.firstOrNull()?.pairCode ?: "None") }
        FormDialog(
            title = "Register Nursery Chick",
            onDismiss = { showCreateChick = false },
            saveEnabled = chickCode.isNotBlank() && speciesName.isNotBlank(),
            onSave = {
                val sp = data.species.firstOrNull { it.name == speciesName }
                val pair = data.pairs.firstOrNull { it.pairCode == selectedPairCode }
                val w = weight.toDoubleOrNull() ?: 0.0
                onSaveChick(
                    Chick(
                        chickCode = chickCode.trim(),
                        speciesId = sp?.id ?: defaultSpecies?.id.orEmpty(),
                        speciesName = speciesName,
                        pairId = pair?.id.orEmpty(),
                        fatherId = pair?.maleBirdId.orEmpty(),
                        motherId = pair?.femaleBirdId.orEmpty(),
                        hatchDate = hatchDate.trim(),
                        ringNumber = ring.trim(),
                        birthWeightGrams = w,
                        currentWeightGrams = w,
                        growthLogs = if (w > 0) listOf(mapOf("date" to hatchDate.trim(), "weight" to w.toString(), "note" to "Initial log")) else emptyList(),
                        status = "Newly Hatched"
                    )
                )
                showCreateChick = false
            }
        ) {
            OutlinedTextField(value = chickCode, onValueChange = { chickCode = it }, label = { Text("Chick Name / Code *") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            if (data.species.isNotEmpty()) {
                DropdownSelector("Species *", speciesName, data.species.map { it.name }, onSelect = { speciesName = it })
            }
            if (data.pairs.isNotEmpty()) {
                DropdownSelector("Parent Pair", selectedPairCode, listOf("None") + data.pairs.map { it.pairCode }, onSelect = { selectedPairCode = it })
            }
            DatePickerField(label = "Hatch Date", value = hatchDate, onDateSelected = { hatchDate = it })
            OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight (grams)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = ring, onValueChange = { ring = it }, label = { Text("Ring Number (Optional)") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
        }
    }

    if (weighChick != null) {
        val chick = weighChick!!
        var date by remember { mutableStateOf(BreedingAnalytics.todayIso()) }
        var weight by remember { mutableStateOf(chick.currentWeightGrams.toString()) }
        var note by remember { mutableStateOf("Routine weigh-in") }
        FormDialog(
            title = "Log Weight (${chick.chickCode})",
            onDismiss = { weighChick = null },
            onSave = {
                val w = weight.toDoubleOrNull() ?: chick.currentWeightGrams
                val entry = mapOf("date" to date, "weight" to w.toString(), "note" to note)
                onSaveChick(
                    chick.copy(
                        currentWeightGrams = w,
                        growthLogs = (chick.growthLogs + entry).takeLast(300),
                        status = if (chick.status == "Newly Hatched") "Growing" else chick.status
                    )
                )
                weighChick = null
            }
        ) {
            DatePickerField(label = "Weigh Date", value = date, onDateSelected = { date = it })
            OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight (grams)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
        }
    }

    if (editChick != null) {
        val chick = editChick!!
        var status by remember { mutableStateOf(chick.status) }
        var gender by remember { mutableStateOf(chick.gender) }
        var ring by remember { mutableStateOf(chick.ringNumber) }
        var weaning by remember { mutableStateOf(chick.weaningDate) }
        var schedule by remember { mutableStateOf(chick.feedingSchedule) }
        var mortalityReason by remember { mutableStateOf(chick.mortalityReason) }
        var photos by remember { mutableStateOf(chick.photoPaths) }
        FormDialog(
            title = "Update Chick ${chick.chickCode}",
            onDismiss = { editChick = null },
            onSave = {
                onSaveChick(
                    chick.copy(
                        status = status,
                        gender = gender,
                        ringNumber = ring,
                        weaningDate = weaning,
                        feedingSchedule = schedule,
                        mortalityReason = mortalityReason,
                        mortalityDate = if (status == "Deceased") chick.mortalityDate.ifBlank { BreedingAnalytics.todayIso() } else chick.mortalityDate,
                        photoPaths = photos
                    )
                )
                editChick = null
            }
        ) {
            DropdownSelector("Stage / Status", status, listOf("Newly Hatched", "Growing", "Weaned", "Juvenile", "Adult", "Sold", "Deceased"), onSelect = { status = it })
            DropdownSelector("Gender", gender, listOf("Unknown", "Male", "Female"), onSelect = { gender = it })
            OutlinedTextField(value = ring, onValueChange = { ring = it }, label = { Text("Ring Number") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            DatePickerField(label = "Weaning Date", value = weaning, onDateSelected = { weaning = it }, optional = true, placeholder = "Optional")
            OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Feeding Schedule") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            if (status == "Deceased") {
                OutlinedTextField(value = mortalityReason, onValueChange = { mortalityReason = it }, label = { Text("Mortality Reason") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            }
            PhotoPickerRow(photos, onAddPhoto = { photos = photos + it }, onRemovePhoto = { photos = photos - it })
        }
    }

    if (promoteTarget != null) {
        val chick = promoteTarget!!
        var birdCode by remember { mutableStateOf(chick.chickCode) }
        var cageLabel by remember { mutableStateOf(data.cages.firstOrNull()?.cageNumber.orEmpty()) }
        var price by remember { mutableStateOf("0") }
        FormDialog(
            title = "Graduate ${chick.chickCode} to Bird Registry",
            onDismiss = { promoteTarget = null },
            onSave = {
                val cage = data.cages.firstOrNull { it.cageNumber == cageLabel }
                onPromoteChick(chick, birdCode, cage?.id.orEmpty(), cage?.cageNumber ?: cageLabel, price.toDoubleOrNull() ?: 0.0)
                promoteTarget = null
            }
        ) {
            OutlinedTextField(value = birdCode, onValueChange = { birdCode = it }, label = { Text("Adult Bird Code") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            if (data.cages.isNotEmpty()) {
                DropdownSelector("Assign Cage", cageLabel, data.cages.map { it.cageNumber }, onSelect = { cageLabel = it })
            }
            OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Selling Price (${data.currencyCode})") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun ChickNurseryCard(
    chick: Chick,
    useMetric: Boolean,
    onClick: () -> Unit,
) {
    val (sexGlyph, sexColor) = when (chick.gender) {
        "Male" -> "♂" to SkyMaleBlue
        "Female" -> "♀" to PinkFemaleRose
        else -> "?" to MutedInk
    }
    val ageLabel = remember(chick.hatchDate) {
        val days = BreedingAnalytics.daysBetween(chick.hatchDate, BreedingAnalytics.todayIso()) ?: 0L
        if (days >= 30L) "${days / 30L}m" else "0m"
    }
    val firstPhoto = chick.photoPaths.firstOrNull().orEmpty()
    val speciesSubtitle = if (chick.currentWeightGrams > 0.0) {
        "${chick.speciesName} · ${BreedingAnalytics.formatWeight(chick.currentWeightGrams, useMetric)}"
    } else chick.speciesName

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("chick_card_${chick.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (firstPhoto.isNotBlank()) {
                PhotoThumbnail(
                    path = firstPhoto,
                    contentDescription = chick.chickCode,
                    size = 58.dp,
                    circle = true,
                    borderColor = MaterialTheme.colorScheme.primary
                )
            } else {
                CuteBabyChickAvatar(size = 58.dp, ringColor = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = chick.chickCode,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = sexGlyph,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = sexColor
                    )
                }
                Text(
                    text = speciesSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "# ${chick.ringNumber.ifBlank { "No ring" }}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text("|", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = ageLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                StatusPill(chick.status, toneForStatus(chick.status))
                Icon(
                    Icons.Rounded.ArrowOutward,
                    contentDescription = "Open Chick Details",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
