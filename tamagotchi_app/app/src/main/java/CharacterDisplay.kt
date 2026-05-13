package com.example.tamagotchi_app

import android.R

//Nie wiem czy ta nazwa bedzie dobra
//Klasa służy do "translatowania" numerkow z klasy Charakter na jego aktualny stan, ile ma teraz lat co potrzebuje itp.
class CharacterDisplay {
    val Sadness_Meter = 30
    val Sleep_Meter = true
    val Baby_Age = 10
    val Child_Age = 30

    fun CheckCurrentLifeStage(age: Int): TibimoLifeStage = when {
        age < Baby_Age    -> TibimoLifeStage.BABY
        age < Child_Age -> TibimoLifeStage.TODDLER
        else                  -> TibimoLifeStage.ADULT
    }

    fun CheckCurrentTibimoState(
        isHappy:   Boolean,
        fatigue:   Int,
        hunger:    Int,
        thirst:    Int,
        happiness: Int
    ): TibimoMood = when {
        isHappy -> TibimoMood.HAPPY
        Sleep_Meter-> TibimoMood.SLEEP
        hunger < Sadness_Meter || thirst < Sadness_Meter
                || happiness < Sadness_Meter  -> TibimoMood.SAD
        else -> TibimoMood.IDLE
    }
}