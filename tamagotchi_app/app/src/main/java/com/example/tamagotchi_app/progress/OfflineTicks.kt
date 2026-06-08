package com.example.tamagotchi_app.progress

// Przechowuje liczbę ticków każdej statystyki naliczonych podczas nieobecności gracza.
data class OfflineTicks(
    val hunger: Int,
    val cleanliness: Int,
    val thirst: Int,
    val happiness: Int,
    val fatigue: Int,
    val age: Int
)