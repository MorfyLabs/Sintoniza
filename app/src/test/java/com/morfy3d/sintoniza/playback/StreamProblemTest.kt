package com.morfy3d.sintoniza.playback

import androidx.media3.common.PlaybackException
import org.junit.Assert.assertEquals
import org.junit.Test
import java.net.UnknownHostException

class StreamProblemTest {
    @Test
    fun httpStatusExplainsWhatTheServerDid() {
        val code = PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS
        assertEquals("O endereço dessa rádio não existe mais.", failureReason(code, emptyList(), 404))
        assertEquals("O servidor da rádio está com problema.", failureReason(code, emptyList(), 503))
    }

    @Test
    fun unknownHostWinsOverGenericConnectionFailure() {
        assertEquals(
            "Não encontrei o endereço da rádio. Ela pode ter saído do ar.",
            failureReason(PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED, listOf(UnknownHostException("x")))
        )
    }
}
