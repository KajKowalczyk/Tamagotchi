package com.example.tamagotchi_app

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun TamagotchiDevice() {
    Box(
        modifier = Modifier
            .width(500.dp)
            .height(500.dp),
        contentAlignment = Alignment.Center
    ) {

        )
        // The Pink Device Frame
        Image(
            painter = painterResource(id = R.drawable.ui_tamagotchi_pink),
            contentDescription = "tamagotchi device",
            modifier = Modifier.fillMaxSize()
        )

        // The Animated Egg
        AnimatedEgg()
    }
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

    // Effect to cycle through frames
    LaunchedEffect(Unit) {
        while (true) {
            delay(500) // Change frame every 500ms
            currentFrame = (currentFrame + 1) % frames.size
        }
    }

    Image(
        painter = painterResource(id = frames[currentFrame]),
        contentDescription = "Animated Egg",
        modifier = Modifier.size(150.dp)
    )
}