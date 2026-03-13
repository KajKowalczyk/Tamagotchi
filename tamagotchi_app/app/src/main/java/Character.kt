package com.example.tamagotchi_app
//Zapisywanie statystyk w cookies niech bedzie (na przyszłość)
open class Character {
    protected var hunger: Int = 50 //głód
    protected var thirst: Int = 50 //spragnienie
    protected var happiness: Int = 50 //szczęście
    protected var fatigue: Int = 0 //zmęczenie
    protected var age: Int = 0 //wiek
    protected var weight: Int = 5 //waga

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

    fun aging() {
        age += 1
    }
    fun status(): String {
        return "Głód: $hunger Nawodnienie: $thirst Szczęście: $happiness Zmęczenie: $fatigue Wiek: $age Waga: $weight"
    }
}
