package com.example.ui.genetics

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Bird
import com.example.domain.AvianGeneticsEngine
import com.example.domain.BirdCatalogHelpers
import com.example.domain.ChickOutcome
import com.example.domain.GeneticsCalculationResult
import com.example.domain.InheritanceType
import com.example.domain.ParentGenetics
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.AvibreedTopBar
import com.example.ui.components.PhotoThumbnail
import com.example.ui.components.avibreedFieldColors
import com.example.ui.theme.LocalAviBreedColors
import com.example.ui.theme.PinkFemaleRose
import com.example.ui.theme.SkyMaleBlue
import com.example.viewmodel.AviaryWorkspaceData

@Composable
fun GeneticsCalculatorScreen(
    data: AviaryWorkspaceData,
    initialSpecies: String = "",
    preselectedMaleBirdId: String? = null,
    preselectedFemaleBirdId: String? = null,
    onBack: () -> Unit,
    onOpenBirdDetail: (String) -> Unit = {},
) {
    val ext = LocalAviBreedColors.current

    val speciesOptions = remember(data.species) {
        val names = (data.species.map { it.name } + listOf(
            "Zebra Finch",
            "Budgerigar",
            "Cockatiel",
            "Lovebird",
            "Gouldian Finch",
            "Canary",
            "Indian Ringneck",
            "Green-Cheeked Conure",
            "Society / Bengalese Finch",
            "Java Sparrow",
            "Japanese Quail"
        )).distinct()
        BirdCatalogHelpers.sortSpeciesNamesMostCommonFirst(names)
    }

    var selectedSpecies by remember {
        mutableStateOf(
            initialSpecies.ifBlank {
                speciesOptions.firstOrNull { it.contains("Zebra", ignoreCase = true) }
                    ?: speciesOptions.firstOrNull()
                    ?: "Zebra Finch"
            }
        )
    }

    val availableGenes = remember(selectedSpecies) {
        AvianGeneticsEngine.genesForSpecies(selectedSpecies)
    }

    // Selected birds from aviary
    var selectedMaleBird by remember {
        mutableStateOf(data.birds.firstOrNull { it.id == preselectedMaleBirdId })
    }
    var selectedFemaleBird by remember {
        mutableStateOf(data.birds.firstOrNull { it.id == preselectedFemaleBirdId })
    }

    // Father visual & split selections
    var fatherVisualGenes by remember { mutableStateOf(setOf<String>()) }
    var fatherSplitGenes by remember { mutableStateOf(setOf<String>()) }

    // Mother visual & split selections
    var motherVisualGenes by remember { mutableStateOf(setOf<String>()) }
    var motherSplitGenes by remember { mutableStateOf(setOf<String>()) }

    // Dialog state for selecting aviary birds
    var showSelectMaleDialog by remember { mutableStateOf(false) }
    var showSelectFemaleDialog by remember { mutableStateOf(false) }

    // Calculation result state
    var calculationResult by remember { mutableStateOf<GeneticsCalculationResult?>(null) }
    var resultGenderFilter by remember { mutableIntStateOf(0) } // 0=All, 1=Males, 2=Females

    fun syncFromBird(bird: Bird, isMale: Boolean) {
        val vis = bird.mutation.split(",", "/", " ")
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.equals("Normal", ignoreCase = true) }
        val spl = (bird.splitFor.ifBlank { bird.customFields["Split for"].orEmpty() })
            .split(",", "/", " ")
            .map { it.trim() }
            .filter { it.isNotBlank() }

        if (isMale) {
            fatherVisualGenes = vis.toSet()
            fatherSplitGenes = spl.toSet()
        } else {
            motherVisualGenes = vis.toSet()
            // In female birds, sex-linked genes cannot be split
            val validSplits = spl.filter { s ->
                val match = availableGenes.firstOrNull { it.name.equals(s, ignoreCase = true) || it.id.equals(s, ignoreCase = true) }
                match?.inheritance != InheritanceType.SEX_LINKED_RECESSIVE
            }
            motherSplitGenes = validSplits.toSet()
        }
    }

    // Auto-sync initial birds if provided
    LaunchedEffect(preselectedMaleBirdId, preselectedFemaleBirdId) {
        val male = data.birds.firstOrNull { it.id == preselectedMaleBirdId }
        val female = data.birds.firstOrNull { it.id == preselectedFemaleBirdId }
        if (male != null) {
            selectedMaleBird = male
            if (initialSpecies.isBlank() && male.speciesName.isNotBlank()) selectedSpecies = male.speciesName
            syncFromBird(male, isMale = true)
        }
        if (female != null) {
            selectedFemaleBird = female
            if (initialSpecies.isBlank() && female.speciesName.isNotBlank()) selectedSpecies = female.speciesName
            syncFromBird(female, isMale = false)
        }
    }

    fun runCalculation() {
        val fatherGen = ParentGenetics(
            visualGenes = fatherVisualGenes.toList(),
            splitGenes = fatherSplitGenes.toList()
        )
        val motherGen = ParentGenetics(
            visualGenes = motherVisualGenes.toList(),
            splitGenes = motherSplitGenes.toList()
        )
        calculationResult = AvianGeneticsEngine.calculate(
            speciesName = selectedSpecies,
            father = fatherGen,
            mother = motherGen
        )
    }

    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                AvibreedTopBar(
                    title = "Genetics Calculator",
                    subtitle = "$selectedSpecies · Punnett Square Predictor",
                    onBack = onBack
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 48.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Species selector banner
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.8.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            "Select Species",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "Loads accurate avian ZZ/ZW chromosome mutations",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            fatherVisualGenes = emptySet()
                                            fatherSplitGenes = emptySet()
                                            motherVisualGenes = emptySet()
                                            motherSplitGenes = emptySet()
                                            selectedMaleBird = null
                                            selectedFemaleBird = null
                                            calculationResult = null
                                        }
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Reset")
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    speciesOptions.forEach { sp ->
                                        val selected = sp.equals(selectedSpecies, ignoreCase = true)
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                selectedSpecies = sp
                                                calculationResult = null
                                            },
                                            label = { Text(sp) },
                                            modifier = Modifier.testTag("species_chip_${sp.lowercase().replace(" ", "_")}")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Father (Male) Genetics Card
                    item {
                        ParentGeneticsConfigCard(
                            title = "Father (Male · ZZ)",
                            subtitle = if (selectedMaleBird != null) "Linked to ${selectedMaleBird?.displayTitle()}" else "Customize visual & split genes",
                            accentColor = SkyMaleBlue,
                            icon = Icons.Rounded.Male,
                            allGenes = availableGenes,
                            visualGenes = fatherVisualGenes,
                            splitGenes = fatherSplitGenes,
                            isFemale = false,
                            selectedBird = selectedMaleBird,
                            onPickFromAviaryClick = { showSelectMaleDialog = true },
                            onClearBird = {
                                selectedMaleBird = null
                                fatherVisualGenes = emptySet()
                                fatherSplitGenes = emptySet()
                            },
                            onToggleVisual = { geneName ->
                                fatherVisualGenes = if (geneName in fatherVisualGenes) fatherVisualGenes - geneName else fatherVisualGenes + geneName
                                // If visual, remove from split
                                if (geneName in fatherVisualGenes) fatherSplitGenes = fatherSplitGenes - geneName
                                calculationResult = null
                            },
                            onToggleSplit = { geneName ->
                                fatherSplitGenes = if (geneName in fatherSplitGenes) fatherSplitGenes - geneName else fatherSplitGenes + geneName
                                // If split, remove from visual
                                if (geneName in fatherSplitGenes) fatherVisualGenes = fatherVisualGenes - geneName
                                calculationResult = null
                            }
                        )
                    }

                    // Mother (Female) Genetics Card
                    item {
                        ParentGeneticsConfigCard(
                            title = "Mother (Female · ZW)",
                            subtitle = if (selectedFemaleBird != null) "Linked to ${selectedFemaleBird?.displayTitle()}" else "Customize visual & split genes",
                            accentColor = PinkFemaleRose,
                            icon = Icons.Rounded.Female,
                            allGenes = availableGenes,
                            visualGenes = motherVisualGenes,
                            splitGenes = motherSplitGenes,
                            isFemale = true,
                            selectedBird = selectedFemaleBird,
                            onPickFromAviaryClick = { showSelectFemaleDialog = true },
                            onClearBird = {
                                selectedFemaleBird = null
                                motherVisualGenes = emptySet()
                                motherSplitGenes = emptySet()
                            },
                            onToggleVisual = { geneName ->
                                motherVisualGenes = if (geneName in motherVisualGenes) motherVisualGenes - geneName else motherVisualGenes + geneName
                                if (geneName in motherVisualGenes) motherSplitGenes = motherSplitGenes - geneName
                                calculationResult = null
                            },
                            onToggleSplit = { geneName ->
                                motherSplitGenes = if (geneName in motherSplitGenes) motherSplitGenes - geneName else motherSplitGenes + geneName
                                if (geneName in motherSplitGenes) motherVisualGenes = motherVisualGenes - geneName
                                calculationResult = null
                            }
                        )
                    }

                    // Calculate Button
                    item {
                        Button(
                            onClick = { runCalculation() },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("calculate_possible_chicks_btn")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "See Possible Chicks",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Calculation Results
                    item {
                        AnimatedVisibility(
                            visible = calculationResult != null,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            calculationResult?.let { result ->
                                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                    // Autosexing banner if present
                                    if (result.autosexingNotes.isNotEmpty()) {
                                        Card(
                                            shape = RoundedCornerShape(18.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        "Autosexing Clutch Detected",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    result.autosexingNotes.forEach { note ->
                                                        Text(
                                                            note,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // Filter Tabs (All / Male Chicks / Female Chicks)
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(0.8.dp, ext.divider),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(4.dp),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            listOf("All Chicks", "Male Chicks (50%)", "Female Chicks (50%)").forEachIndexed { idx, label ->
                                                val active = resultGenderFilter == idx
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clickable { resultGenderFilter = idx }
                                                ) {
                                                    Box(
                                                        modifier = Modifier.padding(vertical = 8.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            label,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                                                            color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // Filtered outcomes list
                                    val outcomes = when (resultGenderFilter) {
                                        1 -> result.maleOutcomes
                                        2 -> result.femaleOutcomes
                                        else -> (result.maleOutcomes + result.femaleOutcomes)
                                    }

                                    outcomes.forEach { outcome ->
                                        ChickOutcomeCard(outcome = outcome)
                                    }

                                    // Genetics Engine Notes Card
                                    Card(
                                        shape = RoundedCornerShape(18.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(0.75.dp, ext.divider),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                                Text(
                                                    "Avian Inheritance Rules Summary",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            result.geneticsSummary.forEach { s ->
                                                Text(
                                                    "• $s",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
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

    // Select Male Bird Dialog
    if (showSelectMaleDialog) {
        val eligibleMales = remember(data.birds, selectedSpecies) {
            data.birds.filter {
                it.gender == "Male" &&
                    (selectedSpecies.isBlank() || it.speciesName.equals(selectedSpecies, ignoreCase = true) || it.speciesName.isBlank())
            }
        }
        AlertDialog(
            onDismissRequest = { showSelectMaleDialog = false },
            title = { Text("Select Father from Aviary") },
            text = {
                if (eligibleMales.isEmpty()) {
                    Text("No male ${selectedSpecies} found in your aviary birds catalog.")
                } else {
                    LazyColumn(
                        modifier = Modifier.height(280.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(eligibleMales, key = { it.id }) { bird ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .clickable {
                                        selectedMaleBird = bird
                                        syncFromBird(bird, isMale = true)
                                        showSelectMaleDialog = false
                                        calculationResult = null
                                    }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PhotoThumbnail(
                                    path = bird.photoPaths.firstOrNull().orEmpty(),
                                    contentDescription = bird.displayTitle(),
                                    size = 40.dp,
                                    circle = true,
                                    speciesName = bird.speciesName
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(bird.displayTitle(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${bird.mutation.ifBlank { "Normal" }} · ${bird.cageLabel.ifBlank { "No cage" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSelectMaleDialog = false }) { Text("Close") }
            }
        )
    }

    // Select Female Bird Dialog
    if (showSelectFemaleDialog) {
        val eligibleFemales = remember(data.birds, selectedSpecies) {
            data.birds.filter {
                it.gender == "Female" &&
                    (selectedSpecies.isBlank() || it.speciesName.equals(selectedSpecies, ignoreCase = true) || it.speciesName.isBlank())
            }
        }
        AlertDialog(
            onDismissRequest = { showSelectFemaleDialog = false },
            title = { Text("Select Mother from Aviary") },
            text = {
                if (eligibleFemales.isEmpty()) {
                    Text("No female ${selectedSpecies} found in your aviary birds catalog.")
                } else {
                    LazyColumn(
                        modifier = Modifier.height(280.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(eligibleFemales, key = { it.id }) { bird ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .clickable {
                                        selectedFemaleBird = bird
                                        syncFromBird(bird, isMale = false)
                                        showSelectFemaleDialog = false
                                        calculationResult = null
                                    }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PhotoThumbnail(
                                    path = bird.photoPaths.firstOrNull().orEmpty(),
                                    contentDescription = bird.displayTitle(),
                                    size = 40.dp,
                                    circle = true,
                                    speciesName = bird.speciesName
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(bird.displayTitle(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${bird.mutation.ifBlank { "Normal" }} · ${bird.cageLabel.ifBlank { "No cage" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSelectFemaleDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun ParentGeneticsConfigCard(
    title: String,
    subtitle: String,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    allGenes: List<com.example.domain.GeneTrait>,
    visualGenes: Set<String>,
    splitGenes: Set<String>,
    isFemale: Boolean,
    selectedBird: Bird?,
    onPickFromAviaryClick: () -> Unit,
    onClearBird: () -> Unit,
    onToggleVisual: (String) -> Unit,
    onToggleSplit: (String) -> Unit,
) {
    val ext = LocalAviBreedColors.current
    var searchQuery by remember { mutableStateOf("") }

    val filteredGenes = remember(allGenes, searchQuery) {
        if (searchQuery.isBlank()) allGenes
        else allGenes.filter { it.name.contains(searchQuery, ignoreCase = true) || it.id.contains(searchQuery, ignoreCase = true) }
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.85.dp, ext.divider),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accentColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
                    }
                    Column {
                        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                OutlinedButton(
                    onClick = onPickFromAviaryClick,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(if (selectedBird != null) "Change" else "Choose Bird", style = MaterialTheme.typography.labelSmall)
                }
            }

            if (selectedBird != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.08f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Selected: ${selectedBird.displayTitle()} (${selectedBird.mutation.ifBlank { "Normal" }})",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor
                    )
                    IconButton(onClick = onClearBird, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Rounded.Clear, contentDescription = "Clear", tint = accentColor, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Quick search field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Filter mutation genes") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            // Visual Mutations Section
            Text(
                "Visual Mutations (Bird Expresses)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                filteredGenes.forEach { gene ->
                    val isPicked = gene.name in visualGenes || gene.id in visualGenes
                    FilterChip(
                        selected = isPicked,
                        onClick = { onToggleVisual(gene.name) },
                        label = { Text(gene.name) },
                        leadingIcon = if (isPicked) {
                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accentColor,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // Split / Carrier Genes Section
            Text(
                "Split / Carrier Genes (Hidden in Genotype)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            if (isFemale) {
                Text(
                    "Note: In female birds (ZW), sex-linked genes (Fawn, Ino, Cinnamon, etc.) cannot be carried as splits because hens only possess one Z chromosome.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                filteredGenes.forEach { gene ->
                    // If female and sex-linked, disable split
                    val isSexLinked = gene.inheritance == InheritanceType.SEX_LINKED_RECESSIVE
                    val isAllowed = !(isFemale && isSexLinked)
                    val isPicked = gene.name in splitGenes || gene.id in splitGenes
                    FilterChip(
                        selected = isPicked,
                        enabled = isAllowed,
                        onClick = { if (isAllowed) onToggleSplit(gene.name) },
                        label = { Text(if (!isAllowed) "${gene.name} (Z-linked)" else "/${gene.name}") },
                        leadingIcon = if (isPicked) {
                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                        } else null
                    )
                }
            }
        }
    }
}

@Composable
private fun ChickOutcomeCard(outcome: ChickOutcome) {
    val ext = LocalAviBreedColors.current
    val isMale = outcome.gender == "Male"
    val genderColor = if (isMale) SkyMaleBlue else PinkFemaleRose

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, ext.divider),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(genderColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (isMale) Icons.Rounded.Male else Icons.Rounded.Female,
                            contentDescription = null,
                            tint = genderColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            outcome.compoundName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${outcome.gender} Chick",
                            style = MaterialTheme.typography.bodySmall,
                            color = genderColor
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                ) {
                    Text(
                        "${outcome.percentage}%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(color = ext.divider.copy(alpha = 0.6f))

            // Visual traits and split traits chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                outcome.visualTraits.forEach { vis ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    ) {
                        Text(
                            vis,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                outcome.splitTraits.forEach { spl ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ext.secondarySurface,
                        border = BorderStroke(0.6.dp, ext.divider)
                    ) {
                        Text(
                            "Split: $spl",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
