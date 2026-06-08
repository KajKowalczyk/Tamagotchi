package com.example.tamagotchi_app.progress

import com.example.tamagotchi_app.character.Character
import org.junit.Assert.assertEquals
import org.junit.Test

class OfflineProgressCalculatorTest {

    @Test
    fun calculateOfflineTicksCorrectlyForDifferentDurations() {
        val calculator = OfflineProgressCalculator()

        val timeNow = System.currentTimeMillis()
        var ticks = calculator.calculateOfflineTicks(timeNow - 60_000)

        assertEquals(12, ticks.hunger)
        assertEquals(12, ticks.cleanliness)
        assertEquals(12, ticks.thirst)
        assertEquals(20, ticks.happiness)
        assertEquals(1, ticks.fatigue)

        ticks = calculator.calculateOfflineTicks(timeNow)
        assertEquals(0, ticks.hunger)
        assertEquals(0, ticks.cleanliness)
        assertEquals(0, ticks.thirst)
        assertEquals(0, ticks.happiness)
        assertEquals(0, ticks.fatigue)
    }

    @Test
    fun applyOfflineTicksCorrectlyModifiesCharacterStats() {
        val calculator = OfflineProgressCalculator()
        val character = Character()

        val ticks = OfflineTicks(
            hunger = 10,
            cleanliness = 15,
            thirst = 20,
            happiness = 25,
            fatigue = 30,
            age = 0
        )

        calculator.applyOfflineTicks(character, ticks)

        assertEquals(40, character.hunger)
        assertEquals(35, character.cleanliness)
        assertEquals(30, character.thirst)
        assertEquals(25, character.happiness)
        assertEquals(20, character.fatigue)
    }

    @Test
    fun applyOfflineTicksCoercesBounds() {
        val calculator = OfflineProgressCalculator()
        val character = Character()

        val ticks = OfflineTicks(
            hunger = 100,
            cleanliness = 100,
            thirst = 100,
            happiness = 100,
            fatigue = 200,
            age = 0
        )

        calculator.applyOfflineTicks(character, ticks)

        assertEquals(0, character.hunger)
        assertEquals(0, character.cleanliness)
        assertEquals(0, character.thirst)
        assertEquals(0, character.happiness)
        assertEquals(0, character.fatigue)
    }
}
