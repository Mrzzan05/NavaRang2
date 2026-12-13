package com.mahsan.navarang.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.mahsan.navarang.R

// Sky / background
val SkyTop = Color(0xFF9BE3FF)
val SkyMid = Color(0xFFDDF3FF)
val SkyBottom = Color(0xFFFFE8F3)

// Text
val Ink = Color(0xFF2B2D5B)
val InkSoft = Color(0xFF6B6F9E)

// Chunky button faces (face + darker "edge" for the 3D look)
val Sun = Color(0xFFFFC93C)
val SunEdge = Color(0xFFE09A00)
val Mint = Color(0xFF2FD39A)
val MintEdge = Color(0xFF14996C)
val Coral = Color(0xFFFF6B6B)
val CoralEdge = Color(0xFFD13F4A)
val Grape = Color(0xFF8B5CF6)
val GrapeEdge = Color(0xFF6A3BD3)
val Ocean = Color(0xFF38A8FF)
val OceanEdge = Color(0xFF1B78D0)

val StarGold = Color(0xFFFFB800)

/** Vazirmatn (SIL OFL) is bundled in res/font, so the app looks identical offline on every phone. */
val AppFont = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_bold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_extrabold, FontWeight.ExtraBold),
    Font(R.font.vazirmatn_black, FontWeight.Black)
)

private val base = Typography()
private val NavaTypography = Typography(
    displayLarge = base.displayLarge.copy(fontFamily = AppFont),
    displayMedium = base.displayMedium.copy(fontFamily = AppFont),
    displaySmall = base.displaySmall.copy(fontFamily = AppFont),
    headlineLarge = base.headlineLarge.copy(fontFamily = AppFont),
    headlineMedium = base.headlineMedium.copy(fontFamily = AppFont),
    headlineSmall = base.headlineSmall.copy(fontFamily = AppFont),
    titleLarge = base.titleLarge.copy(fontFamily = AppFont),
    titleMedium = base.titleMedium.copy(fontFamily = AppFont),
    titleSmall = base.titleSmall.copy(fontFamily = AppFont),
    bodyLarge = base.bodyLarge.copy(fontFamily = AppFont),
    bodyMedium = base.bodyMedium.copy(fontFamily = AppFont),
    bodySmall = base.bodySmall.copy(fontFamily = AppFont),
    labelLarge = base.labelLarge.copy(fontFamily = AppFont),
    labelMedium = base.labelMedium.copy(fontFamily = AppFont),
    labelSmall = base.labelSmall.copy(fontFamily = AppFont)
)

private val NavaRangColorScheme = lightColorScheme(
    primary = Coral,
    onPrimary = Color.White,
    secondary = Ocean,
    onSecondary = Color.White,
    tertiary = Sun,
    background = SkyMid,
    surface = Color.White,
    onBackground = Ink,
    onSurface = Ink
)

@Composable
fun NavaRangTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NavaRangColorScheme,
        typography = NavaTypography,
        content = content
    )
}
