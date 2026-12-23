package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.sin

private data class DustMote(
    val xFrac: Float,
    val yOffset: Float,
    val speed: Float,
    val radius: Float,
    val alpha: Float,
    val swayPhase: Float,
)

/**
 * Volumetric golden-hour dust motes & soft diagonal highland light shaft overlay.
 */
@Composable
fun AmbientDustLayer(
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val motes = remember {
        List(22) { i ->
            val seed = (i * 37 + 13) % 100
            DustMote(
                xFrac = ((i * 29 + 7) % 94 + 3) / 100f,
                yOffset = (i * 0.17f) % 1f,
                speed = 0.25f + (seed % 5) * 0.08f,
                radius = 1.6f + (i % 4) * 1.1f,
                alpha = 0.18f + (i % 5) * 0.09f,
                swayPhase = i * 1.1f,
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "ambient_dust")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "dust_phase",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        // Subtle volumetric diagonal amber light shaft from top-right
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.11f),
                    accentColor.copy(alpha = 0.03f),
                    Color.Transparent,
                ),
                start = Offset(size.width * 0.92f, 0f),
                end = Offset(size.width * 0.15f, size.height * 0.72f),
            )
        )

        motes.forEach { mote ->
            val yProgress = (mote.yOffset - phase * mote.speed + 2f) % 1f
            val sway = sin((phase * 6.283f + mote.swayPhase).toDouble()).toFloat() * 14f
            val x = mote.xFrac * size.width + sway
            val y = yProgress * size.height
            val fade = sin(yProgress * Math.PI).toFloat().coerceIn(0f, 1f)
            drawCircle(
                color = accentColor.copy(alpha = mote.alpha * fade),
                radius = mote.radius,
                center = Offset(x, y),
            )
        }
    }
}
