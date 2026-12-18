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
