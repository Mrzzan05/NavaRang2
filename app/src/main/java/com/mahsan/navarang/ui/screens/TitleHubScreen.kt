package com.mahsan.navarang.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.ui.components.ChunkyButton
import com.mahsan.navarang.ui.components.ConcertCrownIcon
import com.mahsan.navarang.ui.components.EarGameOwlIcon
import com.mahsan.navarang.ui.components.GlossyDockOrb
import com.mahsan.navarang.ui.components.GlossyStarIcon
import com.mahsan.navarang.ui.components.InstrumentArtIcon
import com.mahsan.navarang.ui.components.KittenHeroMascot
import com.mahsan.navarang.ui.components.LiquidGlassSurface
import com.mahsan.navarang.ui.components.LiquidRoundButton
import com.mahsan.navarang.ui.components.LocalAmbientPhase
import com.mahsan.navarang.ui.components.SettingsGearIcon
import com.mahsan.navarang.ui.components.StarRainArcadeIcon
import com.mahsan.navarang.ui.components.StickerAlbumIcon
import com.mahsan.navarang.ui.components.WorldThemeIcon
import com.mahsan.navarang.ui.components.XylophoneMiniIcon
import com.mahsan.navarang.ui.theme.AppFont
import com.mahsan.navarang.ui.theme.Berry
import com.mahsan.navarang.ui.theme.BerryEdge
import com.mahsan.navarang.ui.theme.Coral
import com.mahsan.navarang.ui.theme.CoralEdge
import com.mahsan.navarang.ui.theme.GoldGlow
import com.mahsan.navarang.ui.theme.Grape
import com.mahsan.navarang.ui.theme.GrapeEdge
import com.mahsan.navarang.ui.theme.Mint
import com.mahsan.navarang.ui.theme.MintEdge
import com.mahsan.navarang.ui.theme.Ocean
import com.mahsan.navarang.ui.theme.OceanEdge
import com.mahsan.navarang.ui.theme.Sun
import com.mahsan.navarang.ui.theme.SunEdge
import com.mahsan.navarang.ui.theme.WarmBrown
import com.mahsan.navarang.ui.util.AppLanguage
import com.mahsan.navarang.ui.util.AppStrings
import com.mahsan.navarang.ui.util.LocalAppLanguage
import com.mahsan.navarang.ui.util.formatLocalized
import com.mahsan.navarang.viewmodel.NavaRangUiState
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

/**
 * Storybook Title Hub directly inspired by the concept art:
 * Tuxedo musical kitten hero, glowing bubble "نوارنگ" logo, huge golden Play button,
 * gleaming star counter, and colorful glossy jewel dock exposing every mode!
 */
@Composable
fun TitleHubScreen(
    state: NavaRangUiState,
    onOpenSongs: () -> Unit,
    onOpenStarRain: () -> Unit,
    onOpenEarGame: () -> Unit,
    onOpenFreePlay: () -> Unit,
    onOpenStickers: () -> Unit,
    onOpenWorldSelect: () -> Unit,
    onOpenInstrumentSelect: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onKittenTap: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val totalStars = remember(state.prefs.completedSteps) { state.prefs.completedSteps.count { !it.startsWith("concert:") } }
    val totalCrowns = remember(state.prefs.completedSteps) { state.prefs.completedSteps.count { it.startsWith("concert:") } }
    var kittenBounceTick by remember { mutableIntStateOf(0) }
    var kittenJumping by remember { mutableStateOf(false) }

    LaunchedEffect(kittenBounceTick) {
        if (kittenBounceTick > 0) {
            kittenJumping = true
            delay(260L)
            kittenJumping = false
        }
    }
    val kittenScale by animateFloatAsState(
        targetValue = if (kittenJumping) 1.10f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "kittenJump"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        val compactH = maxHeight < 370.dp
        val compactW = maxWidth < 700.dp
        val orbSize = if (compactH) 46.dp else 54.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. TOP BAR: Settings + Language pill on one side, Golden Star/Crown counter on the other!
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidRoundButton(
                        onClick = onOpenSettings,
                        size = 44.dp,
                        tint = Grape
                    ) {
                        SettingsGearIcon(modifier = Modifier.size(28.dp), animated = false)
                    }

                    // Quick 1-tap FA / EN language badge
                    LiquidGlassSurface(
                        modifier = Modifier
                            .height(38.dp)
                            .pointerInput(lang) {
                                detectTapGestures(onTap = {
                                    onSelectLanguage(if (lang == AppLanguage.FA) AppLanguage.EN else AppLanguage.FA)
                                })
                            },
                        shape = RoundedCornerShape(50),
                        elevation = 4.dp
                    ) {
                        Text(
                            text = if (lang.isPersian) "FA / EN" else "EN / فارسی",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = WarmBrown,
                            modifier = Modifier.padding(horizontal = 11.dp)
                        )
                    }
                }

                // Gleaming Star + Crown score pill (top-right like concept art!)
                LiquidGlassSurface(
                    shape = RoundedCornerShape(50),
                    tint = Color(0xFF3E2D8C),
                    glowBorderColor = GoldGlow.copy(alpha = 0.72f),
                    elevation = 5.dp,
                    modifier = Modifier.height(42.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            GlossyStarIcon(filled = true, animated = true, modifier = Modifier.size(24.dp))
                            Text(
                                text = totalStars.formatLocalized(lang),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                        if (totalCrowns > 0) {
                            Box(
                                modifier = Modifier
                                    .width(1.5.dp)
                                    .height(18.dp)
                                    .background(Color.White.copy(alpha = 0.35f))
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                ConcertCrownIcon(animated = false, modifier = Modifier.size(21.dp))
                                Text(
                                    text = totalCrowns.formatLocalized(lang),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = GoldGlow
                                )
                            }
                        }
                    }
                }
            }

            // 2. CENTER HERO STAGE: Adorable Kitten Mascot + Glowing Bubble Logo & Big Golden PLAY Button!
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = if (compactW) 4.dp else 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Hero Kitten with rainbow xylophone — tap to make it bounce and chime!
                Box(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .padding(vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val phase = LocalAmbientPhase.current
                    // Warm sunlit halo behind kitten
                    Box(
                        modifier = Modifier
                            .size(if (compactH) 155.dp else 210.dp)
                            .drawWithCache {
                                val glow = Brush.radialGradient(
                                    0f to Color(0x66FFF4B8),
                                    0.6f to Color(0x28FFE266),
                                    1f to Color.Transparent
                                )
                                onDrawBehind { drawCircle(glow) }
                            }
                    )
                    KittenHeroMascot(
                        animated = true,
                        modifier = Modifier
                            .size(if (compactH) 172.dp else 230.dp)
                            .graphicsLayer {
                                scaleX = kittenScale
                                scaleY = kittenScale
                                rotationZ = if (kittenJumping) sin(phase.value * 14f * PI.toFloat()) * 6f else 0f
                            }
                            .pointerInput(Unit) {
                                detectTapGestures(onTap = {
                                    kittenBounceTick++
                                    onKittenTap()
                                })
                            }
                    )
                }

                // Glowing Title Logo + Tagline Ribbon + Giant Golden PLAY Button
                Column(
                    modifier = Modifier.weight(1.15f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    StorybookBubbleLogo(
                        title = AppStrings.appName(lang),
                        compact = compactH
                    )

                    Spacer(modifier = Modifier.height(if (compactH) 4.dp else 8.dp))

                    // Warm sunlit cream tagline pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFFFF5C2), Color(0xFFFFFCE6), Color(0xFFFFF5C2))
                                )
                            )
                            .border(2.dp, Color(0xFFE6A23C), RoundedCornerShape(50))
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = AppStrings.tagline(lang),
                            fontSize = if (compactH) 12.sp else 14.sp,
                            fontWeight = FontWeight.Black,
                            color = WarmBrown,
                            maxLines = 1
                        )
                    }

                    Spacer(modifier = Modifier.height(if (compactH) 10.dp else 16.dp))

                    // Giant Glowing Golden PLAY button!
                    ChunkyButton(
                        label = "",
                        face = Sun,
                        edge = SunEdge,
                        height = if (compactH) 56.dp else 68.dp,
                        horizontalPadding = if (compactH) 42.dp else 56.dp,
                        pulsing = true,
                        iconContent = {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = AppStrings.selectSong(lang),
                                tint = WarmBrown,
                                modifier = Modifier.size(if (compactH) 38.dp else 46.dp)
                            )
                        },
                        onClick = onOpenSongs
                    )
                }
            }

            // 3. BOTTOM GLOSSY JEWEL DOCK: Every game mode & customization right at kids' fingertips!
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(if (compactW) 10.dp else 14.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlossyDockOrb(
                    label = AppStrings.songsShort(lang),
                    faceColor = Ocean,
                    edgeColor = OceanEdge,
                    orbSize = orbSize,
                    onClick = onOpenSongs
                ) {
                    Icon(Icons.Rounded.MusicNote, null, tint = Color.White, modifier = Modifier.size(orbSize * 0.56f))
                }

                GlossyDockOrb(
                    label = AppStrings.starRain(lang, compact = compactW),
                    faceColor = Berry,
                    edgeColor = BerryEdge,
                    orbSize = orbSize,
                    onClick = onOpenStarRain
                ) {
                    StarRainArcadeIcon(animated = true, modifier = Modifier.size(orbSize * 0.68f))
                }

                GlossyDockOrb(
                    label = AppStrings.earGame(lang, compact = compactW),
                    faceColor = Grape,
                    edgeColor = GrapeEdge,
                    orbSize = orbSize,
                    onClick = onOpenEarGame
                ) {
                    EarGameOwlIcon(animated = false, modifier = Modifier.size(orbSize * 0.72f))
                }

                GlossyDockOrb(
                    label = AppStrings.freePlay(lang, compact = compactW),
                    faceColor = Mint,
                    edgeColor = MintEdge,
                    orbSize = orbSize,
                    onClick = onOpenFreePlay
                ) {
                    XylophoneMiniIcon(animated = false, modifier = Modifier.size(orbSize * 0.72f))
                }

                GlossyDockOrb(
                    label = AppStrings.stickersBtn(lang),
                    faceColor = Sun,
                    edgeColor = SunEdge,
                    orbSize = orbSize,
                    onClick = onOpenStickers
                ) {
                    StickerAlbumIcon(animated = false, modifier = Modifier.size(orbSize * 0.72f))
                }

                GlossyDockOrb(
                    label = AppStrings.worldsBtn(lang),
                    faceColor = Color(0xFF14B8A6),
                    edgeColor = Color(0xFF0E7469),
                    orbSize = orbSize,
                    onClick = onOpenWorldSelect
                ) {
                    WorldThemeIcon(world = state.prefs.worldTheme, modifier = Modifier.size(orbSize * 0.68f))
                }

                GlossyDockOrb(
                    label = AppStrings.instrumentsBtn(lang),
                    faceColor = Coral,
                    edgeColor = CoralEdge,
                    orbSize = orbSize,
                    onClick = onOpenInstrumentSelect
                ) {
                    InstrumentArtIcon(instrument = state.prefs.instrumentSound, modifier = Modifier.size(orbSize * 0.74f))
                }
            }
        }
    }
}

/** Playful outlined colorful storybook bubble wordmark ("نوارنگ" / "NavaRang") with golden sparkle! */
@Composable
private fun StorybookBubbleLogo(title: String, compact: Boolean) {
    val fontSize = if (compact) 40.sp else 54.sp
    Box(contentAlignment = Alignment.Center) {
        // Deep royal-purple cartoon drop shadow + thick outline
        Text(
            text = title,
            style = TextStyle(
                fontFamily = AppFont,
                fontSize = fontSize,
                fontWeight = FontWeight.Black,
                color = Color(0xFF3E1F7A),
                drawStyle = Stroke(width = if (compact) 14f else 18f, join = StrokeJoin.Round)
            ),
            modifier = Modifier.graphicsLayer { translationY = 5f }
        )
        // Bright white sticker border ring
        Text(
            text = title,
            style = TextStyle(
                fontFamily = AppFont,
                fontSize = fontSize,
                fontWeight = FontWeight.Black,
                color = Color.White,
                drawStyle = Stroke(width = if (compact) 9f else 12f, join = StrokeJoin.Round)
            )
        )
        // Vibrant sunlit rainbow-candy gradient fill
        Text(
            text = title,
            style = TextStyle(
                fontFamily = AppFont,
                fontSize = fontSize,
                fontWeight = FontWeight.Black,
                brush = Brush.verticalGradient(
                    0f to Color(0xFFFFEE58),
                    0.46f to Color(0xFFFF8F26),
                    1f to Color(0xFFFF4D8D)
                )
            )
        )
        // Little twinkling star accent perched near top corner
        GlossyStarIcon(
            filled = true,
            animated = true,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(if (compact) 22.dp else 28.dp)
                .graphicsLayer {
                    translationX = 12f
                    translationY = -4f
                }
        )
    }
}
