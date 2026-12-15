package com.mahsan.navarang.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.mahsan.navarang.ui.components.LiquidGlassSurface
import com.mahsan.navarang.ui.components.LiquidHomeButton
import com.mahsan.navarang.ui.components.LiquidRoundButton
import com.mahsan.navarang.ui.components.LocalAmbientPhase
import com.mahsan.navarang.ui.components.RainbowWaveIcon
import com.mahsan.navarang.ui.components.RoundIconButton
import com.mahsan.navarang.ui.components.SparkleCoachIcon
import com.mahsan.navarang.ui.components.XylophoneMiniIcon
import com.mahsan.navarang.ui.theme.Coral
import com.mahsan.navarang.ui.theme.CoralEdge
import com.mahsan.navarang.ui.theme.Ink
import com.mahsan.navarang.ui.theme.Mint
import com.mahsan.navarang.ui.theme.MintEdge
import com.mahsan.navarang.ui.theme.Ocean
import com.mahsan.navarang.ui.theme.OceanEdge
import com.mahsan.navarang.ui.theme.Sun
import com.mahsan.navarang.ui.util.toFa
import com.mahsan.navarang.viewmodel.NavaRangUiState
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun FreePlayScreen(
    state: NavaRangUiState,
    onBack: () -> Unit,
    onToggleRecord: () -> Unit,
    onTogglePlayRecording: () -> Unit,
    onClearRecording: () -> Unit,
    onPlayRainbowScale: () -> Unit,
    onBarTap: (BellBar) -> Unit
) {
    val profile = state.prefs.colorProfile
    val lastBar = state.lastTappedBarId?.let { id -> RahaInstrument.bars.firstOrNull { it.id == id } }
    val lastStyle = lastBar?.let { profile.styleFor(it.pitch) }
    val badgeColor by animateColorAsState(lastStyle?.fill ?: Color.Transparent, label = "freePlayColor")
    val phaseState = LocalAmbientPhase.current

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxWidth < 680.dp

        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                LiquidHomeButton(onClick = onBack, size = 44.dp, showLabel = false)

                LiquidGlassSurface(modifier = Modifier.height(42.dp), shape = RoundedCornerShape(50), elevation = 5.dp) {
                    Row(modifier = Modifier.padding(horizontal = 11.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        XylophoneMiniIcon(modifier = Modifier.size(25.dp), animated = true)
                        if (!compact) {
                            Text("بازی آزاد", fontSize = 15.sp, fontWeight = FontWeight.Black, color = Ink)
                        }
                    }
                }

                // Live Colorful Bubble Visualizer Pill!
                LiquidGlassSurface(
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(50),
                    tint = if (lastStyle != null && !state.isRecording) badgeColor else null,
                    elevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                            when {
                                state.isRecording -> {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .graphicsLayer { alpha = 0.45f + 0.55f * (0.5f + 0.5f * sin(phaseState.value * 4f * PI.toFloat())) }
                                            .clip(CircleShape)
                                            .background(Color(0xFFFF2E3B))
                                    )
                                }
                                state.isPlayingRecording || state.isPlayingRainbow -> {
                                    AnimatedSoundWaveIcon(color = lastStyle?.content ?: Ink, active = true, modifier = Modifier.size(19.dp))
                                }
                                else -> {
                                    SparkleCoachIcon(modifier = Modifier.size(19.dp))
                                }
                            }
                            val statusText = when {
                                state.isRecording -> "${state.recordedHits.size.toFa()} نت ضبط شد..."
                                state.isPlayingRecording -> "ملودی خودت!"
                                state.isPlayingRainbow -> "موج رنگین‌کمون!"
                                lastBar != null -> {
                                    val style = profile.styleFor(lastBar.pitch)
                                    "${style.nameFa} · ${if (state.prefs.useSolfegeNames) lastBar.pitch.solfegeFa else lastBar.pitch.symbol}"
                                }
                                else -> "بزن یا انگشتت رو بکش!"
                            }
                            Text(
                                text = statusText,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Black,
                                color = if (state.isRecording) Ink else (lastStyle?.content ?: Ink),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        // Live bouncing candy bubbles for the recent notes played!
                        if (state.recentFreePlayBars.isNotEmpty()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                                state.recentFreePlayBars.takeLast(if (compact) 5 else 8).forEachIndexed { idx, barId ->
                                    val bar = RahaInstrument.bars.getOrNull(barId)
                                    if (bar != null) {
                                        val col = profile.styleFor(bar.pitch).fill
                                        val isLatest = idx == state.recentFreePlayBars.takeLast(if (compact) 5 else 8).lastIndex
                                        Box(
                                            modifier = Modifier
                                                .size(if (isLatest) 14.dp else 10.dp)
                                                .clip(CircleShape)
                                                .background(col)
                                                .border(1.2.dp, Color.White, CircleShape)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Magical Rainbow Glissando Button — kids LOVE tapping this!
                LiquidRoundButton(
                    onClick = onPlayRainbowScale,
                    size = 42.dp,
                    tint = if (state.isPlayingRainbow) Sun else null
                ) {
                    RainbowWaveIcon(animated = true, modifier = Modifier.size(27.dp))
                }

                ChunkyButton(
                    label = if (compact) "" else if (state.isRecording) "توقف" else "ضبط",
                    face = Coral,
                    edge = CoralEdge,
                    icon = if (state.isRecording) Icons.Rounded.Stop else Icons.Rounded.FiberManualRecord,
                    height = 40.dp,
                    fontSize = 13.sp,
                    pulsing = state.isRecording,
                    horizontalPadding = if (compact) 11.dp else 12.dp,
                    onClick = onToggleRecord
                )

                if (state.recordedHits.isNotEmpty() && !state.isRecording) {
                    ChunkyButton(
                        label = if (state.isPlayingRecording) "" else if (compact) state.recordedHits.size.toFa() else "پخش (${state.recordedHits.size.toFa()})",
                        face = if (state.isPlayingRecording) Ocean else Mint,
                        edge = if (state.isPlayingRecording) OceanEdge else MintEdge,
                        icon = if (state.isPlayingRecording) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        height = 40.dp,
                        fontSize = 13.sp,
                        horizontalPadding = if (compact) 11.dp else 12.dp,
                        onClick = onTogglePlayRecording
                    )
                    RoundIconButton(Icons.Rounded.DeleteOutline, size = 41.dp, tint = CoralEdge, onClick = onClearRecording)
                }
            }

            BellzBoard(
                colorProfile = profile,
                highlightedBarId = state.highlightedBarId,
                activeBarIds = null,
                showNoteLetters = state.prefs.showNoteLetters,
                useSolfegeLetters = state.prefs.useSolfegeNames,
                showPointer = false,
                hitTick = state.noteTick,
                onBarTap = onBarTap,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
