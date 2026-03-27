package com.example.tamagotchi_app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding

@Composable
fun TamagotchiDevice(
    //placeholdery funkcji zeby weszly clean icony itp
    onFeed: () -> Unit,
    onDrink: () -> Unit,
    onPlay: () -> Unit,
    onSleep: () -> Unit
) {


    var showButtons by remember { mutableStateOf(false) }


    Box(
        modifier = Modifier
            .width(500.dp)
            .height(500.dp),
        contentAlignment = Alignment.Center
    ) {


        // Tamagotchi Device
        Image(
            painter = painterResource(id = R.drawable.ui_tamagotchi_pink),
            contentDescription = "tamagotchi device",
            modifier = Modifier.fillMaxSize()
        )

        // Animacja jajka
        AnimatedEgg()
    }

    //blank Box ktory bedzie sluzyl jako placeholder przyciskow
    Box(
        modifier = Modifier
            .width(238.dp)
            .height(105.dp)
            .offset(y = (-253).dp)
            .offset(x = (50).dp)
            .background(Color.Red.copy(alpha = 0.3f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { showButtons = !showButtons },
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = showButtons,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    Modifier.padding(10.dp)
                ) {
                    TamagotchiButton(R.drawable.button_eat, "Feed") {
                        onFeed(); showButtons = false
                    }
                    TamagotchiButton(R.drawable.button_drink, "Drink") {
                        onDrink(); showButtons = false
                    }
                }
                Row (
                    Modifier.padding(10.dp)
                ) {
                    TamagotchiButton(R.drawable.button_play, "Play") {
                        onPlay(); showButtons = false
                    }
                    TamagotchiButton(R.drawable.button_sleep, "Sleep") {
                        onSleep(); showButtons = false
                    }
                }
            }
        }
    }
}

@Composable
fun TamagotchiButton(buttonIcon: Int, contentDescription: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(32.dp)
            //ucina mi w circle shape - czyli tak jak sa buttons
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center

    ) {
        Image(
            painter = painterResource(id = buttonIcon),
            contentDescription = contentDescription,
            modifier = Modifier.size(32.dp)
        )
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

    //Rozbijajace sie jajko frame by frame
    LaunchedEffect(Unit) {
        while (true) {
            delay(500) // czas kiedy przechodzi do kolejnej
            currentFrame = (currentFrame + 1) % frames.size
        }
    }

    Image(
        painter = painterResource(id = frames[currentFrame]),
        contentDescription = "Animated Egg",
        modifier = Modifier.size(150.dp)
    )
}