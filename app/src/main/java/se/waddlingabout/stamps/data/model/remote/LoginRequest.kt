package se.waddlingabout.stamps.data.model.remote

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LoginRequest(
    val name: String,
    val password: String
)
