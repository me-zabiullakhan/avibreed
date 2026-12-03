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
import com.example.ui.theme.TileBlueEnd
import com.example.ui.theme.TileBlueStart
import com.example.ui.theme.TileEmeraldEnd
import com.example.ui.theme.TileEmeraldStart
import com.example.ui.theme.TileOrangeEnd
import com.example.ui.theme.TileOrangeStart
import com.example.ui.theme.TilePlumEnd
import com.example.ui.theme.TilePlumStart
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
            AccentSectionHeader("Breeding snapshot", "Pairs & Eggs >", onOpenPairsTab)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BreedingGradientStatCard(
                        value = m.activePairs.toString(),
                        label = "Active Pairs",
                        subtitle = "${m.totalPairs} total paired",
                        icon = Icons.Rounded.Favorite,
                        gradient = listOf(TilePlumStart, TilePlumEnd),
                        onClick = onOpenPairsTab,
                        modifier = Modifier.weight(1f)
                    )
                    BreedingGradientStatCard(
                        value = m.incubatingEggs.toString(),
                        label = "Incubating Eggs",
                        subtitle = "${m.totalEggs} total eggs",
                        icon = Icons.Rounded.Egg,
                        gradient = listOf(TileOrangeStart, TileOrangeEnd),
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
                        gradient = listOf(TileEmeraldStart, TileEmeraldEnd),
                        onClick = onOpenClutchesTab,
                        modifier = Modifier.weight(1f)
                    )
                    BreedingGradientStatCard(
                        value = "${"%.0f".format(m.hatchabilityRatePct)}%",
                        label = "Hatch Rate",
                        subtitle = "${"%.0f".format(m.fertilityRatePct)}% fertile",
                        icon = Icons.Rounded.AutoAwesome,
                        gradient = listOf(TileBlueStart, TileBlueEnd),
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
    gradient: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(gradient))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.92f)
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 36.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}
