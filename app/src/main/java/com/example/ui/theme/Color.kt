package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// =============================================================================
// AviBreed Centralized 3-Theme Color System (Light, Dark, Sunset)
// =============================================================================

// 1. LIGHT MODE ("White") — Purple Accent & Crisp White
val LightPrimary = Color(0xFF6D28D9)
val LightSecondary = Color(0xFF3D1766)
val LightAccent = Color(0xFF16A085)
val LightBackground = Color(0xFFFFFFFF)
val LightSurface = Color(0xFFFFFFFF)
val LightSecondarySurface = Color(0xFFF3EEFF)
val LightPrimaryText = Color(0xFF242424)
val LightSecondaryText = Color(0xFF757575)
val LightDivider = Color(0xFFEBE4F7)

val LightTopGradientStops = listOf(
    Color(0xFF5B21B6),
    Color(0xFF8B5CF6),
    Color(0xFFC4B5FD),
    Color(0xFFF3EEFF),
    Color(0xFFFFFFFF),
)

// 2. DARK MODE ("Black")
val DarkPrimary = Color(0xFFFF963F)
val DarkSecondary = Color(0xFFA77AD4)
val DarkAccent = Color(0xFF35B99A)
val DarkBackground = Color(0xFF17131E)
val DarkSurface = Color(0xFF241F2C)
val DarkSecondarySurface = Color(0xFF30283A)
val DarkPrimaryText = Color(0xFFFFFFFF)
val DarkSecondaryText = Color(0xFFB9B0C5)
val DarkDivider = Color(0xFF393242)

val DarkTopGradientStops = listOf(
    Color(0xFF42166B),
    Color(0xFF302047),
    Color(0xFF211A2C),
    Color(0xFF17131E),
)

// 3. SUNSET MODE ("Sunset") — Warm Orange Glow
val SunsetPrimary = Color(0xFFF05B3D)
val SunsetSecondary = Color(0xFF713B69)
val SunsetAccent = Color(0xFF278C7C)
val SunsetBackground = Color(0xFFFFFFFF)
val SunsetSurface = Color(0xFFFFFFFF)
val SunsetSecondarySurface = Color(0xFFFFF0E8)
val SunsetPrimaryText = Color(0xFF292323)
val SunsetSecondaryText = Color(0xFF786B68)
val SunsetDivider = Color(0xFFF0E5E0)

val SunsetTopGradientStops = listOf(
    Color(0xFFF05B3D),
    Color(0xFFFF9860),
    Color(0xFFFFC19D),
    Color(0xFFFFF0E8),
    Color(0xFFFFFFFF),
)

// =============================================================================
// Shared Semantic & Domain Colors (harmonized across Light, Dark, Sunset)
// =============================================================================
val PureWhite = Color(0xFFFFFFFF)
val DeepInk = LightPrimaryText
val MutedInk = LightSecondaryText

val EmeraldSuccess = LightAccent              // #16A085 (Positive / Healthy / Hatched)
val EmeraldContainer = Color(0xFFE0F5F0)
val AmberGold = Color(0xFFF59E0B)             // Warning / Incubating / Pending
val AmberContainer = Color(0xFFFFF6E5)
val TerracottaAlert = Color(0xFFE53935)       // Alert / Critical / Error
val TerracottaContainer = Color(0xFFFFEBEE)
val SlateNeutral = Color(0xFF6B6574)
val SlateContainer = Color(0xFFF2EFF6)

val SkyMaleBlue = Color(0xFF0284C7)           // Male indicator
val SkyMaleBlueDark = Color(0xFF38BDF8)       // Male indicator (dark surface contrast)
val PinkFemaleRose = Color(0xFFF05B3D)        // Legacy coral accent
val FemalePurple = Color(0xFF7C3AED)          // Female indicator (purple)
val FemalePurpleDark = Color(0xFFA78BFA)      // Female indicator (dark surface contrast)

val MaleBlueTopGradientLight = listOf(
    Color(0xFF0369A1),
    Color(0xFF0EA5E9),
    Color(0xFFBAE6FD),
    Color(0xFFF0F9FF),
)

val MaleBlueTopGradientDark = listOf(
    Color(0xFF0B3B5C),
    Color(0xFF102B42),
    Color(0xFF16202C),
)

val FemalePurpleTopGradientLight = listOf(
    Color(0xFF5B21B6),
    Color(0xFF7C3AED),
    Color(0xFFC4B5FD),
    Color(0xFFF3EEFF),
)

val FemalePurpleTopGradientDark = listOf(
    Color(0xFF4A1D7A),
    Color(0xFF341957),
    Color(0xFF211730),
)

// Backward-compatible semantic aliases harmonized to the new design system
val CanopyGreen = LightAccent
val ForestAccent = LightSecondary
val MossGreen = DarkAccent
val SoftSage = EmeraldContainer
val SageTint = LightSecondarySurface
val AlabasterBg = LightBackground
val SageSurfaceVariant = LightSecondarySurface
val CrispOutline = LightDivider

val HeroIndigoStart = LightSecondary          // #3D1766
val HeroVioletMid = Color(0xFF5B21B6)
val HeroPlumEnd = LightPrimary                // #6D28D9

val SunsetHeroStart = SunsetSecondary         // #713B69
val SunsetHeroMid = Color(0xFFB54B53)
val SunsetHeroEnd = SunsetPrimary             // #F05B3D

val TilePlumStart = LightSecondary
val TilePlumEnd = Color(0xFF6A2B91)
val TileBlueStart = LightAccent
val TileBlueEnd = DarkAccent
val TileOrangeStart = SunsetPrimary
val TileOrangeEnd = Color(0xFFFF9860)
val TileEmeraldStart = SunsetSecondary
val TileEmeraldEnd = SunsetPrimary
