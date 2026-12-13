package com.aistudio.condorai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape

val CondorOrange = Color(0xFFFF6B35)
val CondorGreen = Color(0xFF00FF88)
val CondorPink = Color(0xFFFF0080)
val CondorDark = Color(0xFF0A0A0A)
val CondorHeaderBg = Color(0xFF050505)
val CondorCard = Color(0xFF111111)
val CondorBorder = Color(0xFF222222)
val CondorTextMuted = Color(0xFF9CA3AF)
val CondorDanger = Color(0xFFEF4444)

private val CondorColorScheme = darkColorScheme(
    primary = CondorOrange,
    onPrimary = Color.Black,
    secondary = CondorGreen,
    onSecondary = Color.Black,
    tertiary = CondorPink,
    onTertiary = Color.White,
    background = CondorDark,
    onBackground = Color.White,
    surface = CondorCard,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF181818),
    onSurfaceVariant = CondorTextMuted,
    outline = CondorBorder,
    error = CondorDanger,
    onError = Color.White
)

private val CondorTypography = Typography(
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        letterSpacing = (-0.5).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        letterSpacing = 0.8.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

private val CondorShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun CondorAITheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CondorColorScheme,
        typography = CondorTypography,
        shapes = CondorShapes,
        content = content
    )
}
