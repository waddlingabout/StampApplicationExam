package se.waddlingabout.stamps.viewmodel

import android.content.Context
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
import se.waddlingabout.stamps.data.model.remote.SignupRequest
import se.waddlingabout.stamps.data.enums.SignupState
import se.waddlingabout.stamps.data.repository.AccountRepository
import se.waddlingabout.stamps.data.repository.AuthRepository

/**
 * Signup logic handler
 */
class SignupViewModel(
    private val accountRepository: AccountRepository,
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val TAG: String = "SIGNUPVM"

    // UI uses this to tell the user about errors etc.
    private val _signupState = MutableStateFlow(SignupState.Ideal)
    val signupState: StateFlow<SignupState> get() = _signupState

    /**
     * Sends a request to the repository to create a user with [username], [email], and [password]
     * Updates state accordingly. On a success, it automatically logs the user in.
     */
    fun createAccount(username: String, email: String, password: String) {

        viewModelScope.launch {
            try {
                _signupState.value = SignupState.Loading
                val signupSuccess = accountRepository.signup(username, email, password)
                if (signupSuccess) {
                    _signupState.value = SignupState.Success
                    authRepository.login(username, password)

                } else {
                    _signupState.value = SignupState.Failure
                }
            } catch (e: Exception) {
                _signupState.value = SignupState.Error
            }
        }
    }
    fun clearSignupState() {
        _signupState.value = SignupState.Ideal
    }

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
                val accountRepository = AccountRepository(context)
                val authRepository = AuthRepository(tokenStorage)


                return SignupViewModel(accountRepository,authRepository, savedStateHandle) as T
            }
        }
    }
}