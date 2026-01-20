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
import se.waddlingabout.stamps.data.TokenProvider
import se.waddlingabout.stamps.data.TokenStorage
import se.waddlingabout.stamps.data.model.Stamp
import se.waddlingabout.stamps.data.repository.AccountRepository
import se.waddlingabout.stamps.data.repository.StampRepository

/**
 * The view model for the collection
 */
class CollectionViewModel(
    private val stampRepository: StampRepository,
    savedStateHandle: SavedStateHandle,
    private val userId: Int
) : ViewModel() {
    private val TAG = "COLLECTIONVM"

    // A stamp? flow, that the ui uses to display a dialog/card with more info about the stamp
    private val _stamp = MutableStateFlow<Stamp?>(null)
    val stamp: StateFlow<Stamp?> get() = _stamp

    // The list of stamps
    private val _stampCollection = MutableStateFlow<List<Stamp>>(emptyList())
    val stampCollection: StateFlow<List<Stamp>> get() = _stampCollection

    init {
        refreshCollection()
        clearStamp()
    }

    fun refreshCollection() {
        viewModelScope.launch {
            _stampCollection.value = stampRepository.getCollection(userId)
        }
    }

    fun updateStamp(stamp: Stamp) {
        _stamp.value = stamp
    }

    fun clearStamp() {
        _stamp.value = null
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
                // Get the statehandle thingy from the magical land of extras
                val savedStateHandle = extras.createSavedStateHandle()

                val stampRepository = StampRepository(context)
                val accountRepository = AccountRepository(context)
                val userId = accountRepository.getUserId()


                return CollectionViewModel(stampRepository, savedStateHandle, userId) as T
            }
        }
    }
}