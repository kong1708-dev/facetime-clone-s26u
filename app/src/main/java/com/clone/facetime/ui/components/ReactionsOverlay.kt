package com.clone.facetime.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import com.clone.facetime.model.FloatingReaction
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ReactionsOverlay(
    reactions: List<FloatingReaction>,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
        val heightPx = with(LocalDensity.current) { maxHeight.toPx() }

        reactions.forEach { rx ->
            FloatingEmojiItem(
                reaction = rx,
                widthPx = widthPx,
                heightPx = heightPx
            )
        }
    }
}

@Composable
private fun FloatingEmojiItem(
    reaction: FloatingReaction,
    widthPx: Float,
    heightPx: Float
) {
    val progress = remember(reaction.id) { Animatable(0f) }
    LaunchedEffect(reaction.id) {
        launch {
            progress.animateTo(1f, tween(durationMillis = 2400, easing = FastOutSlowInEasing))
        }
    }

    val p = progress.value
    val startX = reaction.horizontalFraction * widthPx
    val swayX = sin(p * Math.PI * 2.5).toFloat() * 34f
    val posY = heightPx * (0.76f - p * 0.62f)
    val scale = if (p < 0.15f) 0.5f + (p / 0.15f) * 0.7f else 1.2f - (p - 0.15f) * 0.25f
    val alpha = if (p < 0.72f) 1f else ((1f - p) / 0.28f).coerceIn(0f, 1f)

    Text(
        text = reaction.emoji,
        fontSize = 46.sp,
        modifier = Modifier
            .offset { IntOffset((startX + swayX).roundToInt(), posY.roundToInt()) }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
    )
}
