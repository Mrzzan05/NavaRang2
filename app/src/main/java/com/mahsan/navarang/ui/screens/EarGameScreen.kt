package com.mahsan.navarang.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.data.model.BellBar
import com.mahsan.navarang.data.model.RahaInstrument
import com.mahsan.navarang.ui.components.AnimatedSoundWaveIcon
import com.mahsan.navarang.ui.components.BellzBoard
import com.mahsan.navarang.ui.components.ChunkyButton
import com.mahsan.navarang.ui.components.CoachMood
import com.mahsan.navarang.ui.components.ConcertCrownIcon
import com.mahsan.navarang.ui.components.DifficultyBadgeIcon
import com.mahsan.navarang.ui.components.EarGameOwlIcon
import com.mahsan.navarang.ui.components.GlossyStarIcon
import com.mahsan.navarang.ui.components.KidChip
import com.mahsan.navarang.ui.components.LiquidGlassSurface
import com.mahsan.navarang.ui.components.LiquidHomeButton
import com.mahsan.navarang.ui.components.LiquidSegmentItem
import com.mahsan.navarang.ui.components.LiquidSegmentedControl
import com.mahsan.navarang.ui.components.ListeningHeadphoneMascot
import com.mahsan.navarang.ui.components.MusicalStarCoachMascot
import com.mahsan.navarang.ui.theme.Grape
import com.mahsan.navarang.ui.theme.Ink
import com.mahsan.navarang.ui.theme.Mint
import com.mahsan.navarang.ui.theme.MintEdge
import com.mahsan.navarang.ui.theme.Ocean
import com.mahsan.navarang.ui.theme.Sun
import com.mahsan.navarang.ui.theme.WarmBrown
import com.mahsan.navarang.ui.util.toFa
import com.mahsan.navarang.viewmodel.EarGameLevel
import com.mahsan.navarang.viewmodel.NavaRangUiState
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun EarGameScreen(
    state: NavaRangUiState,
    onBack: () -> Unit,
    onSelectLevel: (EarGameLevel) -> Unit,
    onReplayPattern: () -> Unit,
    onToggleVisualHint: () -> Unit,
    onBarTap: (BellBar) -> Unit
) {
    val profile = state.prefs.colorProfile
    val activeBars = remember(state.earLevel) { (0..state.earLevel.maxBarIndex).toSet() }
    val owlShake = remember { Animatable(0f) }

    LaunchedEffect(state.earWrongTick) {
        if (state.earWrongTick > 0) {
            owlShake.snapTo(0f)
            owlShake.animateTo(1f, tween(380))
            owlShake.snapTo(0f)
        }
    }

    val levelItems = remember {
        listOf(
            LiquidSegmentItem(EarGameLevel.EASY.key, "۳", Mint) { sel -> DifficultyBadgeIcon("easy", Modifier.size(16.dp), sel) },
            LiquidSegmentItem(EarGameLevel.MEDIUM.key, "۴", Color(0xFFFF9838)) { sel -> DifficultyBadgeIcon("medium", Modifier.size(16.dp), sel) },
            LiquidSegmentItem(EarGameLevel.HARD.key, "۵", Grape) { sel -> DifficultyBadgeIcon("hard", Modifier.size(16.dp), sel) }
        )
    }

    val coachMood = when {
        state.earRoundWon -> CoachMood.CHEERING
        state.earIsPlayingPattern -> CoachMood.LISTENING
        state.wrongTapBarId != null -> CoachMood.GENTLE_NUDGE
        else -> CoachMood.IDLE
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxWidth < 680.dp

        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            // Responsive non-overflowing top bar!
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                LiquidHomeButton(onClick = onBack, size = 42.dp, showLabel = false)

                // Expressive Animated Owl Mascot Badge!
                LiquidGlassSurface(
                    modifier = Modifier
                        .height(42.dp)
                        .graphicsLayer {
                            val s = owlShake.value
                            if (s > 0f && s < 1f) {
                                rotationZ = sin(s * 4f * PI.toFloat()) * 11f * (1f - s)
                            }
                        },
                    shape = RoundedCornerShape(50),
                    tint = if (state.earRoundWon) Mint else null,
                    elevation = 5.dp
                ) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        EarGameOwlIcon(animated = true, modifier = Modifier.size(30.dp))
                        if (!compact) {
                            Text("گوش تیز", fontSize = 14.5.sp, fontWeight = FontWeight.Black, color = if (state.earRoundWon) Color.White else Ink)
                        }
                    }
                }

                LiquidSegmentedControl(
                    items = levelItems,
                    selectedKey = state.earLevel.key,
                    onSelect = { onSelectLevel(EarGameLevel.fromKey(it)) },
                    modifier = Modifier.width(if (compact) 124.dp else 142.dp),
                    height = 38.dp,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.weight(1f))

                // Compact visual score & best streak pill!
                LiquidGlassSurface(shape = RoundedCornerShape(50), tint = Sun, elevation = 5.dp) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        GlossyStarIcon(filled = true, animated = state.earRoundWon, modifier = Modifier.size(19.dp))
                        Text(state.earStreak.toFa(), fontSize = 14.sp, fontWeight = FontWeight.Black, color = WarmBrown)
                        Text("·", fontSize = 14.sp, fontWeight = FontWeight.Black, color = WarmBrown.copy(alpha = 0.55f))
                        ConcertCrownIcon(animated = false, modifier = Modifier.size(18.dp))
                        Text(state.prefs.earBestStreak.toFa(), fontSize = 13.sp, fontWeight = FontWeight.Black, color = WarmBrown)
                    }
                }

                // Visual Eye vs Ear-only toggle!
                KidChip(
                    label = if (compact) "" else if (state.earShowVisualHint) "نور" else "گوش",
                    selected = state.earShowVisualHint,
                    selectedColor = Ocean,
                    height = 38.dp,
                    leadingIcon = {
                        Icon(
                            imageVector = if (state.earShowVisualHint) Icons.Rounded.Visibility else Icons.Rounded.Hearing,
                            contentDescription = null,
                            tint = if (state.earShowVisualHint) Color.White else Ink,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = onToggleVisualHint
                )

                ChunkyButton(
                    label = if (compact) "" else "دوباره",
                    face = Mint,
                    edge = MintEdge,
                    iconContent = { ListeningHeadphoneMascot(Modifier.size(25.dp), isPlaying = state.earIsPlayingPattern) },
                    height = 39.dp,
                    fontSize = 13.sp,
                    horizontalPadding = if (compact) 10.dp else 12.dp,
                    onClick = onReplayPattern
                )
            }

            // Synchronized visual pattern slot bar + Star Coach!
            Row(modifier = Modifier.fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidGlassSurface(modifier = Modifier.height(42.dp), shape = RoundedCornerShape(50), elevation = 5.dp) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        state.earPattern.forEachIndexed { idx, barId ->
                            val guessed = idx < state.earInputIndex
                            val isPlayingNow = state.earIsPlayingPattern && state.earPlayingSlotIndex == idx
                            val isNext = !state.earIsPlayingPattern && !state.earRoundWon && idx == state.earInputIndex
                            val style = RahaInstrument.bars.getOrNull(barId)?.let { profile.styleFor(it.pitch) }
                            val slotScale = animateFloatAsState(
                                targetValue = if (isPlayingNow || isNext) 1.16f else 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "earSlotScale"
                            )
                            Box(
                                modifier = Modifier
                                    .size(31.dp)
                                    .graphicsLayer { scaleX = slotScale.value; scaleY = slotScale.value }
                                    .shadow(if (guessed || isNext || isPlayingNow) 5.dp else 1.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            guessed && style != null -> Brush.verticalGradient(listOf(lerp(style.fill, Color.White, 0.35f), style.fill))
                                            isPlayingNow && state.earShowVisualHint && style != null -> Brush.verticalGradient(listOf(lerp(style.fill, Color.White, 0.45f), style.fill))
                                            isPlayingNow -> Brush.verticalGradient(listOf(Color(0xFF9DF2D6), Mint))
                                            isNext -> Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFCA28)))
                                            else -> Brush.verticalGradient(listOf(Color(0xCCFFFFFF), Color(0x88D6ECFF)))
                                        }
                                    )
                                    .border(
                                        width = if (isNext || isPlayingNow) 2.2.dp else 1.4.dp,
                                        color = if (isNext || isPlayingNow) Color(0xFFFF9800) else Color.White,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isPlayingNow) {
                                    AnimatedSoundWaveIcon(
                                        color = if (state.earShowVisualHint && style != null) style.content else Color.White,
                                        active = true,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Text(
                                        text = when {
                                            guessed -> "✓"
                                            isNext -> "؟"
                                            else -> (idx + 1).toFa()
                                        },
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        color = when {
                                            guessed && style != null -> style.content
                                            isNext -> WarmBrown
                                            else -> Ink.copy(alpha = 0.65f)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                LiquidGlassSurface(
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(50),
                    tint = if (state.earRoundWon) Mint else if (!state.earIsPlayingPattern) Color(0xFFFFD866) else null,
                    elevation = 5.dp,
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(modifier = Modifier.padding(horizontal = 13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MusicalStarCoachMascot(mood = coachMood, modifier = Modifier.size(27.dp))
                        if (state.earIsPlayingPattern) {
                            AnimatedSoundWaveIcon(color = Ink, active = true, modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = state.earFeedback,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Black,
                            color = if (state.earRoundWon) Color.White else if (state.earIsPlayingPattern) Ink else WarmBrown,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            BellzBoard(
                colorProfile = profile,
                highlightedBarId = state.highlightedBarId,
                activeBarIds = activeBars,
                showNoteLetters = state.prefs.showNoteLetters,
                useSolfegeLetters = state.prefs.useSolfegeNames,
                showPointer = false,
                hitTick = state.noteTick,
                onBarTap = onBarTap,
                wrongTapBarId = state.wrongTapBarId,
                wrongTapTick = state.wrongTapTick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
