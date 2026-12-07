package com.example.ui.species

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Species
import com.example.domain.BirdCatalogHelpers
import com.example.domain.BreedingAnalytics
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.AvibreedTopBar
import com.example.ui.components.DropdownSelector
import com.example.ui.components.FormDialog
import com.example.ui.components.PillTone
import com.example.ui.components.SearchFilterBar
import com.example.ui.components.StatusPill
import com.example.ui.components.avibreedFieldColors
import com.example.ui.theme.LocalAviBreedColors
import com.example.viewmodel.AviaryWorkspaceData

@Composable
fun SpeciesScreen(
    data: AviaryWorkspaceData,
    onBack: () -> Unit,
    onSaveSpecies: (Species) -> Unit,
    onDeleteSpecies: (String) -> Unit,
    onSyncCatalog: () -> Unit = {},
) {
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Species?>(null) }
    var creating by remember { mutableStateOf(false) }

    val birdSpecies = remember(data.species) {
        data.species.filter { it.animalClass != "Animal" }
    }

    val filtered = remember(birdSpecies, query) {
        val q = query.trim().lowercase()
        val matching = birdSpecies.filter { sp ->
            q.isBlank() ||
                sp.name.lowercase().contains(q) ||
                sp.scientificName.lowercase().contains(q) ||
                sp.category.lowercase().contains(q) ||
                sp.mutations.any { m -> m.lowercase().contains(q) } ||
                sp.varieties.any { v -> v.lowercase().contains(q) }
        }
        BirdCatalogHelpers.sortSpeciesMostCommonFirst(matching)
    }

    val ext = LocalAviBreedColors.current

    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            AvibreedTopBar(
                title = "Bird Species & Mutations",
                subtitle = "${birdSpecies.size} bird species (incl. Jumbo Finch)",
                onBack = onBack,
                actions = {
                    TextButton(
                        onClick = onSyncCatalog,
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.White),
                        modifier = Modifier.testTag("sync_species_catalog_button")
                    ) {
                        Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Sync All", fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        },
        floatingActionButton = {
            if (data.canManageBirds) {
                FloatingActionButton(
                    onClick = { creating = true },
                    shape = RoundedCornerShape(18.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_species_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add Custom Bird Species")
                }
            }
        }
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 820.dp).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SearchFilterBar(
                        query = query,
                        onQueryChange = { query = it },
                        placeholder = "Search bird species, Jumbo Finch, or mutation..."
                    )
                }
                items(filtered, key = { it.id }) { sp ->
                    val stats = data.metrics.speciesFinancials.firstOrNull { it.speciesId == sp.id }
                    val isMostCommon = BirdCatalogHelpers.isMostCommonSpeciesName(sp.name)
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isMostCommon) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(
                            width = if (isMostCommon) 1.25.dp else 0.75.dp,
                            color = if (isMostCommon) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else ext.divider
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { if (data.canManageBirds) editing = sp }
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(sp.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    if (sp.scientificName.isNotBlank()) {
                                        Text(sp.scientificName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    if (isMostCommon) {
                                        StatusPill("Most Common", PillTone.SUCCESS)
                                    }
                                    StatusPill(sp.category, PillTone.NEUTRAL)
                                    StatusPill("${sp.incubationDays}d incub.", PillTone.PRIMARY)
                                    if (data.canManageBirds) {
                                        IconButton(onClick = { editing = sp }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = "Edit Species")
                                        }
                                        if (!sp.predefined) {
                                            IconButton(onClick = { onDeleteSpecies(sp.id) }) {
                                                Icon(Icons.Rounded.Delete, contentDescription = "Delete Species")
                                            }
                                        }
                                    }
                                }
                            }
                            Text(
                                "Clutch: ${sp.typicalClutchMin}-${sp.typicalClutchMax} eggs • Maturity: ${sp.breedingMaturityMonths}m • Season: ${sp.breedingSeason.ifBlank { "Year-round" }}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (sp.varieties.isNotEmpty()) {
                                Text("Subcategories / Varieties: ${sp.varieties.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                            if (sp.mutations.isNotEmpty()) {
                                Text("Mutations / Breeds: ${sp.mutations.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (sp.nestingRequirements.isNotBlank()) {
                                Text("Housing / Nesting: ${sp.nestingRequirements}", style = MaterialTheme.typography.bodySmall)
                            }
                            if (sp.dietRequirements.isNotBlank()) {
                                Text("Diet & Care: ${sp.dietRequirements}", style = MaterialTheme.typography.bodySmall)
                            }
                            if (stats != null) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    "Aviary Stats: ${stats.birdCount} birds • ${stats.pairCount} pairs • ${stats.hatchedCount}/${stats.eggCount} hatched • Net ${BreedingAnalytics.formatCurrency(stats.netProfit, data.currencyCode)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    }

    if (creating || editing != null) {
        val initial = editing
        var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
        var scientific by remember(initial) { mutableStateOf(initial?.scientificName.orEmpty()) }
        var category by remember(initial) { mutableStateOf(initial?.category ?: "Parrots & Conures") }
        var incubDays by remember(initial) { mutableStateOf(initial?.incubationDays?.toString() ?: "18") }
        var clutchMin by remember(initial) { mutableStateOf(initial?.typicalClutchMin?.toString() ?: "3") }
        var clutchMax by remember(initial) { mutableStateOf(initial?.typicalClutchMax?.toString() ?: "6") }
        var maturity by remember(initial) { mutableStateOf(initial?.breedingMaturityMonths?.toString() ?: "12") }
        var mutationsCsv by remember(initial) { mutableStateOf(initial?.mutations?.joinToString(", ").orEmpty()) }
        var varietiesCsv by remember(initial) { mutableStateOf(initial?.varieties?.joinToString(", ").orEmpty()) }
        var season by remember(initial) { mutableStateOf(initial?.breedingSeason.orEmpty()) }
        var nesting by remember(initial) { mutableStateOf(initial?.nestingRequirements.orEmpty()) }
        var diet by remember(initial) { mutableStateOf(initial?.dietRequirements.orEmpty()) }
        var devNotes by remember(initial) { mutableStateOf(initial?.eggChickDevelopmentNotes.orEmpty()) }
        var careNotes by remember(initial) { mutableStateOf(initial?.careNotes.orEmpty()) }

        FormDialog(
            title = if (initial == null) "Add Custom Bird Species" else "Edit ${initial.name}",
            onDismiss = {
                creating = false
                editing = null
            },
            saveEnabled = name.isNotBlank(),
            onSave = {
                val mutations = mutationsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
                val varieties = varietiesCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
                onSaveSpecies(
                    (initial ?: Species()).copy(
                        name = name.trim(),
                        scientificName = scientific.trim(),
                        animalClass = "Bird",
                        category = category,
                        incubationDays = incubDays.toLongOrNull() ?: 18L,
                        typicalClutchMin = clutchMin.toLongOrNull() ?: 3L,
                        typicalClutchMax = clutchMax.toLongOrNull() ?: 6L,
                        breedingMaturityMonths = maturity.toLongOrNull() ?: 12L,
                        mutations = mutations,
                        varieties = varieties,
                        breedingSeason = season.trim(),
                        nestingRequirements = nesting.trim(),
                        dietRequirements = diet.trim(),
                        eggChickDevelopmentNotes = devNotes.trim(),
                        careNotes = careNotes.trim()
                    )
                )
                creating = false
                editing = null
            }
        ) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Species Name *") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = scientific, onValueChange = { scientific = it }, label = { Text("Scientific Name") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            DropdownSelector(
                "Category",
                category,
                listOf(
                    "Finches & Softbills", "Parrots & Conures", "Parrots & Parakeets",
                    "Doves & Pigeons", "Poultry & Waterfowl", "Ornamental Fowl"
                ),
                onSelect = { category = it }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = incubDays, onValueChange = { incubDays = it }, label = { Text("Incubation Days") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.weight(1f))
                OutlinedTextField(value = maturity, onValueChange = { maturity = it }, label = { Text("Breeding Age (mo)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = clutchMin, onValueChange = { clutchMin = it }, label = { Text("Min Clutch") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.weight(1f))
                OutlinedTextField(value = clutchMax, onValueChange = { clutchMax = it }, label = { Text("Max Clutch") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = mutationsCsv, onValueChange = { mutationsCsv = it }, label = { Text("Mutations / Breeds (comma separated)") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = varietiesCsv, onValueChange = { varietiesCsv = it }, label = { Text("Varieties / Subcategories (comma separated)") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = season, onValueChange = { season = it }, label = { Text("Breeding Season") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = nesting, onValueChange = { nesting = it }, label = { Text("Housing / Nesting Requirements") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = diet, onValueChange = { diet = it }, label = { Text("Feeding & Diet") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = devNotes, onValueChange = { devNotes = it }, label = { Text("Egg & Young Development") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = careNotes, onValueChange = { careNotes = it }, label = { Text("Care Notes") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
        }
    }
}
