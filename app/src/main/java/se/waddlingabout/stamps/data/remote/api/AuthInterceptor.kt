package se.waddlingabout.stamps.data.remote.api

import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import retrofit2.Invocation
import se.waddlingabout.stamps.data.TokenProvider

/**
 * An okhttp3 interceptor that injects tokens from the token storage.
 * Requires a [tokenProvider] to provide JWT tokens
 */
class AuthInterceptor(private val tokenProvider: TokenProvider) : Interceptor {
    /**
     * An overriddance of the standard intercept function to inject marked calls with tokens
     *
     */
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        if (request.markedForInjection()) {
            val token = tokenProvider()
            if (!token.isNullOrEmpty()) {
                val newRequest =
                    request.newBuilder().addHeader("Authorization", "Bearer $token").build()
                return chain.proceed(newRequest)
            }
        }

        return chain.proceed(request)
    }

    /**
     * Check if request is annotated with "@InjectAuth" annotation,
     * If annotated, then it's marked for "Authorization" injection
     */
    private fun Request.markedForInjection(): Boolean {
        val invocation = tag(Invocation::class.java)
        return invocation?.method()?.annotations?.any { it is InjectAuth } == true
    }

}