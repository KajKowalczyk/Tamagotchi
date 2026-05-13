package com.example.tamagotchi_app

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

//Eksperymentalne podejscie do trzymania stanow tibimo - klasa enum
enum class TibimoMood { IDLE , HAPPY, SAD, SLEEP }

enum class TibimoLifeStage { BABY, TODDLER, ADULT }


//Animacje Tibimo podzielone na jego stage zycia - baby, toddler, adult
//Funkcja wysyła zestaw animacji zgodnie z otrzymanymi informacjami o jego stanie emocji i na jakim etapie zycia jest
@Composable
fun AnimatedTibimo(state: TibimoMood, lifeStage: TibimoLifeStage) {

    val frames = when (lifeStage) {
            TibimoLifeStage.BABY -> when (state) {
                TibimoMood.IDLE  -> listOf(R.drawable.tibimo_idle1,  R.drawable.tibimo_idle2, R.drawable.tibimo_idle3, R.drawable.tibimo_idle4, R.drawable.tibimo_idle5, R.drawable.tibimo_idle6,)
                TibimoMood.HAPPY -> listOf(R.drawable.tibimo_happy1, R.drawable.tibimo_happy2, R.drawable.tibimo_happy3, R.drawable.tibimo_happy4, R.drawable.tibimo_happy5, R.drawable.tibimo_happy6 )
                TibimoMood.SAD   -> listOf(R.drawable.tibimo_sad1, R.drawable.tibimo_sad2, R.drawable.tibimo_sad3, R.drawable.tibimo_sad4, R.drawable.tibimo_sad5, R.drawable.tibimo_sad6, R.drawable.tibimo_sad7, R.drawable.tibimo_sad8, R.drawable.tibimo_sad9   )
                TibimoMood.SLEEP -> listOf(R.drawable.tibimo_asleep1, R.drawable.tibimo_asleep2, R.drawable.tibimo_asleep3, R.drawable.tibimo_asleep4, R.drawable.tibimo_asleep5)
            }
            TibimoLifeStage.TODDLER -> when (state) {
                TibimoMood.IDLE  -> listOf(R.drawable.tibimo2_idle1,  R.drawable.tibimo2_idle2, R.drawable.tibimo2_idle3, R.drawable.tibimo2_idle4, R.drawable.tibimo2_idle5, R.drawable.tibimo2_idle6, R.drawable.tibimo2_idle7)
                TibimoMood.HAPPY -> listOf(R.drawable.tibimo2_happy2, R.drawable.tibimo2_happy3, R.drawable.tibimo2_happy4, R.drawable.tibimo2_happy5, R.drawable.tibimo2_happy6, R.drawable.tibimo2_happy7)
                TibimoMood.SAD   -> listOf(R.drawable.tibimo2_sad1,   R.drawable.tibimo2_sad2, R.drawable.tibimo2_sad3, R.drawable.tibimo2_sad4, R.drawable.tibimo2_sad5, R.drawable.tibimo2_sad6)
                TibimoMood.SLEEP -> TODO()
            }
            TibimoLifeStage.ADULT -> when (state) {
                TibimoMood.IDLE  -> TODO()
                TibimoMood.HAPPY -> TODO()
                TibimoMood.SAD   -> TODO()
                TibimoMood.SLEEP -> TODO()
            }
        }

    var currentFrame by remember { mutableIntStateOf(0) }

    LaunchedEffect(state) {
        currentFrame = 0
        while (true) {
            delay(175)
            currentFrame = (currentFrame + 1) % frames.size
        }
    }

    Image(
        painter = painterResource(id = frames[currentFrame]),
        contentDescription = "Tibimo $state $lifeStage",
        modifier = Modifier.size(100.dp)
    )
}


@Composable
fun AnimatedEgg() {
    val frames = listOf(
        R.drawable.egg,
        R.drawable.egg1,
        R.drawable.egg2,
        R.drawable.egg4,
        R.drawable.egg6
    )

    var currentFrame by remember { mutableIntStateOf(0) }
    var eggHatched by remember { mutableStateOf(false) }

    //Rozbijajace sie jajko frame by frame
    LaunchedEffect(Unit) {
        while (currentFrame < frames.size - 1) {
            delay(500) // czas kiedy przechodzi do kolejnej
            currentFrame++
        }
        eggHatched = true
    }

    if  (eggHatched) {
        Image(
            painter = painterResource(id = R.drawable.tamagotchi_idle),
            contentDescription = "Tamagotchi Idle",
            modifier = Modifier.size(100.dp)
        )
    } else {
        Image(
            painter = painterResource(id = frames[currentFrame]),
            contentDescription = "Animated Egg",
            modifier = Modifier.size(60.dp)
        )
    }
}