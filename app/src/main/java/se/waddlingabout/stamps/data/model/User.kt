package se.waddlingabout.stamps.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class User(
    val userId: Int,
    val name: String,
    val email: String,
    val password:String,
    val description: String?
)
