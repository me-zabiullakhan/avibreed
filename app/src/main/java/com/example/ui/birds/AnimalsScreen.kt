package com.example.ui.birds

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.PetAnimal
import com.example.domain.BreedingAnalytics
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.ui.components.PillTone
import com.example.ui.components.SearchFilterBar
import com.example.ui.components.StatusPill
import com.example.ui.components.avibreedFieldColors
import com.example.ui.components.toneForStatus
import com.example.ui.theme.LocalAviBreedColors
import com.example.viewmodel.AviaryWorkspaceData

@Composable
fun AnimalsScreen(
    data: AviaryWorkspaceData,
    onBack: () -> Unit,
    onSaveAnimal: (PetAnimal) -> Unit,
    onDeleteAnimal: (PetAnimal) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var categoryFilter by remember { mutableStateOf("All") }
    var showCreate by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<PetAnimal?>(null) }

    val animalSpecies = remember(data.species) {
        data.species.filter { it.animalClass == "Animal" }
    }
    val categories = listOf("All", "Small Mammals", "Dogs & Cats", "Exotic Pets", "Reptiles & Amphibians", "Ornamental Fish")

    val filtered = remember(data.animals, query, categoryFilter) {
        val q = query.trim().lowercase()
        data.animals.filter { a ->
            (categoryFilter == "All" || a.category == categoryFilter) &&
                (q.isBlank() ||
                    a.displayTitle().lowercase().contains(q) ||
                    a.speciesName.lowercase().contains(q) ||
                    a.breedOrMorph.lowercase().contains(q) ||
                    a.enclosureLabel.lowercase().contains(q))
        }.sortedByDescending { it.createdAt?.seconds ?: 0L }
    }

    val ext = LocalAviBreedColors.current
    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 820.dp)
                    .fillMaxSize()
            ) {
            MinimalScreenHeader(
                title = "Pet Animals & Exotics",
                onBack = onBack,
                rightActions = {
                    if (data.canManageBirds) {
                        HeaderCircleButton(
                            icon = Icons.Rounded.Add,
                            contentDescription = "Add Pet Animal",
                            onClick = { showCreate = true },
                            testTag = "add_animal_button"
                        )
                    }
                }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    SearchFilterBar(
                        query = query,
                        onQueryChange = { query = it },
                        placeholder = "Search animal, breed, microchip, enclosure..."
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = categoryFilter == cat,
                                onClick = { categoryFilter = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                }

                item {
                    val activeCount = data.animals.count { !it.archived && it.availabilityStatus !in listOf("Sold", "Deceased") }
                    val availCount = data.animals.count { it.availabilityStatus == "Available" }
                    val pairedCount = data.animals.count { it.availabilityStatus == "Paired" }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill("Active: $activeCount", PillTone.PRIMARY)
                        StatusPill("Available: $availCount", PillTone.SUCCESS)
                        StatusPill("Paired: $pairedCount", PillTone.WARNING)
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No Pet Animals Registered",
                            subtitle = "Track Rabbits, Guinea Pigs, Hamsters, Dogs, Cats, Sugar Gliders, Tortoises, Iguanas, Koi & more alongside your birds.",
                            buttonLabel = if (data.canManageBirds) "Add Pet Animal" else null,
                            onButtonClick = if (data.canManageBirds) ({ showCreate = true }) else null
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { animal ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { if (data.canManageBirds) editing = animal }
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PhotoThumbnail(
                                    path = animal.photoPaths.firstOrNull().orEmpty(),
                                    contentDescription = animal.displayTitle(),
                                    size = 64.dp,
                                    circle = false,
                                    isBird = false
                                )
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(animal.displayTitle(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        StatusPill(animal.availabilityStatus, toneForStatus(animal.availabilityStatus))
                                    }
                                    Text(
                                        "${animal.speciesName}${if (animal.breedOrMorph.isNotBlank()) " · ${animal.breedOrMorph}" else ""} · ${animal.gender}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    val sub = listOfNotNull(
                                        animal.enclosureLabel.takeIf { it.isNotBlank() },
                                        animal.healthStatus.takeIf { it.isNotBlank() },
                                        if (animal.sellingPrice > 0.0) BreedingAnalytics.formatCurrency(animal.sellingPrice, data.currencyCode) else null
                                    ).joinToString(" · ")
                                    if (sub.isNotBlank()) {
                                        Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                if (data.canManageBirds) {
                                    IconButton(onClick = { onDeleteAnimal(animal) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete Animal", tint = MaterialTheme.colorScheme.error)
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

    if (showCreate || editing != null) {
        val base = editing
        var code by remember(base) { mutableStateOf(base?.animalCode ?: "PET-${(data.animals.size + 1).toString().padStart(3, '0')}") }
        var name by remember(base) { mutableStateOf(base?.name.orEmpty()) }
        var microchip by remember(base) { mutableStateOf(base?.tagOrMicrochip.orEmpty()) }
        val defaultSp = animalSpecies.firstOrNull()
        var speciesName by remember(base) { mutableStateOf(base?.speciesName ?: defaultSp?.name ?: "Fancy Rabbit") }
        var speciesId by remember(base) { mutableStateOf(base?.speciesId ?: defaultSp?.id.orEmpty()) }
        var category by remember(base) { mutableStateOf(base?.category ?: defaultSp?.category ?: "Small Mammals") }
        var breedOrMorph by remember(base) { mutableStateOf(base?.breedOrMorph.orEmpty()) }
        var gender by remember(base) { mutableStateOf(base?.gender ?: "Unknown") }
        var birthDate by remember(base) { mutableStateOf(base?.birthDate.orEmpty()) }
        var purchaseDate by remember(base) { mutableStateOf(base?.purchaseDate.orEmpty()) }
        var purchasePrice by remember(base) { mutableStateOf(if ((base?.purchasePrice ?: 0.0) > 0) base?.purchasePrice?.toInt().toString() else "") }
        var marketValue by remember(base) { mutableStateOf(if ((base?.marketValue ?: 0.0) > 0) base?.marketValue?.toInt().toString() else "") }
        var sellingPrice by remember(base) { mutableStateOf(if ((base?.sellingPrice ?: 0.0) > 0) base?.sellingPrice?.toInt().toString() else "") }
        var enclosure by remember(base) { mutableStateOf(base?.enclosureLabel.orEmpty()) }
        var diet by remember(base) { mutableStateOf(base?.dietNotes.orEmpty()) }
        var vaccination by remember(base) { mutableStateOf(base?.vaccinationSummary.orEmpty()) }
        var health by remember(base) { mutableStateOf(base?.healthStatus ?: "Healthy") }
        var availability by remember(base) { mutableStateOf(base?.availabilityStatus ?: "Available") }
        var notes by remember(base) { mutableStateOf(base?.notes.orEmpty()) }
        var photos by remember(base) { mutableStateOf(base?.photoPaths ?: emptyList()) }

        val selectedTemplate = animalSpecies.firstOrNull { it.name == speciesName }
        val breedSuggestions = remember(selectedTemplate) {
            (selectedTemplate?.varieties.orEmpty() + selectedTemplate?.mutations.orEmpty()).distinct()
        }

        FormDialog(
            title = if (base == null) "Register Pet Animal" else "Edit ${base.displayTitle()}",
            onDismiss = { showCreate = false; editing = null },
            saveEnabled = code.isNotBlank() && speciesName.isNotBlank(),
            onSave = {
                onSaveAnimal(
                    (base ?: PetAnimal()).copy(
                        animalCode = code.trim(),
                        name = name.trim(),
                        tagOrMicrochip = microchip.trim(),
                        speciesId = speciesId,
                        speciesName = speciesName.trim(),
                        category = category,
                        breedOrMorph = breedOrMorph.trim(),
                        gender = gender,
                        birthDate = birthDate.trim(),
                        purchaseDate = purchaseDate.trim(),
                        purchasePrice = purchasePrice.toDoubleOrNull() ?: 0.0,
                        marketValue = marketValue.toDoubleOrNull() ?: 0.0,
                        sellingPrice = sellingPrice.toDoubleOrNull() ?: 0.0,
                        enclosureLabel = enclosure.trim(),
                        dietNotes = diet.trim(),
                        vaccinationSummary = vaccination.trim(),
                        healthStatus = health,
                        availabilityStatus = availability,
                        photoPaths = photos,
                        notes = notes.trim()
                    )
                )
                showCreate = false
                editing = null
            }
        ) {
            FormSectionCard(
                title = "Animal Identity",
                subtitle = "ID, name & species details",
                icon = Icons.Rounded.Badge
            ) {
                OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Animal ID / Code *") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Pet Name") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = microchip, onValueChange = { microchip = it }, label = { Text("Microchip / Ear Tag / Collar ID") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                if (animalSpecies.isNotEmpty()) {
                    DropdownSelector(
                        label = "Animal Species",
                        selectedValue = speciesName,
                        options = animalSpecies.map { it.name },
                        onSelect = { picked ->
                            speciesName = picked
                            animalSpecies.firstOrNull { it.name == picked }?.let { sp ->
                                speciesId = sp.id
                                category = sp.category
                            }
                        }
                    )
                } else {
                    OutlinedTextField(value = speciesName, onValueChange = { speciesName = it }, label = { Text("Species *") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                }
                DropdownSelector(
                    "Category",
                    category,
                    listOf("Small Mammals", "Dogs & Cats", "Exotic Pets", "Reptiles & Amphibians", "Ornamental Fish"),
                    onSelect = { category = it }
                )
                if (breedSuggestions.isNotEmpty()) {
                    DropdownSelector(
                        label = "Breed / Morph Preset",
                        selectedValue = breedOrMorph.ifBlank { breedSuggestions.first() },
                        options = breedSuggestions,
                        onSelect = { breedOrMorph = it }
                    )
                }
                OutlinedTextField(value = breedOrMorph, onValueChange = { breedOrMorph = it }, label = { Text("Breed / Coat / Morph") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                DropdownSelector("Gender", gender, listOf("Male", "Female", "Unknown"), onSelect = { gender = it })
            }

            FormSectionCard(
                title = "Dates & Valuation",
                subtitle = "Birth, purchase & pricing",
                icon = Icons.Rounded.CalendarMonth
            ) {
                DatePickerField(label = "Birth Date", value = birthDate, onDateSelected = { birthDate = it }, optional = true, placeholder = "Optional")
                DatePickerField(label = "Purchase Date", value = purchaseDate, onDateSelected = { purchaseDate = it }, optional = true, placeholder = "Optional")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = purchasePrice, onValueChange = { purchasePrice = it }, label = { Text("Cost") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = marketValue, onValueChange = { marketValue = it }, label = { Text("Market") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = sellingPrice, onValueChange = { sellingPrice = it }, label = { Text("Sell") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.weight(1f))
                }
            }

            FormSectionCard(
                title = "Care & Status",
                subtitle = "Housing, diet, health & photos",
                icon = Icons.Rounded.Pets
            ) {
                OutlinedTextField(value = enclosure, onValueChange = { enclosure = it }, label = { Text("Enclosure / Hutch / Tank") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = diet, onValueChange = { diet = it }, label = { Text("Diet & Feeding Schedule") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = vaccination, onValueChange = { vaccination = it }, label = { Text("Vaccination / Deworming") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                DropdownSelector("Health Status", health, listOf("Healthy", "Under Observation", "In Treatment", "Quarantined"), onSelect = { health = it })
                DropdownSelector("Availability", availability, listOf("Available", "Reserved", "Paired", "Sold", "Retired", "Deceased"), onSelect = { availability = it })
                PhotoPickerRow(photos, onAddPhoto = { photos = photos + it }, onRemovePhoto = { photos = photos - it })
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
