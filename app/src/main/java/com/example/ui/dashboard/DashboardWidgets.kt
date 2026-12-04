package com.example.ui.dashboard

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
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Star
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
import com.example.ui.components.PhotoThumbnail
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CanopyGreen
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ForestAccent
import com.example.ui.theme.HeroIndigoStart
import com.example.ui.theme.HeroPlumEnd
import com.example.ui.theme.HeroVioletMid
import com.example.ui.theme.LocalResolvedVisualTheme
import com.example.ui.theme.MossGreen
import com.example.ui.theme.PinkFemaleRose
import com.example.ui.theme.ResolvedVisualTheme
import com.example.ui.theme.SkyMaleBlue
import com.example.ui.theme.SlateNeutral
import com.example.ui.theme.SunsetHeroEnd
import com.example.ui.theme.SunsetHeroMid
import com.example.ui.theme.SunsetHeroStart
import com.example.ui.theme.TerracottaAlert
import com.example.ui.theme.TileBlueEnd
import com.example.ui.theme.TileBlueStart
import com.example.ui.theme.TileEmeraldEnd
import com.example.ui.theme.TileEmeraldStart
import com.example.ui.theme.TileOrangeEnd
import com.example.ui.theme.TileOrangeStart
import com.example.ui.theme.TilePlumEnd
import com.example.ui.theme.TilePlumStart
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
                            .border(2.5.dp, AmberGold, CircleShape)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(2.5.dp, AmberGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(AmberGold)
                        .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape),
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
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = displayName.ifBlank { "Aviary Keeper" },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { showThemeMenu = true }
                        .testTag("theme_mode_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = themeIcon,
                            contentDescription = "Theme: $themeMode",
                            tint = MaterialTheme.colorScheme.primary,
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
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(onClick = onOpenCalendarAlerts)
                        .testTag("header_alerts_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Notifications, contentDescription = "Notifications & AI Checklist", modifier = Modifier.size(20.dp))
                    }
                }
                if (unreadAlertsCount > 0) {
                    Surface(
                        color = ForestAccent,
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
    val resolved = LocalResolvedVisualTheme.current
    val gradient = if (resolved == ResolvedVisualTheme.SUNSET) {
        Brush.linearGradient(colors = listOf(SunsetHeroStart, SunsetHeroMid, SunsetHeroEnd))
    } else {
        Brush.linearGradient(colors = listOf(HeroIndigoStart, HeroVioletMid, HeroPlumEnd))
    }
    val netText = if (m.netProfit < 0) {
        "-${BreedingAnalytics.formatCurrency(kotlin.math.abs(m.netProfit), cur)}"
    } else {
        BreedingAnalytics.formatCurrency(m.netProfit, cur)
    }

    Card(
        shape = MaterialTheme.shapes.extraLarge,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_finance_card")
    ) {
        Column(
            modifier = Modifier
                .background(gradient)
                .padding(18.dp)
        ) {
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
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = netText,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.ArrowUpward, contentDescription = null, tint = Color(0xFF6EE7B7), modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(2.dp))
                            Text(
                                text = "${BreedingAnalytics.formatCurrency(m.totalRevenue, cur)} in",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.ArrowDownward, contentDescription = null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(2.dp))
                            Text(
                                text = "${BreedingAnalytics.formatCurrency(m.totalExpenses, cur)} out",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .clickable(onClick = onAviaryPillClick)
                            .testTag("switch_aviary_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFDE68A), modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = data.activeAviary?.name?.take(12)?.ifBlank { cur } ?: cur,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    val series = m.monthlySeries.map { (it.income - it.expenses).toFloat() }
                    Canvas(modifier = Modifier.width(86.dp).height(28.dp)) {
                        drawLine(Color.White.copy(alpha = 0.22f), Offset(0f, size.height * 0.5f), Offset(size.width, size.height * 0.5f), 2f)
                        if (series.isNotEmpty()) {
                            val minV = series.minOrNull() ?: 0f
                            val maxV = series.maxOrNull() ?: 1f
                            val span = (maxV - minV).coerceAtLeast(1f)
                            val path = Path()
                            series.forEachIndexed { idx, v ->
                                val x = if (series.size == 1) size.width else (idx.toFloat() / (series.size - 1)) * size.width
                                val y = size.height - ((v - minV) / span) * (size.height - 6f) - 3f
                                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            drawPath(
                                path,
                                brush = Brush.horizontalGradient(listOf(Color(0xFF93C5FD), Color(0xFF6EE7B7))),
                                style = Stroke(width = 4f, cap = StrokeCap.Round)
                            )
                        }
                    }
                    Text(s.lifetime, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                }
            }

            Spacer(Modifier.height(16.dp))
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.18f)))
            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                HeroStatColumn(m.totalBirds.toString(), s.birds, Modifier.weight(1f), onOpenBirds)
                Box(modifier = Modifier.width(1.dp).height(28.dp).background(Color.White.copy(alpha = 0.2f)))
                HeroStatColumn(m.totalPairs.toString(), s.pairs, Modifier.weight(1f), onOpenBreeding)
                Box(modifier = Modifier.width(1.dp).height(28.dp).background(Color.White.copy(alpha = 0.2f)))
                HeroStatColumn(m.availableForSale.toString(), s.forSale, Modifier.weight(1f), onOpenSales)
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
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
        Text(label, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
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
                    .height(4.5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)))
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = title,
                fontSize = 24.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        if (!actionText.isNullOrBlank() && onAction != null) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onAction).padding(horizontal = 6.dp, vertical = 4.dp)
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
    val isDark = LocalResolvedVisualTheme.current != ResolvedVisualTheme.WHITE
    val baseSurface = MaterialTheme.colorScheme.surface
    fun tileTint(lightTint: Color, darkAccent: Color): Color =
        if (isDark) lerp(baseSurface, darkAccent, 0.14f) else lightTint

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BentoActionTile(
                title = s.breeding,
                subtitle = s.breedingSub,
                icon = Icons.Rounded.Favorite,
                iconGradient = listOf(TilePlumStart, TilePlumEnd),
                cardTint = tileTint(Color(0xFFF0FDF9), TilePlumEnd),
                onClick = onOpenBreeding,
                modifier = Modifier.weight(1f).testTag("bento_breeding")
            )
            BentoActionTile(
                title = s.birdsAndPedigree,
                subtitle = s.birdsAndPedigreeSub,
                icon = Icons.Rounded.AccountTree,
                iconGradient = listOf(TileBlueStart, TileBlueEnd),
                cardTint = tileTint(Color(0xFFF1F5FD), TileBlueEnd),
                onClick = onOpenBirds,
                modifier = Modifier.weight(1f).testTag("bento_birds")
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BentoActionTile(
                title = s.salesAndBuyers,
                subtitle = s.salesAndBuyersSub,
                icon = Icons.Rounded.Sell,
                iconGradient = listOf(TileOrangeStart, TileOrangeEnd),
                cardTint = tileTint(Color(0xFFFFF5F0), TileOrangeEnd),
                onClick = onOpenSales,
                modifier = Modifier.weight(1f).testTag("bento_sales")
            )
            BentoActionTile(
                title = s.finance,
                subtitle = s.financeSub,
                icon = Icons.Rounded.PieChart,
                iconGradient = listOf(TileEmeraldStart, TileEmeraldEnd),
                cardTint = tileTint(Color(0xFFF0FAF5), TileEmeraldEnd),
                onClick = onOpenFinance,
                modifier = Modifier.weight(1f).testTag("bento_finance")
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
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = cardTint),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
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
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun InsightsRingsCard(data: AviaryWorkspaceData, onOpenBreeding: () -> Unit, onOpenFinance: () -> Unit) {
    val s = LocalAppStrings.current
    val m = data.metrics
    val cur = data.currencyCode
    val hatchPct = (m.hatchabilityRatePct.toFloat() / 100f).coerceIn(0f, 1f)
    val survPct = (m.chickSurvivalRatePct.toFloat() / 100f).coerceIn(0f, 1f)
    val netPositive = m.netProfit >= 0.0
    val netRatio = if (m.totalRevenue + m.totalExpenses > 0) {
        (kotlin.math.abs(m.netProfit) / (m.totalRevenue + m.totalExpenses)).toFloat().coerceIn(0.12f, 1f)
    } else 0f

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            InsightRingRow(
                progress = hatchPct,
                ringColor = MaterialTheme.colorScheme.primary,
                centerIcon = Icons.Rounded.Egg,
                label = "${s.hatchRate} · ${s.lifetime}",
                primaryValue = "${"%.0f".format(m.hatchabilityRatePct)}%",
                subtitle = "${m.totalEggs} · ${m.hatchedEggs}",
                barValues = m.monthlySeries.map { it.eggsHatched.toFloat() },
                barColor = MaterialTheme.colorScheme.primary,
                onClick = onOpenBreeding
            )
            Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
            InsightRingRow(
                progress = netRatio,
                ringColor = if (netPositive) EmeraldSuccess else ForestAccent,
                centerIcon = Icons.Rounded.PieChart,
                label = "${s.finance} · ${s.lifetime}",
                primaryValue = (if (m.netProfit < 0) "-" else "") + BreedingAnalytics.formatCurrency(kotlin.math.abs(m.netProfit), cur),
                subtitle = "${BreedingAnalytics.formatCurrency(m.totalRevenue, cur)} / ${BreedingAnalytics.formatCurrency(m.totalExpenses, cur)}",
                barValues = m.monthlySeries.map { kotlin.math.abs(it.income - it.expenses).toFloat() },
                barColor = if (netPositive) EmeraldSuccess else ForestAccent,
                onClick = onOpenFinance
            )
            Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
            InsightRingRow(
                progress = survPct,
                ringColor = MossGreen,
                centerIcon = Icons.Rounded.Pets,
                label = "${s.chicks} · ${s.lifetime}",
                primaryValue = "${"%.0f".format(m.chickSurvivalRatePct)}%",
                subtitle = "${m.totalChicks} ${s.chicks} · ${data.chicks.count { it.status != "Deceased" }}",
                barValues = m.monthlySeries.map { it.chicksHatched.toFloat() },
                barColor = MossGreen,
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
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(62.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(62.dp)) {
                drawArc(trackColor, 0f, 360f, false, style = Stroke(width = 12f))
                if (progress > 0f) {
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(width = 12f, cap = StrokeCap.Round)
                    )
                }
            }
            Icon(centerIcon, contentDescription = null, tint = ringColor, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(primaryValue, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            Text("Last 6 months", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    val m = data.metrics
    val healthScore = if (m.totalBirds == 0) 100 else {
        val healthyRatio = ((m.totalBirds - m.birdsRequiringAttention).coerceAtLeast(0).toFloat() / m.totalBirds.coerceAtLeast(1))
        val hatchBonus = (m.hatchabilityRatePct.toFloat() / 100f)
        ((healthyRatio * 0.65f + hatchBonus * 0.35f) * 100f).toInt().coerceIn(0, 100)
    }
    val isDark = LocalResolvedVisualTheme.current != ResolvedVisualTheme.WHITE

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) MaterialTheme.colorScheme.surface else Color(0xFFFFFFFF)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(76.dp), contentAlignment = Alignment.Center) {
                    val track = if (isDark) Color(0xFF1E322D) else Color(0xFFE6F4F1)
                    Canvas(Modifier.size(76.dp)) {
                        drawArc(track, 0f, 360f, false, style = Stroke(width = 14f))
                        drawArc(
                            brush = Brush.sweepGradient(listOf(HeroIndigoStart, HeroVioletMid, HeroPlumEnd, HeroIndigoStart)),
                            startAngle = -90f,
                            sweepAngle = 360f * (healthScore / 100f),
                            useCenter = false,
                            style = Stroke(width = 14f, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = healthScore.toString(),
                        fontSize = 32.sp,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        s.aviaryHealth,
                        fontSize = 19.sp,
                        lineHeight = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        s.aviaryHealthSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        color = if (isDark) Color(0xFF064E3B) else EmeraldContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        val badgeText = if (m.weeklyActivityCount > 0) {
                            "↑ +${m.weeklyActivityCount} this week"
                        } else {
                            "↑ ${"%.0f".format(m.fertilityRatePct)}% fertility rate"
                        }
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) Color(0xFF6EE7B7) else EmeraldSuccess,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Colored Birds Card (Soft Sky Blue)
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) Color(0xFF11213A) else Color(0xFFEFF6FF)
                    ),
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF1E3A5F) else Color(0xFFBFDBFE)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.weight(1f).clickable(onClick = onOpenBirds).testTag("stats_birds_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(TilePlumStart),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Pets, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
                            }
                            Icon(Icons.Rounded.ArrowOutward, contentDescription = null, tint = SkyMaleBlue, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = m.totalBirds.toString(),
                            fontSize = 38.sp,
                            lineHeight = 40.sp,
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
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Colored Active Pairs Card (Soft Jade Teal)
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) Color(0xFF0D2823) else Color(0xFFECFDF5)
                    ),
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF115E59) else Color(0xFFA7F3D0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.weight(1f).clickable(onClick = onOpenPairs).testTag("stats_active_pairs_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(ForestAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
                            }
                            Icon(Icons.Rounded.ArrowOutward, contentDescription = null, tint = MossGreen, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = m.activePairs.toString(),
                            fontSize = 38.sp,
                            lineHeight = 40.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(s.activePairs, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val pairFrac = if (m.totalPairs > 0) (m.activePairs.toFloat() / m.totalPairs).coerceIn(0f, 1f) else 0f
                        Box(modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.outlineVariant)) {
                            Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(pairFrac).background(Brush.horizontalGradient(listOf(HeroIndigoStart, HeroPlumEnd))))
                        }
                        Text(
                            text = "${m.activePairs} ${s.breedingNow}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Colored Pipeline Summary Card (Soft Ocean Mist)
            Surface(
                color = if (isDark) Color(0xFF11222A) else Color(0xFFF0F9FF),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, if (isDark) Color(0xFF164E63) else Color(0xFFBAE6FD)),
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenClutches).testTag("stats_pipeline_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        PipelineStageDot(Color(0xFF0D9488), data.clutches.size.toString(), s.clutches)
                        Text("›", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                        PipelineStageDot(Color(0xFF0284C7), m.totalEggs.toString(), s.eggs)
                        Text("›", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                        PipelineStageDot(AmberGold, m.incubatingEggs.toString(), s.incubating)
                        Text("›", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                        PipelineStageDot(EmeraldSuccess, m.totalChicks.toString(), s.chicks)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(s.hatchRate, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${"%.0f".format(m.hatchabilityRatePct)}%", fontSize = 20.sp, color = EmeraldSuccess, fontWeight = FontWeight.ExtraBold)
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((m.hatchabilityRatePct.toFloat() / 100f).coerceIn(0f, 1f))
                                .background(Brush.horizontalGradient(listOf(Color(0xFF10B981), Color(0xFF34D399))))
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
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun EggPipelineCard(data: AviaryWorkspaceData) {
    val m = data.metrics
    val total = m.totalEggs.coerceAtLeast(1)
    val inIncub = m.incubatingEggs
    val fert = (m.fertileEggs - m.hatchedEggs).coerceAtLeast(0)
    val hat = m.hatchedEggs
    val infertile = m.infertileEggs
    val failed = m.failedEggs
    val segs = listOf(
        Triple("Incubating", inIncub, AmberGold),
        Triple("Fertile", fert, Color(0xFF2563EB)),
        Triple("Hatched", hat, EmeraldSuccess),
        Triple("Infertile", infertile, SlateNeutral),
        Triple("Failed / Broken", failed, TerracottaAlert)
    )
    val isDark = LocalResolvedVisualTheme.current != ResolvedVisualTheme.WHITE

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF221C14) else Color(0xFFFFFBF2)
        ),
        border = BorderStroke(1.dp, if (isDark) Color(0xFF453620) else Color(0xFFFFECC7)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Box(modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.surfaceVariant)) {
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
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.5f else 0.85f))
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(9.dp).clip(CircleShape).background(color))
                                    Spacer(Modifier.width(8.dp))
                                    Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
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
            Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Last 6 months", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${m.totalEggs} laid · ${m.hatchedEggs} hatched", style = MaterialTheme.typography.labelMedium)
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
                                        .background(Color(0xFF7DD3FC))
                                )
                            }
                            if (pt.eggsHatched > 0) {
                                val hHat = ((pt.eggsHatched.toFloat() / maxEggs) * 44f).coerceAtLeast(6f)
                                Box(
                                    modifier = Modifier
                                        .width(22.dp)
                                        .height(hHat.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(CanopyGreen)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(pt.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun TopPairsAndFlockMixCards(data: AviaryWorkspaceData, onOpenBreeding: () -> Unit, onOpenBirds: () -> Unit) {
    val s = LocalAppStrings.current
    val m = data.metrics
    val isDark = LocalResolvedVisualTheme.current != ResolvedVisualTheme.WHITE
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (m.pairRankings.isNotEmpty()) {
            AccentSectionHeader(s.topPairs, s.allPairs, onOpenBreeding)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                m.pairRankings.take(3).forEach { rank ->
                    val malePhoto = data.birds.firstOrNull { it.id == rank.pair.maleBirdId }?.photoPaths?.firstOrNull().orEmpty()
                    val femalePhoto = data.birds.firstOrNull { it.id == rank.pair.femaleBirdId }?.photoPaths?.firstOrNull().orEmpty()
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenBreeding)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isDark) Color(0xFF451A03) else Color(0xFFFEF3C7)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = AmberGold, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Box(modifier = Modifier.width(54.dp).height(34.dp), contentAlignment = Alignment.CenterStart) {
                                PhotoThumbnail(
                                    path = malePhoto.ifBlank { rank.pair.photoPath },
                                    contentDescription = rank.pair.maleLabel,
                                    size = 32.dp,
                                    circle = true,
                                    borderColor = SkyMaleBlue
                                )
                                PhotoThumbnail(
                                    path = femalePhoto.ifBlank { rank.pair.photoPath },
                                    contentDescription = rank.pair.femaleLabel,
                                    size = 32.dp,
                                    circle = true,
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
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${s.male} ${m.maleCount}", style = MaterialTheme.typography.labelLarge, color = SkyMaleBlue)
                        Text("${s.female} ${m.femaleCount}", style = MaterialTheme.typography.labelLarge, color = PinkFemaleRose)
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
                                Text(sp, style = MaterialTheme.typography.bodySmall)
                                Text("$cnt (${pct.toInt()}%)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                            Box(modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.surfaceVariant)) {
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
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        if (todayItems.isEmpty()) {
            Text(
                s.allCaughtUp,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                todayItems.forEachIndexed { idx, (title, subtitle, due) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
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
                                Box(Modifier.size(6.dp).clip(CircleShape).background(if (due < today) TerracottaAlert else AmberGold))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (due < today) "Overdue" else "Today",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (due < today) TerracottaAlert else AmberGold,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (idx < todayItems.lastIndex) {
                        Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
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
    val isDark = LocalResolvedVisualTheme.current != ResolvedVisualTheme.WHITE
    AccentSectionHeader(s.thisWeek, s.calendar, onOpenCalendar)
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            weekItems.forEachIndexed { idx, (title, due) ->
                val diffDays = BreedingAnalytics.daysBetween(today, due) ?: 1L
                val whenText = if (diffDays == 1L) "Tomorrow" else "In $diffDays days"
                val dotColor = if (diffDays <= 1L) ForestAccent else MaterialTheme.colorScheme.onSurfaceVariant
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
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
                            .background(if (isDark) Color(0xFF064E3B) else EmeraldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Eco,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFF6EE7B7) else EmeraldSuccess,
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
                    Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
                }
            }
        }
    }
}
