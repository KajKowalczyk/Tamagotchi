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

    val eggHatched = mutableStateOf(false)
    val stats = mutableStateOf(character.getStats())

    val steps = mutableStateOf(0f)
    val isCounting = mutableStateOf(false)
    val dailyStepsGoal = mutableStateOf(8000)
    val goalReachedToday = mutableStateOf(false)

    private var hungerTimer = 0
    private var cleanlinessTimer = 0
    private var thirstTimer = 0
    private var happinessTimer = 0
    private var fatigueTimer = 0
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
            initialSteps = loadedData.initialSteps,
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

    fun startGameLoop(totalStepsProvider: () -> Float) {
        if (gameLoopStarted) {
            return
        }

        gameLoopStarted = true
        viewModelScope.launch {
            while (true) {
                delay(1000)
                tick()
                updateSteps(totalStepsProvider())
            }
        }
    }

    fun tick() {
        happinessTimer++
        hungerTimer++
        cleanlinessTimer++
        thirstTimer++
        fatigueTimer++
        saveTimer++

        if (happinessTimer >= 3) {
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

        if (goalReachedToday.value) {
            character.happiness = 100
        }

        refreshStats()

        if (saveTimer >= 45) {
            saveData()
            saveTimer = 0
        }
    }

    fun updateSteps(totalSteps: Float) {
        if (isCounting.value) {
            dailyStepGoalManager.updateFromTotalSteps(totalSteps)
        }
    }

    fun updateDailyGoal(newGoal: Int) {
        dailyStepGoalManager.updateGoal(newGoal)
    }

    fun startCounting() {
        isCounting.value = true
    }

    fun stopCounting() {
        isCounting.value = false
    }

    fun feed() {
        character.feed()
        refreshStats()
    }

    fun drink() {
        character.drink()
        refreshStats()
    }

    fun play() {
        character.play()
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
            initialSteps = dailyStepGoalState.initialSteps,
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
