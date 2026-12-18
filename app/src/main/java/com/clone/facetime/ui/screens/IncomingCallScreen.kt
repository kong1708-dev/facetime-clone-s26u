package com.clone.facetime.ui.screens

import android.content.Intent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.clone.facetime.model.ContactPoster
import com.clone.facetime.ui.components.GlassCircleButton
import com.clone.facetime.ui.theme.FaceTimeColors

@Composable
fun IncomingCallScreen(
    contact: ContactPoster,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    val context = LocalContext.current
    val pulse = rememberInfiniteTransition(label = "ringPulse")
    val ringScale by pulse.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "ringScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        contact.gradientStart,
                        contact.gradientEnd,
                        Color.Black
                    )
                )
            )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 28.dp, vertical = 28.dp)
        ) {
            Spacer(Modifier.height(36.dp))
            Text(
                text = "FaceTime Video…",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = contact.name,
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 40.sp),
                color = Color.White
            )
            Text(
                text = contact.handle,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.72f)
            )

            Spacer(Modifier.weight(1f))

            // Animated Contact Poster avatar halo
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(188.dp)
                        .scale(ringScale)
                        .clip(CircleShape)
                        .background(contact.accentGlow.copy(alpha = 0.16f))
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(144.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(2.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                ) {
                    Text(
                        text = contact.initials,
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // Remind Me / Message secondary row
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 28.dp)
            ) {
                GlassCircleButton(
                    icon = Icons.Rounded.Alarm,
                    contentDescription = "Remind Me",
                    size = 48.dp,
                    iconSize = 22.dp,
                    label = "Remind Me",
                    onClick = onDecline
                )
                GlassCircleButton(
                    icon = Icons.Rounded.ChatBubbleOutline,
                    contentDescription = "Message",
                    size = 48.dp,
                    iconSize = 22.dp,
                    label = "Message",
                    onClick = {
                        val sms = Intent(Intent.ACTION_SENDTO, "smsto:${contact.handle}".toUri()).apply {
                            putExtra("sms_body", "Can't talk right now—call you back soon!")
                        }
                        runCatching { context.startActivity(sms) }
                        onDecline()
                    }
                )
            }

            // Iconic Decline & Accept buttons
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp)
            ) {
                GlassCircleButton(
                    icon = Icons.Rounded.CallEnd,
                    contentDescription = "Decline",
                    size = 76.dp,
                    iconSize = 34.dp,
                    tint = FaceTimeColors.EndCallRed,
                    label = "Decline",
                    onClick = onDecline
                )
                GlassCircleButton(
                    icon = Icons.Rounded.Videocam,
                    contentDescription = "Accept",
                    size = 76.dp,
                    iconSize = 34.dp,
                    tint = FaceTimeColors.Emerald,
                    label = "Accept",
                    onClick = onAccept
                )
            }
        }
    }
}
