package com.iangachoki.plantspotscout.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Reads and seeds the plant_type table. */
@Dao
interface PlantTypeDao {
    @Query("SELECT * FROM plant_type")
    fun getAll(): Flow<List<PlantTypeEntity>>

    @Query("SELECT * FROM plant_type WHERE id = :id")
    suspend fun getById(id: Long): PlantTypeEntity?

    @Insert
    suspend fun insertAll(types: List<PlantTypeEntity>)

    @Query("SELECT COUNT(*) FROM plant_type")
    suspend fun count(): Int
}
