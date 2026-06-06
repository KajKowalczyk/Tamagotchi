package com.example.tamagotchi_app.steps

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class DailyStepGoalManagerTest {
    @Test
    fun firstSensorReadingEstablishesBaselineWithoutAddingSteps() {
        val manager = DailyStepGoalManager(dailyGoalDate = LocalDate.now().toString())

        val state = manager.updateFromTotalSteps(4200f)

        assertEquals(0f, state.steps, 0f)
        assertEquals(4200f, state.lastSensorTotal, 0f)
        assertFalse(state.goalReachedToday)
    }

    @Test
    fun subsequentReadingAddsOnlyNewSteps() {
        val manager = DailyStepGoalManager(
            steps = 90f,
            lastSensorTotal = 4200f,
            dailyStepsGoal = 1000,
            dailyGoalDate = LocalDate.now().toString()
        )

        val state = manager.updateFromTotalSteps(4215f)

        assertEquals(105f, state.steps, 0f)
        assertEquals(4215f, state.lastSensorTotal, 0f)
    }

    @Test
    fun sensorCounterResetContinuesCountingAfterPhoneRestart() {
        val manager = DailyStepGoalManager(
            steps = 80f,
            lastSensorTotal = 4300f,
            dailyStepsGoal = 1000,
            dailyGoalDate = LocalDate.now().toString()
        )

        val state = manager.updateFromTotalSteps(12f)

        assertEquals(92f, state.steps, 0f)
        assertEquals(12f, state.lastSensorTotal, 0f)
    }

    @Test
    fun firstReadingOnNewDayResetsDailyStepsAndBecomesBaseline() {
        val manager = DailyStepGoalManager(
            steps = 500f,
            lastSensorTotal = 4200f,
            dailyStepsGoal = 100,
            goalReachedToday = true,
            dailyGoalDate = LocalDate.now().minusDays(1).toString()
        )

        val resetState = manager.updateFromTotalSteps(4600f)
        val walkingState = manager.updateFromTotalSteps(4700f)

        assertEquals(0f, resetState.steps, 0f)
        assertFalse(resetState.goalReachedToday)
        assertEquals(100f, walkingState.steps, 0f)
        assertEquals(true, walkingState.goalReachedToday)
    }

    @Test
    fun openingAppOnNewDayImmediatelyClearsYesterdayGoalState() {
        val manager = DailyStepGoalManager(
            steps = 500f,
            lastSensorTotal = 4200f,
            dailyStepsGoal = 100,
            goalReachedToday = true,
            dailyGoalDate = LocalDate.now().minusDays(1).toString()
        )

        val state = manager.emitCurrentState()

        assertEquals(0f, state.steps, 0f)
        assertEquals(-1f, state.lastSensorTotal, 0f)
        assertFalse(state.goalReachedToday)
    }
}
