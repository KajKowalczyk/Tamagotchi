package com.example.tamagotchi_app



enum class TibimoMood { IDLE , HAPPY, SAD, SLEEP }

enum class TibimoLifeStage { BABY, TODDLER, ADULT }

enum class BubbleType { FOOD, WATER, SLEEP, CLEAN }

// Zamienia surowe statystyki postaci na informacje potrzebne interfejsowi:
// etap życia, nastrój oraz dymek z najpilniejszą potrzebą.
class CharacterTibimo {
    val sadness_Meter = 10
    val sleep_Meter = 10
    val baby_Age = 10
    val child_Age = 30

    fun CheckCurrentLifeStage(age: Int): TibimoLifeStage = when {
        age < baby_Age    -> TibimoLifeStage.BABY
        age < child_Age -> TibimoLifeStage.TODDLER
        else                  -> TibimoLifeStage.ADULT
    }

    fun CheckCurrentTibimoState(
        isHappy:   Boolean,
        fatigue:   Int,
        hunger:    Int,
        thirst:    Int,
        happiness: Int,
        cleanliness: Int
    ): TibimoMood = when {
        isHappy                                -> TibimoMood.HAPPY
        fatigue < sleep_Meter                  -> TibimoMood.SLEEP
        hunger < sadness_Meter || thirst < sadness_Meter
                || happiness < sadness_Meter
                || cleanliness < sadness_Meter -> TibimoMood.SAD
        else                                   -> TibimoMood.IDLE

    }

    fun resolveBubble(
        isHappy:   Boolean,
        hunger:    Int,
        thirst:    Int,
        happiness: Int,
        cleanliness: Int
    ): BubbleType? = when {
        isHappy                    -> null
        hunger    < sadness_Meter  -> BubbleType.FOOD
        thirst    < sadness_Meter  -> BubbleType.WATER
        happiness < sadness_Meter  -> BubbleType.SLEEP
        cleanliness < sadness_Meter -> BubbleType.CLEAN
        else                       -> null
    }
}


