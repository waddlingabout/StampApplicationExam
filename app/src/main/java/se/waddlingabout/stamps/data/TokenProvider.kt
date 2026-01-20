package se.waddlingabout.stamps.data

import android.util.Base64
import android.util.Log
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import se.waddlingabout.stamps.data.model.JwtPayload

/**
 * A class for getting tokens from the tokenstorage
 * Uses the [tokenStorage] to get tokens
 */
class TokenProvider(private val tokenStorage: TokenStorage) {

    /**
     * Get token the fancy way
     * also handle async await shenanigans in interceptors via runBlocking
     */
    operator fun invoke(): String? = runBlocking {
        tokenStorage.tokenFlow.firstOrNull()
    }

    /**
     * Retrieves the userId from a token
     */
    fun getUserId(): Int {
        try {
            val token = invoke() ?: throw Exception("No token")
            val parts = token.split(".")
            if (parts.size != 3) throw Exception("Bad token")

            val payloadJson = String(Base64.decode(parts[1], Base64.URL_SAFE))
            val payload = Json.decodeFromString<JwtPayload>(payloadJson)

            val userId = payload.id ?: throw Exception("Bad token")
            return userId
        } catch (e: Exception) {
            Log.d("TOKEN", "Unexpected error while decoding token: ${e.message}")
            throw Exception("Unexpected error while decoding token.")
        }
    }
}
