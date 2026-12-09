package com.iangachoki.plantspotscout.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.iangachoki.plantspotscout.model.LightBand
import com.iangachoki.plantspotscout.model.PlantType

/** One row per kind of plant. The model has no id or care note, so those live only here. */
@Entity(tableName = "plant_type")
@TypeConverters(LightBandConverter::class)
data class PlantTypeEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val scientificName: String,
    val lightNeeds: LightBand,
    val careNote: String?
)

fun PlantTypeEntity.toModel() = PlantType(name, lightNeeds, scientificName)

fun PlantType.toEntity(id: Long, careNote: String? = null) =
    PlantTypeEntity(id, name, scientificName, lightNeeds, careNote)
