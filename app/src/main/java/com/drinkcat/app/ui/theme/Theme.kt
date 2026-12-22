package com.drinkcat.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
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

data class GlassPalette(
    val gradientTop: Color,
    val gradientMid: Color,
    val gradientBottom: Color,
    val blobA: Color,
    val blobB: Color,
    val blobC: Color,
    val glassFill: Color,
    val glassFillStrong: Color,
    val glassBorder: Color,
    val glassHighlight: Color,
    val text: Color,
    val textMuted: Color,
    val accent: Color,
    val accentDeep: Color,
    val success: Color,
    val track: Color,
    val chip: Color,
)

val LocalGlass = staticCompositionLocalOf {
    GlassPalette(
        gradientTop = Color(0xFFBFEFFF),
        gradientMid = Color(0xFFE8F7FC),
        gradientBottom = Color(0xFFFFF6EC),
        blobA = Color(0xAA7ED7F0),
        blobB = Color(0x88FFE0B8),
        blobC = Color(0x779AD7C8),
        glassFill = Color(0xB8FFFFFF),
        glassFillStrong = Color(0xD9FFFFFF),
        glassBorder = Color(0xCCFFFFFF),
        glassHighlight = Color(0x66FFFFFF),
        text = Color(0xFF16303C),
        textMuted = Color(0xFF5B7684),
        accent = Color(0xFF1F9FBF),
        accentDeep = Color(0xFF14748C),
        success = Color(0xFF1F9A74),
        track = Color(0x66FFFFFF),
        chip = Color(0xCCE7F7FC),
    )
}

private val DarkGlass = GlassPalette(
    gradientTop = Color(0xFF0E2430),
    gradientMid = Color(0xFF163445),
    gradientBottom = Color(0xFF1C2A28),
    blobA = Color(0x8830A8C8),
    blobB = Color(0x66E0A86A),
    blobC = Color(0x553D8F86),
    glassFill = Color(0x66203340),
    glassFillStrong = Color(0x99203340),
    glassBorder = Color(0x55FFFFFF),
    glassHighlight = Color(0x33FFFFFF),
    text = Color(0xFFF3FBFD),
    textMuted = Color(0xFFB7CDD6),
    accent = Color(0xFF6ED4EE),
    accentDeep = Color(0xFFB7F0FF),
    success = Color(0xFF7EE0BE),
    track = Color(0x33FFFFFF),
    chip = Color(0x553A5C6A),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF1F9FBF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7F3FB),
    onPrimaryContainer = Color(0xFF14748C),
    secondary = Color(0xFF3EAE9A),
    onSecondary = Color.White,
    background = Color(0xFFE8F7FC),
    onBackground = Color(0xFF16303C),
    surface = Color(0xCCFFFFFF),
    onSurface = Color(0xFF16303C),
    surfaceVariant = Color(0x99FFFFFF),
    onSurfaceVariant = Color(0xFF5B7684),
    outline = Color(0x66FFFFFF),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF6ED4EE),
    onPrimary = Color(0xFF08323C),
    primaryContainer = Color(0xFF1C4656),
    onPrimaryContainer = Color(0xFFD7F6FF),
    secondary = Color(0xFF7ED0C2),
    onSecondary = Color(0xFF08332C),
    background = Color(0xFF0E2430),
    onBackground = Color(0xFFF3FBFD),
    surface = Color(0x66203340),
    onSurface = Color(0xFFF3FBFD),
    surfaceVariant = Color(0x553A5C6A),
    onSurfaceVariant = Color(0xFFB7CDD6),
    outline = Color(0x55FFFFFF),
)

private fun drinkTypography(text: Color, muted: Color) = Typography(
    displaySmall = TextStyle(fontFamily = NotoSansSC, fontWeight = FontWeight.Bold, fontSize = 34.sp, color = text),
    headlineMedium = TextStyle(fontFamily = NotoSansSC, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = text),
    headlineSmall = TextStyle(fontFamily = NotoSansSC, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = text),
    titleLarge = TextStyle(fontFamily = NotoSansSC, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = text),
    titleMedium = TextStyle(fontFamily = NotoSansSC, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = text),
    bodyLarge = TextStyle(fontFamily = NotoSansSC, fontWeight = FontWeight.Normal, fontSize = 16.sp, color = text),
    bodyMedium = TextStyle(fontFamily = NotoSansSC, fontWeight = FontWeight.Normal, fontSize = 14.sp, color = text),
    bodySmall = TextStyle(fontFamily = NotoSansSC, fontWeight = FontWeight.Normal, fontSize = 12.sp, color = muted),
    labelLarge = TextStyle(fontFamily = NotoSansSC, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = text),
    labelMedium = TextStyle(fontFamily = NotoSansSC, fontWeight = FontWeight.Medium, fontSize = 12.sp, color = text),
)

@Composable
fun DrinkCatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val glass = if (darkTheme) DarkGlass else LocalGlass.current
    CompositionLocalProvider(LocalGlass provides glass) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = drinkTypography(glass.text, glass.textMuted),
            content = content,
        )
    }
}
