package com.clone.facetime.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.clone.facetime.model.CaptionLine
import com.clone.facetime.ui.theme.FaceTimeColors
import com.clone.facetime.ui.theme.liquidGlass

@Composable
fun LiveCaptionsBar(
    visible: Boolean,
    captions: List<CaptionLine>,
    targetLanguage: String,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .liquidGlass(RoundedCornerShape(22.dp), tint = Color(0x88141416))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "LIVE TRANSLATION · $targetLanguage".uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = FaceTimeColors.EmeraldBright
            )
            Spacer(Modifier.height(4.dp))
            val latest = captions.lastOrNull()
            if (latest == null) {
                Text(
                    text = "Listening for speech…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.72f)
                )
            } else {
                Text(
                    text = "${latest.speaker}: ${latest.translatedText}",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = Color.White
                )
            }
        }
    }
}
