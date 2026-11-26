package com.homet.trainer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// 앱 기본 팔레트 (어두운 배경 + 민트 포인트: 큰 글씨가 잘 보이도록 대비를 높였다)
val Mint = Color(0xFF2ED3A6)
val MintDark = Color(0xFF0E3A30)
val AppBg = Color(0xFF0B1013)
val Surface1 = Color(0xFF141D22)
val Surface2 = Color(0xFF1D2A31)
val TextPrimary = Color(0xFFF3F8F7)
val TextMuted = Color(0xFF94A6A9)
val OutlineSoft = Color(0xFF2B3B42)
val WarnAmber = Color(0xFFFFC46B)

private val HomeTrainerColors = darkColorScheme(
    primary = Mint,
    onPrimary = Color(0xFF00251C),
    primaryContainer = MintDark,
    onPrimaryContainer = Mint,
    secondary = Color(0xFF8B7BFF),
    onSecondary = Color.White,
    tertiary = WarnAmber,
    onTertiary = Color(0xFF2B1A00),
    background = AppBg,
    onBackground = TextPrimary,
    surface = Surface1,
    onSurface = TextPrimary,
    surfaceVariant = Surface2,
    onSurfaceVariant = TextMuted,
    outline = OutlineSoft,
    error = Color(0xFFFF6B6B)
)

private val HomeTrainerTypography = Typography(
    displayLarge = TextStyle(fontSize = 76.sp, lineHeight = 80.sp, fontWeight = FontWeight.Black, letterSpacing = (-1.5).sp),
    displayMedium = TextStyle(fontSize = 54.sp, lineHeight = 58.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp),
    displaySmall = TextStyle(fontSize = 40.sp, lineHeight = 44.sp, fontWeight = FontWeight.Bold),
    headlineLarge = TextStyle(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontSize = 25.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 21.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 17.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun HomeTrainerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HomeTrainerColors,
        typography = HomeTrainerTypography,
        content = content
    )
}

/** 캐릭터 accent(0xAARRGGBB)를 Compose Color로. */
fun accentColor(argb: Long): Color = Color(argb.toInt())
