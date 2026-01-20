package se.waddlingabout.stamps.data.model.remote

import com.squareup.moshi.JsonClass


@JsonClass(generateAdapter = true)
data class LocationGeoJSON(
    val type: String,
    val coordinates: List<Double>
)
