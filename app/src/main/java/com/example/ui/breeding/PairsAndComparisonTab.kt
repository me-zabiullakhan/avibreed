package com.example.ui.breeding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BreedingPair
import com.example.data.model.Egg
import com.example.domain.BreedingAnalytics
import com.example.domain.PedigreeAnalyzer
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.DatePickerField
import com.example.ui.components.DropdownSelector
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FormDialog
import com.example.ui.components.FormSectionCard
import com.example.ui.components.PhotoPickerRow
import com.example.ui.components.PhotoThumbnail
import com.example.ui.components.PillTone
import com.example.ui.components.SearchWithTuneBar
import com.example.ui.components.SectionHeader
import androidx.compose.ui.unit.sp
import com.example.ui.components.StatusPill
import com.example.ui.components.avibreedFieldColors
import com.example.ui.components.toneForStatus
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.FemalePurple
import com.example.ui.theme.FemalePurpleDark
import com.example.ui.theme.LocalAviBreedColors
import com.example.ui.theme.PinkFemaleRose
import com.example.ui.theme.SkyMaleBlue
import com.example.ui.theme.SkyMaleBlueDark
import com.example.ui.theme.isDarkTheme
import com.example.util.ReportExporter
import com.example.util.WeatherUiState
import com.example.viewmodel.AviaryWorkspaceData

@Composable
fun PairsAndComparisonTab(
    data: AviaryWorkspaceData,
    weatherState: WeatherUiState = WeatherUiState.Idle,
    useMetricUnits: Boolean = true,
    onRefreshLocationWeather: () -> Unit = {},
    onSearchWeatherCity: (String) -> Unit = {},
    showWeatherBanner: Boolean = false,
    showCreateDialogExternal: Boolean = false,
    onDismissCreateDialogExternal: () -> Unit = {},
    showCompareExternal: Boolean = false,
    onToggleCompareExternal: () -> Unit = {},
    onOpenClutchesTab: () -> Unit = {},
    onOpenPairDetail: (String) -> Unit = {},
    onSavePair: (BreedingPair) -> Unit,
    onUpdatePairStatus: (BreedingPair, String, String, String) -> Unit,
    onAddEggToPair: (BreedingPair, Egg) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    var showCreateLocal by remember { mutableStateOf(false) }
    val showCreate = showCreateLocal || showCreateDialogExternal
    var editingPair by remember { mutableStateOf<BreedingPair?>(null) }
    var statusDialogPair by remember { mutableStateOf<BreedingPair?>(null) }
    var selectedPairDetail by remember { mutableStateOf<BreedingPair?>(null) }
    var addEggPair by remember { mutableStateOf<BreedingPair?>(null) }

    var search by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("All pairs") }
    var showStatusMenu by remember { mutableStateOf(false) }

    val filteredPairs = remember(data.pairs, search, statusFilter) {
        val q = search.trim().lowercase()
        val activeSet = setOf("Newly Paired", "Nesting", "Egg Laying", "Incubating", "Hatching", "Feeding Chicks", "Breeding", "Bonding")
        data.pairs.filter { pair ->
            val matchQ = q.isBlank() ||
                pair.pairCode.lowercase().contains(q) ||
                pair.maleLabel.lowercase().contains(q) ||
                pair.femaleLabel.lowercase().contains(q) ||
                pair.speciesName.lowercase().contains(q) ||
                pair.nestBoxCode.lowercase().contains(q) ||
                pair.cageLabel.lowercase().contains(q)
            val matchStatus = when (statusFilter) {
                "All pairs" -> true
                "Active" -> pair.status in activeSet
                "Not breeding" -> pair.status in listOf("Not Paired", "Not Breeding", "Newly Paired", "Resting", "Separated", "Retired")
                else -> pair.status == statusFilter
            }
            matchQ && matchStatus
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Pairs Summary Cards with 28sp bold KPI numbers
        item {
            val ext = LocalAviBreedColors.current
            val activeCount = data.pairs.count {
                it.status in setOf("Newly Paired", "Nesting", "Egg Laying", "Incubating", "Hatching", "Feeding Chicks", "Breeding", "Bonding")
            }
            val eggsCount = data.metrics.totalEggs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PairsSummaryPillCard(
                    value = data.pairs.size.toString(),
                    label = "Total Pairs",
                    accentColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                PairsSummaryPillCard(
                    value = activeCount.toString(),
                    label = "Active",
                    accentColor = ext.accent,
                    modifier = Modifier.weight(1f)
                )
                PairsSummaryPillCard(
                    value = eggsCount.toString(),
                    label = "Total Eggs",
                    accentColor = MaterialTheme.colorScheme.primary,
                    onClick = onOpenClutchesTab,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            SearchWithTuneBar(
                query = search,
                onQueryChange = { search = it },
                placeholder = "Search by name, ring or box...",
                tuneActive = showCompareExternal,
                onTuneClick = onToggleCompareExternal,
                tuneContentDescription = "Toggle Pair Rankings"
            )
        }

        if (showCompareExternal) {
            item { SectionHeader("Productive Pair Rankings") }
            if (data.metrics.pairRankings.isEmpty()) {
                item {
                    EmptyStateCard("No Pairs to Compare", "Create breeding pairs and clutches to rank fertility, hatch rate, and chick survival.")
                }
            } else {
                items(data.metrics.pairRankings, key = { "rank_${it.pair.id}" }) { rank ->
                    val ext = LocalAviBreedColors.current
                    val isDark = isDarkTheme()
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .padding(top = 5.dp, start = 2.dp, end = 2.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.30f else 0.16f))
                        )
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 5.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${rank.pair.pairCode} • ${rank.pair.speciesName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    StatusPill("Score ${rank.productivityScore.toInt()}", PillTone.PRIMARY)
                                }
                                Text("${rank.pair.maleLabel} × ${rank.pair.femaleLabel}", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    "Clutches: ${rank.clutches} • Eggs: ${rank.totalEggs} • Fertility: ${"%.0f".format(rank.fertilityPct)}% • Hatch: ${"%.0f".format(rank.hatchPct)}% • Surviving Chicks: ${rank.survivingChicks}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    "Revenue: ${BreedingAnalytics.formatCurrency(rank.revenue, data.currencyCode)} • Expenses: ${BreedingAnalytics.formatCurrency(rank.expenses, data.currencyCode)}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .width(32.dp)
                                .height(4.5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)))
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "${filteredPairs.size} Pairs",
                            fontSize = 26.sp,
                            lineHeight = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Box {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { showStatusMenu = true }.padding(4.dp)
                        ) {
                            Text(statusFilter, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                        DropdownMenu(expanded = showStatusMenu, onDismissRequest = { showStatusMenu = false }) {
                            listOf("All pairs", "Active", "Not breeding", "Resting", "Separated").forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt) },
                                    onClick = { statusFilter = opt; showStatusMenu = false }
                                )
                            }
                        }
                    }
                }
            }

            if (filteredPairs.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No Breeding Pairs Yet",
                        subtitle = "Pair a male and female bird with duplicate-pairing and pedigree inbreeding guards.",
                        buttonLabel = if (data.canManageBreeding) "Create Breeding Pair" else null,
                        onButtonClick = if (data.canManageBreeding) ({ showCreateLocal = true }) else null
                    )
                }
            } else {
                items(filteredPairs, key = { it.id }) { pair ->
                    val stat = data.metrics.pairRankings.firstOrNull { it.pair.id == pair.id }
                    val maleBird = data.birds.firstOrNull { it.id == pair.maleBirdId }
                    val femaleBird = data.birds.firstOrNull { it.id == pair.femaleBirdId }
                    val maleName = (maleBird?.name?.ifBlank { maleBird.birdCode } ?: pair.maleLabel).ifBlank { "Male" }
                    val femaleName = (femaleBird?.name?.ifBlank { femaleBird.birdCode } ?: pair.femaleLabel).ifBlank { "Female" }
                    val maleRing = maleBird?.ringNumber.orEmpty().ifBlank { "No ring" }
                    val femaleRing = femaleBird?.ringNumber.orEmpty().ifBlank { "No ring" }
                    val boxLabel = pair.nestBoxCode.ifBlank { pair.cageLabel.ifBlank { "—" } }
                    val clutchesVal = (stat?.clutches ?: pair.clutchesCount.toInt()).toString()
                    val eggsVal = (stat?.totalEggs ?: pair.eggsLaidCount.toInt()).toString()
                    val ext = LocalAviBreedColors.current
                    val isDark = isDarkTheme()
                    val maleAccent = if (isDark) SkyMaleBlueDark else SkyMaleBlue
                    val femaleAccent = if (isDark) FemalePurpleDark else FemalePurple

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pair_card_${pair.id}")
                    ) {
                        // Subtle 3D extruded bottom plinth
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .padding(top = 5.dp, start = 2.dp, end = 2.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.32f else 0.16f))
                        )

                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.34f else 0.22f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 5.dp)
                                .clickable { onOpenPairDetail(pair.id) }
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    StatusPill(pair.status, toneForStatus(pair.status))
                                    Text(
                                        text = "$maleName × $femaleName",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        Icons.Rounded.ArrowOutward,
                                        contentDescription = "Open Pair Actions",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                // Connected Male <--> Heart <--> Female Portrait Diagram
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                            Spacer(Modifier.weight(1f))
                                            PhotoThumbnail(
                                                path = maleBird?.photoPaths?.firstOrNull().orEmpty().ifBlank { pair.photoPath },
                                                contentDescription = maleName,
                                                size = 56.dp,
                                                circle = true,
                                                speciesName = maleBird?.speciesName ?: pair.speciesName,
                                                borderColor = maleAccent
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(2.dp)
                                                    .background(maleAccent.copy(alpha = 0.55f))
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = "$maleName ♂",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "# $maleRing",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(ext.heroGradientColors)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.Favorite,
                                            contentDescription = "Paired",
                                            tint = Color.White,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(2.dp)
                                                    .background(femaleAccent.copy(alpha = 0.55f))
                                            )
                                            PhotoThumbnail(
                                                path = femaleBird?.photoPaths?.firstOrNull().orEmpty().ifBlank { pair.photoPath },
                                                contentDescription = femaleName,
                                                size = 56.dp,
                                                circle = true,
                                                speciesName = femaleBird?.speciesName ?: pair.speciesName,
                                                borderColor = femaleAccent
                                            )
                                            Spacer(Modifier.weight(1f))
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = "$femaleName ♀",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "# $femaleRing",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                // 3-Column Metrics Strip: Box | Clutches | Eggs
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = ext.secondarySurface,
                                    border = BorderStroke(0.75.dp, ext.divider),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 11.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        PairMetricCell(boxLabel, "Box", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                                        Box(Modifier.width(1.dp).height(32.dp).background(ext.divider))
                                        PairMetricCell(clutchesVal, "Clutches", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                                        Box(Modifier.width(1.dp).height(32.dp).background(ext.divider))
                                        PairMetricCell(eggsVal, "Eggs", ext.accent, Modifier.weight(1f))
                                    }
                                }

                                if (data.canManageBreeding) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { addEggPair = pair },
                                            shape = RoundedCornerShape(14.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("pair_add_egg_${pair.id}")
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Add Egg", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                        }
                                        OutlinedButton(
                                            onClick = { onOpenPairDetail(pair.id) },
                                            shape = RoundedCornerShape(14.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 48.dp)
                                        ) {
                                            Text("Open Details", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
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

    if (selectedPairDetail != null) {
        val pair = selectedPairDetail!!
        val stat = data.metrics.pairRankings.firstOrNull { it.pair.id == pair.id }
        AlertDialog(
            onDismissRequest = { selectedPairDetail = null },
            title = { Text("${pair.pairCode} • ${pair.speciesName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${pair.maleLabel} × ${pair.femaleLabel}", style = MaterialTheme.typography.titleSmall)
                    StatusPill(pair.status, toneForStatus(pair.status))
                    Text(
                        "Cage: ${pair.cageLabel.ifBlank { "Unassigned" }} • Nest Box: ${pair.nestBoxCode.ifBlank { "—" }}\nPaired: ${pair.pairingDate.ifBlank { "—" }} • Compatibility: ${pair.compatibilityScore}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (pair.restUntilDate.isNotBlank()) {
                        Text("Rest Until: ${pair.restUntilDate}", style = MaterialTheme.typography.labelSmall, color = AmberGold)
                    }
                    Text(
                        "Clutches: ${stat?.clutches ?: pair.clutchesCount} • Eggs: ${stat?.totalEggs ?: pair.eggsLaidCount} • Hatched: ${stat?.hatchedEggs ?: pair.hatchedCount} • Chicks: ${stat?.survivingChicks ?: pair.survivingChicksCount}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    data.activeAviary?.let { av ->
                                        val pClutches = data.clutches.filter { it.pairId == pair.id }
                                        val pEggs = data.eggs.filter { it.pairId == pair.id }
                                        ReportExporter.exportBreedingRecordPdf(context, av, pair, pClutches, pEggs)
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Export PDF", maxLines = 1, softWrap = false)
                            }
                            if (data.canManageBreeding) {
                                OutlinedButton(
                                    onClick = {
                                        selectedPairDetail = null
                                        statusDialogPair = pair
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Status", maxLines = 1, softWrap = false)
                                }
                            }
                        }
                        if (data.canManageBreeding) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = {
                                        selectedPairDetail = null
                                        addEggPair = pair
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier.weight(1f).testTag("dialog_add_egg_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Add Egg", maxLines = 1, softWrap = false)
                                }
                                OutlinedButton(
                                    onClick = {
                                        selectedPairDetail = null
                                        editingPair = pair
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Edit Pair", maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedPairDetail = null
                        onOpenClutchesTab()
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Clutches & Eggs", maxLines = 1, softWrap = false)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedPairDetail = null }) { Text("Close") }
            }
        )
    }

    if (showCreate || editingPair != null) {
        PairFormDialog(
            initial = editingPair,
            data = data,
            onDismiss = {
                showCreateLocal = false
                onDismissCreateDialogExternal()
                editingPair = null
            },
            onSave = { pair ->
                onSavePair(pair)
                showCreateLocal = false
                onDismissCreateDialogExternal()
                editingPair = null
            }
        )
    }

    if (statusDialogPair != null) {
        val pair = statusDialogPair!!
        var newStatus by remember { mutableStateOf(pair.status) }
        var statusDate by remember { mutableStateOf(BreedingAnalytics.todayIso()) }
        var note by remember { mutableStateOf("") }
        FormDialog(
            title = "Update Pair Status",
            subtitle = pair.pairCode,
            onDismiss = { statusDialogPair = null },
            onSave = {
                onUpdatePairStatus(pair, newStatus, statusDate, note)
                statusDialogPair = null
            }
        ) {
            DropdownSelector(
                "Pair Status",
                newStatus,
                listOf("Newly Paired", "Bonding", "Breeding", "Not Breeding", "Resting", "Separated", "Retired", "Not Paired"),
                onSelect = { newStatus = it }
            )
            DatePickerField(label = "Effective Date", value = statusDate, onDateSelected = { statusDate = it })
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Reason / History Note") },
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (addEggPair != null) {
        val pair = addEggPair!!
        AddEggForPairDialog(
            pair = pair,
            data = data,
            onDismiss = { addEggPair = null },
            onSave = { egg ->
                onAddEggToPair(pair, egg)
                addEggPair = null
            }
        )
    }
}

@Composable
internal fun AddEggForPairDialog(
    pair: BreedingPair,
    data: AviaryWorkspaceData,
    onDismiss: () -> Unit,
    onSave: (Egg) -> Unit,
) {
    val species = data.species.firstOrNull { it.id == pair.speciesId || it.name.equals(pair.speciesName, ignoreCase = true) }
    val incubationDays = species?.incubationDays ?: 18L
    val pairEggsCount = data.eggs.count { it.pairId == pair.id }

    var eggNumber by remember { mutableStateOf("EGG-${pairEggsCount + 1}") }
    var layingDate by remember { mutableStateOf(BreedingAnalytics.todayIso()) }
    var expectedHatchDate by remember {
        mutableStateOf(BreedingAnalytics.calculateExpectedHatchDate(BreedingAnalytics.todayIso(), incubationDays))
    }
    var incubationMode by remember { mutableStateOf("Natural") }
    var eggStatus by remember { mutableStateOf("Newly Laid") }
    var notes by remember { mutableStateOf("") }

    FormDialog(
        title = "Add Egg to ${pair.pairCode}",
        subtitle = "${pair.maleLabel} × ${pair.femaleLabel}",
        onDismiss = onDismiss,
        saveEnabled = eggNumber.isNotBlank() && layingDate.isNotBlank(),
        saveLabel = "Save Egg",
        onSave = {
            onSave(
                Egg(
                    eggNumber = eggNumber.trim(),
                    pairId = pair.id,
                    speciesId = pair.speciesId,
                    layingDate = layingDate.trim(),
                    expectedHatchDate = expectedHatchDate.trim(),
                    incubationMode = incubationMode,
                    status = eggStatus,
                    notes = notes.trim()
                )
            )
        }
    ) {
        FormSectionCard(
            title = "Egg Details",
            subtitle = "Auto-switches pair & parent birds to Breeding status",
            icon = Icons.Rounded.Egg,
            accentColor = MaterialTheme.colorScheme.primary
        ) {
            OutlinedTextField(
                value = eggNumber,
                onValueChange = { eggNumber = it },
                label = { Text("Egg Number / Label *") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("pair_egg_number_input")
            )
            DatePickerField(
                label = "Laying Date *",
                value = layingDate,
                onDateSelected = { picked ->
                    layingDate = picked
                    expectedHatchDate = BreedingAnalytics.calculateExpectedHatchDate(picked, incubationDays)
                },
                testTag = "pair_egg_laying_date"
            )
            DatePickerField(
                label = "Expected Hatch Date",
                value = expectedHatchDate,
                onDateSelected = { expectedHatchDate = it },
                testTag = "pair_egg_hatch_date"
            )
            DropdownSelector(
                "Incubation Mode",
                incubationMode,
                listOf("Natural", "Incubator"),
                onSelect = { incubationMode = it }
            )
            DropdownSelector(
                "Status",
                eggStatus,
                listOf("Newly Laid", "Incubating", "Fertile"),
                onSelect = { eggStatus = it }
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (Optional)") },
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun PairsSummaryPillCard(
    value: String,
    label: String,
    accentColor: Color,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val isDark = isDarkTheme()
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 4.dp, start = 2.dp, end = 2.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(accentColor.copy(alpha = if (isDark) 0.30f else 0.16f))
        )
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, accentColor.copy(alpha = if (isDark) 0.34f else 0.24f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(accentColor)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = value,
                    fontSize = 28.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PairMetricCell(value: String, label: String, valueColor: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 24.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
internal fun PairFormDialog(
    initial: BreedingPair?,
    data: AviaryWorkspaceData,
    onDismiss: () -> Unit,
    onSave: (BreedingPair) -> Unit,
) {
    val males = data.birds.filter { it.gender == "Male" && it.availabilityStatus !in listOf("Sold", "Deceased") }
    val females = data.birds.filter { it.gender == "Female" && it.availabilityStatus !in listOf("Sold", "Deceased") }

    var pairCode by remember { mutableStateOf(initial?.pairCode ?: "PAIR-${data.pairs.size + 1}") }
    var maleId by remember { mutableStateOf(initial?.maleBirdId ?: males.firstOrNull()?.id.orEmpty()) }
    var femaleId by remember { mutableStateOf(initial?.femaleBirdId ?: females.firstOrNull()?.id.orEmpty()) }
    var nestBox by remember { mutableStateOf(initial?.nestBoxCode.orEmpty()) }
    var cageLabel by remember { mutableStateOf(initial?.cageLabel.orEmpty()) }
    var pairingDate by remember { mutableStateOf(initial?.pairingDate ?: BreedingAnalytics.todayIso()) }
    var restUntil by remember { mutableStateOf(initial?.restUntilDate.orEmpty()) }
    var season by remember { mutableStateOf(initial?.seasonLabel ?: "2026 Spring") }
    var status by remember { mutableStateOf(initial?.status ?: "Newly Paired") }
    var compatScore by remember { mutableStateOf(initial?.compatibilityScore?.toString() ?: "85") }
    var compatNotes by remember { mutableStateOf(initial?.compatibilityNotes.orEmpty()) }
    var photoPath by remember { mutableStateOf(initial?.photoPath.orEmpty()) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }

    val selectedMale = males.firstOrNull { it.id == maleId }
    val selectedFemale = females.firstOrNull { it.id == femaleId }
    val inbreedingWarning = remember(selectedMale, selectedFemale, data.birds) {
        PedigreeAnalyzer.checkPairingRisk(selectedMale, selectedFemale, data.birds)
    }

    val activeDuplicateConflict = remember(maleId, femaleId, data.pairs, initial) {
        val activeStatuses = setOf("Newly Paired", "Bonding", "Breeding")
        data.pairs.any { p ->
            p.id != initial?.id && p.status in activeStatuses &&
                (p.maleBirdId == maleId || p.femaleBirdId == femaleId)
        }
    }

    FormDialog(
        title = if (initial == null) "Create Breeding Pair" else "Edit ${initial.pairCode}",
        subtitle = selectedMale?.speciesName ?: "Pair birds with pedigree checks",
        onDismiss = onDismiss,
        saveEnabled = pairCode.isNotBlank() && selectedMale != null && selectedFemale != null && !activeDuplicateConflict,
        onSave = {
            val m = selectedMale ?: return@FormDialog
            val f = selectedFemale ?: return@FormDialog
            val cage = data.cages.firstOrNull { it.cageNumber == cageLabel }
            onSave(
                (initial ?: BreedingPair()).copy(
                    pairCode = pairCode.trim(),
                    maleBirdId = m.id,
                    femaleBirdId = f.id,
                    maleLabel = m.displayTitle(),
                    femaleLabel = f.displayTitle(),
                    speciesId = m.speciesId,
                    speciesName = m.speciesName,
                    pairingDate = pairingDate.trim(),
                    restUntilDate = restUntil.trim(),
                    photoPath = photoPath,
                    cageId = if (cageLabel.isBlank()) "" else (cage?.id ?: initial?.cageId.orEmpty()),
                    cageLabel = cage?.cageNumber ?: cageLabel.trim(),
                    nestBoxCode = nestBox.trim(),
                    status = status,
                    compatibilityScore = compatScore.toLongOrNull() ?: 85L,
                    compatibilityNotes = compatNotes.trim(),
                    seasonLabel = season.trim(),
                    notes = notes.trim()
                )
            )
        }
    ) {
        if (males.isEmpty() || females.isEmpty()) {
            Text("Register at least one Male and one Female bird first to create a breeding pair.", style = MaterialTheme.typography.bodySmall)
        } else {
            FormSectionCard(
                title = "Pair Selection",
                subtitle = "Male, female & pedigree conflict guard",
                icon = Icons.Rounded.Favorite,
                accentColor = PinkFemaleRose
            ) {
                OutlinedTextField(
                    value = pairCode,
                    onValueChange = { pairCode = it },
                    label = { Text("Pair Code *") },
                    singleLine = true,
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                DropdownSelector(
                    "Male Bird *",
                    selectedMale?.displayTitle() ?: "Select Male",
                    males.map { it.displayTitle() },
                    onSelect = { title -> maleId = males.firstOrNull { it.displayTitle() == title }?.id.orEmpty() }
                )
                DropdownSelector(
                    "Female Bird *",
                    selectedFemale?.displayTitle() ?: "Select Female",
                    females.map { it.displayTitle() },
                    onSelect = { title -> femaleId = females.firstOrNull { it.displayTitle() == title }?.id.orEmpty() }
                )
                if (activeDuplicateConflict) {
                    Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.small) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(8.dp))
                            Text("One of the selected birds is already in an active breeding pair. Separate the existing pair first.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                if (inbreedingWarning != null) {
                    Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = MaterialTheme.shapes.small) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("${inbreedingWarning.riskLevel} Inbreeding Warning: ${inbreedingWarning.title}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Text(inbreedingWarning.detail, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                DropdownSelector(
                    "Status",
                    status,
                    listOf("Newly Paired", "Bonding", "Breeding", "Not Breeding", "Resting", "Separated", "Retired", "Not Paired"),
                    onSelect = { status = it }
                )
            }

            FormSectionCard(
                title = "Housing & Schedule",
                subtitle = "Cage, nest box & calendar dates",
                icon = Icons.Rounded.CalendarMonth,
                accentColor = MaterialTheme.colorScheme.primary
            ) {
                if (data.cages.isNotEmpty()) {
                    DropdownSelector("Cage", cageLabel.ifBlank { "Unassigned" }, listOf("Unassigned") + data.cages.map { it.cageNumber }, onSelect = { cageLabel = if (it == "Unassigned") "" else it })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nestBox,
                        onValueChange = { nestBox = it },
                        label = { Text("Nest Box ID") },
                        singleLine = true,
                        shape = AvibreedFieldShape,
                        colors = avibreedFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = season,
                        onValueChange = { season = it },
                        label = { Text("Season") },
                        singleLine = true,
                        shape = AvibreedFieldShape,
                        colors = avibreedFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }
                DatePickerField(label = "Pairing Date", value = pairingDate, onDateSelected = { pairingDate = it })
                DatePickerField(label = "Rest Until Date", value = restUntil, onDateSelected = { restUntil = it }, optional = true, placeholder = "Optional")
            }

            FormSectionCard(
                title = "Compatibility & Media",
                subtitle = "Pair bond score, photo & notes",
                icon = Icons.Rounded.Home,
                accentColor = AmberGold
            ) {
                OutlinedTextField(
                    value = compatScore,
                    onValueChange = { compatScore = it },
                    label = { Text("Compatibility (0-100)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = compatNotes,
                    onValueChange = { compatNotes = it },
                    label = { Text("Compatibility Notes") },
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                PhotoPickerRow(
                    photoPaths = listOfNotNull(photoPath.takeIf { it.isNotBlank() }),
                    onAddPhoto = { photoPath = it },
                    onRemovePhoto = { photoPath = "" },
                    label = "Pair Photo"
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
