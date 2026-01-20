package se.waddlingabout.stamps.ui.user


import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import se.waddlingabout.stamps.data.enums.AccountFieldType
import se.waddlingabout.stamps.data.enums.EditState
import se.waddlingabout.stamps.ui.Navbar
import se.waddlingabout.stamps.ui.util.LoadingOverlay
import se.waddlingabout.stamps.viewmodel.UserViewModel
import kotlin.math.roundToInt

/**
 * The account/user screen
 * [navController] for navbar
 * [userViewModel] for logic
 */
@Composable
fun UserScreen(
    navController: NavController, userViewModel: UserViewModel
) {
    val user by userViewModel.user.collectAsState()


    var showLogoutDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    val editState by userViewModel.editState.collectAsState()

    // Variables for animating a paper being tossed onto the screen
    val screenWidth = LocalWindowInfo.current.containerSize.width
    val offsetX = remember { Animatable((-screenWidth.toFloat())) }
    val rotation = remember { Animatable(-30f) }

    LaunchedEffect(Unit) {
        // User data retrieval
        userViewModel.getUser()

        // Actually animating the values, the animation is really just changing variables
        // on another thread, and reading them as state so we constantly redraw until its done.
        // A lot like css animation
        launch {
            offsetX.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
            )
        }

        launch {
            rotation.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
            )
        }
    }

    // Content
    Scaffold(
        bottomBar = {
            Navbar(navController)
        }) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding), contentAlignment = Alignment.TopCenter
        ) {
            // Draw binder paper background
            BinderPaper(
                modifier = Modifier
                    .fillMaxHeight(0.8f)
                    .fillMaxWidth(0.9f)
                    .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                    .graphicsLayer {
                        rotationZ = rotation.value
                        clip = true
                    })
            // Draw content on the binder paper
            Column(
                modifier = Modifier
                    .fillMaxHeight(0.8f)
                    .fillMaxWidth(0.9f)
                    .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                    .graphicsLayer {
                        rotationZ = rotation.value
                        clip = true
                    }
                    .padding(50.dp)
                    .verticalScroll(scrollState),
            ) {
                // Title row
                Row {
                    Column {
                        Text(
                            text = "ACCOUNT INFORMATION",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
                // Following is a bunch of AccountFieldEdits, hover them to read what they're about
                AccountFieldEdit(
                    field = AccountFieldType.Name,
                    placeholder = user?.name ?: "",
                    saveChanges = { field, newValue ->
                        userViewModel.editUser(field, newValue)
                    })
                AccountFieldEdit(
                    field = AccountFieldType.Email,
                    placeholder = user?.email ?: "",
                    saveChanges = { field, newValue ->
                        userViewModel.editUser(field, newValue)
                    })
                AccountFieldEdit(
                    field = AccountFieldType.Description,
                    placeholder = user?.description ?: "",
                    saveChanges = { field, newValue ->
                        userViewModel.editUser(field, newValue)
                    })
                AccountFieldEdit(
                    field = AccountFieldType.Password,
                    placeholder = "**********",
                    saveChanges = { field, newValue ->
                        userViewModel.editUser(field, newValue)
                    })
            }

            // Logout button
            Button(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(25.dp),
                onClick = { showLogoutDialog = true }) {
                Text(
                    text = "LOGOUT", style = MaterialTheme.typography.headlineMedium
                )
            }
            // Dialog for logout
            if (showLogoutDialog) {
                AlertDialog(
                    onDismissRequest = { showLogoutDialog = false },
                    title = { Text("Confirm Logout") },
                    text = { Text("Are you sure you want to log out?") },
                    confirmButton = {
                        TextButton(onClick = {
                            showLogoutDialog = false
                            userViewModel.logout()
                        }) {
                            Text("Yes")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showLogoutDialog = false }) {
                            Text("Cancel")
                        }
                    })
            }
        }
    }

    // Showing error when error has happened to let user know that the changes didn't go through
    if (editState == EditState.Error) {
        AlertDialog(
            onDismissRequest = {
            userViewModel.logout()
        },
            title = { Text("ERROR") },
            text = { Text("We encountered an error processing your account details. You are being automatically logged out.") },
            confirmButton = {
                TextButton(onClick = {
                    userViewModel.logout()
                }) {
                    Text("I Understand.")
                }
            })
    }
    LoadingOverlay(editState == EditState.Loading)
}


