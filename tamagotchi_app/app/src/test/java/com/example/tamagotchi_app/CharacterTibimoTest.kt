package com.example.tamagotchi_app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CharacterTibimoTest {

    @Test
    fun checkCurrentLifeStageMapsAgeCorrectly() {
        val characterTibimo = CharacterTibimo()

        assertEquals(TibimoLifeStage.BABY, characterTibimo.CheckCurrentLifeStage(0))
        assertEquals(TibimoLifeStage.BABY, characterTibimo.CheckCurrentLifeStage(9))
        assertEquals(TibimoLifeStage.TODDLER, characterTibimo.CheckCurrentLifeStage(10))
        assertEquals(TibimoLifeStage.TODDLER, characterTibimo.CheckCurrentLifeStage(29))
        assertEquals(TibimoLifeStage.ADULT, characterTibimo.CheckCurrentLifeStage(30))
        assertEquals(TibimoLifeStage.ADULT, characterTibimo.CheckCurrentLifeStage(100))
    }

    @Test
    fun checkCurrentTibimoStateMapsMoodsCorrectly() {
        val characterTibimo = CharacterTibimo()

        assertEquals(
            TibimoMood.HAPPY,
            characterTibimo.CheckCurrentTibimoState(
                isHappy = true,
                fatigue = 95,
                hunger = 5,
                thirst = 5,
                happiness = 5,
                cleanliness = 50
            )
        )

        assertEquals(
            TibimoMood.SLEEP,
            characterTibimo.CheckCurrentTibimoState(
                isHappy = false,
                fatigue = 9,
                hunger = 5,
                thirst = 5,
                happiness = 5,
                cleanliness = 50
            )
        )

        assertEquals(
            TibimoMood.SAD,
            characterTibimo.CheckCurrentTibimoState(
                isHappy = false,
                fatigue = 50,
                hunger = 9,
                thirst = 50,
                happiness = 50,
                cleanliness = 50
            )
        )
        assertEquals(
            TibimoMood.SAD,
            characterTibimo.CheckCurrentTibimoState(
                isHappy = false,
                fatigue = 50,
                hunger = 50,
                thirst = 9,
                happiness = 50,
                cleanliness = 50
            )
        )
        assertEquals(
            TibimoMood.SAD,
            characterTibimo.CheckCurrentTibimoState(
                isHappy = false,
                fatigue = 50,
                hunger = 50,
                thirst = 50,
                happiness = 9,
                cleanliness = 50
            )
        )

        assertEquals(
            TibimoMood.SAD,
            characterTibimo.CheckCurrentTibimoState(
                isHappy = false,
                fatigue = 50,
                hunger = 50,
                thirst = 50,
                happiness = 50,
                cleanliness = 9
            )
        )

        assertEquals(
            TibimoMood.IDLE,
            characterTibimo.CheckCurrentTibimoState(
                isHappy = false,
                fatigue = 50,
                hunger = 50,
                thirst = 50,
                happiness = 50,
                cleanliness = 50
            )
        )
    }

    @Test
    fun resolveBubbleDeterminesNeedCorrectly() {
        val characterTibimo = CharacterTibimo()

        assertNull(characterTibimo.resolveBubble(isHappy = true, hunger = 5, thirst = 5, happiness = 5, cleanliness = 5))

        assertEquals(
            BubbleType.FOOD,
            characterTibimo.resolveBubble(isHappy = false, hunger = 9, thirst = 50, happiness = 50, cleanliness = 50)
        )

        assertEquals(
            BubbleType.WATER,
            characterTibimo.resolveBubble(isHappy = false, hunger = 10, thirst = 9, happiness = 50, cleanliness = 50)
        )

        assertEquals(
            BubbleType.SLEEP,
            characterTibimo.resolveBubble(isHappy = false, hunger = 10, thirst = 10, happiness = 9, cleanliness = 50)
        )

        assertEquals(
            BubbleType.CLEAN,
            characterTibimo.resolveBubble(isHappy = false, hunger = 10, thirst = 10, happiness = 10, cleanliness = 9)
        )

        assertNull(characterTibimo.resolveBubble(isHappy = false, hunger = 10, thirst = 10, happiness = 10, cleanliness = 10))
    }
}
