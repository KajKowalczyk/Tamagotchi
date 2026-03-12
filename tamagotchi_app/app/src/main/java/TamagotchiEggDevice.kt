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

@Preview
@Composable
fun TamagotchiEggDevice() {
    val tamagotchiShape = TamagotchiShape()

    // CSS: background: linear-gradient(135deg, #e0e0e0 0%, #f5f5f5 50%, #d0d0d0 100%);
    val mainGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFE0E0E0), Color(0xFFF5F5F5), Color(0xFFD0D0D0)),
        start = Offset(Float.POSITIVE_INFINITY, 0f),
        end = Offset(0f, Float.POSITIVE_INFINITY)
    )

    // CSS: inset 0 5px 20px rgba(255,255,255,0.5); (light highlight from bottom)
    val insetHighlight = Brush.verticalGradient(
        colors = listOf(Color.Transparent, Color(255, 255, 255, 128)),
        startY = 500f,
        endY = Float.POSITIVE_INFINITY
    )

    // CSS: inset 0 -5px 20px rgba(0,0,0,0.1); (dark shadow from top)
    val insetShadow = Brush.verticalGradient(
        colors = listOf(Color(0, 0, 0, 26), Color.Transparent),
        startY = 0f,
        endY = 100f
    )

    Box(
        modifier = Modifier
            .size(width = 280.dp, height = 360.dp)
            // CSS: box-shadow: 0 20px 60px rgba(0,0,0,0.3);
            .shadow(elevation = 20.dp, shape = tamagotchiShape, clip = false)
            .clip(tamagotchiShape)
            .background(mainGradient),
        contentAlignment = Alignment.TopCenter
    ) {
        // Inset shadows and highlights are drawn on top of the background
        Box(modifier = Modifier.fillMaxSize().background(insetHighlight))
        Box(modifier = Modifier.fillMaxSize().background(insetShadow))

        // Screen placeholder, respecting the top alignment and CSS padding
        Box(
            modifier = Modifier
                .padding(top = 80.dp) // From CSS
                .size(150.dp, 150.dp)
                .background(Color.DarkGray) // Changed for visibility
        )
    }
}

fun TamagotchiShape() = GenericShape { size, _ ->
    val width = size.width
    val height = size.height

    // Start from top center
    moveTo(width * 0.5f, 0f)

    // Top right curve (narrow top)
    cubicTo(
        width * 0.65f, 0f,              // Control point 1 - gentle start
        width * 0.78f, height * 0.08f,  // Control point 2
        width * 0.85f, height * 0.18f   // End point
    )

    // Upper right side (gradual widening)
    cubicTo(
        width * 0.90f, height * 0.28f,
        width * 0.94f, height * 0.40f,
        width * 0.96f, height * 0.52f   // Widest point
    )

    // Lower right side (starting to narrow)
    cubicTo(
        width * 0.96f, height * 0.64f,
        width * 0.94f, height * 0.76f,
        width * 0.88f, height * 0.84f
    )

    // Bottom right curve
    cubicTo(
        width * 0.82f, height * 0.91f,
        width * 0.70f, height * 0.97f,
        width * 0.55f, height * 0.99f
    )

    // Bottom center (flat-ish bottom)
    lineTo(width * 0.45f, height * 0.99f)

    // Bottom left curve
    cubicTo(
        width * 0.30f, height * 0.97f,
        width * 0.18f, height * 0.91f,
        width * 0.12f, height * 0.84f
    )

    // Lower left side (starting to narrow)
    cubicTo(
        width * 0.06f, height * 0.76f,
        width * 0.04f, height * 0.64f,
        width * 0.04f, height * 0.52f   // Widest point
    )

    // Upper left side (gradual widening)
    cubicTo(
        width * 0.06f, height * 0.40f,
        width * 0.10f, height * 0.28f,
        width * 0.15f, height * 0.18f
    )

    // Top left curve (narrow top)
    cubicTo(
        width * 0.22f, height * 0.08f,
        width * 0.35f, 0f,
        width * 0.5f, 0f
    )

    close()
}
