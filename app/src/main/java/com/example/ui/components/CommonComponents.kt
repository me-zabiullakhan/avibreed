package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CanopyGreen
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalResolvedVisualTheme
import com.example.ui.theme.ResolvedVisualTheme
import com.example.ui.theme.SlateContainer
import com.example.ui.theme.SlateNeutral
import com.example.ui.theme.TerracottaAlert
import com.example.ui.theme.TerracottaContainer
import com.example.util.PhotoStorageHelper
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalAviBreedColors
import com.example.ui.theme.isDarkTheme

enum class PillTone { PRIMARY, SUCCESS, WARNING, ALERT, NEUTRAL }

private val LocalHeaderOnGradient = staticCompositionLocalOf { false }

/**
 * Reusable screen-level vertical gradient backdrop spanning the top ~45% of the screen
 * and fading smoothly into the active theme background with no visible seam.
 */
@Composable
fun AviBreedGradientBackground(
    modifier: Modifier = Modifier,
    customTopGradientStops: List<Color>? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val ext = LocalAviBreedColors.current
    val bg = MaterialTheme.colorScheme.background
    val resolvedStops = customTopGradientStops ?: ext.topGradientStops
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(bg)
    ) {
        val gradientHeight = (maxHeight * 0.45f).coerceIn(260.dp, 460.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(gradientHeight)
                .background(Brush.verticalGradient(resolvedStops))
        )
        content()
    }
}

@Composable
private fun rememberHeaderGradient(): Brush {
    val ext = LocalAviBreedColors.current
    return remember(ext) {
        Brush.verticalGradient(ext.topGradientStops.take(2))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AvibreedTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    transparentOnGradient: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val headerGradient = rememberHeaderGradient()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (transparentOnGradient) Modifier else Modifier.background(headerGradient))
    ) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            },
            navigationIcon = {
                if (onBack != null) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("top_bar_back_button")) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                }
            },
            actions = {
                CompositionLocalProvider(LocalHeaderOnGradient provides true) {
                    actions()
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                titleContentColor = Color.White,
                navigationIconContentColor = Color.White,
                actionIconContentColor = Color.White
            )
        )
    }
}

@Composable
fun MinimalScreenHeader(
    title: String,
    onBack: (() -> Unit)? = null,
    leftAction: (@Composable () -> Unit)? = null,
    transparentOnGradient: Boolean = true,
    rightActions: @Composable RowScope.() -> Unit = {},
) {
    val headerGradient = rememberHeaderGradient()
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (transparentOnGradient) Modifier else Modifier.background(headerGradient))
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            CompositionLocalProvider(LocalHeaderOnGradient provides true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when {
                        onBack != null -> {
                            HeaderCircleButton(
                                icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Back",
                                onClick = onBack,
                                testTag = "top_bar_back_button"
                            )
                        }
                        leftAction != null -> {
                            leftAction()
                        }
                        else -> {
                            Spacer(Modifier.size(44.dp))
                        }
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }

                    Row(
                        modifier = Modifier.widthIn(min = 44.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                        content = rightActions
                    )
                }
            }
        }
    }
}

@Composable
fun HeaderCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String = "",
) {
    val onGradient = LocalHeaderOnGradient.current
    val ext = LocalAviBreedColors.current
    val bgColor = if (onGradient) Color.White.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface
    val borderColor = if (onGradient) Color.White.copy(alpha = 0.34f) else ext.divider
    val iconTint = if (onGradient) Color.White else MaterialTheme.colorScheme.onSurface
    Surface(
        shape = CircleShape,
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 0.dp,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun SearchWithTuneBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    tuneActive: Boolean = false,
    onTuneClick: () -> Unit,
    tuneIcon: ImageVector = Icons.Rounded.Tune,
    tuneContentDescription: String = "Filters & Sort",
    modifier: Modifier = Modifier,
) {
    val ext = LocalAviBreedColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.8.dp, ext.divider),
            shadowElevation = 2.dp,
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_input")
                    )
                }
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        val tuneBg by animateColorAsState(
            targetValue = if (tuneActive) MaterialTheme.colorScheme.primary else ext.secondarySurface,
            animationSpec = tween(200),
            label = "tune_bg"
        )
        val tuneBorder by animateColorAsState(
            targetValue = if (tuneActive) MaterialTheme.colorScheme.primary else ext.divider,
            animationSpec = tween(200),
            label = "tune_border"
        )
        val tuneTint by animateColorAsState(
            targetValue = if (tuneActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
            animationSpec = tween(200),
            label = "tune_tint"
        )
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = tuneBg,
            border = BorderStroke(0.8.dp, tuneBorder),
            shadowElevation = if (tuneActive) 2.dp else 0.dp,
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onTuneClick)
                .testTag("filter_tune_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = tuneIcon,
                    contentDescription = tuneContentDescription,
                    tint = tuneTint,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun CuteBabyChickAvatar(
    size: Dp = 58.dp,
    ringColor: Color = CanopyGreen,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(2.dp, ringColor, CircleShape)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size - 10.dp)) {
            val w = this.size.width
            val h = this.size.height
            // Soft sky circle backdrop
            drawCircle(color = Color(0xFFE0F2FE), radius = w * 0.48f)
            // Body
            drawOval(
                color = Color(0xFF38BDF8),
                topLeft = Offset(w * 0.2f, h * 0.22f),
                size = Size(w * 0.6f, h * 0.56f)
            )
            // Belly patch
            drawOval(
                color = Color(0xFFBAE6FD),
                topLeft = Offset(w * 0.3f, h * 0.44f),
                size = Size(w * 0.4f, h * 0.28f)
            )
            // Wings
            drawOval(color = Color(0xFF0284C7), topLeft = Offset(w * 0.12f, h * 0.34f), size = Size(w * 0.16f, h * 0.24f))
            drawOval(color = Color(0xFF0284C7), topLeft = Offset(w * 0.72f, h * 0.34f), size = Size(w * 0.16f, h * 0.24f))
            // Outline
            drawOval(
                color = Color(0xFF131523),
                topLeft = Offset(w * 0.2f, h * 0.22f),
                size = Size(w * 0.6f, h * 0.56f),
                style = Stroke(width = 2.4f)
            )
            // Eyes & cheeks
            drawCircle(color = Color(0xFF131523), radius = w * 0.045f, center = Offset(w * 0.39f, h * 0.41f))
            drawCircle(color = Color(0xFF131523), radius = w * 0.045f, center = Offset(w * 0.61f, h * 0.41f))
            drawCircle(color = Color(0xFFFB7185), radius = w * 0.055f, center = Offset(w * 0.31f, h * 0.49f))
            drawCircle(color = Color(0xFFFB7185), radius = w * 0.055f, center = Offset(w * 0.69f, h * 0.49f))
            // Beak
            drawOval(color = Color(0xFFF97316), topLeft = Offset(w * 0.45f, h * 0.44f), size = Size(w * 0.1f, h * 0.08f))
            // Feet
            drawLine(Color(0xFF131523), Offset(w * 0.42f, h * 0.77f), Offset(w * 0.42f, h * 0.87f), strokeWidth = 2.2f, cap = StrokeCap.Round)
            drawLine(Color(0xFF131523), Offset(w * 0.58f, h * 0.77f), Offset(w * 0.58f, h * 0.87f), strokeWidth = 2.2f, cap = StrokeCap.Round)
        }
    }
}

@Composable
fun KpiMetricCard(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onClick: (() -> Unit)? = null,
) {
    val ext = LocalAviBreedColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(0.75.dp, ext.divider),
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun StatusPill(text: String, tone: PillTone = PillTone.NEUTRAL, modifier: Modifier = Modifier) {
    val ext = LocalAviBreedColors.current
    val (bg, fg) = when (tone) {
        PillTone.PRIMARY -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        PillTone.SUCCESS -> ext.successContainer to ext.success
        PillTone.WARNING -> ext.warningContainer to ext.warning
        PillTone.ALERT -> ext.alertContainer to ext.alert
        PillTone.NEUTRAL -> ext.secondarySurface to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(fg))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

fun toneForStatus(status: String): PillTone = when (status.lowercase()) {
    "available", "healthy", "hatched", "fertile", "paid", "recovered", "completed", "adult", "active", "breeding", "weaned" -> PillTone.SUCCESS
    "paired", "incubating", "feeding chicks", "hatching", "nesting", "growing", "reserved", "partially paid", "newly laid", "newly hatched", "newly paired", "under observation", "bonding", "resting" -> PillTone.WARNING
    "deceased", "infertile", "failed to hatch", "broken", "quarantined", "critical", "urgent", "high", "pending", "dead", "lost" -> PillTone.ALERT
    "gifted", "others" -> PillTone.NEUTRAL
    "primary" -> PillTone.PRIMARY
    else -> PillTone.NEUTRAL
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (!actionLabel.isNullOrBlank() && onAction != null) {
            TextButton(
                onClick = onAction,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    buttonLabel: String? = null,
    onButtonClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val ext = LocalAviBreedColors.current
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, ext.divider),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_nest),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(116.dp)
                    .clip(CircleShape)
            )
            Spacer(Modifier.height(14.dp))
            Text(text = title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (!buttonLabel.isNullOrBlank() && onButtonClick != null) {
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onButtonClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("empty_state_action_button")
                ) {
                    Text(buttonLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PhotoThumbnail(
    path: String,
    contentDescription: String,
    size: Dp = 56.dp,
    circle: Boolean = false,
    borderColor: Color? = null,
    isBird: Boolean = true,
    height: Dp = size,
    speciesName: String = "",
    modifier: Modifier = Modifier,
) {
    val base64Bitmap = remember(path) { PhotoStorageHelper.decodeBase64ImageBitmap(path) }
    val file = remember(path) { PhotoStorageHelper.resolvePhotoFile(path) }
    val clipShape = if (circle) CircleShape else MaterialTheme.shapes.small
    val borderedModifier = modifier
        .width(size)
        .height(height)
        .clip(clipShape)
        .then(if (borderColor != null) Modifier.border(2.dp, borderColor, clipShape) else Modifier)
    if (base64Bitmap != null) {
        Image(
            bitmap = base64Bitmap,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = borderedModifier.background(MaterialTheme.colorScheme.surfaceVariant)
        )
    } else if (file != null) {
        AsyncImage(
            model = file,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = borderedModifier.background(MaterialTheme.colorScheme.surfaceVariant)
        )
    } else if (isBird) {
        BirdProfilePlaceholder(
            size = minOf(size, height),
            contentDescription = contentDescription,
            circle = circle,
            speciesName = speciesName,
            modifier = borderedModifier
        )
    } else {
        Box(
            modifier = borderedModifier.background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Pets,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(minOf(size, height) * 0.46f)
            )
        }
    }
}

@Composable
fun PhotoPickerRow(
    photoPaths: List<String>,
    onAddPhoto: (String) -> Unit,
    onRemovePhoto: (String) -> Unit,
    label: String = "Photos",
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            PhotoStorageHelper.savePickedPhoto(context, uri)?.let(onAddPhoto)
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            OutlinedButton(
                onClick = {
                    launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.testTag("pick_photo_button")
            ) {
                Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add Photo", fontWeight = FontWeight.Bold)
            }
        }
        if (photoPaths.isNotEmpty()) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                photoPaths.forEach { path ->
                    Box {
                        AsyncImage(
                            model = File(path),
                            contentDescription = "Selected photo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .width(64.dp)
                                .height(86.dp)
                                .clip(MaterialTheme.shapes.small)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        )
                        Surface(
                            color = Color.Black.copy(alpha = 0.65f),
                            shape = CircleShape,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(2.dp)
                                .size(22.dp)
                                .clickable { onRemovePhoto(path) }
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Remove photo",
                                tint = Color.White,
                                modifier = Modifier.padding(3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchFilterBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val ext = LocalAviBreedColors.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(placeholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = ext.divider,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("search_input")
    )
}

@Composable
fun avibreedFieldColors(): TextFieldColors {
    val cs = MaterialTheme.colorScheme
    val ext = LocalAviBreedColors.current
    val isDark = isDarkTheme()
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor = if (isDark) ext.secondarySurface.copy(alpha = 0.72f) else ext.secondarySurface.copy(alpha = 0.55f),
        unfocusedContainerColor = if (isDark) ext.secondarySurface.copy(alpha = 0.48f) else ext.secondarySurface.copy(alpha = 0.35f),
        focusedBorderColor = cs.primary,
        unfocusedBorderColor = ext.divider,
        focusedLabelColor = cs.primary,
        unfocusedLabelColor = cs.onSurfaceVariant,
        focusedTextColor = cs.onSurface,
        unfocusedTextColor = cs.onSurface,
        cursorColor = cs.primary,
        focusedTrailingIconColor = cs.primary,
        unfocusedTrailingIconColor = cs.onSurfaceVariant,
        focusedLeadingIconColor = cs.primary,
        unfocusedLeadingIconColor = cs.onSurfaceVariant
    )
}

val AvibreedFieldShape = RoundedCornerShape(14.dp)

@Composable
fun FormSectionCard(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val ext = LocalAviBreedColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ext.secondarySurface.copy(alpha = if (ext.isDark) 0.52f else 0.58f),
        border = BorderStroke(0.75.dp, ext.divider),
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(accentColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            content()
        }
    }
}

internal fun isoToUtcMillis(iso: String): Long? {
    val clean = iso.trim().take(10)
    if (clean.length != 10) return null
    return runCatching {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
            isLenient = false
        }.parse(clean)?.time
    }.getOrNull()
}

internal fun utcMillisToIso(millis: Long): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(millis))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    label: String,
    value: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    optional: Boolean = false,
    placeholder: String = "Select date",
    testTag: String = "",
) {
    var showPicker by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            placeholder = { Text(placeholder) },
            shape = AvibreedFieldShape,
            colors = avibreedFieldColors(),
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (optional && value.isNotBlank()) {
                        IconButton(
                            onClick = { onDateSelected("") },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Clear $label",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    IconButton(onClick = { showPicker = true }) {
                        Icon(
                            Icons.Rounded.CalendarMonth,
                            contentDescription = "Pick $label"
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(end = if (optional && value.isNotBlank()) 84.dp else 48.dp)
                .clickable { showPicker = true }
        )
    }

    if (showPicker) {
        val initialMillis = remember(value) { isoToUtcMillis(value) ?: System.currentTimeMillis() }
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                Button(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            onDateSelected(utcMillisToIso(millis))
                        }
                        showPicker = false
                    }
                ) {
                    Text("Select")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
fun DropdownSelector(
    label: String,
    selectedValue: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedTextField(
            value = selectedValue,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            trailingIcon = { Icon(Icons.Rounded.ArrowDropDown, contentDescription = "Select $label") },
            shape = AvibreedFieldShape,
            colors = avibreedFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { expanded = true }
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = opt,
                            fontWeight = if (opt == selectedValue) FontWeight.Bold else FontWeight.Normal,
                            color = if (opt == selectedValue) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    onClick = {
                        onSelect(opt)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun FormDialog(
    title: String,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    saveLabel: String = "Save",
    saveEnabled: Boolean = true,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val ext = LocalAviBreedColors.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 560.dp)
                .heightIn(max = 760.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.75.dp, ext.divider),
            tonalElevation = 2.dp,
            shadowElevation = 10.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    color = ext.secondarySurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 10.dp, top = 14.dp, bottom = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!subtitle.isNullOrBlank()) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Close $title",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                HorizontalDivider(color = ext.divider)
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .animateContentSize(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow))
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    content = content
                )
                HorizontalDivider(color = ext.divider)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("dialog_cancel_button")
                    ) {
                        Text("Cancel", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                    Button(
                        onClick = onSave,
                        enabled = saveEnabled,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .heightIn(min = 48.dp)
                            .testTag("dialog_save_button")
                    ) {
                        Text(saveLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}
