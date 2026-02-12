package com.example.tamagotchi_app

open class Character {
    protected var hunger: Int = 50 //głód
    protected var thirst: Int = 50 //spragnienie
    protected var happiness: Int = 50 //szczęście
    protected var fatigue: Int = 0 //zmęczenie
    protected var age: Int = 0 //wiek
    protected var weight: Int = 5 //waga


    //funkcja odpowiedzialna za karmienie
    fun feed() {
        hunger += 10
        happiness += 5
        weight += 1
    }

    //funkcja odpowiedzialna za nawodnienie
    fun drink() {
        thirst -= 10
        happiness += 2
    }

    //funkcja odpowiedzialna za zabawę
    fun play() {
        happiness += 10
        fatigue += 15
    }

    //funkcja odpowiedzialna za spanie
    fun sleep() {
        fatigue += 10 //per minute
    }

    fun aging() {
        age += 1
    }
}
