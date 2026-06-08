package com.example.tamagotchi_app.steps

import java.time.LocalDate

// Zapis stanu dziennego celu kroków przekazywany do UI.
data class DailyStepGoalState(
    val steps: Float,
    val lastSensorTotal: Float,
    val dailyStepsGoal: Int,
    val goalReachedToday: Boolean,
    val dailyGoalDate: String
)

// Zarządza dziennym licznikiem kroków i informuje o osiągnięciu celu.
class DailyStepGoalManager(
    private var steps: Float = 0f,
    private var lastSensorTotal: Float = -1f,
    private var dailyStepsGoal: Int = 8000,
    private var goalReachedToday: Boolean = false,
    private var dailyGoalDate: String = LocalDate.now().toString(),
    private val onStateChanged: (DailyStepGoalState) -> Unit = {}
) {
    // Aktualizuje licznik kroków na podstawie odczytu z czujnika i sprawdza, czy cel został osiągnięty.
    fun updateFromTotalSteps(totalSteps: Float): DailyStepGoalState {
        if (resetDailyGoalIfNeeded()) {
            lastSensorTotal = totalSteps
            return notifyStateChanged()
        }

        if (lastSensorTotal < 0f) {
            lastSensorTotal = totalSteps
            return notifyStateChanged()
        }

        val addedSteps = if (totalSteps >= lastSensorTotal) {
            totalSteps - lastSensorTotal
        } else {
            totalSteps
        }
        lastSensorTotal = totalSteps
        steps += addedSteps

        if (!goalReachedToday && steps >= dailyStepsGoal) {
            goalReachedToday = true
        }

        return notifyStateChanged()
    }

    // Ustawia nowy dzienny cel krokowy i sprawdza, czy jest już osiągnięty.
    fun updateGoal(newGoal: Int): DailyStepGoalState {
        resetDailyGoalIfNeeded()
        dailyStepsGoal = newGoal.coerceAtLeast(1)
        if (!goalReachedToday && steps >= dailyStepsGoal) {
            goalReachedToday = true
        }

        return notifyStateChanged()
    }

    // Resetuje cel jeśli nastąpiła zmiana dnia i pokazuje aktualny stan.
    fun emitCurrentState(): DailyStepGoalState {
        resetDailyGoalIfNeeded()
        return notifyStateChanged()
    }

    fun currentState(): DailyStepGoalState {
        return DailyStepGoalState(
            steps = steps,
            lastSensorTotal = lastSensorTotal,
            dailyStepsGoal = dailyStepsGoal,
            goalReachedToday = goalReachedToday,
            dailyGoalDate = dailyGoalDate
        )
    }

    // Zeruje licznik kroków i cel, jeśli minął dzień od ostatniego zapisu.
    private fun resetDailyGoalIfNeeded(): Boolean {
        val today = LocalDate.now().toString()
        if (dailyGoalDate != today) {
            dailyGoalDate = today
            goalReachedToday = false
            lastSensorTotal = -1f
            steps = 0f
            return true
        }

        return false
    }

    private fun notifyStateChanged(): DailyStepGoalState {
        val state = currentState()
        onStateChanged(state)
        return state
    }
}
