package com.iangachoki.plantspotscout

import com.iangachoki.plantspotscout.data.db.PlantEntity
import com.iangachoki.plantspotscout.data.db.seedPlantTypes
import com.iangachoki.plantspotscout.data.db.toEntity
import com.iangachoki.plantspotscout.data.db.toModel
import org.junit.Assert.assertEquals
import org.junit.Test

class PlantMappingTest {

    @Test
    fun plantRowRoundTrips_keepingTheTypeId() {
        val row = PlantEntity(id = 7, nickname = "Spike", plantTypeId = 4, currentSpotId = 2)
        val type = seedPlantTypes.first { it.id == row.plantTypeId }.toModel()
        assertEquals(row, row.toModel(type).toEntity())
    }
}
