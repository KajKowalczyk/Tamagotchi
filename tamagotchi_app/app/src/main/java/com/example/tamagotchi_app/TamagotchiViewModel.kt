package com.example.tamagotchi_app

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tamagotchi_app.character.Character
import com.example.tamagotchi_app.data.CharacterPreferences
import com.example.tamagotchi_app.progress.OfflineProgressCalculator
import com.example.tamagotchi_app.steps.DailyStepGoalManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class TamagotchiViewModel : ViewModel() {
    private val character = Character()
    val characterTibimo = CharacterTibimo()

    private val offlineProgressCalculator = OfflineProgressCalculator()
    private lateinit var preferences: CharacterPreferences
    private lateinit var dailyStepGoalManager: DailyStepGoalManager
    private var initialized = false
    private companion object {
        const val STEPS_PER_HAPPINESS_REWARD = 100
    }
    val eggHatched = mutableStateOf(false)
    val stats = mutableStateOf(character.getStats())

    val steps = mutableStateOf(0f)
    val dailyStepsGoal = mutableStateOf(8000)
    val goalReachedToday = mutableStateOf(false)
    val happinessRewardEvent = mutableStateOf(0)

    private var hungerTimer = 0
    private var cleanlinessTimer = 0
    private var thirstTimer = 0
    private var happinessTimer = 0
    private var fatigueTimer = 0
    private var ageTimer = 0
    private var saveTimer = 0
    private var gameLoopStarted = false

    fun initialize(preferences: CharacterPreferences) {
        if (initialized) {
            return
        }

        this.preferences = preferences
        val loadedData = preferences.loadData(character)

        dailyStepGoalManager = DailyStepGoalManager(
            steps = loadedData.steps,
            lastSensorTotal = loadedData.lastSensorTotal,
            dailyStepsGoal = loadedData.dailyStepsGoal,
            goalReachedToday = loadedData.goalReachedToday,
            dailyGoalDate = loadedData.dailyGoalDate,
            onStateChanged = { state ->
                steps.value = state.steps
                dailyStepsGoal.value = state.dailyStepsGoal
                goalReachedToday.value = state.goalReachedToday
            }
        )
        dailyStepGoalManager.emitCurrentState()

        eggHatched.value = loadedData.eggHatched

        val ticks = offlineProgressCalculator.calculateOfflineTicks(loadedData.closingTime)
        offlineProgressCalculator.applyOfflineTicks(character, ticks)
        refreshStats()

        initialized = true
    }

    fun startGameLoop() {
        if (gameLoopStarted) {
            return
        }

        gameLoopStarted = true
        viewModelScope.launch {
            while (true) {
                delay(1000)
                tick()
            }
        }
    }

    fun tick() {
        happinessTimer++
        hungerTimer++
        cleanlinessTimer++
        thirstTimer++
        fatigueTimer++
        ageTimer++
        saveTimer++

        if (happinessTimer >= 300) {
            character.happinessTick()
            happinessTimer = 0
        }

        if (hungerTimer >= 5) {
            character.hungerTick()
            hungerTimer = 0
        }

        if (cleanlinessTimer >= 5) {
            character.cleanlinessTick()
            cleanlinessTimer = 0
        }

        if (thirstTimer >= 5) {
            character.thirstTick()
            thirstTimer = 0
        }

        if (fatigueTimer >= 60) {
            character.fatigueTick()
            fatigueTimer = 0
        }

        if (ageTimer >= 86400) {
            character.aging()
            ageTimer = 0
        }

        refreshStats()

        if (saveTimer >= 45) {
            saveData()
            saveTimer = 0
        }
    }

    fun updateSteps(totalSteps: Float) {
        val previousSteps = steps.value
        val wasGoalReached = goalReachedToday.value
        val currentState = dailyStepGoalManager.updateFromTotalSteps(totalSteps)

        val previousRewards =
            (previousSteps / STEPS_PER_HAPPINESS_REWARD).toInt()
        val currentRewards =
            (currentState.steps / STEPS_PER_HAPPINESS_REWARD).toInt()

        val earnedRewards = (currentRewards - previousRewards).coerceAtLeast(0)

        if (earnedRewards > 0) {
            character.rewardForWalking(earnedRewards)
        }

        if (!wasGoalReached && currentState.goalReachedToday) {
            character.rewardForDailyGoal()
        }

        if (earnedRewards > 0 || (!wasGoalReached && currentState.goalReachedToday)) {
            happinessRewardEvent.value++
            refreshStats()
        }
    }

    fun updateDailyGoal(newGoal: Int) {
        val wasGoalReached = goalReachedToday.value
        val currentState = dailyStepGoalManager.updateGoal(newGoal)

        if (!wasGoalReached && currentState.goalReachedToday) {
            character.rewardForDailyGoal()
            happinessRewardEvent.value++
            refreshStats()
        }
    }

    fun feed() {
        character.feed()
        refreshStats()
    }

    fun drink() {
        character.drink()
        refreshStats()
    }
    fun sleep() {
        character.sleep()
        refreshStats()
    }

    fun clean() {
        character.clean()
        refreshStats()
    }

    fun hatchEgg() {
        eggHatched.value = true
        saveData()
    }

    fun saveData() {
        val dailyStepGoalState = dailyStepGoalManager.currentState()

        preferences.saveData(
            character = character,
            steps = dailyStepGoalState.steps,
            lastSensorTotal = dailyStepGoalState.lastSensorTotal,
            dailyStepsGoal = dailyStepGoalState.dailyStepsGoal,
            goalReachedToday = dailyStepGoalState.goalReachedToday,
            dailyGoalDate = dailyStepGoalState.dailyGoalDate,
            eggHatched = eggHatched.value
        )
    }

    fun saveClosingTime() {
        preferences.saveClosingTime()
    }

    private fun refreshStats() {
        stats.value = character.getStats()
    }
}
