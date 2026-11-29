package com.iangachoki.plantspotscout

import com.iangachoki.plantspotscout.R
import com.iangachoki.plantspotscout.model.CLOUD_DROP_HPA
import com.iangachoki.plantspotscout.model.COLD_BELOW_C
import com.iangachoki.plantspotscout.model.DRY_BELOW_PERCENT
import com.iangachoki.plantspotscout.model.HOT_ABOVE_C
import com.iangachoki.plantspotscout.model.HUMID_ABOVE_PERCENT
import com.iangachoki.plantspotscout.model.cloudLikely
import com.iangachoki.plantspotscout.model.humidityAdvice
import com.iangachoki.plantspotscout.model.temperatureAdvice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EnvironmentAdviceTest {

    private val previousHpa = 1_010f

    @Test
    fun coldTemperatureGivesColdAdvice() {
        assertEquals(R.string.advice_cold, temperatureAdvice(14f))
    }

    @Test
    fun hotTemperatureGivesHotAdvice() {
        assertEquals(R.string.advice_hot, temperatureAdvice(31f))
    }

    @Test
    fun comfortableTemperatureGivesNoAdvice() {
        assertNull(temperatureAdvice(22f))
    }

    @Test
    fun missingTemperatureGivesNoAdvice() {
        assertNull(temperatureAdvice(null))
    }

    @Test
    fun temperatureOnTheThresholdsGivesNoAdvice() {
        assertNull(temperatureAdvice(COLD_BELOW_C))
        assertNull(temperatureAdvice(HOT_ABOVE_C))
    }

    @Test
    fun dryHumidityGivesDryAdvice() {
        assertEquals(R.string.advice_dry, humidityAdvice(35f))
    }

    @Test
    fun highHumidityGivesHumidAdvice() {
        assertEquals(R.string.advice_humid, humidityAdvice(65f))
    }

    @Test
    fun comfortableHumidityGivesNoAdvice() {
        assertNull(humidityAdvice(50f))
    }

    @Test
    fun missingHumidityGivesNoAdvice() {
        assertNull(humidityAdvice(null))
    }

    @Test
    fun humidityOnTheThresholdsGivesNoAdvice() {
        assertNull(humidityAdvice(DRY_BELOW_PERCENT))
        assertNull(humidityAdvice(HUMID_ABOVE_PERCENT))
    }

    @Test
    fun dropBiggerThanTheLimitMeansCloud() {
        assertTrue(cloudLikely(previousHpa, previousHpa - (CLOUD_DROP_HPA + 1f)))
    }

    @Test
    fun smallDropMeansNoCloud() {
        assertFalse(cloudLikely(previousHpa, previousHpa - (CLOUD_DROP_HPA - 1f)))
    }

    @Test
    fun risingPressureMeansNoCloud() {
        assertFalse(cloudLikely(previousHpa, previousHpa + CLOUD_DROP_HPA + 1f))
    }

    @Test
    fun missingPreviousPressureMeansNoCloud() {
        assertFalse(cloudLikely(null, previousHpa))
    }

    @Test
    fun missingCurrentPressureMeansNoCloud() {
        assertFalse(cloudLikely(previousHpa, null))
    }
}
