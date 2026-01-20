package se.waddlingabout.stamps.data.repository

import android.content.Context
import android.util.Log
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import se.waddlingabout.stamps.data.TokenProvider
import se.waddlingabout.stamps.data.TokenStorage
import se.waddlingabout.stamps.data.model.remote.LoginRequest
import se.waddlingabout.stamps.data.model.remote.LoginResponse
import se.waddlingabout.stamps.data.model.remote.SignupRequest
import se.waddlingabout.stamps.data.model.User
import se.waddlingabout.stamps.data.remote.api.AccountApi
import se.waddlingabout.stamps.data.remote.api.AuthInterceptor

/**
 * The repository for account handling. SSOT for all things users in this app.
 * It needs a [context] to create the token storage it requires to access access tokens.
 */
class AccountRepository(context: Context) {
    private val accountApi: AccountApi
    private val tokenStorage = TokenStorage(context)
    private val tokenProvider = TokenProvider(tokenStorage)
    private val TAG = "ACCOUNTREPO"

    // Nugget of wisdom that appeared when planning this:
    // DON'T PASS THE USER ID in here. The viewmodel should handle the userId insertion.
    // Why? What if in the future we want to be able to look at friend's profiles?
    // Then this is much easier to edit and to reuse even for getting that data from the api

    init {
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
        accountApi = retrofit.create(AccountApi::class.java)
    }

    /**
     * Takes a [username], [email], and [password].
     * If the server could successfully create the account we return true, else false.
     */
    suspend fun signup(username: String, email: String, password: String): Boolean {
        val signupReq = SignupRequest(username, email, password)
        val signupRes =  accountApi.signup(signupReq)
        if (signupRes.isSuccessful) {
            //Log.d(TAG, "Created account Successfully. HTTP ${signupRes.code()}")
        } else {
            //Log.d(TAG, "Could not create account. HTTP ${signupRes.code()}")
            return false
        }
        return true
    }

    /**
     *  A function to get the userId
     */
    fun getUserId():Int{
        return tokenProvider.getUserId()
    }

    /**
     * Sends a request to the server to retrieve the user where id=[userId].
     * Either returns the user or throws an exception!
     */
    suspend fun getUser(userId: Int): User {
        val getUserRes = accountApi.getUser(userId)
        if(getUserRes.isSuccessful) {
            // LOG.d(TAG, "Got User data!")
        } else {
            Log.d(TAG, "Didn't get user data: HTTP ${getUserRes.code()}. Message: ${getUserRes.message()}")
        }
        // Return a user or null
        if(getUserRes.body() != null){
            return getUserRes.body()!!
        } else {
            throw Exception("Couldn't retrieve user.")
        }

    }

    /**
     * Updates the user where id=[userId]. The provided [field] and [textVal] is mapped to
     * each other and sent to the server to update the user's given field.
     * The server is badly designed here, since if a field that doesn't exist is submitted then
     * it will send an http 200 OK response...
     */
    suspend fun updateUser(userId: Int, field: String, textVal: String): Boolean {
        try {
            val body = mapOf(field to textVal)

            val response = accountApi.updateUser(userId, body)

            if( response.isSuccessful) {
                Log.e(TAG, "Success update user: ${response.code()}")
                return true
            }
            else{
                Log.e(TAG, "Failed to update user: ${response.code()}")
                return false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error updating user", e)
            return false
        }

    }

    /**
     * Logging out the user is as simple as removing the token from storage.
     * No token = no business.
     */
    suspend fun logout() {
        tokenStorage.removeToken()
    }

}