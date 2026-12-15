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

// Bright storybook sky palette
val SkyTop = Color(0xFF5FC2FF)
val SkyMid = Color(0xFFA8E2FF)
val SkyBottom = Color(0xFFE6F8FF)

// Warm opaque Toy-Box surfaces (crisp, joyful, 120 FPS zero-alpha-overdraw!)
val ToyCream = Color(0xFFFFFDF7)
val ToyCreamSoft = Color(0xFFF3F8FF)
val ToyBorder = Color(0xFFD6E6FA)
val ToyLedge = Color(0xFFBBD3F0)

// Text
val Ink = Color(0xFF1E2952)
val InkSoft = Color(0xFF566491)
val WarmBrown = Color(0xFF6E3D00)

// Playful chunky candy Toy-Box accents (face + deep solid 3D ledge)
val Sun = Color(0xFFFFC82C)
val SunEdge = Color(0xFFD98600)
val Mint = Color(0xFF22CC8E)
val MintEdge = Color(0xFF0E8F61)
val Coral = Color(0xFFFF5E62)
val CoralEdge = Color(0xFFC92A38)
val Grape = Color(0xFF8B5CF6)
val GrapeEdge = Color(0xFF5E33C7)
val Ocean = Color(0xFF2BA2FF)
val OceanEdge = Color(0xFF0F6CC2)
val Berry = Color(0xFFFF66B2)
val BerryEdge = Color(0xFFC9327D)

val StarGold = Color(0xFFFFC107)
val StarGoldDeep = Color(0xFFE08300)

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
