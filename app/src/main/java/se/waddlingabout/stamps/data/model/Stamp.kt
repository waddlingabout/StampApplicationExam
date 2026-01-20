package se.waddlingabout.stamps.data.model

import com.squareup.moshi.JsonClass
import se.waddlingabout.stamps.data.model.remote.LocationGeoJSON
import se.waddlingabout.stamps.data.model.remote.StampDate

@JsonClass(generateAdapter = true)
data class Stamp(
    val stampId: Int,
    val name: String,
    val locationGeoJSON: LocationGeoJSON,
    val description: String,
    val qrcode: String,
    val icon: String,
    val user_stamp: StampDate?
)
