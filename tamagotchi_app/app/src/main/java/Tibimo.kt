package com.example.tamagotchi_app

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

//Eksperymentalne podejscie do trzymania stanow tibimo - klasa enum
enum class TibimoStage { BABY, TODDLER, ADULT }

enum class TibimoMood { IDLE , HAPPY, SAD, SLEEP }

@Composable
fun AnimatedTibimo(state: TibimoMood) {

    val frames = when (state) {
        TibimoMood.IDLE -> listOf(R.drawable.tibimo_idle1, R.drawable.tibimo_idle2, R.drawable.tibimo_idle4, R.drawable.tibimo_idle5, R.drawable.tibimo_idle6)
        TibimoMood.HAPPY -> listOf(R.drawable.tibimo_happy1, R.drawable.tibimo_happy2, R.drawable.tibimo_happy3, R.drawable.tibimo_happy4, R.drawable.tibimo_happy5, R.drawable.tibimo_happy6)
        TibimoMood.SAD -> listOf(R.drawable.tibimo_sad1, R.drawable.tibimo_sad2, R.drawable.tibimo_sad3, R.drawable.tibimo_sad4, R.drawable.tibimo_sad5, R.drawable.tibimo_sad6, R.drawable.tibimo_sad7, R.drawable.tibimo_sad8, R.drawable.tibimo_sad9)
        TibimoMood.SLEEP -> listOf(R.drawable.tibimo_asleep1, R.drawable.tibimo_asleep2, R.drawable.tibimo_asleep3, R.drawable.tibimo_asleep4, R.drawable.tibimo_asleep5)
    }

    var currentFrame by remember { mutableIntStateOf(0) }

    LaunchedEffect(state) {
        currentFrame = 0
        while (true) {
            delay(150)
            currentFrame = (currentFrame + 1) % frames.size
        }
    }

    Image(
        painter = painterResource(id = frames[currentFrame]),
        contentDescription = "Tibimo $state",
        modifier = Modifier.size(100.dp)
    )
}
