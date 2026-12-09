package com.iangachoki.plantspotscout.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Reads and writes the plant table. */
@Dao
interface PlantDao {
    @Query("SELECT * FROM plant")
    fun getAll(): Flow<List<PlantEntity>>

    @Query("SELECT * FROM plant WHERE id = :id")
    suspend fun getById(id: Long): PlantEntity?

    @Insert
    suspend fun insert(plant: PlantEntity): Long

    @Update
    suspend fun update(plant: PlantEntity)

    @Delete
    suspend fun delete(plant: PlantEntity)

    @Query("DELETE FROM plant")
    suspend fun deleteAll()
}
