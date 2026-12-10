package com.iangachoki.plantspotscout

import com.iangachoki.plantspotscout.model.TimeOfDay
import com.iangachoki.plantspotscout.model.readingDate
import com.iangachoki.plantspotscout.model.timeOfDay
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class ReadingFormatTest {
    private val now = LocalDate.of(2026, 12, 10)

    private fun format(day: Int, hour: Int, minute: Int) =
        readingDate(LocalDateTime.of(2026, 12, day, hour, minute), now, "Today", "Yesterday")

    @Test
    fun today() = assertEquals("Today, 09:12", format(10, 9, 12))

    @Test
    fun yesterday() = assertEquals("Yesterday, 13:05", format(9, 13, 5))

    @Test
    fun older() = assertEquals("Mon 7 Dec, 12:40", format(7, 12, 40))

    @Test
    fun morningEndsAtEleven() {
        assertEquals(TimeOfDay.MORNING, timeOfDay(LocalTime.of(10, 59)))
        assertEquals(TimeOfDay.MIDDAY, timeOfDay(LocalTime.of(11, 0)))
    }

    @Test
    fun middayIncludesFifteen() = assertEquals(TimeOfDay.MIDDAY, timeOfDay(LocalTime.of(15, 0)))

    @Test
    fun eveningStartsAfterFifteen() = assertEquals(TimeOfDay.EVENING, timeOfDay(LocalTime.of(15, 1)))
}
