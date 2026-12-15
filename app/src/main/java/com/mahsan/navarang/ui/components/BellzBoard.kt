package com.mahsan.navarang.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.data.model.BellBar
import com.mahsan.navarang.data.model.ColorProfile
import com.mahsan.navarang.data.model.InstrumentSound
import com.mahsan.navarang.data.model.RahaInstrument
import com.mahsan.navarang.ui.theme.RahaRedDark
import com.mahsan.navarang.ui.theme.RahaRedMid
import com.mahsan.navarang.ui.theme.RahaRedTop
import com.mahsan.navarang.ui.theme.RahaRedWall
import com.mahsan.navarang.ui.util.LocalAppLanguage
import com.mahsan.navarang.ui.util.localizedSolfege
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

private fun lighten(c: Color, f: Float): Color = lerp(c, Color.White, f)
private fun darken(c: Color, f: Float): Color = lerp(c, Color.Black, f)

private val LeftFlangePad = 24.dp
private val RightPad = 12.dp
private val BoardPadV = 4.dp
private val LaneHeight = 30.dp
private val BarGap = 4.dp
private val MinBarHeight = 46.dp
private const val BarHeightScale = 0.90f

@Composable
fun BellzBoard(
    colorProfile: ColorProfile,
    highlightedBarId: Int?,
    activeBarIds: Set<Int>?,
    showNoteLetters: Boolean,
    showPointer: Boolean,
    hitTick: Int,
    onBarTap: (BellBar) -> Unit,
    useSolfegeLetters: Boolean = false,
    instrumentSound: InstrumentSound = InstrumentSound.GLOCKENSPIEL,
    wrongTapBarId: Int? = null,
    wrongTapTick: Int = 0,
    modifier: Modifier = Modifier
) {
    val bars = RahaInstrument.bars
    val haptic = LocalHapticFeedback.current
    val lang = LocalAppLanguage.current
    val currentOnBarTap by rememberUpdatedState(onBarTap)
    val currentShowPointer by rememberUpdatedState(showPointer)

    val frameTop: Color
    val frameMid: Color
    val frameDark: Color
    val frameWall: Color
    val flangeLabel: String
    when (instrumentSound) {
        InstrumentSound.GLOCKENSPIEL -> {
            frameTop = RahaRedTop; frameMid = RahaRedMid; frameDark = RahaRedDark; frameWall = RahaRedWall
            flangeLabel = if (colorProfile == ColorProfile.RAHA_2_OCTAVE) "2 Octaves  ·  Raha" else "2 Octaves  ·  NavaRang"
        }
        InstrumentSound.MARIMBA -> {
            frameTop = Color(0xFFD98642); frameMid = Color(0xFFB36224); frameDark = Color(0xFF7D3D10); frameWall = Color(0xFF562809)
            flangeLabel = "Marimba  ·  NavaRang"
        }
        InstrumentSound.MUSIC_BOX -> {
            frameTop = Color(0xFF9C6BFF); frameMid = Color(0xFF7645DB); frameDark = Color(0xFF5228A8); frameWall = Color(0xFF391978)
            flangeLabel = "Music Box  ·  NavaRang"
        }
    }

    val pressedBars = remember { mutableStateListOf<Boolean>().apply { repeat(bars.size) { add(false) } } }
    // Unified per-bar hit trigger counter — NEVER cancelled when another bar highlights!
    val barTriggerTicks = remember { mutableStateListOf<Int>().apply { repeat(bars.size) { add(0) } } }

    LaunchedEffect(highlightedBarId, hitTick) {
        val id = highlightedBarId
        if (id != null && id in bars.indices && !currentShowPointer) {
            barTriggerTicks[id] = barTriggerTicks[id] + 1
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val padL = LeftFlangePad.toPx()
                    val padR = RightPad.toPx()
                    val padV = BoardPadV.toPx()
                    val lane = LaneHeight.toPx()
                    val gap = BarGap.toPx()
                    val minBar = MinBarHeight.toPx()
                    val n = bars.size
                    val areaH = h - 2f * padV - lane
                    val cy = padV + lane + areaH / 2f
                    val colW = (w - padL - padR - gap * (n - 1)) / n

                    fun barH(i: Int): Float = max(areaH * bars[i].heightFraction * BarHeightScale, minBar)

                    val margin = 12.dp.toPx()
                    val topL = cy - barH(0) / 2f - margin
                    val botL = cy + barH(0) / 2f + margin
                    val topR = cy - barH(n - 1) / 2f - margin
                    val botR = cy + barH(n - 1) / 2f + margin
                    val inset = 9.dp.toPx()

                    val body = Path().apply {
                        moveTo(inset, topL + inset); lineTo(w - inset, topR + inset)
                        lineTo(w - inset, botR - inset); lineTo(inset, botL - inset); close()
                    }
                    val shadowPath = Path().apply { addPath(body, Offset(0f, 9.dp.toPx())) }
                    val wallPath = Path().apply { addPath(body, Offset(0f, 5.dp.toPx())) }
                    val innerL = padL - 2.dp.toPx()
                    val innerR = w - padR + 2.dp.toPx()
                    val innerTray = Path().apply {
                        moveTo(innerL, topL + 8.dp.toPx()); lineTo(innerR, topR + 8.dp.toPx())
                        lineTo(innerR, botR - 8.dp.toPx()); lineTo(innerL, botL - 8.dp.toPx()); close()
                    }
                    val bodyBrush = Brush.verticalGradient(listOf(frameTop, frameMid, frameDark), topL, botL)
                    val railBrush = Brush.verticalGradient(listOf(Color(0xFFFFFAF2), Color(0xFFE6D5BE)))
                    val firstX = padL + colW / 2f
                    val lastX = padL + (n - 1) * (colW + gap) + colW / 2f
                    val pinInset = 11.dp.toPx()
                    val flangeX = padL * 0.56f
                    val textSizePx = (areaH * 0.056f).coerceIn(8.dp.toPx(), 12.dp.toPx())
                    val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = android.graphics.Color.argb(120, 45, 10, 10); textSize = textSizePx
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); textAlign = Paint.Align.CENTER
                    }
                    val mainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = android.graphics.Color.argb(210, 255, 240, 232); textSize = textSizePx
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); textAlign = Paint.Align.CENTER
                    }
                    val sepCoords = List(n - 1) { i ->
                        Offset(padL + i * (colW + gap) + colW + gap / 2f, cy + ((barH(i) + barH(i + 1)) / 2f) / 2f - pinInset)
                    }

                    onDrawBehind {
                        drawPath(shadowPath, Color(0x281B2B4B))
                        drawPath(shadowPath, Color(0x1E1B2B4B), style = Stroke(width = inset * 2.2f, join = StrokeJoin.Round))
                        drawPath(wallPath, frameWall)
                        drawPath(wallPath, frameWall, style = Stroke(width = inset * 2f, join = StrokeJoin.Round))
                        drawPath(body, bodyBrush)
                        drawPath(body, bodyBrush, style = Stroke(width = inset * 2f, join = StrokeJoin.Round))
                        drawPath(innerTray, Color(0x2A3B0404))
                        drawLine(Color.White.copy(alpha = 0.42f), Offset(inset * 1.3f, topL + inset * 0.7f), Offset(w - inset * 1.3f, topR + inset * 0.7f), 2.2.dp.toPx(), StrokeCap.Round)
                        drawLine(Color.White.copy(alpha = 0.24f), Offset(inset * 0.8f, topL + inset * 1.6f), Offset(inset * 0.8f, botL - inset * 1.6f), 2.dp.toPx(), StrokeCap.Round)
                        drawIntoCanvas { canvas ->
                            val native = canvas.nativeCanvas
                            native.save(); native.rotate(-90f, flangeX, cy)
                            native.drawText(flangeLabel, flangeX, cy + textSizePx * 0.36f + 1f, shadowPaint)
                            native.drawText(flangeLabel, flangeX, cy + textSizePx * 0.36f, mainPaint)
                            native.restore()
                        }
                        drawLine(railBrush, Offset(firstX, cy - barH(0) / 2f + pinInset), Offset(lastX, cy - barH(n - 1) / 2f + pinInset), 5.5.dp.toPx(), StrokeCap.Round)
                        drawLine(railBrush, Offset(firstX, cy + barH(0) / 2f - pinInset), Offset(lastX, cy + barH(n - 1) / 2f - pinInset), 5.5.dp.toPx(), StrokeCap.Round)
                        sepCoords.forEach { pt -> drawLine(frameTop.copy(alpha = 0.85f), Offset(pt.x, pt.y - 4.dp.toPx()), Offset(pt.x, pt.y + 5.dp.toPx()), 2.dp.toPx(), StrokeCap.Round) }
                    }
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = LeftFlangePad, end = RightPad, top = BoardPadV, bottom = BoardPadV)
                    .pointerInput(Unit) {
                        val activePointers = mutableMapOf<PointerId, Int>()
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                val rowW = size.width.toFloat().coerceAtLeast(1f)
                                val minTouchY = LaneHeight.toPx() * 0.45f
                                event.changes.forEach { change ->
                                    if (change.pressed) {
                                        if (change.position.y >= minTouchY && change.position.x in 0f..rowW) {
                                            val idx = ((change.position.x / rowW) * bars.size).toInt().coerceIn(0, bars.lastIndex)
                                            if (activePointers[change.id] != idx) {
                                                activePointers[change.id] = idx
                                                barTriggerTicks[idx] = barTriggerTicks[idx] + 1
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                currentOnBarTap(bars[idx])
                                            }
                                        } else {
                                            activePointers.remove(change.id)
                                        }
                                        change.consume()
                                    } else {
                                        activePointers.remove(change.id)
                                    }
                                }
                                val heldSet = activePointers.values.toSet()
                                for (i in bars.indices) {
                                    val nowHeld = i in heldSet
                                    if (pressedBars[i] != nowHeld) pressedBars[i] = nowHeld
                                }
                            }
                        }
                    },
                horizontalArrangement = Arrangement.spacedBy(BarGap),
                verticalAlignment = Alignment.CenterVertically
            ) {
                bars.forEachIndexed { idx, bar ->
                    val noteLabel = if (useSolfegeLetters) bar.pitch.localizedSolfege(lang) else bar.pitch.symbol
                    BarView(
                        bar = bar,
                        colorProfile = colorProfile,
                        isTarget = highlightedBarId == bar.id,
                        isDimmed = activeBarIds != null && bar.id !in activeBarIds && highlightedBarId != bar.id,
                        isPressed = pressedBars[idx],
                        triggerTick = barTriggerTicks[idx],
                        isWrongBar = wrongTapBarId == bar.id,
                        wrongTapTick = wrongTapTick,
                        showNoteLetters = showNoteLetters,
                        noteLabel = noteLabel,
                        isSolfege = useSolfegeLetters,
                        showPointer = showPointer,
                        hitTick = hitTick
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.BarView(
    bar: BellBar,
    colorProfile: ColorProfile,
    isTarget: Boolean,
    isDimmed: Boolean,
    isPressed: Boolean,
    triggerTick: Int,
    isWrongBar: Boolean,
    wrongTapTick: Int,
    showNoteLetters: Boolean,
    noteLabel: String,
    isSolfege: Boolean,
    showPointer: Boolean,
    hitTick: Int
) {
    val style = colorProfile.styleFor(bar.pitch)
    val pressScale = animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "barPress"
    )
    val pop = remember { Animatable(1f) }
    val burst = remember { Animatable(0f) }
    val targetBounce = remember { Animatable(1f) }
    val wiggle = remember { Animatable(0f) }

    // Keyed ONLY on this bar's own triggerTick + parallel launch + guaranteed finally cleanup!
    // Fixes the frozen burst ring & stuck-shrunk bar bug permanently!
    LaunchedEffect(triggerTick) {
        if (triggerTick > 0) {
            try {
                coroutineScope {
                    launch {
                        burst.snapTo(0.001f)
                        burst.animateTo(1f, tween(450))
                        burst.snapTo(0f)
                    }
                    launch {
                        pop.snapTo(0.89f)
                        pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
                    }
                }
            } finally {
                burst.snapTo(0f)
                pop.snapTo(1f)
            }
        }
    }

    // Gentle inviting attention pop in Practice Mode (always resets cleanly in finally!)
    LaunchedEffect(isTarget, hitTick) {
        if (isTarget && showPointer) {
            try {
                targetBounce.snapTo(1.06f)
                targetBounce.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
            } finally {
                targetBounce.snapTo(1f)
            }
        }
    }

    // Playful gentle horizontal wiggle on wrong tap (always resets cleanly!)
    LaunchedEffect(isWrongBar, wrongTapTick) {
        if (isWrongBar && wrongTapTick > 0) {
            try {
                wiggle.snapTo(0f)
                wiggle.animateTo(1f, tween(320))
            } finally {
                wiggle.snapTo(0f)
            }
        }
    }

    val effectiveFill = if (isDimmed) lerp(style.fill, Color(0xFFFFFBF2), 0.74f) else style.fill
    val effectiveBorder = if (isDimmed) Color(0xFFD5DCE8) else style.border
    val effectiveContent = if (isDimmed) Color(0xFF7B8BA6) else style.content
    val shape = RoundedCornerShape(11.dp)

    Column(modifier = Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.fillMaxWidth().height(LaneHeight), contentAlignment = Alignment.BottomCenter) {
            if (isTarget && showPointer) RahaMalletPointer()
        }
        BoxWithConstraints(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            val barHeight: Dp = (maxHeight * (bar.heightFraction * BarHeightScale)).coerceAtLeast(MinBarHeight)
            if (isTarget) TargetLiquidGlow(barHeight = barHeight, barColor = style.fill)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight)
                    .graphicsLayer {
                        val s = pressScale.value * pop.value * targetBounce.value
                        scaleX = s
                        scaleY = s
                        val wVal = wiggle.value
                        if (wVal > 0f && wVal < 1f) {
                            val damp = 1f - wVal
                            translationX = sin(wVal * 4f * PI.toFloat()) * 4.5.dp.toPx() * damp
                            rotationZ = sin(wVal * 4f * PI.toFloat()) * 3.5f * damp
                        }
                    }
                    .clip(shape)
                    .drawWithCache {
                        val barGradient = if (isDimmed) {
                            Brush.horizontalGradient(
                                0f to Color(0xFFF6F4EE),
                                0.35f to lighten(effectiveFill, 0.25f),
                                1f to Color(0xFFE7E5DF)
                            )
                        } else {
                            Brush.horizontalGradient(
                                0f to darken(effectiveFill, 0.08f),
                                0.26f to lighten(effectiveFill, 0.26f),
                                0.56f to effectiveFill,
                                0.88f to lighten(effectiveFill, 0.12f),
                                1f to darken(effectiveFill, 0.18f)
                            )
                        }
                        val bottomBevelH = 4.dp.toPx()
                        val bottomBevelCol = darken(effectiveFill, if (isDimmed) 0.10f else 0.28f)
                        val rCorner = CornerRadius(11.dp.toPx())
                        onDrawBehind {
                            drawRect(barGradient)
                            // Tactile solid bottom edge bevel (zero RenderNode shadow overhead!)
                            drawRect(bottomBevelCol, Offset(0f, size.height - bottomBevelH), Size(size.width, bottomBevelH))
                            drawRoundRect(
                                Color.White.copy(alpha = if (isDimmed) 0.35f else 0.42f),
                                Offset(3.dp.toPx(), 2.dp.toPx()),
                                Size(size.width - 6.dp.toPx(), 8.dp.toPx()),
                                rCorner
                            )
                            val bVal = burst.value
                            val flashAlpha = if (isPressed) 0.42f else if (bVal in 0.001f..0.42f) (0.42f - bVal) else 0f
                            if (flashAlpha > 0f) drawRect(Color.White.copy(alpha = flashAlpha))
                        }
                    }
                    .then(
                        if (isTarget) {
                            Modifier.border(3.dp, Color(0xFFFFD54F), shape)
                        } else {
                            Modifier.border(1.6.dp, if (isDimmed) effectiveBorder else Color.White.copy(alpha = 0.78f), shape)
                        }
                    )
            ) {
                // Crisp vertical glossy specular bar
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 15.dp, start = 3.dp)
                        .width(3.dp)
                        .fillMaxHeight(0.50f)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = if (isPressed) 0.85f else if (isDimmed) 0.35f else 0.48f))
                )
                RahaRedPin(dimmed = isDimmed, modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp))
                RahaRedPin(dimmed = isDimmed, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 7.dp))
                if (showNoteLetters) {
                    Box(modifier = Modifier.align(Alignment.Center)) {
                        if (!isDimmed) {
                            Text(
                                text = noteLabel,
                                modifier = Modifier.offset(x = 0.5.dp, y = 1.dp),
                                color = Color.Black.copy(alpha = 0.25f),
                                fontSize = if (isSolfege) 11.sp else 13.5.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = noteLabel,
                            color = effectiveContent.copy(alpha = 0.96f),
                            fontSize = if (isSolfege) 11.sp else 13.5.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1
                        )
                    }
                }
            }
            if (isTarget) TargetFloatingNotes()
            TapLiquidBurst(burstProgress = { burst.value }, color = lighten(style.fill, 0.32f))
        }
    }
}

@Composable
private fun RahaRedPin(dimmed: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(8.5.dp)
            .drawWithCache {
                val c = Offset(size.width / 2f, size.height / 2f)
                val r = size.minDimension / 2f
                val a = if (dimmed) 0.55f else 1f
                val pinBrush = Brush.radialGradient(
                    listOf(Color(0xFFFF8A80).copy(alpha = a), Color(0xFFE52521).copy(alpha = a), Color(0xFF8B0D0D).copy(alpha = a)),
                    center = Offset(c.x - r * 0.28f, c.y - r * 0.28f),
                    radius = r * 1.3f
                )
                val shadowOffset = Offset(c.x, c.y + 0.8.dp.toPx())
                val shineOffset = Offset(c.x - r * 0.26f, c.y - r * 0.26f)
                onDrawBehind {
                    drawCircle(Color.Black.copy(alpha = 0.22f * a), r * 1.04f, shadowOffset)
                    drawCircle(pinBrush, r * 0.92f, c)
                    drawCircle(Color.White.copy(alpha = 0.85f * a), r * 0.28f, shineOffset)
                }
            }
    )
}

@Composable
private fun BoxScope.TapLiquidBurst(burstProgress: () -> Float, color: Color) {
    Canvas(modifier = Modifier.align(Alignment.Center).size(110.dp)) {
        val progress = burstProgress()
        if (progress <= 0f || progress >= 1f) return@Canvas
        val c = center
        val ease = 1f - (1f - progress) * (1f - progress)
        val fade = (1f - progress).coerceIn(0f, 1f)

        drawCircle(Color.White.copy(alpha = 0.88f * fade), 8.dp.toPx() + 38.dp.toPx() * ease, c, style = Stroke(width = 3.dp.toPx() * fade))
        drawCircle(color.copy(alpha = 0.72f * fade), 5.dp.toPx() + 25.dp.toPx() * ease, c, style = Stroke(width = 2.dp.toPx() * fade))

        for (k in 0 until 8) {
            val angle = k * (2f * PI.toFloat() / 8f) + 0.3f
            val r = 10.dp.toPx() + 36.dp.toPx() * ease
            val px = c.x + cos(angle) * r
            val py = c.y + sin(angle) * r
            val dotR = (if (k % 2 == 0) 4.dp.toPx() else 2.4.dp.toPx()) * (1f - progress * 0.45f)
            val col = if (k % 2 == 0) Color(0xFFFFF59D).copy(alpha = fade) else color.copy(alpha = fade)
            drawCircle(col, dotR, Offset(px, py))
        }

        val noteY = c.y - 12.dp.toPx() - 34.dp.toPx() * ease
        val noteX = c.x + sin(progress * 5f) * 4.dp.toPx()
        val noteCol = Color(0xFFFFF59D).copy(alpha = fade * 0.95f)
        drawCircle(noteCol, 3.5.dp.toPx(), Offset(noteX, noteY))
        drawLine(noteCol, Offset(noteX + 2.8.dp.toPx(), noteY), Offset(noteX + 2.8.dp.toPx(), noteY - 10.dp.toPx()), 2.dp.toPx(), StrokeCap.Round)
        drawLine(noteCol, Offset(noteX + 2.8.dp.toPx(), noteY - 10.dp.toPx()), Offset(noteX + 7.2.dp.toPx(), noteY - 7.dp.toPx()), 2.2.dp.toPx(), StrokeCap.Round)
    }
}

@Composable
private fun BoxScope.TargetLiquidGlow(barHeight: Dp, barColor: Color) {
    val phaseState = LocalAmbientPhase.current
    Box(
        modifier = Modifier
            .align(Alignment.Center)
            .fillMaxWidth()
            .height(barHeight + 11.dp)
            .graphicsLayer {
                val pulse = 0.5f + 0.5f * sin(phaseState.value * 4f * PI.toFloat())
                val sc = 1.04f + pulse * 0.10f
                scaleX = sc
                scaleY = sc
                alpha = 0.48f + pulse * 0.48f
            }
            .clip(RoundedCornerShape(15.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFCA28), lighten(barColor, 0.45f))))
    )
}

@Composable
private fun BoxScope.TargetFloatingNotes() {
    val phaseState = LocalAmbientPhase.current
    Canvas(modifier = Modifier.align(Alignment.Center).size(width = 40.dp, height = 72.dp)) {
        val p = (phaseState.value * 2f) % 1f
        val fade = sin(p * PI.toFloat()).coerceIn(0f, 1f)
        val cx = size.width / 2f
        val y = size.height * 0.65f - p * size.height * 0.55f
        val x = cx + sin(p * 6.283f) * 4.dp.toPx()
        val col = Color(0xFFFFF59D).copy(alpha = fade * 0.95f)
        drawCircle(col, 3.5.dp.toPx(), Offset(x, y))
        drawLine(col, Offset(x + 2.8.dp.toPx(), y), Offset(x + 2.8.dp.toPx(), y - 11.dp.toPx()), 2.dp.toPx(), StrokeCap.Round)
        drawLine(col, Offset(x + 2.8.dp.toPx(), y - 11.dp.toPx()), Offset(x + 7.5.dp.toPx(), y - 8.dp.toPx()), 2.2.dp.toPx(), StrokeCap.Round)
    }
}

@Composable
private fun RahaMalletPointer() {
    val phaseState = LocalAmbientPhase.current
    Box(
        modifier = Modifier
            .size(width = 40.dp, height = 30.dp)
            .graphicsLayer {
                val wave = sin(phaseState.value * 6f * PI.toFloat())
                val down = 0.5f + 0.5f * wave
                transformOrigin = TransformOrigin(0.95f, 0.15f)
                rotationZ = -18f + down * 24f
                translationY = down * 3.dp.toPx()
            }
            .drawWithCache {
                val w = size.width
                val h = size.height
                val head = Offset(w * 0.44f, h * 0.70f)
                val stickBrush = Brush.linearGradient(listOf(Color(0xFFD5E1F0), Color.White))
                val headBrush = Brush.radialGradient(
                    listOf(Color(0xFFFFD180), Color(0xFFFF6E1A), Color(0xFFC43B00)),
                    center = Offset(head.x - 2.5.dp.toPx(), head.y - 2.5.dp.toPx()),
                    radius = 10.dp.toPx()
                )
                onDrawBehind {
                    drawCircle(Color(0x44A03000), 8.5.dp.toPx(), Offset(head.x, head.y + 1.8.dp.toPx()))
                    drawLine(stickBrush, Offset(w * 0.96f, h * 0.08f), Offset(head.x + 2.dp.toPx(), head.y - 1.dp.toPx()), 4.2.dp.toPx(), StrokeCap.Round)
                    drawCircle(headBrush, 8.2.dp.toPx(), head)
                    drawCircle(Color.White.copy(alpha = 0.84f), 2.6.dp.toPx(), Offset(head.x - 2.6.dp.toPx(), head.y - 2.6.dp.toPx()))
                }
            }
    )
}
