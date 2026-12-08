package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Custom crisp 2D Bird icon vector used across the Birds navigation tab,
 * bird section cards, and default empty bird profile avatars.
 */
val AviBirdVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "AviBird",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = SolidColor(Color.Black),
            pathFillType = PathFillType.EvenOdd
        ) {
            moveTo(21.4f, 8.2f)
            lineTo(18.9f, 7.1f)
            curveTo(18.4f, 5.2f, 16.7f, 4.0f, 14.7f, 4.0f)
            curveTo(12.6f, 4.0f, 11.1f, 5.4f, 10.6f, 7.2f)
            curveTo(8.9f, 8.7f, 7.2f, 10.3f, 5.6f, 11.8f)
            lineTo(2.3f, 13.5f)
            curveTo(1.9f, 13.7f, 2.0f, 14.3f, 2.4f, 14.5f)
            lineTo(5.7f, 15.8f)
            curveTo(6.9f, 17.6f, 9.0f, 18.8f, 11.4f, 18.8f)
            lineTo(11.4f, 21.0f)
            horizontalLineTo(9.8f)
            curveTo(9.4f, 21.0f, 9.1f, 21.3f, 9.1f, 21.7f)
            curveTo(9.1f, 22.1f, 9.4f, 22.4f, 9.8f, 22.4f)
            horizontalLineTo(15.2f)
            curveTo(15.6f, 22.4f, 15.9f, 22.1f, 15.9f, 21.7f)
            curveTo(15.9f, 21.3f, 15.6f, 21.0f, 15.2f, 21.0f)
            horizontalLineTo(13.2f)
            lineTo(13.2f, 18.6f)
            curveTo(16.5f, 18.0f, 18.9f, 15.1f, 19.1f, 11.6f)
            lineTo(19.2f, 10.1f)
            lineTo(21.5f, 9.0f)
            curveTo(21.9f, 8.8f, 21.8f, 8.4f, 21.4f, 8.2f)
            close()

            moveTo(15.6f, 6.7f)
            curveTo(16.15f, 6.7f, 16.6f, 7.15f, 16.6f, 7.7f)
            curveTo(16.6f, 8.25f, 16.15f, 8.7f, 15.6f, 8.7f)
            curveTo(15.05f, 8.7f, 14.6f, 8.25f, 14.6f, 7.7f)
            curveTo(14.6f, 7.15f, 15.05f, 6.7f, 15.6f, 6.7f)
            close()

            moveTo(9.1f, 13.8f)
            curveTo(10.8f, 11.9f, 12.8f, 10.9f, 15.0f, 10.9f)
            curveTo(14.1f, 12.8f, 12.1f, 14.2f, 9.1f, 13.8f)
            close()
        }
    }.build()
}

private enum class SpeciesIconFamily {
    QUAIL,
    ZEBRA_FINCH,
    BUDGIE,
    COCKATIEL,
    LOVEBIRD,
    PARROT,
    CANARY,
    DOVE,
    POULTRY,
    WATERFOWL,
    GENERIC
}

private fun classifySpeciesFamily(speciesName: String): SpeciesIconFamily {
    val s = speciesName.lowercase()
    return when {
        s.isBlank() -> SpeciesIconFamily.GENERIC
        "quail" in s || "coturnix" in s || "button" in s -> SpeciesIconFamily.QUAIL
        "zebra" in s || "gouldian" in s || "finch" in s || "munia" in s || "sparrow" in s || "waxbill" in s -> SpeciesIconFamily.ZEBRA_FINCH
        "budg" in s || "parakeet" in s || "bourke" in s || "rosella" in s -> SpeciesIconFamily.BUDGIE
        "cockatiel" in s -> SpeciesIconFamily.COCKATIEL
        "lovebird" in s || "parrotlet" in s || "agapornis" in s -> SpeciesIconFamily.LOVEBIRD
        "macaw" in s || "conure" in s || "cockatoo" in s || "african grey" in s || "grey" in s || "amazon" in s || "eclectus" in s || "parrot" in s || "lorikeet" in s || "caique" in s -> SpeciesIconFamily.PARROT
        "canary" in s || "serin" in s -> SpeciesIconFamily.CANARY
        "dove" in s || "pigeon" in s -> SpeciesIconFamily.DOVE
        "duck" in s || "goose" in s || "swan" in s || "teal" in s || "mandarin" in s -> SpeciesIconFamily.WATERFOWL
        "chicken" in s || "bantam" in s || "pheasant" in s || "peafowl" in s || "peacock" in s || "rooster" in s || "hen" in s -> SpeciesIconFamily.POULTRY
        else -> SpeciesIconFamily.GENERIC
    }
}

private val QuailVector: ImageVector by lazy {
    ImageVector.Builder("QuailBird", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            // Plump ground-bird body + short beak + forward head plume
            moveTo(15.2f, 4.3f)
            curveTo(16.3f, 3.6f, 17.6f, 3.7f, 18.2f, 4.5f)
            curveTo(17.1f, 4.5f, 16.3f, 4.9f, 15.8f, 5.7f)
            curveTo(17.3f, 5.9f, 18.4f, 7.0f, 18.6f, 8.3f)
            lineTo(20.9f, 9.0f)
            curveTo(21.3f, 9.1f, 21.3f, 9.6f, 20.9f, 9.8f)
            lineTo(18.8f, 10.6f)
            curveTo(19.1f, 14.3f, 16.3f, 17.6f, 12.2f, 18.0f)
            lineTo(12.2f, 20.6f)
            horizontalLineTo(14.0f)
            lineTo(14.0f, 21.9f)
            horizontalLineTo(8.5f)
            lineTo(8.5f, 20.6f)
            horizontalLineTo(10.3f)
            lineTo(10.3f, 17.9f)
            curveTo(7.1f, 17.6f, 4.8f, 15.6f, 3.5f, 13.7f)
            lineTo(2.4f, 12.1f)
            curveTo(2.1f, 11.7f, 2.5f, 11.2f, 3.0f, 11.3f)
            lineTo(5.2f, 11.8f)
            curveTo(6.6f, 9.5f, 9.4f, 8.6f, 12.4f, 8.9f)
            curveTo(12.7f, 6.7f, 13.8f, 5.1f, 15.2f, 4.3f)
            close()
            // Eye
            moveTo(16.1f, 7.6f)
            curveTo(16.6f, 7.6f, 17.0f, 8.0f, 17.0f, 8.5f)
            curveTo(17.0f, 9.0f, 16.6f, 9.4f, 16.1f, 9.4f)
            curveTo(15.6f, 9.4f, 15.2f, 9.0f, 15.2f, 8.5f)
            curveTo(15.2f, 8.0f, 15.6f, 7.6f, 16.1f, 7.6f)
            close()
            // Wing speckle bars
            moveTo(8.5f, 12.8f)
            curveTo(10.0f, 11.8f, 12.3f, 11.8f, 13.8f, 12.8f)
            curveTo(12.3f, 13.9f, 10.0f, 13.9f, 8.5f, 12.8f)
            close()
        }
    }.build()
}

private val ZebraFinchVector: ImageVector by lazy {
    ImageVector.Builder("ZebraFinchBird", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            // Compact finch with bold conical beak and sharp tail
            moveTo(21.8f, 8.7f)
            lineTo(18.7f, 7.1f)
            curveTo(18.3f, 5.1f, 16.6f, 3.9f, 14.5f, 4.0f)
            curveTo(12.4f, 4.1f, 10.9f, 5.7f, 10.5f, 7.7f)
            curveTo(8.7f, 9.3f, 7.0f, 11.2f, 5.5f, 12.7f)
            lineTo(2.1f, 14.8f)
            curveTo(1.7f, 15.1f, 1.9f, 15.7f, 2.4f, 15.8f)
            lineTo(6.1f, 16.4f)
            curveTo(7.4f, 17.9f, 9.3f, 18.8f, 11.4f, 18.8f)
            lineTo(11.4f, 21.1f)
            horizontalLineTo(9.8f)
            lineTo(9.8f, 22.3f)
            horizontalLineTo(15.0f)
            lineTo(15.0f, 21.1f)
            horizontalLineTo(13.2f)
            lineTo(13.2f, 18.7f)
            curveTo(16.6f, 18.2f, 18.8f, 15.2f, 19.0f, 11.7f)
            lineTo(19.0f, 10.4f)
            lineTo(21.8f, 9.4f)
            curveTo(22.2f, 9.2f, 22.2f, 8.9f, 21.8f, 8.7f)
            close()
            // Eye
            moveTo(15.8f, 6.7f)
            curveTo(16.3f, 6.7f, 16.7f, 7.1f, 16.7f, 7.6f)
            curveTo(16.7f, 8.1f, 16.3f, 8.5f, 15.8f, 8.5f)
            curveTo(15.3f, 8.5f, 14.9f, 8.1f, 14.9f, 7.6f)
            curveTo(14.9f, 7.1f, 15.3f, 6.7f, 15.8f, 6.7f)
            close()
            // Signature cheek patch cutout
            moveTo(14.3f, 8.9f)
            curveTo(15.1f, 8.9f, 15.7f, 9.5f, 15.7f, 10.2f)
            curveTo(15.7f, 10.9f, 15.1f, 11.5f, 14.3f, 11.5f)
            curveTo(13.5f, 11.5f, 12.9f, 10.9f, 12.9f, 10.2f)
            curveTo(12.9f, 9.5f, 13.5f, 8.9f, 14.3f, 8.9f)
            close()
            // Wing line
            moveTo(8.4f, 14.3f)
            curveTo(10.0f, 12.5f, 12.1f, 11.8f, 14.1f, 12.2f)
            curveTo(12.8f, 14.0f, 10.6f, 14.9f, 8.4f, 14.3f)
            close()
        }
    }.build()
}

private val BudgieVector: ImageVector by lazy {
    ImageVector.Builder("BudgieBird", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            // Upright parakeet with rounded head, curved beak & long tapered tail
            moveTo(19.6f, 7.7f)
            curveTo(19.1f, 5.0f, 17.2f, 3.3f, 14.8f, 3.3f)
            curveTo(12.6f, 3.3f, 11.2f, 5.0f, 11.0f, 7.3f)
            lineTo(8.0f, 12.5f)
            lineTo(2.4f, 20.4f)
            curveTo(2.1f, 20.8f, 2.6f, 21.3f, 3.1f, 20.9f)
            lineTo(9.4f, 16.5f)
            curveTo(10.2f, 17.1f, 11.1f, 17.5f, 12.2f, 17.7f)
            lineTo(12.2f, 20.9f)
            horizontalLineTo(10.5f)
            lineTo(10.5f, 22.1f)
            horizontalLineTo(15.6f)
            lineTo(15.6f, 20.9f)
            horizontalLineTo(13.9f)
            lineTo(13.9f, 17.6f)
            curveTo(16.9f, 16.8f, 18.8f, 13.9f, 18.8f, 10.4f)
            curveTo(19.9f, 10.3f, 20.8f, 9.5f, 20.8f, 8.6f)
            curveTo(20.8f, 8.0f, 20.2f, 7.7f, 19.6f, 7.7f)
            close()
            // Eye
            moveTo(15.9f, 5.7f)
            curveTo(16.4f, 5.7f, 16.8f, 6.1f, 16.8f, 6.6f)
            curveTo(16.8f, 7.1f, 16.4f, 7.5f, 15.9f, 7.5f)
            curveTo(15.4f, 7.5f, 15.0f, 7.1f, 15.0f, 6.6f)
            curveTo(15.0f, 6.1f, 15.4f, 5.7f, 15.9f, 5.7f)
            close()
            // Wing curve
            moveTo(9.6f, 13.7f)
            curveTo(11.3f, 11.4f, 13.3f, 9.7f, 15.2f, 9.3f)
            curveTo(14.5f, 11.7f, 12.6f, 13.6f, 9.6f, 13.7f)
            close()
        }
    }.build()
}

private val CockatielVector: ImageVector by lazy {
    ImageVector.Builder("CockatielBird", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            // Swept-back crest + hook beak + long tail
            moveTo(11.2f, 2.0f)
            curveTo(13.4f, 2.5f, 15.1f, 3.8f, 15.9f, 5.5f)
            curveTo(17.5f, 5.7f, 18.9f, 6.8f, 19.3f, 8.3f)
            curveTo(20.5f, 8.5f, 21.1f, 9.3f, 20.7f, 10.3f)
            curveTo(20.4f, 11.0f, 19.6f, 11.3f, 19.0f, 11.2f)
            curveTo(18.9f, 14.6f, 16.8f, 17.5f, 13.8f, 18.2f)
            lineTo(13.8f, 20.8f)
            horizontalLineTo(15.5f)
            lineTo(15.5f, 22.0f)
            horizontalLineTo(10.5f)
            lineTo(10.5f, 20.8f)
            horizontalLineTo(12.2f)
            lineTo(12.2f, 18.2f)
            curveTo(11.1f, 18.0f, 10.0f, 17.6f, 9.2f, 16.9f)
            lineTo(2.7f, 21.0f)
            curveTo(2.2f, 21.3f, 1.8f, 20.8f, 2.2f, 20.3f)
            lineTo(7.8f, 13.1f)
            lineTo(11.0f, 7.6f)
            curveTo(11.3f, 6.0f, 12.1f, 4.9f, 13.2f, 4.2f)
            curveTo(12.5f, 3.3f, 11.7f, 2.6f, 11.2f, 2.0f)
            close()
            // Eye
            moveTo(16.2f, 7.1f)
            curveTo(16.65f, 7.1f, 17.0f, 7.45f, 17.0f, 7.9f)
            curveTo(17.0f, 8.35f, 16.65f, 8.7f, 16.2f, 8.7f)
            curveTo(15.75f, 8.7f, 15.4f, 8.35f, 15.4f, 7.9f)
            curveTo(15.4f, 7.45f, 15.75f, 7.1f, 16.2f, 7.1f)
            close()
            // Cheek patch
            moveTo(14.7f, 9.2f)
            curveTo(15.4f, 9.2f, 15.9f, 9.7f, 15.9f, 10.4f)
            curveTo(15.9f, 11.1f, 15.4f, 11.6f, 14.7f, 11.6f)
            curveTo(14.0f, 11.6f, 13.5f, 11.1f, 13.5f, 10.4f)
            curveTo(13.5f, 9.7f, 14.0f, 9.2f, 14.7f, 9.2f)
            close()
        }
    }.build()
}

private val ParrotVector: ImageVector by lazy {
    ImageVector.Builder("ParrotBird", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            // Bold curved hookbill + rounded crown + strong wing
            moveTo(19.8f, 7.3f)
            curveTo(19.2f, 4.7f, 17.0f, 3.1f, 14.3f, 3.2f)
            curveTo(11.6f, 3.3f, 9.8f, 5.3f, 9.7f, 7.9f)
            lineTo(7.4f, 12.6f)
            lineTo(3.4f, 18.8f)
            curveTo(3.1f, 19.3f, 3.6f, 19.9f, 4.1f, 19.5f)
            lineTo(8.7f, 16.2f)
            curveTo(9.7f, 17.2f, 10.9f, 17.9f, 12.3f, 18.1f)
            lineTo(12.3f, 20.9f)
            horizontalLineTo(10.5f)
            lineTo(10.5f, 22.1f)
            horizontalLineTo(15.7f)
            lineTo(15.7f, 20.9f)
            horizontalLineTo(14.0f)
            lineTo(14.0f, 18.0f)
            curveTo(17.1f, 17.3f, 19.2f, 14.3f, 19.2f, 10.8f)
            curveTo(20.6f, 10.9f, 21.6f, 10.0f, 21.5f, 8.6f)
            curveTo(21.4f, 7.8f, 20.6f, 7.3f, 19.8f, 7.3f)
            close()
            // Eye ring
            moveTo(15.6f, 5.7f)
            curveTo(16.2f, 5.7f, 16.7f, 6.2f, 16.7f, 6.8f)
            curveTo(16.7f, 7.4f, 16.2f, 7.9f, 15.6f, 7.9f)
            curveTo(15.0f, 7.9f, 14.5f, 7.4f, 14.5f, 6.8f)
            curveTo(14.5f, 6.2f, 15.0f, 5.7f, 15.6f, 5.7f)
            close()
            // Scalloped wing
            moveTo(9.6f, 13.7f)
            curveTo(11.3f, 11.4f, 13.6f, 10.0f, 15.7f, 9.8f)
            curveTo(15.0f, 12.3f, 12.7f, 14.1f, 9.6f, 13.7f)
            close()
        }
    }.build()
}

private val DoveVector: ImageVector by lazy {
    ImageVector.Builder("DoveBird", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            // Rounded chest, small smooth head & wide fan tail
            moveTo(21.3f, 7.5f)
            lineTo(18.7f, 6.7f)
            curveTo(18.4f, 4.9f, 17.0f, 3.8f, 15.3f, 3.9f)
            curveTo(13.6f, 4.0f, 12.6f, 5.4f, 12.5f, 7.2f)
            curveTo(10.8f, 8.4f, 8.9f, 10.0f, 7.3f, 11.4f)
            lineTo(2.4f, 11.6f)
            lineTo(3.7f, 13.4f)
            lineTo(2.4f, 15.3f)
            lineTo(6.7f, 15.2f)
            curveTo(7.9f, 17.2f, 9.9f, 18.4f, 12.2f, 18.5f)
            lineTo(12.2f, 20.9f)
            horizontalLineTo(10.5f)
            lineTo(10.5f, 22.1f)
            horizontalLineTo(15.4f)
            lineTo(15.4f, 20.9f)
            horizontalLineTo(13.8f)
            lineTo(13.8f, 18.4f)
            curveTo(17.1f, 17.9f, 19.3f, 14.9f, 19.2f, 11.3f)
            lineTo(19.0f, 8.9f)
            lineTo(21.3f, 8.1f)
            curveTo(21.7f, 7.9f, 21.7f, 7.6f, 21.3f, 7.5f)
            close()
            // Eye
            moveTo(15.8f, 5.6f)
            curveTo(16.25f, 5.6f, 16.6f, 5.95f, 16.6f, 6.4f)
            curveTo(16.6f, 6.85f, 16.25f, 7.2f, 15.8f, 7.2f)
            curveTo(15.35f, 7.2f, 15.0f, 6.85f, 15.0f, 6.4f)
            curveTo(15.0f, 5.95f, 15.35f, 5.6f, 15.8f, 5.6f)
            close()
        }
    }.build()
}

private val PoultryVector: ImageVector by lazy {
    ImageVector.Builder("PoultryBird", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            // Upright comb + fuller breast + arched tail
            moveTo(15.4f, 3.0f)
            curveTo(16.3f, 2.8f, 17.2f, 3.5f, 17.1f, 4.4f)
            curveTo(18.0f, 4.7f, 18.6f, 5.6f, 18.6f, 6.7f)
            lineTo(21.2f, 7.5f)
            lineTo(18.9f, 8.9f)
            curveTo(19.3f, 13.0f, 16.8f, 17.0f, 13.0f, 17.7f)
            lineTo(13.0f, 20.8f)
            horizontalLineTo(14.8f)
            lineTo(14.8f, 22.0f)
            horizontalLineTo(9.4f)
            lineTo(9.4f, 20.8f)
            horizontalLineTo(11.3f)
            lineTo(11.3f, 17.6f)
            curveTo(8.1f, 17.0f, 5.9f, 14.7f, 4.8f, 12.1f)
            curveTo(3.4f, 10.6f, 2.7f, 8.7f, 2.8f, 6.8f)
            curveTo(4.6f, 7.2f, 6.2f, 8.3f, 7.3f, 9.8f)
            curveTo(9.3f, 9.4f, 11.4f, 9.5f, 13.1f, 10.2f)
            curveTo(13.2f, 7.4f, 13.6f, 4.4f, 15.4f, 3.0f)
            close()
            // Eye
            moveTo(16.3f, 6.4f)
            curveTo(16.75f, 6.4f, 17.1f, 6.75f, 17.1f, 7.2f)
            curveTo(17.1f, 7.65f, 16.75f, 8.0f, 16.3f, 8.0f)
            curveTo(15.85f, 8.0f, 15.5f, 7.65f, 15.5f, 7.2f)
            curveTo(15.5f, 6.75f, 15.85f, 6.4f, 16.3f, 6.4f)
            close()
        }
    }.build()
}

private val WaterfowlVector: ImageVector by lazy {
    ImageVector.Builder("WaterfowlBird", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            // Flat bill + S-neck + floating duck body
            moveTo(15.2f, 4.4f)
            curveTo(16.9f, 4.4f, 18.2f, 5.6f, 18.4f, 7.2f)
            lineTo(21.7f, 7.7f)
            curveTo(22.1f, 7.8f, 22.1f, 8.5f, 21.7f, 8.7f)
            lineTo(18.0f, 9.2f)
            curveTo(17.7f, 10.6f, 17.8f, 11.8f, 18.4f, 13.0f)
            curveTo(19.0f, 15.6f, 16.6f, 18.4f, 12.2f, 18.5f)
            lineTo(12.2f, 20.9f)
            horizontalLineTo(14.3f)
            lineTo(14.3f, 22.1f)
            horizontalLineTo(8.7f)
            lineTo(8.7f, 20.9f)
            horizontalLineTo(10.5f)
            lineTo(10.5f, 18.4f)
            curveTo(6.7f, 18.1f, 4.0f, 15.8f, 2.3f, 12.4f)
            lineTo(6.2f, 12.8f)
            curveTo(8.3f, 11.4f, 11.3f, 11.4f, 13.3f, 12.0f)
            curveTo(13.0f, 9.5f, 12.9f, 4.4f, 15.2f, 4.4f)
            close()
            // Eye
            moveTo(16.0f, 6.5f)
            curveTo(16.45f, 6.5f, 16.8f, 6.85f, 16.8f, 7.3f)
            curveTo(16.8f, 7.75f, 16.45f, 8.1f, 16.0f, 8.1f)
            curveTo(15.55f, 8.1f, 15.2f, 7.75f, 15.2f, 7.3f)
            curveTo(15.2f, 6.85f, 15.55f, 6.5f, 16.0f, 6.5f)
            close()
        }
    }.build()
}

fun speciesBirdVector(speciesName: String): ImageVector {
    return when (classifySpeciesFamily(speciesName)) {
        SpeciesIconFamily.QUAIL -> QuailVector
        SpeciesIconFamily.ZEBRA_FINCH -> ZebraFinchVector
        SpeciesIconFamily.BUDGIE -> BudgieVector
        SpeciesIconFamily.COCKATIEL -> CockatielVector
        SpeciesIconFamily.LOVEBIRD,
        SpeciesIconFamily.PARROT -> ParrotVector
        SpeciesIconFamily.DOVE -> DoveVector
        SpeciesIconFamily.POULTRY -> PoultryVector
        SpeciesIconFamily.WATERFOWL -> WaterfowlVector
        SpeciesIconFamily.CANARY,
        SpeciesIconFamily.GENERIC -> AviBirdVector
    }
}

/**
 * Styled 2D Bird placeholder badge tailored to the bird's species when no photo is uploaded yet.
 */
@Composable
fun BirdProfilePlaceholder(
    size: Dp,
    contentDescription: String,
    modifier: Modifier = Modifier,
    circle: Boolean = false,
    speciesName: String = "",
) {
    val family = remember(speciesName) { classifySpeciesFamily(speciesName) }
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    val (bgStart, bgEnd, iconTint) = when (family) {
        SpeciesIconFamily.QUAIL -> Triple(
            Color(0xFFF6E7D8),
            Color(0xFFE7C7A5),
            Color(0xFF7A4419)
        )
        SpeciesIconFamily.ZEBRA_FINCH -> Triple(
            Color(0xFFFCE9DF),
            Color(0xFFF4C6AF),
            Color(0xFF8C3B1A)
        )
        SpeciesIconFamily.BUDGIE -> Triple(
            Color(0xFFDDF5E6),
            Color(0xFFB7E8CA),
            Color(0xFF156947)
        )
        SpeciesIconFamily.COCKATIEL -> Triple(
            Color(0xFFFCF3CF),
            Color(0xFFF7DF94),
            Color(0xFF7A5600)
        )
        SpeciesIconFamily.LOVEBIRD -> Triple(
            Color(0xFFE2F4EA),
            Color(0xFFF8D6CE),
            Color(0xFF1E6A52)
        )
        SpeciesIconFamily.PARROT -> Triple(
            Color(0xFFE0ECFF),
            Color(0xFFBFD7FF),
            Color(0xFF1A4F8B)
        )
        SpeciesIconFamily.CANARY -> Triple(
            Color(0xFFFEF4C8),
            Color(0xFFF9E18B),
            Color(0xFF876200)
        )
        SpeciesIconFamily.DOVE -> Triple(
            Color(0xFFEBF0F6),
            Color(0xFFD2DDE9),
            Color(0xFF3E566E)
        )
        SpeciesIconFamily.POULTRY -> Triple(
            Color(0xFFFCE5DF),
            Color(0xFFF2C2B6),
            Color(0xFF8B2E1E)
        )
        SpeciesIconFamily.WATERFOWL -> Triple(
            Color(0xFFDFF3F7),
            Color(0xFFB6E1EA),
            Color(0xFF155E70)
        )
        SpeciesIconFamily.GENERIC -> Triple(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f),
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.58f),
            primary
        )
    }

    val iconVector = remember(speciesName) { speciesBirdVector(speciesName) }

    Box(
        modifier = modifier
            .size(size)
            .then(if (circle) Modifier.clip(CircleShape) else Modifier)
            .background(Brush.linearGradient(listOf(bgStart, bgEnd)))
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = iconTint.copy(alpha = 0.12f),
                radius = this.size.minDimension * 0.34f,
                center = Offset(this.size.width * 0.72f, this.size.height * 0.28f)
            )
            drawCircle(
                color = secondary.copy(alpha = 0.10f),
                radius = this.size.minDimension * 0.25f,
                center = Offset(this.size.width * 0.24f, this.size.height * 0.78f)
            )
            // Species-distinctive accent markings in 2D canvas
            when (family) {
                SpeciesIconFamily.QUAIL -> {
                    // Delicate ground speckles
                    val r = this.size.minDimension * 0.032f
                    drawCircle(iconTint.copy(alpha = 0.28f), r, Offset(this.size.width * 0.22f, this.size.height * 0.28f))
                    drawCircle(iconTint.copy(alpha = 0.24f), r, Offset(this.size.width * 0.32f, this.size.height * 0.22f))
                    drawCircle(iconTint.copy(alpha = 0.22f), r, Offset(this.size.width * 0.78f, this.size.height * 0.74f))
                }
                SpeciesIconFamily.ZEBRA_FINCH -> {
                    // Zebra tail bar accents
                    val x = this.size.width * 0.16f
                    val y = this.size.height * 0.56f
                    drawLine(
                        color = iconTint.copy(alpha = 0.32f),
                        start = Offset(x, y),
                        end = Offset(x + this.size.width * 0.10f, y - this.size.height * 0.05f),
                        strokeWidth = 2.2f,
                        cap = StrokeCap.Round
                    )
                }
                SpeciesIconFamily.COCKATIEL, SpeciesIconFamily.CANARY -> {
                    drawCircle(
                        color = Color(0xFFE9734F).copy(alpha = 0.22f),
                        radius = this.size.minDimension * 0.12f,
                        center = Offset(this.size.width * 0.76f, this.size.height * 0.70f)
                    )
                }
                else -> Unit
            }
        }
        Icon(
            imageVector = iconVector,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(size * 0.58f)
        )
    }
}
