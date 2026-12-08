package com.iangachoki.plantspotscout.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** One row per measure session at a spot. A sensor the phone lacks is stored as null, never 0. */
@Entity(
    tableName = "reading",
    foreignKeys = [
        // CASCADE: a reading means nothing without its spot, so it is deleted with it.
        ForeignKey(
            entity = SpotEntity::class,
            parentColumns = ["id"],
            childColumns = ["spotId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("spotId")]
)
data class ReadingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val spotId: Long,
    val averageLux: Float,
    val sampleCount: Int,
    val skippedCount: Int,
    val humidity: Float?,
    val temperatureC: Float?,
    val pressureHpa: Float?,
    /** Epoch millis. */
    val timestamp: Long
)
