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
import androidx.compose.foundation.layout.PaddingValues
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
import com.mahsan.navarang.ui.theme.InkSoft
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

    val expectedPracticePitch = if (state.practiceMode) {
        step.notes.getOrNull(state.practiceNoteIndex)?.let { Pitch.fromSymbol(it.pitch) }
    } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // ---------- Row A: Home, Title, Step Selector Pill, Primary Actions ----------
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RoundEmojiButton(emoji = "🏠", size = 40.dp, onClick = onBack)

            Text(
                text = "${song.emoji} ${song.title}",
                modifier = Modifier.weight(1f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Distinct frosted pill tray for Steps (separated from Note Trail!)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.78f))
                    .border(1.dp, Color(0xFFD7DBF5), RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "مرحله:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkSoft
                )
                song.steps.forEachIndexed { idx, s ->
                    StepBubble(
                        number = s.id,
                        selected = idx == state.currentStepIndex,
                        done = "${song.id}:${s.id}" in state.prefs.completedSteps,
                        onClick = { onSelectStep(idx) }
                    )
                }
            }

            if (state.isPlayingDemo) {
                ChunkyButton(
                    label = "وایسا",
                    emoji = "⏹️",
                    face = Coral,
                    edge = CoralEdge,
                    height = 40.dp,
                    fontSize = 13.sp,
                    onClick = onToggleDemo
                )
            } else {
                ChunkyButton(
                    label = "گوش بده",
                    emoji = "🎧",
                    face = Mint,
                    edge = MintEdge,
                    height = 40.dp,
                    fontSize = 13.sp,
                    onClick = onToggleDemo
                )
            }

            if (state.practiceMode) {
                ChunkyButton(
                    label = "تمام",
                    emoji = "✋",
                    face = Coral,
                    edge = CoralEdge,
                    height = 40.dp,
                    fontSize = 13.sp,
                    onClick = onExitPractice
                )
            } else {
                ChunkyButton(
                    label = "نوبت منه!",
                    emoji = "🎯",
                    face = Sun,
                    edge = SunEdge,
                    contentColor = Ink,
                    height = 40.dp,
                    fontSize = 13.sp,
                    onClick = onStartPractice
                )
            }
        }

        // ---------- Row B: Dedicated Note Trail Card + Speed/Octave Controls ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val listState = rememberLazyListState()
            LaunchedEffect(state.activeNoteIndex, state.currentStepIndex) {
                val idx = state.activeNoteIndex
                if (idx != null) {
                    listState.animateScrollToItem((idx - 2).coerceAtLeast(0))
                } else {
                    listState.scrollToItem(0)
                }
            }

            // Frosted rounded tray keeps note pills neatly framed with zero harsh clipping
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.86f))
                    .border(1.5.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.CenterStart
            ) {
                LazyRow(
                    state = listState,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 10.dp),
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
            }

            // Speed & Octave grouped cleanly on the left
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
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

        // ---------- Row C: Compact Coach / Hint Pill ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(if (state.practiceMode) Color(0xFFFFF3C4) else Color.White.copy(alpha = 0.85f))
                .border(
                    1.dp,
                    if (state.practiceMode) Color(0xFFF59E0B).copy(alpha = 0.45f) else Color(0xFFE2E8F0),
                    RoundedCornerShape(50)
                )
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = "🐥", fontSize = 15.sp)
                if (state.practiceMode && expectedPracticePitch != null) {
                    val cStyle = profile.styleFor(expectedPracticePitch)
                    Text(
                        text = state.practiceFeedback ?: "حالا روی این رنگ بزن:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF8A5A00),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(cStyle.fill)
                            .padding(horizontal = 10.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = cStyle.nameFa,
                            color = cStyle.content,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                } else {
                    Text(
                        text = "${step.title} — ${step.hint}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (state.practiceMode) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${(state.practiceNoteIndex + 1).toFa()} از ${step.notes.size.toFa()}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF8A5A00)
                )
            }
        }

        // ---------- Interactive Raha Bellz ----------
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
            .size(34.dp)
            .pointerInput(Unit) { detectTapGestures(onTap = { onClick() }) }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(1.dp)
                .shadow(if (selected) 4.dp else 1.dp, CircleShape)
                .clip(CircleShape)
                .background(if (selected) Grape else Color.White)
                .border(1.5.dp, if (selected) Color.White else Color(0xFFD7DBF5), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number.toFa(),
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                color = if (selected) Color.White else Ink
            )
        }
        if (done) {
            Text(
                text = "⭐",
                fontSize = 12.sp,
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
            .size(36.dp)
            .clip(CircleShape)
            .background(if (selected) Sun else Color.White.copy(alpha = 0.9f))
            .border(2.dp, if (selected) Color.White else Color(0xFFD7DBF5), CircleShape)
            .pointerInput(Unit) { detectTapGestures(onTap = { onClick() }) },
        contentAlignment = Alignment.Center
    ) {
        Text(text = emoji, fontSize = 16.sp)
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
        targetValue = if (isActive) 1.10f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "trailScale"
    )
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = Modifier
            .width(if (isLong) 68.dp else 40.dp)
            .height(34.dp)
            .scale(scale)
            .alpha(if (isDone) 0.34f else 1f)
            .shadow(if (isActive) 5.dp else 2.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(lerp(fill, Color.White, 0.25f), fill)))
            .border(if (isActive) 3.dp else 1.5.dp, if (isActive) Color(0xFFFFEB3B) else border, shape)
            .pointerInput(Unit) { detectTapGestures(onTap = { onClick() }) },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isDone) "✓" else if (isLong) "${number.toFa()} ••" else number.toFa(),
            color = content,
            fontSize = 13.sp,
            fontWeight = FontWeight.Black
        )
    }
}
