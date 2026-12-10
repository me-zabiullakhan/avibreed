package com.example.ui.breeding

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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BreedingPair
import com.example.data.model.Clutch
import com.example.data.model.Egg
import com.example.domain.BreedingAnalytics
import com.example.ui.components.PhotoThumbnail
import com.example.ui.components.StatusPill
import com.example.ui.components.toneForStatus
import com.example.ui.theme.LocalAviBreedColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 6 Canonical Egg Statuses exactly as requested and shown in user attachments.
 */
enum class EggStatusType(
    val key: String,
    val label: String,
    val eggColor: Color,
    val badgeColor: Color,
    val barColor: Color,
    val description: String,
    val dateFieldLabel: String
) {
    INCUBATION(
        key = "Incubation",
        label = "Incubation",
        eggColor = Color(0xFFFBFBF6),
        badgeColor = Color(0xFF94A3B8),
        barColor = Color(0xFF60A5FA),
        description = "Currently in incubation. Keep temperature and humidity steady.",
        dateFieldLabel = "Select incubation date"
    ),
    FERTILE(
        key = "Fertile",
        label = "Fertile",
        eggColor = Color(0xFFFACC15),
        badgeColor = Color(0xFFEAB308),
        barColor = Color(0xFFFACC15),
        description = "Veins / embryo development detected. Ready to continue incubation.",
        dateFieldLabel = "Select fertile date"
    ),
    INFERTILE(
        key = "Infertile",
        label = "Infertile",
        eggColor = Color(0xFF93C5FD),
        badgeColor = Color(0xFF60A5FA),
        barColor = Color(0xFF93C5FD),
        description = "No development detected. This egg can be removed from the clutch.",
        dateFieldLabel = "Select infertile date"
    ),
    HATCHED(
        key = "Hatched",
        label = "Hatched",
        eggColor = Color(0xFF34D399),
        badgeColor = Color(0xFF10B981),
        barColor = Color(0xFF34D399),
        description = "Chick successfully hatched from this egg.",
        dateFieldLabel = "Select hatched date"
    ),
    BROKEN(
        key = "Broken",
        label = "Broken",
        eggColor = Color(0xFFFB7185),
        badgeColor = Color(0xFFF43F5E),
        barColor = Color(0xFFF43F5E),
        description = "Egg broken or cracked. Removed from clutch.",
        dateFieldLabel = "Select broken date"
    ),
    DEAD_IN_SHELL(
        key = "Dead in shell",
        label = "Dead in shell",
        eggColor = Color(0xFF2DD4BF),
        badgeColor = Color(0xFFE11D48),
        barColor = Color(0xFFE11D48),
        description = "Embryo stopped developing in shell. Record for breeding stats.",
        dateFieldLabel = "Select dead in shell date"
    );

    companion object {
        fun from(raw: String): EggStatusType = when (raw.trim().lowercase()) {
            "fertile" -> FERTILE
            "infertile" -> INFERTILE
            "hatched" -> HATCHED
            "broken" -> BROKEN
            "dead in shell" -> DEAD_IN_SHELL
            else -> INCUBATION
        }
    }
}

/**
 * Distinctive vector-rendered egg graphic with facial expressions and states matching user screenshots.
 */
@Composable
fun EggStatusGraphic(
    status: String,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val statusType = EggStatusType.from(status)
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Egg silhouette path
        val eggPath = Path().apply {
            moveTo(w * 0.5f, 0f)
            cubicTo(w * 0.94f, h * 0.05f, w, h * 0.68f, w * 0.5f, h)
            cubicTo(0f, h * 0.68f, w * 0.06f, h * 0.05f, w * 0.5f, 0f)
            close()
        }

        when (statusType) {
            EggStatusType.INCUBATION -> {
                // Smooth cream egg with soft warm gradient
                drawPath(
                    path = eggPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFFFFF), Color(0xFFFEF3C7))
                    )
                )
                drawPath(path = eggPath, color = Color(0xFFE2E8F0), style = Stroke(width = 1.2.dp.toPx()))
                // Subtle shine highlight
                drawOval(
                    color = Color.White.copy(alpha = 0.6f),
                    topLeft = Offset(w * 0.28f, h * 0.16f),
                    size = Size(w * 0.22f, h * 0.28f)
                )
            }
            EggStatusType.FERTILE -> {
                // Golden glowing fertile egg with happy eyes ^ ^
                drawPath(
                    path = eggPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFEF08A), Color(0xFFFACC15))
                    )
                )
                drawPath(path = eggPath, color = Color(0xFFCA8A04), style = Stroke(width = 1.2.dp.toPx()))
                // Cute happy squint eyes ^ ^
                val eyeColor = Color(0xFF713F12)
                val eyeStroke = Stroke(width = (size.value * 0.05f).dp.toPx())
                val eyePathL = Path().apply {
                    moveTo(w * 0.35f, h * 0.44f)
                    lineTo(w * 0.42f, h * 0.38f)
                    lineTo(w * 0.48f, h * 0.44f)
                }
                val eyePathR = Path().apply {
                    moveTo(w * 0.52f, h * 0.44f)
                    lineTo(w * 0.58f, h * 0.38f)
                    lineTo(w * 0.65f, h * 0.44f)
                }
                drawPath(eyePathL, eyeColor, style = eyeStroke)
                drawPath(eyePathR, eyeColor, style = eyeStroke)
                // Rosy blush dots
                drawCircle(Color(0xFFF97316).copy(alpha = 0.55f), radius = w * 0.07f, center = Offset(w * 0.28f, h * 0.48f))
                drawCircle(Color(0xFFF97316).copy(alpha = 0.55f), radius = w * 0.07f, center = Offset(w * 0.72f, h * 0.48f))
            }
            EggStatusType.INFERTILE -> {
                // Cool blue egg with frustrated squint face > < (as in screenshot)
                drawPath(
                    path = eggPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFDBEAFE), Color(0xFF93C5FD))
                    )
                )
                drawPath(path = eggPath, color = Color(0xFF60A5FA), style = Stroke(width = 1.2.dp.toPx()))
                val faceColor = Color(0xFF1E3A8A)
                val stroke = Stroke(width = (size.value * 0.055f).dp.toPx())
                // Left squint >
                val eyeL = Path().apply {
                    moveTo(w * 0.32f, h * 0.38f)
                    lineTo(w * 0.42f, h * 0.43f)
                    lineTo(w * 0.32f, h * 0.48f)
                }
                // Right squint <
                val eyeR = Path().apply {
                    moveTo(w * 0.68f, h * 0.38f)
                    lineTo(w * 0.58f, h * 0.43f)
                    lineTo(w * 0.68f, h * 0.48f)
                }
                drawPath(eyeL, faceColor, style = stroke)
                drawPath(eyeR, faceColor, style = stroke)
                // Annoyed mouth
                val mouth = Path().apply {
                    moveTo(w * 0.42f, h * 0.55f)
                    quadraticTo(w * 0.5f, h * 0.52f, w * 0.58f, h * 0.55f)
                }
                drawPath(mouth, faceColor, style = stroke)
            }
            EggStatusType.HATCHED -> {
                // Baby chick bursting out of cracked egg shell
                // Chick head
                drawCircle(
                    color = Color(0xFFFACC15),
                    radius = w * 0.32f,
                    center = Offset(w * 0.5f, h * 0.38f)
                )
                // Chick eyes
                drawCircle(Color(0xFF1E293B), radius = w * 0.045f, center = Offset(w * 0.42f, h * 0.35f))
                drawCircle(Color(0xFF1E293B), radius = w * 0.045f, center = Offset(w * 0.58f, h * 0.35f))
                // Orange beak
                val beak = Path().apply {
                    moveTo(w * 0.46f, h * 0.40f)
                    lineTo(w * 0.54f, h * 0.40f)
                    lineTo(w * 0.50f, h * 0.47f)
                    close()
                }
                drawPath(beak, Color(0xFFEA580C))
                // Cracked bottom egg shell
                val bottomShell = Path().apply {
                    moveTo(0f, h * 0.65f)
                    lineTo(w * 0.2f, h * 0.52f)
                    lineTo(w * 0.35f, h * 0.62f)
                    lineTo(w * 0.5f, h * 0.48f)
                    lineTo(w * 0.65f, h * 0.62f)
                    lineTo(w * 0.8f, h * 0.52f)
                    lineTo(w, h * 0.65f)
                    cubicTo(w, h * 0.72f, w * 0.5f, h, w * 0.5f, h)
                    cubicTo(0f, h * 0.72f, 0f, h * 0.65f, 0f, h * 0.65f)
                    close()
                }
                drawPath(bottomShell, Color(0xFFFEF3C7))
                drawPath(bottomShell, Color(0xFFD97706), style = Stroke(width = 1.2.dp.toPx()))
            }
            EggStatusType.BROKEN -> {
                // Coral pink broken shell with prominent jagged fracture
                drawPath(
                    path = eggPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFECDD3), Color(0xFFFB7185))
                    )
                )
                drawPath(path = eggPath, color = Color(0xFFE11D48), style = Stroke(width = 1.2.dp.toPx()))
                // Fracture crack
                val crack = Path().apply {
                    moveTo(w * 0.48f, 0f)
                    lineTo(w * 0.42f, h * 0.28f)
                    lineTo(w * 0.56f, h * 0.45f)
                    lineTo(w * 0.36f, h * 0.62f)
                    lineTo(w * 0.52f, h * 0.85f)
                    lineTo(w * 0.48f, h)
                }
                drawPath(crack, Color(0xFF881337), style = Stroke(width = 1.8.dp.toPx()))
                // Small splinter
                val splinter = Path().apply {
                    moveTo(w * 0.56f, h * 0.45f)
                    lineTo(w * 0.74f, h * 0.38f)
                }
                drawPath(splinter, Color(0xFF881337), style = Stroke(width = 1.5.dp.toPx()))
            }
            EggStatusType.DEAD_IN_SHELL -> {
                // Deep teal / turquoise egg
                drawPath(
                    path = eggPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF5EEAD4), Color(0xFF0D9488))
                    )
                )
                drawPath(path = eggPath, color = Color(0xFF042F2E), style = Stroke(width = 1.2.dp.toPx()))
                // Dim inner shadow
                drawOval(
                    color = Color(0xFF134E4A).copy(alpha = 0.35f),
                    topLeft = Offset(w * 0.2f, h * 0.35f),
                    size = Size(w * 0.6f, h * 0.45f)
                )
            }
        }
    }
}

/**
 * Concentric glowing circular rings as shown in user attachments (Egg Details & Update Egg headers).
 */
@Composable
fun ConcentricRingsAvatar(
    statusColor: Color,
    size: Dp = 96.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val maxR = this.size.width / 2f
            // 3 Concentric rings
            drawCircle(color = statusColor.copy(alpha = 0.12f), radius = maxR, center = center, style = Stroke(width = 1.2.dp.toPx()))
            drawCircle(color = statusColor.copy(alpha = 0.22f), radius = maxR * 0.82f, center = center, style = Stroke(width = 1.2.dp.toPx()))
            drawCircle(color = statusColor.copy(alpha = 0.38f), radius = maxR * 0.64f, center = center, style = Stroke(width = 1.2.dp.toPx()))
        }
        content()
    }
}

/**
 * Multi-segment clutch progress bar where each egg is a distinct segment colored by its status.
 */
@Composable
fun ClutchMultiSegmentBar(
    eggs: List<Egg>,
    modifier: Modifier = Modifier
) {
    if (eggs.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.15f))
        )
        return
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(5.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        eggs.forEach { egg ->
            val statusType = EggStatusType.from(egg.status)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(statusType.barColor)
            )
        }
    }
}

/**
 * Modal BottomSheet for Egg Details (matching Image 2: WhatsApp_Image_2026-12-04_at_7.44.26_PM_4ac36246.jpeg)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EggDetailsBottomSheet(
    egg: Egg,
    clutch: Clutch?,
    pair: BreedingPair?,
    allPairs: List<BreedingPair> = emptyList(),
    onDismiss: () -> Unit,
    onEditEgg: () -> Unit,
    onDeleteEgg: () -> Unit,
    onFosterEgg: ((BreedingPair) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val statusType = EggStatusType.from(egg.status)
    val season = egg.seasonLabel.ifBlank { clutch?.seasonLabel.orEmpty().ifBlank { "2026" } }
    val ext = LocalAviBreedColors.current
    var showFosterPicker by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(ext.divider)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Concentric Glowing Avatar
            ConcentricRingsAvatar(statusColor = statusType.badgeColor, size = 100.dp) {
                EggStatusGraphic(status = egg.status, size = 52.dp)
            }

            // Season & Egg title
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = season,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
                Text(
                    text = egg.eggNumber.ifBlank { "Egg" },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                // Status pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusType.badgeColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, statusType.badgeColor.copy(alpha = 0.35f)),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(statusType.badgeColor)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = statusType.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = statusType.badgeColor
                        )
                    }
                }
            }

            // Status Callout Card with left accent line
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ext.secondarySurface,
                border = BorderStroke(0.75.dp, ext.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(36.dp)
                            .clip(RoundedCornerShape(50))
                            .background(statusType.badgeColor)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = statusType.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 20.sp
                    )
                }
            }

            // Properties list card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ext.secondarySurface,
                border = BorderStroke(0.75.dp, ext.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PropertyRow("Egg", egg.eggNumber.ifBlank { "Egg 1" })
                    HorizontalDivider(color = ext.divider)
                    PropertyRow("Clutch", clutch?.clutchCode ?: "Clutch")
                    HorizontalDivider(color = ext.divider)
                    PropertyRow("Season", season)
                    HorizontalDivider(color = ext.divider)
                    val updatedDisplay = remember(egg.layingDate) {
                        BreedingAnalytics.formatBirthDateDisplay(egg.layingDate)
                    }
                    PropertyRow("Last updated", updatedDisplay)
                }
            }

            // Foster Pair Section
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "FOSTER PAIR",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Only eggs in incubation, fertile, or hatched status can be fostered to another pair.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    lineHeight = 16.sp
                )
                if (onFosterEgg != null && allPairs.size > 1 && statusType in listOf(EggStatusType.INCUBATION, EggStatusType.FERTILE, EggStatusType.HATCHED)) {
                    OutlinedButton(
                        onClick = { showFosterPicker = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text("Foster to another breeding pair")
                    }
                }
            }

            // Status History Card
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "STATUS HISTORY",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ext.secondarySurface,
                    border = BorderStroke(0.75.dp, ext.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Timeline Node 1: Incubation
                        StatusTimelineNode(
                            status = "Incubation",
                            date = BreedingAnalytics.formatBirthDateDisplay(egg.layingDate),
                            isLatest = egg.status.equals("Incubation", ignoreCase = true) || egg.status.equals("Newly Laid", ignoreCase = true),
                            showConnectingLine = !egg.status.equals("Incubation", ignoreCase = true) && !egg.status.equals("Newly Laid", ignoreCase = true)
                        )
                        // If status is different than Incubation, show current status node
                        if (!egg.status.equals("Incubation", ignoreCase = true) && !egg.status.equals("Newly Laid", ignoreCase = true)) {
                            StatusTimelineNode(
                                status = egg.status,
                                date = BreedingAnalytics.formatBirthDateDisplay(egg.candlingDate.ifBlank { egg.actualHatchDate.ifBlank { egg.layingDate } }),
                                isLatest = true,
                                showConnectingLine = false
                            )
                        }
                    }
                }
            }

            // Action Buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Edit Egg button
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable(onClick = onEditEgg)
                        .testTag("egg_details_edit_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Edit egg", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    }
                }

                // Delete Egg button
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ext.alertContainer,
                    border = BorderStroke(1.dp, ext.alert.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable(onClick = onDeleteEgg)
                        .testTag("egg_details_delete_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, tint = ext.alert, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Delete egg", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = ext.alert)
                    }
                }

                // Close button
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().testTag("egg_details_close_btn")
                ) {
                    Text("Close", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

/**
 * Modal BottomSheet for Update/Add Egg (matching Image 3: WhatsApp_Image_2026-12-04_at_7.43.40_PM_49742986.jpeg)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateEggBottomSheet(
    egg: Egg?,
    clutch: Clutch?,
    defaultSeason: String = "2026",
    onDismiss: () -> Unit,
    onSave: (status: String, date: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val ext = LocalAviBreedColors.current
    val season = egg?.seasonLabel?.ifBlank { clutch?.seasonLabel.orEmpty().ifBlank { defaultSeason } } ?: defaultSeason

    var selectedStatus by remember {
        mutableStateOf(egg?.status?.let { EggStatusType.from(it).key } ?: EggStatusType.INCUBATION.key)
    }
    var selectedDate by remember {
        mutableStateOf(egg?.layingDate?.ifBlank { BreedingAnalytics.todayIso() } ?: BreedingAnalytics.todayIso())
    }
    var showDatePicker by remember { mutableStateOf(false) }

    val currentStatusType = EggStatusType.from(selectedStatus)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(ext.divider)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Concentric Glow Avatar with pencil icon
            ConcentricRingsAvatar(statusColor = currentStatusType.badgeColor, size = 94.dp) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(ext.heroGradientColors)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Edit,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Season & Title
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = season,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
                Text(
                    text = if (egg != null) "Update egg" else "Add egg",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Choose the current status and the date that matches this stage.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            // Section Header: EGG STATUS
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "EGG STATUS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )

                // 2 x 3 Grid of Egg Status cards
                val allStatuses = EggStatusType.values()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    allStatuses.toList().chunked(3).forEach { rowList ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowList.forEach { st ->
                                val isSelected = selectedStatus == st.key
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else ext.secondarySurface,
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 0.75.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else ext.divider
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedStatus = st.key }
                                        .testTag("egg_status_${st.key}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        EggStatusGraphic(status = st.key, size = 38.dp)
                                        Text(
                                            text = st.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Date picker button
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ext.secondarySurface,
                border = BorderStroke(0.75.dp, ext.divider),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true }
                    .testTag("egg_status_date_picker")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentStatusType.dateFieldLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = BreedingAnalytics.formatBirthDateDisplay(selectedDate),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Action Buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Gradient Save changes button with -> icon
                Button(
                    onClick = { onSave(selectedStatus, selectedDate) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                            )
                        )
                        .testTag("save_egg_changes_btn")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Save changes",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Cancel button
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().testTag("cancel_egg_changes_btn")
                ) {
                    Text("Cancel", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        selectedDate = fmt.format(Date(millis))
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun PropertyRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun StatusTimelineNode(
    status: String,
    date: String,
    isLatest: Boolean,
    showConnectingLine: Boolean
) {
    val statusType = EggStatusType.from(status)
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        // Icon in circle
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(statusType.badgeColor.copy(alpha = 0.15f))
                .border(1.dp, statusType.badgeColor.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            EggStatusGraphic(status = status, size = 22.dp)
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = statusType.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (isLatest) {
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = "Latest",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun AvibreedEggCard3D(
    egg: Egg,
    useMetric: Boolean,
    canManage: Boolean,
    onTurn: () -> Unit,
    onCandle: () -> Unit,
    onHatch: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalAviBreedColors.current
    val statusType = EggStatusType.from(egg.status)
    val today = remember { BreedingAnalytics.todayIso() }
    val daysRem = remember(egg.expectedHatchDate, today) {
        BreedingAnalytics.daysBetween(today, egg.expectedHatchDate)
    }
    val normStatus = egg.status.trim().lowercase()
    val isTerminal = egg.chickId.isNotBlank() ||
        egg.actualHatchDate.isNotBlank() ||
        normStatus in setOf("infertile", "dead in shell", "dis", "hatched", "broken", "failed to hatch", "removed")

    val cleanEggLabel = remember(egg.eggNumber) {
        val raw = egg.eggNumber.trim()
        val stripped = raw.removePrefix("#").removePrefix("EGG-").ifBlank { raw }
        if (stripped.isBlank()) "Egg" else "Egg #$stripped"
    }
    val conditionSuffix = if (egg.condition.isNotBlank() && !egg.condition.equals("Normal", ignoreCase = true)) {
        " · ${egg.condition}"
    } else ""

    val subtitleText = remember(egg, isTerminal, daysRem) {
        if (isTerminal) {
            if (normStatus == "hatched" || egg.actualHatchDate.isNotBlank()) {
                val hDate = egg.actualHatchDate.ifBlank { egg.expectedHatchDate.ifBlank { egg.layingDate } }
                "Hatched ${BreedingAnalytics.formatBirthDateDisplay(hDate)}"
            } else {
                val recDate = egg.candlingDate.ifBlank { egg.expectedHatchDate.ifBlank { egg.layingDate } }
                "Laid ${BreedingAnalytics.formatBirthDateDisplay(egg.layingDate)} · ${BreedingAnalytics.formatBirthDateDisplay(recDate)}"
            }
        } else {
            val countdown = when {
                daysRem == null -> "Incubating"
                daysRem > 0L -> "Due in ${daysRem}d"
                daysRem == 0L -> "Due today"
                else -> "Overdue ${-daysRem}d"
            }
            "Laid ${BreedingAnalytics.formatBirthDateDisplay(egg.layingDate)} · $countdown"
        }
    }

    val detailParts = remember(egg, isTerminal, useMetric) {
        buildList {
            if (egg.weightGrams > 0.0) add(BreedingAnalytics.formatWeight(egg.weightGrams, useMetric))
            if (!isTerminal && egg.turningLogs.isNotEmpty()) add("${egg.turningLogs.size} turns")
            if (!isTerminal && egg.candlingResult.isNotBlank() && !egg.candlingResult.equals("Pending", ignoreCase = true)) {
                add(egg.candlingResult)
            }
        }
    }

    val photoPath = egg.candlingPhotoPath.ifBlank { egg.photoPath }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("egg_card_3d_${egg.id}")
    ) {
        // Subtle 3D extruded plinth tinted by egg stage
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 5.dp, start = 2.dp, end = 2.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(statusType.badgeColor.copy(alpha = 0.24f))
        )

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, statusType.badgeColor.copy(alpha = 0.34f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 5.dp)
                .clickable(onClick = onEdit)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (photoPath.isNotBlank()) {
                        PhotoThumbnail(photoPath, cleanEggLabel, size = 50.dp)
                    } else {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(statusType.badgeColor.copy(alpha = 0.14f))
                                .border(1.dp, statusType.badgeColor.copy(alpha = 0.28f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            EggStatusGraphic(status = egg.status, size = 34.dp)
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "$cleanEggLabel$conditionSuffix",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (detailParts.isNotEmpty()) {
                            Text(
                                text = detailParts.joinToString(" · "),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = statusType.badgeColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    StatusPill(egg.status, toneForStatus(egg.status))
                }

                if (canManage) {
                    HorizontalDivider(color = ext.divider.copy(alpha = 0.65f))
                    if (isTerminal) {
                        OutlinedButton(
                            onClick = onEdit,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("egg_edit_btn_${egg.id}")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Edit Record", fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = onTurn,
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("egg_turn_btn_${egg.id}")
                            ) {
                                Icon(Icons.Rounded.RotateRight, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Turn", fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onCandle,
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("egg_candle_btn_${egg.id}")
                            ) {
                                Text("Candle", fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            Button(
                                onClick = onHatch,
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("egg_hatch_btn_${egg.id}")
                            ) {
                                Text("Hatch", fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

