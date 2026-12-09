package com.iangachoki.plantspotscout.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.iangachoki.plantspotscout.model.LightBand
import kotlinx.coroutines.flow.Flow

/** Reads and writes the spot table. The flows emit again after every change. */
@Dao
interface SpotDao {
    @Query("SELECT * FROM spot")
    fun getAll(): Flow<List<SpotEntity>>

    /** Emits null when there is no spot with this id, for example after a delete. */
    @Query("SELECT * FROM spot WHERE id = :id")
    fun getById(id: Long): Flow<SpotEntity?>

    @Insert
    suspend fun insert(spot: SpotEntity): Long

    @Update
    suspend fun update(spot: SpotEntity)

    @Delete
    suspend fun delete(spot: SpotEntity)

    @Query("UPDATE spot SET name = :name, room = :room WHERE id = :id")
    suspend fun updateDetails(id: Long, name: String, room: String)

    @Query("UPDATE spot SET lightBand = :lightBand WHERE id = :id")
    suspend fun updateLightBand(id: Long, lightBand: LightBand)

    @Query("UPDATE spot SET photoUri = :photoUri WHERE id = :id")
    suspend fun updatePhoto(id: Long, photoUri: String)

    @Query("DELETE FROM spot WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM spot")
    suspend fun deleteAll()
}
