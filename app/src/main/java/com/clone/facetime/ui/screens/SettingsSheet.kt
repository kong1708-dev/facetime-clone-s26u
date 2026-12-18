package com.clone.facetime.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.clone.facetime.model.AppSettings
import com.clone.facetime.model.VideoQualityPreset
import com.clone.facetime.ui.theme.FaceTimeColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settings: AppSettings,
    onDismiss: () -> Unit,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1C1C1E),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "FaceTime Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Text(
                text = "Tuned for Samsung Galaxy S26 Ultra (6.9-inch QHD+ 120Hz OLED · Snapdragon 8 Elite Gen 5)",
                style = MaterialTheme.typography.labelSmall,
                color = FaceTimeColors.LabelSecondary
            )

            OutlinedTextField(
                value = settings.displayName,
                onValueChange = { v -> onUpdate { it.copy(displayName = v) } },
                label = { Text("Caller Display Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = FaceTimeColors.Emerald,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )

            SettingSwitchRow(
                title = "Demo Loopback Mode",
                subtitle = "Test live front/rear camera & FaceTime UI immediately with no signaling server",
                checked = settings.demoLoopbackMode,
                onChange = { v -> onUpdate { it.copy(demoLoopbackMode = v) } }
            )

            OutlinedTextField(
                value = settings.signalingServerUrl,
                onValueChange = { v -> onUpdate { it.copy(signalingServerUrl = v) } },
                label = { Text("WebRTC Signaling Server (ws:// or wss://)") },
                enabled = !settings.demoLoopbackMode,
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = FaceTimeColors.Emerald,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Video Capture Profile",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                VideoQualityPreset.entries.forEach { preset ->
                    FilterChip(
                        selected = settings.videoQuality == preset,
                        onClick = { onUpdate { it.copy(videoQuality = preset) } },
                        label = { Text(preset.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FaceTimeColors.Emerald.copy(alpha = 0.28f),
                            selectedLabelColor = FaceTimeColors.EmeraldBright,
                            labelColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            SettingSwitchRow(
                title = "Silence Unknown Callers",
                subtitle = "Route unrecognized callers straight to the Unknown Callers filter",
                checked = settings.silenceUnknownCallers,
                onChange = { v -> onUpdate { it.copy(silenceUnknownCallers = v) } }
            )

            SettingSwitchRow(
                title = "Sensitive Content Warning",
                subtitle = "Allow pausing & blurring incoming video stream with safety prompt",
                checked = settings.sensitiveContentWarning,
                onChange = { v -> onUpdate { it.copy(sensitiveContentWarning = v) } }
            )

            SettingSwitchRow(
                title = "Voice Isolation Preference",
                subtitle = "Hardware acoustic echo cancellation & noise suppression via WebRTC",
                checked = settings.voiceIsolationUiEnabled,
                onChange = { v -> onUpdate { it.copy(voiceIsolationUiEnabled = v) } }
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(FaceTimeColors.ElevatedDark.copy(alpha = 0.7f))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = FaceTimeColors.LabelSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = FaceTimeColors.Emerald)
        )
    }
}
