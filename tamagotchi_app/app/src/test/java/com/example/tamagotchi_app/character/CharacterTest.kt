package com.example.tamagotchi_app.character

import org.junit.Assert.assertEquals
import org.junit.Test

class CharacterTest {

    @Test
    fun initialStatsAreCorrect() {
        val character = Character()
        val stats = character.getStats()
        assertEquals(50, stats.hunger)
        assertEquals(50, stats.thirst)
        assertEquals(50, stats.happiness)
        assertEquals(50, stats.fatigue)
        assertEquals(50, stats.cleanliness)
        assertEquals(0, stats.age)
        assertEquals(5, stats.weight)
    }

    @Test
    fun ticksDecreaseStatsAndCoerceBounds() {
        val character = Character()

        character.hungerTick()
        character.thirstTick()
        character.happinessTick()
        character.fatigueTick()
        character.cleanlinessTick()

        var stats = character.getStats()
        assertEquals(49, stats.hunger)
        assertEquals(49, stats.thirst)
        assertEquals(49, stats.happiness)
        assertEquals(49, stats.fatigue)
        assertEquals(49, stats.cleanliness)

        repeat(100) {
            character.hungerTick()
            character.thirstTick()
            character.happinessTick()
            character.fatigueTick()
            character.cleanlinessTick()
        }
        stats = character.getStats()
        assertEquals(0, stats.hunger)
        assertEquals(0, stats.thirst)
        assertEquals(0, stats.happiness)
        assertEquals(0, stats.fatigue)
        assertEquals(0, stats.cleanliness)
    }

    @Test
    fun feedIncreasesHungerHappinessAndWeight() {
        val character = Character()
        character.hunger = 40
        character.happiness = 40

        character.feed()

        val stats = character.getStats()
        assertEquals(50, stats.hunger)
        assertEquals(45, stats.happiness)
        assertEquals(6, stats.weight)
    }

    @Test
    fun feedCoercesAtMaximum() {
        val character = Character()
        character.hunger = 95
        character.happiness = 98

        character.feed()

        val stats = character.getStats()
        assertEquals(100, stats.hunger)
        assertEquals(100, stats.happiness)
        assertEquals(6, stats.weight)
    }

    @Test
    fun drinkIncreasesThirstAndHappiness() {
        val character = Character()
        character.thirst = 40
        character.happiness = 40

        character.drink()

        val stats = character.getStats()
        assertEquals(50, stats.thirst)
        assertEquals(42, stats.happiness)
    }

    @Test
    fun cleanIncreasesCleanlinessAndHappiness() {
        val character = Character()
        character.cleanliness = 40
        character.happiness = 40

        character.clean()

        val stats = character.getStats()
        assertEquals(50, stats.cleanliness)
        assertEquals(42, stats.happiness)
    }

    @Test
    fun sleepIncreasesFatigue() {
        val character = Character()
        character.fatigue = 50

        character.sleep()

        val stats = character.getStats()
        assertEquals(90, stats.fatigue)
    }

    @Test
    fun sleepCoercesAtMaximum() {
        val character = Character()
        character.fatigue = 80

        character.sleep()

        val stats = character.getStats()
        assertEquals(100, stats.fatigue)
    }

    @Test
    fun agingIncreasesAge() {
        val character = Character()
        assertEquals(0, character.age)

        character.aging()

        assertEquals(1, character.age)
    }

    @Test
    fun rewardForWalkingIncreasesHappinessAndDecreasesFatigue() {
        val character = Character()
        character.happiness = 50
        character.fatigue = 50

        character.rewardForWalking(3)

        val stats = character.getStats()
        assertEquals(65, stats.happiness)
        assertEquals(44, stats.fatigue)
    }

    @Test
    fun rewardForDailyGoalIncreasesHappiness() {
        val character = Character()
        character.happiness = 50

        character.rewardForDailyGoal()

        val stats = character.getStats()
        assertEquals(70, stats.happiness)
    }
}
