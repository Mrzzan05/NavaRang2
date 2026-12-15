package com.mahsan.navarang.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.data.model.BellBar
import com.mahsan.navarang.data.model.Pitch
import com.mahsan.navarang.data.repository.NotationMode
import com.mahsan.navarang.ui.components.AnimatedSoundWaveIcon
import com.mahsan.navarang.ui.components.BellzBoard
import com.mahsan.navarang.ui.components.ChunkyButton
import com.mahsan.navarang.ui.components.CoachMood
import com.mahsan.navarang.ui.components.ConcertCrownIcon
import com.mahsan.navarang.ui.components.GlossyStarIcon
import com.mahsan.navarang.ui.components.KidChip
import com.mahsan.navarang.ui.components.LiquidGlassSurface
import com.mahsan.navarang.ui.components.LiquidHomeButton
import com.mahsan.navarang.ui.components.LiquidSegmentItem
import com.mahsan.navarang.ui.components.LiquidSegmentedControl
import com.mahsan.navarang.ui.components.ListeningHeadphoneMascot
import com.mahsan.navarang.ui.components.MalletTapIcon
import com.mahsan.navarang.ui.components.MusicalStarCoachMascot
import com.mahsan.navarang.ui.components.NotationModeIcon
import com.mahsan.navarang.ui.components.OctaveSizeBarsIcon
import com.mahsan.navarang.ui.components.RedFlagIcon
import com.mahsan.navarang.ui.components.SongMascotIcon
import com.mahsan.navarang.ui.components.SpeedAnimalIcon
import com.mahsan.navarang.ui.components.StaffNoteStrip
import com.mahsan.navarang.ui.theme.Coral
import com.mahsan.navarang.ui.theme.CoralEdge
import com.mahsan.navarang.ui.theme.Grape
import com.mahsan.navarang.ui.theme.Ink
import com.mahsan.navarang.ui.theme.Mint
import com.mahsan.navarang.ui.theme.MintEdge
import com.mahsan.navarang.ui.theme.Ocean
import com.mahsan.navarang.ui.theme.Sun
import com.mahsan.navarang.ui.theme.SunEdge
import com.mahsan.navarang.ui.theme.WarmBrown
import com.mahsan.navarang.ui.util.toFa
import com.mahsan.navarang.viewmodel.NavaRangUiState
import com.mahsan.navarang.viewmodel.PlaySpeed
import kotlinx.coroutines.delay

@Composable
fun PlayScreen(
    state: NavaRangUiState,
    resolveBar: (String, Int, Int) -> BellBar?,
    onBack: () -> Unit,
    onSelectStep: (Int) -> Unit,
    onSelectConcert: () -> Unit,
    onSetNotationMode: (NotationMode) -> Unit,
    onToggleDemo: () -> Unit,
    onStartPractice: () -> Unit,
    onExitPractice: () -> Unit,
    onSetSpeed: (PlaySpeed) -> Unit,
    onToggleOctave: () -> Unit,
    onPreviewBar: (BellBar) -> Unit,
    onBarTap: (BellBar) -> Unit
) {
    val song = state.currentSong ?: return
    val step = song.steps.getOrNull(state.currentStepIndex)
    val notes = remember(song, state.currentStepIndex, state.isConcertMode) { state.activeSongNotes() }
    val activeBarIds = remember(notes, state.octaveShift) { notes.mapNotNull { resolveBar(it.pitch, it.octave, state.octaveShift)?.id }.toSet() }
    val canShiftOctave = remember(song, state.currentStepIndex, state.isConcertMode) { state.canShiftOctave() }
    val profile = state.prefs.colorProfile
    val notationMode = state.prefs.notationMode

    val expectedPracticePitch = if (state.practiceMode) notes.getOrNull(state.practiceNoteIndex)?.let { Pitch.fromSymbol(it.pitch) } else null

    // Expressive temporary mood for the Star Coach mascot!
    var transientMood by remember { mutableStateOf<CoachMood?>(null) }
    LaunchedEffect(state.rightTapTick) {
        if (state.rightTapTick > 0) {
            transientMood = CoachMood.CHEERING
            delay(650L)
            transientMood = null
        }
    }
    LaunchedEffect(state.wrongTapTick) {
        if (state.wrongTapTick > 0) {
            transientMood = CoachMood.GENTLE_NUDGE
            delay(800L)
            transientMood = null
        }
    }
    val coachMood = transientMood ?: when {
        state.isPlayingDemo -> CoachMood.LISTENING
        else -> CoachMood.IDLE
    }

    // Visual-first icon-led notation selector (4–6yo understands Candy Dots vs Musical Note vs 5-line Staff immediately!)
    val notationSegments = remember {
        listOf(
            LiquidSegmentItem(NotationMode.COLORS.id, "", Ocean) { sel -> NotationModeIcon(NotationMode.COLORS, sel, Modifier.size(22.dp)) },
            LiquidSegmentItem(NotationMode.SOLFEGE.id, "", Grape) { sel -> NotationModeIcon(NotationMode.SOLFEGE, sel, Modifier.size(22.dp)) },
            LiquidSegmentItem(NotationMode.STAFF.id, "", Mint) { sel -> NotationModeIcon(NotationMode.STAFF, sel, Modifier.size(22.dp)) }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxWidth < 680.dp

        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            // Row 1: Home + Song Mascot Pill + Step Stars + Listen + Practice!
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                LiquidHomeButton(onClick = onBack, size = 42.dp, showLabel = false)

                LiquidGlassSurface(modifier = Modifier.weight(1f).height(42.dp), shape = RoundedCornerShape(50), elevation = 6.dp, contentAlignment = Alignment.CenterStart) {
                    Row(modifier = Modifier.fillMaxSize().padding(horizontal = 7.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SongMascotIcon(songId = song.id, modifier = Modifier.size(34.dp), animated = true)
                        Text(
                            text = song.title,
                            fontSize = if (compact) 13.5.sp else 14.5.sp,
                            fontWeight = FontWeight.Black,
                            color = Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (state.isConcertMode) {
                            ConcertCrownIcon(animated = true, modifier = Modifier.size(22.dp))
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    song.steps.forEachIndexed { idx, s ->
                        StepStarBubble(
                            number = s.id,
                            selected = !state.isConcertMode && idx == state.currentStepIndex,
                            done = "${song.id}:${s.id}" in state.prefs.completedSteps,
                            onClick = { onSelectStep(idx) }
                        )
                    }
                    ConcertStageBubble(state.isConcertMode, "concert:${song.id}" in state.prefs.completedSteps, onSelectConcert)
                }

                if (state.isPlayingDemo) {
                    ChunkyButton(
                        label = if (compact) "" else "وایسا",
                        face = Coral,
                        edge = CoralEdge,
                        iconContent = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                AnimatedSoundWaveIcon(Color.White, active = true, modifier = Modifier.size(20.dp))
                                androidx.compose.material3.Icon(Icons.Rounded.Stop, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        },
                        height = 40.dp,
                        fontSize = 13.sp,
                        horizontalPadding = if (compact) 10.dp else 12.dp,
                        onClick = onToggleDemo
                    )
                } else {
                    ChunkyButton(
                        label = if (compact) "بشنو" else "گوش بده",
                        face = Mint,
                        edge = MintEdge,
                        iconContent = { ListeningHeadphoneMascot(Modifier.size(26.dp), isPlaying = true) },
                        height = 40.dp,
                        fontSize = 13.sp,
                        horizontalPadding = if (compact) 10.dp else 12.dp,
                        onClick = onToggleDemo
                    )
                }

                if (state.practiceMode) {
                    ChunkyButton(
                        label = if (compact) "" else "پایان",
                        face = Coral,
                        edge = CoralEdge,
                        iconContent = { RedFlagIcon(Modifier.size(23.dp)) },
                        height = 40.dp,
                        fontSize = 13.sp,
                        horizontalPadding = if (compact) 10.dp else 12.dp,
                        onClick = onExitPractice
                    )
                } else {
                    ChunkyButton(
                        label = if (compact) "بزن!" else "نوبت منه!",
                        face = Sun,
                        edge = SunEdge,
                        iconContent = { MalletTapIcon(Modifier.size(25.dp)) },
                        contentColor = WarmBrown,
                        height = 40.dp,
                        fontSize = 13.sp,
                        pulsing = !state.isPlayingDemo,
                        horizontalPadding = if (compact) 10.dp else 12.dp,
                        onClick = onStartPractice
                    )
                }
            }

            // Row 2: Visual Note Strip + Icon Notation Mode + Speed Animals + Octave Size Toggle
            val stripHeight = if (notationMode == NotationMode.STAFF) 56.dp else 44.dp
            Row(modifier = Modifier.fillMaxWidth().height(stripHeight), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val listState = rememberLazyListState()
                LaunchedEffect(state.activeNoteIndex, state.currentStepIndex, state.isConcertMode, notationMode) {
                    val idx = state.activeNoteIndex
                    if (idx != null) listState.animateScrollToItem((idx - 2).coerceAtLeast(0)) else listState.scrollToItem(0)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .shadow(6.dp, RoundedCornerShape(24.dp), ambientColor = Color(0x301B5FA8), spotColor = Color(0x301B5FA8))
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.verticalGradient(0f to Color(0xD6FFFFFF), 0.28f to Color(0x78DCF1FF), 0.72f to Color(0x9AEFF8FF), 1f to Color(0xD6FFFFFF)))
                        .drawWithCache {
                            val glossBrush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.82f), Color.Transparent))
                            val ringColor = Color.White.copy(alpha = 0.72f)
                            onDrawBehind {
                                drawRoundRect(glossBrush, Offset(10.dp.toPx(), 2.dp.toPx()), Size(size.width - 20.dp.toPx(), size.height * 0.26f), CornerRadius(12.dp.toPx()))
                                drawLine(ringColor, Offset(7.dp.toPx(), 4.dp.toPx()), Offset(7.dp.toPx(), size.height - 4.dp.toPx()), 2.dp.toPx())
                                drawLine(ringColor, Offset(size.width - 7.dp.toPx(), 4.dp.toPx()), Offset(size.width - 7.dp.toPx(), size.height - 4.dp.toPx()), 2.dp.toPx())
                            }
                        }
                        .border(1.5.dp, Brush.verticalGradient(listOf(Color.White, Color(0x99A8D4FF), Color.White)), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (notationMode == NotationMode.STAFF) {
                        StaffNoteStrip(notes, listState, profile, state.octaveShift, state.activeNoteIndex, state.practiceMode, state.practiceNoteIndex, resolveBar, onPreviewBar)
                    } else {
                        LazyRow(
                            state = listState,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            itemsIndexed(notes) { idx, songNote ->
                                val bar = resolveBar(songNote.pitch, songNote.octave, state.octaveShift)
                                val pitch = bar?.pitch ?: Pitch.fromSymbol(songNote.pitch) ?: Pitch.C
                                val style = profile.styleFor(pitch)
                                val beadLabel = if (notationMode == NotationMode.SOLFEGE) {
                                    if (state.prefs.useSolfegeNames) pitch.solfegeFa else pitch.symbol
                                } else (idx + 1).toFa()
                                val isHighRow = (bar?.octave ?: songNote.octave) >= 2
                                TrailNoteBead(
                                    label = beadLabel,
                                    fill = style.fill,
                                    border = style.border,
                                    content = style.content,
                                    isLong = songNote.beats >= 2.0,
                                    isHighOctave = isHighRow,
                                    isActive = state.activeNoteIndex == idx,
                                    isDone = state.practiceMode && idx < state.practiceNoteIndex,
                                    onClick = { bar?.let(onPreviewBar) }
                                )
                            }
                        }
                    }
                }

                LiquidSegmentedControl(
                    items = notationSegments,
                    selectedKey = notationMode.id,
                    onSelect = { onSetNotationMode(NotationMode.fromId(it)) },
                    modifier = Modifier.width(114.dp),
                    height = 38.dp
                )

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    PlaySpeed.entries.forEach { sp -> SpeedAnimalToggle(sp, state.speed == sp) { onSetSpeed(sp) } }
                    if (canShiftOctave || state.octaveShift != 0) {
                        KidChip(
                            label = if (compact) "" else if (state.octaveShift == 0) "بزرگ" else "کوچیک",
                            selected = state.octaveShift != 0,
                            selectedColor = Ocean,
                            height = 38.dp,
                            leadingIcon = { OctaveSizeBarsIcon(state.octaveShift != 0, Modifier.size(21.dp)) },
                            onClick = onToggleOctave
                        )
                    }
                }
            }

            // Row 3: Visual-First Animated Star Coach & Target Color / Progress Bar!
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth().height(34.dp),
                shape = RoundedCornerShape(50),
                tint = if (state.practiceMode) Color(0xFFFFD55E) else null,
                elevation = if (state.practiceMode) 7.dp else 4.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        MusicalStarCoachMascot(mood = coachMood, modifier = Modifier.size(26.dp))
                        if (state.practiceMode && expectedPracticePitch != null) {
                            val cStyle = profile.styleFor(expectedPracticePitch)
                            // Big joyful target color pill — kids instantly match the exact color!
                            Box(
                                modifier = Modifier
                                    .shadow(4.dp, RoundedCornerShape(50), ambientColor = cStyle.border, spotColor = cStyle.border)
                                    .clip(RoundedCornerShape(50))
                                    .background(Brush.verticalGradient(listOf(lerp(cStyle.fill, Color.White, 0.25f), cStyle.fill, cStyle.border)))
                                    .border(1.4.dp, Color.White.copy(alpha = 0.92f), RoundedCornerShape(50))
                                    .padding(horizontal = 11.dp, vertical = 2.dp)
                            ) {
                                val badgeLabel = if (notationMode != NotationMode.COLORS) {
                                    "${cStyle.nameFa} · ${if (state.prefs.useSolfegeNames) expectedPracticePitch.solfegeFa else expectedPracticePitch.symbol}"
                                } else cStyle.nameFa
                                Text(badgeLabel, color = cStyle.content, fontSize = 12.sp, fontWeight = FontWeight.Black)
                            }
                            Text(
                                text = state.practiceFeedback ?: "روی تیغه‌ی درخشان بزن!",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = WarmBrown,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else if (state.isConcertMode) {
                            ConcertCrownIcon(animated = true, modifier = Modifier.size(19.dp))
                            Text(
                                text = "کنسرت کامل · ${notes.size.toFa()} نت",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else if (step != null) {
                            // Dynamic color-dot preview (always matches active ColorProfile & readable by 4–6yo kids!)
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                                notes.take(7).forEach { n ->
                                    val p = Pitch.fromSymbol(n.pitch) ?: Pitch.C
                                    val c = profile.styleFor(p).fill
                                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(c).border(0.9.dp, Color.White, CircleShape))
                                }
                            }
                            Text(
                                text = step.title,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (state.practiceMode && notes.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        // Visual filling progress bar + count
                        val progressFraction = (state.practiceNoteIndex.toFloat() / notes.size.toFloat()).coerceIn(0f, 1f)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .width(if (compact) 54.dp else 76.dp)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.65f))
                                    .border(1.dp, Color.White, RoundedCornerShape(50))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(progressFraction.coerceAtLeast(0.08f))
                                        .clip(RoundedCornerShape(50))
                                        .background(Brush.horizontalGradient(listOf(Mint, Ocean)))
                                )
                            }
                            Text(
                                text = "${(state.practiceNoteIndex + 1).toFa()}/${notes.size.toFa()}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = WarmBrown
                            )
                        }
                    }
                }
            }

            BellzBoard(
                colorProfile = profile,
                highlightedBarId = state.highlightedBarId,
                activeBarIds = activeBarIds,
                showNoteLetters = state.prefs.showNoteLetters || notationMode != NotationMode.COLORS,
                useSolfegeLetters = state.prefs.useSolfegeNames,
                showPointer = state.practiceMode,
                hitTick = state.noteTick,
                onBarTap = onBarTap,
                wrongTapBarId = state.wrongTapBarId,
                wrongTapTick = state.wrongTapTick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StepStarBubble(number: Int, selected: Boolean, done: Boolean, onClick: () -> Unit) {
    val currentOnClick by rememberUpdatedState(onClick)
    val scale = animateFloatAsState(if (selected) 1.07f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "stepScale")
    if (selected) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
                .pointerInput(Unit) { detectTapGestures(onTap = { currentOnClick() }) },
            contentAlignment = Alignment.Center
        ) {
            GlossyStarIcon(filled = true, animated = true, modifier = Modifier.fillMaxSize())
            Text(text = number.toFa(), fontSize = 14.sp, fontWeight = FontWeight.Black, color = WarmBrown, modifier = Modifier.offset(y = 1.dp))
        }
    } else {
        Box(modifier = Modifier.size(33.dp).pointerInput(Unit) { detectTapGestures(onTap = { currentOnClick() }) }) {
            LiquidGlassSurface(modifier = Modifier.fillMaxSize(), shape = CircleShape, elevation = 4.dp) {
                Text(number.toFa(), fontSize = 12.5.sp, fontWeight = FontWeight.Black, color = Ink)
            }
            if (done) GlossyStarIcon(filled = true, modifier = Modifier.size(14.dp).align(Alignment.TopEnd).offset(x = 3.dp, y = (-3).dp))
        }
    }
}

@Composable
private fun ConcertStageBubble(selected: Boolean, done: Boolean, onClick: () -> Unit) {
    val currentOnClick by rememberUpdatedState(onClick)
    val scale = animateFloatAsState(if (selected) 1.08f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "concertScale")
    Box(
        modifier = Modifier
            .size(if (selected) 41.dp else 35.dp)
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .pointerInput(Unit) { detectTapGestures(onTap = { currentOnClick() }) }
    ) {
        LiquidGlassSurface(
            modifier = Modifier.fillMaxSize(),
            shape = CircleShape,
            tint = if (selected) Sun else if (done) Color(0xFFFFE58F) else null,
            elevation = if (selected) 8.dp else 4.dp
        ) {
            ConcertCrownIcon(animated = selected, modifier = Modifier.size(if (selected) 27.dp else 22.dp))
        }
    }
}

@Composable
private fun SpeedAnimalToggle(speed: PlaySpeed, selected: Boolean, onClick: () -> Unit) {
    val currentOnClick by rememberUpdatedState(onClick)
    val scale = animateFloatAsState(if (selected) 1.07f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "speedScale")
    LiquidGlassSurface(
        modifier = Modifier
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .size(36.dp)
            .pointerInput(Unit) { detectTapGestures(onTap = { currentOnClick() }) },
        shape = RoundedCornerShape(12.dp),
        tint = if (selected) Sun else null,
        elevation = if (selected) 7.dp else 4.dp
    ) {
        SpeedAnimalIcon(speed = speed, animated = selected, modifier = Modifier.size(28.dp))
    }
}

@Composable
private fun TrailNoteBead(
    label: String,
    fill: Color,
    border: Color,
    content: Color,
    isLong: Boolean,
    isHighOctave: Boolean,
    isActive: Boolean,
    isDone: Boolean,
    onClick: () -> Unit
) {
    val currentOnClick by rememberUpdatedState(onClick)
    val scale = animateFloatAsState(if (isActive) 1.13f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "trailBeadScale")
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .width(if (isLong) 62.dp else 38.dp)
            .height(33.dp)
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .alpha(if (isDone) 0.36f else 1f)
            .shadow(if (isActive) 8.dp else 3.dp, shape, ambientColor = if (isActive) Color(0xFFFFD54F) else border, spotColor = if (isActive) Color(0xFFFFB300) else border)
            .clip(shape)
            .background(Brush.verticalGradient(0f to lerp(fill, Color.White, 0.44f), 0.45f to fill, 1f to lerp(fill, Color.Black, 0.16f)))
            .drawWithCache {
                onDrawBehind {
                    drawOval(Color.White.copy(alpha = 0.50f), Offset(size.width * 0.22f, 3.dp.toPx()), Size(size.width * 0.56f, size.height * 0.28f))
                }
            }
            .border(if (isActive) 2.8.dp else 1.4.dp, if (isActive) Color(0xFFFFF59D) else Color.White.copy(alpha = 0.82f), shape)
            .pointerInput(Unit) { detectTapGestures(onTap = { currentOnClick() }) },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isDone) "✓" else if (isLong) "$label ••" else label,
            color = content,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Black,
            maxLines = 1
        )
        if (isHighOctave && !isDone) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 2.dp)
                    .size(4.5.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFF59D))
            )
        }
    }
}
