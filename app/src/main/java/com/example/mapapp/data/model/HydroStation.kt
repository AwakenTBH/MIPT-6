package com.example.mapapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class HydroStationDto(
    val code: String,
    val name: String,
    val waterBody: String? = null,
    val coordinates: CoordinatesDto? = null
)

@Serializable
data class CoordinatesDto(
    val latitude: Double? = null,
    val longitude: Double? = null
)

data class HydroStation(
    val code: String,
    val name: String,
    val waterBody: String,
    val latitude: Double,
    val longitude: Double
)

fun HydroStationDto.toDomainOrNull(): HydroStation? {
    val lat = coordinates?.latitude ?: return null
    val lng = coordinates.longitude ?: return null
    return HydroStation(
        code = code,
        name = name.trim(),
        waterBody = waterBody?.trim()?.takeIf { it.isNotEmpty() } ?: "Unknown",
        latitude = lat,
        longitude = lng
    )
}
