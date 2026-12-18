package com.clone.facetime.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.clone.facetime.ui.components.GlassActionPill
import com.clone.facetime.ui.components.GlassCircleButton
import com.clone.facetime.ui.components.WebRtcVideoSurface
import com.clone.facetime.ui.theme.FaceTimeColors
import org.webrtc.EglBase
import org.webrtc.VideoTrack

@Composable
fun LinkJoinScreen(
    rawLink: String,
    defaultName: String,
    localTrack: VideoTrack?,
    eglBase: EglBase,
    onPreparePreview: () -> Unit,
    onBack: () -> Unit,
    onJoinRoom: (roomCode: String, displayName: String) -> Unit
) {
    val context = LocalContext.current
    val isAppleLink = rawLink.contains("facetime.apple.com", ignoreCase = true)
    val parsedRoom = remember(rawLink) {
        runCatching { rawLink.toUri().getQueryParameter("room") }.getOrNull()
            ?: rawLink.substringAfterLast("/").take(10).ifBlank { "ROOM26" }
    }
    var name by remember { mutableStateOf(defaultName) }

    LaunchedEffect(isAppleLink) {
        if (!isAppleLink) onPreparePreview()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FaceTimeColors.TrueBlack)
    ) {
        if (!isAppleLink && localTrack != null) {
            WebRtcVideoSurface(
                videoTrack = localTrack,
                eglBase = eglBase,
                mirror = true,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 22.dp, vertical = 48.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCircleButton(
                    icon = Icons.Rounded.ArrowBackIosNew,
                    contentDescription = "Back",
                    size = 42.dp,
                    iconSize = 18.dp,
                    onClick = onBack
                )
                Column {
                    Text(
                        text = if (isAppleLink) "Apple FaceTime Link" else "Join Call Link",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = rawLink,
                        style = MaterialTheme.typography.labelSmall,
                        color = FaceTimeColors.LabelSecondary
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xCC1C1C1E))
                    .padding(20.dp)
            ) {
                if (isAppleLink) {
                    Text(
                        text = "Official Apple-hosted FaceTime calls run in Chrome/Edge on Android rather than native third-party apps. Tap below to open this link in your browser.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FaceTimeColors.LabelSecondary
                    )
                    Spacer(Modifier.height(16.dp))
                    GlassActionPill(
                        text = "Open in Chrome",
                        icon = Icons.Rounded.OpenInBrowser,
                        backgroundColor = FaceTimeColors.Emerald,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, rawLink.toUri())
                            runCatching { context.startActivity(intent) }
                        }
                    )
                } else {
                    Text(
                        text = "Waiting Room · $parsedRoom",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Your Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FaceTimeColors.Emerald,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(14.dp))
                    GlassActionPill(
                        text = "Join",
                        icon = Icons.Rounded.Videocam,
                        backgroundColor = FaceTimeColors.Emerald,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onJoinRoom(parsedRoom, name.ifBlank { "Guest" }) }
                    )
                }
            }
        }
    }
}
