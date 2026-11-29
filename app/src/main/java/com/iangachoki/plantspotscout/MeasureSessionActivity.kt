package com.iangachoki.plantspotscout

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.iangachoki.plantspotscout.data.PlantRepository
import com.iangachoki.plantspotscout.ui.measure.MeasureSessionScreen
import com.iangachoki.plantspotscout.ui.theme.PlantSpotScoutTheme

/**
 * Measures the light in one spot. Spot Detail starts it for a result with [newIntent] and
 * gets the average reading back in [EXTRA_LUX].
 */
class MeasureSessionActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val spotName = intent.getStringExtra(EXTRA_SPOT_NAME).orEmpty()
        val spotId = intent.getLongExtra(EXTRA_SPOT_ID, -1L)
        enableEdgeToEdge()
        setContent {
            PlantSpotScoutTheme {
                MeasureSessionScreen(
                    spotName = spotName,
                    previousHpa = PlantRepository.lastPressure(spotId),
                    onPressureSaved = { PlantRepository.setLastPressure(spotId, it) },
                    startWithRandom = PlantRepository.demoMode.value,
                    demoModeOn = PlantRepository.demoMode.value,
                    onTurnOnDemo = { PlantRepository.setDemoMode(true) },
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
        const val EXTRA_SPOT_NAME = "com.iangachoki.plantspotscout.extra.SPOT_NAME"
        private const val EXTRA_SPOT_ID = "com.iangachoki.plantspotscout.extra.SPOT_ID"

        /** Average lux of the session, sent back in the result intent. */
        const val EXTRA_LUX = "com.iangachoki.plantspotscout.extra.LUX"

        fun newIntent(context: Context, spotName: String, spotId: Long): Intent =
            Intent(context, MeasureSessionActivity::class.java)
                .putExtra(EXTRA_SPOT_NAME, spotName)
                .putExtra(EXTRA_SPOT_ID, spotId)
    }
}
