package se.waddlingabout.stamps.ui.scanner


import android.util.Log
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.window.Dialog
import se.waddlingabout.stamps.data.enums.RegisterState
import se.waddlingabout.stamps.data.model.Stamp
import se.waddlingabout.stamps.viewmodel.ScannerViewModel

/**
 * A dialog that primarly displays a [stamp] as a card,
 * but also shows popups telling the user about if they could register the stamp or not
 */
@Composable
fun StampDialog(
    stamp: Stamp,
    scannerViewModel: ScannerViewModel,
    onDismissRequest: () -> Unit,
    saveStamp: () -> Unit,
    gotoCollection: () -> Unit
) {
    Dialog(onDismissRequest = onDismissRequest) {
        // Register state
        val registerState by scannerViewModel.registerState.collectAsState()


        when (registerState){
            // No register in progress = Show stamp
            RegisterState.Ideal -> {StampCard(stamp, onDismissRequest, saveStamp)}
            // Dialog if user already has a stamp
            RegisterState.AlreadyHas -> {AlertDialog(
                onDismissRequest = { scannerViewModel.clearRegisterState() },
                title = { Text("You have already collected this stamp!") },
                text = { Text("You can't collect it twice...") },
                confirmButton = {
                    TextButton(onClick = {
                        scannerViewModel.clearRegisterState()
                        scannerViewModel.clearStamp()
                    }) {
                        Text("I understand")
                    }
                }
            )}
            //Dialog if the user is too far away from the stamp
            RegisterState.NotClose -> {AlertDialog(
                onDismissRequest = { scannerViewModel.clearRegisterState() },
                title = { Text("You are too far away from this stamp!") },
                text = { Text("Are you sure you are at the right location? \nContact the distributor if you believe this to be an error.") },
                confirmButton = {
                    TextButton(onClick = {
                        scannerViewModel.clearRegisterState()
                        scannerViewModel.clearStamp()
                    }) {
                        Text("I understand")
                    }
                }
            )}
            // Loading? Handled in the scanner screen with an overlay
            RegisterState.Loading -> { /* This is handled in the scanner screen */ }
            // Error message dialog
            RegisterState.Error -> {AlertDialog(
                onDismissRequest = { scannerViewModel.clearRegisterState() },
                title = { Text("There was an error.") },
                text = { Text("You encountered a rare unexpected error when collecting this stamp, wonder what it could be?") },
                confirmButton = {
                    TextButton(onClick = {
                        scannerViewModel.clearRegisterState()
                        scannerViewModel.clearStamp()
                    }) {
                        Text("Ok")
                    }
                }
            )}
            // Redirect on stamp registration success! So the user can view the pretty stamps
            RegisterState.Success -> {
                Log.d("STAMPVM", "Success")
                gotoCollection()
            }
        }
    }
}
