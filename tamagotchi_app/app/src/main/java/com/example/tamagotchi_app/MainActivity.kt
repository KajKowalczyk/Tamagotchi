package com.example.tamagotchi_app

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.tamagotchi_app.ui.theme.Tamagotchi_appTheme

class MainActivity : ComponentActivity() {

    private val character = Character()
    private val handler = Handler(Looper.getMainLooper())
    private val status = mutableStateOf(character.status())

    private val tickRunnable = object : Runnable {
        override fun run() {
            character.tick()
            status.value = character.status()

            handler.postDelayed(this, 1000) // 3 min
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        character.feed()

        enableEdgeToEdge()

        handler.post(tickRunnable) // start timera

        setContent {
            Tamagotchi_appTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Nakarm(
                        name = status.value,
                        onFeed = {
                            character.feed()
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
fun Nakarm(
    name: String,
    onFeed: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Status: $name"
        )
        Button(onClick = onFeed) {
            Text("Nakarm tamagotchi")
        }
    }
}