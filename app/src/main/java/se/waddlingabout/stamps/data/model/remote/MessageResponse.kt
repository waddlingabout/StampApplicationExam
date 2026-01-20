package se.waddlingabout.stamps.data.model.remote

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MessageResponse(
    val message: String
)
