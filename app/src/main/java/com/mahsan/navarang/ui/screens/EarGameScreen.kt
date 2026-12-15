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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import com.mahsan.navarang.ui.theme.ToyCreamSoft
import com.mahsan.navarang.ui.theme.WarmBrown
import com.mahsan.navarang.ui.util.AppStrings
import com.mahsan.navarang.ui.util.LocalAppLanguage
import com.mahsan.navarang.ui.util.formatLocalized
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
    val lang = LocalAppLanguage.current
    val profile = state.prefs.colorProfile
    val activeBars = remember(state.earLevel) { (0..state.earLevel.maxBarIndex).toSet() }
    val owlShake = remember { Animatable(0f) }

    LaunchedEffect(state.earWrongTick) {
        if (state.earWrongTick > 0) {
            try {
                owlShake.snapTo(0f)
                owlShake.animateTo(1f, tween(360))
            } finally {
                owlShake.snapTo(0f)
            }
        }
    }

    val levelItems = remember(lang) {
        listOf(
            LiquidSegmentItem(EarGameLevel.EASY.key, 3.formatLocalized(lang), Mint) { sel -> DifficultyBadgeIcon("easy", Modifier.size(16.dp), sel) },
            LiquidSegmentItem(EarGameLevel.MEDIUM.key, 4.formatLocalized(lang), Color(0xFFFF9838)) { sel -> DifficultyBadgeIcon("medium", Modifier.size(16.dp), sel) },
            LiquidSegmentItem(EarGameLevel.HARD.key, 5.formatLocalized(lang), Grape) { sel -> DifficultyBadgeIcon("hard", Modifier.size(16.dp), sel) }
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
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                LiquidHomeButton(onClick = onBack, size = 42.dp, showLabel = false)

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
                        EarGameOwlIcon(modifier = Modifier.size(29.dp), animated = true)
                        if (!compact) {
                            Text(AppStrings.earGame(lang), fontSize = 14.5.sp, fontWeight = FontWeight.Black, color = if (state.earRoundWon) Color.White else Ink)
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

                LiquidGlassSurface(shape = RoundedCornerShape(50), tint = Sun, elevation = 5.dp) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        GlossyStarIcon(filled = true, animated = state.earRoundWon, modifier = Modifier.size(19.dp))
                        Text(state.earStreak.formatLocalized(lang), fontSize = 14.sp, fontWeight = FontWeight.Black, color = WarmBrown)
                        Text("·", fontSize = 14.sp, fontWeight = FontWeight.Black, color = WarmBrown.copy(alpha = 0.55f))
                        ConcertCrownIcon(modifier = Modifier.size(18.dp), animated = false)
                        Text(state.prefs.earBestStreak.formatLocalized(lang), fontSize = 13.sp, fontWeight = FontWeight.Black, color = WarmBrown)
                    }
                }

                KidChip(
                    label = if (compact) "" else if (state.earShowVisualHint) AppStrings.lightOn(lang) else AppStrings.earOnly(lang),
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
                    label = if (compact) "" else AppStrings.repeat(lang),
                    face = Mint,
                    edge = MintEdge,
                    iconContent = { ListeningHeadphoneMascot(Modifier.size(24.dp), isPlaying = state.earIsPlayingPattern) },
                    height = 39.dp,
                    fontSize = 13.sp,
                    horizontalPadding = if (compact) 10.dp else 12.dp,
                    onClick = onReplayPattern
                )
            }

            Row(modifier = Modifier.fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidGlassSurface(modifier = Modifier.height(42.dp), shape = RoundedCornerShape(50), elevation = 5.dp) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        state.earPattern.forEachIndexed { idx, barId ->
                            val guessed = idx < state.earInputIndex
                            val isPlayingNow = state.earIsPlayingPattern && state.earPlayingSlotIndex == idx
                            val isNext = !state.earIsPlayingPattern && !state.earRoundWon && idx == state.earInputIndex
                            val style = RahaInstrument.bars.getOrNull(barId)?.let { profile.styleFor(it.pitch) }
                            val slotScale = animateFloatAsState(
                                targetValue = if (isPlayingNow || isNext) 1.15f else 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "earSlotScale"
                            )
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .graphicsLayer { scaleX = slotScale.value; scaleY = slotScale.value }
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            guessed && style != null -> style.fill
                                            isPlayingNow && state.earShowVisualHint && style != null -> style.fill
                                            isPlayingNow -> Mint
                                            isNext -> Sun
                                            else -> ToyCreamSoft
                                        }
                                    )
                                    .border(
                                        width = if (isNext || isPlayingNow) 2.4.dp else 1.5.dp,
                                        color = if (isNext || isPlayingNow) Color(0xFFFF8F00) else Color(0xFFCDE0F7),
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
                                            isNext -> if (lang.isPersian) "؟" else "?"
                                            else -> (idx + 1).formatLocalized(lang)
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
                    tint = if (state.earRoundWon) Mint else if (!state.earIsPlayingPattern) Sun else null,
                    elevation = 5.dp,
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(modifier = Modifier.padding(horizontal = 13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MusicalStarCoachMascot(mood = coachMood, modifier = Modifier.size(26.dp))
                        if (state.earIsPlayingPattern) {
                            AnimatedSoundWaveIcon(color = Ink, active = true, modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = state.earFeedback.ifBlank { AppStrings.earListen(lang) },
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
                instrumentSound = state.prefs.instrumentSound,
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
