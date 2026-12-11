package com.example.ui.breeding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.sp
import com.example.data.model.Bird
import com.example.data.model.BreedingPair
import com.example.data.model.Clutch
import com.example.data.model.Egg
import com.example.data.model.LedgerEntry
import android.net.Uri
import com.example.domain.AvianGeneticsEngine
import com.example.domain.BreedingAnalytics
import com.example.domain.InheritanceType
import com.example.domain.ParentGenetics
import com.example.domain.PedigreeAnalyzer
import com.example.ui.ai.EggCandlingAiAssistantPanel
import com.example.ui.components.AviBreedGradientBackground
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
import com.example.ui.theme.FemalePurple
import com.example.ui.theme.FemalePurpleDark
import com.example.ui.theme.LocalAviBreedColors
import com.example.ui.theme.PinkFemaleRose
import com.example.ui.theme.SkyMaleBlue
import com.example.ui.theme.SkyMaleBlueDark
import com.example.ui.theme.isDarkTheme
import com.example.util.AiVisionUiState
import com.example.util.EggCandlingAnalysisResult
import com.example.util.ReportExporter
import com.example.viewmodel.AviaryWorkspaceData

@Composable
fun PairDetailScreen(
    pairId: String,
    data: AviaryWorkspaceData,
    onBack: () -> Unit,
    onOpenBirdDetail: (String) -> Unit,
    onOpenChickDetail: (String) -> Unit = {},
    onSaveBird: (Bird) -> Unit = {},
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
    onOpenGenetics: ((maleId: String?, femaleId: String?, species: String) -> Unit)? = null,
    onOpenSmartMate: ((String) -> Unit)? = null,
    eggCandlingState: AiVisionUiState<EggCandlingAnalysisResult> = AiVisionUiState.Idle,
    onAnalyzeEggCandlingPhoto: (Uri?, String?, String, Long?) -> Unit = { _, _, _, _ -> },
    onClearEggCandlingAnalysis: () -> Unit = {},
) {
    val pair = data.pairs.firstOrNull { it.id == pairId }
    val pairClutches = remember(pair?.id, data.clutches) {
        if (pair != null) data.clutches.filter { it.pairId == pair.id } else emptyList()
    }
    val pairEggs = remember(pair?.id, data.eggs) {
        if (pair != null) data.eggs.filter { it.pairId == pair.id }.sortedBy { it.eggNumber } else emptyList()
    }
    val context = LocalContext.current
    val ext = LocalAviBreedColors.current
    val isDark = isDarkTheme()

    val currentYearStr = remember { BreedingAnalytics.todayIso().take(4).ifBlank { "2026" } }
    val pairFallbackYear = remember(pair?.seasonLabel, pair?.breedingStartDate, pair?.pairingDate) {
        extractSeasonYear(
            seasonLabel = pair?.seasonLabel.orEmpty(),
            dateStr = pair?.breedingStartDate?.ifBlank { pair.pairingDate }.orEmpty(),
            fallback = currentYearStr
        )
    }
    val seasons = remember(pairClutches, pairEggs, pairFallbackYear, currentYearStr) {
        val years = buildSet {
            addAll(listOf("2027", "2026", "2025", "2024", "2023", "2022"))
            add(currentYearStr)
            pairClutches.forEach { add(extractSeasonYear(it.seasonLabel, it.layingStartDate, pairFallbackYear)) }
            pairEggs.forEach { add(extractSeasonYear(it.seasonLabel, it.layingDate, pairFallbackYear)) }
        }
        years.sortedDescending()
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedSeason by remember(pair?.id) {
        val clutchYears = pairClutches.map { extractSeasonYear(it.seasonLabel, it.layingStartDate, pairFallbackYear) }
        val initial = when {
            currentYearStr in clutchYears -> currentYearStr
            clutchYears.isNotEmpty() -> clutchYears.maxOrNull() ?: currentYearStr
            else -> currentYearStr
        }
        mutableStateOf(initial)
    }
    var userPickedSeason by remember(pair?.id) { mutableStateOf(false) }
    LaunchedEffect(pair?.id, pairClutches) {
        if (!userPickedSeason && pairClutches.isNotEmpty()) {
            val clutchYears = pairClutches.map { extractSeasonYear(it.seasonLabel, it.layingStartDate, pairFallbackYear) }
            if (selectedSeason !in clutchYears) {
                selectedSeason = if (currentYearStr in clutchYears) currentYearStr else (clutchYears.maxOrNull() ?: currentYearStr)
            }
        }
    }
    var selectedEggDetail by remember { mutableStateOf<Egg?>(null) }
    var activeEggForUpdate by remember { mutableStateOf<Pair<Egg?, Clutch?>?>(null) }
    var eggToDelete by remember { mutableStateOf<Egg?>(null) }

    var showEditPair by remember { mutableStateOf(false) }
    var showStatusDialog by remember { mutableStateOf(false) }
    var showUnpairConfirm by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showAddEggQuick by remember { mutableStateOf(false) }
    var showCreateClutch by remember { mutableStateOf(false) }
    var addEggForClutch by remember { mutableStateOf<Clutch?>(null) }
    var editingEgg by remember { mutableStateOf<Egg?>(null) }
    var candlingEgg by remember { mutableStateOf<Egg?>(null) }
    var hatchingEgg by remember { mutableStateOf<Egg?>(null) }
    var ledgerDialogType by remember { mutableStateOf<String?>(null) } // "Income" or "Expense"
    var editingGeneticsTarget by remember { mutableStateOf<Pair<Bird, Boolean>?>(null) }

    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
    Scaffold(
        containerColor = Color.Transparent,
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

        val pairGeneticsForecast = remember(maleBird, femaleBird, pair.speciesName) {
            if (maleBird != null && femaleBird != null) {
                val spName = pair.speciesName.ifBlank { maleBird.speciesName.ifBlank { femaleBird.speciesName } }
                val fatherGen = AvianGeneticsEngine.extractGenetics(maleBird, isMale = true)
                val motherGen = AvianGeneticsEngine.extractGenetics(femaleBird, isMale = false)
                AvianGeneticsEngine.calculate(spName, fatherGen, motherGen)
            } else null
        }

        val pairCoiAnalysis = remember(maleBird, femaleBird, data.birds) {
            PedigreeAnalyzer.analyzeInbreeding(maleBird, femaleBird, data.birds)
        }

        val cardShape = RoundedCornerShape(20.dp)
        val outlineBorder = BorderStroke(0.75.dp, ext.divider)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Segmented Overview | Breeding toggle
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.34f)),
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
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (active) MaterialTheme.colorScheme.primary else Color.White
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
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = outlineBorder,
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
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
                                                speciesName = maleBird?.speciesName ?: pair.speciesName,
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
                                            .background(Brush.linearGradient(ext.heroGradientColors)),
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
                                            val femaleAccent = if (isDark) FemalePurpleDark else FemalePurple
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(2.dp)
                                                    .background(femaleAccent.copy(alpha = 0.6f))
                                            )
                                            PhotoThumbnail(
                                                path = femaleBird?.photoPaths?.firstOrNull().orEmpty().ifBlank { pair.photoPath },
                                                contentDescription = femaleName,
                                                size = 82.dp,
                                                circle = true,
                                                speciesName = femaleBird?.speciesName ?: pair.speciesName,
                                                borderColor = femaleAccent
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

                                // 3-Column Metrics Strip: Box | Season | Incubation
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = ext.secondarySurface,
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
                                        Box(Modifier.width(1.dp).height(28.dp).background(ext.divider))
                                        PairSummaryColumn(
                                            label = "Season",
                                            value = seasonText,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Box(Modifier.width(1.dp).height(28.dp).background(ext.divider))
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
                                            PairDotStatColumn(MaterialTheme.colorScheme.secondary, totalClutches.toString(), "Clutches", Modifier.weight(1f))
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

                        // POSSIBLE CHICKS SECTION (Live Genetics Engine)
                        item {
                            PairSectionTitle(title = "Possible chicks")
                            Spacer(Modifier.height(6.dp))
                            Card(
                                shape = cardShape,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = outlineBorder,
                                modifier = Modifier.fillMaxWidth().testTag("pair_genetics_forecast_card")
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f, fill = false),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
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
                                            Column {
                                                Text(
                                                    "Genetics Forecast",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    "Live mutation & carrier predictions",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        if (onOpenGenetics != null) {
                                            TextButton(
                                                onClick = {
                                                    val sp = pair.speciesName.ifBlank { maleBird?.speciesName.orEmpty() }
                                                    onOpenGenetics(pair.maleBirdId, pair.femaleBirdId, sp)
                                                },
                                                modifier = Modifier.testTag("pair_open_calculator_btn")
                                            ) {
                                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Calculator", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                    // Parent Genetics Selectors inside Pair Page
                                    val resolvedPairSpecies = pair.speciesName
                                        .ifBlank { maleBird?.speciesName.orEmpty() }
                                        .ifBlank { femaleBird?.speciesName.orEmpty() }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        ParentGeneticsChipCard(
                                            label = "Male Genes ♂",
                                            bird = maleBird,
                                            accentColor = SkyMaleBlue,
                                            canEdit = data.canManageBreeding && maleBird != null,
                                            onClick = { maleBird?.let { editingGeneticsTarget = it to true } },
                                            modifier = Modifier.weight(1f).testTag("pair_set_male_genetics_btn")
                                        )
                                        ParentGeneticsChipCard(
                                            label = "Female Genes ♀",
                                            bird = femaleBird,
                                            accentColor = if (isDark) FemalePurpleDark else FemalePurple,
                                            canEdit = data.canManageBreeding && femaleBird != null,
                                            onClick = { femaleBird?.let { editingGeneticsTarget = it to false } },
                                            modifier = Modifier.weight(1f).testTag("pair_set_female_genetics_btn")
                                        )
                                    }

                                    // Bloodline COI % compatibility banner
                                    if (maleBird != null && femaleBird != null) {
                                        PairInbreedingBanner(analysis = pairCoiAnalysis)
                                        if (onOpenSmartMate != null) {
                                            OutlinedButton(
                                                onClick = { onOpenSmartMate(maleBird.id.ifBlank { femaleBird.id }) },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .defaultMinSize(minHeight = 48.dp)
                                                    .testTag("pair_open_smart_mate_btn")
                                            ) {
                                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Compare Alternate Mates (Smart Mate)", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                    // Autosexing banner if present
                                    if (pairGeneticsForecast != null && pairGeneticsForecast.autosexingNotes.isNotEmpty()) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = EmeraldSuccess.copy(alpha = 0.12f),
                                            border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.35f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = EmeraldSuccess,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    pairGeneticsForecast.autosexingNotes.first(),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = EmeraldSuccess,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }

                                    if (pairGeneticsForecast != null) {
                                        val allOutcomes = (pairGeneticsForecast.maleOutcomes + pairGeneticsForecast.femaleOutcomes)
                                            .sortedByDescending { it.percentage }
                                            .distinctBy { "${it.gender}_${it.compoundName}_${it.splitTraits.joinToString()}" }
                                            .take(8)

                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                "Expected Offspring (${allOutcomes.size} outcomes · $resolvedPairSpecies):",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )

                                            allOutcomes.forEach { outcome ->
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                            ) {
                                                                Text(
                                                                    outcome.compoundName,
                                                                    style = MaterialTheme.typography.bodyMedium,
                                                                    fontWeight = FontWeight.Bold
                                                                )
                                                                Surface(
                                                                    shape = RoundedCornerShape(4.dp),
                                                                    color = if (outcome.gender == "Male") SkyMaleBlue.copy(alpha = 0.15f) else PinkFemaleRose.copy(alpha = 0.15f)
                                                                ) {
                                                                    Text(
                                                                        outcome.gender,
                                                                        style = MaterialTheme.typography.labelSmall,
                                                                        color = if (outcome.gender == "Male") SkyMaleBlue else PinkFemaleRose,
                                                                        fontWeight = FontWeight.Bold,
                                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                                    )
                                                                }
                                                            }
                                                            if (outcome.splitTraits.isNotEmpty()) {
                                                                Text(
                                                                    "Split for: ${outcome.splitTraits.joinToString(", ")}",
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                )
                                                            }
                                                        }
                                                        Surface(
                                                            shape = RoundedCornerShape(50),
                                                            color = MaterialTheme.colorScheme.primaryContainer
                                                        ) {
                                                            Text(
                                                                "${outcome.percentage.toInt()}%",
                                                                style = MaterialTheme.typography.labelMedium,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        Text(
                                            "Assign both a male and female bird or tap above to set parent mutations and preview possible chick outcomes.",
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
                                                .background(ext.secondarySurface)
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                "In: ${BreedingAnalytics.formatCurrency(totalIn, data.currencyCode)}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = ext.success
                                            )
                                            Text(
                                                "Out: ${BreedingAnalytics.formatCurrency(totalOut, data.currencyCode)}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = ext.alert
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
                                                    color = if (isInc) ext.success else ext.alert
                                                )
                                            }
                                            if (idx < pairLedgerLines.lastIndex) {
                                                HorizontalDivider(color = ext.divider)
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
                                                color = ext.successContainer,
                                                border = BorderStroke(1.dp, ext.success.copy(alpha = 0.25f)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .defaultMinSize(minHeight = 48.dp)
                                                    .clickable { ledgerDialogType = "Income" }
                                                    .testTag("pair_log_money_in_btn")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
                                                    horizontalArrangement = Arrangement.Center,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.Rounded.ArrowDownward, contentDescription = null, tint = ext.success, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(5.dp))
                                                    Text("Log money in", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = ext.success, maxLines = 1)
                                                }
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = ext.alertContainer,
                                                border = BorderStroke(1.dp, ext.alert.copy(alpha = 0.25f)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .defaultMinSize(minHeight = 48.dp)
                                                    .clickable { ledgerDialogType = "Expense" }
                                                    .testTag("pair_log_money_out_btn")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
                                                    horizontalArrangement = Arrangement.Center,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.Rounded.ArrowUpward, contentDescription = null, tint = ext.alert, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(5.dp))
                                                    Text("Log money out", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = ext.alert, maxLines = 1)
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
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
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
                                            Text("Edit pair", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                    if (pair.status !in listOf("Separated", "Retired")) {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = ext.secondarySurface,
                                            border = BorderStroke(1.dp, ext.divider),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 50.dp)
                                                .clickable { showUnpairConfirm = true }
                                                .testTag("unpair_birds_button")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(vertical = 13.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Rounded.LinkOff, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(8.dp))
                                                Text("Unpair birds", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                            }
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = ext.alertContainer,
                                        border = BorderStroke(1.dp, ext.alert.copy(alpha = 0.25f)),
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
                                            Icon(Icons.Rounded.Delete, contentDescription = null, tint = ext.alert, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text("Delete pair", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ext.alert)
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
                                            color = if (isSelected) Color.Transparent else ext.secondarySurface,
                                            border = if (isSelected) null else BorderStroke(0.75.dp, ext.divider),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .then(
                                                    if (isSelected) Modifier.background(
                                                        Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary))
                                                    ) else Modifier
                                                )
                                                .clickable {
                                                    selectedSeason = yr
                                                    userPickedSeason = true
                                                }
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
                                            Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary))
                                        )
                                )
                            }
                        }

                        // Filter clutches, eggs, and chicks strictly by selectedSeason
                        val seasonClutches = pairClutches.filter { c ->
                            extractSeasonYear(c.seasonLabel, c.layingStartDate, pairFallbackYear) == selectedSeason
                        }
                        val seasonClutchIds = seasonClutches.map { it.id }.toSet()
                        val allClutchIds = pairClutches.map { it.id }.toSet()
                        val seasonOrphanEggs = pairEggs.filter { egg ->
                            egg.clutchId !in allClutchIds &&
                                extractSeasonYear(egg.seasonLabel, egg.layingDate, pairFallbackYear) == selectedSeason
                        }
                        val seasonEggs = pairEggs.filter { egg ->
                            egg.clutchId in seasonClutchIds || egg in seasonOrphanEggs
                        }
                        val seasonChicks = pairChicks.filter { ch ->
                            if (ch.clutchId.isNotBlank() && ch.clutchId in allClutchIds) {
                                ch.clutchId in seasonClutchIds
                            } else {
                                extractSeasonYear("", ch.hatchDate, pairFallbackYear) == selectedSeason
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
                                val countText = if (seasonClutches.size == 1) "1 clutch" else "${seasonClutches.size} clutches"
                                Text(
                                    text = countText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (seasonClutches.isEmpty() && seasonEggs.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    title = "No Clutches in $selectedSeason",
                                    subtitle = "No clutches or eggs recorded for $selectedSeason. Select another year above or tap Add new clutch for ${pair.pairCode}."
                                )
                            }
                        } else {
                            items(seasonClutches, key = { it.id }) { clutch ->
                                val clutchEggs = pairEggs.filter { it.clutchId == clutch.id }
                                val clutchYear = extractSeasonYear(clutch.seasonLabel, clutch.layingStartDate, selectedSeason)
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(0.75.dp, ext.divider),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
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
                                                    text = "Season $clutchYear · ${clutchEggs.size} ${if (clutchEggs.size == 1) "egg" else "eggs"}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (data.canManageBreeding) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = ext.secondarySurface,
                                                    border = BorderStroke(0.75.dp, ext.divider),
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

                            if (seasonOrphanEggs.isNotEmpty()) {
                                item {
                                    Card(
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(0.75.dp, ext.divider),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text("Recorded Eggs ($selectedSeason)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            ClutchMultiSegmentBar(eggs = seasonOrphanEggs)
                                            seasonOrphanEggs.forEachIndexed { idx, egg ->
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
                                                            .background(ext.secondarySurface),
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
                                                if (idx < seasonOrphanEggs.lastIndex) {
                                                    HorizontalDivider(color = ext.divider)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Add new clutch button
                        if (data.canManageBreeding) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(0.75.dp, ext.divider),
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
                                                .background(ext.secondarySurface),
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

                        if (seasonChicks.isNotEmpty()) {
                            item {
                                PairSectionTitle(title = "Chicks from this pair ($selectedSeason)")
                                Spacer(Modifier.height(6.dp))
                                Card(
                                    shape = cardShape,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = outlineBorder,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        seasonChicks.forEachIndexed { idx, chick ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable { onOpenChickDetail(chick.id) }
                                                    .padding(vertical = 6.dp, horizontal = 4.dp)
                                                    .testTag("pair_chick_row_${chick.id}"),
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
                                                Icon(
                                                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                    contentDescription = "Open Chick Details",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                                )
                                            }
                                            if (idx < seasonChicks.lastIndex) {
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

    if (showUnpairConfirm && pair != null) {
        AlertDialog(
            onDismissRequest = { showUnpairConfirm = false },
            title = { Text("Unpair ${pair.pairCode}?") },
            text = {
                Text("Marks this pair as Separated while keeping all clutches and eggs intact. Both birds become Available so either can be deleted or re-paired.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdatePairStatus(pair, "Separated", BreedingAnalytics.todayIso(), "Unpaired from pair details")
                        showUnpairConfirm = false
                    },
                    modifier = Modifier.testTag("confirm_unpair_button")
                ) {
                    Text("Unpair")
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnpairConfirm = false }) { Text("Cancel") }
            }
        )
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
                        containerColor = ext.alert,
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
        var startDate by remember(selectedSeason) {
            mutableStateOf(
                if (selectedSeason == currentYearStr) BreedingAnalytics.todayIso()
                else "$selectedSeason-01-01"
            )
        }
        var mode by remember { mutableStateOf("Natural") }
        var season by remember(selectedSeason) { mutableStateOf(selectedSeason) }
        FormDialog(
            title = "Create Clutch for ${pair.pairCode}",
            onDismiss = { showCreateClutch = false },
            saveEnabled = clutchCode.isNotBlank(),
            onSave = {
                val cleanSeason = extractSeasonYear(season, startDate, selectedSeason)
                onSaveClutch(
                    Clutch(
                        clutchCode = clutchCode.trim(),
                        pairId = pair.id,
                        speciesId = pair.speciesId,
                        speciesName = pair.speciesName,
                        layingStartDate = startDate.trim(),
                        incubationMode = mode,
                        seasonLabel = cleanSeason,
                        status = "Active"
                    )
                )
                selectedSeason = cleanSeason
                userPickedSeason = true
                showCreateClutch = false
            }
        ) {
            OutlinedTextField(value = clutchCode, onValueChange = { clutchCode = it }, label = { Text("Clutch Code *") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            DatePickerField(label = "Laying Start Date", value = startDate, onDateSelected = { startDate = it })
            DropdownSelector("Incubation Mode", mode, listOf("Natural", "Incubator"), onSelect = { mode = it })
            OutlinedTextField(value = season, onValueChange = { season = it }, label = { Text("Season") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
        }
    }

    if (selectedEggDetail != null && pair != null) {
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

    if (activeEggForUpdate != null && pair != null) {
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

    if (eggToDelete != null && pair != null) {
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
                    colors = ButtonDefaults.buttonColors(containerColor = ext.alert)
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
        val eggSpecies = pair?.speciesName.orEmpty().ifBlank {
            data.species.firstOrNull { it.id == egg.speciesId }?.name.orEmpty()
        }
        FormDialog(
            title = "Candling Record — Egg #${egg.eggNumber}",
            onDismiss = {
                onClearEggCandlingAnalysis()
                candlingEgg = null
            },
            onSave = {
                val newStatus = when (result) {
                    "Fertile" -> "Fertile"
                    "Infertile" -> "Infertile"
                    else -> egg.status
                }
                onSaveEgg(egg.copy(candlingDate = date, candlingResult = result, candlingPhotoPath = candlePhoto, status = newStatus))
                onClearEggCandlingAnalysis()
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
            EggCandlingAiAssistantPanel(
                candlePhotoPath = candlePhoto,
                speciesHint = eggSpecies,
                layingDateIso = egg.layingDate,
                state = eggCandlingState,
                onAnalyzePhoto = onAnalyzeEggCandlingPhoto,
                onApplySuggestedResult = { suggested -> result = suggested },
                onPhotoSavedFromAi = { savedPath -> if (candlePhoto.isBlank()) candlePhoto = savedPath }
            )
        }
    }

    if (hatchingEgg != null) {
        val egg = hatchingEgg!!
        var hatchDate by remember { mutableStateOf(BreedingAnalytics.todayIso()) }
        var chickCode by remember { mutableStateOf("CHK-${egg.eggNumber}-${data.chicks.size + 1}") }
        var ring by remember { mutableStateOf("") }
        var rearingMode by remember(egg.id) {
            mutableStateOf(if (egg.incubationMode.equals("Incubator", ignoreCase = true)) "Hand Feeding" else "Parent Raised")
        }
        var schedule by remember(egg.id) {
            mutableStateOf(
                if (egg.incubationMode.equals("Incubator", ignoreCase = true)) "Every 3 hours formula"
                else "Parent raised"
            )
        }
        FormDialog(
            title = "Hatch Egg #${egg.eggNumber}",
            onDismiss = { hatchingEgg = null },
            saveLabel = "Hatch & Create Chick",
            onSave = {
                val finalSchedule = if (rearingMode == "Parent Raised") {
                    "Parent raised"
                } else {
                    schedule.ifBlank { "Every 3 hours formula" }
                }
                onHatchEggToChick(egg, hatchDate, 0.0, ring, chickCode, finalSchedule)
                hatchingEgg = null
            }
        ) {
            OutlinedTextField(value = chickCode, onValueChange = { chickCode = it }, label = { Text("Chick Code *") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            DatePickerField(label = "Actual Hatch Date", value = hatchDate, onDateSelected = { hatchDate = it })
            DropdownSelector(
                label = "Rearing Mode",
                selectedValue = rearingMode,
                options = listOf("Parent Raised", "Hand Feeding"),
                onSelect = { mode ->
                    rearingMode = mode
                    schedule = if (mode == "Parent Raised") "Parent raised" else "Every 3 hours formula"
                }
            )
            OutlinedTextField(value = ring, onValueChange = { ring = it }, label = { Text("Leg Ring (optional)") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            if (rearingMode == "Hand Feeding") {
                OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Feeding Schedule") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            }
        }
    }

    if (editingGeneticsTarget != null && pair != null) {
        val (targetBird, isMaleTarget) = editingGeneticsTarget!!
        val speciesForGenes = pair.speciesName.ifBlank { targetBird.speciesName }
        ParentGeneticsEditorDialog(
            bird = targetBird,
            isMale = isMaleTarget,
            speciesName = speciesForGenes,
            onDismiss = { editingGeneticsTarget = null },
            onSave = { updatedBird ->
                onSaveBird(updatedBird)
                editingGeneticsTarget = null
            }
        )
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
                accentColor = if (isIncome) ext.success else ext.alert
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
    AvibreedEggCard3D(
        egg = egg,
        useMetric = useMetric,
        canManage = canManage,
        onTurn = onTurn,
        onCandle = onCandle,
        onHatch = onHatch,
        onEdit = onEdit
    )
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
            val ext = LocalAviBreedColors.current
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(ext.heroGradientColors)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun ParentGeneticsChipCard(
    label: String,
    bird: Bird?,
    accentColor: Color,
    canEdit: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalAviBreedColors.current
    val vis = bird?.mutation?.trim().orEmpty()
    val spl = bird?.splitFor?.trim().orEmpty()
    val summaryText = when {
        bird == null -> "Unlinked bird"
        vis.isNotBlank() && spl.isNotBlank() -> "$vis · /$spl"
        vis.isNotBlank() -> vis
        spl.isNotBlank() -> "Normal /$spl"
        else -> "Normal · Tap to set"
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accentColor.copy(alpha = 0.09f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.30f)),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = canEdit, onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
                if (canEdit) {
                    Text(
                        text = if (vis.isBlank() && spl.isBlank()) "+ Set" else "Edit",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ext.accent
                    )
                }
            }
            Text(
                text = summaryText,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ParentGeneticsEditorDialog(
    bird: Bird,
    isMale: Boolean,
    speciesName: String,
    onDismiss: () -> Unit,
    onSave: (Bird) -> Unit,
) {
    val speciesGenes = remember(speciesName) { AvianGeneticsEngine.genesForSpecies(speciesName) }
    val initialGenetics = remember(bird.id, bird.mutation, bird.splitFor, isMale) {
        AvianGeneticsEngine.extractGenetics(bird, isMale = isMale)
    }
    var selectedVisuals by remember(bird.id) { mutableStateOf(initialGenetics.visualGenes.toSet()) }
    var selectedSplits by remember(bird.id) { mutableStateOf(initialGenetics.splitGenes.toSet()) }
    var customVisualInput by remember(bird.id) { mutableStateOf("") }

    val availableSplitGenes = remember(speciesGenes, isMale) {
        if (isMale) {
            speciesGenes.filter {
                it.inheritance == InheritanceType.AUTOSOMAL_RECESSIVE ||
                    it.inheritance == InheritanceType.SEX_LINKED_RECESSIVE
            }
        } else {
            speciesGenes.filter { it.inheritance == InheritanceType.AUTOSOMAL_RECESSIVE }
        }
    }

    FormDialog(
        title = "${if (isMale) "Male ♂" else "Female ♀"} Genetics",
        subtitle = "${bird.displayTitle()} · ${speciesName.ifBlank { "Species" }}",
        saveLabel = "Save & Calculate",
        onDismiss = onDismiss,
        onSave = {
            val extraVisuals = customVisualInput
                .split(",", "/", ";", "+")
                .map { it.trim() }
                .filter { it.isNotBlank() }
            val finalVisuals = (selectedVisuals + extraVisuals)
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .distinct()
            val finalSplits = selectedSplits
                .map { it.trim() }
                .filter { it.isNotBlank() && finalVisuals.none { v -> v.equals(it, ignoreCase = true) } }
                .distinct()
            onSave(
                bird.copy(
                    mutation = finalVisuals.joinToString(", ").take(160),
                    splitFor = finalSplits.joinToString(", ").take(160)
                )
            )
        }
    ) {
        Text(
            text = "Visual Mutations (Expressed Plumage)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            speciesGenes.forEach { gene ->
                val isSelected = selectedVisuals.any { it.equals(gene.name, ignoreCase = true) || it.equals(gene.id, ignoreCase = true) }
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        selectedVisuals = if (isSelected) {
                            selectedVisuals.filterNot { it.equals(gene.name, ignoreCase = true) || it.equals(gene.id, ignoreCase = true) }.toSet()
                        } else {
                            selectedVisuals + gene.name
                        }
                        if (!isSelected) {
                            selectedSplits = selectedSplits.filterNot { it.equals(gene.name, ignoreCase = true) }.toSet()
                        }
                    },
                    label = { Text(gene.name, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold) }
                )
            }
        }

        if (availableSplitGenes.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isMale) "Split / Carrier Traits" else "Split / Carrier Traits (Autosomal only for hens)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                availableSplitGenes.forEach { gene ->
                    val isVis = selectedVisuals.any { it.equals(gene.name, ignoreCase = true) }
                    val isSplit = selectedSplits.any { it.equals(gene.name, ignoreCase = true) }
                    FilterChip(
                        selected = isSplit,
                        enabled = !isVis,
                        onClick = {
                            selectedSplits = if (isSplit) {
                                selectedSplits.filterNot { it.equals(gene.name, ignoreCase = true) }.toSet()
                            } else {
                                selectedSplits + gene.name
                            }
                        },
                        label = { Text("/${gene.name}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }
        }

        OutlinedTextField(
            value = customVisualInput,
            onValueChange = { customVisualInput = it },
            label = { Text("Add Custom Mutation (optional)") },
            placeholder = { Text("e.g. Pastel, Double Factor") },
            singleLine = true,
            shape = AvibreedFieldShape,
            colors = avibreedFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun extractSeasonYear(seasonLabel: String, dateStr: String, fallback: String): String {
    val fromLabel = Regex("(19|20)\\d{2}").find(seasonLabel)?.value
    if (!fromLabel.isNullOrBlank()) return fromLabel
    val trimmed = dateStr.trim()
    if (trimmed.length >= 4 && trimmed.take(4).all { it.isDigit() }) {
        return trimmed.take(4)
    }
    return fallback
}
