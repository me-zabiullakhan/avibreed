package com.example.ui.breeding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.example.data.model.BreedingPair
import com.example.data.model.Clutch
import com.example.data.model.Egg
import com.example.data.model.Incubator
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.HeaderCircleButton
import com.example.ui.components.MinimalScreenHeader
import com.example.ui.i18n.LocalAppStrings
import android.net.Uri
import com.example.ui.theme.LocalAviBreedColors
import com.example.util.AiVisionUiState
import com.example.util.EggCandlingAnalysisResult
import com.example.util.WeatherUiState
import com.example.viewmodel.AviaryWorkspaceData

@Composable
fun BreedingScreen(
    data: AviaryWorkspaceData,
    initialTab: Int = 0,
    tabSelectionSeq: Int = 0,
    openCreatePairSeq: Int = 0,
    isSimpleMode: Boolean = false,
    weatherState: WeatherUiState = WeatherUiState.Idle,
    useMetricUnits: Boolean = true,
    onRefreshLocationWeather: () -> Unit = {},
    onSearchWeatherCity: (String) -> Unit = {},
    onOpenProfile: (() -> Unit)? = null,
    onOpenShowcase: (() -> Unit)? = null,
    onOpenNotifications: (() -> Unit)? = null,
    onOpenBirds: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenAnimals: () -> Unit,
    onOpenPairDetail: (String) -> Unit = {},
    onSavePair: (BreedingPair) -> Unit,
    onUpdatePairStatus: (BreedingPair, String, String, String) -> Unit,
    onAddEggToPair: (BreedingPair, Egg) -> Unit = { _, _ -> },
    onSaveClutch: (Clutch) -> Unit,
    onSaveEgg: (Egg) -> Unit,
    onHatchEggToChick: (Egg, String, Double, String, String, String) -> Unit,
    onSaveIncubator: (Incubator) -> Unit,
    eggCandlingState: AiVisionUiState<EggCandlingAnalysisResult> = AiVisionUiState.Idle,
    onAnalyzeEggCandlingPhoto: (Uri?, String?, String, Long?) -> Unit = { _, _, _, _ -> },
    onClearEggCandlingAnalysis: () -> Unit = {},
) {
    val s = LocalAppStrings.current
    var selectedTab by remember { mutableIntStateOf(if (isSimpleMode) 1 else initialTab) }
    var simpleShowClutches by remember { mutableStateOf(false) }
    var triggerCreatePair by remember { mutableStateOf(false) }
    var showComparePairs by remember { mutableStateOf(false) }
    val alertBadgeCount = remember(data.notifications, data.incomingTransfers) {
        data.notifications.count { !it.read } + data.incomingTransfers.count { it.status == "Pending" }
    }
    val tabs = listOf("Overview", s.navPairs, s.clutchesAndEggsTitle, "Incubators")

    LaunchedEffect(initialTab, tabSelectionSeq, isSimpleMode) {
        selectedTab = if (isSimpleMode) 1 else initialTab
        if (isSimpleMode) {
            simpleShowClutches = false
        }
    }

    LaunchedEffect(openCreatePairSeq) {
        if (openCreatePairSeq > 0 && data.canManageBreeding) {
            selectedTab = 1
            simpleShowClutches = false
            triggerCreatePair = true
        }
    }

    BackHandler(enabled = isSimpleMode && simpleShowClutches) {
        simpleShowClutches = false
    }

    val headerTitle = when {
        isSimpleMode && simpleShowClutches -> s.clutchesAndEggsTitle
        isSimpleMode -> s.breedingPairsTitle
        selectedTab == 0 -> s.breeding
        else -> tabs[selectedTab]
    }
    val topSelectorTabs = if (isSimpleMode) listOf(s.navPairs, s.clutchesAndEggsTitle) else tabs
    val activeTopIndex = if (isSimpleMode) (if (simpleShowClutches) 1 else 0) else selectedTab

    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 820.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            MinimalScreenHeader(
                title = headerTitle,
                onBack = if (isSimpleMode && simpleShowClutches) ({ simpleShowClutches = false }) else null,
                leftAction = if (isSimpleMode && !simpleShowClutches && onOpenProfile != null) {
                    {
                        HeaderCircleButton(
                            icon = Icons.Rounded.Person,
                            contentDescription = "Profile & Mode Settings",
                            onClick = onOpenProfile,
                            testTag = "simple_mode_profile_btn"
                        )
                    }
                } else null,
                rightActions = {
                    if (isSimpleMode && onOpenShowcase != null) {
                        HeaderCircleButton(
                            icon = Icons.Rounded.Storefront,
                            contentDescription = "Aviary Showcase",
                            onClick = onOpenShowcase,
                            testTag = "simple_mode_showcase_btn"
                        )
                    }
                    if (isSimpleMode && onOpenNotifications != null) {
                        Box {
                            HeaderCircleButton(
                                icon = Icons.Rounded.Notifications,
                                contentDescription = "Notifications & Bird Transfers",
                                onClick = onOpenNotifications,
                                testTag = "simple_mode_notifications_btn"
                            )
                            if (alertBadgeCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.error)
                                )
                            }
                        }
                    }
                    if ((!isSimpleMode && selectedTab == 1) || (isSimpleMode && !simpleShowClutches)) {
                        HeaderCircleButton(
                            icon = Icons.Rounded.History,
                            contentDescription = "Compare & Rank Pairs",
                            onClick = { showComparePairs = !showComparePairs },
                            testTag = "toggle_pair_comparison"
                        )
                    }
                    if (((isSimpleMode && !simpleShowClutches) || (!isSimpleMode && selectedTab == 1)) && data.canManageBreeding) {
                        HeaderCircleButton(
                            icon = Icons.Rounded.Add,
                            contentDescription = "Create Breeding Pair",
                            onClick = { triggerCreatePair = true },
                            testTag = "create_pair_button"
                        )
                    }
                }
            )

            // Top Selector Bar (shown in both Simple and Advanced modes)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                topSelectorTabs.forEachIndexed { idx, label ->
                    val isSelected = activeTopIndex == idx
                    val pillBg by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.surface else Color.White.copy(alpha = 0.22f),
                        animationSpec = tween(200),
                        label = "breeding_tab_bg"
                    )
                    val pillBorder by animateColorAsState(
                        targetValue = if (isSelected) Color.White.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.34f),
                        animationSpec = tween(200),
                        label = "breeding_tab_border"
                    )
                    val pillTextColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.White,
                        animationSpec = tween(200),
                        label = "breeding_tab_text"
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(pillBg)
                            .border(BorderStroke(1.dp, pillBorder), RoundedCornerShape(50))
                            .clickable {
                                if (isSimpleMode) {
                                    simpleShowClutches = (idx == 1)
                                } else {
                                    selectedTab = idx
                                }
                            }
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                            .testTag("breeding_tab_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = pillTextColor
                        )
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                val activeTabKey = if (isSimpleMode) (if (simpleShowClutches) 1 else 0) else selectedTab
                AnimatedContent(
                    targetState = activeTabKey,
                    transitionSpec = {
                        val dir = if (targetState >= initialState) 1 else -1
                        (fadeIn(tween(220)) + slideInHorizontally(tween(240)) { dir * it / 8 }) togetherWith
                            (fadeOut(tween(160)) + slideOutHorizontally(tween(200)) { -dir * it / 8 })
                    },
                    label = "breeding_tab_content"
                ) { tabIdx ->
                    if (isSimpleMode) {
                        if (tabIdx == 1) {
                            ClutchesAndEggsTab(
                                data = data,
                                onSaveClutch = onSaveClutch,
                                onSaveEgg = onSaveEgg,
                                onHatchEggToChick = onHatchEggToChick,
                                eggCandlingState = eggCandlingState,
                                onAnalyzeEggCandlingPhoto = onAnalyzeEggCandlingPhoto,
                                onClearEggCandlingAnalysis = onClearEggCandlingAnalysis
                            )
                        } else {
                            PairsAndComparisonTab(
                                data = data,
                                weatherState = weatherState,
                                useMetricUnits = useMetricUnits,
                                onRefreshLocationWeather = onRefreshLocationWeather,
                                onSearchWeatherCity = onSearchWeatherCity,
                                showWeatherBanner = false,
                                showCreateDialogExternal = triggerCreatePair,
                                onDismissCreateDialogExternal = { triggerCreatePair = false },
                                showCompareExternal = showComparePairs,
                                onToggleCompareExternal = { showComparePairs = !showComparePairs },
                                onOpenClutchesTab = { simpleShowClutches = true },
                                onOpenPairDetail = onOpenPairDetail,
                                onSavePair = onSavePair,
                                onUpdatePairStatus = onUpdatePairStatus,
                                onAddEggToPair = onAddEggToPair
                            )
                        }
                    } else {
                        when (tabIdx) {
                            0 -> BreedingOverviewTab(
                                data = data,
                                weatherState = weatherState,
                                useMetricUnits = useMetricUnits,
                                onRefreshLocationWeather = onRefreshLocationWeather,
                                onSearchWeatherCity = onSearchWeatherCity,
                                onOpenBirds = onOpenBirds,
                                onOpenPairsTab = { selectedTab = 1 },
                                onOpenClutchesTab = { selectedTab = 2 },
                                onOpenCalendar = onOpenCalendar,
                                onOpenAnimals = onOpenAnimals
                            )
                            1 -> PairsAndComparisonTab(
                                data = data,
                                weatherState = weatherState,
                                useMetricUnits = useMetricUnits,
                                onRefreshLocationWeather = onRefreshLocationWeather,
                                onSearchWeatherCity = onSearchWeatherCity,
                                showWeatherBanner = false,
                                showCreateDialogExternal = triggerCreatePair,
                                onDismissCreateDialogExternal = { triggerCreatePair = false },
                                showCompareExternal = showComparePairs,
                                onToggleCompareExternal = { showComparePairs = !showComparePairs },
                                onOpenClutchesTab = { selectedTab = 2 },
                                onOpenPairDetail = onOpenPairDetail,
                                onSavePair = onSavePair,
                                onUpdatePairStatus = onUpdatePairStatus,
                                onAddEggToPair = onAddEggToPair
                            )
                            2 -> ClutchesAndEggsTab(
                                data = data,
                                onSaveClutch = onSaveClutch,
                                onSaveEgg = onSaveEgg,
                                onHatchEggToChick = onHatchEggToChick,
                                eggCandlingState = eggCandlingState,
                                onAnalyzeEggCandlingPhoto = onAnalyzeEggCandlingPhoto,
                                onClearEggCandlingAnalysis = onClearEggCandlingAnalysis
                            )
                            3 -> IncubatorsTab(data, onSaveIncubator, onSaveEgg)
                        }
                    }
                }
            }
        }
    }
    }
}
