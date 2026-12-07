package com.example.ui.auth

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAviBreedColors
import com.example.ui.theme.PlusJakartaBodyFontFamily

@Composable
fun Onboarding2DHeroIllustration(
    pageIndex: Int,
    pageOffset: Float,
    accentColor: Color,
    tintSurfaceColor: Color,
    modifier: Modifier = Modifier,
) {
    val ext = LocalAviBreedColors.current
    val inkColor = if (ext.isDark) Color(0xFFEAE3F5) else Color(0xFF1D152B)
    val shadowColor = if (ext.isDark) Color(0xFF0C0813) else Color(0xFF1D152B)

    val infinite = rememberInfiniteTransition(label = "onboarding_2d_motion")
    val floatWave by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_wave"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_wave"
    )
    val orbitAngle by infinite.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbit_angle"
    )

    val parallaxShift = pageOffset * -42f

    // 2D offset shadow plate + crisp bordered 2D card
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) {
        // Hard-edged 2D drop shadow plate
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 5.dp, y = 6.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(shadowColor.copy(alpha = if (ext.isDark) 0.75f else 0.90f))
        )

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = tintSurfaceColor,
            border = BorderStroke(2.dp, inkColor),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Subtle 2D grid dots backdrop
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val step = 22.dp.toPx()
                    val dotRadius = 1.6.dp.toPx()
                    val dotColor = inkColor.copy(alpha = 0.11f)
                    var y = step * 0.5f
                    while (y < size.height) {
                        var x = step * 0.5f
                        while (x < size.width) {
                            drawCircle(color = dotColor, radius = dotRadius, center = Offset(x, y))
                            x += step
                        }
                        y += step
                    }
                }

                when (pageIndex) {
                    0 -> FlockRegistry2DScene(
                        floatWave = floatWave,
                        pulse = pulse,
                        parallaxX = parallaxShift,
                        accentColor = accentColor,
                        inkColor = inkColor,
                        shadowColor = shadowColor,
                        cardSurface = MaterialTheme.colorScheme.surface,
                    )
                    1 -> BreedingHatch2DScene(
                        floatWave = floatWave,
                        pulse = pulse,
                        parallaxX = parallaxShift,
                        accentColor = accentColor,
                        inkColor = inkColor,
                        shadowColor = shadowColor,
                        cardSurface = MaterialTheme.colorScheme.surface,
                    )
                    2 -> HealthOperations2DScene(
                        floatWave = floatWave,
                        pulse = pulse,
                        bellAngle = orbitAngle,
                        parallaxX = parallaxShift,
                        accentColor = accentColor,
                        inkColor = inkColor,
                        shadowColor = shadowColor,
                        cardSurface = MaterialTheme.colorScheme.surface,
                    )
                    else -> FinanceTeam2DScene(
                        floatWave = floatWave,
                        pulse = pulse,
                        parallaxX = parallaxShift,
                        accentColor = accentColor,
                        inkColor = inkColor,
                        shadowColor = shadowColor,
                        cardSurface = MaterialTheme.colorScheme.surface,
                    )
                }
            }
        }
    }
}

@Composable
private fun FlockRegistry2DScene(
    floatWave: Float,
    pulse: Float,
    parallaxX: Float,
    accentColor: Color,
    inkColor: Color,
    shadowColor: Color,
    cardSurface: Color,
) {
    val ext = LocalAviBreedColors.current
    val teal = ext.accent
    val gold = Color(0xFFF59E0B)

    Box(modifier = Modifier.fillMaxSize()) {
        // 2D Pedigree Lines + Bird Illustration Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationX = parallaxX * 0.45f }
        ) {
            val w = size.width
            val h = size.height
            val strokePx = 2.4.dp.toPx()

            // Pedigree connector lines from top parent nodes to center bird ring
            val sireCenter = Offset(w * 0.24f, h * 0.19f)
            val damCenter = Offset(w * 0.76f, h * 0.19f)
            val birdCenter = Offset(w * 0.50f, h * 0.54f + floatWave * 4.dp.toPx())
            val junction = Offset(w * 0.50f, h * 0.28f)

            drawLine(inkColor.copy(alpha = 0.45f), sireCenter, junction, strokeWidth = strokePx, cap = StrokeCap.Round)
            drawLine(inkColor.copy(alpha = 0.45f), damCenter, junction, strokeWidth = strokePx, cap = StrokeCap.Round)
            drawLine(accentColor, junction, birdCenter, strokeWidth = strokePx * 1.2f, cap = StrokeCap.Round)

            // Sire & Dam 2D node circles
            drawCircle(color = Color(0xFF0284C7), radius = 14.dp.toPx(), center = sireCenter)
            drawCircle(color = inkColor, radius = 14.dp.toPx(), center = sireCenter, style = Stroke(strokePx))
            drawCircle(color = Color(0xFFF05B3D), radius = 14.dp.toPx(), center = damCenter)
            drawCircle(color = inkColor, radius = 14.dp.toPx(), center = damCenter, style = Stroke(strokePx))

            // 2D medallion behind bird
            val medallionRadius = 56.dp.toPx() + pulse * 3.dp.toPx()
            drawCircle(color = shadowColor.copy(alpha = 0.85f), radius = 56.dp.toPx(), center = birdCenter + Offset(4.dp.toPx(), 4.dp.toPx()))
            drawCircle(color = cardSurface, radius = 56.dp.toPx(), center = birdCenter)
            drawCircle(color = accentColor.copy(alpha = 0.14f), radius = medallionRadius, center = birdCenter)
            drawCircle(color = inkColor, radius = 56.dp.toPx(), center = birdCenter, style = Stroke(strokePx))

            // Stylized 2D Flat Vector Bird inside medallion
            val bx = birdCenter.x
            val by = birdCenter.y + 4.dp.toPx()

            // Tail feathers (2D triangle)
            val tailPath = Path().apply {
                moveTo(bx - 12.dp.toPx(), by + 10.dp.toPx())
                lineTo(bx - 36.dp.toPx(), by + 26.dp.toPx())
                lineTo(bx - 22.dp.toPx(), by + 30.dp.toPx())
                close()
            }
            drawPath(tailPath, color = teal)
            drawPath(tailPath, color = inkColor, style = Stroke(strokePx, join = StrokeJoin.Round))

            // Body (crisp 2D rounded teardrop/oval)
            val bodyPath = Path().apply {
                moveTo(bx - 22.dp.toPx(), by + 12.dp.toPx())
                cubicTo(
                    bx - 26.dp.toPx(), by - 14.dp.toPx(),
                    bx + 4.dp.toPx(), by - 30.dp.toPx(),
                    bx + 20.dp.toPx(), by - 14.dp.toPx()
                )
                cubicTo(
                    bx + 28.dp.toPx(), by - 2.dp.toPx(),
                    bx + 18.dp.toPx(), by + 22.dp.toPx(),
                    bx - 16.dp.toPx(), by + 20.dp.toPx()
                )
                close()
            }
            drawPath(bodyPath, color = accentColor)
            drawPath(bodyPath, color = inkColor, style = Stroke(strokePx, join = StrokeJoin.Round))

            // Belly patch (2D half-moon)
            drawArc(
                color = cardSurface.copy(alpha = 0.92f),
                startAngle = -20f,
                sweepAngle = 155f,
                useCenter = true,
                topLeft = Offset(bx - 6.dp.toPx(), by - 8.dp.toPx()),
                size = Size(26.dp.toPx(), 26.dp.toPx())
            )

            // Wing (2D animated slightly upward)
            val wingLift = floatWave * 2.5.dp.toPx()
            val wingPath = Path().apply {
                moveTo(bx - 10.dp.toPx(), by - 2.dp.toPx())
                cubicTo(
                    bx + 6.dp.toPx(), by - 14.dp.toPx() - wingLift,
                    bx + 12.dp.toPx(), by + 6.dp.toPx() - wingLift,
                    bx - 14.dp.toPx(), by + 12.dp.toPx()
                )
                close()
            }
            drawPath(wingPath, color = teal)
            drawPath(wingPath, color = inkColor, style = Stroke(strokePx, join = StrokeJoin.Round))

            // Beak (2D crisp triangle)
            val beakPath = Path().apply {
                moveTo(bx + 19.dp.toPx(), by - 17.dp.toPx())
                lineTo(bx + 32.dp.toPx(), by - 12.dp.toPx())
                lineTo(bx + 20.dp.toPx(), by - 7.dp.toPx())
                close()
            }
            drawPath(beakPath, color = gold)
            drawPath(beakPath, color = inkColor, style = Stroke(strokePx, join = StrokeJoin.Round))

            // Eye dot + sparkle
            drawCircle(color = inkColor, radius = 3.2.dp.toPx(), center = Offset(bx + 11.dp.toPx(), by - 16.dp.toPx()))
            drawCircle(color = Color.White, radius = 1.1.dp.toPx(), center = Offset(bx + 12.dp.toPx(), by - 17.dp.toPx()))
        }

        // Top 2D Parent Badges
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .graphicsLayer { translationX = parallaxX * 0.25f },
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Flat2DBadgePill(
                text = "SIRE · M",
                bgColor = cardSurface,
                inkColor = inkColor,
                dotColor = Color(0xFF0284C7),
            )
            Flat2DBadgePill(
                text = "DAM · F",
                bgColor = cardSurface,
                inkColor = inkColor,
                dotColor = Color(0xFFF05B3D),
            )
        }

        // Bottom 2D Bird Metadata Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .graphicsLayer {
                    translationY = -floatWave * 3f
                    translationX = parallaxX * 0.65f
                },
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Flat2DBadgePill(
                text = "RING · AVB-042",
                bgColor = cardSurface,
                inkColor = inkColor,
                dotColor = accentColor,
            )
            Flat2DBadgePill(
                text = "DNA VERIFIED",
                bgColor = ext.successContainer,
                inkColor = inkColor,
                dotColor = ext.success,
            )
        }
    }
}

@Composable
private fun BreedingHatch2DScene(
    floatWave: Float,
    pulse: Float,
    parallaxX: Float,
    accentColor: Color,
    inkColor: Color,
    shadowColor: Color,
    cardSurface: Color,
) {
    val ext = LocalAviBreedColors.current
    val warmGold = Color(0xFFF59E0B)

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationX = parallaxX * 0.45f }
        ) {
            val w = size.width
            val h = size.height
            val strokePx = 2.4.dp.toPx()
            val cx = w * 0.50f
            val cy = h * 0.56f

            // Pulsing 2D candling aura behind center egg
            drawCircle(
                color = warmGold.copy(alpha = 0.18f + pulse * 0.14f),
                radius = 58.dp.toPx() + pulse * 8.dp.toPx(),
                center = Offset(cx, cy - 18.dp.toPx())
            )

            // 3 flat 2D eggs inside nest
            fun drawEgg2D(eggCenterX: Float, eggCenterY: Float, eggW: Float, eggH: Float, fill: Color, tiltDeg: Float) {
                rotate(degrees = tiltDeg, pivot = Offset(eggCenterX, eggCenterY)) {
                    drawOval(
                        color = shadowColor.copy(alpha = 0.8f),
                        topLeft = Offset(eggCenterX - eggW / 2f + 2.dp.toPx(), eggCenterY - eggH / 2f + 3.dp.toPx()),
                        size = Size(eggW, eggH)
                    )
                    drawOval(
                        color = fill,
                        topLeft = Offset(eggCenterX - eggW / 2f, eggCenterY - eggH / 2f),
                        size = Size(eggW, eggH)
                    )
                    drawOval(
                        color = inkColor,
                        topLeft = Offset(eggCenterX - eggW / 2f, eggCenterY - eggH / 2f),
                        size = Size(eggW, eggH),
                        style = Stroke(strokePx)
                    )
                    // Crisp 2D shine pill
                    drawOval(
                        color = Color.White.copy(alpha = 0.85f),
                        topLeft = Offset(eggCenterX - eggW * 0.22f, eggCenterY - eggH * 0.30f),
                        size = Size(eggW * 0.18f, eggH * 0.28f)
                    )
                }
            }

            drawEgg2D(cx - 34.dp.toPx(), cy - 10.dp.toPx() + floatWave * 2f, 34.dp.toPx(), 46.dp.toPx(), cardSurface, -14f)
            drawEgg2D(cx + 34.dp.toPx(), cy - 10.dp.toPx() + floatWave * 2f, 34.dp.toPx(), 46.dp.toPx(), cardSurface, 14f)
            drawEgg2D(cx, cy - 18.dp.toPx() - floatWave * 3f, 40.dp.toPx(), 54.dp.toPx(), Color(0xFFFFF3D6), 0f)

            // Heart/candling icon dot in center egg
            drawCircle(color = accentColor, radius = 6.dp.toPx(), center = Offset(cx, cy - 14.dp.toPx() - floatWave * 3f))

            // 2D Nest Bowl (half-ellipse + horizontal woven band)
            val nestTop = cy + 2.dp.toPx()
            val nestW = 146.dp.toPx()
            val nestH = 62.dp.toPx()
            drawArc(
                color = shadowColor.copy(alpha = 0.85f),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - nestW / 2f + 4.dp.toPx(), nestTop - nestH / 2f + 4.dp.toPx()),
                size = Size(nestW, nestH)
            )
            drawArc(
                color = accentColor,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - nestW / 2f, nestTop - nestH / 2f),
                size = Size(nestW, nestH)
            )
            drawArc(
                color = inkColor,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - nestW / 2f, nestTop - nestH / 2f),
                size = Size(nestW, nestH),
                style = Stroke(strokePx, join = StrokeJoin.Round)
            )
            // Rim pill on nest
            drawRoundRect(
                color = cardSurface,
                topLeft = Offset(cx - nestW / 2f - 4.dp.toPx(), nestTop - 7.dp.toPx()),
                size = Size(nestW + 8.dp.toPx(), 14.dp.toPx()),
                cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())
            )
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(cx - nestW / 2f - 4.dp.toPx(), nestTop - 7.dp.toPx()),
                size = Size(nestW + 8.dp.toPx(), 14.dp.toPx()),
                cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
                style = Stroke(strokePx)
            )
        }

        // Top Telemetry 2D Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .graphicsLayer { translationX = parallaxX * 0.25f },
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Flat2DBadgePill(
                text = "37.5°C · 55% RH",
                bgColor = cardSurface,
                inkColor = inkColor,
                dotColor = warmGold,
            )
            Flat2DBadgePill(
                text = "DAY 14 / 18",
                bgColor = ext.warningContainer,
                inkColor = inkColor,
                dotColor = ext.warning,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .graphicsLayer {
                    translationY = -floatWave * 3f
                    translationX = parallaxX * 0.65f
                },
            horizontalArrangement = Arrangement.Center
        ) {
            Flat2DBadgePill(
                text = "3 FERTILE · CANDLING OK",
                bgColor = ext.successContainer,
                inkColor = inkColor,
                dotColor = ext.success,
            )
        }
    }
}

@Composable
private fun HealthOperations2DScene(
    floatWave: Float,
    pulse: Float,
    bellAngle: Float,
    parallaxX: Float,
    accentColor: Color,
    inkColor: Color,
    shadowColor: Color,
    cardSurface: Color,
) {
    val ext = LocalAviBreedColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { translationX = parallaxX * 0.45f },
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top 2D Status Row: Health Shield + Swaying 2D Alarm Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Flat2DBadgePill(
                text = "QUARANTINE READY",
                bgColor = cardSurface,
                inkColor = inkColor,
                dotColor = ext.success,
            )
            Surface(
                shape = CircleShape,
                color = ext.warningContainer,
                border = BorderStroke(1.8.dp, inkColor),
                modifier = Modifier
                    .size(40.dp)
                    .graphicsLayer { rotationZ = bellAngle }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = inkColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Center 2D Stacked Checklist Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { translationY = floatWave * 4f }
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = 4.dp, y = 4.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(shadowColor.copy(alpha = 0.85f))
            )
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = cardSurface,
                border = BorderStroke(2.dp, inkColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checklist2DRow(
                        label = "Morning Hand-Feed · Cage A4",
                        tag = "07:30",
                        checked = true,
                        accent = ext.success,
                        inkColor = inkColor,
                        scalePulse = 1f + pulse * 0.06f
                    )
                    Checklist2DRow(
                        label = "Probiotic Supplement Check",
                        tag = "VET",
                        checked = true,
                        accent = accentColor,
                        inkColor = inkColor,
                        scalePulse = 1f
                    )
                    Checklist2DRow(
                        label = "Seed & Calcium Stock Refill",
                        tag = "AI",
                        checked = pulse > 0.35f,
                        accent = Color(0xFFF59E0B),
                        inkColor = inkColor,
                        scalePulse = 1f
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Flat2DBadgePill(
                text = "CAGE & STOCK SYNC",
                bgColor = cardSurface,
                inkColor = inkColor,
                dotColor = accentColor,
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = ext.successContainer,
                border = BorderStroke(1.5.dp, inkColor)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = ext.success, modifier = Modifier.size(13.dp))
                    Text(
                        text = "99% FLOCK HEALTH",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = inkColor
                    )
                }
            }
        }
    }
}

@Composable
private fun Checklist2DRow(
    label: String,
    tag: String,
    checked: Boolean,
    accent: Color,
    inkColor: Color,
    scalePulse: Float,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer {
                    scaleX = scalePulse
                    scaleY = scalePulse
                }
                .clip(RoundedCornerShape(6.dp))
                .background(if (checked) accent else Color.Transparent)
                .border(1.6.dp, inkColor, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        Text(
            text = label,
            fontFamily = PlusJakartaBodyFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = inkColor,
            modifier = Modifier.weight(1f),
            maxLines = 1
        )
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = accent.copy(alpha = 0.16f),
            border = BorderStroke(1.2.dp, inkColor)
        ) {
            Text(
                text = tag,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = inkColor,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun FinanceTeam2DScene(
    floatWave: Float,
    pulse: Float,
    parallaxX: Float,
    accentColor: Color,
    inkColor: Color,
    shadowColor: Color,
    cardSurface: Color,
) {
    val ext = LocalAviBreedColors.current
    val gold = Color(0xFFF59E0B)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { translationX = parallaxX * 0.45f },
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Flat2DBadgePill(
                text = "CODE · AV-7K4M",
                bgColor = cardSurface,
                inkColor = inkColor,
                dotColor = accentColor,
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = ext.successContainer,
                border = BorderStroke(1.5.dp, inkColor)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = ext.success, modifier = Modifier.size(14.dp))
                    Text(
                        text = "+28% NET",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = inkColor
                    )
                }
            }
        }

        // 2D Bar Chart Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .graphicsLayer { translationY = floatWave * 3f }
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = 4.dp, y = 4.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(shadowColor.copy(alpha = 0.85f))
            )
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = cardSurface,
                border = BorderStroke(2.dp, inkColor),
                modifier = Modifier.fillMaxSize()
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    val strokePx = 2.dp.toPx()
                    val ratios = listOf(0.42f, 0.58f, 0.50f, 0.76f, 0.94f)
                    val barColors = listOf(
                        accentColor.copy(alpha = 0.55f),
                        accentColor.copy(alpha = 0.75f),
                        gold,
                        ext.accent,
                        accentColor
                    )
                    val count = ratios.size
                    val gap = 12.dp.toPx()
                    val barWidth = (size.width - gap * (count - 1)) / count
                    val baseline = size.height

                    // Baseline
                    drawLine(
                        color = inkColor.copy(alpha = 0.35f),
                        start = Offset(0f, baseline),
                        end = Offset(size.width, baseline),
                        strokeWidth = strokePx
                    )

                    ratios.forEachIndexed { idx, r ->
                        val animatedR = (r + pulse * if (idx % 2 == 0) 0.05f else -0.04f).coerceIn(0.25f, 1f)
                        val barH = (size.height - 6.dp.toPx()) * animatedR
                        val left = idx * (barWidth + gap)
                        val top = baseline - barH

                        drawRoundRect(
                            color = barColors[idx],
                            topLeft = Offset(left, top),
                            size = Size(barWidth, barH),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        )
                        drawRoundRect(
                            color = inkColor,
                            topLeft = Offset(left, top),
                            size = Size(barWidth, barH),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                            style = Stroke(strokePx)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Flat2DBadgePill(
                text = "4 STAFF ROLES",
                bgColor = cardSurface,
                inkColor = inkColor,
                dotColor = gold,
            )
            Flat2DBadgePill(
                text = "LIVE SHOWCASE",
                bgColor = cardSurface,
                inkColor = inkColor,
                dotColor = ext.accent,
            )
        }
    }
}

@Composable
private fun Flat2DBadgePill(
    text: String,
    bgColor: Color,
    inkColor: Color,
    dotColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(1.5.dp, inkColor),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
                    .border(1.dp, inkColor, CircleShape)
            )
            Text(
                text = text,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = inkColor,
                maxLines = 1
            )
        }
    }
}
