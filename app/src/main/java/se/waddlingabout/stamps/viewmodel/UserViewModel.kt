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
import se.waddlingabout.stamps.data.TokenProvider
import se.waddlingabout.stamps.data.TokenStorage
import se.waddlingabout.stamps.data.enums.AccountFieldType
import se.waddlingabout.stamps.data.enums.EditState
import se.waddlingabout.stamps.data.model.User
import se.waddlingabout.stamps.data.repository.AccountRepository

/**
 * Logic for the user screen
 */
class UserViewModel(
    private val accountRepository: AccountRepository,
    private val savedStateHandle: SavedStateHandle,
    private val userId: Int
) : ViewModel() {

    private val TAG = "USERVM"

    // UI uses this to tell the user about whether their changes went through or not
    private val _editState = MutableStateFlow<EditState>(EditState.Ideal)
    val editState: StateFlow<EditState> get() = _editState

    // The user in question
    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> get() = _user

    init {
        getUser()
    }

    /**
     * Retrieves current user from the server
     */
    fun getUser() {
        _editState.value = EditState.Loading
        viewModelScope.launch {
            try {
                val userData = accountRepository.getUser(userId)

                _user.value = userData
                _user.value?.let {
                    _editState.value = EditState.Ideal
                } ?: {
                    throw Exception("Retrieved a null user")
                }
            } catch (e: Exception) {
                Log.d(TAG, "Error when getting user: ${e.message}")
                _editState.value = EditState.Error
            }
        }
    }


    /**
     * Tells the repository to update the [field] of the current user with the value of [textVal]
     */
    fun editUser(field: AccountFieldType, textVal: String) {
        viewModelScope.launch {
            try {
                _editState.value = EditState.Loading

                val fieldStr = when (field) {
                    AccountFieldType.Name -> "name"
                    AccountFieldType.Email -> "email"
                    AccountFieldType.Description -> "description"
                    AccountFieldType.Password -> "password"
                }
                // Why send a request when the value is the same as it already is.
                // No updating is happening here
                if (when (field) {
                        AccountFieldType.Name -> _user.value?.name != textVal
                        AccountFieldType.Email -> _user.value?.email != textVal
                        AccountFieldType.Description -> _user.value?.description != textVal
                        AccountFieldType.Password -> true
                    }
                ) {

                    val updateSuccess = accountRepository.updateUser(userId, fieldStr, textVal)
                    if (updateSuccess) {
                        getUser()
                    } else {
                        throw Exception("Couldn't Update User")
                    }

                } else {
                    _editState.value = EditState.Ideal
                }


            } catch (e: Exception) {
                _editState.value = EditState.Error
                Log.d(TAG, "Error updating user: ${e.message}")
            }
        }
    }

    /**
     * Tell the repository to log the user out
     */
    fun logout() {
        viewModelScope.launch {
            try {
                accountRepository.logout()
                _user.value = null
            } catch (e: Exception) {
                Log.d(TAG, "Error logging user out: ${e.message}")
            }
        }
    }


    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            // make the compiler shut up
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>, extras: CreationExtras
            ): T {
                // Get the context
                val context = checkNotNull(extras[APPLICATION_KEY] as? Context)
                // Get the stateHandle thingy from the magical land of extras
                val savedStateHandle = extras.createSavedStateHandle()

                val accountRepository = AccountRepository(context)

                val userId = accountRepository.getUserId()
                Log.d("USERVM", "$userId")

                return UserViewModel(accountRepository, savedStateHandle, userId) as T
            }
        }
    }
}