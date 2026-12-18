package com.clone.facetime.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.launch
import org.webrtc.EglBase
import org.webrtc.RendererCommon
import org.webrtc.SurfaceViewRenderer
import org.webrtc.VideoTrack
import kotlin.math.roundToInt

/**
 * Draggable iOS FaceTime-style self-view PiP card that snaps to any of 4 corners.
 */
@Composable
fun WebRtcVideoSurface(
    videoTrack: VideoTrack?,
    eglBase: EglBase,
    mirror: Boolean,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            SurfaceViewRenderer(context).apply {
                init(eglBase.eglBaseContext, null)
                setScalingType(RendererCommon.ScalingType.SCALE_ASPECT_FILL)
                setEnableHardwareScaler(true)
                setMirror(mirror)
            }
        },
        update = { view ->
            view.setMirror(mirror)
            val prev = view.tag as? VideoTrack
            if (prev !== videoTrack) {
                prev?.removeSink(view)
                videoTrack?.addSink(view)
                view.tag = videoTrack
            }
        },
        onRelease = { view ->
            (view.tag as? VideoTrack)?.removeSink(view)
            view.tag = null
            view.release()
        }
    )
}

@Composable
fun LocalVideoPip(
    videoTrack: VideoTrack?,
    eglBase: EglBase,
    isCameraOn: Boolean,
    isFrontCamera: Boolean,
    onDoubleTapFlip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val pipWidth = 108.dp
    val pipHeight = 166.dp
    val marginPx = with(density) { 16.dp.toPx() }
    val topSafePx = with(density) { 108.dp.toPx() }
    val bottomSafePx = with(density) { 176.dp.toPx() }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val maxX = (with(density) { maxWidth.toPx() - pipWidth.toPx() } - marginPx).coerceAtLeast(marginPx)
        val maxY = (with(density) { maxHeight.toPx() - pipHeight.toPx() } - bottomSafePx).coerceAtLeast(topSafePx)

        val offsetX = remember { Animatable(maxX) }
        val offsetY = remember { Animatable(topSafePx) }

        LaunchedEffect(maxX, maxY) {
            offsetX.snapTo(offsetX.value.coerceIn(marginPx, maxX))
            offsetY.snapTo(offsetY.value.coerceIn(topSafePx, maxY))
        }

        val shape = RoundedCornerShape(22.dp)
        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
                .size(pipWidth, pipHeight)
                .shadow(16.dp, shape)
                .clip(shape)
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF2C2C2E), Color(0xFF141416)))
                )
                .border(1.dp, Color.White.copy(alpha = 0.28f), shape)
                .pointerInput(Unit) {
                    detectTapGestures(onDoubleTap = { onDoubleTapFlip() })
                }
                .pointerInput(maxX, maxY) {
                    detectDragGestures(
                        onDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                offsetX.snapTo((offsetX.value + dragAmount.x).coerceIn(marginPx - 12f, maxX + 12f))
                                offsetY.snapTo((offsetY.value + dragAmount.y).coerceIn(topSafePx - 12f, maxY + 12f))
                            }
                        },
                        onDragEnd = {
                            val targetX = if (offsetX.value < (marginPx + maxX) / 2f) marginPx else maxX
                            val targetY = if (offsetY.value < (topSafePx + maxY) / 2f) topSafePx else maxY
                            val spec = spring<Float>(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                            scope.launch { offsetX.animateTo(targetX, spec) }
                            scope.launch { offsetY.animateTo(targetY, spec) }
                        }
                    )
                }
        ) {
            if (isCameraOn && videoTrack != null) {
                WebRtcVideoSurface(
                    videoTrack = videoTrack,
                    eglBase = eglBase,
                    mirror = isFrontCamera,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VideocamOff,
                        contentDescription = "Camera off",
                        tint = Color.White.copy(alpha = 0.65f),
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
    }
}
