package com.iangachoki.plantspotscout

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import com.iangachoki.plantspotscout.ui.SpotsViewModel
import com.iangachoki.plantspotscout.ui.plants.AddPlantScreen
import com.iangachoki.plantspotscout.ui.theme.PlantSpotScoutTheme
import kotlinx.coroutines.launch

/**
 * Adds a plant. Start it with [newIntent] for a result; on save the result carries [EXTRA_PLANT_ID].
 */
class AddPlantActivity : ComponentActivity() {

    private val viewModel: SpotsViewModel by viewModels()
    private var saving = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val preselected = intent.getLongExtra(EXTRA_TYPE_ID, 0)
        enableEdgeToEdge()
        setContent {
            PlantSpotScoutTheme {
                val types by viewModel.plantTypes.collectAsState()
                AddPlantScreen(
                    types = types,
                    preselectedTypeId = preselected,
                    onClose = ::finish,
                    onAdd = { type, nickname ->
                        // A second tap must not save a second plant.
                        if (!saving) {
                            saving = true
                            lifecycleScope.launch {
                                val id = viewModel.addPlant(nickname, type)
                                setResult(RESULT_OK, Intent().putExtra(EXTRA_PLANT_ID, id))
                                finish()
                            }
                        }
                    }
                )
            }
        }
    }

    companion object {
        private const val EXTRA_TYPE_ID = "com.iangachoki.plantspotscout.extra.PLANT_TYPE_ID"
        const val EXTRA_PLANT_ID = "com.iangachoki.plantspotscout.extra.PLANT_ID"

        /** [typeId] preselects a plant type; 0 means none. */
        fun newIntent(context: Context, typeId: Long = 0): Intent =
            Intent(context, AddPlantActivity::class.java).putExtra(EXTRA_TYPE_ID, typeId)
    }
}
