package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldBright

/**
 * Refined heritage divider featuring tapered gold hairlines flanking a central faceted diamond motif.
 */
@Composable
fun RoyalDiamondDivider(
    modifier: Modifier = Modifier,
    lineColor: Color = HeritageGoldBright,
    diamondColor: Color = HeritageGoldBright
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp)
    ) {
        val midY = size.height / 2f
        val midX = size.width / 2f
        val diamondHalfW = 7.dp.toPx()
        val diamondHalfH = 4.5.dp.toPx()
        val gap = 14.dp.toPx()

        // Left tapered gold line
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, lineColor.copy(alpha = 0.75f)),
                startX = 0f,
                endX = (midX - gap).coerceAtLeast(0f)
            ),
            start = Offset(0f, midY),
            end = Offset((midX - gap).coerceAtLeast(0f), midY),
            strokeWidth = 1.dp.toPx()
        )

        // Right tapered gold line
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(lineColor.copy(alpha = 0.75f), Color.Transparent),
                startX = (midX + gap).coerceAtMost(size.width),
                endX = size.width
            ),
            start = Offset((midX + gap).coerceAtMost(size.width), midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.dp.toPx()
        )

        // Side micro-beads
        val beadOffset = gap - 4.dp.toPx()
        drawCircle(
            color = diamondColor.copy(alpha = 0.85f),
            radius = 1.6.dp.toPx(),
            center = Offset(midX - beadOffset, midY)
        )
        drawCircle(
            color = diamondColor.copy(alpha = 0.85f),
            radius = 1.6.dp.toPx(),
            center = Offset(midX + beadOffset, midY)
        )

        // Central faceted diamond jewel
        val diamondPath = Path().apply {
            moveTo(midX, midY - diamondHalfH)
            lineTo(midX + diamondHalfW, midY)
            lineTo(midX, midY + diamondHalfH)
            lineTo(midX - diamondHalfW, midY)
            close()
        }
        drawPath(path = diamondPath, color = diamondColor)
    }
}

/**
 * Draws subtle royal L-shaped antique gold filigree corner accents inside a bordered card or Parchi.
 */
fun DrawScope.drawGoldCornerFiligree(
    color: Color = HeritageGold,
    insetPx: Float = 8.dp.toPx(),
    armLengthPx: Float = 16.dp.toPx(),
    strokeWidthPx: Float = 1.6.dp.toPx()
) {
    val w = size.width
    val h = size.height
    val stroke = Stroke(width = strokeWidthPx)

    // Top-left
    val tl = Path().apply {
        moveTo(insetPx, insetPx + armLengthPx)
        lineTo(insetPx, insetPx)
        lineTo(insetPx + armLengthPx, insetPx)
    }
    drawPath(tl, color = color, style = stroke)

    // Top-right
    val tr = Path().apply {
        moveTo(w - insetPx - armLengthPx, insetPx)
        lineTo(w - insetPx, insetPx)
        lineTo(w - insetPx, insetPx + armLengthPx)
    }
    drawPath(tr, color = color, style = stroke)

    // Bottom-left
    val bl = Path().apply {
        moveTo(insetPx, h - insetPx - armLengthPx)
        lineTo(insetPx, h - insetPx)
        lineTo(insetPx + armLengthPx, h - insetPx)
    }
    drawPath(bl, color = color, style = stroke)

    // Bottom-right
    val br = Path().apply {
        moveTo(w - insetPx - armLengthPx, h - insetPx)
        lineTo(w - insetPx, h - insetPx)
        lineTo(w - insetPx, h - insetPx - armLengthPx)
    }
    drawPath(br, color = color, style = stroke)

    // Subtle corner dots
    val dotOffset = insetPx + 4.dp.toPx()
    val dotRadius = 1.4.dp.toPx()
    drawCircle(color, dotRadius, Offset(dotOffset, dotOffset))
    drawCircle(color, dotRadius, Offset(w - dotOffset, dotOffset))
    drawCircle(color, dotRadius, Offset(dotOffset, h - dotOffset))
    drawCircle(color, dotRadius, Offset(w - dotOffset, h - dotOffset))
}
