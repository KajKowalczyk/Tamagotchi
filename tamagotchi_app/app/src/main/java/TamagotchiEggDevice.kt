import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

//chinski przyjaciel szepnal mi slowko ze tak najlepiej operowac nad jego stanami w formie wygladowej
enum class TamagotchiState {
    EGG,
    PET
}

@Composable
fun PetSprite(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.Tamagotchi_Idle),
        contentDescription = "Tamagotchi Pet",
        modifier = modifier,
        filterQuality = FilterQuality.None
    )
}

@Composable
fun TamagotchiLook(
    modifier: Modifier = Modifier
) {
    var state by remember { mutableStateOf(TamagotchiState.EGG) }

    Box(modifier = modifier) {

        when (state) {

@Composable
fun TamagotchiEgg(screenDrawable: Int, screenSizeDp: Int = 128) {
    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAligment = Aligment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.Ui_Tamagotchi_Pink)
            contentDescription = "Tamagotchi Screen UI"
            modifier.fillMaxSize()
                .background(Color.Red),
            filterQuality = filterQuality.None
        )
        Image(
            painter = painterResource(R.drawable.Ui_Tamagotchi_Pink),
            contentDescription = "Tamagotchi Device",
            modifier = Modifier.fillMaxSize(),
            filterQuality = FilterQuality.None
        )

    }
}


@Composable
fun EggHatch() {
    val frames = listOf(
        R.drawable.Egg
        R.drawable.Egg1
        R.drawable.Egg2
        R.drawable.Egg3
        R.drawable.Egg4
        R.drawable.Egg5
        R.drawable.Egg6
        R.drawable.Egg7
        R.drawable.Egg8
    )
    var frameIndex by remember { mutableStateOf(0) }
    var canClick by remember { mutableStateOf(true) }

    //Jajeczko sie wykluwa
    LaunchedEffect(isAnimating) {
        if(isAnimating){
            for(i in frames.indices) {
                frameIndex = i
                delay(300) //3sec chyba
            }
        }
    }

    Image(
        painter = painterResource(frames[frameIndex]),
        contentDescription = "Tamagotchi Egg",
        modifier = modifier.clickable {
            if (!isAnimating) {
                isAnimating = true
            },
            filterQuality = FilterQuality.None
        }
    )

}
