package com.example.tamagotchi_app.data

import java.time.LocalDate

// Pełny stan gry wczytywany z SharedPreferences przy uruchomieniu aplikacji.
data class CharacterSaveState(
    val hunger: Int = 50,
    val thirst: Int = 50,
    val happiness: Int = 50,
    val fatigue: Int = 50,
    val age: Int = 0,
    val weight: Int = 5,
    val cleanliness: Int = 50,

    val steps: Float = 0f,
    val lastSensorTotal: Float = -1f,
    val dailyStepsGoal: Int = 8000,
    val goalReachedToday: Boolean = false,
    val dailyGoalDate: String = LocalDate.now().toString(),
    val closingTime: Long = System.currentTimeMillis(),
    val eggHatched: Boolean = false
)
