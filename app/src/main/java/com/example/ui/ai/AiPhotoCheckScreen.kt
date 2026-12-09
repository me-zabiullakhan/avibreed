package com.example.ui.ai

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Bird
import com.example.domain.BirdCatalogHelpers
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.DropdownSelector
import com.example.ui.components.MinimalScreenHeader
import com.example.ui.components.PhotoThumbnail
import com.example.ui.components.PillTone
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalAviBreedColors
import com.example.util.AiVisionUiState
import com.example.util.BirdPhotoAnalysisResult
import com.example.util.EggCandlingAnalysisResult
import com.example.viewmodel.AviaryWorkspaceData
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiPhotoCheckScreen(
    data: AviaryWorkspaceData,
    preselectedBirdId: String? = null,
    birdPhotoState: AiVisionUiState<BirdPhotoAnalysisResult>,
    eggCandlingState: AiVisionUiState<EggCandlingAnalysisResult>,
    onAnalyzeBirdPhoto: (Uri?, String?, String) -> Unit,
    onAnalyzeEggCandlingPhoto: (Uri?, String?, String, Long?) -> Unit,
    onClearBirdAnalysis: () -> Unit,
    onClearEggAnalysis: () -> Unit,
    onSaveBird: (Bird) -> Unit,
    onBack: () -> Unit,
    onOpenBirdDetail: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val ext = LocalAviBreedColors.current

    DisposableEffect(Unit) {
        onDispose {
            onClearBirdAnalysis()
            onClearEggAnalysis()
        }
    }

    var mode by remember { mutableStateOf("BIRD") } // "BIRD" | "EGG"

    val activeBirds = remember(data.birds) {
        data.birds.filter { !it.archived && it.availabilityStatus !in listOf("Sold", "Deceased") }
    }
    var selectedBirdId by remember(preselectedBirdId, activeBirds) {
        mutableStateOf(
            preselectedBirdId?.takeIf { id -> activeBirds.any { it.id == id } }.orEmpty()
        )
    }
    val selectedBird = remember(selectedBirdId, activeBirds) {
        activeBirds.firstOrNull { it.id == selectedBirdId }
    }

    val speciesOptions = remember(data.species) {
        val sorted = BirdCatalogHelpers.sortSpeciesMostCommonFirst(data.species).map { it.name }
        if (sorted.isNotEmpty()) sorted else listOf("Zebra Finch", "Budgerigar", "Cockatiel", "Lovebirds")
    }
    var speciesHint by remember(selectedBird?.id, speciesOptions) {
        mutableStateOf(
            selectedBird?.speciesName?.takeIf { it.isNotBlank() }
                ?: speciesOptions.firstOrNull().orEmpty()
        )
    }

    var selectedGenes by remember { mutableStateOf(setOf<String>()) }
    LaunchedEffect(birdPhotoState) {
        if (birdPhotoState is AiVisionUiState.Success) {
            val defaults = birdPhotoState.result.matchedCatalogGenes.ifEmpty {
                birdPhotoState.result.visualTraits
            }
            selectedGenes = defaults.toSet()
        }
    }

    val birdPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAnalyzeBirdPhoto(uri, null, speciesHint)
        }
    }

    val activeEggs = remember(data.eggs) {
        data.eggs.filter { it.status !in listOf("Hatched", "Removed", "Broken") }
    }
    var selectedEggId by remember(activeEggs) {
        mutableStateOf(activeEggs.firstOrNull()?.id.orEmpty())
    }
    val selectedEgg = remember(selectedEggId, activeEggs) {
        activeEggs.firstOrNull { it.id == selectedEggId }
    }
    var eggSpeciesHint by remember(selectedEgg?.id, speciesOptions) {
        val eggSpecies = selectedEgg?.let { egg ->
            data.species.firstOrNull { it.id == egg.speciesId }?.name
                ?: data.pairs.firstOrNull { it.id == egg.pairId }?.speciesName
        }.orEmpty()
        mutableStateOf(eggSpecies.ifBlank { speciesOptions.firstOrNull().orEmpty() })
    }
    val eggDaysIncubated = remember(selectedEgg?.layingDate) {
        computeDaysSinceIso(selectedEgg?.layingDate.orEmpty())
    }

    val eggPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAnalyzeEggCandlingPhoto(uri, null, eggSpeciesHint, eggDaysIncubated)
        }
    }

    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                MinimalScreenHeader(
                    title = "AI Photo Check",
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = mode == "BIRD",
                                onClick = { mode = "BIRD" },
                                leadingIcon = { Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text("Bird Morph & Wellness", fontWeight = FontWeight.Bold) },
                                modifier = Modifier.weight(1f).testTag("ai_mode_bird_chip")
                            )
                            FilterChip(
                                selected = mode == "EGG",
                                onClick = { mode = "EGG" },
                                leadingIcon = { Icon(Icons.Rounded.Egg, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text("Egg Candling Check", fontWeight = FontWeight.Bold) },
                                modifier = Modifier.weight(1f).testTag("ai_mode_egg_chip")
                            )
                        }
                    }

                    if (mode == "BIRD") {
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
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Bird Photo Mutation & Wellness", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text(
                                                "Identify probable plumage mutations and visual condition notes from a photo",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    val birdLabels = listOf("Standalone / Unlinked Bird") + activeBirds.map { "${it.displayTitle()} (${it.speciesName})" }
                                    val selectedLabel = selectedBird?.let { "${it.displayTitle()} (${it.speciesName})" } ?: "Standalone / Unlinked Bird"
                                    DropdownSelector(
                                        label = "Link to Bird (Optional)",
                                        selectedValue = selectedLabel,
                                        options = birdLabels,
                                        onSelect = { chosen ->
                                            val idx = birdLabels.indexOf(chosen)
                                            selectedBirdId = if (idx <= 0) "" else activeBirds.getOrNull(idx - 1)?.id.orEmpty()
                                        }
                                    )

                                    DropdownSelector(
                                        label = "Species Context",
                                        selectedValue = speciesHint,
                                        options = (listOf(speciesHint) + speciesOptions).filter { it.isNotBlank() }.distinct(),
                                        onSelect = { speciesHint = it }
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Button(
                                            onClick = {
                                                birdPhotoPicker.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            enabled = birdPhotoState !is AiVisionUiState.Loading,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("ai_pick_bird_photo_btn")
                                        ) {
                                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Pick Bird Photo", fontWeight = FontWeight.Bold)
                                        }

                                        val existingPhoto = selectedBird?.photoPaths?.firstOrNull().orEmpty()
                                        if (existingPhoto.isNotBlank()) {
                                            OutlinedButton(
                                                onClick = { onAnalyzeBirdPhoto(null, existingPhoto, speciesHint) },
                                                enabled = birdPhotoState !is AiVisionUiState.Loading,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .defaultMinSize(minHeight = 48.dp)
                                                    .testTag("ai_analyze_saved_bird_photo_btn")
                                            ) {
                                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Saved Photo", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            when (birdPhotoState) {
                                AiVisionUiState.Idle -> Unit
                                AiVisionUiState.Loading -> AiLoadingCard("Analyzing bird plumage, markings & posture...")
                                is AiVisionUiState.Error -> AiErrorCard(birdPhotoState.message)
                                is AiVisionUiState.Success -> {
                                    val res = birdPhotoState.result
                                    val allSuggestedGenes = (res.matchedCatalogGenes + res.visualTraits).distinct()
                                    Card(
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth().testTag("ai_bird_result_card")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                if (birdPhotoState.imagePath.isNotBlank()) {
                                                    PhotoThumbnail(
                                                        path = birdPhotoState.imagePath,
                                                        contentDescription = res.probableMorph,
                                                        size = 64.dp,
                                                        speciesName = res.detectedSpecies
                                                    )
                                                }
                                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Text(
                                                            res.probableMorph,
                                                            style = MaterialTheme.typography.titleMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.weight(1f, fill = false)
                                                        )
                                                        StatusPill(
                                                            "${res.confidenceLevel} conf.",
                                                            when (res.confidenceLevel) {
                                                                "High" -> PillTone.SUCCESS
                                                                "Low" -> PillTone.WARNING
                                                                else -> PillTone.PRIMARY
                                                            }
                                                        )
                                                    }
                                                    Text(
                                                        "Detected Species: ${res.detectedSpecies}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }

                                            if (allSuggestedGenes.isNotEmpty()) {
                                                HorizontalDivider(color = ext.divider)
                                                Text(
                                                    "Tap traits to include when saving to bird profile:",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    allSuggestedGenes.forEach { trait ->
                                                        val picked = trait in selectedGenes
                                                        val isCatalogMatch = trait in res.matchedCatalogGenes
                                                        FilterChip(
                                                            selected = picked,
                                                            onClick = {
                                                                selectedGenes = if (picked) selectedGenes - trait else selectedGenes + trait
                                                            },
                                                            label = {
                                                                Text(
                                                                    if (isCatalogMatch) "$trait ✓" else trait,
                                                                    fontWeight = FontWeight.SemiBold
                                                                )
                                                            }
                                                        )
                                                    }
                                                }
                                            }

                                            if (res.plumageAndBeakNotes.isNotBlank()) {
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = ext.secondarySurface,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                        Text("Plumage & Markings", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                                        Text(res.plumageAndBeakNotes, style = MaterialTheme.typography.bodySmall)
                                                    }
                                                }
                                            }

                                            if (res.wellnessObservations.isNotBlank()) {
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = ext.secondarySurface,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(12.dp),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                        verticalAlignment = Alignment.Top
                                                    ) {
                                                        Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                            Text("Visual Condition Notes", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                                            Text(res.wellnessObservations, style = MaterialTheme.typography.bodySmall)
                                                        }
                                                    }
                                                }
                                            }

                                            if (selectedBird != null && data.canManageBirds) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                    Button(
                                                        onClick = {
                                                            val merged = buildList {
                                                                selectedBird.mutation
                                                                    .split(",", "/", "+", ";")
                                                                    .map { it.trim() }
                                                                    .filter { it.isNotBlank() && !it.equals("Normal", ignoreCase = true) }
                                                                    .forEach { add(it) }
                                                                selectedGenes.forEach { g ->
                                                                    if (none { it.equals(g, ignoreCase = true) }) add(g)
                                                                }
                                                            }.joinToString(", ").ifBlank { res.probableMorph }

                                                            val updatedPhotos = if (birdPhotoState.imagePath.isNotBlank() &&
                                                                birdPhotoState.imagePath !in selectedBird.photoPaths
                                                            ) {
                                                                selectedBird.photoPaths + birdPhotoState.imagePath
                                                            } else {
                                                                selectedBird.photoPaths
                                                            }

                                                            onSaveBird(
                                                                selectedBird.copy(
                                                                    mutation = merged,
                                                                    photoPaths = updatedPhotos
                                                                )
                                                            )
                                                            Toast.makeText(context, "Saved mutations to ${selectedBird.displayTitle()}", Toast.LENGTH_SHORT).show()
                                                        },
                                                        shape = RoundedCornerShape(12.dp),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .defaultMinSize(minHeight = 48.dp)
                                                            .testTag("ai_apply_traits_to_bird_btn")
                                                    ) {
                                                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                                        Spacer(Modifier.width(6.dp))
                                                        Text("Save Traits to Bird", fontWeight = FontWeight.Bold)
                                                    }
                                                    OutlinedButton(
                                                        onClick = { onOpenBirdDetail(selectedBird.id) },
                                                        shape = RoundedCornerShape(12.dp),
                                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                                    ) {
                                                        Text("Profile", fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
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
                                            Icon(Icons.Rounded.Egg, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Egg Candling Photo Check", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text(
                                                "Inspect glowing egg photos for blood vessel spidering, embryo shadow, or clear yolk",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    if (activeEggs.isNotEmpty()) {
                                        val eggLabels = listOf("Standalone / Unlinked Egg") + activeEggs.map { "Egg #${it.eggNumber} (${it.status} · Laid ${it.layingDate})" }
                                        val selectedEggLabel = selectedEgg?.let { "Egg #${it.eggNumber} (${it.status} · Laid ${it.layingDate})" } ?: "Standalone / Unlinked Egg"
                                        DropdownSelector(
                                            label = "Egg Context (Optional)",
                                            selectedValue = selectedEggLabel,
                                            options = eggLabels,
                                            onSelect = { chosen ->
                                                val idx = eggLabels.indexOf(chosen)
                                                selectedEggId = if (idx <= 0) "" else activeEggs.getOrNull(idx - 1)?.id.orEmpty()
                                            }
                                        )
                                    }

                                    DropdownSelector(
                                        label = "Species Context",
                                        selectedValue = eggSpeciesHint,
                                        options = (listOf(eggSpeciesHint) + speciesOptions).filter { it.isNotBlank() }.distinct(),
                                        onSelect = { eggSpeciesHint = it }
                                    )

                                    if (eggDaysIncubated != null) {
                                        Text(
                                            "Estimated incubation age: Day $eggDaysIncubated",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Button(
                                            onClick = {
                                                eggPhotoPicker.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            enabled = eggCandlingState !is AiVisionUiState.Loading,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("ai_pick_egg_photo_btn")
                                        ) {
                                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Pick Candling Photo", fontWeight = FontWeight.Bold)
                                        }

                                        val existingCandlePhoto = selectedEgg?.candlingPhotoPath.orEmpty()
                                        if (existingCandlePhoto.isNotBlank()) {
                                            OutlinedButton(
                                                onClick = {
                                                    onAnalyzeEggCandlingPhoto(null, existingCandlePhoto, eggSpeciesHint, eggDaysIncubated)
                                                },
                                                enabled = eggCandlingState !is AiVisionUiState.Loading,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                                            ) {
                                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Saved Photo", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            when (eggCandlingState) {
                                AiVisionUiState.Idle -> Unit
                                AiVisionUiState.Loading -> AiLoadingCard("Inspecting candling photo for veining & embryo growth...")
                                is AiVisionUiState.Error -> AiErrorCard(eggCandlingState.message)
                                is AiVisionUiState.Success -> EggCandlingResultCard(eggCandlingState.result, eggCandlingState.imagePath)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EggCandlingAiAssistantPanel(
    candlePhotoPath: String,
    speciesHint: String,
    layingDateIso: String,
    state: AiVisionUiState<EggCandlingAnalysisResult>,
    onAnalyzePhoto: (Uri?, String?, String, Long?) -> Unit,
    onApplySuggestedResult: (String) -> Unit,
    onPhotoSavedFromAi: (String) -> Unit,
) {
    val ext = LocalAviBreedColors.current
    val daysIncubated = remember(layingDateIso) { computeDaysSinceIso(layingDateIso) }
    var lastApplied by remember { mutableStateOf<EggCandlingAnalysisResult?>(null) }

    LaunchedEffect(state) {
        if (state is AiVisionUiState.Success && state.result != lastApplied) {
            lastApplied = state.result
            onApplySuggestedResult(state.result.suggestedResult)
            if (state.imagePath.isNotBlank() && candlePhotoPath.isBlank()) {
                onPhotoSavedFromAi(state.imagePath)
            }
        }
    }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAnalyzePhoto(uri, null, speciesHint, daysIncubated)
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ext.secondarySurface,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth().testTag("egg_candling_ai_panel")
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Text("AI Candling Assistant", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    enabled = state !is AiVisionUiState.Loading,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("dialog_ai_pick_candle_btn")
                ) {
                    Text("Pick & Analyze", fontWeight = FontWeight.Bold)
                }
                if (candlePhotoPath.isNotBlank()) {
                    Button(
                        onClick = { onAnalyzePhoto(null, candlePhotoPath, speciesHint, daysIncubated) },
                        enabled = state !is AiVisionUiState.Loading,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("dialog_ai_analyze_candle_btn")
                    ) {
                        Text("Analyze Photo", fontWeight = FontWeight.Bold)
                    }
                }
            }

            when (state) {
                AiVisionUiState.Idle -> Unit
                AiVisionUiState.Loading -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("Checking egg photo for veining...", style = MaterialTheme.typography.bodySmall)
                    }
                }
                is AiVisionUiState.Error -> {
                    Text(
                        state.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.alert,
                        fontWeight = FontWeight.Medium
                    )
                }
                is AiVisionUiState.Success -> {
                    val res = state.result
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusPill(
                                "${res.suggestedResult} (${res.confidenceLevel})",
                                when (res.suggestedResult) {
                                    "Fertile" -> PillTone.SUCCESS
                                    "Infertile" -> PillTone.ALERT
                                    else -> PillTone.WARNING
                                }
                            )
                            if (res.incubationStage.isNotBlank()) {
                                Text(res.incubationStage, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (res.vascularityDetail.isNotBlank()) {
                            Text(res.vascularityDetail, style = MaterialTheme.typography.bodySmall)
                        }
                        if (res.recommendedAction.isNotBlank()) {
                            Text(
                                "Tip: ${res.recommendedAction}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EggCandlingResultCard(
    res: EggCandlingAnalysisResult,
    imagePath: String,
) {
    val ext = LocalAviBreedColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth().testTag("ai_egg_result_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (imagePath.isNotBlank()) {
                    PhotoThumbnail(path = imagePath, contentDescription = "Candled egg", size = 60.dp)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(
                            res.suggestedResult,
                            when (res.suggestedResult) {
                                "Fertile" -> PillTone.SUCCESS
                                "Infertile" -> PillTone.ALERT
                                else -> PillTone.WARNING
                            }
                        )
                        StatusPill("${res.confidenceLevel} conf.", PillTone.PRIMARY)
                    }
                    if (res.incubationStage.isNotBlank()) {
                        Text(res.incubationStage, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (res.vascularityDetail.isNotBlank()) {
                Surface(shape = RoundedCornerShape(12.dp), color = ext.secondarySurface, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Vascularity & Air Cell", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text(res.vascularityDetail, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            if (res.recommendedAction.isNotBlank()) {
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text(res.recommendedAction, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AiLoadingCard(message: String) {
    val ext = LocalAviBreedColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, ext.divider),
        modifier = Modifier.fillMaxWidth().testTag("ai_loading_card")
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.5.dp)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Analyzing photo with AI...", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun AiErrorCard(message: String) {
    val ext = LocalAviBreedColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ext.alertContainer.copy(alpha = 0.65f)),
        border = BorderStroke(1.dp, ext.alert.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth().testTag("ai_error_card")
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = ext.alert)
            Column {
                Text("Could Not Analyze Photo", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ext.alert)
                Text(message, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

internal fun computeDaysSinceIso(isoDate: String): Long? {
    val trimmed = isoDate.trim()
    if (trimmed.length < 10) return null
    return runCatching {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val laid = fmt.parse(trimmed.take(10)) ?: return null
        val diff = Date().time - laid.time
        TimeUnit.MILLISECONDS.toDays(diff).coerceAtLeast(0L)
    }.getOrNull()
}
