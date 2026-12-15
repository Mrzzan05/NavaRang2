package com.mahsan.navarang.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.ui.theme.CrimsonRibbon
import com.mahsan.navarang.ui.theme.CrimsonRibbonDeep
import com.mahsan.navarang.ui.theme.GoldGlow
import com.mahsan.navarang.ui.theme.Mint
import com.mahsan.navarang.ui.theme.MintEdge
import com.mahsan.navarang.ui.theme.Ocean
import com.mahsan.navarang.ui.theme.OceanEdge
import com.mahsan.navarang.ui.theme.Sun
import com.mahsan.navarang.ui.theme.SunEdge
import com.mahsan.navarang.ui.theme.WarmBrown
import com.mahsan.navarang.ui.theme.WoodText
import com.mahsan.navarang.ui.util.AppStrings
import com.mahsan.navarang.ui.util.LocalAppLanguage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin

private data class Confetti(val xFraction: Float, val speed: Int, val phase: Float, val sizeDp: Float, val color: Color, val sway: Float, val spinDir: Float)

/**
 * Storybook Celebration Overlay matching the bottom-center concept art panel:
 * Crowned cheering kitten, gleaming golden star coin, crimson "عالی بود!" ribbon banner,
 * floating festive confetti, and tactile Replay + Next/Concert/Songs buttons!
 */
@Composable
fun CelebrationOverlay(
    message: String,
    hasNext: Boolean,
    isConcert: Boolean = false,
    isStarRain: Boolean = false,
    songId: String? = null,
    onNext: () -> Unit,
    onRepeat: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val confetti = remember {
        val palette = listOf(Color(0xFFFF6464), Color(0xFFFFCA3A), Color(0xFF28D59C), Color(0xFF33A6FF), Color(0xFF8B63F8), Color(0xFFFF8FD1))
        List(40) { i ->
            Confetti(
                xFraction = ((i * 53) % 100) / 100f,
                speed = 1 + (i % 3),
                phase = ((i * 31) % 100) / 100f,
                sizeDp = 7f + (i % 5) * 2f,
                color = palette[i % palette.size],
                sway = 7f + (i % 4) * 5f,
                spinDir = if (i % 2 == 0) 1f else -1f
            )
        }
    }
    val transition = rememberInfiniteTransition(label = "confetti")
    val progressState = transition.animateFloat(0f, 1f, infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart), label = "confettiProgress")

    val cardScale = remember { Animatable(0.68f) }
    val star1 = remember { Animatable(0f) }
    val star2 = remember { Animatable(0f) }
    val star3 = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        val bounce = spring<Float>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
        launch { cardScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)) }
        launch { delay(70L); star1.animateTo(1f, bounce) }
        launch { delay(170L); star2.animateTo(1f, bounce) }
        launch { delay(270L); star3.animateTo(1f, bounce) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x9919164A))
            .pointerInput(Unit) { detectTapGestures { } }
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val progress = progressState.value
            confetti.forEach { c ->
                val p = (progress * c.speed + c.phase) % 1f
                val s = c.sizeDp.dp.toPx()
                val x = c.xFraction * w + sin(p * 6.2831f * 3f) * c.sway.dp.toPx()
                val y = -s + p * (h + 2f * s)
                rotate(p * 360f * c.spinDir, Offset(x + s / 2f, y + s * 0.7f)) {
                    drawRoundRect(c.color, Offset(x, y), Size(s, s * 1.45f), CornerRadius(s * 0.35f))
                }
            }
        }

        // Single-measured Parchment Storybook Victory Card (NEVER collapses!)
        ParchmentSurface(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .widthIn(max = 520.dp)
                .fillMaxWidth(0.90f)
                .graphicsLayer { scaleX = cardScale.value; scaleY = cardScale.value },
            cornerRadius = 30.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Left side: Crowned cheering tuxedo kitten hero!
                Box(
                    modifier = Modifier.size(126.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(Color(0xAAFFF19C), Color.Transparent)))
                    )
                    KittenHeroMascot(
                        animated = true,
                        modifier = Modifier
                            .size(118.dp)
                            .offset(y = 6.dp)
                    )
                    ConcertCrownIcon(
                        animated = true,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-6).dp)
                            .size(40.dp)
                    )
                }

                // Right side: 3 popping golden stars + Crimson "عالی بود!" Ribbon + Message + Buttons
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlossyStarIcon(true, animated = true, modifier = Modifier.size(36.dp).graphicsLayer { scaleX = star1.value; scaleY = star1.value })
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .graphicsLayer { scaleX = star2.value; scaleY = star2.value }
                                .clip(CircleShape)
                                .background(Brush.verticalGradient(listOf(Color(0xFFFFF4A8), Sun)))
                                .border(3.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                isStarRain -> StarRainArcadeIcon(animated = true, modifier = Modifier.size(42.dp))
                                songId != null -> SongMascotIcon(songId = songId, animated = true, modifier = Modifier.size(46.dp))
                                else -> GlossyStarIcon(true, withFace = true, animated = true, modifier = Modifier.size(44.dp))
                            }
                        }
                        GlossyStarIcon(true, animated = true, modifier = Modifier.size(36.dp).graphicsLayer { scaleX = star3.value; scaleY = star3.value })
                    }

                    // Crimson Storybook Ribbon ("عالی بود!" / "Awesome!")
                    CrimsonBravoRibbon(text = AppStrings.bravoRibbon(lang))

                    Text(
                        text = message,
                        color = WoodText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ChunkyButton(
                            label = AppStrings.repeat(lang),
                            face = Ocean,
                            edge = OceanEdge,
                            icon = Icons.Rounded.Replay,
                            height = 44.dp,
                            fontSize = 13.5.sp,
                            onClick = onRepeat
                        )
                        when {
                            isStarRain -> ChunkyButton(
                                label = AppStrings.songsBtn(lang),
                                face = Mint,
                                edge = MintEdge,
                                icon = Icons.Rounded.Home,
                                height = 44.dp,
                                fontSize = 14.sp,
                                pulsing = true,
                                onClick = onNext
                            )
                            hasNext -> ChunkyButton(
                                label = AppStrings.next(lang),
                                face = Mint,
                                edge = MintEdge,
                                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                                height = 44.dp,
                                fontSize = 14.sp,
                                pulsing = true,
                                onClick = onNext
                            )
                            !isConcert -> ChunkyButton(
                                label = AppStrings.concertBtn(lang),
                                face = Sun,
                                edge = SunEdge,
                                iconContent = { ConcertCrownIcon(modifier = Modifier.size(22.dp), animated = true) },
                                contentColor = WarmBrown,
                                height = 44.dp,
                                fontSize = 14.sp,
                                pulsing = true,
                                onClick = onNext
                            )
                            else -> ChunkyButton(
                                label = AppStrings.songsBtn(lang),
                                face = Mint,
                                edge = MintEdge,
                                icon = Icons.Rounded.Home,
                                height = 44.dp,
                                fontSize = 14.sp,
                                pulsing = true,
                                onClick = onNext
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CrimsonBravoRibbon(text: String) {
    Box(
        modifier = Modifier
            .drawWithCache {
                val tailW = 18.dp.toPx()
                val h = size.height
                val w = size.width
                val leftTail = Path().apply {
                    moveTo(0f, h * 0.18f)
                    lineTo(tailW, h * 0.18f)
                    lineTo(tailW, h * 0.96f)
                    lineTo(0f, h * 0.96f)
                    lineTo(tailW * 0.48f, h * 0.57f)
                    close()
                }
                val rightTail = Path().apply {
                    moveTo(w, h * 0.18f)
                    lineTo(w - tailW, h * 0.18f)
                    lineTo(w - tailW, h * 0.96f)
                    lineTo(w, h * 0.96f)
                    lineTo(w - tailW * 0.48f, h * 0.57f)
                    close()
                }
                val bodyBrush = Brush.verticalGradient(0f to Color(0xFFFF5C66), 0.55f to CrimsonRibbon, 1f to CrimsonRibbonDeep)
                onDrawBehind {
                    drawPath(leftTail, CrimsonRibbonDeep)
                    drawPath(rightTail, CrimsonRibbonDeep)
                    drawRoundRect(
                        brush = bodyBrush,
                        topLeft = Offset(tailW * 0.55f, 0f),
                        size = Size((w - tailW * 1.1f).coerceAtLeast(1f), h * 0.88f),
                        cornerRadius = CornerRadius(12.dp.toPx())
                    )
                    drawRoundRect(
                        color = GoldGlow.copy(alpha = 0.72f),
                        topLeft = Offset(tailW * 0.55f + 2.dp.toPx(), 2.dp.toPx()),
                        size = Size((w - tailW * 1.1f - 4.dp.toPx()).coerceAtLeast(1f), (h * 0.88f - 4.dp.toPx()).coerceAtLeast(1f)),
                        cornerRadius = CornerRadius(10.dp.toPx()),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.6.dp.toPx())
                    )
                }
            }
            .padding(horizontal = 30.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = Color.White,
            maxLines = 1
        )
    }
}
