package com.example.ui.birds

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Bird
import com.example.data.model.Species
import com.example.domain.BirdCatalogHelpers
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.PhotoThumbnail
import com.example.ui.components.StatusPill
import com.example.ui.components.avibreedFieldColors
import com.example.ui.components.toneForStatus
import com.example.ui.theme.LocalAviBreedColors
import com.example.ui.theme.PinkFemaleRose
import com.example.ui.theme.SkyMaleBlue

@Composable
fun SpeciesSelectorField(
    species: List<Species>,
    selectedSpeciesName: String,
    onSelect: (Species) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Species *",
    testTag: String = "species_selector_field",
) {
    val ext = LocalAviBreedColors.current
    val sortedSpecies = remember(species) {
        BirdCatalogHelpers.sortSpeciesMostCommonFirst(species)
    }
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedSpeciesName,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            trailingIcon = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    if (BirdCatalogHelpers.isMostCommonSpeciesName(selectedSpeciesName)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "Most Common",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Icon(Icons.Rounded.ArrowDropDown, contentDescription = "Select Species")
                }
            },
            shape = AvibreedFieldShape,
            colors = avibreedFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { expanded = true }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .widthIn(min = 270.dp, max = 380.dp)
                .heightIn(max = 380.dp)
        ) {
            val commonItems = sortedSpecies.filter { BirdCatalogHelpers.isMostCommonSpeciesName(it.name) }
            val otherItems = sortedSpecies.filterNot { BirdCatalogHelpers.isMostCommonSpeciesName(it.name) }

            if (commonItems.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Rounded.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "MOST COMMON",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                commonItems.forEach { sp ->
                    val isSelected = sp.name == selectedSpeciesName
                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = sp.name,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "Popular",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        },
                        trailingIcon = if (isSelected) {
                            { Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                        } else null,
                        modifier = Modifier.background(
                            if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.04f)
                        ),
                        onClick = {
                            onSelect(sp)
                            expanded = false
                        }
                    )
                }
                if (otherItems.isNotEmpty()) {
                    HorizontalDivider(color = ext.divider)
                    Text(
                        text = "ALL SPECIES",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            otherItems.forEach { sp ->
                val isSelected = sp.name == selectedSpeciesName
                DropdownMenuItem(
                    text = {
                        Text(
                            text = sp.name,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    trailingIcon = if (isSelected) {
                        { Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                    } else null,
                    onClick = {
                        onSelect(sp)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun MutationDropdownField(
    species: Species?,
    speciesName: String,
    mutation: String,
    onMutationChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Mutation / Variety",
    testTag: String = "bird_mutation_dropdown",
) {
    val ext = LocalAviBreedColors.current
    val options = remember(species, speciesName) {
        BirdCatalogHelpers.mutationsForSpecies(species, speciesName)
    }
    val matchesKnown = remember(mutation, options) {
        mutation.isBlank() || options.any { it.equals(mutation.trim(), ignoreCase = true) }
    }
    var customMode by remember(speciesName) { mutableStateOf(!matchesKnown) }
    LaunchedEffect(mutation, options) {
        if (mutation.isNotBlank() && options.none { it.equals(mutation.trim(), ignoreCase = true) }) {
            customMode = true
        }
    }
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = when {
                    customMode -> if (mutation.isNotBlank()) "Custom: $mutation" else "Custom / Other..."
                    mutation.isNotBlank() -> mutation
                    else -> ""
                },
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                placeholder = {
                    val hint = options.take(4).joinToString(", ")
                    Text("e.g. $hint", maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                trailingIcon = { Icon(Icons.Rounded.ArrowDropDown, contentDescription = "Select Mutation") },
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(testTag)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { expanded = true }
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .widthIn(min = 260.dp, max = 380.dp)
                    .heightIn(max = 360.dp)
            ) {
                Text(
                    text = "${speciesName.ifBlank { "BIRD" }.uppercase()} MUTATIONS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
                options.forEach { option ->
                    val isSelected = !customMode && mutation.equals(option, ignoreCase = true)
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        },
                        trailingIcon = if (isSelected) {
                            { Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                        } else null,
                        onClick = {
                            customMode = false
                            onMutationChange(option)
                            expanded = false
                        }
                    )
                }
                HorizontalDivider(color = ext.divider)
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Custom / Other...",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    },
                    onClick = {
                        customMode = true
                        expanded = false
                    }
                )
                if (mutation.isNotBlank()) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Clear Mutation",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        onClick = {
                            customMode = false
                            onMutationChange("")
                            expanded = false
                        }
                    )
                }
            }
        }

        AnimatedVisibility(visible = customMode) {
            OutlinedTextField(
                value = mutation,
                onValueChange = onMutationChange,
                label = { Text("Custom Mutation / Color") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bird_mutation_custom_input")
            )
        }
    }
}

@Composable
fun MateBirdPickerField(
    currentBirdId: String,
    currentSpeciesId: String,
    currentSpeciesName: String,
    currentGender: String,
    allBirds: List<Bird>,
    selectedMate: Bird?,
    onSelectMate: (Bird?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalAviBreedColors.current
    var pickerExpanded by remember { mutableStateOf(selectedMate == null) }
    var searchQuery by remember { mutableStateOf("") }

    val candidates = remember(
        allBirds,
        currentBirdId,
        currentSpeciesId,
        currentSpeciesName,
        currentGender,
        searchQuery
    ) {
        val q = searchQuery.trim().lowercase()
        allBirds
            .asSequence()
            .filter { it.id.isNotBlank() && it.id != currentBirdId }
            .filter { it.availabilityStatus !in listOf("Sold", "Deceased", "Dead", "Lost") }
            .filter { b ->
                q.isBlank() ||
                    b.displayTitle().lowercase().contains(q) ||
                    b.ringNumber.lowercase().contains(q) ||
                    b.birdCode.lowercase().contains(q) ||
                    b.speciesName.lowercase().contains(q) ||
                    b.mutation.lowercase().contains(q)
            }
            .sortedWith(
                compareBy<Bird>(
                    {
                        val sameSpecies = (currentSpeciesId.isNotBlank() && it.speciesId == currentSpeciesId) ||
                            (currentSpeciesName.isNotBlank() && it.speciesName.equals(currentSpeciesName, ignoreCase = true))
                        if (sameSpecies) 0 else 1
                    },
                    {
                        when (currentGender) {
                            "Male" -> when (it.gender) {
                                "Female" -> 0
                                "Unknown" -> 1
                                else -> 2
                            }
                            "Female" -> when (it.gender) {
                                "Male" -> 0
                                "Unknown" -> 1
                                else -> 2
                            }
                            else -> 0
                        }
                    },
                    { if (it.availabilityStatus == "Available") 0 else 1 },
                    { it.displayTitle().lowercase() }
                )
            )
            .toList()
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("mate_bird_picker")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { pickerExpanded = !pickerExpanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pair Partner / Mate",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (selectedMate != null) {
                            "Auto-creates breeding pair with ${selectedMate.displayTitle()}"
                        } else {
                            "Select partner bird to automatically create a breeding pair"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (pickerExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Toggle mate list",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            if (selectedMate != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PhotoThumbnail(
                            path = selectedMate.photoPaths.firstOrNull().orEmpty(),
                            contentDescription = selectedMate.displayTitle(),
                            size = 40.dp,
                            height = 52.dp,
                            circle = false,
                            speciesName = selectedMate.speciesName,
                            borderColor = if (selectedMate.gender == "Female") PinkFemaleRose else SkyMaleBlue
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedMate.displayTitle(),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = listOf(selectedMate.speciesName, selectedMate.gender, selectedMate.mutation)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" · "),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = {
                                onSelectMate(null)
                                pickerExpanded = true
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear mate", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            AnimatedVisibility(visible = pickerExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search partner by name, ring or mutation...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        singleLine = true,
                        shape = AvibreedFieldShape,
                        colors = avibreedFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (candidates.isEmpty()) {
                        Text(
                            text = "No other eligible birds found in this aviary yet. Save this bird as Paired and add its partner later.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.75.dp, ext.divider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .heightIn(max = 220.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                candidates.forEachIndexed { idx, candidate ->
                                    val isSel = selectedMate?.id == candidate.id
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                                else MaterialTheme.colorScheme.surface
                                            )
                                            .clickable {
                                                onSelectMate(candidate)
                                                pickerExpanded = false
                                            }
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        PhotoThumbnail(
                                            path = candidate.photoPaths.firstOrNull().orEmpty(),
                                            contentDescription = candidate.displayTitle(),
                                            size = 38.dp,
                                            height = 48.dp,
                                            circle = false,
                                            speciesName = candidate.speciesName
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = candidate.displayTitle(),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = listOf(candidate.speciesName, candidate.gender, candidate.mutation)
                                                    .filter { it.isNotBlank() }
                                                    .joinToString(" · "),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        StatusPill(candidate.availabilityStatus, toneForStatus(candidate.availabilityStatus))
                                    }
                                    if (idx < candidates.lastIndex) {
                                        HorizontalDivider(color = ext.divider.copy(alpha = 0.6f))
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
