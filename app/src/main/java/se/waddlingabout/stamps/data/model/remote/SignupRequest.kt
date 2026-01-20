package se.waddlingabout.stamps.data.model.remote

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SignupRequest(
    val name: String,
    val email: String,
    val password: String
)
