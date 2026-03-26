package com.example.tamagotchi_app

import android.content.Context.MODE_PRIVATE

//Zapisywanie statystyk w cookies niech bedzie (na przyszłość)
open class Character {
    var hunger: Int = 50
    var thirst: Int = 50
    var happiness: Int = 50
    var fatigue: Int = 0
    var age: Int = 0
    var weight: Int = 5
    //spadek statystyk
    fun tick() {
        hunger = (hunger - 1).coerceIn(0, 100)
        thirst = (thirst - 1).coerceIn(0, 100)
        happiness = (happiness - 1).coerceIn(0, 100)
        fatigue = (fatigue + 1).coerceIn(0, 100)
    }
    //funkcja odpowiedzialna za karmienie
    fun feed() {
        hunger = (hunger + 10).coerceIn(0, 100)
        happiness = (happiness + 5).coerceIn(0, 100)
        weight += 1
    }

    //funkcja odpowiedzialna za nawodnienie
    fun drink() {
        thirst = (thirst + 10).coerceIn(0, 100)
        happiness = (happiness + 2).coerceIn(0, 100)
    }

    //funkcja odpowiedzialna za zabawę
    fun play() {
        happiness = (happiness + 10).coerceIn(0, 100)
        fatigue = (fatigue + 15).coerceIn(0, 100)
    }

    //funkcja odpowiedzialna za spanie
    fun sleep() {
        fatigue = (fatigue - 10).coerceIn(0, 100)
    }
    //Funkcja jeszcze nie ma zastosowania
    fun aging() {
        age += 1
    }
    fun status(): String {
        return "Głód: $hunger Nawodnienie: $thirst Szczęście: $happiness Zmęczenie: $fatigue Wiek: $age Waga: $weight"
    }
}
