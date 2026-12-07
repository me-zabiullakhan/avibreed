package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.ui.theme.LightAccent
import com.example.ui.theme.LightPrimary
import com.example.ui.theme.LightSecondary
import com.example.ui.theme.LocalAviBreedColors
import com.example.ui.theme.SkyMaleBlue
import com.example.ui.theme.SlateNeutral
import com.example.ui.theme.SunsetPrimary
import com.example.ui.theme.TerracottaAlert
import kotlin.math.atan2
import kotlin.math.hypot

data class ChartSlice(
    val label: String,
    val value: Float,
    val color: Color,
    val detail: String = "",
)

val ChartPalette = listOf(
    LightPrimary,
    LightAccent,
    LightSecondary,
    SunsetPrimary,
    SkyMaleBlue,
    Color(0xFFA77AD4),
    Color(0xFFF59E0B),
    SlateNeutral,
)

@Composable
fun InteractiveBarChartCard(
    title: String,
    subtitle: String,
    items: List<ChartSlice>,
    valueFormatter: (Float) -> String = { it.toInt().toString() },
    modifier: Modifier = Modifier,
) {
    var selectedIndex by remember(items) { mutableIntStateOf(if (items.isNotEmpty()) 0 else -1) }
    val gridColor = LocalAviBreedColors.current.divider

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, gridColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            if (items.isEmpty() || items.all { it.value <= 0f }) {
                Text(
                    "No recorded data for this chart yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                val maxVal = items.maxOf { it.value }.coerceAtLeast(1f)
                val selected = items.getOrNull(selectedIndex)
                if (selected != null) {
                    StatusPill(
                        text = "${selected.label}: ${valueFormatter(selected.value)}${if (selected.detail.isNotBlank()) " • ${selected.detail}" else ""}",
                        tone = PillTone.PRIMARY
                    )
                    Spacer(Modifier.height(10.dp))
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .pointerInput(items) {
                            detectTapGestures { offset ->
                                val barSlot = size.width.toFloat() / items.size.coerceAtLeast(1)
                                val idx = (offset.x / barSlot).toInt().coerceIn(0, items.lastIndex)
                                selectedIndex = idx
                            }
                        }
                ) {
                    val slotW = size.width / items.size.coerceAtLeast(1)
                    val barW = (slotW * 0.56f).coerceAtLeast(8f)
                    val bottomY = size.height - 6f
                    val chartH = size.height - 16f
                    drawLine(gridColor, Offset(0f, bottomY), Offset(size.width, bottomY), strokeWidth = 2f)
                    drawLine(gridColor.copy(alpha = 0.5f), Offset(0f, bottomY - chartH * 0.5f), Offset(size.width, bottomY - chartH * 0.5f), strokeWidth = 1f)
                    items.forEachIndexed { idx, slice ->
                        val h = (slice.value / maxVal) * chartH
                        val x = idx * slotW + (slotW - barW) / 2f
                        val isSel = idx == selectedIndex
                        drawRoundRect(
                            color = if (isSel) slice.color else slice.color.copy(alpha = 0.65f),
                            topLeft = Offset(x, bottomY - h),
                            size = Size(barW, h.coerceAtLeast(4f)),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    items.forEach { slice ->
                        Text(
                            text = slice.label.take(7),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveDonutChartCard(
    title: String,
    subtitle: String,
    slices: List<ChartSlice>,
    modifier: Modifier = Modifier,
) {
    val nonZero = remember(slices) { slices.filter { it.value > 0f } }
    var selectedIdx by remember(nonZero) { mutableIntStateOf(if (nonZero.isNotEmpty()) 0 else -1) }
    val bgHole = MaterialTheme.colorScheme.surface
    val outline = LocalAviBreedColors.current.divider

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bgHole),
        border = BorderStroke(0.75.dp, outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            if (nonZero.isEmpty()) {
                Text(
                    "No records available yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 18.dp)
                )
            } else {
                val total = nonZero.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(1f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(126.dp)) {
                        val strokeWidths = nonZero.indices.map { i ->
                            androidx.compose.runtime.key(i) {
                                animateFloatAsState(
                                    targetValue = if (i == selectedIdx) 28f else 22f,
                                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                                    label = "donut_stroke_$i"
                                ).value
                            }
                        }
                        Canvas(
                            modifier = Modifier
                                .size(126.dp)
                                .pointerInput(nonZero) {
                                    detectTapGestures { pos ->
                                        val cx = size.width / 2f
                                        val cy = size.height / 2f
                                        val dx = pos.x - cx
                                        val dy = pos.y - cy
                                        if (hypot(dx, dy) > 12f) {
                                            var deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                            deg = (deg + 90f + 360f) % 360f
                                            var acc = 0f
                                            nonZero.forEachIndexed { i, s ->
                                                val sweep = (s.value / total) * 360f
                                                if (deg >= acc && deg <= acc + sweep) selectedIdx = i
                                                acc += sweep
                                            }
                                        }
                                    }
                                }
                        ) {
                            var start = -90f
                            nonZero.forEachIndexed { i, slice ->
                                val sweep = (slice.value / total) * 360f
                                val strokeW = strokeWidths.getOrElse(i) { 22f }
                                drawArc(
                                    color = slice.color,
                                    startAngle = start,
                                    sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                                    useCenter = false,
                                    style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                                )
                                start += sweep
                            }
                        }
                        val sel = nonZero.getOrNull(selectedIdx)
                        if (sel != null) {
                            AnimatedContent(
                                targetState = sel,
                                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                                label = "donut_center_stat"
                            ) { currentSel ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    val pct = ((currentSel.value / total) * 100f).toInt()
                                    Text("$pct%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(currentSel.label.take(9), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    FlowRow(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        nonZero.forEachIndexed { idx, s ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(s.color)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "${s.label}: ${s.value.toInt()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (idx == selectedIdx) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InteractiveDualBarChartCard(
    title: String,
    subtitle: String,
    labels: List<String>,
    seriesAName: String,
    seriesA: List<Float>,
    seriesAColor: Color = LocalAviBreedColors.current.accent,
    seriesBName: String,
    seriesB: List<Float>,
    seriesBColor: Color = TerracottaAlert,
    valueFormatter: (Float) -> String = { "%.0f".format(it) },
    modifier: Modifier = Modifier,
) {
    var selectedIdx by remember(labels) { mutableIntStateOf(if (labels.isNotEmpty()) labels.lastIndex else -1) }
    val gridColor = LocalAviBreedColors.current.divider

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, gridColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(seriesAColor))
                    Spacer(Modifier.width(5.dp))
                    Text(seriesAName, style = MaterialTheme.typography.labelSmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(seriesBColor))
                    Spacer(Modifier.width(5.dp))
                    Text(seriesBName, style = MaterialTheme.typography.labelSmall)
                }
            }
            if (selectedIdx in labels.indices) {
                Spacer(Modifier.height(6.dp))
                StatusPill(
                    text = "${labels[selectedIdx]} • $seriesAName: ${valueFormatter(seriesA.getOrElse(selectedIdx) { 0f })} | $seriesBName: ${valueFormatter(seriesB.getOrElse(selectedIdx) { 0f })}",
                    tone = PillTone.PRIMARY
                )
            }
            Spacer(Modifier.height(10.dp))
            val maxVal = maxOf(seriesA.maxOrNull() ?: 0f, seriesB.maxOrNull() ?: 0f).coerceAtLeast(1f)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
                    .pointerInput(labels) {
                        detectTapGestures { offset ->
                            val slot = size.width.toFloat() / labels.size.coerceAtLeast(1)
                            selectedIdx = (offset.x / slot).toInt().coerceIn(0, labels.lastIndex.coerceAtLeast(0))
                        }
                    }
            ) {
                val count = labels.size.coerceAtLeast(1)
                val slotW = size.width / count
                val barW = (slotW * 0.28f).coerceAtLeast(6f)
                val bottomY = size.height - 6f
                val chartH = size.height - 14f
                drawLine(gridColor, Offset(0f, bottomY), Offset(size.width, bottomY), strokeWidth = 2f)
                labels.indices.forEach { i ->
                    val a = seriesA.getOrElse(i) { 0f }
                    val b = seriesB.getOrElse(i) { 0f }
                    val hA = (a / maxVal) * chartH
                    val hB = (b / maxVal) * chartH
                    val center = i * slotW + slotW / 2f
                    val alpha = if (i == selectedIdx) 1f else 0.65f
                    drawRoundRect(
                        color = seriesAColor.copy(alpha = alpha),
                        topLeft = Offset(center - barW - 2f, bottomY - hA),
                        size = Size(barW, hA.coerceAtLeast(3f)),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = seriesBColor.copy(alpha = alpha),
                        topLeft = Offset(center + 2f, bottomY - hB),
                        size = Size(barW, hB.coerceAtLeast(3f)),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                labels.forEach { l ->
                    Text(
                        text = l,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun InteractiveGrowthCurveChart(
    title: String,
    points: List<Pair<String, Float>>,
    unitLabel: String = "g",
    modifier: Modifier = Modifier,
) {
    val lineColor = LocalAviBreedColors.current.accent
    val dotColor = MaterialTheme.colorScheme.primary
    val gridColor = LocalAviBreedColors.current.divider

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, gridColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (points.isEmpty()) {
                Text("Log chick weights to plot growth curve.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Spacer(Modifier.height(8.dp))
                val maxW = points.maxOf { it.second }.coerceAtLeast(1f)
                Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                    val pad = 16f
                    val w = size.width - pad * 2
                    val h = size.height - pad * 2
                    drawLine(gridColor, Offset(pad, size.height - pad), Offset(size.width - pad, size.height - pad), 2f)
                    val path = Path()
                    points.forEachIndexed { idx, (_, value) ->
                        val x = if (points.size == 1) pad + w / 2f else pad + (idx.toFloat() / (points.size - 1)) * w
                        val y = (size.height - pad) - (value / maxW) * h
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        drawCircle(dotColor, radius = 6f, center = Offset(x, y))
                    }
                    if (points.size > 1) {
                        drawPath(path, color = lineColor, style = Stroke(width = 4f, cap = StrokeCap.Round))
                    }
                }
                Spacer(Modifier.height(6.dp))
                val latest = points.last()
                Text("Latest: ${latest.second} $unitLabel on ${latest.first}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
