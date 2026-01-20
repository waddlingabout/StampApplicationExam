package se.waddlingabout.stamps.data.repository

import android.content.Context
import android.util.Log
import okhttp3.OkHttpClient
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import se.waddlingabout.stamps.data.TokenProvider
import se.waddlingabout.stamps.data.TokenStorage
import se.waddlingabout.stamps.data.model.remote.RegisterRequest
import se.waddlingabout.stamps.data.enums.RegisterSuccess
import se.waddlingabout.stamps.data.model.Stamp
import se.waddlingabout.stamps.data.remote.api.AuthInterceptor
import se.waddlingabout.stamps.data.remote.api.StampApi

/**
 * The repository for all things stamps, and the SSOT for stamps in the application.
 * Takes a [context] in order to create the token storage used for authentication.
 */
class StampRepository (context: Context) {
    private val stampApi: StampApi
    private val TAG = "STAMPREPO"

    init {
        val tokenStorage = TokenStorage(context)
        val tokenProvider = TokenProvider(tokenStorage)

        // A special client for injecting auth in api calls where it is marked
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenProvider))
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://stamps.waddle.me/api/")
            .client(okHttpClient)
            // Using moshi for json
            .addConverterFactory(MoshiConverterFactory.create())
            .build()

        // the api for this repository
        stampApi = retrofit.create(StampApi::class.java)
    }

    /**
     * Get a stamp via its [stampId].
     * Returns a stamp or throws an error
     */
    suspend fun getStampFromId (stampId: Int): Stamp {

        val response = stampApi.getStampById(stampId)
        if(response.isSuccessful) {
            Log.d(TAG, "Got Stamp data!")
        } else {
            Log.d(TAG, "Didn't get user data: HTTP ${response.code()}. Message: ${response.message()}")
        }
        // Return a stamp or crash
        if(response.body() != null){
            return response.body()!!
        } else {
            throw Exception("Couldn't retrieve stamp.")
        }
    }

    /**
     * Register stamp with id [stampId] to user with id [userId].
     * Pass along the user's location as [lat], [lon].
     *
     * Return a RegisterSuccess enum depending on what the server says.
     *  User too far from stamp? : RegisterSuccess.NotClose
     *  User already has the stamp? : RegisterSuccess.AlreadyHas
     *  Success? : RegisterSuccess.Success
     *  Error? : RegisterSuccess.Unknown
     */
    suspend fun registerStamp(stampId: Int, userId: Int, lat: Double, lon: Double): RegisterSuccess {
        val request = RegisterRequest(stampId = stampId, userId = userId, lat, lon)

        val response = stampApi.register(request)

        if(!response.isSuccessful) {

            val errorBody = response.errorBody()?.string()
            var errorMessage = "Unknown error"

            errorBody?.let {
                try {
                    val json = JSONObject(it)
                    errorMessage = json.getString("message")
                } catch (e: JSONException) {
                    Log.d(TAG, "registerStamp: Unexpected error when handling json. \nError: $e")
                }
            }

            return when (errorMessage) {
                "User not close enough to stamp" -> RegisterSuccess.NotClose
                "User already has this stamp." -> RegisterSuccess.AlreadyHas
                else -> RegisterSuccess.Unknown
            }
        }

        return RegisterSuccess.Success
    }


    /**
     * Get the stamps that user with id [userId] has collected so far.
     */
    suspend fun getCollection(userId: Int): List<Stamp> {

        var collection = emptyList<Stamp>()

        val response = stampApi.getCollection(userId)

        if(response.isSuccessful) {
            Log.d(TAG, "Getting user collection!")
            collection = response.body() ?: emptyList()
        } else {
            Log.d(TAG, "Didn't get to collect user collection: HTTP ${response.code()}. Message: ${response.message()}")

        }
        Log.d(TAG, "${collection.size}")
        return collection

    }
}