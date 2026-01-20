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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import se.waddlingabout.stamps.data.TokenProvider
import se.waddlingabout.stamps.data.TokenStorage
import se.waddlingabout.stamps.data.enums.RegisterSuccess
import se.waddlingabout.stamps.data.enums.RegisterState
import se.waddlingabout.stamps.data.model.Stamp
import se.waddlingabout.stamps.data.repository.AccountRepository
import se.waddlingabout.stamps.data.repository.StampRepository
import se.waddlingabout.stamps.ui.util.LocationGetter

/**
 * The viewmodel for the logic behind the scanner UI
 */
class ScannerViewModel(
    private val stampRepository: StampRepository,
    savedStateHandle: SavedStateHandle,
    val userId: Int,
    private val location: LocationGetter
): ViewModel() {

    private val TAG = "SCANNERVM"

    // The UI uses this to display loading screens etc coupled to registering a stamp
    private val _registerState = MutableStateFlow<RegisterState>(RegisterState.Ideal)
    val registerState: StateFlow<RegisterState> get() = _registerState

    // A stamp? stateflow that when not null displays a stamp dialog card for the user to peruse
    private val _stamp = MutableStateFlow<Stamp?>(null)
    val stamp: StateFlow<Stamp?> get() = _stamp

    // The message displayed at the bottom of the overlay on the camera feed
    private val initMessage = "Scan STAMP QR Code"
    private val _message = MutableStateFlow<String>(initMessage)
    val message: StateFlow<String> get() = _message

    /**
     * Check if a [qrCode] is valid for this app
     */
    fun checkCode(qrCode: String) {
        try{
            val pattern = Regex("""https:\/\/stamps\.app\.waddle\.me\/api\/stamps\?(\d+)""")
            val match = pattern.find(qrCode)

            if (match != null) {
                _message.value = "Loading STAMP"

                val stampId = match.groupValues[1]

                val stampIdInt = stampId.toInt()

                updateStamp(stampIdInt)

                viewModelScope.launch {
                    delay(3000)
                    _message.value = initMessage
                }

            } else {
                throw Exception("Invalid QR-Code")
            }
        } catch (e: Exception) {
            _message.value = "${e.message}"
            viewModelScope.launch {
                delay(3000)
                _message.value = initMessage
            }
        }
    }


    /**
     * Load a stamp from the server
     */
    fun updateStamp (stampId: Int) {
        viewModelScope.launch {
            val newStamp = stampRepository.getStampFromId(stampId)
            _stamp.value = newStamp
        }
    }

    fun clearStamp(){
        _stamp.value = null
    }

    /**
     * Register a stamp with id [stampId] to the current [userId].
     * Updates registerstate accordingly to show the user where in the process we are.
     */
    fun registerStamp(stampId: Int, userId: Int){
        try{
            _registerState.value = RegisterState.Loading
            location.getCurrentLocation({pos ->
                viewModelScope.launch {
                    _registerState.value = RegisterState.Loading
                    val registerSuccess = stampRepository.registerStamp(
                        stampId,
                        userId,
                        lat = pos.first,
                        lon = pos.second
                        )
                    when (registerSuccess) {
                        RegisterSuccess.Success -> _registerState.value = RegisterState.Success
                        RegisterSuccess.NotClose -> _registerState.value = RegisterState.NotClose
                        RegisterSuccess.AlreadyHas -> _registerState.value = RegisterState.AlreadyHas
                        RegisterSuccess.Unknown -> _registerState.value = RegisterState.Error
                    }
                    Log.d(TAG, "$registerSuccess")
                }
            })

        } catch (e: Exception) {
            Log.d(TAG, "registerStamp: Error when register stamp. \nError: $e")
            _registerState.value = RegisterState.Error
        }
    }

    fun clearRegisterState() {
        _registerState.value = RegisterState.Ideal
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

                val stampRepository = StampRepository(context)
                val accountRepository = AccountRepository(context)
                val userId = accountRepository.getUserId()

                val location = LocationGetter(context)


                return ScannerViewModel(stampRepository, savedStateHandle, userId, location) as T
            }
        }
    }
}


//
//    }
