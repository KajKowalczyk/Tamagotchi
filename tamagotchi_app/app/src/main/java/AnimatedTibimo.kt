package com.example.tamagotchi_app

import androidx.compose.foundation.layout.offset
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

//Animacje Tibimo podzielone na jego stage zycia - baby, toddler, adult
//Funkcja wysyła zestaw animacji zgodnie z otrzymanymi informacjami o jego stanie emocji i na jakim etapie zycia jest
@Composable
fun AnimatedTibimo(state: TibimoMood, lifeStage: TibimoLifeStage) {

    val frames = when (lifeStage) {
            TibimoLifeStage.BABY -> when (state) {
                TibimoMood.IDLE  -> listOf(R.drawable.tibimo_idle1,  R.drawable.tibimo_idle2, R.drawable.tibimo_idle3, R.drawable.tibimo_idle4, R.drawable.tibimo_idle5, R.drawable.tibimo_idle6,)
                TibimoMood.HAPPY -> listOf(R.drawable.tibimo_happy1, R.drawable.tibimo_happy2, R.drawable.tibimo_happy3, R.drawable.tibimo_happy4, R.drawable.tibimo_happy5, R.drawable.tibimo_happy6 )
                TibimoMood.SAD   -> listOf(R.drawable.tibimo_sad1, R.drawable.tibimo_sad2, R.drawable.tibimo_sad3, R.drawable.tibimo_sad4, R.drawable.tibimo_sad5, R.drawable.tibimo_sad6, R.drawable.tibimo_sad7, R.drawable.tibimo_sad8, R.drawable.tibimo_sad9)
                TibimoMood.SLEEP -> listOf(R.drawable.tibimo_asleep1, R.drawable.tibimo_asleep2, R.drawable.tibimo_asleep3, R.drawable.tibimo_asleep4, R.drawable.tibimo_asleep5)
            }
            TibimoLifeStage.TODDLER -> when (state) {
                TibimoMood.IDLE  -> listOf(R.drawable.tibimo2_idle1,  R.drawable.tibimo2_idle2, R.drawable.tibimo2_idle3, R.drawable.tibimo2_idle4, R.drawable.tibimo2_idle5, R.drawable.tibimo2_idle6, R.drawable.tibimo2_idle7)
                TibimoMood.HAPPY -> listOf(R.drawable.tibimo2_happy2, R.drawable.tibimo2_happy3, R.drawable.tibimo2_happy4, R.drawable.tibimo2_happy5, R.drawable.tibimo2_happy6, R.drawable.tibimo2_happy7)
                TibimoMood.SAD   -> listOf(R.drawable.tibimo2_sad1,   R.drawable.tibimo2_sad2, R.drawable.tibimo2_sad3, R.drawable.tibimo2_sad4, R.drawable.tibimo2_sad5)
                TibimoMood.SLEEP -> listOf(R.drawable.tibimo2_asleep1, R.drawable.tibimo2_asleep2, R.drawable.tibimo2_asleep3, R.drawable.tibimo_asleep4, R.drawable.tibimo_asleep5)
            }
            TibimoLifeStage.ADULT -> when (state) {
                TibimoMood.IDLE  -> listOf(R.drawable.tibimo3_idle1, R.drawable.tibimo3_idle2,R.drawable.tibimo3_idle3, R.drawable.tibimo3_idle4, R.drawable.tibimo3_idle5, R.drawable.tibimo3_idle6, R.drawable.tibimo3_idle7, R.drawable.tibimo3_idle8, R.drawable.tibimo3_idle9)
                TibimoMood.HAPPY -> listOf(R.drawable.tibimo3_happy1, R.drawable.tibimo3_happy2, R.drawable.tibimo3_happy3, R.drawable.tibimo3_happy4, R.drawable.tibimo3_happy5, R.drawable.tibimo3_happy6, R.drawable.tibimo3_happy7, R.drawable.tibimo3_happy8, R.drawable.tibimo3_happy9)
                TibimoMood.SAD   -> listOf(R.drawable.tibimo3_sad1, R.drawable.tibimo3_sad2, R.drawable.tibimo3_sad3, R.drawable.tibimo3_sad4, R.drawable.tibimo3_sad5)
                TibimoMood.SLEEP -> listOf(R.drawable.tibimo3_asleep1, R.drawable.tibimo3_asleep2, R.drawable.tibimo3_asleep3, R.drawable.tibimo3_asleep4, R.drawable.tibimo3_asleep5, R.drawable.tibimo3_asleep6)
            }
        }

    var currentFrame by remember(state, lifeStage) { mutableIntStateOf(0) }
    var offsetX by remember { mutableStateOf(0.dp) }

    LaunchedEffect(state, lifeStage) {
        while (true) {
            if (state == TibimoMood.IDLE) {
                // Okazjonalnie sie porusza w jedną albo drugą strone (50% szansy)
                if ((1..100).random() <= 50) {
                    val targetOffset = ((-20)..20).random().dp
                    // Poruszaj sie do danego miejsca w jakims tam opoznieniem
                    val steps = 10
                    val currentVal = offsetX.value
                    val diff = (targetOffset.value - currentVal) / steps
                    for (i in 1..steps) {
                        offsetX = (currentVal + diff * i).dp
                        delay(50)
                    }
                }

                // Animacja nie odpala sie co chwile, tylko "okazjonalnie"
                for (i in 0 until frames.size) {
                    currentFrame = i
                    delay(200)
                }
                // Zostaje na frame 1, nastepnie odpala cala animacje w przeciagu 3 do 6 sekund
                currentFrame = 0
                delay((3000..6000).random().toLong())
            } else {
                offsetX = 0.dp // Zresetuj pozycje dla innych stanów humorku
                // (narazie) dla innych robi ciagle
                delay(175)
                currentFrame = (currentFrame + 1) % frames.size
            }
        }
    }

    Image(
        painter = painterResource(id = frames[currentFrame]),
        contentDescription = "Tibimo $state $lifeStage",
        modifier = Modifier
            .size(120.dp)
            .offset(x = offsetX)
    )
}
