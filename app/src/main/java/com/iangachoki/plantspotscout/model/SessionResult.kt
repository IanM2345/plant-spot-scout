package com.iangachoki.plantspotscout.model

/** A session needs at least this share of all samples kept, or the phone moved too much. */
const val MIN_KEPT_FRACTION = 0.5f

/** What a finished session hands back. The defaults describe a reading entered by hand. */
data class SessionReading(
    val lux: Float,
    val sampleCount: Int = 0,
    val skippedCount: Int = 0,
    val humidity: Float? = null,
    val temperatureC: Float? = null,
    val pressureHpa: Float? = null
)

/** Mean of the kept samples, or null when there are none. */
fun averageLux(samples: List<Float>): Float? = if (samples.isEmpty()) null else samples.average().toFloat()

/** The no-light-sensor screen shows only when the phone has no sensor and demo mode is off. */
fun showNoSensorScreen(hasLightSensor: Boolean, demoModeOn: Boolean): Boolean = !hasLightSensor && !demoModeOn

/** True when too few samples were kept (kept < skipped at the default 0.5). */
fun tooMuchMovement(kept: Int, skipped: Int): Boolean = kept < MIN_KEPT_FRACTION * (kept + skipped)
