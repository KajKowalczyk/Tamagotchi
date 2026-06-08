package com.example.tamagotchi_app

import com.example.tamagotchi_app.data.CharacterPreferences
import com.example.tamagotchi_app.data.SharedPreferencesTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TamagotchiIntegrationTest {

    @Test
    fun testInitializationAndEggHatchingFlow() {
        val fakePrefs = SharedPreferencesTest()
        val prefs = CharacterPreferences(fakePrefs)
        val viewModel = TamagotchiViewModel()

        viewModel.initialize(prefs)
        assertFalse(viewModel.eggHatched.value)
        assertEquals(50, viewModel.stats.value.hunger)

        viewModel.hatchEgg()
        assertTrue(viewModel.eggHatched.value)

        assertTrue(fakePrefs.getBoolean("eggHatched", false))
    }

    @Test
    fun testStepsTrackingAndRewardsIntegration() {
        val fakePrefs = SharedPreferencesTest()
        val prefs = CharacterPreferences(fakePrefs)
        val viewModel = TamagotchiViewModel()

        viewModel.initialize(prefs)
        viewModel.hatchEgg()

        assertEquals(50, viewModel.stats.value.happiness)
        assertEquals(50, viewModel.stats.value.fatigue)

        viewModel.updateSteps(1000f)
        viewModel.updateSteps(1250f)
        assertEquals(250f, viewModel.steps.value, 0f)
        assertEquals(60, viewModel.stats.value.happiness)
        assertEquals(46, viewModel.stats.value.fatigue)

        viewModel.updateSteps(9050f)
        assertEquals(8050f, viewModel.steps.value, 0f)
        assertTrue(viewModel.goalReachedToday.value)
        assertEquals(100, viewModel.stats.value.happiness)
        assertEquals(0, viewModel.stats.value.fatigue)
    }

    @Test
    fun testCareActionsFeedDrinkSleepClean() {
        val fakePrefs = SharedPreferencesTest()
        val prefs = CharacterPreferences(fakePrefs)
        val viewModel = TamagotchiViewModel()

        viewModel.initialize(prefs)

        fakePrefs.edit()
            .putInt("hunger", 10)
            .putInt("thirst", 20)
            .putInt("cleanliness", 30)
            .putInt("fatigue", 20)
            .apply()

        val viewModel2 = TamagotchiViewModel()
        viewModel2.initialize(prefs)

        assertEquals(10, viewModel2.stats.value.hunger)
        assertEquals(20, viewModel2.stats.value.thirst)
        assertEquals(30, viewModel2.stats.value.cleanliness)
        assertEquals(20, viewModel2.stats.value.fatigue)

        val happinessBeforeFeed = viewModel2.stats.value.happiness
        viewModel2.feed()
        assertEquals(20, viewModel2.stats.value.hunger)
        assertEquals(happinessBeforeFeed + 5, viewModel2.stats.value.happiness)

        val happinessBeforeDrink = viewModel2.stats.value.happiness
        viewModel2.drink()
        assertEquals(30, viewModel2.stats.value.thirst)
        assertEquals(happinessBeforeDrink + 2, viewModel2.stats.value.happiness)

        val happinessBeforeClean = viewModel2.stats.value.happiness
        viewModel2.clean()
        assertEquals(40, viewModel2.stats.value.cleanliness)
        assertEquals(happinessBeforeClean + 2, viewModel2.stats.value.happiness)

        viewModel2.sleep()
        assertEquals(40, viewModel2.stats.value.fatigue)
    }

    @Test
    fun testGameTicksAndAutoSave() {
        val fakePrefs = SharedPreferencesTest()
        val prefs = CharacterPreferences(fakePrefs)
        val viewModel = TamagotchiViewModel()

        viewModel.initialize(prefs)

        repeat(5) {
            viewModel.tick()
        }
        assertEquals(49, viewModel.stats.value.hunger)
        assertEquals(49, viewModel.stats.value.thirst)
        assertEquals(49, viewModel.stats.value.cleanliness)
        assertEquals(50, viewModel.stats.value.fatigue)

        repeat(40) {
            viewModel.tick()
        }
        assertEquals(41, viewModel.stats.value.hunger)
        assertEquals(41, viewModel.stats.value.thirst)
        assertEquals(41, viewModel.stats.value.cleanliness)

        assertEquals(41, fakePrefs.getInt("hunger", 0))
        assertEquals(41, fakePrefs.getInt("thirst", 0))
    }

    @Test
    fun testOfflineProgressCalculationOnRestart() {
        val fakePrefs = SharedPreferencesTest()
        val prefs = CharacterPreferences(fakePrefs)

        val mockClosingTime = System.currentTimeMillis() - 60_000
        fakePrefs.edit()
            .putInt("hunger", 50)
            .putInt("thirst", 50)
            .putInt("cleanliness", 50)
            .putInt("happiness", 50)
            .putInt("fatigue", 10)
            .putLong("closingTime", mockClosingTime)
            .apply()

        val viewModel = TamagotchiViewModel()
        viewModel.initialize(prefs)

        assertEquals(38, viewModel.stats.value.hunger)
        assertEquals(38, viewModel.stats.value.thirst)
        assertEquals(38, viewModel.stats.value.cleanliness)
        assertEquals(30, viewModel.stats.value.happiness)
        assertEquals(9, viewModel.stats.value.fatigue)
    }
}
