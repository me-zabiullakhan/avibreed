package com.example.ui.dashboard

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.domain.BreedingAnalytics
import com.example.ui.components.AviBirdVector
import com.example.ui.components.PhotoThumbnail
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmberGold
import com.example.ui.theme.DarkPrimary
import com.example.ui.theme.DarkSecondary
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LightAccent
import com.example.ui.theme.LightPrimary
import com.example.ui.theme.LightSecondary
import com.example.ui.theme.LocalAviBreedColors
import com.example.ui.theme.LocalResolvedVisualTheme
import com.example.ui.theme.PinkFemaleRose
import com.example.ui.theme.ResolvedVisualTheme
import com.example.ui.theme.SkyMaleBlue
import com.example.ui.theme.SlateNeutral
import com.example.ui.theme.SunsetPrimary
import com.example.ui.theme.TerracottaAlert
import com.example.ui.theme.isDarkTheme
import com.example.util.PhotoStorageHelper
import com.example.viewmodel.AviaryWorkspaceData
import java.util.Calendar

@Composable
fun DashboardGreetingHeader(
    displayName: String,
    photoUrl: String = "",
    themeMode: String,
    unreadAlertsCount: Int,
    onSelectThemeMode: (String) -> Unit,
    onOpenProfile: () -> Unit = {},
    onOpenCalendarAlerts: () -> Unit,
) {
    val s = LocalAppStrings.current
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val (greeting, greetIcon) = when (hour) {
        in 5..11 -> s.goodMorning to Icons.Rounded.WbSunny
        in 12..16 -> s.goodAfternoon to Icons.Rounded.WbSunny
        in 17..19 -> s.goodEvening to Icons.Rounded.WbTwilight
        else -> s.goodNight to Icons.Rounded.NightsStay
    }
    val initials = displayName.trim().split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "AV" }
    val avatarFile = remember(photoUrl) { PhotoStorageHelper.resolvePhotoFile(photoUrl) }

    var showThemeMenu by remember { mutableStateOf(false) }
    val themeIcon = when (themeMode) {
        "Black" -> Icons.Rounded.DarkMode
        "Sunset" -> Icons.Rounded.WbTwilight
        "Auto" -> Icons.Rounded.BrightnessAuto
        else -> Icons.Rounded.WbSunny
    }

    val ext = LocalAviBreedColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onOpenProfile)
                .padding(vertical = 2.dp)
                .testTag("header_profile_button")
        ) {
            Box(modifier = Modifier.size(50.dp)) {
                if (avatarFile != null) {
                    AsyncImage(
                        model = avatarFile,
                        contentDescription = "Open Profile",
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .border(2.dp, Color.White, CircleShape)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f))
                            .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(ext.accent)
                        .border(1.5.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = greetIcon,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = displayName.ifBlank { "Aviary Keeper" },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.34f)),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { showThemeMenu = true }
                        .testTag("theme_mode_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = themeIcon,
                            contentDescription = "Theme: $themeMode",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                DropdownMenu(expanded = showThemeMenu, onDismissRequest = { showThemeMenu = false }) {
                    listOf(
                        Triple("White", s.themeWhite, Icons.Rounded.WbSunny),
                        Triple("Black", s.themeBlack, Icons.Rounded.DarkMode),
                        Triple("Sunset", s.themeSunset, Icons.Rounded.WbTwilight),
                        Triple("Auto", s.themeAuto, Icons.Rounded.BrightnessAuto),
                    ).forEach { (mode, label, icon) ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (themeMode == mode) "✓ $label" else label,
                                    fontWeight = if (themeMode == mode) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            leadingIcon = { Icon(icon, contentDescription = null) },
                            onClick = {
                                onSelectThemeMode(mode)
                                showThemeMenu = false
                            }
                        )
                    }
                }
            }

            Box {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.34f)),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenCalendarAlerts)
                        .testTag("header_alerts_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Notifications,
                            contentDescription = "Notifications & Smart Alerts",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                if (unreadAlertsCount > 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondary,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Text(
                            text = if (unreadAlertsCount > 9) "9+" else unreadAlertsCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HeroFinanceFlockCard(
    data: AviaryWorkspaceData,
    onOpenFinance: () -> Unit,
    onOpenBirds: () -> Unit,
    onOpenBreeding: () -> Unit,
    onOpenSales: () -> Unit,
    onAviaryPillClick: () -> Unit,
) {
    val s = LocalAppStrings.current
    val m = data.metrics
    val cur = data.currencyCode
    val ext = LocalAviBreedColors.current
    val gradient = Brush.linearGradient(colors = ext.heroGradientColors)
    val basePlinthColors = ext.heroGradientColors.map { lerp(it, Color.Black, 0.45f) }
    val netText = if (m.netProfit < 0) {
        "-${BreedingAnalytics.formatCurrency(kotlin.math.abs(m.netProfit), cur)}"
    } else {
        BreedingAnalytics.formatCurrency(m.netProfit, cur)
    }

    // Layered 3D hero card with extruded depth plinth, specular bevel highlight, and glass well
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
            .testTag("hero_finance_card")
    ) {
        // 3D extruded lower edge / depth plinth
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = basePlinthColors.last(),
            shadowElevation = 14.dp,
            modifier = Modifier
                .matchParentSize()
                .offset(y = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(Brush.linearGradient(colors = basePlinthColors))
            )
        }

        // Main elevated 3D face
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.Transparent,
            shadowElevation = 10.dp,
            border = BorderStroke(
                width = 1.25.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.52f), Color.White.copy(alpha = 0.10f))
                )
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.background(gradient)) {
                // Soft 3D specular gloss overlay
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.22f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.16f)
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(900f, 700f)
                            )
                        )
                )

                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = onOpenFinance)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = s.financeNet,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                                Icon(
                                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.92f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = netText,
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.ArrowUpward, contentDescription = null, tint = Color(0xFF6EE7B7), modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        text = "${BreedingAnalytics.formatCurrency(m.totalRevenue, cur)} in",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.ArrowDownward, contentDescription = null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        text = "${BreedingAnalytics.formatCurrency(m.totalExpenses, cur)} out",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        val activeAv = data.activeAviary
                        val currentUid = data.userProfile?.userId.orEmpty()
                        val roleTag = when {
                            activeAv == null -> ""
                            activeAv.ownerId == currentUid -> "Owner"
                            else -> data.currentMember?.role?.ifBlank { "Staff" } ?: "Staff"
                        }
                        Surface(
                            color = Color.White.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(50),
                            shadowElevation = 3.dp,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.38f)),
                            modifier = Modifier
                                .clickable(onClick = onAviaryPillClick)
                                .testTag("switch_aviary_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFDE68A), modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = activeAv?.name?.take(14)?.ifBlank { cur } ?: cur,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (roleTag.isNotBlank()) {
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "· $roleTag",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFDE68A),
                                        maxLines = 1
                                    )
                                }
                                Spacer(Modifier.width(2.dp))
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Switch aviary",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Black.copy(alpha = 0.18f),
                        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HeroStatColumn(m.totalBirds.toString(), s.birds, Modifier.weight(1f), onOpenBirds)
                            Box(modifier = Modifier.width(1.dp).height(28.dp).background(Color.White.copy(alpha = 0.24f)))
                            HeroStatColumn(m.totalPairs.toString(), s.pairs, Modifier.weight(1f), onOpenBreeding)
                            Box(modifier = Modifier.width(1.dp).height(28.dp).background(Color.White.copy(alpha = 0.24f)))
                            HeroStatColumn(m.availableForSale.toString(), s.forSale, Modifier.weight(1f), onOpenSales)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroStatColumn(value: String, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
        Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.9f))
    }
}

@Composable
fun AccentSectionHeader(title: String, actionText: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column {
            Box(
                modifier = Modifier
                    .width(32.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)))
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        if (!actionText.isNullOrBlank() && onAction != null) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun BentoAviaryGrid(
    onOpenBreeding: () -> Unit,
    onOpenBirds: () -> Unit,
    onOpenSales: () -> Unit,
    onOpenFinance: () -> Unit,
) {
    val s = LocalAppStrings.current
    val isDark = isDarkTheme()
    val ext = LocalAviBreedColors.current
    val resolvedTheme = LocalResolvedVisualTheme.current
    val isSunset = resolvedTheme == ResolvedVisualTheme.SUNSET
    val baseSurface = MaterialTheme.colorScheme.surface
    fun tileTint(lightTint: Color, darkAccent: Color): Color =
        if (isDark) lerp(baseSurface, darkAccent, 0.16f) else lightTint

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BentoActionTile(
                title = s.breeding,
                subtitle = s.breedingSub,
                icon = Icons.Rounded.Favorite,
                iconGradient = if (isSunset) listOf(SunsetPrimary, Color(0xFFFF9860)) else listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary),
                cardTint = tileTint(ext.secondarySurface, DarkPrimary),
                onClick = onOpenBreeding,
                modifier = Modifier.weight(1f).testTag("bento_breeding")
            )
            BentoActionTile(
                title = s.birdsAndPedigree,
                subtitle = s.birdsAndPedigreeSub,
                icon = Icons.Rounded.AccountTree,
                iconGradient = listOf(MaterialTheme.colorScheme.secondary, Color(0xFF6A2B91)),
                cardTint = tileTint(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f), DarkSecondary),
                onClick = onOpenBirds,
                modifier = Modifier.weight(1f).testTag("bento_birds")
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BentoActionTile(
                title = s.salesAndBuyers,
                subtitle = s.salesAndBuyersSub,
                icon = Icons.Rounded.Sell,
                iconGradient = if (isSunset) listOf(SunsetPrimary, Color(0xFFFF9860)) else listOf(MaterialTheme.colorScheme.primary, ext.accent),
                cardTint = tileTint(ext.secondarySurface, if (isSunset) SunsetPrimary else LightPrimary),
                onClick = onOpenSales,
                modifier = Modifier.weight(1f).testTag("bento_sales")
            )
            BentoActionTile(
                title = s.finance,
                subtitle = s.financeSub,
                icon = Icons.Rounded.PieChart,
                iconGradient = listOf(ext.accent, Color(0xFF35B99A)),
                cardTint = tileTint(ext.successContainer.copy(alpha = 0.72f), ext.accent),
                onClick = onOpenFinance,
                modifier = Modifier.weight(1f).testTag("bento_finance")
            )
        }
    }
}

@Composable
fun DashboardOperationsGrid(
    data: AviaryWorkspaceData,
    onOpenShowcase: () -> Unit,
    onOpenInventory: () -> Unit,
    onOpenHealth: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenGenetics: () -> Unit = {},
    onOpenSmartMate: () -> Unit = {},
    onOpenAiPhotoCheck: () -> Unit = {},
    onOpenQrScanner: () -> Unit = {},
) {
    val isDark = isDarkTheme()
    val ext = LocalAviBreedColors.current
    val resolvedTheme = LocalResolvedVisualTheme.current
    val isSunset = resolvedTheme == ResolvedVisualTheme.SUNSET
    val baseSurface = MaterialTheme.colorScheme.surface
    fun tileTint(lightTint: Color, darkAccent: Color): Color =
        if (isDark) lerp(baseSurface, darkAccent, 0.16f) else lightTint

    val listedCount = data.myShowcase?.items?.size ?: 0
    val lowStockCount = data.metrics.lowStockItems.size
    val healthAlertCount = data.metrics.birdsRequiringAttention

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BentoActionTile(
                title = "Showcase",
                subtitle = if (listedCount > 0) "$listedCount listed · Explore" else "Share & explore",
                icon = Icons.Rounded.Storefront,
                iconGradient = if (isSunset) listOf(SunsetPrimary, Color(0xFFFF8F5A)) else listOf(Color(0xFF6366F1), Color(0xFF8B5CF6)),
                cardTint = tileTint(ext.secondarySurface, Color(0xFF6366F1)),
                onClick = onOpenShowcase,
                modifier = Modifier.weight(1f).testTag("bento_showcase")
            )
            BentoActionTile(
                title = "Inventory",
                subtitle = if (lowStockCount > 0) "$lowStockCount low stock · ${data.inventory.size}" else "${data.inventory.size} feed & items",
                icon = Icons.Rounded.Inventory2,
                iconGradient = listOf(Color(0xFFD97706), Color(0xFFF59E0B)),
                cardTint = tileTint(ext.warningContainer.copy(alpha = 0.65f), Color(0xFFD97706)),
                onClick = onOpenInventory,
                modifier = Modifier.weight(1f).testTag("bento_inventory")
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BentoActionTile(
                title = "Health",
                subtitle = if (healthAlertCount > 0) "$healthAlertCount need care" else "${data.healthRecords.size} care records",
                icon = Icons.Rounded.HealthAndSafety,
                iconGradient = listOf(Color(0xFFE11D48), Color(0xFFF43F5E)),
                cardTint = tileTint(ext.alertContainer.copy(alpha = 0.65f), Color(0xFFE11D48)),
                onClick = onOpenHealth,
                modifier = Modifier.weight(1f).testTag("bento_health")
            )
            BentoActionTile(
                title = "Reports",
                subtitle = "PDF, Excel & Letterhead",
                icon = Icons.Rounded.Assessment,
                iconGradient = listOf(Color(0xFF0EA5E9), Color(0xFF2563EB)),
                cardTint = tileTint(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.58f), Color(0xFF0EA5E9)),
                onClick = onOpenReports,
                modifier = Modifier.weight(1f).testTag("bento_reports")
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BentoActionTile(
                title = "Smart Mate",
                subtitle = "COI % & pedigree match",
                icon = Icons.Rounded.Favorite,
                iconGradient = listOf(Color(0xFF10B981), Color(0xFF059669)),
                cardTint = tileTint(ext.successContainer.copy(alpha = 0.62f), Color(0xFF10B981)),
                onClick = onOpenSmartMate,
                modifier = Modifier.weight(1f).testTag("bento_smart_mate")
            )
            BentoActionTile(
                title = "AI Photo Check",
                subtitle = "Bird morph & egg candle",
                icon = Icons.Rounded.PhotoCamera,
                iconGradient = listOf(Color(0xFF7C3AED), Color(0xFFA855F7)),
                cardTint = tileTint(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f), Color(0xFF7C3AED)),
                onClick = onOpenAiPhotoCheck,
                modifier = Modifier.weight(1f).testTag("bento_ai_photo")
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BentoActionTile(
                title = "Genetics Calc",
                subtitle = "Punnett Square chicks",
                icon = Icons.Rounded.AutoAwesome,
                iconGradient = listOf(Color(0xFF8B5CF6), Color(0xFFEC4899)),
                cardTint = tileTint(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f), Color(0xFF8B5CF6)),
                onClick = onOpenGenetics,
                modifier = Modifier.weight(1f).testTag("bento_genetics")
            )
            BentoActionTile(
                title = "QR Scan",
                subtitle = "Scan bird or cage QR",
                icon = Icons.Rounded.QrCodeScanner,
                iconGradient = listOf(Color(0xFF0284C7), Color(0xFF0D9488)),
                cardTint = tileTint(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.52f), Color(0xFF0284C7)),
                onClick = onOpenQrScanner,
                modifier = Modifier.weight(1f).testTag("bento_qr_scanner")
            )
        }
    }
}

@Composable
private fun BentoActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconGradient: List<Color>,
    cardTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalAviBreedColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardTint),
        border = BorderStroke(0.75.dp, ext.divider),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(iconGradient)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Icon(
                    Icons.Rounded.ArrowOutward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun InsightsRingsCard(data: AviaryWorkspaceData, onOpenBreeding: () -> Unit, onOpenFinance: () -> Unit) {
    val s = LocalAppStrings.current
    val ext = LocalAviBreedColors.current
    val m = data.metrics
    val cur = data.currencyCode
    val hatchPct = (m.hatchabilityRatePct.toFloat() / 100f).coerceIn(0f, 1f)
    val survPct = (m.chickSurvivalRatePct.toFloat() / 100f).coerceIn(0f, 1f)
    val netPositive = m.netProfit >= 0.0
    val netRatio = if (m.totalRevenue + m.totalExpenses > 0) {
        (kotlin.math.abs(m.netProfit) / (m.totalRevenue + m.totalExpenses)).toFloat().coerceIn(0.12f, 1f)
    } else 0f

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, ext.divider),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            InsightRingRow(
                progress = hatchPct,
                ringColor = MaterialTheme.colorScheme.primary,
                centerIcon = Icons.Rounded.Egg,
                label = "${s.hatchRate} · ${s.lifetime}",
                primaryValue = "${"%.0f".format(m.hatchabilityRatePct)}%",
                subtitle = "${m.activeEggs} active · ${m.hatchedEggs}/${m.totalEggs} hatched",
                barValues = m.monthlySeries.map { it.eggsHatched.toFloat() },
                barColor = MaterialTheme.colorScheme.primary,
                onClick = onOpenBreeding
            )
            Box(Modifier.fillMaxWidth().height(1.dp).background(ext.divider))
            InsightRingRow(
                progress = netRatio,
                ringColor = if (netPositive) ext.success else MaterialTheme.colorScheme.secondary,
                centerIcon = Icons.Rounded.PieChart,
                label = "${s.finance} · ${s.lifetime}",
                primaryValue = (if (m.netProfit < 0) "-" else "") + BreedingAnalytics.formatCurrency(kotlin.math.abs(m.netProfit), cur),
                subtitle = "${BreedingAnalytics.formatCurrency(m.totalRevenue, cur)} / ${BreedingAnalytics.formatCurrency(m.totalExpenses, cur)}",
                barValues = m.monthlySeries.map { kotlin.math.abs(it.income - it.expenses).toFloat() },
                barColor = if (netPositive) ext.success else MaterialTheme.colorScheme.secondary,
                onClick = onOpenFinance
            )
            Box(Modifier.fillMaxWidth().height(1.dp).background(ext.divider))
            InsightRingRow(
                progress = survPct,
                ringColor = MaterialTheme.colorScheme.secondary,
                centerIcon = AviBirdVector,
                label = "${s.chicks} · ${s.lifetime}",
                primaryValue = "${"%.0f".format(m.chickSurvivalRatePct)}%",
                subtitle = "${m.totalChicks} ${s.chicks} · ${data.chicks.count { it.status != "Deceased" }}",
                barValues = m.monthlySeries.map { it.chicksHatched.toFloat() },
                barColor = MaterialTheme.colorScheme.secondary,
                onClick = onOpenBreeding
            )
        }
    }
}

@Composable
private fun InsightRingRow(
    progress: Float,
    ringColor: Color,
    centerIcon: ImageVector,
    label: String,
    primaryValue: String,
    subtitle: String,
    barValues: List<Float>,
    barColor: Color,
    onClick: () -> Unit,
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "insight_ring_progress"
    )
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(62.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(62.dp)) {
                drawArc(trackColor, 0f, 360f, false, style = Stroke(width = 12f))
                if (animatedProgress > 0f) {
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        style = Stroke(width = 12f, cap = StrokeCap.Round)
                    )
                }
            }
            Icon(centerIcon, contentDescription = null, tint = ringColor, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(primaryValue, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column(horizontalAlignment = Alignment.End) {
            val maxBar = (barValues.maxOrNull() ?: 1f).coerceAtLeast(1f)
            Canvas(modifier = Modifier.width(64.dp).height(34.dp)) {
                val count = barValues.size.coerceAtLeast(1)
                val slot = size.width / count
                val bw = (slot * 0.55f).coerceAtLeast(4f)
                drawLine(trackColor, Offset(0f, size.height - 2f), Offset(size.width, size.height - 2f), 2f)
                barValues.forEachIndexed { idx, v ->
                    if (v > 0f) {
                        val h = (v / maxBar) * (size.height - 6f)
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(idx * slot + (slot - bw) / 2f, size.height - 2f - h),
                            size = Size(bw, h.coerceAtLeast(4f)),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
            Text("Last 6 months", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun AviaryStatisticsCard(
    data: AviaryWorkspaceData,
    onOpenBirds: () -> Unit,
    onOpenBreeding: () -> Unit,
    onOpenPairs: () -> Unit = onOpenBreeding,
    onOpenClutches: () -> Unit = onOpenBreeding,
) {
    val s = LocalAppStrings.current
    val ext = LocalAviBreedColors.current
    val m = data.metrics
    val healthScore = m.aviaryHealthScore
    val (healthBg, healthFg, healthRingColors) = when {
        healthScore >= 85 -> Triple(ext.successContainer, ext.success, listOf(ext.accent, EmeraldSuccess, MaterialTheme.colorScheme.primary, ext.accent))
        healthScore >= 60 -> Triple(ext.warningContainer, AmberGold, listOf(AmberGold, MaterialTheme.colorScheme.secondary, AmberGold))
        else -> Triple(ext.alertContainer, ext.alert, listOf(ext.alert, Color(0xFFF97316), ext.alert))
    }
    val isDark = isDarkTheme()

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, ext.divider),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(76.dp), contentAlignment = Alignment.Center) {
                    val track = ext.secondarySurface
                    val animatedHealth by animateFloatAsState(
                        targetValue = (healthScore / 100f).coerceIn(0f, 1f),
                        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
                        label = "health_score_ring"
                    )
                    Canvas(Modifier.size(76.dp)) {
                        drawArc(track, 0f, 360f, false, style = Stroke(width = 14f))
                        drawArc(
                            brush = Brush.sweepGradient(healthRingColors),
                            startAngle = -90f,
                            sweepAngle = 360f * animatedHealth,
                            useCenter = false,
                            style = Stroke(width = 14f, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = healthScore.toString(),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        s.aviaryHealth,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        s.aviaryHealthSub,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        color = healthBg,
                        shape = RoundedCornerShape(50)
                    ) {
                        val badgeDetail = when {
                            m.birdsRequiringAttention > 0 -> "${m.birdsRequiringAttention} need care"
                            m.overcrowdedCages.isNotEmpty() -> "${m.overcrowdedCages.size} cage alert"
                            m.weeklyActivityCount > 0 -> "+${m.weeklyActivityCount} this week"
                            else -> "${"%.0f".format(m.fertilityRatePct)}% fertility"
                        }
                        Text(
                            text = "${m.aviaryHealthStatus} • $badgeDetail",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = healthFg,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ext.secondarySurface),
                    border = BorderStroke(0.75.dp, ext.divider),
                    modifier = Modifier.weight(1f).clickable(onClick = onOpenBirds).testTag("stats_birds_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(AviBirdVector, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
                            }
                            Icon(Icons.Rounded.ArrowOutward, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = m.totalBirds.toString(),
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(s.birds, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val totalSex = (m.maleCount + m.femaleCount).coerceAtLeast(1)
                        val maleFrac = (m.maleCount.toFloat() / totalSex).coerceIn(0f, 1f)
                        Row(modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)).background(PinkFemaleRose)) {
                            Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(maleFrac).background(SkyMaleBlue))
                        }
                        Text(
                            text = "${m.maleCount} ${s.male} · ${m.femaleCount} ${s.female}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) ext.secondarySurface else ext.successContainer.copy(alpha = 0.72f)
                    ),
                    border = BorderStroke(0.75.dp, ext.divider),
                    modifier = Modifier.weight(1f).clickable(onClick = onOpenPairs).testTag("stats_active_pairs_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(ext.accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
                            }
                            Icon(Icons.Rounded.ArrowOutward, contentDescription = null, tint = ext.accent, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = m.activePairs.toString(),
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(s.activePairs, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val pairFrac = if (m.totalPairs > 0) (m.activePairs.toFloat() / m.totalPairs).coerceIn(0f, 1f) else 0f
                        Box(modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)).background(ext.divider)) {
                            Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(pairFrac).background(Brush.horizontalGradient(listOf(ext.accent, MaterialTheme.colorScheme.primary))))
                        }
                        Text(
                            text = "${m.activePairs} ${s.breedingNow}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = if (isDark) 0.55f else 0.45f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(0.75.dp, ext.divider),
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenClutches).testTag("stats_pipeline_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        PipelineStageDot(MaterialTheme.colorScheme.secondary, data.clutches.size.toString(), s.clutches)
                        Text("›", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                        PipelineStageDot(SkyMaleBlue, m.totalEggs.toString(), s.eggs)
                        Text("›", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                        PipelineStageDot(MaterialTheme.colorScheme.primary, m.activeEggs.toString(), "Active eggs")
                        Text("›", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                        PipelineStageDot(ext.success, m.totalChicks.toString(), s.chicks)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(s.hatchRate, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${"%.0f".format(m.hatchabilityRatePct)}%", fontSize = 20.sp, color = ext.success, fontWeight = FontWeight.ExtraBold)
                    }
                    val animatedHatchFraction by animateFloatAsState(
                        targetValue = (m.hatchabilityRatePct.toFloat() / 100f).coerceIn(0f, 1f),
                        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
                        label = "hatch_rate_bar"
                    )
                    Box(modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)).background(ext.divider)) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedHatchFraction)
                                .background(Brush.horizontalGradient(listOf(ext.accent, Color(0xFF35B99A))))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PipelineStageDot(dotColor: Color, count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dotColor))
        Spacer(Modifier.height(4.dp))
        Text(
            text = count,
            fontSize = 24.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun EggPipelineCard(data: AviaryWorkspaceData) {
    val ext = LocalAviBreedColors.current
    val m = data.metrics
    val total = m.totalEggs.coerceAtLeast(1)
    val inIncub = m.incubatingEggs
    val fert = m.activeFertileEggs
    val hat = m.hatchedEggs
    val infertile = m.infertileEggs
    val deadInShell = m.deadInShellEggs
    val broken = m.brokenEggs
    val segs = listOf(
        Triple("Incubating", inIncub, MaterialTheme.colorScheme.primary),
        Triple("Fertile", fert, SkyMaleBlue),
        Triple("Hatched", hat, ext.success),
        Triple("Infertile", infertile, SlateNeutral),
        Triple("Dead in shell", deadInShell, AmberGold),
        Triple("Broken / Failed", broken, ext.alert)
    )
    val isDark = isDarkTheme()

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ext.secondarySurface),
        border = BorderStroke(0.75.dp, ext.divider),
        modifier = Modifier.fillMaxWidth().testTag("egg_pipeline_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Box(modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.surface)) {
                    Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                        segs.forEach { (_, cnt, color) ->
                            if (cnt > 0) {
                                Box(modifier = Modifier.weight(cnt.toFloat() / total).fillMaxHeight().background(color))
                            }
                        }
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                segs.chunked(2).forEach { pairRow ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pairRow.forEach { (label, cnt, color) ->
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.72f else 0.94f))
                                    .border(0.75.dp, ext.divider, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Box(Modifier.size(9.dp).clip(CircleShape).background(color))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    cnt.toString(),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        if (pairRow.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(ext.divider))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Last 6 months", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${m.totalEggs} laid · ${m.hatchedEggs} hatched (${"%.0f".format(m.hatchabilityRatePct)}%)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            val maxEggs = m.monthlySeries.maxOfOrNull { maxOf(it.eggsLaid, it.eggsHatched) }?.coerceAtLeast(1) ?: 1
            Row(modifier = Modifier.fillMaxWidth().height(64.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                m.monthlySeries.forEach { pt ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Box(modifier = Modifier.width(22.dp).height(44.dp), contentAlignment = Alignment.BottomCenter) {
                            if (pt.eggsLaid > 0) {
                                val hLaid = ((pt.eggsLaid.toFloat() / maxEggs) * 44f).coerceAtLeast(8f)
                                Box(
                                    modifier = Modifier
                                        .width(22.dp)
                                        .height(hLaid.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                                )
                            }
                            if (pt.eggsHatched > 0) {
                                val hHat = ((pt.eggsHatched.toFloat() / maxEggs) * 44f).coerceAtLeast(6f)
                                Box(
                                    modifier = Modifier
                                        .width(22.dp)
                                        .height(hHat.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(ext.accent)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(pt.label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun TopPairsAndFlockMixCards(data: AviaryWorkspaceData, onOpenBreeding: () -> Unit, onOpenBirds: () -> Unit) {
    val s = LocalAppStrings.current
    val ext = LocalAviBreedColors.current
    val m = data.metrics
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (m.pairRankings.isNotEmpty()) {
            AccentSectionHeader(s.topPairs, s.allPairs, onOpenBreeding)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                m.pairRankings.take(3).forEach { rank ->
                    val malePhoto = data.birds.firstOrNull { it.id == rank.pair.maleBirdId }?.photoPaths?.firstOrNull().orEmpty()
                    val femalePhoto = data.birds.firstOrNull { it.id == rank.pair.femaleBirdId }?.photoPaths?.firstOrNull().orEmpty()
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(0.75.dp, ext.divider),
                        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenBreeding)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(ext.warningContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Box(modifier = Modifier.width(54.dp).height(34.dp), contentAlignment = Alignment.CenterStart) {
                                PhotoThumbnail(
                                    path = malePhoto.ifBlank { rank.pair.photoPath },
                                    contentDescription = rank.pair.maleLabel,
                                    size = 32.dp,
                                    circle = true,
                                    speciesName = rank.pair.speciesName,
                                    borderColor = SkyMaleBlue
                                )
                                PhotoThumbnail(
                                    path = femalePhoto.ifBlank { rank.pair.photoPath },
                                    contentDescription = rank.pair.femaleLabel,
                                    size = 32.dp,
                                    circle = true,
                                    speciesName = rank.pair.speciesName,
                                    borderColor = PinkFemaleRose,
                                    modifier = Modifier.offset(x = 20.dp)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                val title = if (rank.pair.maleLabel.isNotBlank() && rank.pair.femaleLabel.isNotBlank()) {
                                    "${rank.pair.maleLabel} × ${rank.pair.femaleLabel}"
                                } else "${rank.pair.pairCode} (${rank.pair.speciesName})"
                                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${rank.totalEggs} eggs · ${rank.hatchedEggs} hatched · ${rank.survivingChicks} chicks",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        if (m.totalBirds > 0) {
            AccentSectionHeader(s.flockMix, s.allBirds, onOpenBirds)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.75.dp, ext.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${s.male} ${m.maleCount}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = SkyMaleBlue)
                        Text("${s.female} ${m.femaleCount}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = PinkFemaleRose)
                    }
                    val totalSex = (m.maleCount + m.femaleCount).coerceAtLeast(1)
                    val maleFrac = (m.maleCount.toFloat() / totalSex).coerceIn(0f, 1f)
                    Row(modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)).background(PinkFemaleRose)) {
                        Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(maleFrac).background(SkyMaleBlue))
                    }
                    m.speciesPopulation.entries.sortedByDescending { it.value }.take(4).forEach { (sp, cnt) ->
                        val pct = ((cnt.toFloat() / m.totalBirds.coerceAtLeast(1)) * 100f)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(sp, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text("$cnt (${pct.toInt()}%)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
                            }
                            Box(modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)).background(ext.secondarySurface)) {
                                Box(modifier = Modifier.fillMaxHeight().fillMaxWidth((pct / 100f).coerceIn(0f, 1f)).background(MaterialTheme.colorScheme.primary))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TodayTasksPreviewCard(
    data: AviaryWorkspaceData,
    onOpenCalendar: () -> Unit,
) {
    val s = LocalAppStrings.current
    val ext = LocalAviBreedColors.current
    val today = BreedingAnalytics.todayIso()
    val todayManual = data.tasks.filter { !it.completed && it.dueDate <= today }
        .sortedBy { it.dueDate }
        .map { Triple(it.title, it.notes.ifBlank { "${it.category} · ${it.priority}" }, it.dueDate) }
    val todayAuto = data.metrics.autoMilestones.filter { it.dueDate <= today }
        .map { Triple(it.title, it.subtitle, it.dueDate) }
    val todayItems = (todayManual + todayAuto).take(3)
    val openCount = data.tasks.count { !it.completed } + data.metrics.autoMilestones.size

    AccentSectionHeader(s.todaysTasks, "$openCount ${s.openTasks}", onOpenCalendar)
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, ext.divider),
        modifier = Modifier.fillMaxWidth()
    ) {
        if (todayItems.isEmpty()) {
            Text(
                s.allCaughtUp,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                todayItems.forEachIndexed { idx, (title, subtitle, due) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenCalendar)
                            .padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(6.dp).clip(CircleShape).background(if (due < today) ext.alert else MaterialTheme.colorScheme.primary))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (due < today) "Overdue" else "Today",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (due < today) ext.alert else MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(subtitle, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (idx < todayItems.lastIndex) {
                        Box(Modifier.fillMaxWidth().height(1.dp).background(ext.divider))
                    }
                }
            }
        }
    }
}

@Composable
fun ThisWeekPreviewCard(
    data: AviaryWorkspaceData,
    onOpenCalendar: () -> Unit,
) {
    val today = BreedingAnalytics.todayIso()
    val upcomingManual = data.tasks.filter { !it.completed && it.dueDate > today }
        .map { it.title to it.dueDate }
    val upcomingAuto = data.metrics.autoMilestones.filter { it.dueDate > today }
        .map { it.title to it.dueDate }
    val weekItems = (upcomingManual + upcomingAuto)
        .filter { (_, due) ->
            val diff = BreedingAnalytics.daysBetween(today, due) ?: 99L
            diff in 1L..7L
        }
        .sortedBy { it.second }
        .take(3)
    if (weekItems.isEmpty()) return

    val s = LocalAppStrings.current
    val ext = LocalAviBreedColors.current
    AccentSectionHeader(s.thisWeek, s.calendar, onOpenCalendar)
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, ext.divider),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            weekItems.forEachIndexed { idx, (title, due) ->
                val diffDays = BreedingAnalytics.daysBetween(today, due) ?: 1L
                val whenText = if (diffDays == 1L) "Tomorrow" else "In $diffDays days"
                val dotColor = if (diffDays <= 1L) ext.accent else MaterialTheme.colorScheme.onSurfaceVariant
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenCalendar)
                        .padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ext.successContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Eco,
                            contentDescription = null,
                            tint = ext.success,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(dotColor))
                            Spacer(Modifier.width(5.dp))
                            Text(whenText, style = MaterialTheme.typography.bodySmall, color = dotColor)
                        }
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (idx < weekItems.lastIndex) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(ext.divider))
                }
            }
        }
    }
}
