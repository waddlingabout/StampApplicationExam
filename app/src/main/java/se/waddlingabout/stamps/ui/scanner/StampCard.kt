package se.waddlingabout.stamps.ui.scanner

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import se.waddlingabout.stamps.data.model.Stamp
import se.waddlingabout.stamps.ui.util.SvgPainter
import se.waddlingabout.stamps.viewmodel.ScannerViewModel

/**
 * A card for displaying a [stamp]
 */
@Composable
fun StampCard(
    stamp: Stamp,
    onDismissRequest: () -> Unit,
    saveStamp: () -> Unit
) {

    val scrollState = rememberScrollState()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.9f)
            .clip(RoundedCornerShape(16.dp))
            .shadow(elevation = 40.dp)
            .background(color = MaterialTheme.colorScheme.surface),
        colors = CardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            disabledContentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ){
            // Exit button
            Row{
                IconButton(
                    modifier = Modifier.padding(25.dp),
                    onClick = {
                        onDismissRequest()
                    }){
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cancel",
                    )
                }
            }
            Row{
                // Stamp image
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .sizeIn(
                            minWidth = 64.dp,
                            minHeight = 64.dp,
                            maxWidth = 500.dp,
                            maxHeight = 500.dp
                        )
                        .padding(12.dp)
                        .background(
                            // Give icon a white background if we're in darkmode
                            color =  if (isSystemInDarkTheme()) MaterialTheme.colorScheme.inverseSurface else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp)
                        )
                ) {
                    SvgPainter(
                        svg = stamp.icon,
                        description = "An image of a ink stamp named: ${stamp.name}",
                        thumb=false,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Title
            Row(
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(25.dp),
                horizontalArrangement = Arrangement.Start
            ){
                Column {
                    Text(
                        style = MaterialTheme.typography.headlineMedium,
                        text = stamp.name
                    )
                    HorizontalDivider()
                    Text(
                        text = stamp.description
                    )
                }

            }
            // Collect Button
            Row{
                IconButton(
                    onClick = {
                        saveStamp()
                    }
                ){
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = "Save to collection",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.rotate(90f).size(50.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))


        }
    }
}