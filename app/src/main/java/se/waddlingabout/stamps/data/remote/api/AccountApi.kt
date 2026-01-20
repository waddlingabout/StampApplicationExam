package se.waddlingabout.stamps.data.remote.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import se.waddlingabout.stamps.data.model.remote.MessageResponse
import se.waddlingabout.stamps.data.model.remote.SignupRequest
import se.waddlingabout.stamps.data.model.remote.SignupResponse
import se.waddlingabout.stamps.data.model.User

/**
 * The interface for dealing with User data
 */
interface AccountApi {

    /**
     * Creating a user.
     */
    @POST("users/")
    suspend fun signup(@Body postRequest: SignupRequest): Response<SignupResponse>

    /**
     * Getting a user via Id. Returns a potential user object wrapped in a response.
     */
    @InjectAuth
    @GET("users/{userId}")
    suspend fun getUser(
        @Path ("userId") userId: Int
    ): Response<User>

    /**
     * Updating a user by Id. Returns a message.
     */
    @InjectAuth
    @PUT ("users/{userId}")
    suspend fun updateUser(
        @Path ("userId") userId: Int,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<MessageResponse>

    /**
     * Deleting a user via Id. Returns a message.
     */
    @InjectAuth
    @DELETE ("user/{userId}")
    suspend fun deleteUser(
        @Path ("userId") userId: Int
    ): Response<MessageResponse>
}