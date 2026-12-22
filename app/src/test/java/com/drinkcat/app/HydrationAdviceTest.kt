package com.drinkcat.app

import com.drinkcat.app.domain.Gender
import com.drinkcat.app.domain.HydrationAdvice
import com.drinkcat.app.domain.UserSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HydrationAdviceTest {
    @Test
    fun baseGoalDependsOnGender() {
        assertEquals(2500, HydrationAdvice.baseGoalMl(Gender.Male))
        assertEquals(2200, HydrationAdvice.baseGoalMl(Gender.Female))
        assertEquals(2300, HydrationAdvice.baseGoalMl(Gender.Unspecified))
    }

    @Test
    fun hotWeatherIncreasesGoal() {
        val base = 2300
        val adjusted = HydrationAdvice.adjustGoalMl(base, 34f)
        assertTrue(adjusted > base)
        assertTrue(adjusted <= 4000)
    }

    @Test
    fun coldWeatherSlightlyLowersGoal() {
        val adjusted = HydrationAdvice.adjustGoalMl(2300, 5f)
        assertEquals(2185, adjusted)
    }

    @Test
    fun intervalStaysWithinBounds() {
        val interval = HydrationAdvice.intervalMinutes(2300)
        assertTrue(interval in 45..120)
    }

    @Test
    fun manualSettingsOverrideAdvice() {
        val settings = UserSettings(manualGoalMl = 1800, manualIntervalMin = 60)
        val advice = HydrationAdvice.fallbackAdvice(Gender.Unspecified)
        assertEquals(1800, HydrationAdvice.effectiveGoalMl(settings, advice))
        assertEquals(60, HydrationAdvice.effectiveIntervalMin(settings, advice))
    }

    @Test
    fun weatherCodeMapsToChinese() {
        assertEquals("晴", HydrationAdvice.weatherCodeToZh(0))
        assertEquals("多云", HydrationAdvice.weatherCodeToZh(2))
        assertEquals("雨", HydrationAdvice.weatherCodeToZh(63))
        assertEquals("雷阵雨", HydrationAdvice.weatherCodeToZh(95))
    }

    @Test
    fun zeroMeansUseSmartAdvice() {
        val settings = UserSettings(manualGoalMl = 0, manualIntervalMin = 0)
        val advice = HydrationAdvice.fallbackAdvice(Gender.Female)
        assertEquals(2200, HydrationAdvice.effectiveGoalMl(settings, advice))
        assertEquals(advice.reminderIntervalMinutes, HydrationAdvice.effectiveIntervalMin(settings, advice))
    }
}
