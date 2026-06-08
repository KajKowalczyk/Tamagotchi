package com.example.tamagotchi_app.data

import android.content.SharedPreferences
import com.example.tamagotchi_app.character.Character
import java.time.LocalDate

// Odpowiada za zapis i odczyt stanu gry w SharedPreferences.
class CharacterPreferences(
    private val prefs: SharedPreferences
) {
    // Zapisuje aktualny stan postaci i ustawienia kroków do SharedPreferences.
    fun saveData(
        character: Character,
        steps: Float,
        lastSensorTotal: Float,
        dailyStepsGoal: Int,
        goalReachedToday: Boolean,
        dailyGoalDate: String,
        eggHatched: Boolean
    ) {
        prefs.edit().apply {
            putInt("hunger", character.hunger)
            putInt("thirst", character.thirst)
            putInt("happiness", character.happiness)
            putInt("fatigue", character.fatigue)
            putInt("age", character.age)
            putInt("weight", character.weight)
            putInt("cleanliness", character.cleanliness)

            putFloat("steps", steps)
            putFloat("lastSensorTotal", lastSensorTotal)
            putInt("dailyStepsGoal", dailyStepsGoal)
            putBoolean("goalReachedToday", goalReachedToday)
            putString("dailyGoalDate", dailyGoalDate)
            putBoolean("eggHatched", eggHatched)

            apply()
        }
    }
    // Zapisuje czas zamknięcia aplikacji, by obliczyć postęp offline.
    fun saveClosingTime() {
        prefs.edit()
            .putLong("closingTime", System.currentTimeMillis())
            .apply()
    }
    // Wczytuje zapisany stan gry i uzupełnia nim statystyki postaci.
    fun loadData(character: Character): CharacterSaveState {
        character.hunger = prefs.getInt("hunger", 50)
        character.thirst = prefs.getInt("thirst", 50)
        character.happiness = prefs.getInt("happiness", 50)
        character.fatigue = prefs.getInt("fatigue", 50)
        character.age = prefs.getInt("age", 0)
        character.weight = prefs.getInt("weight", 5)
        character.cleanliness = prefs.getInt("cleanliness", 50)

        return CharacterSaveState(
            hunger = character.hunger,
            thirst = character.thirst,
            happiness = character.happiness,
            fatigue = character.fatigue,
            age = character.age,
            weight = character.weight,
            cleanliness = character.cleanliness,
            steps = prefs.getFloat("steps", 0f),
            lastSensorTotal = prefs.getFloat("lastSensorTotal", -1f),
            dailyStepsGoal = prefs.getInt("dailyStepsGoal", 8000),
            goalReachedToday = prefs.getBoolean("goalReachedToday", false),
            dailyGoalDate = prefs.getString("dailyGoalDate", LocalDate.now().toString())
                ?: LocalDate.now().toString(),
            closingTime = prefs.getLong("closingTime", System.currentTimeMillis()),
            eggHatched = prefs.getBoolean("eggHatched", false)
        )
    }
}
