package com.example.ui.birds

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Bird
import com.example.domain.BirdCatalogHelpers
import com.example.domain.BreedingAnalytics
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HeaderCircleButton
import com.example.ui.components.MinimalScreenHeader
import com.example.ui.components.PhotoThumbnail
import com.example.ui.components.SearchWithTuneBar
import com.example.ui.components.StatusPill
import com.example.ui.components.toneForStatus
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.FemalePink
import com.example.ui.theme.FemalePinkDark
import com.example.ui.theme.LocalAviBreedColors
import com.example.ui.theme.MutedInk
import com.example.ui.theme.PinkFemaleRose
import com.example.ui.theme.SkyMaleBlue
import com.example.ui.theme.SkyMaleBlueDark
import com.example.ui.theme.SlateNeutral
import com.example.ui.theme.isDarkTheme
import com.example.util.ReportExporter
import com.example.viewmodel.AviaryWorkspaceData

@Composable
fun BirdsScreen(
    data: AviaryWorkspaceData,
    openCreateBirdSeq: Int = 0,
    onOpenProfile: (() -> Unit)? = null,
    onOpenShowcase: (() -> Unit)? = null,
    onOpenNotifications: (() -> Unit)? = null,
    onOpenBirdDetail: (String) -> Unit,
    onSaveBird: (Bird) -> Unit,
    onSaveBirdWithMate: (Bird, Bird?) -> Unit = { b, _ -> onSaveBird(b) },
    onBulkSaveBirds: (List<Bird>) -> Unit,
    onDeleteBird: (Bird) -> Unit,
    isProSubscribed: Boolean = true,
    onOpenSubscription: () -> Unit = {},
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val alertBadgeCount = remember(data.notifications, data.incomingTransfers) {
        data.notifications.count { !it.read } + data.incomingTransfers.count { it.status == "Pending" }
    }
    var search by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("All") }
    var genderFilter by remember { mutableStateOf("All") }
    var ageFilter by remember { mutableStateOf("All") }
    var speciesFilter by remember { mutableStateOf("All") }
    var sortBy by remember { mutableStateOf("Latest First") }
    var showFilters by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showToolsMenu by remember { mutableStateOf(false) }

    var editingBird by remember { mutableStateOf<Bird?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showBulkDialog by remember { mutableStateOf(false) }
    var showCsvImportDialog by remember { mutableStateOf(false) }
    var showProUpgradeLimitDialog by remember { mutableStateOf(false) }

    LaunchedEffect(openCreateBirdSeq) {
        if (openCreateBirdSeq > 0 && data.canManageBirds) {
            if (!isProSubscribed && data.birds.size >= 25) {
                showProUpgradeLimitDialog = true
            } else {
                showCreateDialog = true
            }
        }
    }

    val filtered = remember(data.birds, search, statusFilter, genderFilter, ageFilter, speciesFilter, sortBy) {
        val q = search.trim().lowercase()
        val list = data.birds.filter { b ->
            val matchQ = q.isBlank() ||
                b.displayTitle().lowercase().contains(q) ||
                b.speciesName.lowercase().contains(q) ||
                b.mutation.lowercase().contains(q) ||
                b.variety.lowercase().contains(q) ||
                b.ringNumber.lowercase().contains(q) ||
                b.birdCode.lowercase().contains(q)
            val matchStatus = statusFilter == "All" || b.availabilityStatus == statusFilter
            val matchGender = genderFilter == "All" || b.gender == genderFilter
            val matchSpecies = speciesFilter == "All" || b.speciesName == speciesFilter
            val matchAge = when (ageFilter) {
                "Juvenile" -> BreedingAnalytics.isBirdJuvenile(b)
                "Adult" -> !BreedingAnalytics.isBirdJuvenile(b)
                else -> true
            }
            matchQ && matchStatus && matchGender && matchSpecies && matchAge
        }
        when (sortBy) {
            "Name" -> list.sortedBy { it.displayTitle() }
            "Ring" -> list.sortedBy { it.ringNumber }
            "Price" -> list.sortedByDescending { it.sellingPrice }
            else -> list.sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
    }

    val hasActiveFilter = statusFilter != "All" || genderFilter != "All" || ageFilter != "All" || speciesFilter != "All"

    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 820.dp)
                    .fillMaxSize()
            ) {
            MinimalScreenHeader(
                title = s.navBirds,
                leftAction = if (onOpenProfile != null) {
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
                    if (onOpenShowcase != null) {
                        HeaderCircleButton(
                            icon = Icons.Rounded.Storefront,
                            contentDescription = "Aviary Showcase",
                            onClick = onOpenShowcase,
                            testTag = "simple_mode_showcase_btn"
                        )
                    }
                    if (onOpenNotifications != null) {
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
                    Box {
                        HeaderCircleButton(
                            icon = Icons.Rounded.History,
                            contentDescription = "Bulk & Export Tools",
                            onClick = { showToolsMenu = true },
                            testTag = "birds_tools_btn"
                        )
                        DropdownMenu(expanded = showToolsMenu, onDismissRequest = { showToolsMenu = false }) {
                            if (data.canManageBirds) {
                                DropdownMenuItem(
                                    text = { Text("Bulk Register Birds") },
                                    leadingIcon = { Icon(Icons.Rounded.PlaylistAdd, contentDescription = null) },
                                    onClick = { showToolsMenu = false; showBulkDialog = true }
                                )
                                DropdownMenuItem(
                                    text = { Text("Import CSV") },
                                    leadingIcon = { Icon(Icons.Rounded.Upload, contentDescription = null) },
                                    onClick = { showToolsMenu = false; showCsvImportDialog = true }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Export Birds CSV") },
                                leadingIcon = { Icon(Icons.Rounded.Download, contentDescription = null) },
                                onClick = {
                                    showToolsMenu = false
                                    val headers = listOf("Bird Code", "Name", "Ring", "Species", "Mutation", "Gender", "DOB", "Cage", "Status", "Price")
                                    val rows = filtered.map {
                                        listOf(it.birdCode, it.name, it.ringNumber, it.speciesName, it.mutation, it.gender, it.birthDate, it.cageLabel, it.availabilityStatus, it.sellingPrice.toString())
                                    }
                                    ReportExporter.exportCsv(context, "birds_export.csv", headers, rows)
                                }
                            )
                        }
                    }
                    if (data.canManageBirds) {
                        HeaderCircleButton(
                            icon = Icons.Rounded.Add,
                            contentDescription = "Add Bird",
                            onClick = {
                                if (!isProSubscribed && data.birds.size >= 25) {
                                    showProUpgradeLimitDialog = true
                                } else {
                                    showCreateDialog = true
                                }
                            },
                            testTag = "add_bird_fab"
                        )
                    }
                }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!isProSubscribed) {
                    item {
                        com.example.ui.monetization.AdMobBannerCard(
                            isProSubscribed = false,
                            onUpgradeClick = onOpenSubscription
                        )
                    }
                }

                item {
                    SearchWithTuneBar(
                        query = search,
                        onQueryChange = { search = it },
                        placeholder = s.searchPlaceholder,
                        tuneActive = showFilters || hasActiveFilter,
                        onTuneClick = { showFilters = !showFilters }
                    )
                }

                item {
                    AnimatedVisibility(
                        visible = showFilters,
                        enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)) + fadeIn(tween(200)),
                        exit = shrinkVertically(tween(180)) + fadeOut(tween(150))
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("All", "Available", "Reserved", "Paired", "Sold", "Deceased", "Retired", "Gifted", "Lost", "Others").forEach { st ->
                                    FilterChip(selected = statusFilter == st, onClick = { statusFilter = st }, label = { Text(st) })
                                }
                            }
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("All", "Male", "Female", "Unknown").forEach { g ->
                                    FilterChip(selected = genderFilter == g, onClick = { genderFilter = g }, label = { Text(if (g == "All") "All Sex" else g) })
                                }
                                listOf("All", "Adult", "Juvenile").forEach { a ->
                                    FilterChip(selected = ageFilter == a, onClick = { ageFilter = a }, label = { Text(if (a == "All") "All Ages" else a) })
                                }
                            }
                            if (data.species.isNotEmpty()) {
                                val sortedFilterSpecies = remember(data.species) {
                                    BirdCatalogHelpers.sortSpeciesMostCommonFirst(data.species)
                                }
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    FilterChip(selected = speciesFilter == "All", onClick = { speciesFilter = "All" }, label = { Text("All Species") })
                                    sortedFilterSpecies.forEach { sp ->
                                        val isCommon = BirdCatalogHelpers.isMostCommonSpeciesName(sp.name)
                                        FilterChip(
                                            selected = speciesFilter == sp.name,
                                            onClick = { speciesFilter = sp.name },
                                            label = { Text(if (isCommon) "★ ${sp.name}" else sp.name) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(3.5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)))
                            )
                            Spacer(Modifier.height(6.dp))
                            Text("${filtered.size} ${s.birds}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                        Box {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { showSortMenu = true }.padding(4.dp)
                            ) {
                                Text(sortBy, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                            DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                                listOf("Latest First", "Name", "Ring", "Price").forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = { sortBy = option; showSortMenu = false }
                                    )
                                }
                            }
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No Birds Registered Yet",
                            subtitle = "Add your first individual bird with ring number, mutation, photos, and cage location.",
                            buttonLabel = if (data.canManageBirds) "Register Bird" else null,
                            onButtonClick = if (data.canManageBirds) ({ showCreateDialog = true }) else null
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { bird ->
                        BirdDirectoryCard(
                            bird = bird,
                            onClick = { onOpenBirdDetail(bird.id) }
                        )
                    }
                }
            }
        }
    }
    }

    if (showCreateDialog || editingBird != null) {
        BirdFormDialog(
            initial = editingBird,
            data = data,
            onDismiss = {
                showCreateDialog = false
                editingBird = null
            },
            onSave = { bird ->
                onSaveBird(bird)
                showCreateDialog = false
                editingBird = null
            },
            onSaveWithMate = { bird, mate ->
                onSaveBirdWithMate(bird, mate)
                showCreateDialog = false
                editingBird = null
            }
        )
    }

    if (showBulkDialog) {
        BulkBirdRegistrationDialog(
            data = data,
            onDismiss = { showBulkDialog = false },
            onBulkSave = { birds ->
                onBulkSaveBirds(birds)
                showBulkDialog = false
            }
        )
    }

    if (showCsvImportDialog) {
        BulkCsvImportDialog(
            data = data,
            onDismiss = { showCsvImportDialog = false },
            onImport = { birds ->
                onBulkSaveBirds(birds)
                showCsvImportDialog = false
            }
        )
    }

    if (showProUpgradeLimitDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showProUpgradeLimitDialog = false },
            title = { Text("Free Tier Bird Limit Reached") },
            text = {
                Text("Free tier allows tracking up to 25 active birds. Upgrade to AVIBREED Pro for unlimited birds, unlimited aviaries, multi-device sync, and a 100% ad-free experience.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showProUpgradeLimitDialog = false
                        onOpenSubscription()
                    }
                ) {
                    Text("View Pro Plans")
                }
            },
            dismissButton = {
                TextButton(onClick = { showProUpgradeLimitDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private data class BirdCardGenderPalette(
    val glyph: String,
    val accent: Color,
    val surface: Color,
    val plinth: Color,
    val border: Color,
)

@Composable
private fun BirdDirectoryCard(
    bird: Bird,
    onClick: () -> Unit,
) {
    val ext = LocalAviBreedColors.current
    val isDark = isDarkTheme()
    val palette = when (bird.gender) {
        "Male" -> BirdCardGenderPalette(
            glyph = "♂",
            accent = if (isDark) SkyMaleBlueDark else SkyMaleBlue,
            surface = if (isDark) Color(0xFF182B42) else Color(0xFFE0F0FF),
            plinth = SkyMaleBlue.copy(alpha = if (isDark) 0.48f else 0.36f),
            border = SkyMaleBlue.copy(alpha = if (isDark) 0.58f else 0.46f),
        )
        "Female" -> BirdCardGenderPalette(
            glyph = "♀",
            accent = if (isDark) FemalePinkDark else FemalePink,
            surface = if (isDark) Color(0xFF3A1D2F) else Color(0xFFFCE7F3),
            plinth = FemalePink.copy(alpha = if (isDark) 0.48f else 0.36f),
            border = FemalePink.copy(alpha = if (isDark) 0.58f else 0.46f),
        )
        else -> BirdCardGenderPalette(
            glyph = "?",
            accent = if (isDark) Color(0xFFB9B0C5) else SlateNeutral,
            surface = MaterialTheme.colorScheme.surface,
            plinth = ext.divider.copy(alpha = if (isDark) 0.75f else 0.90f),
            border = ext.divider,
        )
    }
    val ageMonths = remember(bird.birthDate, bird.estimatedAgeMonths) {
        val days = BreedingAnalytics.daysBetween(bird.birthDate, BreedingAnalytics.todayIso())
        if (days != null && days >= 0L) (days / 30L).toInt() else bird.estimatedAgeMonths.toInt()
    }
    val mutationText = listOf(bird.mutation, bird.variety)
        .filter { it.isNotBlank() }
        .joinToString(" · ")
    val titleText = bird.name.ifBlank { bird.birdCode }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bird_card_${bird.id}")
    ) {
        // 3D extruded bottom plinth subtly tinted by bird gender
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 5.dp, start = 2.dp, end = 2.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(palette.plinth)
        )

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(1.2.dp, palette.border),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 5.dp)
                .clickable(onClick = onClick)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PhotoThumbnail(
                    path = bird.photoPaths.firstOrNull().orEmpty(),
                    contentDescription = bird.displayTitle(),
                    size = 56.dp,
                    height = 74.dp,
                    circle = false,
                    speciesName = bird.speciesName,
                    borderColor = palette.accent.copy(alpha = 0.65f)
                )
                Spacer(Modifier.width(14.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(palette.accent.copy(alpha = 0.20f))
                                .padding(horizontal = 7.dp, vertical = 1.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = palette.glyph,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (bird.speciesName.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.65f else 0.90f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = bird.speciesName,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (mutationText.isNotBlank()) {
                            Text(
                                text = mutationText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "#${bird.ringNumber.ifBlank { "No ring" }}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text("·", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "${ageMonths}m",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    StatusPill(bird.availabilityStatus, toneForStatus(bird.availabilityStatus))
                    Icon(
                        Icons.Rounded.ArrowOutward,
                        contentDescription = "Open Bird Details",
                        tint = palette.accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
