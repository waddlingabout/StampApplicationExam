package se.waddlingabout.stamps.data

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Begone sharedPreferences! WELCOME DATASTORE! Amazing! Store stuff here!
private val Context.dataStore by preferencesDataStore("user_prefs")

/**
 * A class for storing tokens
 *
 * Save tokens via saveToken, remove them with removeToken
 * Get tokens via the TokenProvider!
 *
 * Needs a [context] to connect to the datastore
 */
class TokenStorage(private val context: Context) {

    val TAG = "TOKEN"


    /**
     * A val that holds the key to the datastoreprefrences
     * Companion object because we might need it outside an instance of this class, IE java static
     */
    companion object {
        private val JWT_TOKEN = stringPreferencesKey("jwt_token")
    }

    /**
     * Magical flow of tokens
     *
     * We take a flow from the Datastore entry/preference grabbed via our key
     * https://developer.android.com/topic/libraries/architecture/datastore
     *
     * I'm not sure this is the best way but this auth system is kinda barebones and it works.
     */
    val tokenFlow: Flow<String?> = context.dataStore.data.map { preferences ->
            preferences[JWT_TOKEN]
        }


    /**
     * Saving a string in the datastore under the "jwt_token" key
     */
    suspend fun saveToken(token: String) {
        Log.d("TOKEN", "Saved token: ${token}")
        context.dataStore.edit { preferences ->
            preferences[JWT_TOKEN] = token
        }
        Log.d(TAG, "${TokenProvider(this).getUserId()}")
    }

    /**
     * Remove the saved jwt token
     */
    suspend fun removeToken() {
        Log.d("TOKEN", "removed token")
        context.dataStore.edit { preferences ->
            preferences[JWT_TOKEN] = ""
        }
    }

}