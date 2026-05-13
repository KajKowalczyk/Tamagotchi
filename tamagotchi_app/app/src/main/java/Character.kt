package com.example.tamagotchi_app

open class Character {
    var hunger: Int = 50
    var thirst: Int = 50
    var happiness: Int = 50
    var fatigue: Int = 0
    var cleanliness: Int = 50
    var age: Int = 0
    var weight: Int = 5
    //spadek statystyk
    fun hungerTick(){
        hunger = (hunger - 1).coerceIn(0, 100)
    }
    fun thirstTick(){
        thirst = (thirst - 1).coerceIn(0, 100)
    }
    fun happinessTick(){
        happiness = (happiness - 1).coerceIn(0, 100)
    }
    fun fatigueTick(){
        fatigue = (fatigue + 1).coerceIn(0, 100)
    }

    fun cleanlinessTick() {
        cleanliness = (cleanliness - 1).coerceIn(0, 100)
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
    fun clean() {
        cleanliness = (cleanliness + 10).coerceIn(0, 100)
        happiness = (happiness + 2).coerceIn(0, 100)
    }

    //funkcja odpowiedzialna za zabawę
    //chb do wywalenia bo krokomierz juz nabija
    fun play() {
        happiness = (happiness + 10).coerceIn(0, 100)
        fatigue = (fatigue + 15).coerceIn(0, 100)
    }

    //funkcja odpowiedzialna za spanie
    fun sleep() {
        fatigue = (fatigue - 10).coerceIn(0, 100)
    }
    //Funkcja jeszcze nie ma zastosowania, dodać trzeba aby w końcu dodawało wiek, który będzie wpływał
    //Na szybkość spadania statystyk oraz żeby podpiąć wygląd dziecka/doroslego/starego
    //1 rok = 1 dzień IRL
    //zrobic jak marcelina wroci
    fun aging() {
        age += 1
    }
//Wypluwanie wartości statystyk
    fun getStats(): CharacterStats {
        return CharacterStats(
            hunger = hunger,
            thirst = thirst,
            happiness = happiness,
            fatigue = fatigue,
            age = age,
            weight = weight,
            cleanliness = cleanliness
        )
    }

}
// Klasa przechowująca dane statystyk
data class CharacterStats(
    val hunger: Int,
    val thirst: Int,
    val happiness: Int,
    val fatigue: Int,
    val age: Int,
    val weight: Int,
    val cleanliness: Int
)