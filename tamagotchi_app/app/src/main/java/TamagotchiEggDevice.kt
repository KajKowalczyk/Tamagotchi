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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextAlign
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
    steps: Int,
    dailyStepsGoal: Int,
    goalReachedToday: Boolean,
    isWalking: Boolean,
    onHatched:    () -> Unit,
    onFeed: () -> Unit,
    onDrink: () -> Unit,
    onSleep: () -> Unit,
    onClean: () -> Unit,
    onWalk: () -> Unit,
    onStopWalk: () -> Unit,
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

    LaunchedEffect(isWalking) {
        roomBackground = if (isWalking) {
            R.drawable.moving_road
        } else {
            R.drawable.room_idle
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



        // Tło urządzenia, na którym wyświetlane są Tibimo, dymek i przyciski akcji.
        Image(
            painter = painterResource(id = R.drawable.ui_tamagotchi_pink),
            contentDescription = "tamagotchi device",
            modifier = Modifier.fillMaxSize()
        )

        if (isWalking) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .width(220.dp)
                    .height(225.dp)
                    .offset(y = 5.dp)
                    .padding(top = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = if (goalReachedToday) {
                        "Cel krokow osiagniety"
                    } else {
                        "Zostalo: ${(dailyStepsGoal - steps).coerceAtLeast(0)} krokow"
                    },
                    color = Color(0xFF2C2728),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Przeszedles: $steps krokow",
                    color = Color(0xFF2C2728),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Obszar ekranu urządzenia: w centrum znajduje się jajko albo Tibimo,
        // a w rogu pojawia się dymek z aktualną potrzebą.
        Box(
            modifier = Modifier
                .size(200.dp)
                .offset(y = if (isWalking) 34.dp else 0.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedEgg(
                petState = petState,
                lifeStage = lifeStage,
                isHatched = isHatched,
                onHatched = onHatched
            )

            // Dymek jest lekko przesunięty nad głowę postaci, żeby nie zasłaniał animacji.
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-5).dp, y = 15.dp)
            ) {
                ThoughtBubble(activeBubble)
            }
        }

        // Obszar dotykowy – użytkownik klikający w jego strefę rozwija menu.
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
                    if (isWalking) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            TamagotchiButton(buttonIcon = R.drawable.button_stopwalking, desc = "Stop walking") {
                                onStopWalk()
                                showButtons = false
                            }
                        }
                    } else {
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
                                onWalk(); showButtons = false
                            }
                        }
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            TamagotchiButton(R.drawable.button_clean, "Clean") {
                                onClean(); showButtons = false
                            }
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

        AnimatedVisibility(
            visible = showStats,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            StatsOverlay(stats) { showStats = false }
        }
    }
}

@Composable
fun StatsOverlay(stats: CharacterStats, onClose: () -> Unit) {
    Box(
        modifier = Modifier
            .width(232.dp)
            .height(176.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color.White.copy(alpha = 0.9f))
            .padding(8.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "STATYSTYKI", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(
                    text = "X",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .size(28.dp)
                        .clickable { onClose() }
                )
            }
            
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
            color = Color(0xFFD5B66E),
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
            BubbleType.SLEEP  -> R.drawable.thought_drink2
            BubbleType.CLEAN  -> R.drawable.thought_clean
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
    // informuje stan gry, że Tibimo jest już wykluty.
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
