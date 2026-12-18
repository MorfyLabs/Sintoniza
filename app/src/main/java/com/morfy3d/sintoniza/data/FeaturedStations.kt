package com.morfy3d.sintoniza.data

/** Rádios fixas do app, que não dependem do catálogo Radio-Browser. */
object FeaturedStations {
    val radioT = RadioStation(
        id = "featured-radiot-maringa",
        name = "Rádio T Maringá",
        streamUrl = "https://ice.fabricahost.com.br/radiotmaringa",
        homepage = "https://www.socialradio.com.br/radio/radiotmaringa",
        favicon = "https://cdn.socialradio.com.br/content/v3/media/0d7aedb9-f8ab-48c3-9571-03f428019abc/a82b56bc22ed4b0334824e00b1f39762109c898cc3909d0cbe131e8637bfdd9e.png",
        country = "Brasil",
        countryCode = "BR",
        state = "Paraná",
        language = "portuguese",
        tags = "pop,variadas",
        codec = "MP3",
        bitrate = 0,
        latitude = -23.4205,
        longitude = -51.9331
    )

    val all = listOf(radioT)

    fun matches(query: String): List<RadioStation> {
        val q = query.trim().lowercase().replace(" ", "")
        if (q.isBlank()) return emptyList()
        return all.filter { it.name.lowercase().replace(" ", "").contains(q) || q.contains("radiot") }
    }
}
