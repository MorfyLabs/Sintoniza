package com.morfy3d.sintoniza

import android.Manifest
import android.content.Context
import android.location.Geocoder
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.ime
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.morfy3d.sintoniza.data.FeaturedStations
import com.morfy3d.sintoniza.data.RadioBrowserRepository
import com.morfy3d.sintoniza.data.RadioCountry
import com.morfy3d.sintoniza.data.RadioStation
import com.morfy3d.sintoniza.data.formatDistance
import com.morfy3d.sintoniza.update.Updater
import com.morfy3d.sintoniza.data.radioStationFromJson
import com.morfy3d.sintoniza.data.toJsonString
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.morfy3d.sintoniza.playback.PlaybackDiagnostics
import com.morfy3d.sintoniza.playback.PlaybackManager
import com.morfy3d.sintoniza.playback.StreamProblem
import com.morfy3d.sintoniza.playback.failureReason
import com.morfy3d.sintoniza.ui.DarkPalette
import com.morfy3d.sintoniza.ui.LightPalette
import com.morfy3d.sintoniza.ui.SintonizaPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        PlaybackManager.connect(this)
        setContent { SintonizaApp() }
        hideSystemButtons()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemButtons()
    }

    /** Esconde os botões do Android embaixo; eles aparecem ao arrastar a borda de baixo para cima. */
    private fun hideSystemButtons() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.navigationBars())
    }
}

private val ArtColors = listOf(
    listOf(Color(0xFFF2E0AB), Color(0xFFE4CC8D), Color(0xFF34483F)),
    listOf(Color(0xFFE6C49B), Color(0xFF654C37), Color(0xFF654C37)),
    listOf(Color(0xFFD9A99A), Color(0xFF5A3934), Color(0xFF5A3934)),
    listOf(Color(0xFFA9C4C4), Color(0xFF315B5C), Color(0xFF315B5C)),
    listOf(Color(0xFFB8C9B7), Color(0xFF3C5C4C), Color(0xFF3C5C4C)),
    listOf(Color(0xFFC9BDD0), Color(0xFF55465D), Color(0xFF55465D))
)

private enum class MainTab(val label: String) {
    HOME("Início"), EXPLORE("Explorar"), FAVORITES("Favoritas"), LOCATION("Perto")
}

@Composable
private fun SintonizaApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("sintoniza", Context.MODE_PRIVATE) }
    val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
    var themeOverride by remember { mutableStateOf(prefs.getString("theme", "dark") ?: "dark") }
    val isDark = when (themeOverride) {
        "dark" -> true
        "light" -> false
        else -> systemDark
    }
    val palette = if (isDark) DarkPalette else LightPalette

    androidx.compose.runtime.SideEffect {
        val color = if (isDark) android.graphics.Color.rgb(21, 28, 25) else android.graphics.Color.rgb(244, 240, 229)
        windowColorUpdate(context, color, isDark)
    }

    val repository = remember { RadioBrowserRepository() }
    val scope = rememberCoroutineScope()
    val controller = PlaybackManager.controller

    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    var stations by remember { mutableStateOf<List<RadioStation>>(emptyList()) }
    var countries by remember { mutableStateOf<List<RadioCountry>>(emptyList()) }
    var selectedCountryCode by remember { mutableStateOf("BR") }
    var selectedCountryName by remember { mutableStateOf("Brasil") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf("") }
    var heading by remember { mutableStateOf("Perto de você") }
    var subheading by remember { mutableStateOf("Estações para ouvir agora") }
    var loading by remember { mutableStateOf(true) }
    var loadingMore by remember { mutableStateOf(false) }
    var hasMore by remember { mutableStateOf(true) }
    var page by remember { mutableStateOf(0) }
    var loadKey by remember { mutableStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var locationLabel by remember { mutableStateOf("Brasil") }
    var locationActive by remember { mutableStateOf(false) }
    var locationCity by remember { mutableStateOf("") }
    var latitude by remember { mutableStateOf<Double?>(null) }
    var longitude by remember { mutableStateOf<Double?>(null) }
    var showLocationDialog by remember { mutableStateOf(false) }
    var showCountryDialog by remember { mutableStateOf(false) }
    var countrySearch by remember { mutableStateOf("") }
    var currentStation by remember { mutableStateOf<RadioStation?>(null) }
    var recents by remember {
        mutableStateOf(
            runCatching {
                val arr = org.json.JSONArray(prefs.getString("recent_stations", "[]"))
                (0 until arr.length()).mapNotNull { radioStationFromJson(arr.optString(it)) }
            }.getOrDefault(emptyList()).ifEmpty { listOfNotNull(radioStationFromJson(prefs.getString("last_station", null))) }
        )
    }
    val lastStation = recents.firstOrNull()
    var showUpdateDialog by remember { mutableStateOf(false) }
    var pendingStation by remember { mutableStateOf<RadioStation?>(null) }
    var showNowPlaying by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(controller?.isPlaying == true) }
    var isBuffering by remember { mutableStateOf(controller?.playbackState == Player.STATE_BUFFERING) }
    var toastText by remember { mutableStateOf<String?>(null) }
    val fallbackQueue = remember { ArrayDeque<String>() }
    var fallbackStationId by remember { mutableStateOf<String?>(null) }
    var reconnectAttempts by remember { mutableStateOf(0) }
    var problem by remember { mutableStateOf<StreamProblem?>(null) }
    // A única tentativa em andamento (conectar, reconectar ou trocar de fonte).
    var connectJob by remember { mutableStateOf<Job?>(null) }
    var favoriteIds by remember {
        mutableStateOf(prefs.getStringSet("favorites", emptySet()).orEmpty().toSet())
    }

    fun announce(message: String) {
        toastText = message
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    fun saveFavorites(next: Set<String>) {
        favoriteIds = next
        prefs.edit().putStringSet("favorites", next.toSet()).apply()
    }

    fun selectCountry(country: RadioCountry?) {
        selectedCountryCode = country?.code.orEmpty()
        selectedCountryName = country?.name ?: "Mundo"
        locationLabel = selectedCountryName
        locationActive = false
        latitude = null
        longitude = null
        page = 0
        selectedTag = ""
        searchQuery = ""
        heading = if (country == null) "Rádios do mundo" else "Rádios de ${country.name}"
        subheading = "Estações disponíveis no catálogo"
        selectedTab = MainTab.EXPLORE
        showCountryDialog = false
        loadKey++
    }

    fun beginLocationLookup() {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!hasFine && !hasCoarse) {
            showLocationDialog = true
        } else {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val token = CancellationTokenSource()
            client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, token.token)
                .addOnSuccessListener { location ->
                    if (location != null) {
                        latitude = location.latitude
                        longitude = location.longitude
                        locationActive = true
                        locationLabel = "Perto de você"
                        selectedTab = MainTab.HOME
                        heading = "Perto de você"
                        subheading = "Rádios próximas da sua localização"
                        selectedTag = ""
                        searchQuery = ""
                        page = 0
                        scope.launch {
                            val resolved = reverseGeocode(context, location.latitude, location.longitude)
                            if (resolved != null) {
                                selectedCountryCode = resolved.code
                                selectedCountryName = resolved.country
                                locationCity = resolved.city
                                locationLabel = resolved.city.ifBlank { resolved.state }.ifBlank { "Perto de você" }
                            }
                            loadKey++
                        }
                        announce("Localização encontrada")
                    } else {
                        announce("Não consegui obter a localização. Verifique o GPS do aparelho.")
                    }
                }
                .addOnFailureListener { announce("Não foi possível acessar a localização.") }
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val allowed = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (allowed) beginLocationLookup() else announce("Sem localização? Tudo bem. Você ainda pode explorar as rádios por país.")
        showLocationDialog = false
    }

    LaunchedEffect(Unit) {
        runCatching { repository.getCountries() }.onSuccess { countries = it }
    }

    LaunchedEffect(searchQuery, selectedTag, selectedCountryCode, selectedTab, latitude, longitude, page, loadKey, favoriteIds.takeIf { selectedTab == MainTab.FAVORITES }) {
        if (selectedTab == MainTab.LOCATION) return@LaunchedEffect
        if (selectedTab == MainTab.FAVORITES) {
            loading = true
            errorMessage = null
            val favorites = favoriteIds.toList()
            val local = FeaturedStations.all.filter { it.id in favorites }
            stations = if (favorites.isEmpty()) emptyList() else local + runCatching {
                repository.getStationsByIds(favorites.filter { id -> local.none { it.id == id } })
            }.getOrElse { emptyList() }
            heading = "Suas favoritas"
            subheading = if (stations.isEmpty()) "Suas rádios preferidas ficam aqui" else "${stations.size} estação(ões) salvas"
            loading = false
            return@LaunchedEffect
        }

        if (page == 0) loading = true else loadingMore = true
        errorMessage = null
        delay(if (searchQuery.isBlank()) 100 else 350)
        runCatching {
            when {
                searchQuery.isNotBlank() -> repository.searchEverywhere(searchQuery)
                latitude != null && longitude != null -> {
                    val near = repository.getNearbyStations(latitude!!, longitude!!, selectedCountryCode, locationCity)
                    if (near.isNotEmpty()) near else repository.getStations(countryCode = selectedCountryCode, limit = 100)
                }
                selectedTag.isNotBlank() -> repository.getStations(
                    countryCode = selectedCountryCode,
                    tag = selectedTag,
                    offset = page * 50,
                    limit = 50
                )
                selectedCountryCode.isBlank() -> repository.getGlobalStations(offset = page * 50, limit = 50)
                else -> repository.getStations(
                    countryCode = selectedCountryCode,
                    offset = page * 50,
                    limit = 50
                )
            }
        }.onSuccess { result ->
            val featured = when {
                page != 0 -> emptyList()
                searchQuery.isNotBlank() -> FeaturedStations.matches(searchQuery)
                selectedTag.isBlank() && selectedCountryCode == "BR" && latitude == null -> FeaturedStations.all
                else -> emptyList()
            }
            val merged = (featured + result).distinctBy { it.id }
            if (page == 0) stations = merged else stations = (stations + result).distinctBy { it.id }
            hasMore = when {
                searchQuery.isNotBlank() -> false
                latitude != null && longitude != null -> false
                else -> result.size >= 50
            }
            if (result.isEmpty() && page == 0) {
                errorMessage = "Não encontrei estações com esse filtro. Tente outro nome, país ou estilo."
            }
        }.onFailure { error ->
            if (page == 0) stations = emptyList()
            errorMessage = error.message ?: "Não foi possível carregar as rádios."
            hasMore = false
        }
        loading = false
        loadingMore = false
    }

    fun playUri(station: RadioStation, uri: String, player: MediaController) {
        val metadata = MediaMetadata.Builder()
            .setTitle(station.name)
            .setArtist(station.subtitle)
            .setArtworkUri(station.favicon.takeIf { it.startsWith("http") }?.let(android.net.Uri::parse))
            .build()
        val mediaItem = MediaItem.Builder()
            .setMediaId(station.id)
            .setUri(uri)
            .setMediaMetadata(metadata)
            .build()
        player.setMediaItem(mediaItem)
        player.prepare()
        player.play()
    }

    fun startStationPlayback(station: RadioStation, player: MediaController) {
        connectJob?.cancel()
        problem = null
        // Para a rádio anterior, para um erro dela não ser mostrado como se fosse da nova.
        player.stop()
        player.clearMediaItems()
        PlaybackDiagnostics.lastReason = null
        isBuffering = true
        fallbackStationId = null
        reconnectAttempts = 0
        fallbackQueue.clear()
        connectJob = scope.launch {
            val resolved = runCatching { repository.countAndResolveStation(station) }
            ensureActive()
            resolved
                .onSuccess { stream ->
                    playUri(station, stream, player)
                    announce("Conectando a ${station.name}")
                }
                .onFailure {
                    isBuffering = false
                    problem = StreamProblem(
                        offlineReason(context) ?: "Não consegui obter o endereço dessa rádio.",
                        "Parei de tentar.",
                        gaveUp = true
                    )
                }
        }
    }

    fun tryFallback(reason: String) {
        val station = currentStation
        val player = controller
        val stopped = StreamProblem(reason, "Parei de tentar. Toque em tentar de novo ou escolha outra rádio.", gaveUp = true)
        if (station == null || player == null) {
            isBuffering = false
            problem = stopped
            player?.stop()
            return
        }
        connectJob?.cancel()
        isBuffering = true
        problem = StreamProblem(reason, "Procurando outra fonte dessa rádio...")
        connectJob = scope.launch {
            if (fallbackStationId != station.id) {
                val alternatives = runCatching { repository.alternativeStreams(station) }.getOrDefault(emptyList())
                ensureActive()
                fallbackStationId = station.id
                fallbackQueue.clear()
                fallbackQueue.addAll(alternatives)
            }
            val next = fallbackQueue.removeFirstOrNull()
            if (next != null) {
                problem = StreamProblem(reason, "Tentando outra fonte dessa rádio...")
                playUri(station, next, player)
            } else {
                isBuffering = false
                problem = stopped
                player.stop()
            }
        }
    }

    /** Desiste das tentativas em andamento (a pessoa pausou). */
    fun stopTrying() {
        connectJob?.cancel()
        isBuffering = false
        if (problem?.gaveUp == false) problem = null
    }

    DisposableEffect(controller) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (playing) {
                    reconnectAttempts = 0
                    problem = null
                }
            }
            override fun onPlaybackStateChanged(playbackState: Int) {
                // Depois de um erro o player fica parado (IDLE) enquanto esperamos para tentar de novo.
                isBuffering = playbackState == Player.STATE_BUFFERING ||
                    (playbackState == Player.STATE_IDLE && problem?.gaveUp == false)
                if (playbackState == Player.STATE_READY) problem = null
                // Rádio ao vivo não "acaba": se o servidor encerrou, avisa e tenta outra fonte.
                if (playbackState == Player.STATE_ENDED && (controller?.mediaItemCount ?: 0) > 0) {
                    tryFallback("A rádio encerrou a transmissão.")
                }
            }
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                if (!playWhenReady) stopTrying()
                // Retomou pela notificação ou fone enquanto ainda carregava.
                else if (controller?.playbackState == Player.STATE_BUFFERING) isBuffering = true
            }
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                isPlaying = false
                val player = controller
                val reason = offlineReason(context) ?: PlaybackDiagnostics.lastReason ?: failureReason(error)
                if (player != null && reconnectAttempts < 3) {
                    // Queda no meio da transmissão: reconecta a mesma fonte antes de trocar de fonte.
                    reconnectAttempts++
                    isBuffering = true
                    problem = StreamProblem(reason, "Tentando de novo ($reconnectAttempts de 3)...")
                    connectJob?.cancel()
                    connectJob = scope.launch {
                        delay(1_200L * reconnectAttempts)
                        player.seekToDefaultPosition()
                        player.prepare()
                        player.play()
                    }
                } else {
                    tryFallback(reason)
                }
            }
        }
        controller?.addListener(listener)
        onDispose { controller?.removeListener(listener) }
    }

    // Se o áudio travar (carregando por muito tempo), reconecta sozinho; no fim, tenta outra fonte.
    LaunchedEffect(isBuffering, controller, connectJob) {
        var attempts = 0
        while (isBuffering && controller != null && attempts < 3) {
            delay(10_000)
            // Ainda resolvendo o endereço ou esperando a próxima tentativa: não conta.
            if (!controller.playWhenReady || controller.playbackState != Player.STATE_BUFFERING) continue
            attempts++
            controller.seekToDefaultPosition()
            controller.prepare()
            controller.play()
        }
        if (attempts >= 3 && isBuffering && controller?.playbackState == Player.STATE_BUFFERING) {
            tryFallback(offlineReason(context) ?: "A rádio não respondeu. Ela pode estar fora do ar.")
        }
    }

    // Sem erro ainda, mas demorando: já explica o que pode estar acontecendo.
    LaunchedEffect(isBuffering, currentStation?.id, connectJob) {
        if (!isBuffering) return@LaunchedEffect
        delay(6_000)
        if (problem == null) {
            problem = StreamProblem(
                offlineReason(context) ?: "A rádio está demorando para responder. Ela pode estar fora do ar ou a internet está lenta.",
                "Continuo tentando conectar..."
            )
        }
    }

    val focusManager = LocalFocusManager.current

    fun playStation(station: RadioStation) {
        // Fecha o teclado, senão o aviso de falha fica escondido atrás dele.
        focusManager.clearFocus()
        currentStation = station
        recents = (listOf(station) + recents.filter { it.id != station.id }).take(10)
        prefs.edit().putString("recent_stations", org.json.JSONArray(recents.map { it.toJsonString() }).toString()).apply()
        val player = controller
        if (player == null) {
            pendingStation = station
            PlaybackManager.connect(context)
            announce("Preparando o player")
            return
        }
        startStationPlayback(station, player)
    }

    LaunchedEffect(controller, pendingStation) {
        val pending = pendingStation
        val player = controller
        if (pending != null && player != null) {
            pendingStation = null
            startStationPlayback(pending, player)
        }
    }

    fun togglePlayback() {
        val player = controller
        if (player == null) {
            PlaybackManager.connect(context)
            announce("Preparando o player")
        } else if (player.isPlaying) {
            stopTrying()
            player.pause()
        } else if (currentStation != null) {
            // Parado por erro (IDLE) ou transmissão encerrada, play() sozinho não faz nada: precisa começar de novo.
            if (player.mediaItemCount == 0 || player.playbackState == Player.STATE_IDLE || player.playbackState == Player.STATE_ENDED) startStationPlayback(currentStation!!, player)
            else player.play()
        } else {
            announce("Escolha uma rádio para começar a ouvir")
        }
    }

    val listState = rememberLazyListState()
    val bigStation = lastStation ?: FeaturedStations.radioT
    val recentList = remember(recents) { recents.drop(1) }
    val shownStations = remember(stations, selectedTab, recents) {
        if (selectedTab == MainTab.HOME) {
            val used = recents.map { it.id }.toSet() + FeaturedStations.radioT.id.takeIf { recents.isEmpty() }.orEmpty()
            stations.filter { it.id !in used }.take(if (recents.size > 1) 5 else 8)
        } else stations
    }
    val renderStation: @Composable (RadioStation) -> Unit = { station ->
        Box(Modifier.padding(bottom = 9.dp)) {
            StationCard(
                station = station,
                palette = palette,
                isFavorite = station.id in favoriteIds,
                isCurrent = currentStation?.id == station.id,
                onSelect = { playStation(station) },
                onFavorite = {
                    val next = favoriteIds.toMutableSet()
                    if (!next.add(station.id)) next.remove(station.id)
                    saveFavorites(next)
                    announce(if (station.id in next) "Adicionada aos favoritos" else "Removida dos favoritos")
                }
            )
        }
    }
    val miniVisible = selectedTab != MainTab.HOME && currentStation != null
    val keyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    LaunchedEffect(selectedTab, selectedTag, selectedCountryCode, searchQuery.isBlank(), loadKey) {
        listState.scrollToItem(0)
    }
    BackHandler(enabled = selectedTab != MainTab.HOME && !showNowPlaying && !showCountryDialog && !showLocationDialog) {
        focusManager.clearFocus()
        searchQuery = ""; selectedTag = ""; page = 0
        selectedTab = MainTab.HOME
        loadKey++
    }

    Box(Modifier.fillMaxSize().background(palette.background)) {
        val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        LazyColumn(
            state = listState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 520.dp)
                .fillMaxHeight(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp + topInset, bottom = (if (keyboardOpen) 24.dp else (if (miniVisible) 210.dp else 130.dp) + (if (problem != null) 170.dp else 0.dp)) + bottomInset)
        ) {
          item(key = "top") { Column {
            Header(
                palette = palette,
                isDark = isDark,
                locationLabel = locationLabel,
                onThemeClick = {
                    val next = if (isDark) "light" else "dark"
                    themeOverride = next
                    prefs.edit().putString("theme", next).apply()
                },
                onLocationClick = { showLocationDialog = true }
            )
            when (selectedTab) {
                MainTab.HOME -> {
                    val hour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
                    Text(
                        androidx.compose.ui.text.buildAnnotatedString {
                            append(if (hour < 12) "Bom dia! " else if (hour < 18) "Boa tarde! " else "Boa noite! ")
                            append("Vamos ")
                            pushStyle(androidx.compose.ui.text.SpanStyle(color = palette.yellow))
                            append("ouvir")
                            pop()
                            append(" uma rádio?")
                        },
                        color = palette.text, fontSize = 28.sp, lineHeight = 33.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.6).sp
                    )
                    Spacer(Modifier.height(20.dp))
                    Text(if (lastStation != null) "A ÚLTIMA QUE VOCÊ OUVIU" else "COMECE POR AQUI", color = palette.yellow, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(10.dp))
                    val bigActive = currentStation?.id == bigStation.id && (isPlaying || isBuffering)
                    BigStationCard(
                        station = bigStation,
                        palette = palette,
                        active = bigActive,
                        buffering = isBuffering && currentStation?.id == bigStation.id,
                        isFavorite = bigStation.id in favoriteIds,
                        subtitle = if (lastStation != null) "Ouvida por último" else "Música e variedades",
                        onPlay = {
                            if (bigActive) {
                                stopTrying()
                                controller?.pause()
                            } else playStation(bigStation)
                        },
                        onFavorite = {
                            val next = favoriteIds.toMutableSet()
                            if (!next.add(bigStation.id)) next.remove(bigStation.id)
                            saveFavorites(next)
                            announce(if (bigStation.id in next) "Adicionada aos favoritos" else "Removida dos favoritos")
                        },
                        onSearch = { selectedTab = MainTab.EXPLORE }
                    )
                    Spacer(Modifier.height(28.dp))
                    if (recentList.isEmpty()) {
                        Text("Sugestões para você", color = palette.text, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.4).sp)
                        Spacer(Modifier.height(14.dp))
                    }
                }
                MainTab.EXPLORE -> {
                    Text("Explorar rádios", color = palette.text, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp)
                    Spacer(Modifier.height(14.dp))
                    SearchField(
                        query = searchQuery,
                        palette = palette,
                        onQueryChange = { value ->
                            searchQuery = value
                            page = 0
                            selectedTag = ""
                            heading = if (value.isBlank()) "Explore as rádios" else "Resultados da busca"
                        }
                    )
                    if (searchQuery.isBlank()) {
                        Spacer(Modifier.height(18.dp))
                        GenreRow(palette) { label, tag ->
                            selectedTag = tag
                            page = 0
                            heading = "Rádios de $label"
                            subheading = "Seleção por estilo musical"
                            loadKey++
                        }
                    }
                    Spacer(Modifier.height(22.dp))
                    SectionHeader(
                        title = if (searchQuery.isBlank()) heading.ifBlank { "Explore as rádios" } else "Resultados da busca",
                        subtitle = if (searchQuery.isNotBlank()) "Nome, cidade, país ou estilo" else if (selectedCountryCode.isBlank()) "Catálogo do mundo todo" else selectedCountryName,
                        action = null,
                        palette = palette,
                        onAction = null
                    )
                }
                MainTab.FAVORITES -> {
                    Text("Suas rádios favoritas", color = palette.text, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Toque no coração de uma rádio para guardá-la aqui.", color = palette.muted, fontSize = 15.sp, lineHeight = 21.sp)
                    Spacer(Modifier.height(16.dp))
                }
                else -> {}
            }

            when {
                loading -> Box(Modifier.fillMaxWidth().padding(vertical = 34.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = palette.petrol, strokeWidth = 3.dp)
                }
                shownStations.isEmpty() && (selectedTab != MainTab.HOME || errorMessage != null) -> EmptyState(
                    palette = palette,
                    text = errorMessage ?: if (selectedTab == MainTab.FAVORITES) "Você ainda não tem favoritas." else "Não há rádios para mostrar com esse filtro.",
                    onRetry = { page = 0; loadKey++ }
                )
            }
          } }
          if (selectedTab == MainTab.HOME && recentList.isNotEmpty()) {
            item(key = "recent-h") {
                Text("Últimas rádios ouvidas", color = palette.text, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.4).sp, modifier = Modifier.padding(bottom = 14.dp))
            }
            items(recentList, key = { "r-" + it.id }, contentType = { "station" }) { station -> renderStation(station) }
          }
          if (!loading && shownStations.isNotEmpty()) {
            if (selectedTab == MainTab.HOME && recentList.isNotEmpty() && shownStations.isNotEmpty()) {
                item(key = "sug-h") {
                    Text("Sugestões para você", color = palette.text, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.4).sp, modifier = Modifier.padding(top = 18.dp, bottom = 14.dp))
                }
            }
            items(shownStations, key = { it.id }, contentType = { "station" }) { station -> renderStation(station) }
            if (selectedTab == MainTab.HOME) {
                item(key = "more-home") {
                    Box(
                        Modifier.fillMaxWidth().padding(top = 6.dp).height(60.dp).clip(RoundedCornerShape(20.dp))
                            .border(1.5.dp, palette.yellow.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                            .clickable { selectedTab = MainTab.EXPLORE },
                        contentAlignment = Alignment.Center
                    ) { Text("Ver mais rádios", color = palette.yellow, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold) }
                }
            }
            if (hasMore && selectedTab == MainTab.EXPLORE) {
                item(key = "more") {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp).clickable { page += 1 },
                        shape = RoundedCornerShape(15.dp),
                        color = palette.surface2,
                        border = BorderStroke(1.dp, palette.line)
                    ) {
                        Row(Modifier.padding(15.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            if (loadingMore) CircularProgressIndicator(Modifier.size(17.dp), color = palette.petrol, strokeWidth = 2.dp)
                            else Icon(Icons.Rounded.Refresh, contentDescription = null, tint = palette.petrol, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (loadingMore) "Carregando..." else "Carregar mais rádios", color = palette.petrolDark, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
          }
          item(key = "bottom") { Column {
            if (selectedTab == MainTab.EXPLORE && searchQuery.isBlank()) {
                Spacer(Modifier.height(24.dp))
                RegionCard(palette, onClick = {
                    showCountryDialog = true
                    if (countries.isEmpty()) scope.launch { countries = runCatching { repository.getCountries() }.getOrDefault(emptyList()) }
                })
            }
            if (selectedTab == MainTab.HOME) {
                Spacer(Modifier.height(18.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(palette.surface)
                        .border(1.dp, palette.line, RoundedCornerShape(20.dp))
                        .clickable { showUpdateDialog = true }.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = palette.yellow, modifier = Modifier.size(28.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Atualizar o app", color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Versão ${BuildConfig.VERSION_NAME} · toque para ver se há novidade", color = palette.muted, fontSize = 13.sp)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
          } }
        }
        if (!keyboardOpen) Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 6.dp)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
        ) {
            val shownProblem = problem
            val failedStation = currentStation
            if (shownProblem != null && failedStation != null) ProblemCard(
                stationName = failedStation.name,
                problem = shownProblem,
                palette = palette,
                onRetry = { playStation(failedStation) },
                onClose = { problem = null },
                modifier = Modifier.padding(horizontal = 11.dp).padding(bottom = 9.dp)
            )
            if (miniVisible) MiniPlayer(
                station = currentStation,
                palette = palette,
                playing = isPlaying,
                buffering = isBuffering,
                isFavorite = currentStation?.id?.let { it in favoriteIds } == true,
                onFavorite = {
                    val id = currentStation?.id
                    if (id == null) announce("Escolha uma rádio primeiro") else {
                        val next = favoriteIds.toMutableSet()
                        if (!next.add(id)) next.remove(id)
                        saveFavorites(next)
                    }
                },
                onPlayPause = { togglePlayback() },
                onOpen = { if (currentStation != null) showNowPlaying = true }
            )
            BottomNavigation(
                selected = selectedTab,
                palette = palette,
                onSelect = { tab ->
                    selectedTab = tab
                    when (tab) {
                        MainTab.HOME -> {
                            searchQuery = ""; selectedTag = ""; page = 0
                            heading = if (locationActive) "Perto de você" else "Rádios populares no Brasil"
                            loadKey++
                        }
                        MainTab.EXPLORE -> {
                            searchQuery = ""; selectedTag = ""; page = 0
                            heading = "Explore as rádios"; loadKey++
                        }
                        MainTab.FAVORITES -> { page = 0; loadKey++ }
                        MainTab.LOCATION -> { selectedTab = MainTab.HOME; showLocationDialog = true }
                    }
                }
            )
        }
    }

    if (showUpdateDialog) UpdateDialog(palette = palette, prefs = prefs, onDismiss = { showUpdateDialog = false })

    if (showLocationDialog) {
        AlertDialog(
            onDismissRequest = { showLocationDialog = false },
            containerColor = palette.surface,
            titleContentColor = palette.text,
            textContentColor = palette.muted,
            title = { Text("Rádios perto de você", fontWeight = FontWeight.ExtraBold) },
            text = { Text("Use a localização do celular para encontrar estações próximas. Você também pode continuar explorando o catálogo sem compartilhar sua localização.") },
            confirmButton = {
                TextButton(onClick = {
                    locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                }) { Text("Usar minha localização", color = palette.petrolDark, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        showLocationDialog = false
                        selectCountry(RadioCountry("Brasil", "BR", 0))
                    }) { Text("Ver rádios do Brasil", color = palette.petrol) }
                    TextButton(onClick = { showLocationDialog = false }) { Text("Agora não", color = palette.muted) }
                }
            }
        )
    }

    if (showCountryDialog) {
        CountryPickerDialog(
            countries = countries,
            query = countrySearch,
            palette = palette,
            onQueryChange = { countrySearch = it },
            onDismiss = { showCountryDialog = false; countrySearch = "" },
            onSelect = { country -> countrySearch = ""; selectCountry(country) }
        )
    }

    if (showNowPlaying && currentStation != null) {
        NowPlayingDialog(
            station = currentStation!!,
            palette = palette,
            playing = isPlaying,
            buffering = isBuffering,
            problem = problem,
            onRetry = { playStation(currentStation!!) },
            isFavorite = currentStation!!.id in favoriteIds,
            onPlayPause = { togglePlayback() },
            onFavorite = {
                val id = currentStation!!.id
                val next = favoriteIds.toMutableSet()
                if (!next.add(id)) next.remove(id)
                saveFavorites(next)
            },
            onDismiss = { showNowPlaying = false }
        )
    }
}

/** Frase pronta quando o problema é o celular estar sem internet; nulo quando há conexão. */
private fun offlineReason(context: Context): String? {
    val manager = context.getSystemService(ConnectivityManager::class.java) ?: return null
    val online = manager.getNetworkCapabilities(manager.activeNetwork)
        ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
    return if (online) null else "Seu celular está sem internet. Confira o Wi-Fi ou os dados móveis."
}

private data class GeoPlace(val code: String, val country: String, val city: String, val state: String)

@Suppress("DEPRECATION")
private suspend fun reverseGeocode(context: Context, latitude: Double, longitude: Double): GeoPlace? =
    withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) return@withContext null
        runCatching {
            val address = Geocoder(context, Locale.getDefault()).getFromLocation(latitude, longitude, 1)?.firstOrNull()
                ?: return@runCatching null
            val code = address.countryCode.orEmpty().uppercase()
            if (code.length != 2) return@runCatching null
            val country = address.countryName.orEmpty().ifBlank { code }
            val state = address.adminArea.orEmpty()
            // Cidade de verdade: nunca usa o estado no lugar dela.
            val city = listOf(address.locality, address.subAdminArea, address.subLocality)
                .firstOrNull { !it.isNullOrBlank() && !it.equals(state, true) }.orEmpty()
            GeoPlace(code, country, city, state)
        }.getOrNull()
    }

private fun windowColorUpdate(context: Context, color: Int, dark: Boolean) {
    val activity = context as? ComponentActivity ?: return
    WindowCompat.getInsetsController(activity.window, activity.window.decorView).apply {
        isAppearanceLightStatusBars = !dark
        isAppearanceLightNavigationBars = !dark
    }
}

@Composable
private fun Header(
    palette: SintonizaPalette,
    isDark: Boolean,
    locationLabel: String,
    onThemeClick: () -> Unit,
    onLocationClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(R.drawable.ic_logo),
                contentDescription = "Sintoniza",
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp))
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("sintoniza", color = palette.text, fontSize = 21.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.8).sp)
                Text(".", color = palette.yellow, fontSize = 21.sp, fontWeight = FontWeight.Black)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            IconButton(
                onClick = onThemeClick,
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(palette.surface)
            ) {
                Icon(if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode, contentDescription = "Alternar tema", tint = palette.text, modifier = Modifier.size(19.dp))
            }
            Surface(
                modifier = Modifier.height(48.dp).widthIn(max = 112.dp).clickable(onClick = onLocationClick),
                shape = RoundedCornerShape(16.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.line)
            ) {
                Row(Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = palette.yellow, modifier = Modifier.size(18.dp))
                    Text(locationLabel, color = palette.text, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun SearchField(query: String, palette: SintonizaPalette, onQueryChange: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    Surface(
        shape = RoundedCornerShape(17.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.line),
        modifier = Modifier.fillMaxWidth().height(58.dp)
    ) {
        Row(Modifier.padding(horizontal = 15.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.muted, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSearch = { focusManager.clearFocus() }),
                textStyle = TextStyle(color = palette.text, fontSize = 17.sp),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(palette.yellow),
                decorationBox = { inner ->
                    Box {
                        if (query.isEmpty()) Text("Buscar rádio, cidade ou estilo...", color = palette.soft, fontSize = 16.sp)
                        inner()
                    }
                },
                modifier = Modifier.weight(1f)
            )
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Limpar busca", tint = palette.muted, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun HeroCard(palette: SintonizaPalette, onDiscover: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().heightIn(min = 202.dp)
            .shadow(6.dp, RoundedCornerShape(25.dp))
            .clip(RoundedCornerShape(25.dp))
            .background(Brush.linearGradient(listOf(palette.heroStart, palette.heroMiddle, palette.heroEnd)))
    ) {
        Canvas(Modifier.matchParentSize()) {
            val center = Offset(size.width + 8.dp.toPx(), size.height - 18.dp.toPx())
            listOf(0f, 18f, 38f, 61f).forEachIndexed { index, radius ->
                drawCircle(
                    color = Color(0x44314F49).copy(alpha = 0.14f - index * 0.025f),
                    radius = (116 + radius).dp.toPx(),
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            val discCenter = Offset(size.width - 67.dp.toPx(), size.height - 48.dp.toPx())
            drawCircle(Color(0xFF456B63).copy(alpha = 0.78f), radius = 12.dp.toPx(), center = discCenter)
            listOf(24f, 38f, 54f, 70f).forEachIndexed { index, radius ->
                drawCircle(Color(0xFF315D58).copy(alpha = 0.56f - index * 0.07f), radius.dp.toPx(), discCenter, style = Stroke(1.4.dp.toPx()))
            }
            drawCircle(Color.White.copy(alpha = 0.24f), 1.dp.toPx(), discCenter, style = Stroke(1.dp.toPx()))
        }
        Column(Modifier.padding(horizontal = 22.dp, vertical = 23.dp).widthIn(max = 270.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(palette.petrolDark))
                Text("SUA REGIÃO, SUA MÚSICA", color = if (palette == DarkPalette) palette.yellow else Color(0xFF5C7160), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
            }
            Spacer(Modifier.height(12.dp))
            Text("Tem sempre uma boa rádio por perto.", color = if (palette == DarkPalette) Color(0xFFF7F3E6) else Color(0xFF304840), fontSize = 26.sp, lineHeight = 28.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp)
            Spacer(Modifier.height(8.dp))
            Text("Descubra estações da sua cidade e encontre novos sons pelo mundo.", color = if (palette == DarkPalette) Color(0xFFD9DDCF) else Color(0xFF52665A), fontSize = 13.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(15.dp))
            Surface(
                modifier = Modifier.clickable(onClick = onDiscover),
                shape = RoundedCornerShape(12.dp),
                color = if (palette == DarkPalette) palette.yellow else palette.petrolDark,
                shadowElevation = 4.dp
            ) {
                Row(Modifier.defaultMinSize(minHeight = 44.dp).padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = if (palette == DarkPalette) Color(0xFF293A32) else palette.cream, modifier = Modifier.size(15.dp))
                    Text("Encontrar rádios próximas", color = if (palette == DarkPalette) Color(0xFF293A32) else palette.cream, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String,
    action: String?,
    palette: SintonizaPalette,
    onAction: (() -> Unit)?
) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 1.dp).padding(bottom = 13.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f)) {
            Text(title, color = palette.text, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.45).sp)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = palette.muted, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (action != null && onAction != null) {
            Text(action, color = palette.petrol, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onAction).padding(horizontal = 10.dp, vertical = 8.dp))
        }
    }
}

@Composable
private fun StationLogo(
    station: RadioStation?,
    size: androidx.compose.ui.unit.Dp,
    corner: androidx.compose.ui.unit.Dp,
    gradient: List<Color>,
    textColor: Color,
    textSize: androidx.compose.ui.unit.TextUnit,
    fallbackText: String? = null,
    padding: androidx.compose.ui.unit.Dp = 0.dp
) {
    val initials = fallbackText ?: station?.initials ?: "♪"
    // Várias fontes de ícone: logo cadastrado, depois o ícone do site da rádio.
    val urls = remember(station?.id, station?.favicon, station?.homepage) {
        buildList {
            station?.favicon?.trim()?.takeIf { it.startsWith("http", ignoreCase = true) }?.let(::add)
            station?.homepage?.trim()?.takeIf { it.startsWith("http", ignoreCase = true) }
                ?.let { runCatching { android.net.Uri.parse(it).host }.getOrNull() }
                ?.takeIf { it.isNotBlank() }
                ?.let { add("https://www.google.com/s2/favicons?domain=$it&sz=128") }
        }
    }
    var attempt by remember(urls) { mutableStateOf(0) }
    Box(
        Modifier.size(size).clip(RoundedCornerShape(corner)).background(Brush.linearGradient(gradient.take(2).let { if (it.size < 2) it + it else it })),
        contentAlignment = Alignment.Center
    ) {
        val fallback: @Composable () -> Unit = {
            Text(initials, color = textColor, fontSize = textSize, fontWeight = FontWeight.Black, letterSpacing = (-0.8).sp, maxLines = 1)
        }
        if (attempt >= urls.size) {
            fallback()
        } else {
            coil.compose.SubcomposeAsyncImage(
                model = coil.request.ImageRequest.Builder(LocalContext.current)
                    .data(urls[attempt])
                    .crossfade(true)
                    .size(coil.size.Size(256, 256))
                    .build(),
                contentDescription = station?.name,
                contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
                onError = { attempt++ },
                loading = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { fallback() } },
                error = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { fallback() } },
                success = { state ->
                    Box(Modifier.fillMaxSize().background(Color(0xFFFFFBF0)).padding(padding + 5.dp), contentAlignment = Alignment.Center) {
                        androidx.compose.foundation.Image(painter = state.painter, contentDescription = null, contentScale = androidx.compose.ui.layout.ContentScale.Fit, modifier = Modifier.fillMaxSize())
                    }
                }
            )
        }
    }
}

@Composable
private fun BigStationCard(
    station: RadioStation,
    palette: SintonizaPalette,
    active: Boolean,
    buffering: Boolean,
    isFavorite: Boolean,
    subtitle: String,
    onPlay: () -> Unit,
    onFavorite: () -> Unit,
    onSearch: () -> Unit
) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp))
            .background(Brush.linearGradient(listOf(palette.heroStart, palette.heroMiddle, palette.heroEnd)))
            .border(1.5.dp, palette.yellow.copy(alpha = 0.35f), RoundedCornerShape(30.dp))
    ) {
        Canvas(Modifier.matchParentSize()) {
            val c = Offset(size.width / 2, 92.dp.toPx())
            listOf(115f, 165f).forEachIndexed { i, rad ->
                drawCircle(Color(0xFFFFD873).copy(alpha = 0.18f - i * 0.08f), rad.dp.toPx(), c, style = Stroke(1.dp.toPx()))
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            StationLogo(
                station = station, size = 132.dp, corner = 36.dp,
                gradient = listOf(Color(0xFFFFE49A), Color(0xFFF0BD45)),
                textColor = Color(0xFF2A2208), textSize = 44.sp, padding = 10.dp
            )
            Spacer(Modifier.height(16.dp))
            Text(station.name, color = palette.text, fontSize = 28.sp, lineHeight = 31.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(station.subtitle, color = palette.muted, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = palette.yellow, modifier = Modifier.size(18.dp))
                Text(when { buffering -> "Conectando..."; active -> "Tocando agora"; else -> subtitle }, color = palette.yellow, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(18.dp))
            Row(
                Modifier.fillMaxWidth().height(72.dp).clip(RoundedCornerShape(24.dp)).background(palette.yellow).clickable(onClick = onPlay),
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(if (active) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF2A2208), modifier = Modifier.size(34.dp))
                Spacer(Modifier.width(10.dp))
                Text(if (active) "PAUSAR" else "OUVIR AGORA", color = Color(0xFF2A2208), fontSize = 21.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigSecondary(Modifier.weight(1f), if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, if (isFavorite) "Favorita" else "Favoritar", palette, onFavorite)
                BigSecondary(Modifier.weight(1f), Icons.Rounded.Search, "Buscar", palette, onSearch)
            }
        }
    }
}

@Composable
private fun BigSecondary(modifier: Modifier, icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, palette: SintonizaPalette, onClick: () -> Unit) {
    Row(
        modifier.height(56.dp).clip(RoundedCornerShape(18.dp)).background(Color.White.copy(alpha = 0.1f)).clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = palette.text, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun StationCard(
    station: RadioStation,
    palette: SintonizaPalette,
    isFavorite: Boolean,
    isCurrent: Boolean,
    onSelect: () -> Unit,
    onFavorite: () -> Unit
) {
    val colors = remember(station.id) { ArtColors[(station.id.hashCode().ushr(1)) % ArtColors.size] }
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onSelect),
        shape = RoundedCornerShape(22.dp),
        color = palette.surface,
        border = BorderStroke(if (isCurrent) 1.5.dp else 1.dp, if (isCurrent) palette.yellow.copy(alpha = 0.6f) else palette.line)
    ) {
        Row(Modifier.defaultMinSize(minHeight = 84.dp).padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StationLogo(
                station = station,
                size = 58.dp,
                corner = 17.dp,
                gradient = colors.take(2),
                textColor = colors[2],
                textSize = 19.sp,
                padding = 3.dp
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                Text(station.name, color = palette.text, fontSize = 17.sp, lineHeight = 20.sp, fontWeight = FontWeight.ExtraBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(3.dp))
                val distanceText = station.distanceKm?.let(::formatDistance)
                    ?: listOf(station.genreLabel, station.countryCode.takeIf { it.isNotBlank() }).filterNotNull().filter { it.isNotBlank() }.joinToString(" · ")
                Text(distanceText.ifBlank { station.subtitle }, color = palette.muted, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onFavorite, modifier = Modifier.size(46.dp)) {
                Icon(if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = if (isFavorite) "Remover dos favoritos" else "Adicionar aos favoritos", tint = if (isFavorite) palette.yellow else palette.muted, modifier = Modifier.size(26.dp))
            }
            IconButton(
                onClick = onSelect,
                modifier = Modifier.size(54.dp).clip(RoundedCornerShape(18.dp)).background(palette.yellow)
            ) {
                Icon(if (isCurrent) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow, contentDescription = "Tocar ${station.name}", tint = Color(0xFF2A2208), modifier = Modifier.size(28.dp))
            }
        }
    }
}

@Composable
private fun GenreRow(palette: SintonizaPalette, onSelect: (String, String) -> Unit) {
    val genres = listOf(
        Triple("🎶", "MPB", "mpb"),
        Triple("⭐", "Pop", "pop"),
        Triple("🤠", "Sertanejo", "sertanejo"),
        Triple("🎸", "Rock", "rock"),
        Triple("📰", "Notícias", "news"),
        Triple("🙏", "Religiosa", "gospel")
    )
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        genres.forEach { (emoji, label, tag) ->
            Surface(
                modifier = Modifier.clickable { onSelect(label, tag) },
                shape = RoundedCornerShape(14.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.line)
            ) {
                Row(Modifier.defaultMinSize(minHeight = 50.dp).padding(horizontal = 17.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(emoji, fontSize = 18.sp)
                    Text(label, color = palette.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun RegionCard(palette: SintonizaPalette, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(19.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.line)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(palette.yellowWash, palette.sage.copy(alpha = 0.45f)))), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Public, contentDescription = null, tint = palette.petrolDark, modifier = Modifier.size(21.dp))
            }
            Column(Modifier.weight(1f)) {
                Text("Rádios do Brasil e do mundo", color = palette.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("Descubra novas estações por país, idioma ou cidade.", color = palette.muted, fontSize = 12.sp, lineHeight = 15.sp)
            }
            Icon(Icons.Rounded.ArrowForward, contentDescription = "Explorar regiões", tint = palette.muted, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun EmptyState(palette: SintonizaPalette, text: String, onRetry: () -> Unit) {
    Surface(shape = RoundedCornerShape(17.dp), color = palette.surface, border = BorderStroke(1.dp, palette.line), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.Radio, contentDescription = null, tint = palette.muted, modifier = Modifier.size(30.dp))
            Spacer(Modifier.height(9.dp))
            Text(text, color = palette.muted, fontSize = 13.sp, lineHeight = 18.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            Text("Tentar novamente", color = palette.petrol, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onRetry).padding(horizontal = 14.dp, vertical = 12.dp))
        }
    }
}

@Composable
private fun ProblemCard(
    stationName: String,
    problem: StreamProblem,
    palette: SintonizaPalette,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onClose: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = palette.surface,
        border = BorderStroke(1.5.dp, palette.red),
        shadowElevation = 8.dp
    ) {
        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$stationName não está tocando", color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                if (onClose != null && problem.gaveUp) IconButton(onClick = onClose, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Fechar aviso", tint = palette.muted, modifier = Modifier.size(20.dp))
                }
            }
            Text(problem.reason, color = palette.text, fontSize = 15.sp, lineHeight = 20.sp)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!problem.gaveUp) CircularProgressIndicator(Modifier.size(16.dp), color = palette.yellow, strokeWidth = 2.dp)
                Text(problem.status, color = palette.muted, fontSize = 13.sp, lineHeight = 17.sp)
            }
            if (problem.gaveUp) TextButton(onClick = onRetry, modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)) {
                Text("Tentar de novo", color = palette.petrol, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun MiniPlayer(
    station: RadioStation?,
    palette: SintonizaPalette,
    playing: Boolean,
    buffering: Boolean,
    isFavorite: Boolean,
    onFavorite: () -> Unit,
    onPlayPause: () -> Unit,
    onOpen: () -> Unit
) {
    val playerTitle = station?.name ?: "Escolha uma rádio"
    val playerSubtitle = station?.subtitle ?: "Seu som começa aqui"
    val playerInitials = station?.initials ?: "♪"
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 11.dp).padding(bottom = 9.dp)
            .shadow(8.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(palette.miniStart, palette.miniMiddle, palette.miniEnd)))
            .clickable(onClick = onOpen)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StationLogo(
            station = station,
            size = 46.dp,
            corner = 13.dp,
            gradient = listOf(Color(0xFFF1DFA9), Color(0xFFE1C986)),
            textColor = Color(0xFF3B5145),
            textSize = 15.sp,
            fallbackText = playerInitials
        )
        Column(Modifier.weight(1f)) {
            Text(playerTitle, color = palette.onMiniPlayer, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(playerSubtitle, color = palette.onMiniPlayer.copy(alpha = 0.78f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = palette.yellow, modifier = Modifier.size(13.dp))
                Text(when { buffering -> "CONECTANDO"; playing -> "TOCANDO AGORA"; else -> "PRONTO PARA OUVIR" }, color = palette.onMiniPlayer.copy(alpha = 0.86f), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 0.7.sp)
            }
        }
        IconButton(onClick = onFavorite, modifier = Modifier.size(44.dp)) {
            Icon(if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = "Favoritar rádio atual", tint = if (isFavorite) palette.yellow else Color(0xFFE9F0E6), modifier = Modifier.size(18.dp))
        }
        IconButton(onClick = onPlayPause, modifier = Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(palette.yellow)) {
            Icon(if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = if (playing) "Pausar" else "Reproduzir", tint = Color(0xFF293A32), modifier = Modifier.size(26.dp))
        }
    }
}

@Composable
private fun BottomNavigation(selected: MainTab, palette: SintonizaPalette, onSelect: (MainTab) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = palette.navSurface,
        border = BorderStroke(1.dp, palette.line),
        shadowElevation = 8.dp
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MainTab.entries.forEach { tab ->
                val active = selected == tab
                val icon = when (tab) {
                    MainTab.HOME -> Icons.Rounded.Home
                    MainTab.EXPLORE -> Icons.Rounded.Explore
                    MainTab.FAVORITES -> Icons.Rounded.Favorite
                    MainTab.LOCATION -> Icons.Rounded.LocationOn
                }
                Column(
                    modifier = Modifier.weight(1f).heightIn(min = 68.dp).clip(RoundedCornerShape(20.dp))
                        .background(if (active) palette.yellow else Color.White.copy(alpha = 0.05f))
                        .clickable(role = androidx.compose.ui.semantics.Role.Tab) { onSelect(tab) }
                        .padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
                ) {
                    Icon(icon, contentDescription = null, tint = if (active) Color(0xFF2A2208) else palette.muted, modifier = Modifier.size(28.dp))
                    Text(tab.label, color = if (active) Color(0xFF2A2208) else palette.muted, fontSize = 13.sp, fontWeight = if (active) FontWeight.Black else FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun CountryPickerDialog(
    countries: List<RadioCountry>,
    query: String,
    palette: SintonizaPalette,
    onQueryChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSelect: (RadioCountry?) -> Unit
) {
    val filtered = countries.filter { it.name.contains(query, true) || it.code.contains(query, true) }.take(100)
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = palette.surface, modifier = Modifier.fillMaxWidth().heightIn(max = 620.dp)) {
            Column(Modifier.padding(20.dp)) {
                Text("Explore por região", color = palette.text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(6.dp))
                Text("Escolha um país ou abra o catálogo inteiro.", color = palette.muted, fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))
                SearchField(query, palette, onQueryChange)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(palette.surface2).clickable { onSelect(null) }.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = palette.petrol)
                    Spacer(Modifier.width(10.dp))
                    Text("Mundo inteiro", color = palette.text, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = palette.muted, modifier = Modifier.size(17.dp))
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(Modifier.weight(1f, fill = false)) {
                    items(filtered, key = { it.code }) { country ->
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { onSelect(country) }.padding(vertical = 10.dp, horizontal = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(country.name, color = palette.text, fontSize = 15.sp, modifier = Modifier.weight(1f))
                            Text("${country.stationCount}", color = palette.muted, fontSize = 11.sp)
                        }
                        Divider(color = palette.line)
                    }
                    if (filtered.isEmpty()) item { Text("Nenhum país encontrado.", color = palette.muted, modifier = Modifier.padding(14.dp)) }
                }
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)) { Text("Fechar", color = palette.petrol) }
            }
        }
    }
}

@Composable
private fun NowPlayingDialog(
    station: RadioStation,
    palette: SintonizaPalette,
    playing: Boolean,
    buffering: Boolean,
    problem: StreamProblem?,
    onRetry: () -> Unit,
    isFavorite: Boolean,
    onPlayPause: () -> Unit,
    onFavorite: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(28.dp), color = palette.surface, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("TOCANDO NO SINTONIZA", color = palette.muted, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss, modifier = Modifier.size(44.dp)) { Icon(Icons.Rounded.Close, contentDescription = "Fechar", tint = palette.muted, modifier = Modifier.size(22.dp)) }
                }
                Spacer(Modifier.height(16.dp))
                StationLogo(
                    station = station,
                    size = 164.dp,
                    corner = 31.dp,
                    gradient = listOf(palette.yellow, palette.sage),
                    textColor = palette.petrolDark,
                    textSize = 48.sp,
                    padding = 14.dp
                )
                Spacer(Modifier.height(20.dp))
                Text(station.name, color = palette.text, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(6.dp))
                Text(station.subtitle, color = palette.muted, fontSize = 14.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                if (station.tags.isNotBlank()) {
                    Spacer(Modifier.height(5.dp))
                    Text(station.tags, color = palette.petrol, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(23.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(30.dp)) {
                    IconButton(onClick = onFavorite, modifier = Modifier.size(52.dp)) {
                        Icon(if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = "Favoritar", tint = if (isFavorite) palette.red else palette.petrol, modifier = Modifier.size(24.dp))
                    }
                    IconButton(onClick = onPlayPause, modifier = Modifier.size(72.dp).clip(CircleShape).background(palette.yellow)) {
                        Icon(if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = if (playing) "Pausar" else "Reproduzir", tint = palette.petrolDark, modifier = Modifier.size(34.dp))
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(52.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Fechar player", tint = palette.muted, modifier = Modifier.size(22.dp))
                    }
                }
                Spacer(Modifier.height(9.dp))
                if (buffering) CircularProgressIndicator(Modifier.size(16.dp), color = palette.petrol, strokeWidth = 2.dp)
                Text(when { buffering -> "Conectando à transmissão..."; playing -> "Transmitindo ao vivo"; else -> "Reprodução pausada" }, color = palette.muted, fontSize = 12.sp)
                if (problem != null) {
                    Spacer(Modifier.height(12.dp))
                    ProblemCard(station.name, problem, palette, onRetry)
                }
            }
        }
    }
}


@Composable
private fun UpdateDialog(palette: SintonizaPalette, prefs: android.content.SharedPreferences, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var token by remember { mutableStateOf(prefs.getString("gh_token", "") ?: "") }
    var status by remember { mutableStateOf("Toque em \"Procurar atualização\" para ver se há uma versão nova.") }
    var release by remember { mutableStateOf<Updater.Release?>(null) }
    var busy by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }

    Dialog(onDismissRequest = { if (!busy) onDismiss() }) {
        Surface(shape = RoundedCornerShape(28.dp), color = palette.surface, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Atualizar o app", color = palette.text, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text("Versão instalada: ${BuildConfig.VERSION_NAME}", color = palette.muted, fontSize = 15.sp)
                Text("Código de acesso do GitHub (opcional, pode deixar em branco):", color = palette.muted, fontSize = 14.sp, lineHeight = 19.sp)
                androidx.compose.material3.OutlinedTextField(
                    value = token,
                    onValueChange = { token = it; prefs.edit().putString("gh_token", it.trim()).apply() },
                    singleLine = true,
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    placeholder = { Text("github_pat_...") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(status, color = palette.text, fontSize = 15.sp, lineHeight = 21.sp)
                if (busy && progress > 0f) {
                    androidx.compose.material3.LinearProgressIndicator(progress = { progress }, color = palette.yellow, modifier = Modifier.fillMaxWidth())
                }
                val found = release
                val newer = found != null && found.versionCode > BuildConfig.VERSION_CODE
                Box(
                    Modifier.fillMaxWidth().height(60.dp).clip(RoundedCornerShape(20.dp)).background(if (busy) palette.surface3 else palette.yellow)
                        .clickable(enabled = !busy) {
                            scope.launch {
                                busy = true
                                progress = 0f
                                try {
                                    if (newer && found != null) {
                                        status = "Baixando a versão ${found.versionCode}..."
                                        val apk = Updater.download(context, token, found) { progress = it }
                                        status = if (Updater.install(context, apk)) "Pronto! Confirme a instalação na tela do Android."
                                        else "Libere \"Instalar apps desta fonte\" para o Sintoniza e toque de novo."
                                    } else {
                                        status = "Procurando..."
                                        val latest = Updater.latest(token)
                                        release = latest
                                        status = when {
                                            latest == null -> "Nenhuma atualização publicada ainda (ou o código de acesso não permite ver o repositório)."
                                            latest.versionCode > BuildConfig.VERSION_CODE -> "Há uma versão nova: ${latest.versionCode}. Toque em \"Baixar e instalar\"."
                                            else -> "Você já está com a versão mais nova."
                                        }
                                    }
                                } catch (e: Exception) {
                                    status = e.message ?: "Não foi possível atualizar. Verifique a internet."
                                }
                                busy = false
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (busy) "Aguarde..." else if (newer) "Baixar e instalar" else "Procurar atualização", color = Color(0xFF2A2208), fontSize = 18.sp, fontWeight = FontWeight.Black)
                }
                TextButton(onClick = onDismiss, enabled = !busy, modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)) { Text("Fechar", color = palette.petrol, fontSize = 16.sp) }
            }
        }
    }
}
