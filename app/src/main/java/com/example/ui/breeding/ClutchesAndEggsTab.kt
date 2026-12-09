package com.example.ui.breeding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Clutch
import com.example.data.model.Egg
import com.example.domain.BreedingAnalytics
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.DatePickerField
import com.example.ui.components.DropdownSelector
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FormDialog
import com.example.ui.components.PhotoPickerRow
import com.example.ui.components.PhotoThumbnail
import com.example.ui.components.StatusPill
import com.example.ui.components.avibreedFieldColors
import com.example.ui.components.toneForStatus
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import android.net.Uri
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.ui.ai.EggCandlingAiAssistantPanel
import com.example.ui.theme.LocalAviBreedColors
import com.example.util.AiVisionUiState
import com.example.util.EggCandlingAnalysisResult
import com.example.viewmodel.AviaryWorkspaceData

@Composable
fun ClutchesAndEggsTab(
    data: AviaryWorkspaceData,
    onSaveClutch: (Clutch) -> Unit,
    onSaveEgg: (Egg) -> Unit,
    onHatchEggToChick: (Egg, String, Double, String, String, String) -> Unit,
    eggCandlingState: AiVisionUiState<EggCandlingAnalysisResult> = AiVisionUiState.Idle,
    onAnalyzeEggCandlingPhoto: (Uri?, String?, String, Long?) -> Unit = { _, _, _, _ -> },
    onClearEggCandlingAnalysis: () -> Unit = {},
) {
    var showCreateClutch by remember { mutableStateOf(false) }
    var addEggForClutch by remember { mutableStateOf<Clutch?>(null) }
    var editingEgg by remember { mutableStateOf<Egg?>(null) }
    var candlingEgg by remember { mutableStateOf<Egg?>(null) }
    var hatchingEgg by remember { mutableStateOf<Egg?>(null) }

    val m = data.metrics

    val ext = LocalAviBreedColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Colorful Egg & Clutch Telemetry card with big bold numbers
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(ext.heroGradientColors))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Egg & Clutch Telemetry",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("${m.totalEggs}", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text("Total", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("${m.incubatingEggs}", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFDE68A))
                            Text("Incubating", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("${m.fertileEggs}", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF93C5FD))
                            Text("Fertile", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("${m.hatchedEggs}", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF6EE7B7))
                            Text("Hatched", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                        }
                    }
                    Text(
                        "Fertility: ${"%.0f".format(m.fertilityRatePct)}% • Hatchability: ${"%.0f".format(m.hatchabilityRatePct)}% • Infertile: ${m.infertileEggs} • Failed: ${m.failedEggs}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }
        }

        if (data.canManageBreeding) {
            item {
                Button(
                    onClick = { showCreateClutch = true },
                    enabled = data.pairs.isNotEmpty(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("create_clutch_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (data.pairs.isEmpty()) "Create a Breeding Pair First" else "New Clutch", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (data.clutches.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No Clutches Recorded",
                    subtitle = "Start a clutch under a breeding pair to track individual eggs, candling photos, turning logs, and expected hatch dates."
                )
            }
        } else {
            items(data.clutches, key = { it.id }) { clutch ->
                val pair = data.pairs.firstOrNull { it.id == clutch.pairId }
                val clutchEggs = data.eggs.filter { it.clutchId == clutch.id }.sortedBy { it.eggNumber }
                val fPct = BreedingAnalytics.fertilityRatePct(clutchEggs)
                val hPct = BreedingAnalytics.hatchabilityRatePct(clutchEggs)
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.75.dp, ext.divider),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${clutch.clutchCode} • ${pair?.pairCode ?: clutch.speciesName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text("Started: ${clutch.layingStartDate} • Mode: ${clutch.incubationMode} • Fertility ${"%.0f".format(fPct)}% / Hatch ${"%.0f".format(hPct)}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            StatusPill(clutch.status, toneForStatus(clutch.status))
                        }

                        if (data.canManageBreeding) {
                            OutlinedButton(
                                onClick = { addEggForClutch = clutch },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("add_egg_${clutch.id}")
                            ) {
                                Icon(Icons.Rounded.Egg, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Add Egg to ${clutch.clutchCode}")
                            }
                        }

                        clutchEggs.forEach { egg ->
                            val today = BreedingAnalytics.todayIso()
                            val daysSince = BreedingAnalytics.daysBetween(egg.layingDate, today)
                            val daysRem = BreedingAnalytics.daysBetween(today, egg.expectedHatchDate)
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = ext.secondarySurface),
                                border = BorderStroke(0.75.dp, ext.divider),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        PhotoThumbnail(egg.candlingPhotoPath.ifBlank { egg.photoPath }, "Egg ${egg.eggNumber}", size = 44.dp)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Egg #${egg.eggNumber} (${egg.condition})", style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                "Laid ${egg.layingDate} (${daysSince ?: 0}d ago) • Hatch ${egg.expectedHatchDate} (${daysRem ?: "?"}d left)",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            Text(
                                                "Weight: ${BreedingAnalytics.formatWeight(egg.weightGrams, data.useMetricUnits)} • Candling: ${egg.candlingResult} • Turns: ${egg.turningLogs.size}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        StatusPill(egg.status, toneForStatus(egg.status))
                                    }
                                    if (data.canManageBreeding) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                            OutlinedButton(
                                                onClick = {
                                                    val newLog = mapOf("timestamp" to "${BreedingAnalytics.todayIso()} turned")
                                                    onSaveEgg(egg.copy(turningLogs = (egg.turningLogs + newLog).takeLast(200)))
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Rounded.RotateRight, contentDescription = null)
                                                Spacer(Modifier.width(2.dp))
                                                Text("Turn")
                                            }
                                            OutlinedButton(onClick = { candlingEgg = egg }, modifier = Modifier.weight(1f)) {
                                                Text("Candle")
                                            }
                                            if (egg.status != "Hatched" && egg.chickId.isBlank()) {
                                                Button(onClick = { hatchingEgg = egg }, modifier = Modifier.weight(1f)) {
                                                    Text("Hatch")
                                                }
                                            } else {
                                                OutlinedButton(onClick = { editingEgg = egg }, modifier = Modifier.weight(1f)) {
                                                    Text("Edit")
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

    if (showCreateClutch) {
        var selectedPairCode by remember { mutableStateOf(data.pairs.firstOrNull()?.pairCode.orEmpty()) }
        var clutchCode by remember { mutableStateOf("CL-${data.clutches.size + 1}") }
        var startDate by remember { mutableStateOf(BreedingAnalytics.todayIso()) }
        var mode by remember { mutableStateOf("Natural") }
        var selectedIncubatorName by remember { mutableStateOf(data.incubators.firstOrNull()?.name.orEmpty()) }
        var season by remember { mutableStateOf("2026") }

        FormDialog(
            title = "Create Clutch",
            onDismiss = { showCreateClutch = false },
            saveEnabled = clutchCode.isNotBlank() && data.pairs.any { it.pairCode == selectedPairCode },
            onSave = {
                val pair = data.pairs.firstOrNull { it.pairCode == selectedPairCode } ?: return@FormDialog
                val inc = if (mode == "Incubator") data.incubators.firstOrNull { it.name == selectedIncubatorName } else null
                onSaveClutch(
                    Clutch(
                        clutchCode = clutchCode.trim(),
                        pairId = pair.id,
                        speciesId = pair.speciesId,
                        speciesName = pair.speciesName,
                        layingStartDate = startDate.trim(),
                        incubationMode = mode,
                        incubatorId = inc?.id.orEmpty(),
                        seasonLabel = season.trim(),
                        status = "Active"
                    )
                )
                showCreateClutch = false
            }
        ) {
            DropdownSelector("Breeding Pair", selectedPairCode, data.pairs.map { it.pairCode }, onSelect = { selectedPairCode = it })
            OutlinedTextField(value = clutchCode, onValueChange = { clutchCode = it }, label = { Text("Clutch Code *") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            DatePickerField(label = "Laying Start Date", value = startDate, onDateSelected = { startDate = it })
            DropdownSelector("Incubation Mode", mode, listOf("Natural", "Incubator"), onSelect = { mode = it })
            if (mode == "Incubator" && data.incubators.isNotEmpty()) {
                DropdownSelector("Incubator", selectedIncubatorName, data.incubators.map { it.name }, onSelect = { selectedIncubatorName = it })
            }
            OutlinedTextField(value = season, onValueChange = { season = it }, label = { Text("Season") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
        }
    }

    if (addEggForClutch != null || editingEgg != null) {
        val clutch = addEggForClutch ?: data.clutches.firstOrNull { it.id == editingEgg?.clutchId }
        val existing = editingEgg
        val sp = data.species.firstOrNull { it.id == (existing?.speciesId ?: clutch?.speciesId) }
        val incDays = sp?.incubationDays ?: 18L

        var eggNumber by remember { mutableStateOf(existing?.eggNumber ?: "E${data.eggs.count { it.clutchId == clutch?.id } + 1}") }
        var layingDate by remember { mutableStateOf(existing?.layingDate ?: BreedingAnalytics.todayIso()) }
        var weight by remember { mutableStateOf(existing?.weightGrams?.toString() ?: "4.5") }
        var condition by remember { mutableStateOf(existing?.condition ?: "Normal") }
        var mode by remember { mutableStateOf(existing?.incubationMode ?: clutch?.incubationMode ?: "Natural") }
        var incName by remember { mutableStateOf(data.incubators.firstOrNull { it.id == (existing?.incubatorId ?: clutch?.incubatorId) }?.name ?: data.incubators.firstOrNull()?.name.orEmpty()) }
        var status by remember { mutableStateOf(existing?.status ?: "Incubating") }
        var photoPath by remember { mutableStateOf(existing?.photoPath.orEmpty()) }
        val expectedHatch = BreedingAnalytics.calculateExpectedHatchDate(layingDate, incDays)

        FormDialog(
            title = if (existing == null) "Add Egg (${clutch?.clutchCode})" else "Edit Egg #${existing.eggNumber}",
            onDismiss = {
                addEggForClutch = null
                editingEgg = null
            },
            saveEnabled = eggNumber.isNotBlank() && clutch != null,
            onSave = {
                val cl = clutch ?: return@FormDialog
                val inc = if (mode == "Incubator") data.incubators.firstOrNull { it.name == incName } else null
                onSaveEgg(
                    (existing ?: Egg()).copy(
                        eggNumber = eggNumber.trim(),
                        clutchId = cl.id,
                        pairId = cl.pairId,
                        speciesId = cl.speciesId,
                        layingDate = layingDate.trim(),
                        weightGrams = weight.toDoubleOrNull() ?: 0.0,
                        condition = condition,
                        photoPath = photoPath,
                        incubationMode = mode,
                        incubatorId = inc?.id.orEmpty(),
                        expectedHatchDate = expectedHatch,
                        status = status
                    )
                )
                addEggForClutch = null
                editingEgg = null
            }
        ) {
            OutlinedTextField(value = eggNumber, onValueChange = { eggNumber = it }, label = { Text("Egg Number *") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            DatePickerField(label = "Laying Date", value = layingDate, onDateSelected = { layingDate = it })
            Text("Expected Hatch (${incDays}d): $expectedHatch", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight (grams)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            DropdownSelector("Condition", condition, listOf("Normal", "Thin Shell", "Slightly Cracked", "Dirty", "Double Yolk"), onSelect = { condition = it })
            DropdownSelector("Status", status, listOf("Newly Laid", "Incubating", "Fertile", "Infertile", "Hatched", "Failed to Hatch", "Broken", "Removed"), onSelect = { status = it })
            DropdownSelector("Incubation Mode", mode, listOf("Natural", "Incubator"), onSelect = { mode = it })
            if (mode == "Incubator" && data.incubators.isNotEmpty()) {
                DropdownSelector("Incubator", incName, data.incubators.map { it.name }, onSelect = { incName = it })
            }
            PhotoPickerRow(
                photoPaths = listOfNotNull(photoPath.takeIf { it.isNotBlank() }),
                onAddPhoto = { photoPath = it },
                onRemovePhoto = { photoPath = "" },
                label = "Egg Photo"
            )
        }
    }

    if (candlingEgg != null) {
        val egg = candlingEgg!!
        var date by remember { mutableStateOf(egg.candlingDate.ifBlank { BreedingAnalytics.todayIso() }) }
        var result by remember { mutableStateOf(egg.candlingResult.takeIf { it != "Pending" } ?: "Fertile") }
        var candlePhoto by remember { mutableStateOf(egg.candlingPhotoPath) }
        val eggSpeciesName = remember(egg.speciesId, egg.pairId, data.species, data.pairs) {
            data.species.firstOrNull { it.id == egg.speciesId }?.name
                ?: data.pairs.firstOrNull { it.id == egg.pairId }?.speciesName.orEmpty()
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
                speciesHint = eggSpeciesName,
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
        var birthWeight by remember { mutableStateOf("3.5") }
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
                onHatchEggToChick(egg, hatchDate, birthWeight.toDoubleOrNull() ?: 0.0, ring, chickCode, finalSchedule)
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
            OutlinedTextField(value = birthWeight, onValueChange = { birthWeight = it }, label = { Text("Hatch Weight (grams)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = ring, onValueChange = { ring = it }, label = { Text("Leg Ring (optional)") }, singleLine = true, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            if (rearingMode == "Hand Feeding") {
                OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Feeding Schedule") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
