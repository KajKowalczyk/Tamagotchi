package com.example.tamagotchi_app.progress

import com.example.tamagotchi_app.character.Character

// Oblicza i stosuje zmiany statystyk wynikające z czasu spędzonego poza grą.
class OfflineProgressCalculator {

    // Oblicza liczbę ticków dla każdej statystyki na podstawie czasu zamknięcia aplikacji.
    fun calculateOfflineTicks(closingTime: Long): OfflineTicks {
        val elapsedMillis = System.currentTimeMillis() - closingTime
        val elapsedSeconds = maxOf(0L, elapsedMillis / 1000L)

        return OfflineTicks(
            hunger = (elapsedSeconds / 5L).toInt(),
            cleanliness = (elapsedSeconds / 5L).toInt(),
            thirst = (elapsedSeconds / 5L).toInt(),
            happiness = (elapsedSeconds / 3L).toInt(),
            fatigue = (elapsedSeconds / 60L).toInt(),
            age = (elapsedSeconds / 86400L).toInt()
        )
    }

    // Aplikuje wyliczone ticki offline bezpośrednio na statystyki postaci.
    fun applyOfflineTicks(character: Character, ticks: OfflineTicks) {
        character.hunger = (character.hunger - ticks.hunger).coerceIn(0, 100)
        character.cleanliness = (character.cleanliness - ticks.cleanliness).coerceIn(0, 100)
        character.thirst = (character.thirst - ticks.thirst).coerceIn(0, 100)
        character.happiness = (character.happiness - ticks.happiness).coerceIn(0, 100)
        character.fatigue = (character.fatigue - ticks.fatigue).coerceIn(0, 100)
        repeat(ticks.age) { character.aging() }
    }
}