package se.waddlingabout.stamps.ui.user

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A fancy paper canvas that looks like a binder paper
 */
@Composable
fun BinderPaper(
    modifier: Modifier = Modifier,
    width: Dp = 300.dp,
    height: Dp = 400.dp,
    dotColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
    pageColor: Color = if(isSystemInDarkTheme()) MaterialTheme.colorScheme.surfaceBright else MaterialTheme.colorScheme.tertiaryContainer,
    holeColor: Color = MaterialTheme.colorScheme.background,
    lineSpacing: Dp = 24.dp,      // vertical spacing between dots
    dotSpacing: Dp = 24.dp,       // horizontal spacing between dots
    dotRadius: Dp = 1.dp,         // size of each dot
    holeRadius: Dp = 6.dp,        // size of each "binder"-hole
    pairSpacingFraction: Float = 0.15f, // distance from middle of binder-hole pairs
    holeGap: Dp = 40.dp // distance between holes in a pair
) {
    Canvas(modifier = modifier.size(width, height)) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val radiusPx = holeRadius.toPx()
        val holeGapPx = holeGap.toPx()
        val dotRadiusPx = dotRadius.toPx()
        val dotSpacingPx = dotSpacing.toPx()
        val edgeOffset = 50f

        // Draw the paper background
        drawRoundRect(
            color = pageColor
        )

        // Draw dotted grid, making a grid via nested while loops - not that complicated
        val spacingPx = lineSpacing.toPx()
        var y = spacingPx + 50f
        while (y < canvasHeight-50f) {
            var x = 100f
            while (x < canvasWidth-50f) {
                drawCircle(
                    color = dotColor,
                    radius = dotRadiusPx,
                    center = Offset(x, y)
                )
                x += dotSpacingPx
            }
            y += spacingPx
        }

        // Difficult part is this, making the binder-holes.
        // Without them it barely looks like a paper though

        // Center
        val centerY = canvasHeight / 2
        // Offset from center
        val pairOffset = canvasHeight * pairSpacingFraction

        // First pair middle location
        val firstPairY = centerY - pairOffset
        // Secon pair middle location
        val secondPairY = centerY + pairOffset

        // List of them
        val pairPositions = listOf(firstPairY, secondPairY)

        // Draw the two pairs
        for (pairY in pairPositions) {
            // Draw first hole of pair - offset by the holeGapPx
            drawCircle(
                color = holeColor,
                radius = radiusPx,
                center = Offset(0 + edgeOffset, pairY - holeGapPx / 2)
            )
            // Draw the second hole
            drawCircle(
                color = holeColor,
                radius = radiusPx,
                center = Offset(0 + edgeOffset, pairY + holeGapPx / 2)
            )
        }
    }
}