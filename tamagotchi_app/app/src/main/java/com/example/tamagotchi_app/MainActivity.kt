package com.example.tamagotchi_app

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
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

class MainActivity : ComponentActivity() {

    private val character = Character()
    private val handler = Handler(Looper.getMainLooper())

    private val status = mutableStateOf(character.status())

    private lateinit var stepsManager: StepsManager
    private val steps = mutableStateOf(0f)
    private var initialSteps = -1f
    private var isCounting = false

    private val tickRunnable = object : Runnable {
        override fun run() {
            character.tick()

            if (isCounting) {
                steps.value = stepsManager.totalSteps - initialSteps
            }

            status.value = character.status()

            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        stepsManager = StepsManager(this)

        stepsManager.onStepsChanged = { current ->
            if (isCounting && initialSteps < 0) {
                initialSteps = current
                steps.value = 0f
            }
        }

        // NIE WIEM CZY TO POTRZEBNE CHAT GPT TO ZROBIL BO NIE CHCIALO LICZYC
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            requestPermissions(
                arrayOf(Manifest.permission.ACTIVITY_RECOGNITION),
                100
            )
        }

        enableEdgeToEdge()
        handler.post(tickRunnable)

        setContent {
            Tamagotchi_appTheme {

                val tamagotchi = TamagotchiEggDevice()
                tamagotchi.Display(screenDrawable = R.drawable.screen_static)
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TamagotchiScreen(
                        statusText = status.value,
                        steps = steps.value.toInt(),
                        isCounting = isCounting,
                        onStart = {
                            isCounting = true
                            stepsManager.start()
                        },
                        onStop = {
                            isCounting = false
                            stepsManager.stop()
                        },
                        onFeed = {
                            character.feed()
                            status.value = character.status()
                        },
                        onDrink = {
                            character.drink()
                            status.value = character.status()
                        },
                        onPlay = {
                            character.play()
                            status.value = character.status()
                        },
                        onSleep = {
                            character.sleep()
                            status.value = character.status()
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(tickRunnable)
        stepsManager.stop()
    }
}

@Composable
//Tutaj po prostu grafika calego ekranu i zmieniasz
fun TamagotchiScreen(
    statusText: String,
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
    Column(modifier = modifier.padding(16.dp)) {

        Text(text = "Tamagotchi Status:")
        Text(text = statusText)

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

        Button(onClick = onFeed) {
            Text("Nakarm")
        }
        Button(onClick = onDrink) {
            Text("Daj pić")
        }
        Button(onClick = onPlay) {
            Text("Baw się")
        }
        Button(onClick = onSleep) {
            Text("Śpij")
        }
    }
}