package com.clone.facetime.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Replicates iOS 26 Liquid Glass material:
 * translucent base layer + subtle vertical refraction sheen + specular dual-tone rim border.
 */
fun Modifier.liquidGlass(
    shape: Shape,
    tint: Color = FaceTimeColors.GlassFill,
    borderWidth: Dp = 0.85.dp,
    elevation: Dp = 10.dp
): Modifier = this
    .shadow(elevation = elevation, shape = shape, ambientColor = Color.Black, spotColor = Color(0x66000000))
    .clip(shape)
    .background(
        brush = Brush.verticalGradient(
            colors = listOf(
                tint.copy(alpha = (tint.alpha + 0.14f).coerceAtMost(0.95f)),
                tint,
                tint.copy(alpha = (tint.alpha + 0.06f).coerceAtMost(0.95f))
            )
        ),
        shape = shape
    )
    .border(
        width = borderWidth,
        brush = Brush.verticalGradient(
            colors = listOf(
                FaceTimeColors.GlassBorderTop,
                Color(0x28FFFFFF),
                FaceTimeColors.GlassBorderBottom
            )
        ),
        shape = shape
    )

/**
 * Spring-press feedback matching iOS tactile button elasticity.
 */
@Composable
fun Modifier.iosSpringClickable(
    enabled: Boolean = true,
    scalePressed: Float = 0.92f,
    onClick: () -> Unit
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) scalePressed else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "iosSpringScale"
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}
