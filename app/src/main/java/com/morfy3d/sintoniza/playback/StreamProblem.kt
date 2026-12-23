package com.morfy3d.sintoniza.playback

import androidx.media3.common.PlaybackException
import androidx.media3.datasource.HttpDataSource
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

/** O que a tela mostra quando uma rádio não começa a tocar. */
data class StreamProblem(
    val reason: String,
    val status: String,
    val gaveUp: Boolean = false
)

/**
 * Motivo da última falha, anotado pelo serviço: o erro que chega à tela pela sessão de mídia
 * perde o código HTTP e parte da causa original. Serviço e tela rodam no mesmo processo.
 */
object PlaybackDiagnostics {
    var lastReason: String? = null
}

fun failureReason(error: PlaybackException): String {
    val causes = generateSequence(error.cause) { it.cause }.take(8).toList()
    val httpStatus = causes.filterIsInstance<HttpDataSource.InvalidResponseCodeException>().firstOrNull()?.responseCode
    return failureReason(error.errorCode, causes, httpStatus)
}

fun failureReason(errorCode: Int, causes: List<Throwable>, httpStatus: Int? = null): String = when {
    httpStatus == 404 || httpStatus == 410 -> "O endereço dessa rádio não existe mais."
    httpStatus == 401 || httpStatus == 403 -> "O servidor da rádio recusou o acesso."
    httpStatus == 429 -> "O servidor da rádio está lotado no momento."
    httpStatus != null && httpStatus >= 500 -> "O servidor da rádio está com problema."
    httpStatus != null -> "O servidor da rádio respondeu com erro ($httpStatus)."
    causes.any { it is UnknownHostException } -> "Não encontrei o endereço da rádio. Ela pode ter saído do ar."
    causes.any { it is SSLException } -> "A conexão segura com a rádio falhou."
    causes.any { it is SocketTimeoutException } ||
        errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT -> "O servidor da rádio não respondeu a tempo."
    errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED -> "Não consegui conectar à rádio. Ela pode estar fora do ar."
    // 3xxx: leitura do formato; 4xxx: decodificação do áudio.
    errorCode in 3000..4999 -> "A rádio está transmitindo algo que o celular não consegue tocar."
    else -> "A transmissão da rádio foi interrompida."
}
