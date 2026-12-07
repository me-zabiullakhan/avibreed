package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Custom crisp 2D Bird icon vector used across the Birds navigation tab,
 * bird section cards, and empty bird profile avatars (replacing paw icons).
 */
val AviBirdVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "AviBird",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        // Sleek 2D songbird / finch silhouette facing right with wing & tail detail
        path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1.0f,
            stroke = null,
            strokeAlpha = 1.0f,
            strokeLineWidth = 1.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            strokeLineMiter = 1.0f,
            pathFillType = PathFillType.EvenOdd
        ) {
            // Body + head + beak + tail outline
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

            // Negative eye cutout (EvenOdd fill makes crisp eye)
            moveTo(15.6f, 6.7f)
            curveTo(16.15f, 6.7f, 16.6f, 7.15f, 16.6f, 7.7f)
            curveTo(16.6f, 8.25f, 16.15f, 8.7f, 15.6f, 8.7f)
            curveTo(15.05f, 8.7f, 14.6f, 8.25f, 14.6f, 7.7f)
            curveTo(14.6f, 7.15f, 15.05f, 6.7f, 15.6f, 6.7f)
            close()

            // Negative wing feather slit for distinct 2D bird character
            moveTo(9.1f, 13.8f)
            curveTo(10.8f, 11.9f, 12.8f, 10.9f, 15.0f, 10.9f)
            curveTo(14.1f, 12.8f, 12.1f, 14.2f, 9.1f, 13.8f)
            close()
        }
    }.build()
}

/**
 * Styled 2D Bird placeholder badge for bird profiles/cards when no photo is uploaded yet.
 */
@Composable
fun BirdProfilePlaceholder(
    size: Dp,
    contentDescription: String,
    modifier: Modifier = Modifier,
    circle: Boolean = false,
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val containerStart = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
    val containerEnd = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)

    Box(
        modifier = modifier
            .size(size)
            .then(if (circle) Modifier.clip(CircleShape) else Modifier)
            .background(Brush.linearGradient(listOf(containerStart, containerEnd))),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = secondary.copy(alpha = 0.14f),
                radius = this.size.minDimension * 0.34f,
                center = Offset(this.size.width * 0.72f, this.size.height * 0.28f)
            )
            drawCircle(
                color = primary.copy(alpha = 0.10f),
                radius = this.size.minDimension * 0.26f,
                center = Offset(this.size.width * 0.24f, this.size.height * 0.76f)
            )
        }
        Icon(
            imageVector = AviBirdVector,
            contentDescription = contentDescription,
            tint = primary,
            modifier = Modifier.size(size * 0.54f)
        )
    }
}
