package com.iangachoki.plantspotscout.model

import com.iangachoki.plantspotscout.R

// Limits for the advice lines: temperature in °C, humidity in %.
const val COLD_BELOW_C = 15f
const val HOT_ABOVE_C = 30f
const val DRY_BELOW_PERCENT = 40f
const val HUMID_ABOVE_PERCENT = 60f

/** A pressure drop (hPa) bigger than this since the spot's last reading means cloud is likely. */
const val CLOUD_DROP_HPA = 2f

/** String resource id of the temperature advice, or null when there is none (or no value). */
fun temperatureAdvice(celsius: Float?): Int? = when {
    celsius == null -> null
    celsius < COLD_BELOW_C -> R.string.advice_cold
    celsius > HOT_ABOVE_C -> R.string.advice_hot
    else -> null
}

/** String resource id of the humidity advice, or null when there is none (or no value). */
fun humidityAdvice(percent: Float?): Int? = when {
    percent == null -> null
    percent < DRY_BELOW_PERCENT -> R.string.advice_dry
    percent > HUMID_ABOVE_PERCENT -> R.string.advice_humid
    else -> null
}

/**
 * True when the pressure fell by more than [CLOUD_DROP_HPA] since the spot's last reading.
 * It compares with the spot's last reading because pressure barely changes within one session.
 * The last readings live in memory, so they reset on restart until Room is added in Milestone 3.
 */
fun cloudLikely(previousHpa: Float?, currentHpa: Float?): Boolean =
    previousHpa != null && currentHpa != null && previousHpa - currentHpa > CLOUD_DROP_HPA
