package com.morfy3d.sintoniza.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class RadioBrowserRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val mirrors = listOf(
        "https://de1.api.radio-browser.info",
        "https://nl1.api.radio-browser.info",
        "https://all.api.radio-browser.info"
    )

    suspend fun getStations(
        query: String = "",
        countryCode: String = "BR",
        tag: String = "",
        offset: Int = 0,
        limit: Int = 50,
        geoOnly: Boolean = false
    ): List<RadioStation> = withContext(Dispatchers.IO) {
        val params = linkedMapOf<String, String>(
            "limit" to limit.coerceIn(1, 1000).toString(),
            "offset" to offset.coerceAtLeast(0).toString(),
            "hidebroken" to "true",
            "order" to "clickcount",
            "reverse" to "true"
        )
        if (query.isNotBlank()) params["name"] = query.trim()
        if (countryCode.isNotBlank()) params["countrycode"] = countryCode.uppercase()
        if (tag.isNotBlank()) params["tag"] = tag
        if (geoOnly) params["has_geo_info"] = "true"
        tidy(requestArray("/json/stations/search", params))
    }

    suspend fun getGlobalStations(offset: Int = 0, limit: Int = 50): List<RadioStation> =
        withContext(Dispatchers.IO) {
            tidy(requestArray(
                "/json/stations",
                mapOf(
                    "limit" to limit.coerceIn(1, 1000).toString(),
                    "offset" to offset.coerceAtLeast(0).toString(),
                    "hidebroken" to "true",
                    "order" to "clickcount",
                    "reverse" to "true"
                )
            ))
        }

    suspend fun searchEverywhere(query: String, countryCode: String = ""): List<RadioStation> =
        withContext(Dispatchers.IO) {
            val normalized = query.trim()
            if (normalized.isBlank()) return@withContext emptyList()
            val collected = LinkedHashMap<String, RadioStation>()
            val searchFields = listOf("name", "state", "country", "tag", "language")
            for (field in searchFields) {
                val params = linkedMapOf(
                    "limit" to "100",
                    "hidebroken" to "true",
                    "order" to "clickcount",
                    "reverse" to "true",
                    field to normalized
                )
                if (countryCode.isNotBlank()) params["countrycode"] = countryCode
                val items = requestArray("/json/stations/search", params)
                items.forEach { collected.putIfAbsent(it.id, it) }
                if (collected.size >= 100 || (field == "name" && collected.size >= 20)) break
            }
            tidy(collected.values.toList())
        }

    /**
     * Rádios perto de você: primeiro as que citam a cidade no nome, depois as mais próximas
     * pela distância real (o diretório ordena por coordenadas, não por estado).
     */
    suspend fun getNearbyStations(
        latitude: Double,
        longitude: Double,
        countryCode: String,
        city: String = "",
        limit: Int = 120
    ): List<RadioStation> = withContext(Dispatchers.IO) {
        fun withDistance(list: List<RadioStation>) = list.map { st ->
            val lat = st.latitude; val lon = st.longitude
            if (lat != null && lon != null && !(lat == 0.0 && lon == 0.0)) st.copy(distanceKm = distanceKm(latitude, longitude, lat, lon)) else st
        }
        val byDistance = runCatching {
            requestArray(
                "/json/stations/search",
                mapOf(
                    "limit" to limit.toString(), "hidebroken" to "true", "has_geo_info" to "true",
                    "order" to "geo_distance", "geo_lat" to latitude.toString(), "geo_long" to longitude.toString()
                )
            )
        }.getOrDefault(emptyList())
        val geo = withDistance(
            byDistance.ifEmpty {
                // Espelho sem ordenação por distância: pega as mais populares do país e ordena aqui.
                val params = linkedMapOf("limit" to "1000", "hidebroken" to "true", "order" to "clickcount", "reverse" to "true", "has_geo_info" to "true")
                if (countryCode.isNotBlank()) params["countrycode"] = countryCode
                requestArray("/json/stations/search", params)
            }
        ).filter { it.distanceKm != null }.sortedBy { it.distanceKm }

        val cityKey = plain(city)
        val inCity = if (cityKey.length >= 3) {
            runCatching {
                val params = linkedMapOf("name" to city, "limit" to "60", "hidebroken" to "true", "order" to "clickcount", "reverse" to "true")
                if (countryCode.isNotBlank()) params["countrycode"] = countryCode
                withDistance(requestArray("/json/stations/search", params))
                    .filter { plain(it.name).contains(cityKey) }
                    .sortedBy { it.distanceKm ?: Double.MAX_VALUE }
            }.getOrDefault(emptyList())
        } else emptyList()

        tidy(inCity + geo).take(limit)
    }

    private fun plain(text: String): String =
        java.text.Normalizer.normalize(text.lowercase(), java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "").filter { it.isLetterOrDigit() }

    /** Limpa a lista: nomes arrumados, sem repetidas (mesmo nome) e sem cadastros quebrados. */
    private fun tidy(list: List<RadioStation>): List<RadioStation> {
        val seen = HashSet<String>()
        return list.map { it.copy(name = it.name.replace(Regex("\\s+"), " ").trim().trim('-', '_', '|', '.', ' ')) }
            .filter { it.name.length in 2..60 }
            .filter { seen.add(plain(it.name).ifBlank { it.id }) }
    }

    suspend fun getCountries(): List<RadioCountry> = withContext(Dispatchers.IO) {
        val array = requestArrayRaw(
            "/json/countrycodes",
            mapOf("order" to "stationcount", "reverse" to "true", "hidebroken" to "true")
        )
        buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val code = item.optString("name", "").trim().uppercase()
                val displayName = runCatching {
                    java.util.Locale.Builder().setLanguage("pt").setRegion(code).build()
                        .getDisplayCountry(java.util.Locale.forLanguageTag("pt-BR"))
                }.getOrDefault(code).ifBlank { code }
                if (displayName.isNotBlank() && code.length == 2) {
                    add(RadioCountry(displayName, code, item.optInt("stationcount", 0)))
                }
            }
        }.sortedByDescending { it.stationCount }
    }

    suspend fun getStationsByIds(ids: List<String>): List<RadioStation> = withContext(Dispatchers.IO) {
        val validIds = ids.filter { it.isNotBlank() }.distinct().take(100)
        if (validIds.isEmpty()) return@withContext emptyList()
        requestArray("/json/stations/byuuid", mapOf("uuids" to validIds.joinToString(",")))
            .distinctBy { it.id }
    }

    suspend fun countAndResolveStation(station: RadioStation): String = withContext(Dispatchers.IO) {
        // Conta a reprodução no diretório; o stream_resolved já veio decodificado no resultado da estação.
        runCatching { requestObject("/json/url/${station.id}", emptyMap()) }
        resolvePlaylist(station.streamUrl)
    }

    /** Outras fontes para a mesma rádio, usadas quando o stream principal não toca. */
    suspend fun alternativeStreams(station: RadioStation): List<String> = withContext(Dispatchers.IO) {
        val original = station.streamUrl
        val swapped = when {
            original.startsWith("https://", true) -> "http://" + original.substring(8)
            original.startsWith("http://", true) -> "https://" + original.substring(7)
            else -> null
        }
        fun norm(text: String) = text.lowercase().filter { it.isLetterOrDigit() }
        val target = norm(station.name)
        val similar = runCatching {
            requestArray(
                "/json/stations/search",
                buildMap {
                    put("name", station.name)
                    if (station.countryCode.isNotBlank()) put("countrycode", station.countryCode)
                    put("hidebroken", "true")
                    put("order", "clickcount")
                    put("reverse", "true")
                    put("limit", "12")
                }
            )
        }.getOrDefault(emptyList())
            .filter { it.id != station.id && norm(it.name).let { n -> n == target || n.contains(target) || target.contains(n) } }
            .map { it.streamUrl }
        (listOfNotNull(swapped) + similar)
            .filter { it.isNotBlank() && !it.equals(original, true) }
            .distinct()
            .take(5)
            .map { resolvePlaylist(it) }
    }

    // Alguns cadastros apontam para playlists (.pls, .m3u, .asx) em vez do stream; o player não as abre.
    private fun resolvePlaylist(url: String): String {
        val lower = url.substringBefore('?').lowercase()
        val isPlaylist = lower.endsWith(".pls") || lower.endsWith(".m3u") || lower.endsWith(".asx")
        if (!isPlaylist) return url
        return runCatching {
            val request = Request.Builder().url(url).header("User-Agent", "Sintoniza/1.0.0 (Android; Morfy3D)").get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use url
                val body = response.body?.string().orEmpty().take(20_000)
                Regex("""https?://[^\s"'<>]+""", RegexOption.IGNORE_CASE).find(body)?.value ?: url
            }
        }.getOrDefault(url)
    }

    private fun requestArray(path: String, params: Map<String, String>): List<RadioStation> =
        parseStations(requestArrayRaw(path, params))

    private fun requestArrayRaw(path: String, params: Map<String, String>): JSONArray {
        var lastError: Exception? = null
        for (mirror in mirrors) {
            try {
                val urlBuilder = (mirror + path).toHttpUrl().newBuilder()
                params.forEach { (key, value) -> urlBuilder.addQueryParameter(key, value) }
                val request = Request.Builder()
                    .url(urlBuilder.build())
                    .header("User-Agent", "Sintoniza/1.0.0 (Android; Morfy3D)")
                    .header("Accept", "application/json")
                    .get()
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) throw IOException("Radio-Browser respondeu HTTP ${response.code}")
                    val body = response.body?.string().orEmpty()
                    return JSONArray(body)
                }
            } catch (error: Exception) {
                lastError = error
            }
        }
        throw IOException("Não foi possível acessar o catálogo Radio-Browser.", lastError)
    }

    private fun requestObject(path: String, params: Map<String, String>): JSONObject? {
        for (mirror in mirrors) {
            try {
                val urlBuilder = (mirror + path).toHttpUrl().newBuilder()
                params.forEach { (key, value) -> urlBuilder.addQueryParameter(key, value) }
                val request = Request.Builder()
                    .url(urlBuilder.build())
                    .header("User-Agent", "Sintoniza/1.0.0 (Android; Morfy3D)")
                    .get()
                    .build()
                val result = client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) null else response.body?.string()?.let(::JSONObject)
                }
                if (result != null) return result
            } catch (_: Exception) {
                // Tenta o próximo espelho do diretório.
            }
        }
        return null
    }

    private fun parseStations(array: JSONArray): List<RadioStation> = buildList {
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val id = item.optString("stationuuid", "").trim()
            val name = item.optString("name", "").trim()
            val stream = item.optString("url_resolved", "").ifBlank { item.optString("url", "") }
            if (id.isBlank() || name.isBlank() || !stream.startsWith("http", ignoreCase = true)) continue
            add(
                RadioStation(
                    id = id,
                    name = name,
                    streamUrl = stream,
                    homepage = item.optString("homepage", ""),
                    favicon = item.optString("favicon", ""),
                    country = item.optString("country", ""),
                    countryCode = item.optString("countrycode", ""),
                    state = item.optString("state", ""),
                    language = item.optString("language", ""),
                    tags = item.optString("tags", ""),
                    codec = item.optString("codec", ""),
                    bitrate = item.optInt("bitrate", 0),
                    latitude = item.optNullableDouble("geo_lat"),
                    longitude = item.optNullableDouble("geo_long")
                )
            )
        }
    }

    private fun JSONObject.optNullableDouble(key: String): Double? {
        if (isNull(key)) return null
        val value = optDouble(key, Double.NaN)
        return value.takeIf { it.isFinite() }
    }
}
