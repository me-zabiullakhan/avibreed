package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay
import java.util.Calendar

enum class ResolvedVisualTheme { WHITE, SUNSET, BLACK }

@Immutable
data class AviBreedExtendedColors(
    val secondarySurface: Color,
    val accent: Color,
    val divider: Color,
    val topGradientStops: List<Color>,
    val heroGradientColors: List<Color>,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val alert: Color,
    val alertContainer: Color,
    val isDark: Boolean,
)

private val LightExtendedColors = AviBreedExtendedColors(
    secondarySurface = LightSecondarySurface,
    accent = LightAccent,
    divider = LightDivider,
    topGradientStops = LightTopGradientStops,
    heroGradientColors = listOf(LightSecondary, Color(0xFF6D2658), LightPrimary),
    success = LightAccent,
    successContainer = Color(0xFFE0F5F0),
    warning = LightPrimary,
    warningContainer = LightSecondarySurface,
    alert = Color(0xFFE53935),
    alertContainer = Color(0xFFFFEBEE),
    isDark = false,
)

private val DarkExtendedColors = AviBreedExtendedColors(
    secondarySurface = DarkSecondarySurface,
    accent = DarkAccent,
    divider = DarkDivider,
    topGradientStops = DarkTopGradientStops,
    heroGradientColors = listOf(Color(0xFF42166B), Color(0xFF331D50), Color(0xFF241F2C)),
    success = DarkAccent,
    successContainer = Color(0xFF173D35),
    warning = DarkPrimary,
    warningContainer = Color(0xFF3D2719),
    alert = Color(0xFFEF5350),
    alertContainer = Color(0xFF481C22),
    isDark = true,
)

private val SunsetExtendedColors = AviBreedExtendedColors(
    secondarySurface = SunsetSecondarySurface,
    accent = SunsetAccent,
    divider = SunsetDivider,
    topGradientStops = SunsetTopGradientStops,
    heroGradientColors = listOf(SunsetSecondary, Color(0xFFA94A57), SunsetPrimary),
    success = SunsetAccent,
    successContainer = Color(0xFFE2F4F0),
    warning = SunsetPrimary,
    warningContainer = SunsetSecondarySurface,
    alert = Color(0xFFE53935),
    alertContainer = Color(0xFFFFEBEE),
    isDark = false,
)

val LocalResolvedVisualTheme = staticCompositionLocalOf { ResolvedVisualTheme.WHITE }
val LocalAviBreedColors = staticCompositionLocalOf { LightExtendedColors }

@Composable
fun isDarkTheme(): Boolean = LocalAviBreedColors.current.isDark

fun resolveVisualTheme(
    themeMode: String,
    hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
): ResolvedVisualTheme {
    return when (themeMode) {
        "Black" -> ResolvedVisualTheme.BLACK
        "Sunset" -> ResolvedVisualTheme.SUNSET
        "Auto" -> when (hourOfDay) {
            in 6..16 -> ResolvedVisualTheme.WHITE
            in 17..19 -> ResolvedVisualTheme.SUNSET
            else -> ResolvedVisualTheme.BLACK
        }
        else -> ResolvedVisualTheme.WHITE
    }
}

private val WhiteLightScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = PureWhite,
    primaryContainer = LightSecondarySurface,
    onPrimaryContainer = Color(0xFF7D3400),
    secondary = LightSecondary,
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFFF1E7FA),
    onSecondaryContainer = LightSecondary,
    tertiary = LightAccent,
    onTertiary = PureWhite,
    tertiaryContainer = Color(0xFFE0F5F0),
    onTertiaryContainer = Color(0xFF0A4F41),
    error = Color(0xFFE53935),
    onError = PureWhite,
    errorContainer = Color(0xFFFFEBEE),
    onErrorContainer = Color(0xFF7F1D1D),
    background = LightBackground,
    onBackground = LightPrimaryText,
    surface = LightSurface,
    onSurface = LightPrimaryText,
    surfaceVariant = LightSecondarySurface,
    onSurfaceVariant = LightSecondaryText,
    outline = LightDivider,
    outlineVariant = LightDivider,
)

private val BlackDarkScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF281200),
    primaryContainer = Color(0xFF472914),
    onPrimaryContainer = Color(0xFFFFDEC2),
    secondary = DarkSecondary,
    onSecondary = Color(0xFF1F0D33),
    secondaryContainer = DarkSecondarySurface,
    onSecondaryContainer = Color(0xFFE5D5F7),
    tertiary = DarkAccent,
    onTertiary = Color(0xFF032A22),
    tertiaryContainer = Color(0xFF163D34),
    onTertiaryContainer = Color(0xFFB8F2E4),
    error = Color(0xFFEF5350),
    onError = Color(0xFF3E0A0A),
    errorContainer = Color(0xFF4C191F),
    onErrorContainer = Color(0xFFFFDAD6),
    background = DarkBackground,
    onBackground = DarkPrimaryText,
    surface = DarkSurface,
    onSurface = DarkPrimaryText,
    surfaceVariant = DarkSecondarySurface,
    onSurfaceVariant = DarkSecondaryText,
    outline = DarkDivider,
    outlineVariant = DarkDivider,
)

private val SunsetLightScheme = lightColorScheme(
    primary = SunsetPrimary,
    onPrimary = PureWhite,
    primaryContainer = SunsetSecondarySurface,
    onPrimaryContainer = Color(0xFF7D2312),
    secondary = SunsetSecondary,
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFFF5E6F2),
    onSecondaryContainer = SunsetSecondary,
    tertiary = SunsetAccent,
    onTertiary = PureWhite,
    tertiaryContainer = Color(0xFFE2F4F0),
    onTertiaryContainer = Color(0xFF124B42),
    error = Color(0xFFE53935),
    onError = PureWhite,
    errorContainer = Color(0xFFFFEBEE),
    onErrorContainer = Color(0xFF7F1D1D),
    background = SunsetBackground,
    onBackground = SunsetPrimaryText,
    surface = SunsetSurface,
    onSurface = SunsetPrimaryText,
    surfaceVariant = SunsetSecondarySurface,
    onSurfaceVariant = SunsetSecondaryText,
    outline = SunsetDivider,
    outlineVariant = SunsetDivider,
)

val AvibreedShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun AvibreedTheme(
    themeMode: String = "White",
    content: @Composable () -> Unit,
) {
    var currentHour by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) }

    LaunchedEffect(themeMode) {
        while (themeMode == "Auto") {
            currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            delay(60_000L)
        }
    }

    val resolved = resolveVisualTheme(themeMode, currentHour)
    val colorScheme = when (resolved) {
        ResolvedVisualTheme.WHITE -> WhiteLightScheme
        ResolvedVisualTheme.SUNSET -> SunsetLightScheme
        ResolvedVisualTheme.BLACK -> BlackDarkScheme
    }
    val extended = when (resolved) {
        ResolvedVisualTheme.WHITE -> LightExtendedColors
        ResolvedVisualTheme.SUNSET -> SunsetExtendedColors
        ResolvedVisualTheme.BLACK -> DarkExtendedColors
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = !extended.isDark
            }
        }
    }

    CompositionLocalProvider(
        LocalResolvedVisualTheme provides resolved,
        LocalAviBreedColors provides extended,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AvibreedTypography,
            shapes = AvibreedShapes,
            content = content
        )
    }
}
