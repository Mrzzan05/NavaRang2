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

// Luminous dreamy sky palette for Liquid Glass backdrop
val SkyTop = Color(0xFF79C7FF)
val SkyMid = Color(0xFFBCE7FF)
val SkyBottom = Color(0xFFEAF6FF)

// Liquid Glass surface tokens
val GlassFillTop = Color(0xCCFFFFFF)
val GlassFillMid = Color(0x78FFFFFF)
val GlassFillBottom = Color(0xA6E6F6FF)
val GlassBorderBright = Color(0xE6FFFFFF)
val GlassBorderSoft = Color(0x73B8DCFF)

// Text
val Ink = Color(0xFF212B59)
val InkSoft = Color(0xFF566494)
val WarmBrown = Color(0xFF7B4800)

// Liquid candy glass accents (face + deeper edge for translucent 3D depth)
val Sun = Color(0xFFFFCA3A)
val SunEdge = Color(0xFFE08E00)
val Mint = Color(0xFF28D59C)
val MintEdge = Color(0xFF0E966C)
val Coral = Color(0xFFFF6464)
val CoralEdge = Color(0xFFCC2E3C)
val Grape = Color(0xFF8B63F8)
val GrapeEdge = Color(0xFF6038D1)
val Ocean = Color(0xFF33A6FF)
val OceanEdge = Color(0xFF1270C9)

val StarGold = Color(0xFFFFC107)
val StarGoldDeep = Color(0xFFE58A00)

// Authentic Raha 2-octave red frame tones
val RahaRedTop = Color(0xFFF44E43)
val RahaRedMid = Color(0xFFD92727)
val RahaRedDark = Color(0xFFA21515)
val RahaRedWall = Color(0xFF7D0E12)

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
