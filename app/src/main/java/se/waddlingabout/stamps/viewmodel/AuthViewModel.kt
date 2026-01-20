package se.waddlingabout.stamps.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import se.waddlingabout.stamps.data.TokenStorage
import se.waddlingabout.stamps.data.enums.AuthState
import se.waddlingabout.stamps.data.repository.AuthRepository

/**
 * A viewmodel that provides one essential feature, the authState.
 */
class AuthViewModel(
    private val tokenStorage: TokenStorage, private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    val TAG: String = "AUTHVM"
    private val repository = AuthRepository(tokenStorage)

    // This is the magic juice
    val authState: StateFlow<AuthState?> = repository.authState.stateIn(
            scope = viewModelScope, started = SharingStarted.Eagerly, initialValue = null
        )


    // This is how the docs does it.
    // https://developer.android.com/topic/libraries/architecture/viewmodel/viewmodel-factories
    // Do I understand it? Not really.
    // Do I think I need it? No clue, but it lets me put my tokenStorage together
    // with the viewmodel so I'm happy. Also didn't have time to look at other solutions
    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            // make the compiler shut up
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>, extras: CreationExtras
            ): T {
                // Get the context
                val context = checkNotNull(extras[APPLICATION_KEY] as? Context)
                // Get the statehandle thingy from the magical land of extras
                val savedStateHandle = extras.createSavedStateHandle()
                // make the tokenstorage
                val tokenStorage = TokenStorage(context)


                return AuthViewModel(tokenStorage, savedStateHandle) as T
            }
        }
    }
}