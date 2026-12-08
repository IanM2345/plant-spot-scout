package com.iangachoki.plantspotscout.data.db

import androidx.room.TypeConverter
import com.iangachoki.plantspotscout.model.LightBand

/** Stores a [LightBand] by name, so reordering the enum does not change saved data. */
class LightBandConverter {
    @TypeConverter
    fun toName(band: LightBand?): String? = band?.name

    @TypeConverter
    fun fromName(name: String?): LightBand? = name?.let(LightBand::valueOf)
}
