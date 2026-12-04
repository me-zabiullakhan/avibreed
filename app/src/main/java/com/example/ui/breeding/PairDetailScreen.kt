package com.example.ui.breeding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BreedingPair
import com.example.data.model.Clutch
import com.example.data.model.Egg
import com.example.data.model.LedgerEntry
import com.example.domain.BreedingAnalytics
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.DatePickerField
import com.example.ui.components.DropdownSelector
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FormDialog
import com.example.ui.components.FormSectionCard
import com.example.ui.components.HeaderCircleButton
import com.example.ui.components.MinimalScreenHeader
import com.example.ui.components.PhotoPickerRow
import com.example.ui.components.PhotoThumbnail
import com.example.ui.components.StatusPill
import com.example.ui.components.avibreedFieldColors
import com.example.ui.components.toneForStatus
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.HeroIndigoStart
import com.example.ui.theme.HeroPlumEnd
import com.example.ui.theme.LocalResolvedVisualTheme
import com.example.ui.theme.PinkFemaleRose
import com.example.ui.theme.ResolvedVisualTheme
import com.example.ui.theme.SkyMaleBlue
import com.example.util.ReportExporter
import com.example.viewmodel.AviaryWorkspaceData

@Composable
fun PairDetailScreen(
    pairId: String,
    data: AviaryWorkspaceData,
    onBack: () -> Unit,
    onOpenBirdDetail: (String) -> Unit,
    onSavePair: (BreedingPair) -> Unit,
    onUpdatePairStatus: (BreedingPair, String, String, String) -> Unit,
    onDeletePair: (BreedingPair) -> Unit,
    onSaveClutch: (Clutch) -> Unit,
    onSaveEgg: (Egg) -> Unit,
    onDeleteEgg: (Egg) -> Unit = {},
    onAddEggToPair: (BreedingPair, Egg) -> Unit,
    onHatchEggToChick: (Egg, String, Double, String, String, String) -> Unit,
    onSaveIncome: (LedgerEntry) -> Unit,
    onSaveExpense: (LedgerEntry) -> Unit,
) {
    val pair = data.pairs.firstOrNull { it.id == pairId }
    val context = LocalContext.current
    val isDark = LocalResolvedVisualTheme.current != ResolvedVisualTheme.WHITE

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedSeason by remember { mutableStateOf("2026") }
    val seasons = listOf("2027", "2026", "2025", "2024", "2023", "2022")
    var selectedEggDetail by remember { mutableStateOf<Egg?>(null) }
    var activeEggForUpdate by remember { mutableStateOf<Pair<Egg?, Clutch?>?>(null) }
    var eggToDelete by remember { mutableStateOf<Egg?>(null) }

    var showEditPair by remember { mutableStateOf(false) }
    var showStatusDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showAddEggQuick by remember { mutableStateOf(false) }
    var showCreateClutch by remember { mutableStateOf(false) }
    var addEggForClutch by remember { mutableStateOf<Clutch?>(null) }
    var editingEgg by remember { mutableStateOf<Egg?>(null) }
    var candlingEgg by remember { mutableStateOf<Egg?>(null) }
    var hatchingEgg by remember { mutableStateOf<Egg?>(null) }
    var ledgerDialogType by remember { mutableStateOf<String?>(null) } // "Income" or "Expense"

    Scaffold(
        topBar = {
            MinimalScreenHeader(
                title = "Pair Details",
                onBack = onBack,
                rightActions = {
                    if (pair != null) {
                        HeaderCircleButton(
                            icon = Icons.Rounded.PictureAsPdf,
                            contentDescription = "Export Breeding Record PDF",
                            onClick = {
                                data.activeAviary?.let { av ->
                                    val pClutches = data.clutches.filter { it.pairId == pair.id }
                                    val pEggs = data.eggs.filter { it.pairId == pair.id }
                                    ReportExporter.exportBreedingRecordPdf(context, av, pair, pClutches, pEggs)
                                }
                            },
                            testTag = "pair_export_pdf_button"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (pair == null) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Breeding pair record not found.")
            }
            return@Scaffold
        }

        val maleBird = remember(pair.maleBirdId, data.birds) {
            data.birds.firstOrNull { it.id == pair.maleBirdId }
        }
        val femaleBird = remember(pair.femaleBirdId, data.birds) {
            data.birds.firstOrNull { it.id == pair.femaleBirdId }
        }
        val maleName = (maleBird?.name?.ifBlank { maleBird.birdCode } ?: pair.maleLabel).ifBlank { "Male" }
        val femaleName = (femaleBird?.name?.ifBlank { femaleBird.birdCode } ?: pair.femaleLabel).ifBlank { "Female" }
        val maleRing = maleBird?.ringNumber.orEmpty().ifBlank { "No ring" }
        val femaleRing = femaleBird?.ringNumber.orEmpty().ifBlank { "No ring" }

        val species = remember(pair.speciesId, pair.speciesName, data.species) {
            data.species.firstOrNull { it.id == pair.speciesId || it.name.equals(pair.speciesName, ignoreCase = true) }
        }
        val incubationDays = species?.incubationDays ?: 18L

        val pairClutches = remember(pair.id, data.clutches) {
            data.clutches.filter { it.pairId == pair.id }
        }
        val pairEggs = remember(pair.id, data.eggs) {
            data.eggs.filter { it.pairId == pair.id }.sortedBy { it.eggNumber }
        }
        val pairChicks = remember(pair.id, data.chicks) {
            data.chicks.filter { it.pairId == pair.id }
        }
        val totalClutches = maxOf(pairClutches.size, pair.clutchesCount.toInt())
        val totalEggs = maxOf(pairEggs.size, pair.eggsLaidCount.toInt())
        val totalChicks = maxOf(pairChicks.size, pair.survivingChicksCount.toInt())

        val pairIncome = remember(pair.id, data.income) {
            data.income.filter { it.pairId == pair.id }.map { it to true }
        }
        val pairExpenses = remember(pair.id, data.expenses) {
            data.expenses.filter { it.pairId == pair.id }.map { it to false }
        }
        val pairLedgerLines = remember(pairIncome, pairExpenses) {
            (pairIncome + pairExpenses).sortedByDescending { it.first.date }
        }

        val cardShape = RoundedCornerShape(20.dp)
        val outlineBorder = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Segmented Overview | Breeding toggle
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.55f else 0.7f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Overview", "Breeding").forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) MaterialTheme.colorScheme.surface else Color.Transparent,
                            shadowElevation = if (active) 2.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = idx }
                                .testTag("pair_detail_tab_$idx")
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                if (selectedTab == 0) {
                    LazyColumn(
                        modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // HERO SECTION (Portraits + Title + Status + Summary Strip)
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Male Column
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(enabled = maleBird != null) {
                                                maleBird?.let { onOpenBirdDetail(it.id) }
                                            }
                                            .padding(vertical = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                            Spacer(Modifier.weight(1f))
                                            PhotoThumbnail(
                                                path = maleBird?.photoPaths?.firstOrNull().orEmpty().ifBlank { pair.photoPath },
                                                contentDescription = maleName,
                                                size = 82.dp,
                                                circle = true,
                                                borderColor = SkyMaleBlue
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(2.dp)
                                                    .background(SkyMaleBlue.copy(alpha = 0.6f))
                                            )
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = "$maleName ♂",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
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

                                    // Center Heart Badge
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(HeroIndigoStart, HeroPlumEnd))),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.Favorite,
                                            contentDescription = "Paired",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    // Female Column
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(enabled = femaleBird != null) {
                                                femaleBird?.let { onOpenBirdDetail(it.id) }
                                            }
                                            .padding(vertical = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(2.dp)
                                                    .background(PinkFemaleRose.copy(alpha = 0.6f))
                                            )
                                            PhotoThumbnail(
                                                path = femaleBird?.photoPaths?.firstOrNull().orEmpty().ifBlank { pair.photoPath },
                                                contentDescription = femaleName,
                                                size = 82.dp,
                                                circle = true,
                                                borderColor = PinkFemaleRose
                                            )
                                            Spacer(Modifier.weight(1f))
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = "$femaleName ♀",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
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

                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "$maleName × $femaleName",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(4.dp))
                                val pairedSub = buildString {
                                    append(pair.speciesName.ifBlank { "Bird Pair" })
                                    if (pair.pairingDate.isNotBlank()) {
                                        append(" · Paired ${BreedingAnalytics.formatBirthDateDisplay(pair.pairingDate)}")
                                    } else if (pair.pairCode.isNotBlank()) {
                                        append(" · ${pair.pairCode}")
                                    }
                                }
                                Text(
                                    text = pairedSub,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(10.dp))

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable(enabled = data.canManageBreeding) { showStatusDialog = true }
                                        .testTag("pair_status_badge")
                                ) {
                                    StatusPill(pair.status, toneForStatus(pair.status))
                                }

                                Spacer(Modifier.height(14.dp))

                                // 3-Column Metrics Card: Box | Season | Incubation
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = outlineBorder,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val boxText = pair.nestBoxCode.ifBlank { pair.cageLabel.ifBlank { "—" } }
                                        val seasonText = pair.seasonLabel.ifBlank { "2026" }.substringBefore(" ")
                                        PairSummaryColumn(
                                            label = if (data.canManageBreeding) "Box ✎" else "Box",
                                            value = boxText,
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable(enabled = data.canManageBreeding) { showEditPair = true }
                                        )
                                        Box(Modifier.width(1.dp).height(28.dp).background(MaterialTheme.colorScheme.outlineVariant))
                                        PairSummaryColumn(
                                            label = "Season",
                                            value = seasonText,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Box(Modifier.width(1.dp).height(28.dp).background(MaterialTheme.colorScheme.outlineVariant))
                                        PairSummaryColumn(
                                            label = if (data.canManageBreeding) "Incubation ✎" else "Incubation",
                                            value = "$incubationDays days",
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable(enabled = data.canManageBreeding) { showEditPair = true }
                                        )
                                    }
                                }
                            }
                        }

                        // BREEDING RECORD SECTION
                        item {
                            PairSectionTitle(
                                title = "Breeding record",
                                trailingAction = "Clutches >",
                                onTrailingClick = { selectedTab = 1 }
                            )
                            Spacer(Modifier.height(6.dp))
                            Card(
                                shape = cardShape,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = outlineBorder,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceEvenly
                                        ) {
                                            PairDotStatColumn(Color(0xFFF97316), totalClutches.toString(), "Clutches", Modifier.weight(1f))
                                            PairDotStatColumn(MaterialTheme.colorScheme.primary, totalEggs.toString(), "Eggs", Modifier.weight(1f))
                                            PairDotStatColumn(EmeraldSuccess, totalChicks.toString(), "Chicks", Modifier.weight(1f))
                                        }
                                    }

                                    if (pairEggs.isEmpty() && pairClutches.isEmpty()) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            PlaceholderIllustrationBadge(icon = Icons.Rounded.Egg)
                                            Spacer(Modifier.height(10.dp))
                                            Text(
                                                "No eggs recorded yet",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                "Add an egg here or on the Breeding tab, then log each egg as it's laid.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    } else {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            pairEggs.take(4).forEach { egg ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                                        .clickable { selectedTab = 1 }
                                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Icon(Icons.Rounded.Egg, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("Egg #${egg.eggNumber}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                                        Text(
                                                            "Laid ${BreedingAnalytics.formatBirthDateDisplay(egg.layingDate)} · Hatch ${BreedingAnalytics.formatBirthDateDisplay(egg.expectedHatchDate)}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                    StatusPill(egg.status, toneForStatus(egg.status))
                                                }
                                            }
                                        }
                                    }

                                    if (data.canManageBreeding) {
                                        Button(
                                            onClick = { showAddEggQuick = true },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 46.dp).testTag("pair_detail_add_egg_btn")
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Add Egg")
                                        }
                                    }
                                }
                            }
                        }

                        // POSSIBLE CHICKS SECTION (Coming soon)
                        item {
                            PairSectionTitle(title = "Possible chicks")
                            Spacer(Modifier.height(6.dp))
                            Card(
                                shape = cardShape,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = outlineBorder,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.45f else 0.7f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                "Genetics calculator",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = MaterialTheme.colorScheme.secondaryContainer
                                            ) {
                                                Text(
                                                    "Coming soon",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            "Expected chick mutations and compatibility forecasts are coming soon.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // FINANCIAL HISTORY SECTION
                        item {
                            PairSectionTitle(title = "Financial history")
                            Spacer(Modifier.height(6.dp))
                            Card(
                                shape = cardShape,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = outlineBorder,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    if (pairLedgerLines.isEmpty()) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            PlaceholderIllustrationBadge(icon = Icons.Rounded.MonetizationOn)
                                            Spacer(Modifier.height(10.dp))
                                            Text(
                                                "No ledger lines yet — log a sale or cost anytime.",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                "Breeding costs and chick or egg sales for this pair will show here once you log them.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    } else {
                                        val totalIn = pairIncome.sumOf { it.first.amount }
                                        val totalOut = pairExpenses.sumOf { it.first.amount }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                "In: ${BreedingAnalytics.formatCurrency(totalIn, data.currencyCode)}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = EmeraldSuccess
                                            )
                                            Text(
                                                "Out: ${BreedingAnalytics.formatCurrency(totalOut, data.currencyCode)}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFE11D48)
                                            )
                                        }
                                        pairLedgerLines.forEachIndexed { idx, (entry, isInc) ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(entry.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                                    Text(
                                                        "${entry.category} · ${BreedingAnalytics.formatBirthDateDisplay(entry.date)}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Text(
                                                    text = (if (isInc) "+" else "-") + BreedingAnalytics.formatCurrency(entry.amount, data.currencyCode),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isInc) EmeraldSuccess else Color(0xFFE11D48)
                                                )
                                            }
                                            if (idx < pairLedgerLines.lastIndex) {
                                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                                            }
                                        }
                                    }

                                    if (data.canManageFinance || data.canManageBreeding) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (isDark) Color(0xFF0E3326) else Color(0xFFE8F7F0),
                                                border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.25f)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .defaultMinSize(minHeight = 46.dp)
                                                    .clickable { ledgerDialogType = "Income" }
                                                    .testTag("pair_log_money_in_btn")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
                                                    horizontalArrangement = Arrangement.Center,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.Rounded.ArrowDownward, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(5.dp))
                                                    Text("Log money in", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = EmeraldSuccess, maxLines = 1)
                                                }
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (isDark) Color(0xFF42151D) else Color(0xFFFDECEC),
                                                border = BorderStroke(1.dp, Color(0xFFE11D48).copy(alpha = 0.25f)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .defaultMinSize(minHeight = 46.dp)
                                                    .clickable { ledgerDialogType = "Expense" }
                                                    .testTag("pair_log_money_out_btn")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
                                                    horizontalArrangement = Arrangement.Center,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.Rounded.ArrowUpward, contentDescription = null, tint = Color(0xFFE11D48), modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(5.dp))
                                                    Text("Log money out", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = Color(0xFFE11D48), maxLines = 1)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // BOTTOM PAIR ACTIONS (Edit pair + Delete pair)
                        if (data.canManageBreeding) {
                            item {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.35f else 0.55f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 50.dp)
                                            .clickable { showEditPair = true }
                                            .testTag("edit_pair_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(vertical = 13.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text("Edit pair", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (isDark) Color(0xFF45121B) else Color(0xFFFDECEC),
                                        border = BorderStroke(1.dp, Color(0xFFEA4335).copy(alpha = 0.25f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 50.dp)
                                            .clickable { showDeleteConfirm = true }
                                            .testTag("delete_pair_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(vertical = 13.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.Delete, contentDescription = null, tint = Color(0xFFE11D48), modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text("Delete pair", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = Color(0xFFE11D48))
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // BREEDING TAB (Clutches, Eggs & Chicks for this Pair)
                    LazyColumn(
                        modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // SEASON Row (Image 1)
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "SEASON",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    letterSpacing = 1.4.sp
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(seasons) { yr ->
                                        val isSelected = selectedSeason == yr
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (isSelected) Color.Transparent else if (isDark) Color(0xFF1E1A2E) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                            border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .then(
                                                    if (isSelected) Modifier.background(
                                                        Brush.horizontalGradient(listOf(Color(0xFF6366F1), Color(0xFFD946EF)))
                                                    ) else Modifier
                                                )
                                                .clickable { selectedSeason = yr }
                                                .testTag("season_chip_$yr")
                                        ) {
                                            Text(
                                                text = yr,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                            )
                                        }
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .width(32.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            Brush.horizontalGradient(listOf(Color(0xFF6366F1), Color(0xFFD946EF)))
                                        )
                                )
                            }
                        }

                        // Clutches & eggs header row
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Clutches & eggs",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val countText = if (pairClutches.size == 1) "1 clutch" else "${pairClutches.size} clutches"
                                Text(
                                    text = countText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (pairClutches.isEmpty() && pairEggs.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    title = "No Clutches or Eggs Yet",
                                    subtitle = "Tap Add egg or Add new clutch to start tracking incubation, candling, and hatching for ${pair.pairCode}."
                                )
                            }
                        } else {
                            items(pairClutches, key = { it.id }) { clutch ->
                                val clutchEggs = pairEggs.filter { it.clutchId == clutch.id }
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isDark) Color(0xFF141120) else MaterialTheme.colorScheme.surface
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.35f else 0.8f)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        // Card Header
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = clutch.clutchCode.ifBlank { "Clutch" },
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "Season $selectedSeason · ${clutchEggs.size} eggs",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (data.canManageBreeding) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = if (isDark) Color(0xFF2C2245) else MaterialTheme.colorScheme.surfaceVariant,
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clickable { addEggForClutch = clutch }
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            Icons.Rounded.Edit,
                                                            contentDescription = "Edit clutch",
                                                            tint = MaterialTheme.colorScheme.onSurface,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // Multi-Segment Clutch Progress Bar
                                        ClutchMultiSegmentBar(eggs = clutchEggs)

                                        // Egg list items inside Clutch Card
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            clutchEggs.forEachIndexed { idx, egg ->
                                                val statusType = EggStatusType.from(egg.status)
                                                val linkedChick = remember(egg.id, egg.chickId, data.chicks) {
                                                    data.chicks.firstOrNull { it.eggId == egg.id || it.id == egg.chickId }
                                                }
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .clickable { selectedEggDetail = egg }
                                                        .padding(vertical = 8.dp, horizontal = 4.dp)
                                                        .testTag("egg_row_${egg.id}"),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(46.dp)
                                                            .clip(CircleShape)
                                                            .background(Color.White.copy(alpha = if (isDark) 0.08f else 0.5f)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        EggStatusGraphic(status = egg.status, size = 30.dp)
                                                    }
                                                    Spacer(Modifier.width(12.dp))
                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Text(
                                                                text = egg.eggNumber.ifBlank { "Egg ${idx + 1}" },
                                                                style = MaterialTheme.typography.titleMedium,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                            Spacer(Modifier.width(8.dp))
                                                            Surface(
                                                                shape = RoundedCornerShape(50),
                                                                color = statusType.badgeColor.copy(alpha = 0.16f),
                                                                border = BorderStroke(1.dp, statusType.badgeColor.copy(alpha = 0.35f))
                                                            ) {
                                                                Row(
                                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                                    verticalAlignment = Alignment.CenterVertically
                                                                ) {
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .size(5.dp)
                                                                            .clip(CircleShape)
                                                                            .background(statusType.badgeColor)
                                                                    )
                                                                    Spacer(Modifier.width(5.dp))
                                                                    Text(
                                                                        text = statusType.label,
                                                                        style = MaterialTheme.typography.labelSmall,
                                                                        fontWeight = FontWeight.SemiBold,
                                                                        color = statusType.badgeColor
                                                                    )
                                                                }
                                                            }
                                                        }
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Icon(
                                                                Icons.Rounded.CalendarToday,
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                modifier = Modifier.size(13.dp)
                                                            )
                                                            Spacer(Modifier.width(4.dp))
                                                            val hatchNote = if (linkedChick != null) {
                                                                " · ${linkedChick.chickCode}"
                                                            } else if (egg.status.equals("Hatched", ignoreCase = true)) {
                                                                " · CHICK ${idx + 1}"
                                                            } else ""
                                                            Text(
                                                                text = "${BreedingAnalytics.formatBirthDateDisplay(egg.layingDate)}$hatchNote",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                    }
                                                    Icon(
                                                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                        contentDescription = "Details",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                if (idx < clutchEggs.lastIndex) {
                                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                                                }
                                            }
                                        }

                                        // + Add egg inside Clutch card
                                        if (data.canManageBreeding) {
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                                            TextButton(
                                                onClick = { activeEggForUpdate = Pair(null, clutch) },
                                                modifier = Modifier.fillMaxWidth().testTag("add_egg_to_${clutch.id}")
                                            ) {
                                                Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("+ Add egg", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                    }
                                }
                            }

                            val orphanEggs = pairEggs.filter { egg -> pairClutches.none { it.id == egg.clutchId } }
                            if (orphanEggs.isNotEmpty()) {
                                item {
                                    Card(
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isDark) Color(0xFF141120) else MaterialTheme.colorScheme.surface
                                        ),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.35f else 0.8f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text("Recorded Eggs", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            ClutchMultiSegmentBar(eggs = orphanEggs)
                                            orphanEggs.forEachIndexed { idx, egg ->
                                                val statusType = EggStatusType.from(egg.status)
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .clickable { selectedEggDetail = egg }
                                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(46.dp)
                                                            .clip(CircleShape)
                                                            .background(Color.White.copy(alpha = if (isDark) 0.08f else 0.5f)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        EggStatusGraphic(status = egg.status, size = 30.dp)
                                                    }
                                                    Spacer(Modifier.width(12.dp))
                                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Text(egg.eggNumber.ifBlank { "Egg ${idx + 1}" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                            Spacer(Modifier.width(8.dp))
                                                            StatusPill(statusType.label, toneForStatus(statusType.label))
                                                        }
                                                        Text(BreedingAnalytics.formatBirthDateDisplay(egg.layingDate), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                                                }
                                                if (idx < orphanEggs.lastIndex) {
                                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Add new clutch button (Image 1)
                        if (data.canManageBreeding) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (isDark) Color(0xFF1B1629) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 54.dp)
                                        .clickable { showCreateClutch = true }
                                        .testTag("pair_breeding_new_clutch_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 14.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color.White.copy(alpha = if (isDark) 0.12f else 0.4f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            "Add new clutch",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        if (pairChicks.isNotEmpty()) {
                            item {
                                PairSectionTitle(title = "Chicks from this pair")
                                Spacer(Modifier.height(6.dp))
                                Card(
                                    shape = cardShape,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = outlineBorder,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        pairChicks.forEachIndexed { idx, chick ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                PhotoThumbnail(chick.photoPaths.firstOrNull().orEmpty(), chick.chickCode, size = 40.dp, circle = true)
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(chick.chickCode, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                    Text(
                                                        "Hatched ${BreedingAnalytics.formatBirthDateDisplay(chick.hatchDate)} · ${chick.ringNumber.ifBlank { "No ring" }}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                StatusPill(chick.status, toneForStatus(chick.status))
                                            }
                                            if (idx < pairChicks.lastIndex) {
                                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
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

    if (showEditPair && pair != null) {
        PairFormDialog(
            initial = pair,
            data = data,
            onDismiss = { showEditPair = false },
            onSave = { updated ->
                onSavePair(updated)
                showEditPair = false
            }
        )
    }

    if (showStatusDialog && pair != null) {
        var newStatus by remember { mutableStateOf(pair.status) }
        var statusDate by remember { mutableStateOf(BreedingAnalytics.todayIso()) }
        var note by remember { mutableStateOf("") }
        FormDialog(
            title = "Update Pair Status",
            subtitle = pair.pairCode,
            onDismiss = { showStatusDialog = false },
            onSave = {
                onUpdatePairStatus(pair, newStatus, statusDate, note)
                showStatusDialog = false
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

    if (showDeleteConfirm && pair != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete ${pair.pairCode}?") },
            text = { Text("This removes the breeding pair record and marks unlinked parent birds as Available.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePair(pair)
                        showDeleteConfirm = false
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFEA4335),
                        contentColor = Color.White
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showAddEggQuick && pair != null) {
        AddEggForPairDialog(
            pair = pair,
            data = data,
            onDismiss = { showAddEggQuick = false },
            onSave = { egg ->
                onAddEggToPair(pair, egg)
                showAddEggQuick = false
            }
        )
    }

    if (showCreateClutch && pair != null) {
        var clutchCode by remember { mutableStateOf("CL-${data.clutches.size + 1}") }
        var startDate by remember { mutableStateOf(BreedingAnalytics.todayIso()) }
        var mode by remember { mutableStateOf("Natural") }
        var season by remember { mutableStateOf(pair.seasonLabel.ifBlank { "2026" }) }
        FormDialog(
            title = "Create Clutch for ${pair.pairCode}",
            onDismiss = { showCreateClutch = false },
            saveEnabled = clutchCode.isNotBlank(),
            onSave = {
                onSaveClutch(
                    Clutch(
                        clutchCode = clutchCode.trim(),
                        pairId = pair.id,
                        speciesId = pair.speciesId,
                        speciesName = pair.speciesName,
                        layingStartDate = startDate.trim(),
                        incubationMode = mode,
                        seasonLabel = season.trim(),
                        status = "Active"
                    )
                )
                showCreateClutch = false
            }
        ) {
            OutlinedTextField(value = clutchCode, onValueChange = { clutchCode = it }, label = { Text("Clutch Code *") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            DatePickerField(label = "Laying Start Date", value = startDate, onDateSelected = { startDate = it })
            DropdownSelector("Incubation Mode", mode, listOf("Natural", "Incubator"), onSelect = { mode = it })
            OutlinedTextField(value = season, onValueChange = { season = it }, label = { Text("Season") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
        }
    }

    if (showAddEggQuick) {
        val targetClutch = pairClutches.firstOrNull()
        activeEggForUpdate = Pair(null, targetClutch)
        showAddEggQuick = false
    }

    if (selectedEggDetail != null) {
        val egg = selectedEggDetail!!
        val clutch = pairClutches.firstOrNull { it.id == egg.clutchId }
        EggDetailsBottomSheet(
            egg = egg,
            clutch = clutch,
            pair = pair,
            allPairs = data.pairs,
            onDismiss = { selectedEggDetail = null },
            onEditEgg = {
                activeEggForUpdate = Pair(egg, clutch)
                selectedEggDetail = null
            },
            onDeleteEgg = {
                eggToDelete = egg
                selectedEggDetail = null
            },
            onFosterEgg = { targetPair ->
                onSaveEgg(egg.copy(pairId = targetPair.id))
                selectedEggDetail = null
            }
        )
    }

    if (activeEggForUpdate != null) {
        val (egg, clutch) = activeEggForUpdate!!
        UpdateEggBottomSheet(
            egg = egg,
            clutch = clutch,
            defaultSeason = selectedSeason,
            onDismiss = { activeEggForUpdate = null },
            onSave = { newStatus, newDate ->
                if (egg != null) {
                    val updatedHistory = egg.statusHistory + mapOf(
                        "status" to newStatus,
                        "date" to newDate,
                        "timestamp" to BreedingAnalytics.todayIso()
                    )
                    val updatedEgg = egg.copy(
                        status = newStatus,
                        seasonLabel = selectedSeason,
                        statusHistory = updatedHistory.take(50),
                        actualHatchDate = if (newStatus == "Hatched") newDate else egg.actualHatchDate
                    )
                    onSaveEgg(updatedEgg)
                    if (newStatus == "Hatched" && egg.chickId.isBlank()) {
                        onHatchEggToChick(updatedEgg, newDate, 0.0, "", "CHICK-${egg.eggNumber}", "Parent fed")
                    }
                } else {
                    val clutchId = clutch?.id.orEmpty()
                    val existingCount = pairEggs.count { it.clutchId == clutchId }
                    val eggNum = "Egg ${existingCount + 1}"
                    val newEgg = Egg(
                        eggNumber = eggNum,
                        clutchId = clutchId,
                        pairId = clutch?.pairId ?: pair.id,
                        speciesId = clutch?.speciesId ?: pair.speciesId,
                        layingDate = newDate,
                        status = newStatus,
                        seasonLabel = selectedSeason,
                        statusHistory = listOf(mapOf("status" to newStatus, "date" to newDate, "timestamp" to BreedingAnalytics.todayIso()))
                    )
                    onAddEggToPair(pair, newEgg)
                    if (newStatus == "Hatched") {
                        onHatchEggToChick(newEgg, newDate, 0.0, "", "CHICK-$eggNum", "Parent fed")
                    }
                }
                activeEggForUpdate = null
            }
        )
    }

    if (eggToDelete != null) {
        val egg = eggToDelete!!
        AlertDialog(
            onDismissRequest = { eggToDelete = null },
            title = { Text("Delete ${egg.eggNumber}?") },
            text = { Text("Are you sure you want to delete this egg record from ${pair.pairCode}? This cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteEgg(egg)
                        eggToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48))
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { eggToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (candlingEgg != null) {
        val egg = candlingEgg!!
        var date by remember { mutableStateOf(egg.candlingDate.ifBlank { BreedingAnalytics.todayIso() }) }
        var result by remember { mutableStateOf(egg.candlingResult.takeIf { it != "Pending" } ?: "Fertile") }
        var candlePhoto by remember { mutableStateOf(egg.candlingPhotoPath) }
        FormDialog(
            title = "Candling Record — Egg #${egg.eggNumber}",
            onDismiss = { candlingEgg = null },
            onSave = {
                val newStatus = when (result) {
                    "Fertile" -> "Fertile"
                    "Infertile" -> "Infertile"
                    else -> egg.status
                }
                onSaveEgg(egg.copy(candlingDate = date, candlingResult = result, candlingPhotoPath = candlePhoto, status = newStatus))
                candlingEgg = null
            }
        ) {
            DatePickerField(label = "Candling Date", value = date, onDateSelected = { date = it })
            DropdownSelector("Candling Result", result, listOf("Fertile", "Infertile", "Uncertain"), onSelect = { result = it })
            PhotoPickerRow(
                photoPaths = listOfNotNull(candlePhoto.takeIf { it.isNotBlank() }),
                onAddPhoto = { candlePhoto = it },
                onRemovePhoto = { candlePhoto = "" },
                label = "Candling Photo"
            )
        }
    }

    if (hatchingEgg != null) {
        val egg = hatchingEgg!!
        var hatchDate by remember { mutableStateOf(BreedingAnalytics.todayIso()) }
        var chickCode by remember { mutableStateOf("CHK-${egg.eggNumber}-${data.chicks.size + 1}") }
        var ring by remember { mutableStateOf("") }
        var schedule by remember { mutableStateOf("Every 3 hours formula / parent fed") }
        FormDialog(
            title = "Hatch Egg #${egg.eggNumber}",
            onDismiss = { hatchingEgg = null },
            saveLabel = "Hatch & Create Chick",
            onSave = {
                onHatchEggToChick(egg, hatchDate, 0.0, ring, chickCode, schedule)
                hatchingEgg = null
            }
        ) {
            OutlinedTextField(value = chickCode, onValueChange = { chickCode = it }, label = { Text("Chick Code *") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            DatePickerField(label = "Actual Hatch Date", value = hatchDate, onDateSelected = { hatchDate = it })
            OutlinedTextField(value = ring, onValueChange = { ring = it }, label = { Text("Leg Ring (optional)") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Feeding Schedule") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
        }
    }

    if (ledgerDialogType != null && pair != null) {
        val isIncome = ledgerDialogType == "Income"
        val categories = if (isIncome) {
            listOf("Chick Sale", "Egg Sale", "Pair Sale", "Other Income")
        } else {
            listOf("Feed & Supplements", "Nesting Material", "Veterinary & Meds", "Cage & Box", "Other Expense")
        }
        var title by remember { mutableStateOf(if (isIncome) "${pair.pairCode} sale" else "${pair.pairCode} cost") }
        var category by remember { mutableStateOf(categories.first()) }
        var amountStr by remember { mutableStateOf("") }
        var date by remember { mutableStateOf(BreedingAnalytics.todayIso()) }
        var notes by remember { mutableStateOf("") }

        FormDialog(
            title = if (isIncome) "Log Money In" else "Log Money Out",
            subtitle = pair.pairCode,
            onDismiss = { ledgerDialogType = null },
            saveEnabled = title.isNotBlank() && (amountStr.toDoubleOrNull() ?: 0.0) > 0.0,
            onSave = {
                val entry = LedgerEntry(
                    category = category,
                    title = title.trim(),
                    amount = amountStr.toDoubleOrNull() ?: 0.0,
                    date = date.trim(),
                    speciesId = pair.speciesId,
                    pairId = pair.id,
                    notes = notes.trim()
                )
                if (isIncome) onSaveIncome(entry) else onSaveExpense(entry)
                ledgerDialogType = null
            }
        ) {
            FormSectionCard(
                title = if (isIncome) "Pair Income" else "Pair Expense",
                icon = Icons.Rounded.MonetizationOn,
                accentColor = if (isIncome) EmeraldSuccess else Color(0xFFE11D48)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Description *") },
                    singleLine = true,
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                DropdownSelector("Category", category, categories, onSelect = { category = it })
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Amount (${data.currencyCode}) *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                DatePickerField(label = "Date", value = date, onDateSelected = { date = it })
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
}

@Composable
private fun PairEggCard(
    egg: Egg,
    useMetric: Boolean,
    canManage: Boolean,
    onTurn: () -> Unit,
    onCandle: () -> Unit,
    onHatch: () -> Unit,
    onEdit: () -> Unit,
) {
    val today = BreedingAnalytics.todayIso()
    val daysSince = BreedingAnalytics.daysBetween(egg.layingDate, today)
    val daysRem = BreedingAnalytics.daysBetween(today, egg.expectedHatchDate)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PhotoThumbnail(egg.candlingPhotoPath.ifBlank { egg.photoPath }, "Egg ${egg.eggNumber}", size = 42.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text("Egg #${egg.eggNumber} (${egg.condition})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Laid ${egg.layingDate} (${daysSince ?: 0}d ago) • Hatch ${egg.expectedHatchDate} (${daysRem ?: "?"}d left)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Weight: ${BreedingAnalytics.formatWeight(egg.weightGrams, useMetric)} • Candling: ${egg.candlingResult} • Turns: ${egg.turningLogs.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                StatusPill(egg.status, toneForStatus(egg.status))
            }
            if (canManage) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onTurn, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) {
                        Icon(Icons.Rounded.RotateRight, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("Turn", maxLines = 1)
                    }
                    OutlinedButton(onClick = onCandle, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) {
                        Text("Candle", maxLines = 1)
                    }
                    if (egg.status != "Hatched" && egg.chickId.isBlank()) {
                        Button(onClick = onHatch, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) {
                            Text("Hatch", maxLines = 1)
                        }
                    } else {
                        OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) {
                            Text("Edit", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PairSummaryColumn(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PairSectionTitle(
    title: String,
    trailingAction: String? = null,
    onTrailingClick: (() -> Unit)? = null,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .width(24.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)))
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (trailingAction != null && onTrailingClick != null) {
                Text(
                    trailingAction,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable(onClick = onTrailingClick).padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun PairDotStatColumn(
    dotColor: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(dotColor))
        Spacer(Modifier.height(6.dp))
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PlaceholderIllustrationBadge(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            repeat(2) { idx ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth().height(26.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val dashColor = if (idx == 0) AmberGold else EmeraldSuccess
                        Box(modifier = Modifier.size(12.dp)) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    color = dashColor.copy(alpha = 0.55f),
                                    style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f), 0f))
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.5f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                        )
                    }
                }
            }
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            shadowElevation = 4.dp,
            modifier = Modifier.size(44.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(listOf(HeroIndigoStart, HeroPlumEnd))),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
        }
    }
}
