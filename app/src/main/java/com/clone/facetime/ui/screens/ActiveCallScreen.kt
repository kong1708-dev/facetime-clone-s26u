package com.clone.facetime.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PresentToAll
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clone.facetime.model.ActiveCallState
import com.clone.facetime.model.AudioRoute
import com.clone.facetime.model.CallType
import com.clone.facetime.ui.components.GlassActionPill
import com.clone.facetime.ui.components.GlassCircleButton
import com.clone.facetime.ui.components.LiveCaptionsBar
import com.clone.facetime.ui.components.LocalVideoPip
import com.clone.facetime.ui.components.ReactionPickerBar
import com.clone.facetime.ui.components.ReactionsOverlay
import com.clone.facetime.ui.components.WebRtcVideoSurface
import com.clone.facetime.ui.theme.FaceTimeColors
import com.clone.facetime.ui.theme.liquidGlass
import kotlinx.coroutines.delay
import org.webrtc.EglBase
import org.webrtc.VideoTrack

@Composable
fun ActiveCallScreen(
    state: ActiveCallState,
    localTrack: VideoTrack?,
    remoteTrack: VideoTrack?,
    eglBase: EglBase,
    isInPipMode: Boolean,
    availableAudioRoutes: List<AudioRoute>,
    targetLanguage: String,
    sensitiveContentEnabled: Boolean,
    onToggleMute: () -> Unit,
    onToggleCamera: () -> Unit,
    onFlipCamera: () -> Unit,
    onSelectAudioRoute: (AudioRoute) -> Unit,
    onTogglePortraitBlur: () -> Unit,
    onToggleCenterStage: () -> Unit,
    onToggleScreenShare: () -> Unit,
    onToggleSharePlay: () -> Unit,
    onToggleLiveTranslation: () -> Unit,
    onSendReaction: (String) -> Unit,
    onTriggerSensitiveWarning: () -> Unit,
    onResumeSensitiveWarning: () -> Unit,
    onEndCall: () -> Unit
) {
    var controlsVisible by remember { mutableStateOf(true) }
    var lastTapMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showAudioMenu by remember { mutableStateOf(false) }
    var showReactionBar by remember { mutableStateOf(false) }

    // iOS 26 auto-receding Liquid Glass call controls
    LaunchedEffect(controlsVisible, lastTapMs, showMoreMenu, showAudioMenu, showReactionBar) {
        if (controlsVisible && !showMoreMenu && !showAudioMenu && !showReactionBar && !isInPipMode) {
            delay(5000)
            controlsVisible = false
        }
    }

    val peer = state.peer
    val blurModifier = if (state.isSensitiveContentFrozen) Modifier.blur(40.dp)
    else if (state.isPortraitBlurOn && state.isDemoMode) Modifier.blur(6.dp)
    else Modifier

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FaceTimeColors.TrueBlack)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                controlsVisible = !controlsVisible
                lastTapMs = System.currentTimeMillis()
            }
    ) {
        // 1. Primary Remote / Full-Bleed Canvas
        when {
            remoteTrack != null -> {
                WebRtcVideoSurface(
                    videoTrack = remoteTrack,
                    eglBase = eglBase,
                    mirror = false,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurModifier)
                )
            }
            // In Demo Loopback Mode, mirror live S26 Ultra camera feed as the main video canvas
            state.isDemoMode && state.callType == CallType.VIDEO && state.isCameraOn && localTrack != null -> {
                WebRtcVideoSurface(
                    videoTrack = localTrack,
                    eglBase = eglBase,
                    mirror = state.isFrontCamera,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurModifier)
                )
            }
            else -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    peer?.gradientStart ?: Color(0xFF1F2937),
                                    peer?.gradientEnd ?: Color(0xFF09090B),
                                    Color.Black
                                )
                            )
                        )
                        .then(blurModifier)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(132.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                                .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                        ) {
                            Text(
                                text = peer?.initials ?: "FT",
                                fontSize = 46.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = peer?.name ?: "FaceTime",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Subtle edge readability scrims
        if (!isInPipMode) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .align(Alignment.TopCenter)
                    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.56f), Color.Transparent)))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.68f))))
            )
        }

        // 2. Floating 3D-feel Emoji Reactions Layer
        ReactionsOverlay(reactions = state.reactions)

        // 3. Self-view Draggable PiP Tile (only outside Android system PiP)
        if (!isInPipMode && state.callType == CallType.VIDEO) {
            LocalVideoPip(
                videoTrack = localTrack,
                eglBase = eglBase,
                isCameraOn = state.isCameraOn,
                isFrontCamera = state.isFrontCamera,
                onDoubleTapFlip = onFlipCamera
            )
        }

        // 4. Live Translation Subtitle Strip
        if (!isInPipMode) {
            LiveCaptionsBar(
                visible = state.isLiveTranslationOn,
                captions = state.captions,
                targetLanguage = targetLanguage,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = if (controlsVisible) 186.dp else 44.dp)
            )
        }

        // 5. Top Floating Liquid Glass Caller Header
        AnimatedVisibility(
            visible = controlsVisible && !isInPipMode,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .liquidGlass(RoundedCornerShape(28.dp), tint = Color(0x661C1C1E))
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(
                                peer?.gradientStart ?: FaceTimeColors.Emerald,
                                peer?.gradientEnd ?: Color(0xFF047857)
                            )))
                    ) {
                        Text(
                            text = peer?.initials ?: "FT",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = peer?.name ?: "FaceTime",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        val timer = formatElapsed(state.elapsedSeconds)
                        val sub = if (state.elapsedSeconds > 0) "$timer · ${state.statusText}" else state.statusText
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }

                // Quick top-right effects buttons (Portrait & Center Stage)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassCircleButton(
                        icon = Icons.Rounded.BlurOn,
                        contentDescription = "Portrait Mode",
                        size = 42.dp,
                        iconSize = 20.dp,
                        isActiveWhite = state.isPortraitBlurOn,
                        onClick = onTogglePortraitBlur
                    )
                    GlassCircleButton(
                        icon = Icons.Rounded.CenterFocusStrong,
                        contentDescription = "Center Stage",
                        size = 42.dp,
                        iconSize = 20.dp,
                        isActiveWhite = state.isCenterStageOn,
                        onClick = onToggleCenterStage
                    )
                }
            }
        }

        // 6. Active SharePlay Banner Chip
        if (state.isSharePlayActive && !isInPipMode) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 80.dp)
                    .liquidGlass(RoundedCornerShape(18.dp), tint = Color(0x77141416))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Rounded.Cast, null, tint = FaceTimeColors.EmeraldBright, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = state.sharePlayTitle ?: "SharePlay Active",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }
        }

        // 7. Bottom Floating Liquid Glass Control Dock (auto-receding)
        AnimatedVisibility(
            visible = controlsVisible && !isInPipMode,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp, start = 14.dp, end = 14.dp)
            ) {
                AnimatedVisibility(visible = showReactionBar) {
                    ReactionPickerBar(
                        onPick = { emoji ->
                            onSendReaction(emoji)
                            showReactionBar = false
                        },
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                // Liquid Glass main capsule dock matching iOS 26 call controls
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(RoundedCornerShape(42.dp), tint = Color(0x5518181B))
                        .padding(horizontal = 10.dp, vertical = 12.dp)
                ) {
                    // Audio Route picker
                    Box {
                        GlassCircleButton(
                            icon = Icons.Rounded.VolumeUp,
                            contentDescription = "Audio route",
                            size = 50.dp,
                            iconSize = 23.dp,
                            isActiveWhite = state.audioRoute == AudioRoute.SPEAKER,
                            onClick = { showAudioMenu = true }
                        )
                        DropdownMenu(
                            expanded = showAudioMenu,
                            onDismissRequest = { showAudioMenu = false },
                            containerColor = Color(0xEE1C1C1E)
                        ) {
                            availableAudioRoutes.forEach { route ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            route.label,
                                            color = if (route == state.audioRoute) FaceTimeColors.EmeraldBright else Color.White
                                        )
                                    },
                                    onClick = {
                                        onSelectAudioRoute(route)
                                        showAudioMenu = false
                                    }
                                )
                            }
                        }
                    }

                    // Mic Mute
                    GlassCircleButton(
                        icon = if (state.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        contentDescription = "Mute",
                        size = 50.dp,
                        iconSize = 23.dp,
                        isActiveWhite = state.isMuted,
                        onClick = onToggleMute
                    )

                    // Camera On/Off
                    GlassCircleButton(
                        icon = if (state.isCameraOn) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                        contentDescription = "Camera",
                        size = 50.dp,
                        iconSize = 23.dp,
                        isActiveWhite = !state.isCameraOn,
                        onClick = onToggleCamera
                    )

                    // Flip front / 200MP rear camera
                    GlassCircleButton(
                        icon = Icons.Rounded.Cameraswitch,
                        contentDescription = "Flip camera",
                        size = 50.dp,
                        iconSize = 23.dp,
                        onClick = onFlipCamera
                    )

                    // iOS 26 More (...) Menu: Reactions, Screen Share, SharePlay, Live Translation, Safety
                    Box {
                        GlassCircleButton(
                            icon = Icons.Rounded.MoreHoriz,
                            contentDescription = "More options",
                            size = 50.dp,
                            iconSize = 24.dp,
                            onClick = { showMoreMenu = true }
                        )
                        DropdownMenu(
                            expanded = showMoreMenu,
                            onDismissRequest = { showMoreMenu = false },
                            containerColor = Color(0xF01C1C1E)
                        ) {
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Rounded.AutoAwesome, null, tint = FaceTimeColors.WarningAmber) },
                                text = { Text("Reactions", color = Color.White) },
                                onClick = {
                                    showMoreMenu = false
                                    showReactionBar = !showReactionBar
                                }
                            )
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.PresentToAll,
                                        null,
                                        tint = if (state.isScreenSharing) FaceTimeColors.EmeraldBright else Color.White
                                    )
                                },
                                text = {
                                    Text(
                                        if (state.isScreenSharing) "Stop Screen Share" else "Share Screen",
                                        color = Color.White
                                    )
                                },
                                onClick = {
                                    showMoreMenu = false
                                    onToggleScreenShare()
                                }
                            )
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.Cast,
                                        null,
                                        tint = if (state.isSharePlayActive) FaceTimeColors.EmeraldBright else Color.White
                                    )
                                },
                                text = {
                                    Text(
                                        if (state.isSharePlayActive) "End SharePlay" else "SharePlay Co-Watch",
                                        color = Color.White
                                    )
                                },
                                onClick = {
                                    showMoreMenu = false
                                    onToggleSharePlay()
                                }
                            )
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.Translate,
                                        null,
                                        tint = if (state.isLiveTranslationOn) FaceTimeColors.EmeraldBright else Color.White
                                    )
                                },
                                text = {
                                    Text(
                                        if (state.isLiveTranslationOn) "Hide Live Translation" else "Live Translation",
                                        color = Color.White
                                    )
                                },
                                onClick = {
                                    showMoreMenu = false
                                    onToggleLiveTranslation()
                                }
                            )
                            if (sensitiveContentEnabled) {
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Rounded.Shield, null, tint = FaceTimeColors.CallBlue) },
                                    text = { Text("Test Safety Freeze", color = Color.White) },
                                    onClick = {
                                        showMoreMenu = false
                                        onTriggerSensitiveWarning()
                                    }
                                )
                            }
                        }
                    }

                    // Iconic Red End Call Button
                    GlassCircleButton(
                        icon = Icons.Rounded.CallEnd,
                        contentDescription = "End Call",
                        size = 54.dp,
                        iconSize = 25.dp,
                        tint = FaceTimeColors.EndCallRed,
                        onClick = onEndCall
                    )
                }
            }
        }

        // 8. iOS 26 Sensitive Content Warning Freeze Overlay
        if (state.isSensitiveContentFrozen) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f))
                    .padding(28.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .liquidGlass(RoundedCornerShape(28.dp), tint = Color(0xCC1C1C1E))
                        .padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = FaceTimeColors.WarningAmber,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Sensitive Content Warning",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Video is paused for your safety. Resume only if you're comfortable.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FaceTimeColors.LabelSecondary
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GlassActionPill(
                            text = "End Call",
                            icon = Icons.Rounded.CallEnd,
                            backgroundColor = FaceTimeColors.EndCallRed,
                            onClick = onEndCall
                        )
                        GlassActionPill(
                            text = "Resume",
                            icon = Icons.Rounded.Videocam,
                            backgroundColor = FaceTimeColors.ElevatedDark,
                            onClick = onResumeSensitiveWarning
                        )
                    }
                }
            }
        }
    }
}

private fun formatElapsed(seconds: Long): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hrs > 0) "%d:%02d:%02d".format(hrs, mins, secs)
    else "%02d:%02d".format(mins, secs)
}
