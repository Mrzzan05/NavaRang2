package com.mahsan.navarang.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.mahsan.navarang.data.model.BellBar
import com.mahsan.navarang.data.model.ColorProfile
import com.mahsan.navarang.data.model.Pitch
import com.mahsan.navarang.data.model.SongNote
import com.mahsan.navarang.ui.theme.Ink
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun StaffNoteStrip(
    notes: List<SongNote>,
    listState: LazyListState,
    profile: ColorProfile,
    octaveShift: Int,
    activeNoteIndex: Int?,
    practiceMode: Boolean,
    practiceNoteIndex: Int,
    resolveBar: (String, Int, Int) -> BellBar?,
    onNoteTap: (BellBar) -> Unit,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(modifier = modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) { drawFiveStaffLines() }
            Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Canvas(modifier = Modifier.width(34.dp).fillMaxHeight()) { drawTrebleClef() }
                LazyRow(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentPadding = PaddingValues(end = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    itemsIndexed(notes) { idx, songNote ->
                        val bar = resolveBar(songNote.pitch, songNote.octave, octaveShift)
                        val pitch = bar?.pitch ?: Pitch.fromSymbol(songNote.pitch) ?: Pitch.C
                        val staffStep = bar?.staffStep ?: ((songNote.octave - 1) * 7 + pitch.diatonicIndex)
                        val style = profile.styleFor(pitch)
                        StaffNoteCell(
                            staffStep = staffStep,
                            beats = songNote.beats,
                            fillColor = style.fill,
                            borderColor = style.border,
                            isActive = activeNoteIndex == idx,
                            isDone = practiceMode && idx < practiceNoteIndex,
                            onClick = { bar?.let(onNoteTap) }
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.staffMetrics(): Pair<Float, Float> {
    val lineSpacing = (size.height * 0.125f).coerceIn(4.2.dp.toPx(), 7.2.dp.toPx())
    return (size.height * 0.76f) to lineSpacing
}

private fun DrawScope.stepToY(staffStep: Int): Float {
    val (bottomLineY, lineSpacing) = staffMetrics()
    return bottomLineY - (staffStep - 2) * (lineSpacing * 0.5f)
}

private fun DrawScope.drawFiveStaffLines() {
    val (bottomLineY, lineSpacing) = staffMetrics()
    val lineColor = Ink.copy(alpha = 0.28f)
    for (i in 0..4) {
        val y = bottomLineY - i * lineSpacing
        drawLine(lineColor, Offset(10.dp.toPx(), y), Offset(size.width - 10.dp.toPx(), y), 1.1.dp.toPx(), StrokeCap.Round)
    }
}

private fun DrawScope.drawTrebleClef() {
    val (bottomLineY, lineSpacing) = staffMetrics()
    val gLineY = bottomLineY - lineSpacing
    val cx = size.width * 0.54f
    val clefColor = Ink.copy(alpha = 0.78f)
    val path = Path().apply {
        moveTo(cx + 1.dp.toPx(), bottomLineY - lineSpacing * 4.5f)
        cubicTo(cx + 7.dp.toPx(), bottomLineY - lineSpacing * 3.6f, cx - 7.dp.toPx(), bottomLineY - lineSpacing * 2.1f, cx - 6.dp.toPx(), gLineY + lineSpacing * 0.25f)
        cubicTo(cx - 6.dp.toPx(), bottomLineY + lineSpacing * 0.45f, cx + 7.5.dp.toPx(), bottomLineY + lineSpacing * 0.35f, cx + 7.dp.toPx(), gLineY - lineSpacing * 0.15f)
        cubicTo(cx + 6.5.dp.toPx(), gLineY - lineSpacing * 0.95f, cx - 2.dp.toPx(), gLineY - lineSpacing * 0.75f, cx - 1.5.dp.toPx(), gLineY + lineSpacing * 0.10f)
    }
    drawPath(path, clefColor, style = Stroke(width = 2.1.dp.toPx(), cap = StrokeCap.Round))
    drawLine(clefColor, Offset(cx + 0.5.dp.toPx(), bottomLineY - lineSpacing * 4.4f), Offset(cx - 1.dp.toPx(), bottomLineY + lineSpacing * 1.15f), 1.9.dp.toPx(), StrokeCap.Round)
    drawCircle(clefColor, 2.2.dp.toPx(), Offset(cx - 3.dp.toPx(), bottomLineY + lineSpacing * 1.15f))
}

@Composable
private fun StaffNoteCell(
    staffStep: Int,
    beats: Double,
    fillColor: Color,
    borderColor: Color,
    isActive: Boolean,
    isDone: Boolean,
    onClick: () -> Unit
) {
    val currentOnClick by rememberUpdatedState(onClick)
    val phaseState = LocalAmbientPhase.current
    val cellWidth = when {
        beats >= 3.0 -> 48.dp
        beats >= 2.0 -> 42.dp
        beats < 1.0 -> 34.dp
        else -> 38.dp
    }
    Canvas(
        modifier = Modifier
            .width(cellWidth)
            .fillMaxHeight()
            .pointerInput(Unit) { detectTapGestures(onTap = { currentOnClick() }) }
    ) {
        val (_, lineSpacing) = staffMetrics()
        val cy = stepToY(staffStep).coerceIn(size.height * 0.12f, size.height * 0.88f)
        val cx = size.width * 0.50f
        val alpha = if (isDone) 0.34f else 1f
        val headRx = (lineSpacing * 0.62f).coerceIn(4.2.dp.toPx(), 6.8.dp.toPx())
        val headRy = headRx * 0.74f

        if (isActive) {
            val pulse = 1f + 0.14f * (0.5f + 0.5f * sin(phaseState.value * 4f * PI.toFloat()))
            drawCircle(Color(0x66FFD54F), headRx * 2.15f * pulse, Offset(cx, cy))
            drawCircle(Color(0xFFFFCA28), headRx * 1.45f * pulse, Offset(cx, cy), style = Stroke(width = 2.dp.toPx()))
        }

        val ledgerW = headRx * 1.55f
        val ledgerColor = Ink.copy(alpha = 0.55f * alpha)
        if (staffStep <= 0) {
            val ly = stepToY(0).coerceIn(size.height * 0.12f, size.height * 0.88f)
            drawLine(ledgerColor, Offset(cx - ledgerW, ly), Offset(cx + ledgerW, ly), 1.4.dp.toPx(), StrokeCap.Round)
        }
        if (staffStep >= 12) {
            val ly = stepToY(12).coerceIn(size.height * 0.12f, size.height * 0.88f)
            drawLine(ledgerColor, Offset(cx - ledgerW, ly), Offset(cx + ledgerW, ly), 1.4.dp.toPx(), StrokeCap.Round)
        }
        if (staffStep >= 14) {
            val ly = stepToY(14).coerceIn(size.height * 0.12f, size.height * 0.88f)
            drawLine(ledgerColor, Offset(cx - ledgerW, ly), Offset(cx + ledgerW, ly), 1.4.dp.toPx(), StrokeCap.Round)
        }

        val isWhole = beats >= 4.0
        val isHollow = beats >= 2.0
        val isDotted = beats == 0.75 || beats == 1.5 || beats == 3.0
        val isEighth = beats < 1.0
        val stemDown = staffStep >= 6

        if (!isWhole) {
            val stemLen = lineSpacing * 2.65f
            val stemX = if (stemDown) cx - headRx * 0.85f else cx + headRx * 0.85f
            val stemEndY = if (stemDown) cy + stemLen else cy - stemLen
            drawLine(borderColor.copy(alpha = alpha), Offset(stemX, cy), Offset(stemX, stemEndY), 2.dp.toPx(), StrokeCap.Round)
            if (isEighth) {
                val flagDir = if (stemDown) -1f else 1f
                val flag = Path().apply {
                    moveTo(stemX, stemEndY)
                    cubicTo(
                        stemX + 6.5.dp.toPx(), stemEndY + 2.5.dp.toPx() * flagDir,
                        stemX + 8.dp.toPx(), stemEndY + 8.dp.toPx() * flagDir,
                        stemX + 3.dp.toPx(), stemEndY + 11.dp.toPx() * flagDir
                    )
                }
                drawPath(flag, borderColor.copy(alpha = alpha), style = Stroke(width = 2.1.dp.toPx(), cap = StrokeCap.Round))
            }
        }

        rotate(-18f, Offset(cx, cy)) {
            if (isHollow) {
                drawOval(Color.White.copy(alpha = 0.92f * alpha), Offset(cx - headRx, cy - headRy), Size(headRx * 2f, headRy * 2f))
                drawOval(fillColor.copy(alpha = alpha), Offset(cx - headRx, cy - headRy), Size(headRx * 2f, headRy * 2f), style = Stroke(width = 2.6.dp.toPx()))
            } else {
                drawOval(fillColor.copy(alpha = alpha), Offset(cx - headRx, cy - headRy), Size(headRx * 2f, headRy * 2f))
                drawOval(borderColor.copy(alpha = alpha), Offset(cx - headRx, cy - headRy), Size(headRx * 2f, headRy * 2f), style = Stroke(width = 1.2.dp.toPx()))
                drawCircle(Color.White.copy(alpha = 0.65f * alpha), headRy * 0.28f, Offset(cx - headRx * 0.30f, cy - headRy * 0.25f))
            }
        }
        if (isDotted) drawCircle(borderColor.copy(alpha = alpha), 2.dp.toPx(), Offset(cx + headRx + 4.dp.toPx(), cy - 1.dp.toPx()))
    }
}
