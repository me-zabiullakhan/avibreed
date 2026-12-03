package com.example.ui.breeding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.PillTone
import com.example.ui.components.StatusPill
import com.example.ui.dashboard.AccentSectionHeader
import com.example.ui.dashboard.AviaryStatisticsCard
import com.example.ui.dashboard.EggPipelineCard
import com.example.ui.dashboard.ThisWeekPreviewCard
import com.example.ui.dashboard.TodayTasksPreviewCard
import com.example.ui.dashboard.TopPairsAndFlockMixCards
import com.example.ui.components.WeatherAirBanner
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
