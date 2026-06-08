package com.example.tamagotchi_app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.tamagotchi_app.data.CharacterPreferences
import com.example.tamagotchi_app.notifications.ReminderManager
import com.example.tamagotchi_app.steps.StepsManager
import com.example.tamagotchi_app.ui.screens.TamagotchiScreen
import com.example.tamagotchi_app.ui.theme.Tamagotchi_appTheme

class MainActivity : ComponentActivity() {
    private val viewModel by viewModels<TamagotchiViewModel>()
    private lateinit var stepsManager: StepsManager
    private lateinit var reminderManager: ReminderManager
    private val isWalking = mutableStateOf(false)
    private var startWalkingAfterPermission = false
    private val requestPermissionsLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            if (hasActivityRecognitionPermission() && startWalkingAfterPermission) {
                startWalking()
            }
            startWalkingAfterPermission = false
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("tamagotchi_prefs", MODE_PRIVATE)
        viewModel.initialize(CharacterPreferences(prefs))
        stepsManager = StepsManager(this)
        reminderManager = ReminderManager(this)
        reminderManager.clearAllReminders()
        stepsManager.onStepsChanged = { current ->
            viewModel.updateSteps(current)
        }
        viewModel.startGameLoop()
        enableEdgeToEdge()
        setContent {
            Tamagotchi_appTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TamagotchiScreen(
                        stats = viewModel.stats.value,
                        steps = viewModel.steps.value.toInt(),
                        dailyStepsGoal = viewModel.dailyStepsGoal.value,
                        goalReachedToday = viewModel.goalReachedToday.value,
                        isWalking = isWalking.value,
                        happinessRewardEvent = viewModel.happinessRewardEvent.value,
                        characterTibimo = viewModel.characterTibimo,
                        isHatched = viewModel.eggHatched.value,
                        onHatched = viewModel::hatchEgg,
                        onFeed = viewModel::feed,
                        onDrink = viewModel::drink,
                        onSleep = viewModel::sleep,
                        onClean = viewModel::clean,
                        onWalk = ::startWalkingWhenPermitted,
                        onStopWalk = ::stopWalking,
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

    private fun startWalkingWhenPermitted() {
        val missingPermissions = mutableListOf<String>()

        if (!hasActivityRecognitionPermission()) {
            missingPermissions += Manifest.permission.ACTIVITY_RECOGNITION
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            missingPermissions += Manifest.permission.POST_NOTIFICATIONS
        }

        if (missingPermissions.isEmpty()) {
            startWalking()
        } else {
            startWalkingAfterPermission = true
            requestPermissionsLauncher.launch(missingPermissions.toTypedArray())
        }
    }

    private fun startWalking() {
        stepsManager.start()
        isWalking.value = true
    }

    private fun stopWalking() {
        stepsManager.stop()
        isWalking.value = false
    }

    private fun hasActivityRecognitionPermission(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) ==
            PackageManager.PERMISSION_GRANTED
    }
}
