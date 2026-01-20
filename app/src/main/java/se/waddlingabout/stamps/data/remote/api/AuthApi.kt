package se.waddlingabout.stamps.data.remote.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import se.waddlingabout.stamps.data.model.remote.LoginRequest
import se.waddlingabout.stamps.data.model.remote.LoginResponse

/**
 * The interface for dealing with logins.
 * Separated in case auth becomes more complicated in the future.
 */
interface AuthApi {

    /**
     * Logs the user in!
     */
    @POST("users/login")
    suspend fun login(@Body postRequest: LoginRequest): Response<LoginResponse>
}