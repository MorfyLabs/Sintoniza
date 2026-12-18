package com.morfy3d.sintoniza.data

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class RadioStation(
    val id: String,
    val name: String,
    val streamUrl: String,
    val homepage: String,
    val favicon: String,
    val country: String,
    val countryCode: String,
    val state: String,
    val language: String,
    val tags: String,
    val codec: String,
    val bitrate: Int,
    val latitude: Double?,
    val longitude: Double?,
    val distanceKm: Double? = null
) {
    val subtitle: String
        get() = listOf(state, country).filter { it.isNotBlank() }.distinct().joinToString(" · ")
            .ifBlank { language.ifBlank { "Rádio online" } }

    val initials: String
        get() = name.trim().split(Regex("\\s+")).take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("").ifBlank { "♪" }

    val genreLabel: String
        get() = tags.split(',').firstOrNull()?.trim()?.replaceFirstChar { it.uppercase() }
            ?.takeIf { it.isNotBlank() } ?: codec.ifBlank { "Ao vivo" }
}

data class RadioCountry(
    val name: String,
    val code: String,
    val stationCount: Int
)

fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val earthRadiusKm = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(dLon / 2) * sin(dLon / 2)
    return earthRadiusKm * 2 * atan2(sqrt(a), sqrt(1 - a))
}

fun formatDistance(distance: Double): String = when {
    distance < 1.0 -> "${(distance * 1000).toInt()} m de você"
    distance < 10.0 -> String.format(java.util.Locale.forLanguageTag("pt-BR"), "%.1f km de você", distance)
    else -> "${distance.toInt()} km de você"
}

fun RadioStation.toJsonString(): String = org.json.JSONObject().apply {
    put("id", id); put("name", name); put("streamUrl", streamUrl); put("homepage", homepage)
    put("favicon", favicon); put("country", country); put("countryCode", countryCode)
    put("state", state); put("language", language); put("tags", tags); put("codec", codec)
    put("bitrate", bitrate)
    latitude?.let { put("latitude", it) }
    longitude?.let { put("longitude", it) }
}.toString()

fun radioStationFromJson(json: String?): RadioStation? {
    if (json.isNullOrBlank()) return null
    return runCatching {
        val o = org.json.JSONObject(json)
        RadioStation(
            id = o.getString("id"), name = o.getString("name"), streamUrl = o.optString("streamUrl"),
            homepage = o.optString("homepage"), favicon = o.optString("favicon"),
            country = o.optString("country"), countryCode = o.optString("countryCode"),
            state = o.optString("state"), language = o.optString("language"), tags = o.optString("tags"),
            codec = o.optString("codec"), bitrate = o.optInt("bitrate"),
            latitude = if (o.has("latitude")) o.getDouble("latitude") else null,
            longitude = if (o.has("longitude")) o.getDouble("longitude") else null
        )
    }.getOrNull()
}
