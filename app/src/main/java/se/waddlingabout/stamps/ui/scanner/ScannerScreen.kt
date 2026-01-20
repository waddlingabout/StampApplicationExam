package se.waddlingabout.stamps.ui.scanner

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.navigation.NavController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import se.waddlingabout.stamps.data.enums.RegisterState
import se.waddlingabout.stamps.navigation.Screen
import se.waddlingabout.stamps.ui.Navbar
import se.waddlingabout.stamps.ui.util.LoadingOverlay
import se.waddlingabout.stamps.viewmodel.ScannerViewModel

/**
 * Screen for scanning qr codes
 * [navController] for navbar
 * [scannerViewModel] for logic
 */
@OptIn(ExperimentalGetImage::class)
@kotlin.OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ScannerScreen(
    navController: NavController,
    scannerViewModel: ScannerViewModel
) {
    // Permissions
    val permissionStateCamera = rememberPermissionState(Manifest.permission.CAMERA)
    val permissionStateLocation = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    // Eventual scanned stamp
    val stamp by scannerViewModel.stamp.collectAsState()
    // Message about what we are scanning
    val message by scannerViewModel.message.collectAsState()
    // Showing loading screens etc when we are registering a stamp to our user
    val registerState by scannerViewModel.registerState.collectAsState()


    val multiplePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        // We don't use the result and instead handle it with the alert dialog below
    }

    // Ask for permissons if they aren't granted.
    LaunchedEffect(Unit) {
        multiplePermissionLauncher.launch(arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.ACCESS_FINE_LOCATION
        ))
    }

    // Tell the user that they cant really use the app without the permissions
    if(!permissionStateCamera.status.isGranted || !permissionStateLocation.status.isGranted){
        AlertDialog(
            onDismissRequest = { navController.navigate(Screen.Collection.route) },
            title = { Text("Required permissions not granted") },
            text = { Text("We need your location to check if you are close enough to the stamp, " +
                    "and your camera to scan the QR-code. \n" +
                    "Change them in the settings to use the app.") },
            confirmButton = {
                TextButton(onClick = {
                    navController.navigate(Screen.Collection.route)
                }) {
                    Text("I understand")
                }
            }
        )
    }

    // Main content
    Scaffold(
        bottomBar = {
            Navbar(navController)
        }
    ){ innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {

            // The camera
            ScannerView(
                onQrCodeFound = { value ->
                    scannerViewModel.checkCode(value)
                }
            )
            // Overlay scanner text
            Text(
                text = "SCANNER",
                style = MaterialTheme.typography.displayMedium,
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 48.dp)
            )
            // Overlay message text
            Text(
                text = message,
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 48.dp)
            )
        }
    }

    // Stamp dialog if user scans a stamp
    if (stamp != null) {
        StampDialog(
            stamp=stamp!!,
            scannerViewModel=scannerViewModel,
            onDismissRequest = {
                scannerViewModel.clearStamp()
            },
            saveStamp = {
                scannerViewModel.registerStamp(stamp!!.stampId, scannerViewModel.userId)
            },
            gotoCollection = {
                navController.navigate(Screen.Collection.route)
            }
        )

    }

    LoadingOverlay(registerState == RegisterState.Loading)

}

