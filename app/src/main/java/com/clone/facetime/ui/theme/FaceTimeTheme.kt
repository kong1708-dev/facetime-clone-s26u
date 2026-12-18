package com.clone.facetime.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object FaceTimeColors {
    val TrueBlack = Color(0xFF000000)
    val SurfaceDark = Color(0xFF141416)
    val CardDark = Color(0xFF1C1C1E)
    val ElevatedDark = Color(0xFF2C2C2E)

    val Emerald = Color(0xFF34C759)
    val EmeraldBright = Color(0xFF30D158)
    val EndCallRed = Color(0xFFFF3B30)
    val CallBlue = Color(0xFF0A84FF)
    val WarningAmber = Color(0xFFFFD60A)

    val LabelPrimary = Color(0xFFFFFFFF)
    val LabelSecondary = Color(0xB8EBEBF5)
    val LabelTertiary = Color(0x66EBEBF5)

    // iOS 26 Liquid Glass tokens
    val GlassFill = Color(0x3828282C)
    val GlassFillLight = Color(0x3DFFFFFF)
    val GlassFillActive = Color(0xF0FFFFFF)
    val GlassBorderTop = Color(0x66FFFFFF)
    val GlassBorderBottom = Color(0x18FFFFFF)
}

private val FaceTimeColorScheme = darkColorScheme(
    primary = FaceTimeColors.Emerald,
    onPrimary = Color.White,
    secondary = FaceTimeColors.CallBlue,
    onSecondary = Color.White,
    error = FaceTimeColors.EndCallRed,
    background = FaceTimeColors.TrueBlack,
    onBackground = FaceTimeColors.LabelPrimary,
    surface = FaceTimeColors.SurfaceDark,
    onSurface = FaceTimeColors.LabelPrimary,
    surfaceVariant = FaceTimeColors.CardDark,
    onSurfaceVariant = FaceTimeColors.LabelSecondary
)

private val FaceTimeTypography = Typography(
    displaySmall = TextStyle(
        fontSize = 34.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.8).sp
    ),
    headlineMedium = TextStyle(
        fontSize = 26.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.3).sp
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.Normal
    ),
    labelLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.1).sp
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 15.sp,
        fontWeight = FontWeight.Medium
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 13.sp,
        fontWeight = FontWeight.Medium
    )
)

@Composable
fun FaceTimeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FaceTimeColorScheme,
        typography = FaceTimeTypography,
        content = content
    )
}
