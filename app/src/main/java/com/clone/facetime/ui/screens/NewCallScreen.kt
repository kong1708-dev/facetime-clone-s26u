package com.clone.facetime.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.clone.facetime.model.CallType
import com.clone.facetime.model.ContactPoster
import com.clone.facetime.ui.components.GlassActionPill
import com.clone.facetime.ui.components.GlassCircleButton
import com.clone.facetime.ui.theme.FaceTimeColors
import com.clone.facetime.ui.theme.iosSpringClickable

@Composable
fun NewCallScreen(
    contacts: List<ContactPoster>,
    onBack: () -> Unit,
    onStartCall: (ContactPoster, CallType) -> Unit
) {
    var input by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<ContactPoster?>(null) }

    val matches = remember(input, contacts) {
        val q = input.trim().lowercase()
        contacts.filter {
            !it.isUnknown && (q.isEmpty() || it.name.lowercase().contains(q) || it.handle.lowercase().contains(q))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FaceTimeColors.TrueBlack)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Text(
                text = "New FaceTime",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            GlassCircleButton(
                icon = Icons.Rounded.Close,
                contentDescription = "Close",
                size = 40.dp,
                iconSize = 20.dp,
                onClick = onBack
            )
        }

        OutlinedTextField(
            value = input,
            onValueChange = {
                input = it
                selected = null
            },
            prefix = { Text("To: ", color = FaceTimeColors.LabelSecondary) },
            placeholder = { Text("Enter name, email, or number", color = FaceTimeColors.LabelTertiary) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = FaceTimeColors.CardDark,
                unfocusedContainerColor = FaceTimeColors.CardDark,
                focusedBorderColor = FaceTimeColors.Emerald,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))

        Text(
            text = "Suggested Contacts",
            style = MaterialTheme.typography.labelLarge,
            color = FaceTimeColors.LabelSecondary,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(matches, key = { it.id }) { contact ->
                val isSelected = selected?.id == contact.id
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .iosSpringClickable(scalePressed = 0.98f) {
                            selected = contact
                            input = contact.name
                        }
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (isSelected) FaceTimeColors.Emerald.copy(alpha = 0.22f)
                            else FaceTimeColors.CardDark
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(contact.gradientStart, contact.gradientEnd)))
                    ) {
                        Text(
                            text = contact.initials,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(contact.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text(contact.handle, style = MaterialTheme.typography.labelMedium, color = FaceTimeColors.LabelSecondary)
                    }
                    GlassCircleButton(
                        icon = Icons.Rounded.Call,
                        contentDescription = "Audio call",
                        size = 38.dp,
                        iconSize = 18.dp,
                        onClick = { onStartCall(contact, CallType.AUDIO) }
                    )
                    Spacer(Modifier.width(8.dp))
                    GlassCircleButton(
                        icon = Icons.Rounded.Videocam,
                        contentDescription = "Video call",
                        size = 38.dp,
                        iconSize = 18.dp,
                        tint = FaceTimeColors.Emerald,
                        onClick = { onStartCall(contact, CallType.VIDEO) }
                    )
                }
            }
        }

        val targetContact = selected ?: matches.firstOrNull()
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            GlassActionPill(
                text = "Audio",
                icon = Icons.Rounded.Call,
                useGlass = true,
                modifier = Modifier.weight(1f),
                onClick = { if (targetContact != null) onStartCall(targetContact, CallType.AUDIO) }
            )
            GlassActionPill(
                text = "FaceTime",
                icon = Icons.Rounded.Videocam,
                backgroundColor = FaceTimeColors.Emerald,
                modifier = Modifier.weight(1.4f),
                onClick = { if (targetContact != null) onStartCall(targetContact, CallType.VIDEO) }
            )
        }
    }
}
