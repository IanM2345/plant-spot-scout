package com.iangachoki.plantspotscout.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val clock = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)
private val dated = DateTimeFormatter.ofPattern("EEE d MMM, HH:mm", Locale.ENGLISH)

enum class TimeOfDay { MORNING, MIDDAY, EVENING }

/** "Today, 09:12", "Yesterday, 13:05" or "Mon 7 Dec, 12:40". */
fun readingDate(time: LocalDateTime, now: LocalDate, today: String, yesterday: String): String =
    when (time.toLocalDate()) {
        now -> "$today, ${clock.format(time)}"
        now.minusDays(1) -> "$yesterday, ${clock.format(time)}"
        else -> dated.format(time)
    }

/** Midday runs from 11:00 up to and including 15:00. */
fun timeOfDay(time: LocalTime): TimeOfDay = when {
    time.hour < 11 -> TimeOfDay.MORNING
    time.hour < 15 || (time.hour == 15 && time.minute == 0) -> TimeOfDay.MIDDAY
    else -> TimeOfDay.EVENING
}
