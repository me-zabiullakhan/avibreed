package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.util.Calendar

enum class ResolvedVisualTheme { WHITE, SUNSET, BLACK }

val LocalResolvedVisualTheme = staticCompositionLocalOf { ResolvedVisualTheme.WHITE }

fun resolveVisualTheme(themeMode: String, hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)): ResolvedVisualTheme {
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
    primary = CanopyGreen,
    onPrimary = PureWhite,
    primaryContainer = SoftSage,
    onPrimaryContainer = CanopyGreen,
    secondary = ForestAccent,
    onSecondary = PureWhite,
    secondaryContainer = SageTint,
    onSecondaryContainer = ForestAccent,
    tertiary = AmberGold,
    onTertiary = PureWhite,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = Color(0xFF78350F),
    error = TerracottaAlert,
    onError = PureWhite,
    errorContainer = TerracottaContainer,
    onErrorContainer = Color(0xFF7F1D1D),
    background = AlabasterBg,
    onBackground = DeepInk,
    surface = PureWhite,
    onSurface = DeepInk,
    surfaceVariant = SageSurfaceVariant,
    onSurfaceVariant = MutedInk,
    outline = CrispOutline,
    outlineVariant = Color(0xFFEAECEF),
)

private val BlackDarkScheme = darkColorScheme(
    primary = BlackNightPrimary,
    onPrimary = Color(0xFF240B52),
    primaryContainer = BlackNightPrimaryContainer,
    onPrimaryContainer = SoftSage,
    secondary = Color(0xFFF472B6),
    onSecondary = Color(0xFF4A0626),
    secondaryContainer = Color(0xFF5C153B),
    onSecondaryContainer = SageTint,
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF2E1A00),
    tertiaryContainer = Color(0xFF4B2E05),
    onTertiaryContainer = AmberContainer,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = TerracottaContainer,
    background = BlackNightBg,
    onBackground = BlackNightInk,
    surface = BlackNightSurface,
    onSurface = BlackNightInk,
    surfaceVariant = BlackNightSurfaceVariant,
    onSurfaceVariant = BlackNightMutedInk,
    outline = Color(0xFF2E2E3E),
    outlineVariant = Color(0xFF222230),
)

private val SunsetEveningScheme = darkColorScheme(
    primary = SunsetEveningPrimary,
    onPrimary = Color(0xFF2C1200),
    primaryContainer = SunsetEveningPrimaryContainer,
    onPrimaryContainer = Color(0xFFFFEDD5),
    secondary = Color(0xFFF472B6),
    onSecondary = Color(0xFF3B0721),
    secondaryContainer = Color(0xFF58183A),
    onSecondaryContainer = SageTint,
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF2E1A00),
    tertiaryContainer = Color(0xFF4B2E05),
    onTertiaryContainer = AmberContainer,
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = TerracottaContainer,
    background = SunsetEveningBg,
    onBackground = SunsetEveningInk,
    surface = SunsetEveningSurface,
    onSurface = SunsetEveningInk,
    surfaceVariant = SunsetEveningSurfaceVariant,
    onSurfaceVariant = SunsetEveningMutedInk,
    outline = Color(0xFF543247),
    outlineVariant = Color(0xFF412637),
)

val AvibreedShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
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
        ResolvedVisualTheme.SUNSET -> SunsetEveningScheme
        ResolvedVisualTheme.BLACK -> BlackDarkScheme
    }

    CompositionLocalProvider(LocalResolvedVisualTheme provides resolved) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AvibreedTypography,
            shapes = AvibreedShapes,
            content = content
        )
    }
}
