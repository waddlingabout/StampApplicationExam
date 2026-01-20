package se.waddlingabout.stamps.data.model

import kotlinx.serialization.Serializable

@Serializable
data class JwtPayload(
    val id: Int? = null,
    val role: String? = null,
    val iat: Long? = null,
    val exp: Long? = null
)
