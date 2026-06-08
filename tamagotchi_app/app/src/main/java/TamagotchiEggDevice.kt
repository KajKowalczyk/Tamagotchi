package com.example.tamagotchi_app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import com.example.tamagotchi_app.character.CharacterStats
import kotlinx.coroutines.delay

@Composable
fun TamagotchiDevice(
    stats: CharacterStats,
    petState:     TibimoMood,
    activeBubble: BubbleType?,
    lifeStage:    TibimoLifeStage,
    isHatched:    Boolean,
    onHatched:    () -> Unit,
    onFeed: () -> Unit,
    onDrink: () -> Unit,
    onSleep: () -> Unit,
    onClean: () -> Unit,
    onWalk: () -> Unit,
) {


    var showButtons by remember { mutableStateOf(false) }
    var showStats by remember { mutableStateOf(false) }
    var roomBackground by remember { mutableIntStateOf(R.drawable.room_idle) }
    val context = LocalContext.current

    LaunchedEffect(roomBackground) {
        if (roomBackground != R.drawable.room_idle && roomBackground != R.drawable.moving_road) {
            delay(2000)
            roomBackground = R.drawable.room_idle
        }
    }


    Box(
        modifier = Modifier
            .width(500.dp)
            .height(500.dp),
        contentAlignment = Alignment.Center
    ) {


        if (roomBackground == R.drawable.moving_road) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(R.drawable.moving_road)
                    .decoderFactory(ImageDecoderDecoder.Factory())
                    .build(),
                contentDescription = "walking road",
                modifier = Modifier
                    .align(Alignment.Center)
                    .width(346.dp)
                    .height(225.dp)
                    .offset(y = 5.dp),
                contentScale = ContentScale.Crop
            )
        } else {
            Image(
                painter = painterResource(id = roomBackground),
                contentDescription = "tamagotchi room",
                modifier = Modifier
                    .align(Alignment.Center)
                    .width(346.dp)
                    .height(225.dp)
                    .offset(y = 5.dp),
                contentScale = ContentScale.Crop
            )
        }



        // Tlo urzadzenia, na ktorym wyswietlane sa zwierzak, dymek i przyciski akcji.
        Image(
            painter = painterResource(id = R.drawable.ui_tamagotchi_pink),
            contentDescription = "tamagotchi device",
            modifier = Modifier.fillMaxSize()
        )

        // Obszar ekranu urzadzenia: w centrum znajduje sie jajko albo Tibimo,
        // a w rogu pojawia sie dymek z aktualna potrzeba.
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

            // Dymek jest lekko przesuniety nad glowe postaci, zeby nie zaslanial animacji.
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-5).dp, y = 15.dp)
            ) {
                ThoughtBubble(activeBubble)
            }
        }

        AnimatedVisibility(
            visible = showStats,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            StatsOverlay(stats) { showStats = false }
        }



        // Obszar dotykowy - użytkownik klikający w jego strefę rozwija menu
        Box(

            modifier = Modifier
                .align(Alignment.Center)
                .width(219.dp)
                .height(145.dp)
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
                            roomBackground = R.drawable.room_kitchen; onFeed(); showButtons = false
                        }
                        TamagotchiButton(R.drawable.button_drink, "Drink") {
                            roomBackground = R.drawable.room_kitchen; onDrink(); showButtons = false
                        }
                        TamagotchiButton(buttonIcon = R.drawable.button_walking, desc = "Walk") {
                            roomBackground = R.drawable.moving_road; onWalk(); showButtons = false
                        }
                    }
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        TamagotchiButton(R.drawable.button_sleep, "Sleep") {
                            onSleep(); showButtons = false
                        }
                        TamagotchiButton(R.drawable.button_statistics, "Stats") {
                            showStats = !showStats; showButtons = false
                        }

                    }
                }
            }
        }
    }
}

@Composable
fun StatsOverlay(stats: CharacterStats, onClose: () -> Unit) {
    Box(
        modifier = Modifier
            .width(242.dp)
            .height(184.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.9f))
            .clickable { onClose() }
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "STATISTICS", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            
            StatBar(label = "Hunger", value = stats.hunger / 100f)
            StatBar(label = "Thirst", value = stats.thirst / 100f)
            StatBar(label = "Fatigue", value = stats.fatigue / 100f)
            StatBar(label = "Happy", value = stats.happiness / 100f)
            StatBar(label = "Clean", value = stats.cleanliness / 100f)
            
            Text(text = "Age: ${stats.age} | Weight: ${stats.weight}", fontSize = 10.sp)
        }
    }
}

@Composable
fun StatBar(label: String, value: Float) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, fontSize = 10.sp)
        LinearProgressIndicator(
            progress = { value.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = Color(0xFFFF69B4),
            trackColor = Color.LightGray
        )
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
            contentDescription = "Speech bubble ${bubble.name}",
            modifier           = Modifier.size(60.dp)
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

    // Sekwencja wyklucia przechodzi przez kolejne klatki jajka, a po ostatniej
    // informuje stan gry, ze Tibimo jest juz wykluty.
    LaunchedEffect(isHatched) {
        if (!isHatched) {
            currentFrame = 0
            while (currentFrame < frames.size - 1) {
                delay(500)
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
