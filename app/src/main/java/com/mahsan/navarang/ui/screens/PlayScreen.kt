package com.mahsan.navarang.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.data.model.BellBar
import com.mahsan.navarang.data.model.Pitch
import com.mahsan.navarang.ui.components.BellzBoard
import com.mahsan.navarang.ui.components.ChunkyButton
import com.mahsan.navarang.ui.components.KidChip
import com.mahsan.navarang.ui.components.RoundEmojiButton
import com.mahsan.navarang.ui.theme.Coral
import com.mahsan.navarang.ui.theme.CoralEdge
import com.mahsan.navarang.ui.theme.Grape
import com.mahsan.navarang.ui.theme.Ink
import com.mahsan.navarang.ui.theme.Mint
import com.mahsan.navarang.ui.theme.MintEdge
import com.mahsan.navarang.ui.theme.Ocean
import com.mahsan.navarang.ui.theme.Sun
import com.mahsan.navarang.ui.theme.SunEdge
import com.mahsan.navarang.ui.util.toFa
import com.mahsan.navarang.viewmodel.NavaRangUiState
import com.mahsan.navarang.viewmodel.PlaySpeed

private fun speedEmoji(speed: PlaySpeed): String = when (speed) {
    PlaySpeed.SLOW -> "🐢"
    PlaySpeed.NORMAL -> "🚶"
    PlaySpeed.FAST -> "🐇"
}

@Composable
fun PlayScreen(
    state: NavaRangUiState,
    resolveBar: (String, Int, Int) -> BellBar?,
    onBack: () -> Unit,
    onSelectStep: (Int) -> Unit,
    onToggleDemo: () -> Unit,
    onStartPractice: () -> Unit,
    onExitPractice: () -> Unit,
    onSetSpeed: (PlaySpeed) -> Unit,
    onToggleOctave: () -> Unit,
    onBarTap: (BellBar) -> Unit
) {
    val song = state.currentSong ?: return
    val step = song.steps.getOrNull(state.currentStepIndex) ?: return
    val activeBarIds = step.notes.mapNotNull { resolveBar(it.pitch, it.octave, state.octaveShift)?.id }.toSet()
    val profile = state.prefs.colorProfile

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // ---------- Row A: home, title, actions ----------
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RoundEmojiButton(emoji = "🏠", size = 44.dp, onClick = onBack)
            Text(
                text = "${song.emoji} ${song.title}",
                modifier = Modifier.weight(1f),
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (state.isPlayingDemo) {
                ChunkyButton(
                    label = "وایسا",
                    emoji = "⏹️",
                    face = Coral,
                    edge = CoralEdge,
                    height = 42.dp,
                    fontSize = 14.sp,
                    onClick = onToggleDemo
                )
            } else {
                ChunkyButton(
                    label = "گوش بده",
                    emoji = "🎧",
                    face = Mint,
                    edge = MintEdge,
                    height = 42.dp,
                    fontSize = 14.sp,
                    onClick = onToggleDemo
                )
            }
            if (state.practiceMode) {
                ChunkyButton(
                    label = "تمام",
                    emoji = "✋",
                    face = Coral,
                    edge = CoralEdge,
                    height = 42.dp,
                    fontSize = 14.sp,
                    onClick = onExitPractice
                )
            } else {
                ChunkyButton(
                    label = "نوبت منه!",
                    emoji = "🎯",
                    face = Sun,
                    edge = SunEdge,
                    contentColor = Ink,
                    height = 42.dp,
                    fontSize = 14.sp,
                    onClick = onStartPractice
                )
            }
        }

        // ---------- Row B: steps, color trail, speed ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                song.steps.forEachIndexed { idx, s ->
                    StepBubble(
                        number = s.id,
                        selected = idx == state.currentStepIndex,
                        done = "${song.id}:${s.id}" in state.prefs.completedSteps,
                        onClick = { onSelectStep(idx) }
                    )
                }
            }

            val listState = rememberLazyListState()
            LaunchedEffect(state.activeNoteIndex, state.currentStepIndex) {
                val idx = state.activeNoteIndex
                if (idx != null) {
                    listState.animateScrollToItem((idx - 2).coerceAtLeast(0))
                } else {
                    listState.scrollToItem(0)
                }
            }
            LazyRow(
                state = listState,
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                itemsIndexed(step.notes) { idx, songNote ->
                    val pitch = Pitch.fromSymbol(songNote.pitch) ?: Pitch.C
                    val style = profile.styleFor(pitch)
                    TrailNote(
                        number = idx + 1,
                        fill = style.fill,
                        border = style.border,
                        content = style.content,
                        isLong = songNote.beats >= 2.0,
                        isActive = state.activeNoteIndex == idx,
                        isDone = state.practiceMode && idx < state.practiceNoteIndex,
                        onClick = { resolveBar(songNote.pitch, songNote.octave, state.octaveShift)?.let(onBarTap) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                PlaySpeed.entries.forEach { sp ->
                    MiniToggle(emoji = speedEmoji(sp), selected = state.speed == sp, onClick = { onSetSpeed(sp) })
                }
                KidChip(
                    label = if (state.octaveShift == 0) "🔔 بزرگ‌ها" else "🔔 کوچولوها",
                    selected = state.octaveShift != 0,
                    selectedColor = Ocean,
                    onClick = onToggleOctave
                )
            }
        }

        // ---------- Row C: speech bubble ----------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(if (state.practiceMode) Color(0xFFFFF0B3) else Color.White.copy(alpha = 0.85f))
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Text(
                text = "🐥  " + (state.practiceFeedback ?: "${step.title} — ${step.hint}"),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (state.practiceMode) Color(0xFF8A5A00) else Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // ---------- The bellz ----------
        BellzBoard(
            colorProfile = profile,
            highlightedBarId = state.highlightedBarId,
            activeBarIds = activeBarIds,
            showNoteLetters = state.prefs.showNoteLetters,
            showPointer = state.practiceMode,
            hitTick = state.noteTick,
            onBarTap = onBarTap,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StepBubble(number: Int, selected: Boolean, done: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .pointerInput(Unit) { detectTapGestures(onTap = { onClick() }) }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp)
                .shadow(if (selected) 6.dp else 2.dp, CircleShape)
                .clip(CircleShape)
                .background(if (selected) Grape else Color.White)
                .border(2.dp, if (selected) Color.White else Color(0xFFD7DBF5), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number.toFa(),
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = if (selected) Color.White else Ink
            )
        }
        if (done) {
            Text(
                text = "⭐",
                fontSize = 15.sp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 3.dp, y = (-4).dp)
            )
        }
    }
}

@Composable
private fun MiniToggle(emoji: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(if (selected) Sun else Color.White.copy(alpha = 0.85f))
            .border(2.dp, if (selected) Color.White else Color(0xFFD7DBF5), CircleShape)
            .pointerInput(Unit) { detectTapGestures(onTap = { onClick() }) },
        contentAlignment = Alignment.Center
    ) {
        Text(text = emoji, fontSize = 18.sp)
    }
}

@Composable
private fun TrailNote(
    number: Int,
    fill: Color,
    border: Color,
    content: Color,
    isLong: Boolean,
    isActive: Boolean,
    isDone: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isActive) 1.14f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "trailScale"
    )
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .width(if (isLong) 78.dp else 48.dp)
            .height(42.dp)
            .scale(scale)
            .alpha(if (isDone) 0.35f else 1f)
            .shadow(if (isActive) 6.dp else 2.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(lerp(fill, Color.White, 0.28f), fill)))
            .border(if (isActive) 3.dp else 2.dp, if (isActive) Color(0xFFFFF176) else border, shape)
            .pointerInput(Unit) { detectTapGestures(onTap = { onClick() }) },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isDone) "✓" else if (isLong) "${number.toFa()} ••" else number.toFa(),
            color = content,
            fontSize = 15.sp,
            fontWeight = FontWeight.Black
        )
    }
}
