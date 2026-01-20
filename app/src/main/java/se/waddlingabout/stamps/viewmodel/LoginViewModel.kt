package se.waddlingabout.stamps.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import se.waddlingabout.stamps.data.TokenStorage
import se.waddlingabout.stamps.data.enums.LoginState
import se.waddlingabout.stamps.data.repository.AuthRepository

/**
 * the viewmodel for the login logic
 */
class LoginViewModel(
    private val authRepository: AuthRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    val TAG: String = "LOGINVM"


    // The ui uses this for status updates and loading screens tied to login
    private val _loginState = MutableStateFlow(LoginState.Ideal)
    val loginState: StateFlow<LoginState> get() = _loginState

    // The login function, with appropriate loginState changes as well
    fun login(name: String, password: String) {
        viewModelScope.launch {
            try {
                _loginState.value = LoginState.Loading
                val success = authRepository.login(name, password)

                if(success) {
                    // Log.d(TAG, "Logged in successfully: HTTP ${response.code()}")
                } else {
                    _loginState.value = LoginState.Failure
                }
            } catch (e: Exception) {
                Log.d(TAG, "Error logging in user: ", e)
                _loginState.value = LoginState.Error
            }
        }
    }

    fun clearLoginState() {
        _loginState.value = LoginState.Ideal
    }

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
                modelClass: Class<T>,
                extras: CreationExtras
            ): T {
                // Get the context
                val context = checkNotNull(extras[APPLICATION_KEY] as? Context)
                // Get the statehandle thingy from the magical land of extras
                val savedStateHandle = extras.createSavedStateHandle()
                // make the tokenstorage
                val tokenStorage = TokenStorage(context)
                val authRepository = AuthRepository(tokenStorage)


                return LoginViewModel(authRepository, savedStateHandle) as T
            }
        }
    }
}