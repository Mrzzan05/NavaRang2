package com.mahsan.navarang.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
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
import com.mahsan.navarang.data.model.RahaInstrument
import com.mahsan.navarang.ui.theme.RahaRedDark
import com.mahsan.navarang.ui.theme.RahaRedMid
import com.mahsan.navarang.ui.theme.RahaRedTop
import com.mahsan.navarang.ui.theme.RahaRedWall
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

private fun lighten(c: Color, f: Float): Color = lerp(c, Color.White, f)
private fun darken(c: Color, f: Float): Color = lerp(c, Color.Black, f)

private val LeftFlangePad = 24.dp
private val RightPad = 12.dp
private val BoardPadV = 6.dp
private val LaneHeight = 30.dp
private val BarGap = 4.dp
private val MinBarHeight = 46.dp
private const val BarHeightScale = 0.89f

/**
 * Interactive Raha 2-octave bellz in Liquid Glass style, closely modelled on the real instrument:
 * - Sculpted 3D glossy red trapezoid body with vertical "2 Octaves · Raha" embossing on the left flange.
 * - Twin pale-cream support rails & molded red separator ribs underneath the bars.
 * - 15 translucent liquid-glass jelly bars with glossy specular streaks, micro-bubbles, and red 3D pins.
 * - Physically left-to-right even while the app UI is RTL.
 * - Multi-touch friendly: immediate spring bounce, water-glass ripple rings, sparkles & rising music note.
 */
@Composable
fun BellzBoard(
    colorProfile: ColorProfile,
    highlightedBarId: Int?,
    activeBarIds: Set<Int>?,
    showNoteLetters: Boolean,
    showPointer: Boolean,
    hitTick: Int,
    onBarTap: (BellBar) -> Unit,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(modifier = modifier.fillMaxWidth()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawRahaInstrumentBody(RahaInstrument.bars)
            }
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = LeftFlangePad,
                        end = RightPad,
                        top = BoardPadV,
                        bottom = BoardPadV
                    ),
                horizontalArrangement = Arrangement.spacedBy(BarGap),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RahaInstrument.bars.forEach { bar ->
                    BarView(
                        bar = bar,
                        colorProfile = colorProfile,
                        isTarget = highlightedBarId == bar.id,
                        isDimmed = activeBarIds != null && bar.id !in activeBarIds && highlightedBarId != bar.id,
                        showNoteLetters = showNoteLetters,
                        showPointer = showPointer,
                        hitTick = hitTick,
                        onBarTap = onBarTap
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawRahaInstrumentBody(bars: List<BellBar>) {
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

    fun barHeight(i: Int): Float = max(areaH * bars[i].heightFraction * BarHeightScale, minBar)

    val margin = 12.dp.toPx()
    val topL = cy - barHeight(0) / 2f - margin
    val botL = cy + barHeight(0) / 2f + margin
    val topR = cy - barHeight(n - 1) / 2f - margin
    val botR = cy + barHeight(n - 1) / 2f + margin

    val inset = 9.dp.toPx()
    val body = Path().apply {
        moveTo(inset, topL + inset)
        lineTo(w - inset, topR + inset)
        lineTo(w - inset, botR - inset)
        lineTo(inset, botL - inset)
        close()
    }

    // Soft grounded ambient shadow
    val shadowPath = Path().apply { addPath(body, Offset(0f, 8.dp.toPx())) }
    drawPath(shadowPath, color = Color(0x301B2B4B))
    drawPath(shadowPath, color = Color(0x221B2B4B), style = Stroke(width = inset * 2.2f, join = StrokeJoin.Round))

    // 3D lower red plastic wall thickness
    val wallPath = Path().apply { addPath(body, Offset(0f, 4.5.dp.toPx())) }
    drawPath(wallPath, color = RahaRedWall)
    drawPath(wallPath, color = RahaRedWall, style = Stroke(width = inset * 2f, join = StrokeJoin.Round))

    // Main glossy red Raha body face
    val bodyBrush = Brush.verticalGradient(
        colors = listOf(RahaRedTop, RahaRedMid, RahaRedDark),
        startY = topL,
        endY = botL
    )
    drawPath(body, brush = bodyBrush)
    drawPath(body, brush = bodyBrush, style = Stroke(width = inset * 2f, join = StrokeJoin.Round))

    // Darker recessed interior tray behind bars
    val innerL = padL - 2.dp.toPx()
    val innerR = w - padR + 2.dp.toPx()
    val innerTray = Path().apply {
        moveTo(innerL, topL + 8.dp.toPx())
        lineTo(innerR, topR + 8.dp.toPx())
        lineTo(innerR, botR - 8.dp.toPx())
        lineTo(innerL, botL - 8.dp.toPx())
        close()
    }
    drawPath(innerTray, color = Color(0x285A0606))

    // Specular plastic gloss edges
    drawLine(
        color = Color.White.copy(alpha = 0.42f),
        start = Offset(inset * 1.3f, topL + inset * 0.7f),
        end = Offset(w - inset * 1.3f, topR + inset * 0.7f),
        strokeWidth = 2.2.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color.White.copy(alpha = 0.25f),
        start = Offset(inset * 0.8f, topL + inset * 1.6f),
        end = Offset(inset * 0.8f, botL - inset * 1.6f),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round
    )

    // Embossed vertical "2 Octaves · Raha" lettering on the left red flange
    drawIntoCanvas { canvas ->
        val native = canvas.nativeCanvas
        val flangeX = padL * 0.56f
        val textSizePx = (areaH * 0.056f).coerceIn(8.dp.toPx(), 12.dp.toPx())
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(120, 95, 8, 8)
            textSize = textSizePx
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val mainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(190, 255, 224, 218)
            textSize = textSizePx
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        native.save()
        native.rotate(-90f, flangeX, cy)
        native.drawText("2 Octaves  ·  Raha", flangeX, cy + textSizePx * 0.36f + 1f, shadowPaint)
        native.drawText("2 Octaves  ·  Raha", flangeX, cy + textSizePx * 0.36f, mainPaint)
        native.restore()
    }

    // Twin pale cream support rails running behind the pins
    val firstX = padL + colW / 2f
    val lastX = padL + (n - 1) * (colW + gap) + colW / 2f
    val pinInset = 11.dp.toPx()
    val railBrush = Brush.verticalGradient(listOf(Color(0xFFFFF8EE), Color(0xFFE7D8C3)))
    drawLine(
        brush = railBrush,
        start = Offset(firstX, cy - barHeight(0) / 2f + pinInset),
        end = Offset(lastX, cy - barHeight(n - 1) / 2f + pinInset),
        strokeWidth = 5.5.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        brush = railBrush,
        start = Offset(firstX, cy + barHeight(0) / 2f - pinInset),
        end = Offset(lastX, cy + barHeight(n - 1) / 2f - pinInset),
        strokeWidth = 5.5.dp.toPx(),
        cap = StrokeCap.Round
    )

    // Molded red separator pegs between bars along the lower rail
    for (i in 0 until n - 1) {
        val midX = padL + i * (colW + gap) + colW + gap / 2f
        val avgH = (barHeight(i) + barHeight(i + 1)) / 2f
        val railY = cy + avgH / 2f - pinInset
        drawLine(
            color = RahaRedTop.copy(alpha = 0.85f),
            start = Offset(midX, railY - 4.dp.toPx()),
            end = Offset(midX, railY + 5.dp.toPx()),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun RowScope.BarView(
    bar: BellBar,
    colorProfile: ColorProfile,
    isTarget: Boolean,
    isDimmed: Boolean,
    showNoteLetters: Boolean,
    showPointer: Boolean,
    hitTick: Int,
    onBarTap: (BellBar) -> Unit
) {
    val style = colorProfile.styleFor(bar.pitch)
    val haptic = LocalHapticFeedback.current
    var pressed by remember { mutableStateOf(false) }
    var burstId by remember { mutableIntStateOf(0) }

    val barAlpha by animateFloatAsState(
        targetValue = if (isDimmed) 0.34f else 1f,
        label = "barAlpha"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "barPress"
    )
    val pop = remember { Animatable(1f) }
    LaunchedEffect(isTarget, hitTick) {
        if (isTarget) {
            if (!showPointer) burstId++
            pop.snapTo(0.90f)
            pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
    }
    val burst = remember { Animatable(0f) }
    LaunchedEffect(burstId) {
        if (burstId > 0) {
            burst.snapTo(0.001f)
            burst.animateTo(1f, tween(560))
        }
    }

    val shape = RoundedCornerShape(11.dp)

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(LaneHeight),
            contentAlignment = Alignment.BottomCenter
        ) {
            if (isTarget && showPointer) {
                RahaMalletPointer()
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            val barHeight: Dp = (maxHeight * (bar.heightFraction * BarHeightScale)).coerceAtLeast(MinBarHeight)

            if (isTarget) {
                TargetLiquidGlow(barHeight = barHeight, barColor = style.fill)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight)
                    .scale(pressScale * pop.value)
                    .alpha(barAlpha)
                    .shadow(
                        elevation = if (pressed || isDimmed) 2.dp else if (isTarget) 12.dp else 7.dp,
                        shape = shape,
                        ambientColor = if (isTarget) Color(0xFFFFD54F) else style.border,
                        spotColor = if (isTarget) Color(0xFFFFB300) else style.border
                    )
                    .clip(shape)
                    .background(
                        Brush.horizontalGradient(
                            0f to darken(style.fill, 0.10f).copy(alpha = 0.90f),
                            0.24f to lighten(style.fill, 0.36f).copy(alpha = 0.86f),
                            0.55f to style.fill.copy(alpha = 0.88f),
                            0.85f to lighten(style.fill, 0.16f).copy(alpha = 0.88f),
                            1f to darken(style.fill, 0.22f).copy(alpha = 0.94f)
                        )
                    )
                    .drawBehind {
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.56f),
                                    Color.White.copy(alpha = 0.06f),
                                    Color.Transparent,
                                    lighten(style.fill, 0.45f).copy(alpha = 0.40f)
                                )
                            ),
                            cornerRadius = CornerRadius(11.dp.toPx())
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.34f),
                            radius = 2.2.dp.toPx(),
                            center = Offset(size.width * 0.72f, size.height * 0.34f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.28f),
                            radius = 1.4.dp.toPx(),
                            center = Offset(size.width * 0.30f, size.height * 0.64f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.25f),
                            radius = 1.8.dp.toPx(),
                            center = Offset(size.width * 0.68f, size.height * 0.72f)
                        )
                        val flashAlpha = if (pressed) 0.42f else if (burst.value in 0.001f..0.45f) (0.45f - burst.value) else 0f
                        if (flashAlpha > 0f) {
                            drawRect(Color.White.copy(alpha = flashAlpha))
                        }
                    }
                    .then(
                        if (isTarget) {
                            Modifier.border(
                                3.dp,
                                Brush.verticalGradient(listOf(Color(0xFFFFFDE7), Color(0xFFFFD54F), Color(0xFFFFA000))),
                                shape
                            )
                        } else {
                            Modifier.border(
                                1.5.dp,
                                Brush.linearGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.92f),
                                        lighten(style.fill, 0.45f).copy(alpha = 0.55f),
                                        style.border.copy(alpha = 0.85f)
                                    )
                                ),
                                shape
                            )
                        }
                    )
                    .pointerInput(bar.id) {
                        detectTapGestures(
                            onPress = {
                                pressed = true
                                burstId++
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onBarTap(bar)
                                tryAwaitRelease()
                                pressed = false
                            }
                        )
                    }
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 17.dp, start = 3.dp)
                        .width(3.dp)
                        .fillMaxHeight(0.54f)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = if (pressed) 0.85f else 0.58f),
                                    Color.White.copy(alpha = 0.08f)
                                )
                            )
                        )
                )

                RahaRedPin(modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp))
                RahaRedPin(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp))

                if (showNoteLetters) {
                    Box(modifier = Modifier.align(Alignment.Center)) {
                        Text(
                            text = bar.pitch.symbol,
                            modifier = Modifier.offset(x = 0.5.dp, y = 1.dp),
                            color = Color.Black.copy(alpha = 0.25f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = bar.pitch.symbol,
                            color = style.content.copy(alpha = 0.95f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            if (isTarget) {
                TargetFloatingNotes()
            }

            TapLiquidBurst(progress = burst.value, color = lighten(style.fill, 0.35f))
        }
    }
}

@Composable
private fun RahaRedPin(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(9.dp)) {
        val c = center
        val r = size.minDimension / 2f
        drawCircle(color = Color.Black.copy(alpha = 0.28f), radius = r * 1.05f, center = Offset(c.x, c.y + 0.8.dp.toPx()))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFF8A80), Color(0xFFE52521), Color(0xFF8B0D0D)),
                center = Offset(c.x - r * 0.28f, c.y - r * 0.28f),
                radius = r * 1.3f
            ),
            radius = r * 0.92f,
            center = c
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = r * 0.28f,
            center = Offset(c.x - r * 0.26f, c.y - r * 0.26f)
        )
    }
}

@Composable
private fun BoxScope.TapLiquidBurst(progress: Float, color: Color) {
    if (progress <= 0f || progress >= 1f) return
    Canvas(
        modifier = Modifier
            .align(Alignment.Center)
            .size(112.dp)
    ) {
        val c = center
        val ease = 1f - (1f - progress) * (1f - progress)
        val fade = (1f - progress).coerceIn(0f, 1f)

        drawCircle(
            color = Color.White.copy(alpha = 0.85f * fade),
            radius = 8.dp.toPx() + 40.dp.toPx() * ease,
            center = c,
            style = Stroke(width = 3.dp.toPx() * fade)
        )
        drawCircle(
            color = color.copy(alpha = 0.70f * fade),
            radius = 5.dp.toPx() + 26.dp.toPx() * ease,
            center = c,
            style = Stroke(width = 2.dp.toPx() * fade)
        )
        for (k in 0 until 8) {
            val angle = k * (2f * PI.toFloat() / 8f) + 0.3f
            val r = 10.dp.toPx() + 38.dp.toPx() * ease
            val pt = Offset(c.x + cos(angle) * r, c.y + sin(angle) * r)
            val dotR = (if (k % 2 == 0) 4.dp.toPx() else 2.5.dp.toPx()) * (1f - progress * 0.45f)
            drawCircle(
                color = if (k % 2 == 0) Color(0xFFFFF59D).copy(alpha = fade) else color.copy(alpha = fade),
                radius = dotR,
                center = pt
            )
        }
    }
}

@Composable
private fun BoxScope.TargetLiquidGlow(barHeight: Dp, barColor: Color) {
    val transition = rememberInfiniteTransition(label = "targetLiquidGlow")
    val glow by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glowAlpha"
    )
    val expand by transition.animateFloat(
        initialValue = 1.04f,
        targetValue = 1.13f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glowScale"
    )
    Box(
        modifier = Modifier
            .align(Alignment.Center)
            .fillMaxWidth()
            .height(barHeight + 10.dp)
            .scale(expand)
            .clip(RoundedCornerShape(15.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFFFFF59D).copy(alpha = glow),
                        Color(0xFFFFCA28).copy(alpha = glow * 0.85f),
                        lighten(barColor, 0.5f).copy(alpha = glow * 0.75f)
                    )
                )
            )
    )
}

@Composable
private fun BoxScope.TargetFloatingNotes() {
    val transition = rememberInfiniteTransition(label = "targetNotes")
    val p by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "noteRise"
    )
    Canvas(
        modifier = Modifier
            .align(Alignment.Center)
            .size(width = 40.dp, height = 72.dp)
    ) {
        val fade = sin(p * PI.toFloat()).coerceIn(0f, 1f)
        val cx = size.width / 2f
        val y = size.height * 0.65f - p * size.height * 0.55f
        val x = cx + sin(p * 6.283f) * 4.dp.toPx()

        val col = Color(0xFFFFF59D).copy(alpha = fade * 0.95f)
        drawCircle(col, radius = 3.5.dp.toPx(), center = Offset(x, y))
        drawLine(col, Offset(x + 2.8.dp.toPx(), y), Offset(x + 2.8.dp.toPx(), y - 11.dp.toPx()), 2.dp.toPx(), StrokeCap.Round)
        drawLine(col, Offset(x + 2.8.dp.toPx(), y - 11.dp.toPx()), Offset(x + 7.5.dp.toPx(), y - 8.dp.toPx()), 2.2.dp.toPx(), StrokeCap.Round)

        val p2 = (p + 0.5f) % 1f
        val fade2 = sin(p2 * PI.toFloat()).coerceIn(0f, 1f)
        val y2 = size.height * 0.72f - p2 * size.height * 0.52f
        val x2 = cx - 6.dp.toPx() + cos(p2 * 6.283f) * 3.dp.toPx()
        drawCircle(Color.White.copy(alpha = fade2 * 0.9f), radius = 2.4.dp.toPx(), center = Offset(x2, y2))
    }
}

@Composable
private fun RahaMalletPointer() {
    val transition = rememberInfiniteTransition(label = "rahaMallet")
    val tap by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(430, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "malletTap"
    )
    Canvas(
        modifier = Modifier
            .size(width = 36.dp, height = 30.dp)
            .offset(y = (tap * 4.5f).dp)
    ) {
        val w = size.width
        val h = size.height
        drawCircle(
            color = Color(0x44A03000),
            radius = 8.5.dp.toPx(),
            center = Offset(w * 0.48f, h * 0.78f)
        )
        drawLine(
            brush = Brush.linearGradient(listOf(Color(0xFFD5E1F0), Color.White)),
            start = Offset(w * 0.98f, h * 0.04f),
            end = Offset(w * 0.53f, h * 0.68f),
            strokeWidth = 4.2.dp.toPx(),
            cap = StrokeCap.Round
        )
        val head = Offset(w * 0.48f, h * 0.72f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFC173), Color(0xFFFF6E1A), Color(0xFFC43B00)),
                center = Offset(head.x - 2.5.dp.toPx(), head.y - 2.5.dp.toPx()),
                radius = 10.dp.toPx()
            ),
            radius = 8.dp.toPx(),
            center = head
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.80f),
            radius = 2.5.dp.toPx(),
            center = Offset(head.x - 2.5.dp.toPx(), head.y - 2.5.dp.toPx())
        )
    }
}
