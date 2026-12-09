package com.example.ui.breeding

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Chick
import com.example.domain.BreedingAnalytics
import com.example.ui.components.AviBreedGradientBackground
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
import com.example.ui.theme.LocalAviBreedColors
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
    onOpenChickDetail: (String) -> Unit = {},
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
    var promotingChick by remember { mutableStateOf<Chick?>(null) }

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

    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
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
                    AnimatedVisibility(
                        visible = showFilters,
                        enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)) + fadeIn(tween(200)),
                        exit = shrinkVertically(tween(180)) + fadeOut(tween(150))
                    ) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("All", "Newly Hatched", "Growing", "Weaning", "Juvenile", "Sold", "Deceased").forEach { st ->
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
                        val canPromote = data.canManageBreeding && chick.adultBirdId.isBlank() && chick.status !in listOf("Deceased", "Sold", "Adult")
                        ChickNurseryCard(
                            chick = chick,
                            useMetric = data.useMetricUnits,
                            canPromote = canPromote,
                            onPromoteClick = { promotingChick = chick },
                            onClick = { onOpenChickDetail(chick.id) }
                        )
                    }
                }
            }
        }
    }
    }

    if (promotingChick != null) {
        val target = promotingChick!!
        var birdCode by remember(target.id) { mutableStateOf(target.chickCode) }
        var cageLabel by remember(target.id) { mutableStateOf(data.cages.firstOrNull()?.cageNumber.orEmpty()) }
        var price by remember { mutableStateOf("0") }
        FormDialog(
            title = "Move ${target.chickCode} to Bird Registry",
            saveLabel = "Move to Birds",
            onDismiss = { promotingChick = null },
            saveEnabled = birdCode.isNotBlank(),
            onSave = {
                val cage = data.cages.firstOrNull { it.cageNumber == cageLabel }
                onPromoteChick(
                    target,
                    birdCode.trim().ifBlank { target.chickCode },
                    cage?.id.orEmpty(),
                    cage?.cageNumber ?: cageLabel,
                    price.toDoubleOrNull() ?: 0.0
                )
                promotingChick = null
            }
        ) {
            OutlinedTextField(
                value = birdCode,
                onValueChange = { birdCode = it },
                label = { Text("Adult Bird Code *") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("promote_bird_code_input")
            )
            if (data.cages.isNotEmpty()) {
                DropdownSelector(
                    label = "Assign Cage",
                    selectedValue = cageLabel.ifBlank { data.cages.first().cageNumber },
                    options = data.cages.map { it.cageNumber },
                    onSelect = { cageLabel = it }
                )
            }
            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text("Selling Price (${data.currencyCode})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("promote_price_input")
            )
        }
    }

    if (showCreateChick) {
        val defaultSpecies = data.species.firstOrNull()
        var chickCode by remember { mutableStateOf("CHICK ${data.chicks.size + 1}") }
        var speciesName by remember { mutableStateOf(defaultSpecies?.name.orEmpty()) }
        var hatchDate by remember { mutableStateOf(BreedingAnalytics.todayIso()) }
        var ring by remember { mutableStateOf("") }
        var selectedPairCode by remember { mutableStateOf(data.pairs.firstOrNull()?.pairCode ?: "None") }
        var rearingMode by remember { mutableStateOf("Parent Raised") }
        FormDialog(
            title = "Register Nursery Chick",
            onDismiss = { showCreateChick = false },
            saveEnabled = chickCode.isNotBlank() && speciesName.isNotBlank(),
            onSave = {
                val sp = data.species.firstOrNull { it.name == speciesName }
                val pair = data.pairs.firstOrNull { it.pairCode == selectedPairCode }
                onSaveChick(
                    Chick(
                        chickCode = chickCode.trim(),
                        speciesId = sp?.id ?: defaultSpecies?.id.orEmpty(),
                        speciesName = speciesName,
                        pairId = pair?.id.orEmpty(),
                        fatherId = pair?.maleBirdId.orEmpty(),
                        motherId = pair?.femaleBirdId.orEmpty(),
                        fatherName = pair?.maleLabel.orEmpty(),
                        motherName = pair?.femaleLabel.orEmpty(),
                        hatchDate = hatchDate.trim(),
                        ringNumber = ring.trim(),
                        feedingSchedule = if (rearingMode == "Hand Feeding") "Hand feeding formula" else "Parent raised",
                        status = if (rearingMode == "Hand Feeding") "Hand Feeding" else "Newly Hatched"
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
            DropdownSelector("Rearing Mode", rearingMode, listOf("Parent Raised", "Hand Feeding"), onSelect = { rearingMode = it })
            DatePickerField(label = "Hatch Date", value = hatchDate, onDateSelected = { hatchDate = it })
            OutlinedTextField(value = ring, onValueChange = { ring = it }, label = { Text("Ring Number (Optional)") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun ChickNurseryCard(
    chick: Chick,
    useMetric: Boolean,
    canPromote: Boolean = false,
    onPromoteClick: () -> Unit = {},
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
    val speciesSubtitle = chick.speciesName

    val ext = LocalAviBreedColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, ext.divider),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("chick_card_${chick.id}")
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (chick.adultBirdId.isNotBlank()) {
                        StatusPill("In Birds", toneForStatus("available"))
                    } else {
                        StatusPill(chick.status, toneForStatus(chick.status))
                    }
                    Icon(
                        Icons.Rounded.ArrowOutward,
                        contentDescription = "Open Chick Details",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
                if (canPromote) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .clickable(onClick = onPromoteClick)
                            .testTag("chick_move_to_birds_${chick.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Upgrade,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Move to Birds",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
