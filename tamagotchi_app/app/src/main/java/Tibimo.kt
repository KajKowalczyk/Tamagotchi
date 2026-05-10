package com.example.tamagotchi_app

import androidx.compose.runtime.Composable
import java.lang.reflect.Modifier

//Eksperymentalne podejscie do trzymania stanow tibimo - klasa enum
enum class TibimoStage { BABY, TODDLER, ADULT }

enum class TibimoMood { IDLE , HUNGRY, SAD, SLEEP }

//data class przetrzymuje ciagle dane o naszym pecie
data class Tibimo(
    val stage: TibimoStage = TibimoStage.BABY,
    val mood: TibimoMood = TibimoMood.IDLE
)

//Tutaj miejsce na animacje - jeszcze nie wiem jak to podzielic
//Tibimo.IDLE -> listOf(//R.drawable.tibimo_idle1
//...

//Komentarze na tym bo wywala blad do poprawy
//@Composable
//fun AnimatedPet(
//    stage: TibimoStage,
//    mood: TibimoMood,
//    modifier: Modifier = Modifier
//){
//
//}