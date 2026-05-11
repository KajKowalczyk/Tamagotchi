package com.example.tamagotchi_app

import android.Manifest
import android.content.SharedPreferences
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tamagotchi_app.ui.theme.Tamagotchi_appTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private lateinit var prefs: SharedPreferences

    private val character = Character()
    private val stats = mutableStateOf(character.getStats())

    private lateinit var stepsManager: StepsManager
    private val steps = mutableStateOf(0f)
    private var initialSteps = -1f
    private val isCounting = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicjalizacja shared preferences
        prefs = getSharedPreferences("tamagotchi_prefs", MODE_PRIVATE)

        // Wczytywanie statystyk
        loadData()
        stats.value = character.getStats()

        stepsManager = StepsManager(this)

        stepsManager.onStepsChanged = { current ->
            if (isCounting.value && initialSteps < 0) {
                initialSteps = current
                steps.value = 0f
            }
        }
        //Zobaczyć czy da się jakoś to obejść bo w teorii to jest niepotrzebne
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            requestPermissions(
                arrayOf(Manifest.permission.ACTIVITY_RECOGNITION),
                100
            )
        }
        enableEdgeToEdge()
        setContent {
            Tamagotchi_appTheme {
                LaunchedEffect(Unit) {
                    while (true) {
                        delay(1000)

                        character.tick()

                        if (isCounting.value) {
                            steps.value = stepsManager.totalSteps - initialSteps
                        }

                        stats.value = character.getStats()

                        // Zmienić to bo będzie wysypywać aplikacjie nie co sekundę tylko (30 - 60 sekund)
                        saveData()
                    }
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TamagotchiScreen(
                        stats = stats.value,
                        steps = steps.value.toInt(),
                        isCounting = isCounting.value,
                        onStart = {
                            isCounting.value = true
                            stepsManager.start()
                        },
                        onStop = {
                            isCounting.value = false
                            stepsManager.stop()
                        },
                        onFeed = {
                            character.feed()
                            stats.value = character.getStats()
                        },
                        onDrink = {
                            character.drink()
                            stats.value = character.getStats()
                        },
                        onPlay = {
                            character.play()
                            stats.value = character.getStats()
                        },
                        onSleep = {
                            character.sleep()
                            stats.value = character.getStats()
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stepsManager.stop()
        saveData()
    }
    // Funkcja, która zapisuje statystyki
    private fun saveData() {
        prefs.edit().apply {
            putInt("hunger", character.hunger)
            putInt("thirst", character.thirst)
            putInt("happiness", character.happiness)
            putInt("fatigue", character.fatigue)
            putInt("age", character.age)
            putInt("weight", character.weight)

            putFloat("steps", steps.value)
            putFloat("initialSteps", initialSteps)

            apply()
        }
    }

    // funkcja która odpowiada za wczytanie statystyk po ponownym odpaleniu aplikacji
    // Zrobić coś w stylu żeby cały czas spadało a nie tylko jak aplikacja jest aktywna,
    // jakieś obliczanie ile czasu minęło od ostatniego odpalenia czy coś podobne.
    private fun loadData() {
        character.hunger = prefs.getInt("hunger", 50)
        character.thirst = prefs.getInt("thirst", 50)
        character.happiness = prefs.getInt("happiness", 50)
        character.fatigue = prefs.getInt("fatigue", 0)
        character.age = prefs.getInt("age", 0)
        character.weight = prefs.getInt("weight", 5)
        steps.value = prefs.getFloat("steps", 0f)
        initialSteps = prefs.getFloat("initialSteps", -1f)
    }
}


@Composable
//Tutaj po prostu grafika calego ekranu i zmieniasz, tutaj możesz wszystko zmieniać tylko
//Przyciski się mogą wywalić na plecy jak je usuniesz i funkcje nie będą działać
fun TamagotchiScreen(
    stats: CharacterStats,
    steps: Int,
    isCounting: Boolean,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onFeed: () -> Unit,
    onDrink: () -> Unit,
    onPlay: () -> Unit,
    onSleep: () -> Unit,
    modifier: Modifier = Modifier
) {




    Column(
        modifier = modifier

    ) {
        //TamagotchiDevice bierze faktyczne funkcje z Character i se wpisuje
        TamagotchiDevice(
            onFeed = onFeed,
            onDrink = onDrink,
            onPlay = onPlay,
            onSleep = onSleep
        )
            Text(text = "Tamagotchi Status:")
            Text(text = "Głód: ${stats.hunger}")
            Text(text = "Nawodnienie: ${stats.thirst}")
            Text(text = "Szczęście: ${stats.happiness}")
            Text(text = "Zmęczenie: ${stats.fatigue}")
            Text(text = "Wiek: ${stats.age}")
            Text(text = "Waga: ${stats.weight}")

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Kroki od startu: $steps")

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

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
