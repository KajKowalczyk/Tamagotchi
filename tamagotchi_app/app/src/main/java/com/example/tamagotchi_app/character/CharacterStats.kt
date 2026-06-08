package com.example.tamagotchi_app.character

// Zapis statystyk postaci przekazywany do UI.
data class CharacterStats(
    val hunger: Int,
    val thirst: Int,
    val happiness: Int,
    val fatigue: Int,
    val age: Int,
    val weight: Int,
    val cleanliness: Int
)
