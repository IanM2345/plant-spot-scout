package com.iangachoki.plantspotscout.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.iangachoki.plantspotscout.model.Plant
import com.iangachoki.plantspotscout.model.PlantType

/** One row per plant the user owns. */
@Entity(
    tableName = "plant",
    foreignKeys = [
        // RESTRICT: a plant type cannot be deleted while a plant still uses it.
        ForeignKey(
            entity = PlantTypeEntity::class,
            parentColumns = ["id"],
            childColumns = ["plantTypeId"],
            onDelete = ForeignKey.RESTRICT
        ),
        // SET_NULL: deleting a spot keeps the plant and leaves it without a spot.
        ForeignKey(
            entity = SpotEntity::class,
            parentColumns = ["id"],
            childColumns = ["currentSpotId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("plantTypeId"), Index("currentSpotId")]
)
data class PlantEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nickname: String,
    val plantTypeId: Long,
    val currentSpotId: Long?
)

/** The row only holds the type's id, so the caller passes the matching [type]. */
fun PlantEntity.toModel(type: PlantType) = Plant(id, nickname, type, currentSpotId)

fun Plant.toEntity(plantTypeId: Long) = PlantEntity(id, nickname, plantTypeId, currentSpotId)
