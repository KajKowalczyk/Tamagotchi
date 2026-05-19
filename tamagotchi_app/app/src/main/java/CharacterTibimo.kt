package com.example.tamagotchi_app



enum class TibimoMood { IDLE , HAPPY, SAD, SLEEP }

enum class TibimoLifeStage { BABY, TODDLER, ADULT }

enum class BubbleType { FOOD, WATER, WALK }

//Nie wiem czy ta nazwa bedzie dobra
//Klasa służy do "translatowania" numerkow z klasy Charakter na jego aktualny stan, ile ma teraz lat co potrzebuje itp.

class CharacterTibimo {
    val sadness_Meter = 30
    val sleep_Meter = 70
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
        happiness: Int
    ): TibimoMood = when {
        isHappy                                -> TibimoMood.HAPPY
        fatigue > sleep_Meter                  -> TibimoMood.SLEEP
        hunger < sadness_Meter || thirst < sadness_Meter
                || happiness < sadness_Meter   -> TibimoMood.SAD
        else                                   -> TibimoMood.IDLE

    }

    fun resolveBubble(
        isHappy:   Boolean,
        hunger:    Int,
        thirst:    Int,
        happiness: Int
    ): BubbleType? = when {
        isHappy                    -> null
        hunger    < sadness_Meter  -> BubbleType.FOOD
        thirst    < sadness_Meter  -> BubbleType.WATER
        happiness < sadness_Meter  -> BubbleType.WALK
        else                       -> null
    }
}


