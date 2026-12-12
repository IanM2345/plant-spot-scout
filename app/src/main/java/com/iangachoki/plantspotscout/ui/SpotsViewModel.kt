package com.iangachoki.plantspotscout.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.iangachoki.plantspotscout.data.PlantRepository
import com.iangachoki.plantspotscout.data.db.ReadingEntity
import com.iangachoki.plantspotscout.model.LightBand
import com.iangachoki.plantspotscout.model.Plant
import com.iangachoki.plantspotscout.model.PlantType
import com.iangachoki.plantspotscout.model.SessionReading
import com.iangachoki.plantspotscout.model.Spot
import com.iangachoki.plantspotscout.model.rankSpots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Exposes spots and plants from [PlantRepository] to the UI.
 */
class SpotsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PlantRepository.getInstance(application)

    // Empty until Room answers. These only update while a screen is collecting them.
    val spots: StateFlow<List<Spot>> = repository.spots.asState()
    val plants: StateFlow<List<Plant>> = repository.plants.asState()
    val plantTypes: StateFlow<List<PlantType>> = repository.plantTypes.asState()
    val rooms: List<String> = PlantRepository.rooms
    val demoMode: StateFlow<Boolean> =
        repository.demoMode.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private fun <T> Flow<List<T>>.asState(): StateFlow<List<T>> =
        stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun spot(id: Long): Flow<Spot?> = repository.spot(id)

    fun readings(spotId: Long): Flow<List<ReadingEntity>> = repository.readings(spotId)

    fun setDemoMode(enabled: Boolean) {
        viewModelScope.launch { repository.setDemoMode(enabled) }
    }

    fun clearAllData() {
        viewModelScope.launch { repository.clearAll() }
    }

    fun addSpot(name: String, room: String, lightBand: LightBand = LightBand.MEDIUM) {
        if (name.isBlank()) return
        viewModelScope.launch { repository.addSpot(name, room, lightBand) }
    }

    fun updateSpot(id: Long, name: String, room: String) {
        if (name.isBlank()) return
        viewModelScope.launch { repository.updateSpot(id, name, room) }
    }

    fun updateLightBand(id: Long, lightBand: LightBand) {
        viewModelScope.launch { repository.updateLightBand(id, lightBand) }
    }

    fun addReading(spotId: Long, session: SessionReading) {
        viewModelScope.launch { repository.addReading(spotId, session) }
    }

    fun deleteReading(reading: ReadingEntity) {
        viewModelScope.launch { repository.deleteReading(reading) }
    }

    fun updatePhoto(id: Long, photoUri: String) {
        viewModelScope.launch { repository.updatePhoto(id, photoUri) }
    }

    fun deleteSpot(id: Long) {
        viewModelScope.launch { repository.deleteSpot(id) }
    }

    /** Saves a plant with no spot yet and returns its id. A blank [nickname] becomes the type's name. */
    suspend fun addPlant(nickname: String, type: PlantType): Long =
        repository.addPlant(nickname.ifBlank { type.name }, type, spotId = null)

    fun updatePlant(plant: Plant) {
        if (plant.nickname.isBlank()) return
        viewModelScope.launch { repository.updatePlant(plant) }
    }

    fun deletePlant(plant: Plant) {
        viewModelScope.launch { repository.deletePlant(plant) }
    }

    /** Spots ordered from best to worst for [plant]. */
    fun rankSpotsFor(plant: Plant): List<Spot> = rankSpots(plant.type.lightNeeds, spots.value)
}
