package se.waddlingabout.stamps.ui.util

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * A spinny thing on a black background,displayed if [isLoading] is true.
 *
 * Usage: have a state of an enum class, and do like
 *
 *      LoadingOverlay(enumState == EnumState.Loading, "This is an example")
 *
 * to have a loading screen. Be sure to have something that changes the enum state after it is
 * set to loading. A suggestion is a structure like this:
 *
 *      suspend fun remoteData(){
 *          enumState.value = EnumState.Loading
 *          remoteApiCall() // Suspending function call
 *          enumState.value = EnumState.Success
 *      }
 *
 * Optional [message] can be displayed above the spinner (Fun fact: it's actually called a throbber
 * but that word is disgusting.)
 */
@Composable
fun LoadingOverlay(
    isLoading: Boolean,
    message: String? = null
) {
    if (isLoading) {
        // Use a full-screen Box on top of everything
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable(enabled = false) {} // block interactions
        ) {
            Column (
                modifier = Modifier.align(Alignment.Center),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ){
                if(message != null) {
                    Text(message, color= MaterialTheme.colorScheme.tertiary)
                    Spacer(modifier = Modifier.height(16.dp))
                }
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.tertiary
                )
            }

        }
    }
}