package com.iangachoki.plantspotscout.data

import android.content.Context
import android.net.Uri
import com.iangachoki.plantspotscout.data.db.AppDatabase
import com.iangachoki.plantspotscout.data.db.PlantDao
import com.iangachoki.plantspotscout.data.db.PlantTypeDao
import com.iangachoki.plantspotscout.data.db.ReadingDao
import com.iangachoki.plantspotscout.data.db.ReadingEntity
import com.iangachoki.plantspotscout.data.db.SpotDao
import com.iangachoki.plantspotscout.data.db.toEntity
import com.iangachoki.plantspotscout.data.db.toModel
import com.iangachoki.plantspotscout.model.LightBand
import com.iangachoki.plantspotscout.model.Plant
import com.iangachoki.plantspotscout.model.PlantType
import com.iangachoki.plantspotscout.model.SessionReading
import com.iangachoki.plantspotscout.model.Spot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

/** The band a spot should take once [deletedId] is gone; null means keep the current one. */
internal fun bandAfterDelete(newestFirst: List<ReadingEntity>, deletedId: Long): LightBand? =
    if (newestFirst.firstOrNull()?.id != deletedId) null
    else newestFirst.getOrNull(1)?.let { LightBand.fromLux(it.averageLux) }

/**
 * Spots, plants and plant types come from Room. Demo mode comes from [SettingsStore].
 */
class PlantRepository private constructor(
    private val spotDao: SpotDao,
    private val plantDao: PlantDao,
    private val readingDao: ReadingDao,
    plantTypeDao: PlantTypeDao,
    private val settings: SettingsStore
) {

    // Room flows emit again after every write, so nothing here is updated by hand.
    val spots: Flow<List<Spot>> = spotDao.getAll().map { rows -> rows.map { it.toModel() } }

    val plantTypes: Flow<List<PlantType>> = plantTypeDao.getAll().map { rows -> rows.map { it.toModel() } }

    // A plant row only holds its type's id, so the two tables are joined here.
    val plants: Flow<List<Plant>> = combine(plantDao.getAll(), plantTypes) { rows, types ->
        val byId = types.associateBy { it.id }
        rows.mapNotNull { row -> byId[row.plantTypeId]?.let { row.toModel(it) } }
    }

    /** Emits null when there is no spot with this id. */
    fun spot(id: Long): Flow<Spot?> = spotDao.getById(id).map { it?.toModel() }

    /** The spot's history, newest first. */
    fun readings(spotId: Long): Flow<List<ReadingEntity>> = readingDao.forSpot(spotId)

    /** When on, Measure Session starts with simulated readings instead of the slider. */
    val demoMode: Flow<Boolean> = settings.demoMode

    suspend fun setDemoMode(enabled: Boolean) = settings.setDemoMode(enabled)

    /** Pressure (hPa) of the spot's last saved reading; null if it has none. */
    suspend fun lastPressure(spotId: Long): Float? =
        withContext(Dispatchers.IO) { readingDao.latestForSpot(spotId)?.pressureHpa }

    // NonCancellable: a write must still finish if its screen closes right away, as after Delete.
    private suspend fun <T> write(block: suspend () -> T): T =
        withContext(Dispatchers.IO + NonCancellable) { block() }

    /** Removes every spot and plant and resets the settings. Plant types stay. */
    suspend fun clearAll() {
        write {
            val photos = spotDao.getAll().first().map { it.photoUri }
            plantDao.deleteAll()
            spotDao.deleteAll()
            settings.reset()
            photos.forEach(::deletePhoto)
        }
    }

    suspend fun addSpot(name: String, room: String, lightBand: LightBand = LightBand.MEDIUM): Long =
        write { spotDao.insert(Spot(0, name.trim(), room, lightBand).toEntity()) }

    // Single-column updates, so two quick writes to one spot cannot overwrite each other.
    suspend fun updateSpot(id: Long, name: String, room: String) =
        write { spotDao.updateDetails(id, name.trim(), room) }

    suspend fun updateLightBand(id: Long, lightBand: LightBand) =
        write { spotDao.updateLightBand(id, lightBand) }

    /** Adds one row to the spot's reading history, stamped with the current time. */
    suspend fun addReading(spotId: Long, session: SessionReading): Long = write {
        readingDao.insert(
            ReadingEntity(
                spotId = spotId,
                averageLux = session.lux,
                sampleCount = session.sampleCount,
                skippedCount = session.skippedCount,
                humidity = session.humidity,
                temperatureC = session.temperatureC,
                pressureHpa = session.pressureHpa,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    /** Deletes a reading. If it was the latest, the spot takes the band of the one before it. */
    suspend fun deleteReading(reading: ReadingEntity) = write {
        val band = bandAfterDelete(readingDao.forSpot(reading.spotId).first(), reading.id)
        readingDao.delete(reading)
        band?.let { spotDao.updateLightBand(reading.spotId, it) }
    }

    suspend fun updatePhoto(id: Long, photoUri: String) =
        write { spotDao.updatePhoto(id, photoUri) }

    /** Removes the spot. The database leaves its plants without a spot. */
    suspend fun deleteSpot(id: Long) {
        write {
            val photo = spotDao.getById(id).first()?.photoUri
            spotDao.deleteById(id)
            deletePhoto(photo)
        }
    }

    // File.delete returns false for a missing file, so nothing to ignore.
    private fun deletePhoto(uri: String?) {
        uri?.let { Uri.parse(it).path }?.let { File(it).delete() }
    }

    suspend fun addPlant(nickname: String, type: PlantType, spotId: Long?): Long =
        write { plantDao.insert(Plant(0, nickname.trim(), type, spotId).toEntity()) }

    suspend fun updatePlant(plant: Plant) = write { plantDao.update(plant.toEntity()) }

    suspend fun deletePlant(plant: Plant) = write { plantDao.delete(plant.toEntity()) }

    companion object {
        val rooms = listOf("Living room", "Bedroom", "Kitchen", "Bathroom", "Balcony", "Office")

        @Volatile
        private var instance: PlantRepository? = null

        fun getInstance(context: Context): PlantRepository = instance ?: synchronized(this) {
            instance ?: AppDatabase.getInstance(context).let { db ->
                PlantRepository(db.spotDao(), db.plantDao(), db.readingDao(), db.plantTypeDao(), SettingsStore(context)).also { instance = it }
            }
        }
    }
}
