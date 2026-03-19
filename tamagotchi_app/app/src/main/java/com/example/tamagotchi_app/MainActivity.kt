package com.example.tamagotchi_app

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tamagotchi_app.ui.theme.Tamagotchi_appTheme

class MainActivity : ComponentActivity() {

    private val character = Character()
    private val handler = Handler(Looper.getMainLooper())
    private val status = mutableStateOf(character.status())

    private val tickRunnable = object : Runnable {
        override fun run() {
            character.tick()
            status.value = character.status()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handler.post(tickRunnable)

        setContent {
            Tamagotchi_appTheme {

                val tamagotchi = TamagotchiEggDevice()
                tamagotchi.Display(screenDrawable = R.drawable.screen_static)
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TamagotchiScreen(
                        statusText = status.value,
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
    }
}

@Composable
//Tutaj po prostu grafika calego ekranu i zmieniasz
fun TamagotchiScreen(
    statusText: String,
    onFeed: () -> Unit,
    onDrink: () -> Unit,
    onPlay: () -> Unit,
    onSleep: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(16.dp)) {
        Text(text = "Tamagotchi Status:", modifier = Modifier.padding(bottom = 8.dp))
        Text(text = statusText)
        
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
