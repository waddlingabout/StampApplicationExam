package se.waddlingabout.stamps.ui.collection

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import se.waddlingabout.stamps.data.model.Stamp
import se.waddlingabout.stamps.ui.util.SvgPainter

/**
 * Displays just an image of a [stamp], what happens when we click it? [onClick] happens
 */
@Composable
fun StampThumb(
    stamp: Stamp, onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(1.dp)
            .background(if (isSystemInDarkTheme()) MaterialTheme.colorScheme.inverseSurface else MaterialTheme.colorScheme.surface)
            .clickable {
                onClick()
            }, contentAlignment = Alignment.Center
    ) {
        SvgPainter(
            modifier = Modifier.padding(12.dp),
            svg = stamp.icon,
            thumb = true,
            description = "An image of a ink stamp named: ${stamp.name}"
        )
    }
}