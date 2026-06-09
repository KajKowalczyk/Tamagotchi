package com.example.tamagotchi_app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tamagotchi_app.CharacterTibimo
import com.example.tamagotchi_app.TamagotchiDevice
import com.example.tamagotchi_app.TibimoMood
import com.example.tamagotchi_app.character.CharacterStats
import kotlinx.coroutines.delay

@Composable
fun TamagotchiScreen(
    stats: CharacterStats,
    steps: Int,
    dailyStepsGoal: Int,
    goalReachedToday: Boolean,
    isWalking: Boolean,
    happinessRewardEvent: Int,
    isHatched: Boolean,
    onHatched: () -> Unit,
    onFeed: () -> Unit,
    onDrink: () -> Unit,
    onSleep: () -> Unit,
    onDailyGoalChange: (Int) -> Unit,
    characterTibimo: CharacterTibimo,
    modifier: Modifier = Modifier,
    onClean: () -> Unit,
    onWalk: () -> Unit,
    onStopWalk: () -> Unit
) {
    var dailyGoalInput by remember(dailyStepsGoal) { mutableStateOf(dailyStepsGoal.toString()) }

    val lifeStage = characterTibimo.CheckCurrentLifeStage(stats.age)

    var isHappy by remember { mutableStateOf(false) }
    var forceIdleAfterStopWalking by remember { mutableStateOf(false) }
    LaunchedEffect(isHappy) {
        if (isHappy) {
            delay(1000)
            isHappy = false
        }
    }
    LaunchedEffect(happinessRewardEvent) {
        if (happinessRewardEvent > 0) {
            forceIdleAfterStopWalking = false
            isHappy = true
        }
    }
    LaunchedEffect(isWalking) {
        if (isWalking) {
            forceIdleAfterStopWalking = false
        }
    }

    val tibimoMood = characterTibimo.CheckCurrentTibimoState(
        isHappy = isHappy,
        fatigue = stats.fatigue,
        hunger = stats.hunger,
        thirst = stats.thirst,
        happiness = stats.happiness,
        cleanliness = stats.cleanliness
    )

    val activeBubble = characterTibimo.resolveBubble(
        isHappy = isHappy,
        hunger = stats.hunger,
        thirst = stats.thirst,
        happiness = stats.happiness,
        cleanliness = stats.cleanliness
    )

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        TamagotchiDevice(
            stats = stats,
            petState = if (forceIdleAfterStopWalking) TibimoMood.IDLE else tibimoMood,
            activeBubble = activeBubble,
            lifeStage = lifeStage,
            isHatched = isHatched,
            steps = steps,
            dailyStepsGoal = dailyStepsGoal,
            goalReachedToday = goalReachedToday,
            isWalking = isWalking,
            onHatched = onHatched,
            onFeed = { forceIdleAfterStopWalking = false; isHappy = true; onFeed() },
            onDrink = { forceIdleAfterStopWalking = false; isHappy = true; onDrink() },
            onSleep = { forceIdleAfterStopWalking = false; onSleep() },
            onClean = { forceIdleAfterStopWalking = false; onClean() },
            onWalk = { forceIdleAfterStopWalking = false; onWalk() },
            onStopWalk = {
                forceIdleAfterStopWalking = true
                isHappy = false
                onStopWalk()
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isWalking) {
            OutlinedTextField(
                value = dailyGoalInput,
                onValueChange = { value ->
                    val filtered = value.filter { it.isDigit() }
                    dailyGoalInput = filtered
                    filtered.toIntOrNull()?.let { parsed ->
                        if (parsed > 0) {
                            onDailyGoalChange(parsed)
                        }
                    }
                },
                label = { Text("Ustaw cel krokow (domyslnie 8000)") },
                keyboardOptions = KeyboardOptions.Default,
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}
