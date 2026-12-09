package com.iangachoki.plantspotscout

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.iangachoki.plantspotscout.data.PlantRepository
import com.iangachoki.plantspotscout.ui.measure.MeasureSessionScreen
import com.iangachoki.plantspotscout.ui.theme.PlantSpotScoutTheme
import kotlinx.coroutines.flow.map

/**
 * Measures the light in one spot. Spot Detail starts it for a result with [newIntent] and
 * gets the average reading back in [EXTRA_LUX].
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
                MeasureSessionScreen(
                    spotName = spotName,
                    previousHpa = repository.lastPressure(spotId),
                    onPressureSaved = { repository.setLastPressure(spotId, it) },
                    startWithRandom = repository.demoMode.value,
                    demoModeOn = repository.demoMode.value,
                    onTurnOnDemo = { repository.setDemoMode(true) },
                    onCancel = ::finish,
                    onUseReading = { lux ->
                        setResult(RESULT_OK, Intent().putExtra(EXTRA_LUX, lux))
                        finish()
                    }
                )
            }
        }
    }

    companion object {
        private const val EXTRA_SPOT_ID = "com.iangachoki.plantspotscout.extra.SPOT_ID"

        /** Average lux of the session, sent back in the result intent. */
        const val EXTRA_LUX = "com.iangachoki.plantspotscout.extra.LUX"

        fun newIntent(context: Context, spotId: Long): Intent =
            Intent(context, MeasureSessionActivity::class.java).putExtra(EXTRA_SPOT_ID, spotId)
    }
}
