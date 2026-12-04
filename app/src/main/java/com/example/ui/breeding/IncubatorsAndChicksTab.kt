package com.example.ui.breeding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Thermostat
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Egg
import com.example.data.model.Incubator
import com.example.domain.BreedingAnalytics
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FormDialog
import com.example.ui.components.PillTone
import com.example.ui.components.StatusPill
import com.example.ui.components.avibreedFieldColors
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalResolvedVisualTheme
import com.example.ui.theme.ResolvedVisualTheme
import com.example.viewmodel.AviaryWorkspaceData

@Composable
fun IncubatorsTab(
    data: AviaryWorkspaceData,
    onSaveIncubator: (Incubator) -> Unit,
    onSaveEgg: (Egg) -> Unit,
) {
    var showCreateIncubator by remember { mutableStateOf(false) }
    var logEnvIncubator by remember { mutableStateOf<Incubator?>(null) }
    var logMaintIncubator by remember { mutableStateOf<Incubator?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (data.canManageBreeding) {
            item {
                Button(
                    onClick = { showCreateIncubator = true },
                    modifier = Modifier.fillMaxWidth().testTag("add_incubator_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Register Incubator")
                }
            }
        }

        if (data.incubators.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No Incubators Configured",
                    subtitle = "Add incubators to track egg capacity, manual temperature & humidity logs, turning reminders, and hatch rates."
                )
            }
        } else {
            items(data.incubators, key = { it.id }) { inc ->
                val assignedEggs = data.eggs.filter { it.incubatorId == inc.id && it.status !in listOf("Hatched", "Failed to Hatch", "Broken", "Removed") }
                val overdueEggs = assignedEggs.filter {
                    val days = BreedingAnalytics.daysBetween(it.expectedHatchDate, BreedingAnalytics.todayIso()) ?: -1L
                    days > 1L
                }
                val hatchRate = BreedingAnalytics.incubatorHatchRatePct(inc.id, data.eggs)
                val latestEnv = inc.envLogs.lastOrNull()

                val isDark = LocalResolvedVisualTheme.current != ResolvedVisualTheme.WHITE
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) MaterialTheme.colorScheme.surface else Color(0xFFFFFBF4)
                    ),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${inc.name} (${inc.incubatorCode})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                                Text(
                                    "${assignedEggs.size} / ${inc.capacity} Eggs · ${"%.0f".format(hatchRate)}% Hatch Rate",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (overdueEggs.isNotEmpty()) {
                                StatusPill("${overdueEggs.size} Overdue", PillTone.ALERT)
                            } else {
                                StatusPill("Turn q${inc.turningScheduleHours}h", PillTone.PRIMARY)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Bottom) {
                            Column {
                                Text(
                                    BreedingAnalytics.formatTemperature(inc.targetTempC, data.useMetricUnits),
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text("Target Temp", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column {
                                Text(
                                    "${inc.targetHumidityPct.toInt()}%",
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text("Humidity", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (latestEnv != null) {
                            Text(
                                "Last Manual Reading (${latestEnv["date"]}): ${latestEnv["tempC"]} °C • ${latestEnv["humidityPct"]}% RH",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (inc.maintenanceLogs.isNotEmpty()) {
                            val lastM = inc.maintenanceLogs.last()
                            Text("Last Maintenance (${lastM["date"]}): ${lastM["note"]}", style = MaterialTheme.typography.labelSmall)
                        }
                        if (data.canManageBreeding) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(onClick = { logEnvIncubator = inc }, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Rounded.Thermostat, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Log Temp/RH")
                                }
                                OutlinedButton(onClick = { logMaintIncubator = inc }, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Rounded.Build, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Maintenance")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateIncubator) {
        var code by remember { mutableStateOf("INC-${data.incubators.size + 1}") }
        var name by remember { mutableStateOf("") }
        var capacity by remember { mutableStateOf("24") }
        var targetTemp by remember { mutableStateOf("37.5") }
        var targetHumidity by remember { mutableStateOf("55") }
        var turnHours by remember { mutableStateOf("4") }

        FormDialog(
            title = "Register Incubator",
            onDismiss = { showCreateIncubator = false },
            saveEnabled = name.isNotBlank() && code.isNotBlank(),
            onSave = {
                onSaveIncubator(
                    Incubator(
                        incubatorCode = code.trim(),
                        name = name.trim(),
                        capacity = capacity.toLongOrNull() ?: 24L,
                        targetTempC = targetTemp.toDoubleOrNull() ?: 37.5,
                        targetHumidityPct = targetHumidity.toDoubleOrNull() ?: 55.0,
                        turningScheduleHours = turnHours.toLongOrNull() ?: 4L
                    )
                )
                showCreateIncubator = false
            }
        ) {
            OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Incubator Code *") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Incubator Name *") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = capacity, onValueChange = { capacity = it }, label = { Text("Egg Capacity") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = targetTemp, onValueChange = { targetTemp = it }, label = { Text("Target Temp (°C)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = targetHumidity, onValueChange = { targetHumidity = it }, label = { Text("Target Humidity (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = turnHours, onValueChange = { turnHours = it }, label = { Text("Turning Schedule (Hours)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
        }
    }

    if (logEnvIncubator != null) {
        val inc = logEnvIncubator!!
        var temp by remember { mutableStateOf(inc.targetTempC.toString()) }
        var rh by remember { mutableStateOf(inc.targetHumidityPct.toString()) }
        FormDialog(
            title = "Log Manual Reading (${inc.name})",
            onDismiss = { logEnvIncubator = null },
            onSave = {
                val entry = mapOf("date" to BreedingAnalytics.todayIso(), "tempC" to temp, "humidityPct" to rh)
                onSaveIncubator(inc.copy(envLogs = (inc.envLogs + entry).takeLast(200)))
                logEnvIncubator = null
            }
        ) {
            OutlinedTextField(value = temp, onValueChange = { temp = it }, label = { Text("Measured Temp (°C)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = rh, onValueChange = { rh = it }, label = { Text("Measured Humidity (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
        }
    }

    if (logMaintIncubator != null) {
        val inc = logMaintIncubator!!
        var note by remember { mutableStateOf("Sanitized & calibrated") }
        FormDialog(
            title = "Maintenance Log (${inc.name})",
            onDismiss = { logMaintIncubator = null },
            onSave = {
                val entry = mapOf("date" to BreedingAnalytics.todayIso(), "note" to note)
                onSaveIncubator(inc.copy(maintenanceLogs = (inc.maintenanceLogs + entry).takeLast(100)))
                logMaintIncubator = null
            }
        ) {
            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Maintenance / Sanitization Note") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
        }
    }
}
