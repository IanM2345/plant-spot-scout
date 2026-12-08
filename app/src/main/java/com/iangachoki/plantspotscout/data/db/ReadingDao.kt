package com.iangachoki.plantspotscout.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Reads and writes the reading table. Readings are history, so there is no update. */
@Dao
interface ReadingDao {
    @Query("SELECT * FROM reading WHERE spotId = :spotId ORDER BY timestamp DESC")
    fun forSpot(spotId: Long): Flow<List<ReadingEntity>>

    /** Null when the spot has never been measured. */
    @Query("SELECT * FROM reading WHERE spotId = :spotId ORDER BY timestamp DESC LIMIT 1")
    suspend fun latestForSpot(spotId: Long): ReadingEntity?

    @Insert
    suspend fun insert(reading: ReadingEntity): Long

    @Delete
    suspend fun delete(reading: ReadingEntity)
}
