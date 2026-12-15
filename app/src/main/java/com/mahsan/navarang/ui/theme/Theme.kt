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

// Storybook sky palette
val SkyTop = Color(0xFF54B8FF)
val SkyMid = Color(0xFFA0DEFF)
val SkyBottom = Color(0xFFE4F7FF)

// Luminous Storybook Cream & Glass surfaces
val ToyCream = Color(0xFFFFFCF4)
val ToyCreamSoft = Color(0xFFF0F7FF)
val ToyBorder = Color(0xFFFFFFFF)
val ToyLedge = Color(0xFF9EC0E6)

// Carved Storybook Wood & Parchment palette (from concept art)
val WoodLight = Color(0xFFE9A85B)
val WoodMid = Color(0xFFC87B32)
val WoodDeep = Color(0xFF9C541B)
val WoodBorder = Color(0xFF63300C)
val WoodText = Color(0xFF4A2107)

val ParchmentTop = Color(0xFFFFFAEB)
val ParchmentBottom = Color(0xFFF5DFB5)
val ParchmentEdge = Color(0xFFC69148)

// Text
val Ink = Color(0xFF1F2A56)
val InkSoft = Color(0xFF52608C)
val WarmBrown = Color(0xFF5D2D09)

// Glossy Candy Jewel Accents (face + deep 3D edge)
val Sun = Color(0xFFFFC928)
val SunEdge = Color(0xFFD67E00)
val Mint = Color(0xFF20CE88)
val MintEdge = Color(0xFF0D8C5B)
val Coral = Color(0xFFFF5C65)
val CoralEdge = Color(0xFFC42434)
val Grape = Color(0xFF905EFF)
val GrapeEdge = Color(0xFF5C2EC8)
val Ocean = Color(0xFF28A4FF)
val OceanEdge = Color(0xFF0B68BF)
val Berry = Color(0xFFFF5CA8)
val BerryEdge = Color(0xFFC42874)

val StarGold = Color(0xFFFFCC29)
val StarGoldDeep = Color(0xFFDC7E00)
val GoldGlow = Color(0xFFFFE266)
val CrimsonRibbon = Color(0xFFE93B47)
val CrimsonRibbonDeep = Color(0xFFA31826)

// Authentic Raha 2-octave red frame tones
val RahaRedTop = Color(0xFFF44E43)
val RahaRedMid = Color(0xFFD92727)
val RahaRedDark = Color(0xFFA21515)
val RahaRedWall = Color(0xFF7D0E12)

/** Vazirmatn (SIL OFL) is bundled in res/font, so Persian & English look identical offline. */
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
    surface = ToyCream,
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
