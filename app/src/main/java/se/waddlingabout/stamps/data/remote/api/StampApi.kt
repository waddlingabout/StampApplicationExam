package se.waddlingabout.stamps.data.remote.api
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import se.waddlingabout.stamps.data.model.remote.RegisterRequest
import se.waddlingabout.stamps.data.model.Stamp

/**
 * The interface for dealing with stamps
 */
interface StampApi {

    /**
     * Get a stamp by Id. Returns a stamp wrapped in a response.
     */
    @InjectAuth
    @GET("stamps/{stampId}")
    suspend fun getStampById (
        @Path("stampId") stampId: Int
    ): Response<Stamp>

    /**
     * Registering a stamp to a user.
     */
    @InjectAuth
    @POST("users/register/")
    suspend fun register(@Body postRequest: RegisterRequest): Response<Unit>

    /**
     * Retrieves a list of Stamps.
     */
    @InjectAuth
    @GET("stamps/user/{userId}")
    suspend fun getCollection(
        @Path("userId") userId: Int
    ): Response<List<Stamp>>


}

