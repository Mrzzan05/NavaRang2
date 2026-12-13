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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import com.mahsan.navarang.ui.components.GlossyStarIcon
import com.mahsan.navarang.ui.components.KidChip
import com.mahsan.navarang.ui.components.LiquidGlassSurface
import com.mahsan.navarang.ui.components.LiquidHomeButton
import com.mahsan.navarang.ui.components.ListeningHeadphoneMascot
import com.mahsan.navarang.ui.components.MalletTapIcon
import com.mahsan.navarang.ui.components.OctaveBellIcon
import com.mahsan.navarang.ui.components.RedFlagIcon
import com.mahsan.navarang.ui.components.SongMascotIcon
import com.mahsan.navarang.ui.components.SparkleCoachIcon
import com.mahsan.navarang.ui.components.SpeedAnimalIcon
import com.mahsan.navarang.ui.theme.Coral
import com.mahsan.navarang.ui.theme.CoralEdge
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
            .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // ---------- Row A: Cottage Home, Mascot Song Ribbon, Star Stage Selector, Primary Actions ----------
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LiquidHomeButton(onClick = onBack, size = 44.dp, showLabel = true)

            // Song mascot + glossy pastel title ribbon
            LiquidGlassSurface(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                shape = RoundedCornerShape(50),
                elevation = 6.dp,
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFE6F4FF))))
                            .border(1.5.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        SongMascotIcon(songId = song.id, modifier = Modifier.size(30.dp), animated = true)
                    }
                    Text(
                        text = song.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Stage Selector: active stage inside a glowing 3D golden Star, others as Liquid Glass orbs
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                song.steps.forEachIndexed { idx, s ->
                    StepStarBubble(
                        number = s.id,
                        selected = idx == state.currentStepIndex,
                        done = "${song.id}:${s.id}" in state.prefs.completedSteps,
                        onClick = { onSelectStep(idx) }
                    )
                }
            }

            // Listen / Stop Demo Button
            if (state.isPlayingDemo) {
                ChunkyButton(
                    label = "وایسا",
                    icon = Icons.Rounded.Stop,
                    face = Coral,
                    edge = CoralEdge,
                    height = 40.dp,
                    fontSize = 13.sp,
                    onClick = onToggleDemo
                )
            } else {
                ChunkyButton(
                    label = "گوش بده",
                    iconContent = {
                        ListeningHeadphoneMascot(
                            isPlaying = false,
                            modifier = Modifier.size(26.dp)
                        )
                    },
                    face = Mint,
                    edge = MintEdge,
                    height = 40.dp,
                    fontSize = 13.sp,
                    onClick = onToggleDemo
                )
            }

            // Practice / Finish Button
            if (state.practiceMode) {
                ChunkyButton(
                    label = "پایان",
                    iconContent = { RedFlagIcon(modifier = Modifier.size(22.dp)) },
                    face = Coral,
                    edge = CoralEdge,
                    height = 40.dp,
                    fontSize = 13.sp,
                    onClick = onExitPractice
                )
            } else {
                ChunkyButton(
                    label = "نوبت منه!",
                    iconContent = { MalletTapIcon(modifier = Modifier.size(24.dp)) },
                    face = Sun,
                    edge = SunEdge,
                    contentColor = WarmBrown,
                    height = 40.dp,
                    fontSize = 13.sp,
                    onClick = onStartPractice
                )
            }
        }

        // ---------- Row B: Liquid Glass Cylindrical Note Tube + Speed Animals + Octave Bell ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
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

            // Cylindrical translucent Liquid Glass Tube framing the glossy numbered note beads
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .shadow(6.dp, RoundedCornerShape(23.dp), ambientColor = Color(0x301B5FA8), spotColor = Color(0x301B5FA8))
                    .clip(RoundedCornerShape(23.dp))
                    .background(
                        Brush.verticalGradient(
                            0f to Color(0xCCFFFFFF),
                            0.28f to Color(0x66D6EEFF),
                            0.72f to Color(0x88EBF7FF),
                            1f to Color(0xCCFFFFFF)
                        )
                    )
                    .drawBehind {
                        // Top tubular specular highlight line
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.82f), Color.Transparent)
                            ),
                            topLeft = Offset(10.dp.toPx(), 2.dp.toPx()),
                            size = Size(size.width - 20.dp.toPx(), size.height * 0.28f),
                            cornerRadius = CornerRadius(12.dp.toPx())
                        )
                        // Subtle cylindrical glass end-rings on left & right
                        val ringColor = Color.White.copy(alpha = 0.72f)
                        drawLine(ringColor, Offset(7.dp.toPx(), 4.dp.toPx()), Offset(7.dp.toPx(), size.height - 4.dp.toPx()), 2.dp.toPx())
                        drawLine(ringColor, Offset(size.width - 7.dp.toPx(), 4.dp.toPx()), Offset(size.width - 7.dp.toPx(), size.height - 4.dp.toPx()), 2.dp.toPx())
                    }
                    .border(
                        1.5.dp,
                        Brush.verticalGradient(listOf(Color.White, Color(0x99A8D4FF), Color.White)),
                        RoundedCornerShape(23.dp)
                    ),
                contentAlignment = Alignment.CenterStart
            ) {
                LazyRow(
                    state = listState,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    itemsIndexed(step.notes) { idx, songNote ->
                        val pitch = Pitch.fromSymbol(songNote.pitch) ?: Pitch.C
                        val style = profile.styleFor(pitch)
                        TrailNoteBead(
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

            // Custom animated Speed Animal glass tiles + Octave Bell glass pill
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlaySpeed.entries.forEach { sp ->
                    SpeedAnimalToggle(
                        speed = sp,
                        selected = state.speed == sp,
                        onClick = { onSetSpeed(sp) }
                    )
                }
                KidChip(
                    label = if (state.octaveShift == 0) "بزرگ‌ها" else "کوچولوها",
                    selected = state.octaveShift != 0,
                    selectedColor = Ocean,
                    height = 38.dp,
                    leadingIcon = {
                        OctaveBellIcon(
                            isHigh = state.octaveShift != 0,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = onToggleOctave
                )
            }
        }

        // ---------- Row C: Luminous Golden Liquid Glass Coach Bar ----------
        val coachTint = if (state.practiceMode) Color(0xFFFFD55E) else null
        LiquidGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
            shape = RoundedCornerShape(50),
            tint = coachTint,
            elevation = if (state.practiceMode) 7.dp else 4.dp,
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SparkleCoachIcon(modifier = Modifier.size(19.dp))
                    if (state.practiceMode && expectedPracticePitch != null) {
                        val cStyle = profile.styleFor(expectedPracticePitch)
                        Text(
                            text = state.practiceFeedback ?: "روی تیغه‌ی درخشان بزن!",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = WarmBrown,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        // Glossy colored candy badge showing the target color name
                        Box(
                            modifier = Modifier
                                .shadow(3.dp, RoundedCornerShape(50), ambientColor = cStyle.border, spotColor = cStyle.border)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(lerp(cStyle.fill, Color.White, 0.25f), cStyle.fill, cStyle.border)
                                    )
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(50))
                                .padding(horizontal = 11.dp, vertical = 1.dp)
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
                            fontWeight = FontWeight.ExtraBold,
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
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = WarmBrown
                    )
                }
            }
        }

        // ---------- Authentic Raha 2-Octave Liquid Glass Bellz ----------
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

/**
 * Active stage renders as a plump glowing golden 3D Star ("مرحله ۱"),
 * while inactive stages render as translucent Liquid Glass numbered orbs.
 */
@Composable
private fun StepStarBubble(number: Int, selected: Boolean, done: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "stepScale"
    )
    if (selected) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .scale(scale)
                .pointerInput(Unit) { detectTapGestures(onTap = { onClick() }) },
            contentAlignment = Alignment.Center
        ) {
            GlossyStarIcon(filled = true, animated = true, modifier = Modifier.fillMaxSize())
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.offset(y = 1.dp)
            ) {
                Text(
                    text = number.toFa(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = WarmBrown,
                    lineHeight = 13.sp
                )
                Text(
                    text = "مرحله",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = WarmBrown,
                    lineHeight = 8.sp
                )
            }
        }
    } else {
        Box(
            modifier = Modifier
                .size(34.dp)
                .pointerInput(Unit) { detectTapGestures(onTap = { onClick() }) }
        ) {
            LiquidGlassSurface(
                modifier = Modifier.fillMaxSize(),
                shape = CircleShape,
                elevation = 4.dp
            ) {
                Text(
                    text = number.toFa(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Ink
                )
            }
            if (done) {
                GlossyStarIcon(
                    filled = true,
                    modifier = Modifier
                        .size(14.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 3.dp, y = (-3).dp)
                )
            }
        }
    }
}

@Composable
private fun SpeedAnimalToggle(speed: PlaySpeed, selected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "speedScale"
    )
    LiquidGlassSurface(
        modifier = Modifier
            .scale(scale)
            .size(38.dp)
            .pointerInput(Unit) { detectTapGestures(onTap = { onClick() }) },
        shape = RoundedCornerShape(13.dp),
        tint = if (selected) Sun else null,
        elevation = if (selected) 7.dp else 4.dp
    ) {
        SpeedAnimalIcon(
            speed = speed,
            animated = selected,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
private fun TrailNoteBead(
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
        targetValue = if (isActive) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "trailBeadScale"
    )
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .width(if (isLong) 64.dp else 36.dp)
            .height(34.dp)
            .scale(scale)
            .alpha(if (isDone) 0.36f else 1f)
            .shadow(
                elevation = if (isActive) 8.dp else 3.dp,
                shape = shape,
                ambientColor = if (isActive) Color(0xFFFFD54F) else border,
                spotColor = if (isActive) Color(0xFFFFB300) else border
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    0f to lerp(fill, Color.White, 0.44f),
                    0.45f to fill,
                    1f to lerp(fill, Color.Black, 0.16f)
                )
            )
            .drawBehind {
                // Glossy marble specular oval near the top
                drawOval(
                    color = Color.White.copy(alpha = 0.50f),
                    topLeft = Offset(size.width * 0.22f, 3.dp.toPx()),
                    size = Size(size.width * 0.56f, size.height * 0.28f)
                )
            }
            .border(
                width = if (isActive) 2.8.dp else 1.5.dp,
                color = if (isActive) Color(0xFFFFF59D) else Color.White.copy(alpha = 0.80f),
                shape = shape
            )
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
