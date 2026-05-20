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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.tamagotchi_app.character.Character
import com.example.tamagotchi_app.character.CharacterStats
import com.example.tamagotchi_app.notifications.AlarmDirection
import com.example.tamagotchi_app.notifications.AlarmScheduler
import com.example.tamagotchi_app.notifications.AlarmType
import com.example.tamagotchi_app.notifications.Notifications
import com.example.tamagotchi_app.ui.theme.Tamagotchi_appTheme
import kotlinx.coroutines.delay
import java.time.LocalDate

class MainActivity : ComponentActivity() {

    private lateinit var prefs: SharedPreferences

    private val character = Character()
    private val characterTibimo = CharacterTibimo()
    private val eggHatched = mutableStateOf(false)
    private val stats = mutableStateOf(character.getStats())
    private lateinit var notifications: Notifications
    private lateinit var stepsManager: StepsManager
    private lateinit var alarmScheduler: AlarmScheduler

    private val steps = mutableStateOf(0f)
    private var initialSteps = 0f
    private val isCounting = mutableStateOf(false)
    private val dailyStepsGoal = mutableStateOf(8000)
    private val goalReachedToday = mutableStateOf(false)
    private var dailyGoalDate: String = LocalDate.now().toString()
    private var hungerTimer = 0
    private var cleanlinessTimer = 0
    private var thirstTimer = 0
    private var happinessTimer = 0
    private var fatigueTimer = 0
    private var saveTimer = 0
    private var closingTime: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicjalizacja shared preferences
        prefs = getSharedPreferences("tamagotchi_prefs", MODE_PRIVATE)

        // Wczytywanie statystyk
        loadData()

        // Obliczanie czasu online wywoływanie
        val ticks = calculateOfflineTicks(closingTime)
        applyOfflineTicks(ticks)

        stats.value = character.getStats()

        stepsManager = StepsManager(this)
        notifications = Notifications(this)
        alarmScheduler = AlarmScheduler()
        clearAllReminders()

        isCounting.value = true
        stepsManager.start()

        stepsManager.onStepsChanged = { current ->
            if (isCounting.value) {
                steps.value = (current - initialSteps).coerceAtLeast(0f)
            }
        }
        //Zobaczyć czy da się jakoś to obejść bo w teorii to jest niepotrzebne
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            requestPermissions(
                arrayOf(
                    Manifest.permission.ACTIVITY_RECOGNITION,
                    Manifest.permission.POST_NOTIFICATIONS
                ),
                100
            )
        }
        enableEdgeToEdge()
        setContent {
            Tamagotchi_appTheme {
                LaunchedEffect(Unit) {
                    while (true) {
                        delay(1000)
                        resetDailyGoalIfNeeded()
                        //Liczenie ile sekund minęło
                        happinessTimer += 1
                        hungerTimer += 1
                        cleanlinessTimer += 1
                        thirstTimer += 1
                        fatigueTimer += 1
                        saveTimer += 1
                        //Co upłynięcie sekund niech spada
                        if (happinessTimer >= 3){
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
                        if (fatigueTimer >= 60){
                            character.fatigueTick()
                            fatigueTimer = 0
                        }

                        if (isCounting.value) {
                            steps.value = (stepsManager.totalSteps - initialSteps).coerceAtLeast(0f)
                            if (!goalReachedToday.value && steps.value >= dailyStepsGoal.value) {
                                goalReachedToday.value = true
                            }
                        }

                        if (goalReachedToday.value) {
                            character.happiness = 100
                        }

                        stats.value = character.getStats()

                        if (saveTimer >= 45) {
                            saveData()
                            saveTimer = 0
                        }
                    }
                }
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TamagotchiScreen(
                        stats = stats.value,
                        steps = steps.value.toInt(),
                        dailyStepsGoal = dailyStepsGoal.value,
                        goalReachedToday = goalReachedToday.value,
                        isCounting = isCounting.value,
                        characterTibimo = characterTibimo,
                        isHatched = eggHatched.value,
                        onHatched = { 
                            eggHatched.value = true
                            saveData() 
                        },
                        onStart = {
                            isCounting.value = true
                            if (stepsManager.totalSteps > 0f) {
                                initialSteps = stepsManager.totalSteps - steps.value
                            }
                            stepsManager.start()
                        },
                        onStop = {
                            isCounting.value = false
                            stepsManager.stop()
                        },
                        onFeed = {
                            character.feed()
                            clearReminder(AlarmType.HUNGER)
                            stats.value = character.getStats()
                        },
                        onDrink = {
                            character.drink()
                            clearReminder(AlarmType.THIRST)
                            stats.value = character.getStats()
                        },
                        onPlay = {
                            character.play()
                            clearReminder(AlarmType.HAPPINESS)
                            stats.value = character.getStats()
                        },
                        onSleep = {
                            character.sleep()
                            clearReminder(AlarmType.FATIGUE)
                            stats.value = character.getStats()
                        },
                        onClean = {
                            character.clean()
                            clearReminder(AlarmType.CLEANLINESS)
                            stats.value = character.getStats()
                        },
                        onDailyGoalChange = { newGoal ->
                            dailyStepsGoal.value = newGoal.coerceAtLeast(1)
                            goalReachedToday.value = steps.value >= dailyStepsGoal.value
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
    override fun onStop() {
        super.onStop()
        saveData()
        saveClosingTime()
        scheduleOfflineAlarms()
    }
    override fun onDestroy() {
        super.onDestroy()
        stepsManager.stop()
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
            putInt("cleanliness", character.cleanliness)
            putFloat("steps", steps.value)
            putFloat("initialSteps", initialSteps)
            putInt("dailyStepsGoal", dailyStepsGoal.value)
            putBoolean("goalReachedToday", goalReachedToday.value)
            putString("dailyGoalDate", dailyGoalDate)
            putBoolean("eggHatched", eggHatched.value)

            apply()
        }
    }
    private fun saveClosingTime(){
        prefs.edit().apply {
            putLong("closingTime", System.currentTimeMillis())

            apply()
        }
    }

    private fun resetDailyGoalIfNeeded() {
        val today = LocalDate.now().toString()
        if (dailyGoalDate != today) {
            dailyGoalDate = today
            goalReachedToday.value = false
            initialSteps = stepsManager.totalSteps
            steps.value = 0f
        }
    }
    private fun loadData() {
        character.hunger = prefs.getInt("hunger", 50)
        character.thirst = prefs.getInt("thirst", 50)
        character.happiness = prefs.getInt("happiness", 50)
        character.fatigue = prefs.getInt("fatigue", 0)
        character.age = prefs.getInt("age", 0)
        character.weight = prefs.getInt("weight", 5)
        character.cleanliness = prefs.getInt("cleanliness", 50)
        steps.value = prefs.getFloat("steps", 0f)
        initialSteps = prefs.getFloat("initialSteps", 0f)
        dailyStepsGoal.value = prefs.getInt("dailyStepsGoal", 8000)
        goalReachedToday.value = prefs.getBoolean("goalReachedToday", false)
        dailyGoalDate = prefs.getString("dailyGoalDate", LocalDate.now().toString()) ?: LocalDate.now().toString()
        closingTime = prefs.getLong("closingTime", System.currentTimeMillis())
        eggHatched.value = prefs.getBoolean("eggHatched", false)

        if (dailyGoalDate != LocalDate.now().toString()) {
            dailyGoalDate = LocalDate.now().toString()
            goalReachedToday.value = false
            steps.value = 0f
        }
    }


    data class OfflineTicks(
        val hunger: Int,
        val cleanliness: Int,
        val thirst: Int,
        val happiness: Int,
        val fatigue: Int
    )

    private fun calculateOfflineTicks(closingTime: Long): OfflineTicks {
        val elapsedMillis = System.currentTimeMillis() - closingTime
        val elapsedSeconds = maxOf(0L, elapsedMillis / 1000L)
        return OfflineTicks(
            hunger = (elapsedSeconds / 5L).toInt(),
            cleanliness = (elapsedSeconds / 5L).toInt(),
            thirst = (elapsedSeconds / 5L).toInt(),
            happiness = (elapsedSeconds / 3L).toInt(),
            fatigue = (elapsedSeconds / 60L).toInt()
        )
    }
    private fun clearReminder(alarmType: AlarmType) {
        alarmScheduler.cancelAlarm(this, alarmType)
        notifications.cancelNotification(alarmType.notificationId)
    }
    private fun clearAllReminders() {
        AlarmType.entries.forEach { alarmType ->
            clearReminder(alarmType)
        }
    }

    private fun applyOfflineTicks(ticks: OfflineTicks) {
        character.hunger = (character.hunger - ticks.hunger).coerceIn(0, 100)
        character.cleanliness = (character.cleanliness - ticks.cleanliness).coerceIn(0, 100)
        character.thirst = (character.thirst - ticks.thirst).coerceIn(0, 100)
        character.happiness = (character.happiness - ticks.happiness).coerceIn(0, 100)
        character.fatigue = (character.fatigue + ticks.fatigue).coerceIn(0, 100) // plus!
    }
    private fun scheduleOfflineAlarms() {
        val stats = character.getStats()
        val now = System.currentTimeMillis()

        AlarmType.entries.forEach { alarmType ->
            val currentValue = when (alarmType) {
                AlarmType.HUNGER -> stats.hunger
                AlarmType.THIRST -> stats.thirst
                AlarmType.CLEANLINESS -> stats.cleanliness
                AlarmType.HAPPINESS -> stats.happiness
                AlarmType.FATIGUE -> stats.fatigue
            }

            val ticksUntilThreshold = when (alarmType.direction) {
                AlarmDirection.DECREASES -> currentValue - alarmType.threshold
                AlarmDirection.INCREASES -> alarmType.threshold - currentValue
            }

            val delayMillis = if (ticksUntilThreshold <= 0) {
                10_000L
            } else {
                ticksUntilThreshold * alarmType.tickSeconds * 1000L
            }

            alarmScheduler.triggerAtMillis(
                this,
                now + delayMillis,
                alarmType
            )
        }
    }
}


@Composable
//Tutaj po prostu grafika calego ekranu i zmieniasz, tutaj możesz wszystko zmieniać tylko
//Przyciski się mogą wywalić na plecy jak je usuniesz i funkcje nie będą działać
//Nie ma przycisku onClean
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
