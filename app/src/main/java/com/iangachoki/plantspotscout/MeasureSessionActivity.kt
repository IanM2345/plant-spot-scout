package com.iangachoki.plantspotscout

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.lifecycle.lifecycleScope
import com.iangachoki.plantspotscout.data.PlantRepository
import com.iangachoki.plantspotscout.model.SessionReading
import com.iangachoki.plantspotscout.ui.measure.MeasureSessionScreen
import com.iangachoki.plantspotscout.ui.theme.PlantSpotScoutTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Measures the light in one spot. Spot Detail starts it for a result with [newIntent] and
 * gets the session back
 * with [readingFrom].
 */
class MeasureSessionActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val spotId = intent.getLongExtra(EXTRA_SPOT_ID, -1L)
        val repository = PlantRepository.getInstance(this)
        // The name comes from Room, so it is blank for the first moment.
        val spotNameFlow = repository.spot(spotId).map { it?.name.orEmpty() }
        enableEdgeToEdge()
        setContent {
            PlantSpotScoutTheme {
                val spotName by spotNameFlow.collectAsState(initial = "")
                // Loaded once from the saved readings; null until it arrives.
                val previousHpa by produceState<Float?>(null) { value = repository.lastPressure(spotId) }
                // The screen reads demo mode once when it starts, so wait for the saved value.
                val demoMode by produceState<Boolean?>(null) { value = repository.demoMode.first() }
                demoMode?.let { demo ->
                MeasureSessionScreen(
                    spotName = spotName,
                    previousHpa = previousHpa,
                    startWithRandom = demo,
                    demoModeOn = demo,
                    onTurnOnDemo = { lifecycleScope.launch { repository.setDemoMode(true) } },
                    onCancel = ::finish,
                    onUseReading = { session ->
                        setResult(RESULT_OK, resultIntent(session))
                        finish()
                    }
                )
                }
            }
        }
    }

    companion object {
        private const val EXTRA_SPOT_ID = "com.iangachoki.plantspotscout.extra.SPOT_ID"

        // Result extras. A missing environment extra means the value is null.
        private const val EXTRA_LUX = "com.iangachoki.plantspotscout.extra.LUX"
        private const val EXTRA_SAMPLE_COUNT = "com.iangachoki.plantspotscout.extra.SAMPLE_COUNT"
        private const val EXTRA_SKIPPED_COUNT = "com.iangachoki.plantspotscout.extra.SKIPPED_COUNT"
        private const val EXTRA_HUMIDITY = "com.iangachoki.plantspotscout.extra.HUMIDITY"
        private const val EXTRA_TEMPERATURE = "com.iangachoki.plantspotscout.extra.TEMPERATURE"
        private const val EXTRA_PRESSURE = "com.iangachoki.plantspotscout.extra.PRESSURE"

        private fun resultIntent(session: SessionReading): Intent = Intent()
            .putExtra(EXTRA_LUX, session.lux)
            .putExtra(EXTRA_SAMPLE_COUNT, session.sampleCount)
            .putExtra(EXTRA_SKIPPED_COUNT, session.skippedCount)
            .apply {
                session.humidity?.let { putExtra(EXTRA_HUMIDITY, it) }
                session.temperatureC?.let { putExtra(EXTRA_TEMPERATURE, it) }
                session.pressureHpa?.let { putExtra(EXTRA_PRESSURE, it) }
            }

        /** Reads a result back; null when [data] carries no reading. */
        fun readingFrom(data: Intent?): SessionReading? {
            if (data == null || !data.hasExtra(EXTRA_LUX)) return null
            fun optional(key: String) = if (data.hasExtra(key)) data.getFloatExtra(key, 0f) else null
            return SessionReading(
                lux = data.getFloatExtra(EXTRA_LUX, 0f),
                sampleCount = data.getIntExtra(EXTRA_SAMPLE_COUNT, 0),
                skippedCount = data.getIntExtra(EXTRA_SKIPPED_COUNT, 0),
                humidity = optional(EXTRA_HUMIDITY),
                temperatureC = optional(EXTRA_TEMPERATURE),
                pressureHpa = optional(EXTRA_PRESSURE)
            )
        }

        fun newIntent(context: Context, spotId: Long): Intent =
            Intent(context, MeasureSessionActivity::class.java).putExtra(EXTRA_SPOT_ID, spotId)
    }
}
