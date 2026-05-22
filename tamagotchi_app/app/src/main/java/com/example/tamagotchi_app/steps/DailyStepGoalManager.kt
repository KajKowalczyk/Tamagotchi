package com.example.tamagotchi_app.steps

import java.time.LocalDate

data class DailyStepGoalState(
    val steps: Float,
    val initialSteps: Float,
    val dailyStepsGoal: Int,
    val goalReachedToday: Boolean,
    val dailyGoalDate: String
)

class DailyStepGoalManager(
    private var steps: Float = 0f,
    private var initialSteps: Float = 0f,
    private var dailyStepsGoal: Int = 8000,
    private var goalReachedToday: Boolean = false,
    private var dailyGoalDate: String = LocalDate.now().toString(),
    private val onStateChanged: (DailyStepGoalState) -> Unit = {}
) {
    fun updateFromTotalSteps(totalSteps: Float): DailyStepGoalState {
        resetDailyGoalIfNeeded(totalSteps)

        steps = (totalSteps - initialSteps).coerceAtLeast(0f)
        if (!goalReachedToday && steps >= dailyStepsGoal) {
            goalReachedToday = true
        }

        return notifyStateChanged()
    }

    fun updateGoal(newGoal: Int): DailyStepGoalState {
        dailyStepsGoal = newGoal.coerceAtLeast(1)
        if (!goalReachedToday && steps >= dailyStepsGoal) {
            goalReachedToday = true
        }

        return notifyStateChanged()
    }

    fun emitCurrentState(): DailyStepGoalState {
        return notifyStateChanged()
    }

    fun currentState(): DailyStepGoalState {
        return DailyStepGoalState(
            steps = steps,
            initialSteps = initialSteps,
            dailyStepsGoal = dailyStepsGoal,
            goalReachedToday = goalReachedToday,
            dailyGoalDate = dailyGoalDate
        )
    }

    private fun resetDailyGoalIfNeeded(totalSteps: Float) {
        val today = LocalDate.now().toString()
        if (dailyGoalDate != today) {
            dailyGoalDate = today
            goalReachedToday = false
            initialSteps = totalSteps
            steps = 0f
        }
    }

    private fun notifyStateChanged(): DailyStepGoalState {
        val state = currentState()
        onStateChanged(state)
        return state
    }
}
