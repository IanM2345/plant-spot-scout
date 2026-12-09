package com.iangachoki.plantspotscout.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.iangachoki.plantspotscout.model.LightBand
import com.iangachoki.plantspotscout.model.Spot

/** One row per spot in the home. An id of 0 tells Room to assign the next one. */
@Entity(tableName = "spot")
@TypeConverters(LightBandConverter::class)
data class SpotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val room: String,
    val photoUri: String?,
    val lightBand: LightBand
)

fun SpotEntity.toModel() = Spot(id, name, room, lightBand, photoUri)

fun Spot.toEntity() = SpotEntity(id, name, room, photoUri, lightBand)
