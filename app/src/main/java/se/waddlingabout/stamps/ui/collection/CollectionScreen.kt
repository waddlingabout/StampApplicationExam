package se.waddlingabout.stamps.ui.collection

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import se.waddlingabout.stamps.ui.Navbar
import se.waddlingabout.stamps.viewmodel.CollectionViewModel

/**
 * The screen for the collection of stamps.
 * [navController] for the navbar
 * [collectionViewModel] this screen's viewmodel
 */
@Composable
fun CollectionScreen(navController: NavController, collectionViewModel: CollectionViewModel) {

    // Stamp collection
    val stampCollection by collectionViewModel.stampCollection.collectAsState()
    // A stamp? representing if the user is focusing on a stamp right now
    val stamp by collectionViewModel.stamp.collectAsState()

    // Main content
    Scaffold(
        containerColor = if (isSystemInDarkTheme()) MaterialTheme.colorScheme.surfaceBright else MaterialTheme.colorScheme.tertiaryContainer,
        bottomBar = {
            // Nav bar
            Navbar(navController)
        }) { innerPadding ->
        // Content
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Top
            ) {
                // Tool row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isSystemInDarkTheme()) MaterialTheme.colorScheme.surfaceBright else MaterialTheme.colorScheme.tertiaryContainer)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {

                    Text("Your Stamp Collection")
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        // IDK if there is an easier way to tell the composable to use "secondary" colors
                        colors = ButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            disabledContentColor = MaterialTheme.colorScheme.onSurface,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ), onClick = {
                            collectionViewModel.refreshCollection()
                        }) {
                        Text("Refresh")
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Collection"
                        )
                    }
                }
                // Collection!
                if (stampCollection.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "You don't have any stamps.\n Go out and collect some!")
                    }
                } else {
                    // Lazy since if we have thousands of stamps we are going to lag,
                    // staggered because stamps have different sizes
                    LazyVerticalStaggeredGrid(
                        columns = StaggeredGridCells.Adaptive(minSize = 150.dp),
                        modifier = Modifier.padding(1.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(4.dp)
                    ) {
                        // Populate grid
                        items(stampCollection) { stamp ->
                            StampThumb(
                                stamp = stamp, onClick = { collectionViewModel.updateStamp(stamp) })
                        }
                    }
                }

            }
        }
    }

    // If the user clicks on a stamp we want to show a dialog that is more information about the stamp
    if (stamp != null) {
        StampDialog(
            stamp!!, {
                collectionViewModel.clearStamp()
            })
    }
}