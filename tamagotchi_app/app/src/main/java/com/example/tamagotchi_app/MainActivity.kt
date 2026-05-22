package com.example.tamagotchi_app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.tamagotchi_app.data.CharacterPreferences
import com.example.tamagotchi_app.notifications.ReminderManager
import com.example.tamagotchi_app.steps.StepsManager
import com.example.tamagotchi_app.ui.screens.TamagotchiScreen
import com.example.tamagotchi_app.ui.theme.Tamagotchi_appTheme

class MainActivity : ComponentActivity() {
    private val viewModel by viewModels<TamagotchiViewModel>()
    private lateinit var stepsManager: StepsManager
    private lateinit var reminderManager: ReminderManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("tamagotchi_prefs", MODE_PRIVATE)
        viewModel.initialize(CharacterPreferences(prefs))
        stepsManager = StepsManager(this)
        reminderManager = ReminderManager(this)
        reminderManager.clearAllReminders()
        viewModel.startCounting()
        stepsManager.start()
        stepsManager.onStepsChanged = { current ->
            viewModel.updateSteps(current)
        }
        viewModel.startGameLoop {
            stepsManager.totalSteps
        }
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
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TamagotchiScreen(
                        stats = viewModel.stats.value,
                        steps = viewModel.steps.value.toInt(),
                        dailyStepsGoal = viewModel.dailyStepsGoal.value,
                        goalReachedToday = viewModel.goalReachedToday.value,
                        isCounting = viewModel.isCounting.value,
                        characterTibimo = viewModel.characterTibimo,
                        isHatched = viewModel.eggHatched.value,
                        onHatched = viewModel::hatchEgg,
                        onStart = {
                            viewModel.startCounting()
                            stepsManager.start()
                            viewModel.updateSteps(stepsManager.totalSteps)
                        },
                        onStop = {
                            viewModel.stopCounting()
                            stepsManager.stop()
                        },
                        onFeed = viewModel::feed,
                        onDrink = viewModel::drink,
                        onPlay = viewModel::play,
                        onSleep = viewModel::sleep,
                        onClean = viewModel::clean,
                        onDailyGoalChange = viewModel::updateDailyGoal,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        viewModel.saveData()
        viewModel.saveClosingTime()
        reminderManager.scheduleOfflineAlarms(viewModel.stats.value)
    }

    override fun onDestroy() {
        super.onDestroy()
        stepsManager.stop()
    }
}
