package com.iangachoki.plantspotscout

import com.iangachoki.plantspotscout.data.db.LightBandConverter
import com.iangachoki.plantspotscout.model.LightBand
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LightBandConverterTest {
    private val converter = LightBandConverter()

    @Test
    fun everyBandRoundTrips() {
        LightBand.entries.forEach { assertEquals(it, converter.fromName(converter.toName(it))) }
    }

    @Test
    fun nullStaysNull() {
        assertNull(converter.toName(null))
        assertNull(converter.fromName(null))
    }
}
