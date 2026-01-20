package se.waddlingabout.stamps.data.repository

import android.util.Base64
import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import se.waddlingabout.stamps.data.TokenStorage
import se.waddlingabout.stamps.data.enums.AuthState
import se.waddlingabout.stamps.data.model.JwtPayload
import se.waddlingabout.stamps.data.model.remote.LoginRequest
import se.waddlingabout.stamps.data.remote.api.AuthApi

/**
 * Repository for authentication
 * Handles login requests and storing the tokens from logged in users
 * Uses a [tokenStorage] to read and write tokens.
 *
 * Kept separate from the account repo for when it is eventually extended with a
 * token refresher system.
 */
class AuthRepository(private val tokenStorage: TokenStorage) {
    private val accountApi: AuthApi

    init {

        val retrofit = Retrofit.Builder()
            .baseUrl("https://stamps.waddle.me/api/")
            // Using moshi for json
            .addConverterFactory(MoshiConverterFactory.create())
            .build()

        // the api for this repository
        accountApi = retrofit.create(AuthApi::class.java)

    }

    /**
     * Tries to log in the user with [username] and [password].
     * If the server manages to log the user in, the token is saved into the token storage.
     * Only when the token is in the token storage will we return a true, since that's when
     * the user actually can use the fact that they're logged in.
     */
    suspend fun login(username: String, password: String): Boolean {
        val request = LoginRequest(username, password)
        val response = accountApi.login(request)
        if(response.isSuccessful) {
            response.body()?.token?.let { token ->
                tokenStorage.saveToken(token)
                return true
            }
        }
        return false
    }

    /**
     * A flow of tokens!
     */
    val tokenFlow: Flow<String?> = tokenStorage.tokenFlow

    /**
     * authState is a flow of AuthState Enums that change value when we detect changes in the
     * token stored. For example, upon login or logout.
     */
    val authState: Flow<AuthState> = tokenFlow
        .distinctUntilChanged()
        .map { token ->
            when {
                token.isNullOrEmpty() -> AuthState.Unauthenticated
                isTokenExpired(token) -> AuthState.Expired
                else -> AuthState.Authenticated
            }
        }


    /**
     * This function will decode a JWT [token] and check if it is expired.
     * How it works is super simple:
     *     Decode token. ( Take milk out of frige and look for the best-before-date )
     *     Compare the date with the system time. ( Compare today's date with the best-before-date )
     *     Return true if it is expired, false if it is not. ( Tell everyone its safe to drink or not )
     *     If we can't figure out if it is expired we expire it forcibly.
     *      ( We don't take a sip to test if it's expired if we can't find any date... )
     */
    private fun isTokenExpired(token: String): Boolean {
        return try {
            val parts = token.split(".")
            if (parts.size != 3) return true

            val payloadJson = String(Base64.decode(parts[1], Base64.URL_SAFE))
            val payload = Json.decodeFromString<JwtPayload>(payloadJson)

            val exp = payload.exp ?: return true
            val now = System.currentTimeMillis() / 1000
            Log.d("bad", "${now >= exp}")
            now >= exp
        } catch (e: Exception) {
            Log.d("TOKEN", "Token forcibly expired error: ${e.message}")
            true
        }

    }


}