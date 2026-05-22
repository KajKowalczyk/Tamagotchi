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
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding

@Composable
fun TamagotchiDevice(
    petState:     TibimoMood,
    activeBubble: BubbleType?,
    lifeStage:    TibimoLifeStage,
    isHatched:    Boolean,
    onHatched:    () -> Unit,
    onFeed: () -> Unit,
    onDrink: () -> Unit,
    onPlay: () -> Unit,
    onSleep: () -> Unit,
    onClean: () -> Unit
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

        // Box na zwierzoka i jego thoughtBubble
        Box(
            modifier = Modifier.size(200.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedEgg(
                petState = petState,
                lifeStage = lifeStage,
                isHatched = isHatched,
                onHatched = onHatched
            )

            // thoughtBubble znajduje się nad głową zwierzaczka
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-5).dp, y = 15.dp) // Adjusted offset to bring the larger bubble closer to the pet
            ) {
                ThoughtBubble(activeBubble)
            }
        }



        //blank Box ktory bedzie sluzyl jako placeholder przyciskow
        Box(

            modifier = Modifier
                .align(Alignment.Center)
                .width(219.dp)
                .height(145.dp)
               // .offset(y = (35).dp)
               // .offset(x = (15).dp)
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
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        TamagotchiButton(R.drawable.button_eat, "Feed") {
                            onFeed(); showButtons = false
                        }
                        TamagotchiButton(R.drawable.button_drink, "Drink") {
                            onDrink(); showButtons = false
                        }
                    }
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp)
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
}

@Composable
fun ThoughtBubble(bubble: BubbleType?) {
    AnimatedVisibility(
        visible = bubble != null,
        enter   = fadeIn() + scaleIn(),
        exit    = fadeOut() + scaleOut()

    ) {
        val icon = when (bubble) {
            BubbleType.FOOD  -> R.drawable.thought_food
            BubbleType.WATER -> R.drawable.thought_drink
            BubbleType.WALK  -> R.drawable.thought_drink2
            null             -> return@AnimatedVisibility
        }
        Image(
            painter            = painterResource(id = icon),
            contentDescription = "Speech bubble ${bubble?.name}",
            modifier           = Modifier.size(60.dp) // Increased from 40.dp
        )


    }
}
@Composable
fun TamagotchiButton(buttonIcon: Int, desc: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(62.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center

    ) {
        Image(
            painter = painterResource(id = buttonIcon),
            contentDescription = desc,
            modifier = Modifier.size(62.dp)
        )
    }
}

@Composable
fun AnimatedEgg(
    petState:  TibimoMood,
    lifeStage: TibimoLifeStage,
    isHatched: Boolean,
    onHatched: () -> Unit
) {
    val frames = listOf(
        R.drawable.egg,
        R.drawable.egg1,
        R.drawable.egg2,
        R.drawable.egg4,
        R.drawable.egg6
    )

    var currentFrame by remember { mutableIntStateOf(0) }

    //Rozbijajace sie jajko frame by frame
    LaunchedEffect(isHatched) {
        if (!isHatched) {
            currentFrame = 0
            while (currentFrame < frames.size - 1) {
                delay(500) // czas kiedy przechodzi do kolejnej
                currentFrame++
            }
            onHatched()
        }
    }

    if  (isHatched) {
        AnimatedTibimo(state = petState, lifeStage =  lifeStage)
    } else {
        Image(
            painter = painterResource(id = frames[currentFrame]),
            contentDescription = "Animated Egg",
            modifier = Modifier.size(80.dp)
        )
    }
}
