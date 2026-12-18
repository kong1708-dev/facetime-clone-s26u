package com.clone.facetime.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clone.facetime.model.SampleData
import com.clone.facetime.ui.theme.FaceTimeColors
import com.clone.facetime.ui.theme.iosSpringClickable
import com.clone.facetime.ui.theme.liquidGlass

@Composable
fun GlassCircleButton(
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 58.dp,
    iconSize: Dp = 25.dp,
    isActiveWhite: Boolean = false,
    tint: Color = FaceTimeColors.GlassFill,
    iconTint: Color = if (isActiveWhite) Color.Black else Color.White,
    label: String? = null,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .iosSpringClickable(onClick = onClick)
                .then(
                    if (isActiveWhite) {
                        Modifier.background(FaceTimeColors.GlassFillActive, CircleShape)
                    } else {
                        Modifier.liquidGlass(CircleShape, tint = tint)
                    }
                )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
        }
        if (label != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.88f)
            )
        }
    }
}

@Composable
fun GlassActionPill(
    text: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    backgroundColor: Color = FaceTimeColors.Emerald,
    contentColor: Color = Color.White,
    useGlass: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(54.dp)
            .iosSpringClickable(onClick = onClick)
            .then(
                if (useGlass) {
                    Modifier.liquidGlass(RoundedCornerShape(27.dp))
                } else {
                    Modifier.background(backgroundColor, RoundedCornerShape(27.dp))
                }
            )
            .padding(horizontal = 24.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(21.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = contentColor
        )
    }
}

@Composable
fun ReactionPickerBar(
    onPick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .liquidGlass(RoundedCornerShape(30.dp), tint = Color(0x881C1C1E))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        SampleData.quickReactions.forEach { emoji ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .iosSpringClickable(scalePressed = 0.82f) { onPick(emoji) }
            ) {
                Text(text = emoji, fontSize = 23.sp)
            }
        }
    }
}
