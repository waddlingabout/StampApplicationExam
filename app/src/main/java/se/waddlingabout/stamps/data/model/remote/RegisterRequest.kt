package se.waddlingabout.stamps.data.model.remote

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class RegisterRequest (
    val stampId: Int,
    val userId: Int,
    val latitude: Double,
    val longitude: Double
)
