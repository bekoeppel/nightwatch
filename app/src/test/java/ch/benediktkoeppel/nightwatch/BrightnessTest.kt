package ch.benediktkoeppel.nightwatch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BrightnessTest {
    @Test
    fun darkRoomUsesMinimumBacklightAndDimsColors() {
        val level = Brightness.level(lux = 0f, setting = 0.3f)
        assertEquals(0f, Brightness.window(level), 0f)
        assertTrue(Brightness.colorScale(level) in 0.2f..0.7f)
    }

    @Test
    fun daylightUsesFullColorsAndABrightScreen() {
        val level = Brightness.level(lux = 5000f, setting = 0.3f)
        assertEquals(1f, Brightness.colorScale(level), 0f)
        assertTrue(Brightness.window(level) > 0.8f)
    }

    @Test
    fun levelRisesWithLightAndSetting() {
        val byLight = listOf(0f, 1f, 10f, 100f, 1000f).map { Brightness.level(it, 0.3f) }
        assertEquals(byLight.sorted().distinct(), byLight)
        val bySetting = listOf(0f, 0.3f, 0.6f, 1f).map { Brightness.level(0f, it) }
        assertEquals(bySetting.sorted().distinct(), bySetting)
    }
}
