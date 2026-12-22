package com.drinkcat.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.drinkcat.app.R

val Aqua = Color(0xFF2AA8C8)
val AquaDeep = Color(0xFF1B7F9A)
val AquaSoft = Color(0xFFD7F3FB)
val SkyMist = Color(0xFFF4FBFE)
val Cream = Color(0xFFFFFBF6)
val CardWhite = Color(0xFFFFFFFF)
val Ink = Color(0xFF1C3340)
val InkMuted = Color(0xFF5E7A88)
val Peach = Color(0xFFFFD9A8)
val Coral = Color(0xFFE98996)
val Success = Color(0xFF2F9E7A)
val Track = Color(0xFFE3F1F6)

val NotoSansSC = FontFamily(
    Font(R.font.noto_sans_sc_regular, FontWeight.Normal),
    Font(R.font.noto_sans_sc_regular, FontWeight.Medium),
    Font(R.font.noto_sans_sc_bold, FontWeight.Bold),
    Font(R.font.noto_sans_sc_bold, FontWeight.SemiBold),
)

private val LightColors = lightColorScheme(
    primary = Aqua,
    onPrimary = Color.White,
    primaryContainer = AquaSoft,
    onPrimaryContainer = AquaDeep,
    secondary = Color(0xFF5BB8A8),
    onSecondary = Color.White,
    background = SkyMist,
    onBackground = Ink,
    surface = CardWhite,
    onSurface = Ink,
    surfaceVariant = Color(0xFFEEF7FB),
    onSurfaceVariant = InkMuted,
    outline = Color(0xFFC9DEE7),
)

private val DrinkTypography = Typography(
    displaySmall = TextStyle(fontFamily = NotoSansSC, fontWeight = FontWeight.Bold, fontSize = 32.sp, color = Ink),
    headlineMedium = TextStyle(fontFamily = NotoSansSC, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Ink),
    headlineSmall = TextStyle(fontFamily = NotoSansSC, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Ink),
    titleLarge = TextStyle(fontFamily = NotoSansSC, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Ink),
    titleMedium = TextStyle(fontFamily = NotoSansSC, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Ink),
    bodyLarge = TextStyle(fontFamily = NotoSansSC, fontWeight = FontWeight.Normal, fontSize = 16.sp, color = Ink),
    bodyMedium = TextStyle(fontFamily = NotoSansSC, fontWeight = FontWeight.Normal, fontSize = 14.sp, color = Ink),
    bodySmall = TextStyle(fontFamily = NotoSansSC, fontWeight = FontWeight.Normal, fontSize = 12.sp, color = InkMuted),
    labelLarge = TextStyle(fontFamily = NotoSansSC, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = NotoSansSC, fontWeight = FontWeight.Medium, fontSize = 12.sp),
)

@Composable
fun DrinkCatTheme(content: @Composable () -> Unit) {
    // 始终使用浅色清新主题，贴近桌面版 DrinkCat 气质
    @Suppress("UNUSED_VARIABLE")
    val unusedDark = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = LightColors,
        typography = DrinkTypography,
        content = content,
    )
}
