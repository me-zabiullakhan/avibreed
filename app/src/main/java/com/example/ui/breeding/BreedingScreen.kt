package com.example.ui.breeding

import androidx.activity.compose.BackHandler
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
import com.example.data.model.BreedingPair
import com.example.data.model.Clutch
import com.example.data.model.Egg
import com.example.data.model.Incubator
import com.example.ui.components.HeaderCircleButton
import com.example.ui.components.MinimalScreenHeader
import com.example.viewmodel.AviaryWorkspaceData

@Composable
fun BreedingScreen(
    data: AviaryWorkspaceData,
    initialTab: Int = 0,
    tabSelectionSeq: Int = 0,
    isSimpleMode: Boolean = false,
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
) {
    var selectedTab by remember { mutableIntStateOf(if (isSimpleMode) 1 else initialTab) }
    var simpleShowClutches by remember { mutableStateOf(false) }
    var triggerCreatePair by remember { mutableStateOf(false) }
    var showComparePairs by remember { mutableStateOf(false) }
    val alertBadgeCount = remember(data.notifications, data.incomingTransfers) {
        data.notifications.count { !it.read } + data.incomingTransfers.count { it.status == "Pending" }
    }
    val tabs = listOf("Overview", "Pairs", "Clutches & Eggs", "Incubators")

    LaunchedEffect(initialTab, tabSelectionSeq, isSimpleMode) {
        selectedTab = if (isSimpleMode) 1 else initialTab
        if (isSimpleMode) {
            simpleShowClutches = false
        }
    }

    BackHandler(enabled = isSimpleMode && simpleShowClutches) {
        simpleShowClutches = false
    }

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
            if (isSimpleMode && simpleShowClutches) {
                MinimalScreenHeader(
                    title = "Clutches & Eggs",
                    onBack = { simpleShowClutches = false }
                )
            } else {
                val activeTitle = when {
                    isSimpleMode -> "Pairs"
                    selectedTab == 0 -> "Breeding"
                    else -> tabs[selectedTab]
                }
                MinimalScreenHeader(
                    title = activeTitle,
                    leftAction = if (isSimpleMode && onOpenProfile != null) {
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
                        if (!isSimpleMode && selectedTab == 1) {
                            HeaderCircleButton(
                                icon = Icons.Rounded.History,
                                contentDescription = "Compare & Rank Pairs",
                                onClick = { showComparePairs = !showComparePairs },
                                testTag = "toggle_pair_comparison"
                            )
                        }
                        if ((isSimpleMode || selectedTab == 1) && data.canManageBreeding) {
                            HeaderCircleButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "Create Breeding Pair",
                                onClick = { triggerCreatePair = true },
                                testTag = "create_pair_button"
                            )
                        }
                    }
                )
            }

            if (!isSimpleMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEachIndexed { idx, label ->
                        FilterChip(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            label = { Text(label) },
                            modifier = Modifier.testTag("breeding_tab_$idx")
                        )
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                if (isSimpleMode) {
                    if (simpleShowClutches) {
                        ClutchesAndEggsTab(data, onSaveClutch, onSaveEgg, onHatchEggToChick)
                    } else {
                        PairsAndComparisonTab(
                            data = data,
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
                    when (selectedTab) {
                        0 -> BreedingOverviewTab(
                            data = data,
                            onOpenBirds = onOpenBirds,
                            onOpenPairsTab = { selectedTab = 1 },
                            onOpenClutchesTab = { selectedTab = 2 },
                            onOpenCalendar = onOpenCalendar,
                            onOpenAnimals = onOpenAnimals
                        )
                        1 -> PairsAndComparisonTab(
                            data = data,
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
                        2 -> ClutchesAndEggsTab(data, onSaveClutch, onSaveEgg, onHatchEggToChick)
                        3 -> IncubatorsTab(data, onSaveIncubator, onSaveEgg)
                    }
                }
            }
        }
    }
}
