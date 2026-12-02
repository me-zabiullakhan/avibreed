package com.example.ui.birds

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Bird
import com.example.data.model.BreedingPair
import com.example.domain.BreedingAnalytics
import com.example.domain.PedigreeAnalyzer
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.DatePickerField
import com.example.ui.components.DropdownSelector
import com.example.ui.components.FormDialog
import com.example.ui.components.FormSectionCard
import com.example.ui.components.PhotoPickerRow
import com.example.ui.components.PhotoThumbnail
import com.example.ui.components.StatusPill
import com.example.ui.components.avibreedFieldColors
import com.example.ui.components.toneForStatus
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PinkFemaleRose
import com.example.ui.theme.SkyMaleBlue
import com.example.viewmodel.AviaryWorkspaceData

@Composable
fun ParentsPickerDialog(
    bird: Bird,
    data: AviaryWorkspaceData,
    onDismiss: () -> Unit,
    onSave: (Bird) -> Unit,
) {
    val males = remember(data.birds, bird.id) {
        data.birds.filter { it.id != bird.id && it.gender == "Male" }
    }
    val females = remember(data.birds, bird.id) {
        data.birds.filter { it.id != bird.id && it.gender == "Female" }
    }
    var fatherId by remember { mutableStateOf(bird.fatherId) }
    var motherId by remember { mutableStateOf(bird.motherId) }
    var fatherName by remember { mutableStateOf(bird.fatherName) }
    var motherName by remember { mutableStateOf(bird.motherName) }

    FormDialog(
        title = "Parents (Father & Mother)",
        subtitle = "Link aviary parents or enter external names",
        onDismiss = onDismiss,
        onSave = {
            val resolvedFather = fatherName.trim().ifBlank {
                males.firstOrNull { it.id == fatherId }?.displayTitle().orEmpty()
            }
            val resolvedMother = motherName.trim().ifBlank {
                females.firstOrNull { it.id == motherId }?.displayTitle().orEmpty()
            }
            onSave(
                bird.copy(
                    fatherId = fatherId,
                    motherId = motherId,
                    fatherName = resolvedFather,
                    motherName = resolvedMother
                )
            )
        }
    ) {
        FormSectionCard(
            title = "Father (Sire)",
            icon = Icons.Rounded.Male,
            accentColor = SkyMaleBlue
        ) {
            if (males.isNotEmpty()) {
                val selected = males.firstOrNull { it.id == fatherId }?.displayTitle() ?: "None (or type below)"
                DropdownSelector(
                    label = "Select Male in Aviary",
                    selectedValue = selected,
                    options = listOf("None (or type below)") + males.map { it.displayTitle() },
                    onSelect = { sel ->
                        val picked = males.firstOrNull { it.displayTitle() == sel }
                        fatherId = picked?.id.orEmpty()
                        fatherName = picked?.displayTitle().orEmpty()
                    }
                )
            }
            OutlinedTextField(
                value = fatherName,
                onValueChange = { fatherName = it },
                label = { Text("Father Name / Ring") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("parents_father_input")
            )
        }

        FormSectionCard(
            title = "Mother (Dam)",
            icon = Icons.Rounded.Female,
            accentColor = PinkFemaleRose
        ) {
            if (females.isNotEmpty()) {
                val selected = females.firstOrNull { it.id == motherId }?.displayTitle() ?: "None (or type below)"
                DropdownSelector(
                    label = "Select Female in Aviary",
                    selectedValue = selected,
                    options = listOf("None (or type below)") + females.map { it.displayTitle() },
                    onSelect = { sel ->
                        val picked = females.firstOrNull { it.id == motherId }?.displayTitle()
                        val match = females.firstOrNull { it.displayTitle() == sel }
                        motherId = match?.id.orEmpty()
                        motherName = match?.displayTitle().orEmpty()
                        @Suppress("UNUSED_VARIABLE") val unused = selected to picked
                    }
                )
            }
            OutlinedTextField(
                value = motherName,
                onValueChange = { motherName = it },
                label = { Text("Mother Name / Ring") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("parents_mother_input")
            )
        }
    }
}

@Composable
fun CreatePairForBirdDialog(
    bird: Bird,
    data: AviaryWorkspaceData,
    onDismiss: () -> Unit,
    onSavePair: (BreedingPair) -> Unit,
) {
    val targetGender = when (bird.gender) {
        "Male" -> "Female"
        "Female" -> "Male"
        else -> null
    }
    val candidates = remember(data.birds, bird.id, targetGender) {
        data.birds.filter { other ->
            other.id != bird.id &&
                other.availabilityStatus !in listOf("Sold", "Deceased") &&
                (targetGender == null || other.gender == targetGender)
        }
    }
    var selectedMateId by remember { mutableStateOf(candidates.firstOrNull()?.id.orEmpty()) }
    var pairCode by remember { mutableStateOf("PAIR-${data.pairs.size + 1}") }
    var pairingDate by remember { mutableStateOf(BreedingAnalytics.todayIso()) }
    var nestBox by remember { mutableStateOf("") }
    var season by remember { mutableStateOf("2026 Spring") }

    val selectedMate = candidates.firstOrNull { it.id == selectedMateId }
    val maleBird = when {
        bird.gender == "Male" -> bird
        selectedMate?.gender == "Male" -> selectedMate
        else -> bird
    }
    val femaleBird = when {
        bird.gender == "Female" -> bird
        selectedMate?.gender == "Female" -> selectedMate
        else -> selectedMate
    }
    val risk = remember(maleBird, femaleBird, data.birds) {
        PedigreeAnalyzer.checkPairingRisk(maleBird, femaleBird, data.birds)
    }

    FormDialog(
        title = "Pair ${bird.displayTitle()}",
        subtitle = "Create a new breeding pair",
        onDismiss = onDismiss,
        saveEnabled = pairCode.isNotBlank() && selectedMate != null && maleBird.id != femaleBird?.id,
        saveLabel = "Create Pair",
        onSave = {
            val fBird = femaleBird ?: return@FormDialog
            onSavePair(
                BreedingPair(
                    pairCode = pairCode.trim(),
                    maleBirdId = maleBird.id,
                    femaleBirdId = fBird.id,
                    maleLabel = maleBird.displayTitle(),
                    femaleLabel = fBird.displayTitle(),
                    speciesId = bird.speciesId,
                    speciesName = bird.speciesName,
                    pairingDate = pairingDate,
                    nestBoxCode = nestBox.trim(),
                    cageId = bird.cageId,
                    cageLabel = bird.cageLabel,
                    status = "Newly Paired",
                    seasonLabel = season.trim()
                )
            )
        }
    ) {
        if (candidates.isEmpty()) {
            Text(
                "Add an opposite-sex ${bird.speciesName.ifBlank { "bird" }} first to create a pair.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            FormSectionCard(
                title = "Partner Selection",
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
                    label = "Partner (${targetGender ?: "Mate"}) *",
                    selectedValue = selectedMate?.displayTitle().orEmpty(),
                    options = candidates.map { it.displayTitle() },
                    onSelect = { sel -> selectedMateId = candidates.firstOrNull { it.displayTitle() == sel }?.id.orEmpty() }
                )
                if (risk != null) {
                    Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(12.dp)) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(risk.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text(risk.detail, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                DatePickerField(label = "Pairing Date", value = pairingDate, onDateSelected = { pairingDate = it })
                OutlinedTextField(
                    value = nestBox,
                    onValueChange = { nestBox = it },
                    label = { Text("Nest Box (Optional)") },
                    singleLine = true,
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun PossibleChicksCalculatorDialog(
    bird: Bird,
    defaultMate: Bird?,
    data: AviaryWorkspaceData,
    onDismiss: () -> Unit,
) {
    val candidates = remember(data.birds, bird.id, bird.gender) {
        data.birds.filter {
            it.id != bird.id &&
                it.availabilityStatus !in listOf("Deceased") &&
                (bird.gender == "Unknown" || it.gender != bird.gender)
        }
    }
    var selectedMateId by remember {
        mutableStateOf(defaultMate?.id ?: candidates.firstOrNull { it.speciesId == bird.speciesId }?.id ?: candidates.firstOrNull()?.id.orEmpty())
    }
    val mate = candidates.firstOrNull { it.id == selectedMateId } ?: defaultMate
    val species = data.species.firstOrNull { it.id == bird.speciesId || it.name.equals(bird.speciesName, ignoreCase = true) }

    val maleForRisk = if (bird.gender == "Female") mate else bird
    val femaleForRisk = if (bird.gender == "Female") bird else mate
    val inbreeding = remember(maleForRisk, femaleForRisk, data.birds) {
        PedigreeAnalyzer.checkPairingRisk(maleForRisk, femaleForRisk, data.birds)
    }

    val m1 = bird.mutation.ifBlank { bird.variety.ifBlank { "Normal" } }
    val s1 = bird.customFields["Split for"].orEmpty()
    val m2 = mate?.mutation?.ifBlank { mate.variety.ifBlank { "Normal" } } ?: "Normal"
    val s2 = mate?.customFields?.get("Split for").orEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Possible Chicks")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (candidates.isNotEmpty()) {
                    DropdownSelector(
                        label = "Compare with Mate",
                        selectedValue = mate?.displayTitle() ?: "Select mate",
                        options = candidates.map { it.displayTitle() },
                        onSelect = { sel -> selectedMateId = candidates.firstOrNull { it.displayTitle() == sel }?.id.orEmpty() }
                    )
                }
                if (mate == null) {
                    Text(
                        "Add an opposite-sex bird to preview expected chick genetics and clutch size.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Parents", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text("• ${bird.displayTitle()}: $m1" + if (s1.isNotBlank()) " / split $s1" else "", style = MaterialTheme.typography.bodySmall)
                            Text("• ${mate.displayTitle()}: $m2" + if (s2.isNotBlank()) " / split $s2" else "", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    val sameSpecies = bird.speciesName.equals(mate.speciesName, ignoreCase = true)
                    val sameVisual = m1.equals(m2, ignoreCase = true) && !m1.equals("Normal", ignoreCase = true)
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Expected Offspring Outcomes", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            if (!sameSpecies) {
                                Text("• Cross-species note: ${bird.speciesName} × ${mate.speciesName} (hybrid/infertile risk).", style = MaterialTheme.typography.bodySmall)
                            } else {
                                if (sameVisual) {
                                    Text("• Visual $m1 chicks if both carry the same dominant/recessive locus.", style = MaterialTheme.typography.bodySmall)
                                } else {
                                    Text("• Visual $m1 or $m2 (when dominant) and Normal split to recessive traits.", style = MaterialTheme.typography.bodySmall)
                                }
                                val splits = listOfNotNull(
                                    m1.takeIf { !it.equals("Normal", true) },
                                    m2.takeIf { !it.equals("Normal", true) },
                                    s1.takeIf { it.isNotBlank() },
                                    s2.takeIf { it.isNotBlank() }
                                ).distinct()
                                if (splits.isNotEmpty()) {
                                    Text("• Possible splits carried: ${splits.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            if (species != null) {
                                Text(
                                    "• Typical clutch: ${species.typicalClutchMin}–${species.typicalClutchMax} eggs • Incubation: ${species.incubationDays} days",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (inbreeding != null) {
                        Surface(color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f), shape = RoundedCornerShape(12.dp)) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Spacer(Modifier.width(8.dp))
                                Text("${inbreeding.title}: ${inbreeding.detail}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    } else {
                        Surface(color = EmeraldSuccess.copy(alpha = 0.14f), shape = RoundedCornerShape(12.dp)) {
                            Text(
                                "Pedigree Check: No shared direct parent or grandparent conflict detected.",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldSuccess,
                                modifier = Modifier.fillMaxWidth().padding(10.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Done") }
        }
    )
}

@Composable
fun SplitAndWeightDialog(
    bird: Bird,
    onDismiss: () -> Unit,
    onSave: (Bird) -> Unit,
) {
    var splitFor by remember { mutableStateOf(bird.customFields["Split for"].orEmpty()) }
    var weight by remember { mutableStateOf(bird.customFields["Weight"].orEmpty()) }
    var extraKey by remember { mutableStateOf("") }
    var extraValue by remember { mutableStateOf("") }

    FormDialog(
        title = "Genetics & Body Weight",
        subtitle = bird.displayTitle(),
        onDismiss = onDismiss,
        onSave = {
            val updated = bird.customFields.toMutableMap()
            if (splitFor.isNotBlank()) updated["Split for"] = splitFor.trim().take(200) else updated.remove("Split for")
            if (weight.isNotBlank()) updated["Weight"] = weight.trim().take(200) else updated.remove("Weight")
            if (extraKey.isNotBlank() && extraValue.isNotBlank()) {
                updated[extraKey.trim().take(40)] = extraValue.trim().take(200)
            }
            onSave(bird.copy(customFields = updated))
        }
    ) {
        FormSectionCard(
            title = "Split Genetics & Weight",
            icon = Icons.Rounded.Scale,
            accentColor = MaterialTheme.colorScheme.primary
        ) {
            OutlinedTextField(
                value = splitFor,
                onValueChange = { splitFor = it },
                label = { Text("Split for (e.g. Black Cheek, Eumo)") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("bird_split_input")
            )
            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it },
                label = { Text("Weight (e.g. 14.5 g)") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("bird_weight_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = extraKey,
                    onValueChange = { extraKey = it },
                    label = { Text("Other Attribute") },
                    singleLine = true,
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = extraValue,
                    onValueChange = { extraValue = it },
                    label = { Text("Value") },
                    singleLine = true,
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun EditBirdNotesDialog(
    bird: Bird,
    onDismiss: () -> Unit,
    onSave: (Bird) -> Unit,
) {
    var notes by remember { mutableStateOf(bird.notes) }
    FormDialog(
        title = "Bird Notes",
        subtitle = bird.displayTitle(),
        onDismiss = onDismiss,
        onSave = { onSave(bird.copy(notes = notes.trim())) }
    ) {
        FormSectionCard(
            title = "Diet, Health & Temperament",
            icon = Icons.Rounded.NoteAlt,
            accentColor = MaterialTheme.colorScheme.primary
        ) {
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                placeholder = { Text("Add diet preferences, health history, or behavior notes...") },
                minLines = 4,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("bird_notes_input")
            )
        }
    }
}

@Composable
fun BirdPhotoGalleryDialog(
    bird: Bird,
    canEdit: Boolean,
    onDismiss: () -> Unit,
    onSave: (Bird) -> Unit,
) {
    var photos by remember(bird.id, bird.photoPaths) { mutableStateOf(bird.photoPaths) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(bird.displayTitle()) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PhotoThumbnail(
                    path = photos.firstOrNull().orEmpty(),
                    contentDescription = bird.displayTitle(),
                    size = 200.dp,
                    modifier = Modifier.clip(RoundedCornerShape(20.dp))
                )
                if (photos.size > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        photos.forEach { path ->
                            PhotoThumbnail(path = path, contentDescription = "Photo", size = 64.dp)
                        }
                    }
                }
                if (canEdit) {
                    PhotoPickerRow(
                        photoPaths = photos,
                        label = "Update Photos",
                        onAddPhoto = { p -> photos = (photos + p).distinct() },
                        onRemovePhoto = { p -> photos = photos - p }
                    )
                }
            }
        },
        confirmButton = {
            if (canEdit && photos != bird.photoPaths) {
                Button(onClick = {
                    onSave(bird.copy(photoPaths = photos))
                    onDismiss()
                }) { Text("Save Photos") }
            } else {
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        },
        dismissButton = {
            if (canEdit && photos != bird.photoPaths) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}

@Composable
fun PairRecordDetailDialog(
    pair: BreedingPair,
    partnerLabel: String,
    data: AviaryWorkspaceData,
    onDismiss: () -> Unit,
) {
    val pairClutches = remember(pair.id, data.clutches) { data.clutches.filter { it.pairId == pair.id } }
    val pairEggs = remember(pair.id, data.eggs) { data.eggs.filter { it.pairId == pair.id } }
    val pairChicks = remember(pair.id, data.chicks) { data.chicks.filter { it.pairId == pair.id } }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${pair.pairCode} · With $partnerLabel") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(pair.status, toneForStatus(pair.status))
                    if (pair.seasonLabel.isNotBlank()) {
                        Text(pair.seasonLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text(
                    "Clutches: ${maxOf(pairClutches.size, pair.clutchesCount.toInt())} · Eggs: ${maxOf(pairEggs.size, pair.eggsLaidCount.toInt())} · Chicks: ${maxOf(pairChicks.size, pair.survivingChicksCount.toInt())}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (pairEggs.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Egg, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                Text("Recent Eggs", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            }
                            pairEggs.take(6).forEach { egg ->
                                Text(
                                    "• ${egg.eggNumber}: ${egg.status} (${BreedingAnalytics.formatBirthDateDisplay(egg.layingDate)})",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
