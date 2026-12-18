package com.morfy3d.sintoniza.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RadioStationTest {
    @Test
    fun distanceUsesGreatCircleDistance() {
        val distance = distanceKm(0.0, 0.0, 0.0, 1.0)
        assertTrue(distance in 111.0..111.3)
    }

    @Test
    fun distanceFormattingIsReadableInBrazilianPortuguese() {
        assertEquals("450 m de você", formatDistance(0.45))
        assertEquals("2,5 km de você", formatDistance(2.5))
    }
}
