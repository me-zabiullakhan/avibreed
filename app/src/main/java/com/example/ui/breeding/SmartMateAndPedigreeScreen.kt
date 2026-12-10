package com.example.ui.breeding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Bird
import com.example.data.model.BreedingPair
import com.example.domain.AvianGeneticsEngine
import com.example.domain.BreedingAnalytics
import com.example.domain.InbreedingAnalysis
import com.example.domain.MateCandidateScore
import com.example.domain.PedigreeAnalyzer
import com.example.domain.PedigreeTreeNode
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.DropdownSelector
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MinimalScreenHeader
import com.example.ui.components.PhotoThumbnail
import com.example.ui.theme.LocalAviBreedColors
import com.example.ui.theme.PinkFemaleRose
import com.example.ui.theme.SkyMaleBlue
import com.example.viewmodel.AviaryWorkspaceData

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartMateFinderScreen(
    data: AviaryWorkspaceData,
    preselectedBirdId: String? = null,
    onBack: () -> Unit,
    onOpenBirdDetail: (String) -> Unit,
    onSavePair: (BreedingPair) -> Unit,
    onOpenBreeding: () -> Unit = {},
) {
    val ext = LocalAviBreedColors.current
    val activeBirds = remember(data.birds) {
        data.birds.filter { !it.archived && it.availabilityStatus !in listOf("Sold", "Deceased") }
    }
    var selectedBirdId by remember(preselectedBirdId, activeBirds) {
        mutableStateOf(
            preselectedBirdId?.takeIf { id -> activeBirds.any { it.id == id } }
                ?: activeBirds.firstOrNull()?.id.orEmpty()
        )
    }
    val focalBird = remember(selectedBirdId, activeBirds) {
        activeBirds.firstOrNull { it.id == selectedBirdId }
    }
    var targetTrait by remember(focalBird?.speciesName) { mutableStateOf("") }
    var pairConfirmTarget by remember { mutableStateOf<MateCandidateScore?>(null) }
    var pedigreeDialogBird by remember { mutableStateOf<Bird?>(null) }

    val availableTraits = remember(focalBird?.speciesName) {
        val sp = focalBird?.speciesName.orEmpty()
        if (sp.isBlank()) emptyList()
        else AvianGeneticsEngine.genesForSpecies(sp).map { it.name }.take(14)
    }

    val rankedMates = remember(focalBird, data.birds, data.pairs, targetTrait) {
        if (focalBird == null) emptyList()
        else PedigreeAnalyzer.rankMatesForBird(
            focalBird = focalBird,
            allBirds = data.birds,
            allPairs = data.pairs,
            targetTraitFilter = targetTrait
        )
    }

    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                MinimalScreenHeader(
                    title = "Smart Mate Finder",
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
                    if (activeBirds.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No Birds Available",
                                subtitle = "Add male and female birds to your aviary to compute bloodline COI % and mate compatibility."
                            )
                        }
                    } else {
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(0.75.dp, ext.divider),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Rounded.Favorite,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                "Select Focal Bird",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                "Ranks mates by Wright's COI %, breeding readiness, and offspring genetics",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    val birdLabels = activeBirds.map { "${it.displayTitle()} (${it.gender} · ${it.speciesName})" }
                                    val selectedLabel = focalBird?.let { "${it.displayTitle()} (${it.gender} · ${it.speciesName})" }.orEmpty()
                                    DropdownSelector(
                                        label = "Focal Bird",
                                        selectedValue = selectedLabel,
                                        options = birdLabels,
                                        onSelect = { chosen ->
                                            val idx = birdLabels.indexOf(chosen)
                                            if (idx in activeBirds.indices) {
                                                selectedBirdId = activeBirds[idx].id
                                            }
                                        }
                                    )

                                    if (focalBird != null) {
                                        val focalGenetics = remember(focalBird) {
                                            AvianGeneticsEngine.extractGenetics(
                                                focalBird,
                                                isMale = focalBird.gender.equals("Male", ignoreCase = true)
                                            )
                                        }
                                        val hasFocalGenetics = focalGenetics.visualGenes.isNotEmpty() || focalGenetics.splitGenes.isNotEmpty()
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = ext.secondarySurface,
                                            border = BorderStroke(0.75.dp, ext.divider),
                                            modifier = Modifier.fillMaxWidth().testTag("focal_genetics_summary_box")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    "Focal Uploaded Genetics",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = if (hasFocalGenetics) {
                                                        val vis = focalGenetics.visualGenes.joinToString(" + ").ifBlank { "Normal" }
                                                        val spl = focalGenetics.splitGenes.joinToString(", ")
                                                        if (spl.isNotBlank()) "Visual: $vis · Split: $spl" else "Visual: $vis"
                                                    } else {
                                                        "No genetics uploaded on ${focalBird.displayTitle()} yet. Edit bird profile to rank mates producing identical genetics."
                                                    },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }

                                        if (availableTraits.isNotEmpty()) {
                                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text(
                                                    "Filter by Specific Offspring Trait (Optional)",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .horizontalScroll(rememberScrollState()),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    FilterChip(
                                                        selected = targetTrait.isBlank(),
                                                        onClick = { targetTrait = "" },
                                                        label = {
                                                            Text(
                                                                if (hasFocalGenetics) "Match Same Genetics" else "All Morphs",
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        },
                                                        modifier = Modifier.testTag("mate_filter_all")
                                                    )
                                                    availableTraits.forEach { trait ->
                                                        FilterChip(
                                                            selected = targetTrait == trait,
                                                            onClick = { targetTrait = if (targetTrait == trait) "" else trait },
                                                            label = { Text(trait, fontWeight = FontWeight.Bold) }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (focalBird != null) {
                                        OutlinedButton(
                                            onClick = { pedigreeDialogBird = focalBird },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("smart_mate_view_pedigree_btn")
                                        ) {
                                            Icon(Icons.Rounded.AccountTree, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("View 4-Gen Pedigree Tree for ${focalBird.displayTitle()}", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        if (rankedMates.isEmpty() && focalBird != null) {
                            item {
                                EmptyStateCard(
                                    title = "No Compatible Mates Found",
                                    subtitle = "No active opposite-sex ${focalBird.speciesName} candidates are available in this aviary yet."
                                )
                            }
                        } else {
                            items(rankedMates, key = { it.candidate.id }) { match ->
                                MateMatchCard(
                                    focalBird = focalBird!!,
                                    match = match,
                                    targetTrait = targetTrait,
                                    canCreatePair = data.canManageBreeding,
                                    onOpenCandidate = { onOpenBirdDetail(match.candidate.id) },
                                    onViewPedigree = { pedigreeDialogBird = match.candidate },
                                    onPairSelected = { pairConfirmTarget = match }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (pedigreeDialogBird != null) {
        val target = pedigreeDialogBird!!
        val tree = remember(target.id, data.birds) {
            PedigreeAnalyzer.buildPedigreeTree(target, data.birds, maxGenerations = 3)
        }
        AlertDialog(
            onDismissRequest = { pedigreeDialogBird = null },
            title = {
                Text(
                    "4-Gen Pedigree · ${target.displayTitle()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PedigreeTreeVisualContent(
                        tree = tree,
                        onSelectBird = { clickedId ->
                            pedigreeDialogBird = null
                            onOpenBirdDetail(clickedId)
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { pedigreeDialogBird = null }) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (pairConfirmTarget != null && focalBird != null) {
        val chosen = pairConfirmTarget!!
        val cand = chosen.candidate
        val (male, female) = if (focalBird.gender == "Female" || cand.gender == "Male") {
            cand to focalBird
        } else {
            focalBird to cand
        }
        AlertDialog(
            onDismissRequest = { pairConfirmTarget = null },
            title = { Text("Create Breeding Pair?", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "${male.displayTitle()} ♂ × ${female.displayTitle()} ♀",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "COI Risk: ${chosen.inbreeding.riskTier} (${"%.1f".format(chosen.inbreeding.coiPercent)}%) — ${chosen.inbreeding.relationshipSummary}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (chosen.alreadyPairedElsewhere) {
                        Text(
                            "Note: ${cand.displayTitle()} is already listed in an active pair.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.warning,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newPair = BreedingPair(
                            pairCode = "P-${data.pairs.size + 1}",
                            maleBirdId = male.id,
                            femaleBirdId = female.id,
                            maleLabel = male.displayTitle(),
                            femaleLabel = female.displayTitle(),
                            speciesId = male.speciesId.ifBlank { female.speciesId },
                            speciesName = male.speciesName.ifBlank { female.speciesName },
                            pairingDate = BreedingAnalytics.todayIso(),
                            cageId = male.cageId.ifBlank { female.cageId },
                            cageLabel = male.cageLabel.ifBlank { female.cageLabel },
                            status = "Newly Paired"
                        )
                        onSavePair(newPair)
                        pairConfirmTarget = null
                        onOpenBreeding()
                    },
                    modifier = Modifier.testTag("confirm_smart_mate_pair_btn")
                ) {
                    Text("Create Pair", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pairConfirmTarget = null }) {
                    Text("Cancel", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MateMatchCard(
    focalBird: Bird,
    match: MateCandidateScore,
    targetTrait: String,
    canCreatePair: Boolean,
    onOpenCandidate: () -> Unit,
    onViewPedigree: () -> Unit,
    onPairSelected: () -> Unit,
) {
    val ext = LocalAviBreedColors.current
    val cand = match.candidate
    val coiColor = coiRiskColor(match.inbreeding.riskTier)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, ext.divider),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mate_candidate_card_${cand.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.clickable(onClick = onOpenCandidate)
            ) {
                PhotoThumbnail(
                    path = cand.photoPaths.firstOrNull().orEmpty(),
                    contentDescription = cand.displayTitle(),
                    size = 52.dp,
                    circle = true,
                    speciesName = cand.speciesName,
                    borderColor = if (cand.gender == "Female") PinkFemaleRose else SkyMaleBlue
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        cand.displayTitle(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        listOfNotNull(
                            cand.gender,
                            cand.mutation.takeIf { it.isNotBlank() },
                            match.readinessNote
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "${match.overallScore}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            "MATCH",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // COI Badge + Shared ancestor note
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = coiColor.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, coiColor.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (match.inbreeding.riskTier in listOf("Outcross", "Low")) Icons.Rounded.Shield else Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = coiColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${match.inbreeding.riskTier} · ${"%.1f".format(match.inbreeding.coiPercent)}% COI",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = coiColor
                        )
                        Text(
                            match.inbreeding.relationshipSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (match.candidateGeneticsSummary.isNotBlank() || match.geneticsMatchReason.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Uploaded Genetics: ${match.candidateGeneticsSummary.ifBlank { "Normal" }}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (match.sameGeneticsMatchPct > 0.0) {
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "${match.sameGeneticsMatchPct.toInt()}% Same",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        if (match.geneticsMatchReason.isNotBlank()) {
                            Text(
                                match.geneticsMatchReason,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (targetTrait.isNotBlank()) {
                Text(
                    "Target '$targetTrait' Offspring Chance: ${"%.0f".format(match.targetMatchPct)}%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (match.topOffspring.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    match.topOffspring.take(3).forEach { outcome ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ext.secondarySurface,
                            border = BorderStroke(0.75.dp, ext.divider)
                        ) {
                            Text(
                                "${outcome.percentage.toInt()}% ${outcome.compoundName} (${outcome.gender.take(1)})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onViewPedigree,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Rounded.AccountTree, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Pedigree", fontWeight = FontWeight.Bold)
                }
                if (canCreatePair) {
                    Button(
                        onClick = onPairSelected,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("pair_with_candidate_${cand.id}")
                    ) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Pair Now", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun PairInbreedingBanner(
    analysis: InbreedingAnalysis,
    modifier: Modifier = Modifier,
) {
    val color = coiRiskColor(analysis.riskTier)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.38f)),
        modifier = modifier.fillMaxWidth().testTag("pair_coi_banner")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (analysis.riskTier in listOf("Outcross", "Low")) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Bloodline COI: ${"%.1f".format(analysis.coiPercent)}% · ${analysis.riskTier}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Text(
                    analysis.relationshipSummary + if (analysis.sharedAncestors.isNotEmpty()) {
                        " (Shared: ${analysis.sharedAncestors.take(2).joinToString(", ") { it.displayTitle() }})"
                    } else {
                        ""
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun BirdPedigreeTreeSection(
    bird: Bird,
    allBirds: List<Bird>,
    onSelectBird: (String) -> Unit,
    onFindBestMate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalAviBreedColors.current
    var expanded by remember(bird.id) { mutableStateOf(false) }
    val tree = remember(bird.id, allBirds) {
        PedigreeAnalyzer.buildPedigreeTree(bird, allBirds, maxGenerations = 3)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, ext.divider),
        modifier = modifier.fillMaxWidth().testTag("bird_pedigree_tree_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .testTag("toggle_pedigree_tree_btn"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.AccountTree, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                    }
                    Column {
                        Text("4-Generation Family Tree", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            if (expanded) "Tap any ancestor to inspect lineage" else "Tap to expand ancestors & great-grandparents",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse Tree" else "Expand Tree",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            AnimatedVisibility(visible = expanded) {
                PedigreeTreeVisualContent(
                    tree = tree,
                    onSelectBird = onSelectBird
                )
            }

            OutlinedButton(
                onClick = onFindBestMate,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("bird_find_best_mate_btn")
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Find Best Mate (COI & Genetics)", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PedigreeTreeVisualContent(
    tree: PedigreeTreeNode,
    onSelectBird: (String) -> Unit,
) {
    val ext = LocalAviBreedColors.current
    val father = tree.fatherNode
    val mother = tree.motherNode
    val grandParents = listOfNotNull(
        father?.fatherNode?.let { "Paternal Grandfather" to it },
        father?.motherNode?.let { "Paternal Grandmother" to it },
        mother?.fatherNode?.let { "Maternal Grandfather" to it },
        mother?.motherNode?.let { "Maternal Grandmother" to it },
    )
    val greatGrandParents = buildList {
        father?.fatherNode?.fatherNode?.takeIf { it.hasKnownLineage }?.let { add("Sire · Sire · Sire" to it) }
        father?.fatherNode?.motherNode?.takeIf { it.hasKnownLineage }?.let { add("Sire · Sire · Dam" to it) }
        father?.motherNode?.fatherNode?.takeIf { it.hasKnownLineage }?.let { add("Sire · Dam · Sire" to it) }
        father?.motherNode?.motherNode?.takeIf { it.hasKnownLineage }?.let { add("Sire · Dam · Dam" to it) }
        mother?.fatherNode?.fatherNode?.takeIf { it.hasKnownLineage }?.let { add("Dam · Sire · Sire" to it) }
        mother?.fatherNode?.motherNode?.takeIf { it.hasKnownLineage }?.let { add("Dam · Sire · Dam" to it) }
        mother?.motherNode?.fatherNode?.takeIf { it.hasKnownLineage }?.let { add("Dam · Dam · Sire" to it) }
        mother?.motherNode?.motherNode?.takeIf { it.hasKnownLineage }?.let { add("Dam · Dam · Dam" to it) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Generation 1: Parents
        Text("GEN 1 · PARENTS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            AncestorNodePill(
                role = "Father (Sire) ♂",
                node = father,
                accent = SkyMaleBlue,
                onSelectBird = onSelectBird,
                modifier = Modifier.weight(1f)
            )
            AncestorNodePill(
                role = "Mother (Dam) ♀",
                node = mother,
                accent = PinkFemaleRose,
                onSelectBird = onSelectBird,
                modifier = Modifier.weight(1f)
            )
        }

        // Generation 2: Grandparents
        Text("GEN 2 · GRANDPARENTS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (grandParents.none { it.second.hasKnownLineage }) {
            Text(
                "No grandparent records linked yet. Link parents on Sire/Dam profiles to build deeper lineage.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                grandParents.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { (role, node) ->
                            AncestorNodePill(
                                role = role,
                                node = node,
                                accent = if (role.contains("Father")) SkyMaleBlue else PinkFemaleRose,
                                onSelectBird = onSelectBird,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        // Generation 3: Great-Grandparents
        if (greatGrandParents.isNotEmpty()) {
            HorizontalDivider(color = ext.divider)
            Text("GEN 3 · GREAT-GRANDPARENTS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                greatGrandParents.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { (role, node) ->
                            AncestorNodePill(
                                role = role,
                                node = node,
                                accent = MaterialTheme.colorScheme.secondary,
                                onSelectBird = onSelectBird,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun AncestorNodePill(
    role: String,
    node: PedigreeTreeNode?,
    accent: Color,
    onSelectBird: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalAviBreedColors.current
    val linkedBird = node?.bird
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ext.secondarySurface,
        border = BorderStroke(0.75.dp, if (linkedBird != null) accent.copy(alpha = 0.45f) else ext.divider),
        modifier = modifier.clickable(enabled = linkedBird != null) {
            linkedBird?.id?.let(onSelectBird)
        }
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(accent))
                Text(
                    role,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                node?.displayTitle ?: "Unknown",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = if (node?.hasKnownLineage == true) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (linkedBird != null && linkedBird.mutation.isNotBlank()) {
                Text(
                    linkedBird.mutation,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun coiRiskColor(riskTier: String): Color {
    val ext = LocalAviBreedColors.current
    return when (riskTier) {
        "Outcross" -> ext.success
        "Low" -> MaterialTheme.colorScheme.primary
        "Moderate" -> ext.warning
        else -> ext.alert
    }
}
