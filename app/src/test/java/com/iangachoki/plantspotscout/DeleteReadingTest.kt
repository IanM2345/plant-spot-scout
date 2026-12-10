package com.iangachoki.plantspotscout

import com.iangachoki.plantspotscout.data.bandAfterDelete
import com.iangachoki.plantspotscout.data.db.ReadingEntity
import com.iangachoki.plantspotscout.model.LightBand
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeleteReadingTest {
    private fun reading(id: Long, lux: Float) = ReadingEntity(id, 1, lux, 10, 0, null, null, null, id)
    private val newestFirst = listOf(reading(2, 20000f), reading(1, 100f))

    @Test
    fun deletingLatestTakesThePreviousBand() =
        assertEquals(LightBand.fromLux(100f), bandAfterDelete(newestFirst, 2))

    @Test
    fun deletingOlderKeepsTheBand() = assertNull(bandAfterDelete(newestFirst, 1))

    @Test
    fun deletingTheOnlyReadingKeepsTheBand() = assertNull(bandAfterDelete(newestFirst.take(1), 2))
}
