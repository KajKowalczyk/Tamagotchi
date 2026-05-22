package com.example.tamagotchi_app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tamagotchi_app.CharacterTibimo
import com.example.tamagotchi_app.TamagotchiDevice
import com.example.tamagotchi_app.character.CharacterStats
import kotlinx.coroutines.delay

//Najważniejsza funkcja odpowiedzialna za wyświetlanie
@Composable
fun TamagotchiScreen(
    stats: CharacterStats,
    steps: Int,
    dailyStepsGoal: Int,
    goalReachedToday: Boolean,
    isCounting: Boolean,
    isHatched: Boolean,
    onHatched: () -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onFeed: () -> Unit,
    onDrink: () -> Unit,
    onPlay: () -> Unit,
    onSleep: () -> Unit,
    onDailyGoalChange: (Int) -> Unit,
    characterTibimo: CharacterTibimo,
    modifier: Modifier = Modifier,
    onClean: () -> Unit
) {
    var dailyGoalInput by remember(dailyStepsGoal) { mutableStateOf(dailyStepsGoal.toString()) }

    val lifeStage = characterTibimo.CheckCurrentLifeStage(stats.age)

    var isHappy by remember { mutableStateOf(false) }
    LaunchedEffect(isHappy) {
        if (isHappy) {
            delay(2000)
            isHappy = false
        }
    }

    val tibimoMood = characterTibimo.CheckCurrentTibimoState(
        isHappy   = isHappy,
        fatigue   = stats.fatigue,
        hunger    = stats.hunger,
        thirst    = stats.thirst,
        happiness = stats.happiness
    )

    val activeBubble = characterTibimo.resolveBubble(
        isHappy   = isHappy,
        hunger    = stats.hunger,
        thirst    = stats.thirst,
        happiness = stats.happiness
    )


    Column(
        modifier = modifier

    ) {
        //TamagotchiDevice bierze faktyczne funkcje z Character i se wpisuje
        TamagotchiDevice(
            petState = tibimoMood,
            activeBubble = activeBubble,
            lifeStage = lifeStage,
            isHatched = isHatched,
            onHatched = onHatched,
            onFeed = { isHappy = true; onFeed() },
            onDrink = { isHappy = true; onDrink() },
            onPlay = { isHappy = true; onPlay() },
            onSleep = onSleep,
            onClean = onClean,

            )
        Text(text = "Tamagotchi Status:")
        Text(text = "Głód: ${stats.hunger}")
        Text(text = "Nawodnienie: ${stats.thirst}")
        Text(text = "Szczęście: ${stats.happiness}")
        Text(text = "Zmęczenie: ${stats.fatigue}")
        Text(text = "Wiek: ${stats.age}")
        Text(text = "Waga: ${stats.weight}")
        Text(text = "Czystość: ${stats.cleanliness}")

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Kroki od startu: $steps")
        Text(text = "Cel dzienny kroków: $dailyStepsGoal")
        Text(
            text = if (goalReachedToday) {
                "Cel osiągnięty - Tamagotchi szczęśliwe do końca dnia!"
            } else {
                "Do celu brakuje: ${(dailyStepsGoal - steps).coerceAtLeast(0)}"
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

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
            label = { Text("Ustaw cel kroków (domyślnie 8000)") },
            keyboardOptions = KeyboardOptions.Default,
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row {
            Button(onClick = onStart, enabled = !isCounting) {
                Text("Start")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(onClick = onStop, enabled = isCounting) {
                Text("Stop")
            }
        }
    }
}
