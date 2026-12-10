package com.example.ui.breeding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.WeatherAirBanner
import com.example.ui.dashboard.AccentSectionHeader
import com.example.ui.dashboard.AviaryStatisticsCard
import com.example.ui.dashboard.EggPipelineCard
import com.example.ui.dashboard.ThisWeekPreviewCard
import com.example.ui.dashboard.TodayTasksPreviewCard
import com.example.ui.dashboard.TopPairsAndFlockMixCards
import com.example.ui.theme.LocalAviBreedColors
import com.example.util.WeatherUiState
import com.example.viewmodel.AviaryWorkspaceData
import java.util.Calendar

@Composable
fun BreedingOverviewTab(
    data: AviaryWorkspaceData,
    weatherState: WeatherUiState = WeatherUiState.Idle,
    useMetricUnits: Boolean = true,
    onRefreshLocationWeather: () -> Unit = {},
    onSearchWeatherCity: (String) -> Unit = {},
    onOpenBirds: () -> Unit,
    onOpenPairsTab: () -> Unit,
    onOpenClutchesTab: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenAnimals: () -> Unit,
) {
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val m = data.metrics

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("breeding_overview_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            WeatherAirBanner(
                weatherState = weatherState,
                useMetricUnits = useMetricUnits,
                onRefreshLocation = onRefreshLocationWeather,
                onSearchCity = onSearchWeatherCity
            )
        }

        item {
            val ext = LocalAviBreedColors.current
            AccentSectionHeader("Breeding snapshot", "Pairs & Eggs >", onOpenPairsTab)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BreedingGradientStatCard(
                        value = m.activePairs.toString(),
                        label = "Active Pairs",
                        subtitle = "${m.totalPairs} total paired",
                        icon = Icons.Rounded.Favorite,
                        accentColor = MaterialTheme.colorScheme.primary,
                        onClick = onOpenPairsTab,
                        modifier = Modifier.weight(1f)
                    )
                    BreedingGradientStatCard(
                        value = m.activeEggs.toString(),
                        label = "Active Eggs",
                        subtitle = "${m.totalEggs} total · ${m.hatchedEggs} hatched",
                        icon = Icons.Rounded.Egg,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        onClick = onOpenClutchesTab,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BreedingGradientStatCard(
                        value = m.totalChicks.toString(),
                        label = "Nursery Chicks",
                        subtitle = "${"%.0f".format(m.chickSurvivalRatePct)}% survival",
                        icon = Icons.Rounded.ChildCare,
                        accentColor = ext.accent,
                        onClick = onOpenClutchesTab,
                        modifier = Modifier.weight(1f)
                    )
                    BreedingGradientStatCard(
                        value = "${"%.0f".format(m.hatchabilityRatePct)}%",
                        label = "Hatch Rate",
                        subtitle = "${"%.0f".format(m.fertilityRatePct)}% fertile",
                        icon = Icons.Rounded.AutoAwesome,
                        accentColor = ext.warning,
                        onClick = onOpenClutchesTab,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            AccentSectionHeader("Breeding insights", "Season · $currentYear >", onOpenClutchesTab)
            AviaryStatisticsCard(
                data = data,
                onOpenBirds = onOpenBirds,
                onOpenBreeding = onOpenPairsTab,
                onOpenPairs = onOpenPairsTab,
                onOpenClutches = onOpenClutchesTab
            )
        }

        item {
            TodayTasksPreviewCard(data = data, onOpenCalendar = onOpenCalendar)
        }

        item {
            ThisWeekPreviewCard(data = data, onOpenCalendar = onOpenCalendar)
        }

        item {
            AccentSectionHeader("Egg pipeline", "${data.metrics.totalEggs} eggs", onOpenClutchesTab)
            EggPipelineCard(data = data)
        }

        item {
            TopPairsAndFlockMixCards(
                data = data,
                onOpenBreeding = onOpenPairsTab,
                onOpenBirds = onOpenBirds
            )
        }
    }
}

@Composable
private fun BreedingGradientStatCard(
    value: String,
    label: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalAviBreedColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(0.75.dp, ext.divider),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 28.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = accentColor,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
