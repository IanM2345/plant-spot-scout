package com.iangachoki.plantspotscout.data.db

import com.iangachoki.plantspotscout.model.LightBand

/** The built-in plant types, shared by the database seed and PlantRepository. Ids must never change. */
val seedPlantTypes = listOf(
    PlantTypeEntity(1, "Snake plant", "Dracaena trifasciata", LightBand.LOW, careNote = null),
    PlantTypeEntity(2, "Pothos", "Epipremnum aureum", LightBand.MEDIUM, careNote = null),
    PlantTypeEntity(3, "Monstera", "Monstera deliciosa", LightBand.BRIGHT_INDIRECT, careNote = null),
    PlantTypeEntity(4, "Aloe vera", "Aloe vera", LightBand.DIRECT, careNote = null),
    PlantTypeEntity(5, "Peace lily", "Spathiphyllum wallisii", LightBand.LOW, careNote = null)
)
