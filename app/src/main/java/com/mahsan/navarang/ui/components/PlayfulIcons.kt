package com.mahsan.navarang.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.mahsan.navarang.viewmodel.PlaySpeed
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

// ---------------------------------------------------------------------------
// Shared geometry helpers
// ---------------------------------------------------------------------------

private fun buildStarPath(cx: Float, cy: Float, outerR: Float, innerR: Float, points: Int = 5): Path {
    val path = Path()
    val startAngle = -PI / 2.0
    val step = PI / points
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) outerR else innerR
        val a = startAngle + i * step
        val x = cx + (cos(a) * r).toFloat()
        val y = cy + (sin(a) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun DrawScope.drawMiniSparkle(center: Offset, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - r)
        cubicTo(center.x, center.y - r * 0.18f, center.x + r * 0.18f, center.y, center.x + r, center.y)
        cubicTo(center.x + r * 0.18f, center.y, center.x, center.y + r * 0.18f, center.x, center.y + r)
        cubicTo(center.x, center.y + r * 0.18f, center.x - r * 0.18f, center.y, center.x - r, center.y)
        cubicTo(center.x - r * 0.18f, center.y, center.x, center.y - r * 0.18f, center.x, center.y - r)
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawCuteSmileFace(cx: Float, cy: Float, unit: Float, cheekColor: Color = Color(0xFFFF8DA1)) {
    drawCircle(Color(0xFF2D2345), radius = unit * 0.14f, center = Offset(cx - unit * 0.34f, cy - unit * 0.08f))
    drawCircle(Color.White, radius = unit * 0.045f, center = Offset(cx - unit * 0.38f, cy - unit * 0.12f))
    drawCircle(Color(0xFF2D2345), radius = unit * 0.14f, center = Offset(cx + unit * 0.34f, cy - unit * 0.08f))
    drawCircle(Color.White, radius = unit * 0.045f, center = Offset(cx + unit * 0.30f, cy - unit * 0.12f))
    drawCircle(cheekColor.copy(alpha = 0.55f), radius = unit * 0.16f, center = Offset(cx - unit * 0.52f, cy + unit * 0.14f))
    drawCircle(cheekColor.copy(alpha = 0.55f), radius = unit * 0.16f, center = Offset(cx + unit * 0.52f, cy + unit * 0.14f))
    drawArc(
        color = Color(0xFF3E294D),
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(cx - unit * 0.24f, cy - unit * 0.04f),
        size = Size(unit * 0.48f, unit * 0.34f),
        style = Stroke(width = (unit * 0.11f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
    )
}

// ---------------------------------------------------------------------------
// 1. Cozy 3D Glass Cottage Home Icon
// ---------------------------------------------------------------------------

@Composable
fun HomeCottageIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val u = min(w, h)
        val cx = w / 2f

        drawOval(
            color = Color(0x281B4F8C),
            topLeft = Offset(cx - u * 0.38f, h * 0.80f),
            size = Size(u * 0.76f, u * 0.14f)
        )

        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFB47B), Color(0xFFE0713B))),
            topLeft = Offset(cx + u * 0.18f, h * 0.16f),
            size = Size(u * 0.13f, u * 0.24f),
            cornerRadius = CornerRadius(u * 0.04f)
        )

        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFF8E8), Color(0xFFFFE0A3))),
            topLeft = Offset(cx - u * 0.31f, h * 0.42f),
            size = Size(u * 0.62f, u * 0.42f),
            cornerRadius = CornerRadius(u * 0.08f)
        )
        drawRoundRect(
            color = Color(0xFFD9954E),
            topLeft = Offset(cx - u * 0.31f, h * 0.42f),
            size = Size(u * 0.62f, u * 0.42f),
            cornerRadius = CornerRadius(u * 0.08f),
            style = Stroke(width = u * 0.03f)
        )

        val roof = Path().apply {
            moveTo(cx, h * 0.10f)
            lineTo(cx + u * 0.44f, h * 0.47f)
            lineTo(cx + u * 0.32f, h * 0.50f)
            lineTo(cx, h * 0.22f)
            lineTo(cx - u * 0.32f, h * 0.50f)
            lineTo(cx - u * 0.44f, h * 0.47f)
            close()
        }
        val roofBody = Path().apply {
            moveTo(cx, h * 0.13f)
            lineTo(cx + u * 0.42f, h * 0.46f)
            lineTo(cx - u * 0.42f, h * 0.46f)
            close()
        }
        drawPath(
            roofBody,
            brush = Brush.verticalGradient(listOf(Color(0xFFFF8F52), Color(0xFFEA5326)))
        )
        drawPath(
            roof,
            brush = Brush.verticalGradient(listOf(Color(0xFFFFB47B), Color(0xFFE04C22)))
        )
        drawLine(
            color = Color.White.copy(alpha = 0.65f),
            start = Offset(cx - u * 0.04f, h * 0.18f),
            end = Offset(cx - u * 0.33f, h * 0.43f),
            strokeWidth = u * 0.035f,
            cap = StrokeCap.Round
        )

        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFFF7B2), Color(0xFFFFC145))),
            radius = u * 0.085f,
            center = Offset(cx, h * 0.34f)
        )
        drawCircle(
            color = Color(0xFFB55422),
            radius = u * 0.085f,
            center = Offset(cx, h * 0.34f),
            style = Stroke(width = u * 0.025f)
        )

        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFD98743), Color(0xFF9E511B))),
            topLeft = Offset(cx - u * 0.11f, h * 0.58f),
            size = Size(u * 0.22f, u * 0.26f),
            cornerRadius = CornerRadius(u * 0.11f, u * 0.11f)
        )
        drawCircle(Color(0xFFFFE066), radius = u * 0.026f, center = Offset(cx + u * 0.055f, h * 0.72f))

        drawCircle(Color(0xFF39C97B), radius = u * 0.095f, center = Offset(cx - u * 0.32f, h * 0.79f))
        drawCircle(Color(0xFF6AE59C), radius = u * 0.065f, center = Offset(cx - u * 0.24f, h * 0.81f))
        drawCircle(Color(0xFF39C97B), radius = u * 0.09f, center = Offset(cx + u * 0.32f, h * 0.79f))
    }
}

// ---------------------------------------------------------------------------
// 2. Plump Glossy 3D Star (with optional kawaii face & twinkle animation)
// ---------------------------------------------------------------------------

@Composable
fun GlossyStarIcon(
    filled: Boolean,
    modifier: Modifier = Modifier,
    withFace: Boolean = false,
    animated: Boolean = false
) {
    val pulse = if (animated) {
        val transition = rememberInfiniteTransition(label = "starPulse")
        val p by transition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.05f,
            animationSpec = infiniteRepeatable(tween(950, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "starScale"
        )
        p
    } else 1f

    Canvas(modifier = modifier) {
        val u = min(size.width, size.height) * pulse
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outerR = u * 0.46f
        val innerR = u * 0.24f
        val star = buildStarPath(cx, cy, outerR, innerR)

        if (filled) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x66FFE14D), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = outerR * 1.25f
                ),
                radius = outerR * 1.25f,
                center = Offset(cx, cy)
            )
            drawPath(
                star,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF28C), Color(0xFFFFC933), Color(0xFFFF9800)),
                    startY = cy - outerR,
                    endY = cy + outerR
                )
            )
            drawPath(
                star,
                color = Color(0xFFE07D00),
                style = Stroke(width = (u * 0.055f).coerceAtLeast(1.4f), join = StrokeJoin.Round)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.72f),
                radius = u * 0.08f,
                center = Offset(cx - u * 0.12f, cy - u * 0.14f)
            )
            if (withFace) {
                drawCuteSmileFace(cx, cy + u * 0.04f, u * 0.28f)
            }
        } else {
            drawPath(star, color = Color.White.copy(alpha = 0.35f))
            drawPath(
                star,
                color = Color(0x88B4821C),
                style = Stroke(width = (u * 0.06f).coerceAtLeast(1.3f), join = StrokeJoin.Round)
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 3. Cute Headphone Listening Mascot (for "گوش بده")
// ---------------------------------------------------------------------------

@Composable
fun ListeningHeadphoneMascot(
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false
) {
    val transition = rememberInfiniteTransition(label = "listenMascot")
    val wave by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "soundWave"
    )

    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f + u * 0.04f
        val headR = u * 0.30f

        drawArc(
            brush = Brush.horizontalGradient(listOf(Color(0xFF17A876), Color(0xFF5AF0BC), Color(0xFF17A876))),
            startAngle = 190f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(cx - headR * 1.24f, cy - headR * 1.32f),
            size = Size(headR * 2.48f, headR * 2.24f),
            style = Stroke(width = u * 0.095f, cap = StrokeCap.Round)
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFE7F9FF), Color(0xFFC4ECFF)),
                center = Offset(cx - headR * 0.25f, cy - headR * 0.25f),
                radius = headR * 1.3f
            ),
            radius = headR,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = Color(0xFF3E6C8C).copy(alpha = 0.35f),
            radius = headR,
            center = Offset(cx, cy),
            style = Stroke(width = u * 0.03f)
        )

        val cupW = u * 0.14f
        val cupH = u * 0.28f
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF5AF0BC), Color(0xFF129A6A))),
            topLeft = Offset(cx - headR - cupW * 0.65f, cy - cupH * 0.45f),
            size = Size(cupW, cupH),
            cornerRadius = CornerRadius(cupW * 0.5f)
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF5AF0BC), Color(0xFF129A6A))),
            topLeft = Offset(cx + headR - cupW * 0.35f, cy - cupH * 0.45f),
            size = Size(cupW, cupH),
            cornerRadius = CornerRadius(cupW * 0.5f)
        )

        drawCuteSmileFace(cx, cy + u * 0.02f, headR * 0.95f)

        if (isPlaying) {
            val alpha = 0.4f + wave * 0.6f
            val rWave = headR * (1.42f + wave * 0.18f)
            drawArc(
                color = Color.White.copy(alpha = alpha),
                startAngle = -35f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = Offset(cx - rWave, cy - rWave),
                size = Size(rWave * 2f, rWave * 2f),
                style = Stroke(width = u * 0.045f, cap = StrokeCap.Round)
            )
            drawArc(
                color = Color.White.copy(alpha = alpha),
                startAngle = 145f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = Offset(cx - rWave, cy - rWave),
                size = Size(rWave * 2f, rWave * 2f),
                style = Stroke(width = u * 0.045f, cap = StrokeCap.Round)
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 4. Glossy Waving Red Flag (for "پایان") & Mallet Tap Icon (for "نوبت منه!")
// ---------------------------------------------------------------------------

@Composable
fun RedFlagIcon(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "flagWave")
    val wave by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "flagOffset"
    )
    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        val poleX = size.width * 0.30f
        val topY = size.height * 0.16f
        val botY = size.height * 0.88f

        val flag = Path().apply {
            moveTo(poleX, topY + u * 0.04f)
            cubicTo(
                poleX + u * 0.24f, topY - u * 0.05f + wave * u * 0.04f,
                poleX + u * 0.36f, topY + u * 0.16f - wave * u * 0.04f,
                poleX + u * 0.56f, topY + u * 0.08f + wave * u * 0.03f
            )
            lineTo(poleX + u * 0.50f, topY + u * 0.42f + wave * u * 0.03f)
            cubicTo(
                poleX + u * 0.32f, topY + u * 0.50f - wave * u * 0.04f,
                poleX + u * 0.22f, topY + u * 0.32f + wave * u * 0.04f,
                poleX, topY + u * 0.42f
            )
            close()
        }
        drawPath(
            flag,
            brush = Brush.linearGradient(listOf(Color(0xFFFF8880), Color(0xFFEF3B39), Color(0xFFB91C26)))
        )
        drawPath(flag, color = Color.White.copy(alpha = 0.55f), style = Stroke(width = u * 0.03f, join = StrokeJoin.Round))

        drawLine(
            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFB5C4D8))),
            start = Offset(poleX, topY),
            end = Offset(poleX, botY),
            strokeWidth = u * 0.085f,
            cap = StrokeCap.Round
        )
        drawCircle(Color(0xFFFFD54F), radius = u * 0.075f, center = Offset(poleX, topY))
    }
}

@Composable
fun MalletTapIcon(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "malletBtn")
    val angle by transition.animateFloat(
        initialValue = -14f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "malletAngle"
    )
    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        rotate(angle, pivot = Offset(cx + u * 0.22f, cy + u * 0.24f)) {
            drawLine(
                brush = Brush.linearGradient(listOf(Color.White, Color(0xFFDDE7F5))),
                start = Offset(cx + u * 0.30f, cy + u * 0.30f),
                end = Offset(cx - u * 0.14f, cy - u * 0.14f),
                strokeWidth = u * 0.11f,
                cap = StrokeCap.Round
            )
            val head = Offset(cx - u * 0.17f, cy - u * 0.17f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFBE6B), Color(0xFFFF6D1F), Color(0xFFC83D00)),
                    center = Offset(head.x - u * 0.05f, head.y - u * 0.05f),
                    radius = u * 0.24f
                ),
                radius = u * 0.19f,
                center = head
            )
            drawCircle(Color.White.copy(alpha = 0.78f), radius = u * 0.055f, center = Offset(head.x - u * 0.06f, head.y - u * 0.06f))
        }
        drawMiniSparkle(Offset(cx - u * 0.34f, cy + u * 0.10f), u * 0.10f, Color(0xFFFFF59D))
    }
}

// ---------------------------------------------------------------------------
// 5. Speed Animal Icons (Turtle / Kid / Bunny) & Octave Bell Icon
// ---------------------------------------------------------------------------

@Composable
fun SpeedAnimalIcon(
    speed: PlaySpeed,
    modifier: Modifier = Modifier,
    animated: Boolean = false
) {
    val bob = if (animated) {
        val t = rememberInfiniteTransition(label = "speedAnim")
        val v by t.animateFloat(
            initialValue = -1.5f,
            targetValue = 1.5f,
            animationSpec = infiniteRepeatable(
                tween(if (speed == PlaySpeed.FAST) 360 else if (speed == PlaySpeed.NORMAL) 550 else 950, easing = FastOutSlowInEasing),
                RepeatMode.Reverse
            ),
            label = "speedBob"
        )
        v
    } else 0f

    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f + bob
        when (speed) {
            PlaySpeed.SLOW -> {
                drawCircle(Color(0xFF67C96A), radius = u * 0.085f, center = Offset(cx - u * 0.18f, cy + u * 0.24f))
                drawCircle(Color(0xFF67C96A), radius = u * 0.085f, center = Offset(cx + u * 0.14f, cy + u * 0.24f))
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFF9DF08A), Color(0xFF52B859))),
                    radius = u * 0.15f,
                    center = Offset(cx + u * 0.27f, cy + u * 0.04f)
                )
                drawCircle(Color(0xFF1F2B3D), radius = u * 0.032f, center = Offset(cx + u * 0.32f, cy + u * 0.01f))
                drawArc(
                    brush = Brush.verticalGradient(listOf(Color(0xFF47C96B), Color(0xFF1F7A3F))),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - u * 0.34f, cy - u * 0.22f),
                    size = Size(u * 0.56f, u * 0.84f)
                )
                drawRoundRect(
                    color = Color(0xFFF6D97C),
                    topLeft = Offset(cx - u * 0.34f, cy + u * 0.16f),
                    size = Size(u * 0.56f, u * 0.08f),
                    cornerRadius = CornerRadius(u * 0.04f)
                )
                drawCircle(Color.White.copy(alpha = 0.55f), radius = u * 0.065f, center = Offset(cx - u * 0.14f, cy - u * 0.04f))
            }

            PlaySpeed.NORMAL -> {
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF4FC3F7), Color(0xFF1E88E5))),
                    topLeft = Offset(cx - u * 0.16f, cy + u * 0.02f),
                    size = Size(u * 0.32f, u * 0.28f),
                    cornerRadius = CornerRadius(u * 0.10f)
                )
                drawLine(Color(0xFF3949AB), Offset(cx - u * 0.07f, cy + u * 0.28f), Offset(cx - u * 0.15f, cy + u * 0.41f), u * 0.085f, StrokeCap.Round)
                drawLine(Color(0xFF3949AB), Offset(cx + u * 0.07f, cy + u * 0.28f), Offset(cx + u * 0.16f, cy + u * 0.39f), u * 0.085f, StrokeCap.Round)
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFFFE5CC), Color(0xFFFFC194))),
                    radius = u * 0.20f,
                    center = Offset(cx, cy - u * 0.16f)
                )
                drawArc(
                    color = Color(0xFF6D442B),
                    startAngle = 190f,
                    sweepAngle = 160f,
                    useCenter = true,
                    topLeft = Offset(cx - u * 0.21f, cy - u * 0.38f),
                    size = Size(u * 0.42f, u * 0.26f)
                )
                drawCircle(Color(0xFF28223A), radius = u * 0.028f, center = Offset(cx - u * 0.065f, cy - u * 0.16f))
                drawCircle(Color(0xFF28223A), radius = u * 0.028f, center = Offset(cx + u * 0.065f, cy - u * 0.16f))
                drawCircle(Color(0x88FF7A9A), radius = u * 0.04f, center = Offset(cx - u * 0.12f, cy - u * 0.11f))
                drawCircle(Color(0x88FF7A9A), radius = u * 0.04f, center = Offset(cx + u * 0.12f, cy - u * 0.11f))
            }

            PlaySpeed.FAST -> {
                rotate(-12f, Offset(cx - u * 0.06f, cy - u * 0.18f)) {
                    drawOval(Color(0xFFF6F9FF), topLeft = Offset(cx - u * 0.14f, cy - u * 0.44f), size = Size(u * 0.15f, u * 0.34f))
                    drawOval(Color(0xFFFFB4C8), topLeft = Offset(cx - u * 0.105f, cy - u * 0.38f), size = Size(u * 0.08f, u * 0.22f))
                }
                rotate(14f, Offset(cx + u * 0.08f, cy - u * 0.18f)) {
                    drawOval(Color(0xFFFFFFFF), topLeft = Offset(cx + u * 0.01f, cy - u * 0.44f), size = Size(u * 0.15f, u * 0.34f))
                    drawOval(Color(0xFFFFB4C8), topLeft = Offset(cx + u * 0.045f, cy - u * 0.38f), size = Size(u * 0.08f, u * 0.22f))
                }
                drawCircle(Color(0xFFEAF2FF), radius = u * 0.09f, center = Offset(cx - u * 0.26f, cy + u * 0.16f))
                drawOval(
                    brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFDDE8FA))),
                    topLeft = Offset(cx - u * 0.24f, cy - u * 0.04f),
                    size = Size(u * 0.46f, u * 0.36f)
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, Color(0xFFE2ECFC))),
                    radius = u * 0.19f,
                    center = Offset(cx + u * 0.10f, cy - u * 0.06f)
                )
                drawCircle(Color(0xFF28223A), radius = u * 0.034f, center = Offset(cx + u * 0.16f, cy - u * 0.09f))
                drawCircle(Color.White, radius = u * 0.012f, center = Offset(cx + u * 0.15f, cy - u * 0.10f))
                drawCircle(Color(0xFFFF7A9A), radius = u * 0.036f, center = Offset(cx + u * 0.27f, cy - u * 0.04f))
            }
        }
    }
}

@Composable
fun OctaveBellIcon(isHigh: Boolean, modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "bellSwing")
    val swing by t.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bellAngle"
    )
    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        rotate(swing, Offset(cx, cy - u * 0.30f)) {
            drawCircle(Color(0xFFD47B00), radius = u * 0.09f, center = Offset(cx, cy + u * 0.30f))
            val bell = Path().apply {
                moveTo(cx, cy - u * 0.34f)
                cubicTo(cx + u * 0.28f, cy - u * 0.32f, cx + u * 0.28f, cy + u * 0.10f, cx + u * 0.36f, cy + u * 0.24f)
                lineTo(cx - u * 0.36f, cy + u * 0.24f)
                cubicTo(cx - u * 0.28f, cy + u * 0.10f, cx - u * 0.28f, cy - u * 0.32f, cx, cy - u * 0.34f)
                close()
            }
            val topCol = if (isHigh) Color(0xFFFFF39C) else Color(0xFFFFE270)
            val botCol = if (isHigh) Color(0xFFFFAB2E) else Color(0xFFE07D00)
            drawPath(bell, brush = Brush.verticalGradient(listOf(topCol, botCol)))
            drawPath(bell, color = Color(0xFFB55D00), style = Stroke(width = u * 0.04f, join = StrokeJoin.Round))
            drawLine(
                color = Color.White.copy(alpha = 0.72f),
                start = Offset(cx - u * 0.12f, cy - u * 0.20f),
                end = Offset(cx - u * 0.18f, cy + u * 0.10f),
                strokeWidth = u * 0.06f,
                cap = StrokeCap.Round
            )
            drawCircle(Color(0xFFFFC107), radius = u * 0.065f, center = Offset(cx, cy - u * 0.36f))
        }
        if (isHigh) {
            drawMiniSparkle(Offset(cx + u * 0.34f, cy - u * 0.24f), u * 0.11f, Color(0xFFFFF59D))
        }
    }
}

@Composable
fun SparkleCoachIcon(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "coachSparkle")
    val rot by t.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "coachRot"
    )
    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        rotate(rot, Offset(cx, cy)) {
            drawMiniSparkle(Offset(cx, cy), u * 0.42f, Color(0xFFFFB700))
            drawMiniSparkle(Offset(cx, cy), u * 0.24f, Color(0xFFFFF8C4))
        }
        drawMiniSparkle(Offset(cx + u * 0.30f, cy - u * 0.28f), u * 0.14f, Color(0xFFFF8C00))
    }
}

// ---------------------------------------------------------------------------
// 6. Home Header & Filter & Settings Glossy Icons (Zero Emojis!)
// ---------------------------------------------------------------------------

@Composable
fun NavarangLogoBadge(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "logoGlow")
    val swing by t.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "logoSwing"
    )
    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f

        drawCircle(
            brush = Brush.verticalGradient(listOf(Color(0xEEFFFFFF), Color(0xBBDAF2FF))),
            radius = u * 0.47f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = Color.White,
            radius = u * 0.47f,
            center = Offset(cx, cy),
            style = Stroke(width = u * 0.045f)
        )

        val colors = listOf(
            Color(0xFF2272E0),
            Color(0xFF7B3FD0),
            Color(0xFFD92B2B),
            Color(0xFFF28522),
            Color(0xFFF6D51E)
        )
        val barW = u * 0.10f
        val gap = u * 0.03f
        val totalW = colors.size * barW + (colors.size - 1) * gap
        val startX = cx - totalW / 2f

        rotate(swing * 0.4f, Offset(cx, cy)) {
            drawRoundRect(
                color = Color(0xFFD92727),
                topLeft = Offset(startX - u * 0.04f, cy - u * 0.08f),
                size = Size(totalW + u * 0.08f, u * 0.36f),
                cornerRadius = CornerRadius(u * 0.08f)
            )
            colors.forEachIndexed { idx, col ->
                val hFrac = 0.56f - idx * 0.06f
                val bh = u * hFrac
                val x = startX + idx * (barW + gap)
                val y = cy + u * 0.24f - bh
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(col.copy(alpha = 0.85f), col)),
                    topLeft = Offset(x, y),
                    size = Size(barW, bh),
                    cornerRadius = CornerRadius(barW * 0.45f)
                )
                drawCircle(Color.White.copy(alpha = 0.7f), radius = barW * 0.18f, center = Offset(x + barW * 0.5f, y + barW * 0.6f))
            }
        }
        drawMiniSparkle(Offset(cx + u * 0.28f, cy - u * 0.26f), u * 0.12f, Color(0xFFFFC107))
    }
}

@Composable
fun XylophoneMiniIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        val colors = listOf(Color(0xFF42A5F5), Color(0xFFAB47BC), Color(0xFFFF5252), Color(0xFFFFCA28))
        val barW = u * 0.17f
        val gap = u * 0.055f
        val totalW = colors.size * barW + (colors.size - 1) * gap
        val startX = (size.width - totalW) / 2f
        val cy = size.height / 2f

        drawLine(Color.White.copy(alpha = 0.85f), Offset(startX, cy - u * 0.14f), Offset(startX + totalW, cy - u * 0.08f), u * 0.07f, StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.85f), Offset(startX, cy + u * 0.14f), Offset(startX + totalW, cy + u * 0.08f), u * 0.07f, StrokeCap.Round)

        colors.forEachIndexed { i, col ->
            val bh = u * (0.76f - i * 0.10f)
            val x = startX + i * (barW + gap)
            val y = cy - bh / 2f
            drawRoundRect(
                color = col,
                topLeft = Offset(x, y),
                size = Size(barW, bh),
                cornerRadius = CornerRadius(barW * 0.42f)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.8f),
                topLeft = Offset(x, y),
                size = Size(barW, bh),
                cornerRadius = CornerRadius(barW * 0.42f),
                style = Stroke(width = u * 0.03f)
            )
        }
    }
}

@Composable
fun SettingsGearIcon(modifier: Modifier = Modifier, tint: Color = Color(0xFF3A4B88)) {
    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val teeth = 8
        for (i in 0 until teeth) {
            rotate(i * (360f / teeth), Offset(cx, cy)) {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(cx - u * 0.08f, cy - u * 0.42f),
                    size = Size(u * 0.16f, u * 0.20f),
                    cornerRadius = CornerRadius(u * 0.05f)
                )
            }
        }
        drawCircle(color = tint, radius = u * 0.30f, center = Offset(cx, cy))
        drawCircle(color = Color.White, radius = u * 0.14f, center = Offset(cx, cy))
    }
}

@Composable
fun DifficultyBadgeIcon(
    difficultyKey: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false
) {
    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        when (difficultyKey.lowercase()) {
            "easy" -> {
                val col = if (selected) Color(0xFFE8FFF4) else Color(0xFF1BBF7B)
                val leafL = Path().apply {
                    moveTo(cx, cy + u * 0.22f)
                    cubicTo(cx - u * 0.36f, cy + u * 0.18f, cx - u * 0.36f, cy - u * 0.24f, cx - u * 0.02f, cy - u * 0.10f)
                    close()
                }
                val leafR = Path().apply {
                    moveTo(cx, cy + u * 0.18f)
                    cubicTo(cx + u * 0.38f, cy + u * 0.10f, cx + u * 0.36f, cy - u * 0.32f, cx + u * 0.02f, cy - u * 0.14f)
                    close()
                }
                drawPath(leafL, color = col)
                drawPath(leafR, color = col)
                drawLine(col, Offset(cx, cy + u * 0.36f), Offset(cx, cy + u * 0.02f), u * 0.09f, StrokeCap.Round)
            }
            "medium" -> {
                val star = buildStarPath(cx, cy, u * 0.42f, u * 0.21f)
                drawPath(star, color = if (selected) Color(0xFFFFF7B2) else Color(0xFFFFA726))
            }
            "hard" -> {
                val crown = Path().apply {
                    moveTo(cx - u * 0.34f, cy + u * 0.24f)
                    lineTo(cx - u * 0.40f, cy - u * 0.16f)
                    lineTo(cx - u * 0.15f, cy + u * 0.02f)
                    lineTo(cx, cy - u * 0.28f)
                    lineTo(cx + u * 0.15f, cy + u * 0.02f)
                    lineTo(cx + u * 0.40f, cy - u * 0.16f)
                    lineTo(cx + u * 0.34f, cy + u * 0.24f)
                    close()
                }
                drawPath(crown, color = if (selected) Color(0xFFFFEB85) else Color(0xFF8B5CF6))
            }
            else -> {
                val col = if (selected) Color.White else Color(0xFF2196F3)
                drawCircle(col, radius = u * 0.13f, center = Offset(cx - u * 0.17f, cy + u * 0.22f))
                drawCircle(col, radius = u * 0.13f, center = Offset(cx + u * 0.19f, cy + u * 0.15f))
                drawLine(col, Offset(cx - u * 0.07f, cy + u * 0.20f), Offset(cx - u * 0.07f, cy - u * 0.24f), u * 0.09f, StrokeCap.Round)
                drawLine(col, Offset(cx + u * 0.29f, cy + u * 0.13f), Offset(cx + u * 0.29f, cy - u * 0.30f), u * 0.09f, StrokeCap.Round)
                drawLine(col, Offset(cx - u * 0.07f, cy - u * 0.24f), Offset(cx + u * 0.29f, cy - u * 0.30f), u * 0.12f, StrokeCap.Round)
            }
        }
    }
}

@Composable
fun NoteLetterBadgeIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF66B8FF), Color(0xFF217CE0))),
            topLeft = Offset(u * 0.08f, u * 0.08f),
            size = Size(u * 0.84f, u * 0.84f),
            cornerRadius = CornerRadius(u * 0.24f)
        )
        drawArc(
            color = Color.White,
            startAngle = 42f,
            sweepAngle = 276f,
            useCenter = false,
            topLeft = Offset(u * 0.28f, u * 0.28f),
            size = Size(u * 0.44f, u * 0.44f),
            style = Stroke(width = u * 0.11f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun SoundToggleIcon(muted: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val bodyColor = if (muted) Color(0xFFE55353) else Color(0xFF1BBF7B)
        val speaker = Path().apply {
            moveTo(cx - u * 0.32f, cy - u * 0.13f)
            lineTo(cx - u * 0.14f, cy - u * 0.13f)
            lineTo(cx + u * 0.06f, cy - u * 0.30f)
            lineTo(cx + u * 0.06f, cy + u * 0.30f)
            lineTo(cx - u * 0.14f, cy + u * 0.13f)
            lineTo(cx - u * 0.32f, cy + u * 0.13f)
            close()
        }
        drawPath(speaker, color = bodyColor)
        if (muted) {
            drawLine(bodyColor, Offset(cx + u * 0.16f, cy - u * 0.14f), Offset(cx + u * 0.36f, cy + u * 0.14f), u * 0.08f, StrokeCap.Round)
            drawLine(bodyColor, Offset(cx + u * 0.36f, cy - u * 0.14f), Offset(cx + u * 0.16f, cy + u * 0.14f), u * 0.08f, StrokeCap.Round)
        } else {
            drawArc(
                color = bodyColor,
                startAngle = -45f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(cx + u * 0.02f, cy - u * 0.20f),
                size = Size(u * 0.26f, u * 0.40f),
                style = Stroke(width = u * 0.075f, cap = StrokeCap.Round)
            )
            drawArc(
                color = bodyColor.copy(alpha = 0.65f),
                startAngle = -48f,
                sweepAngle = 96f,
                useCenter = false,
                topLeft = Offset(cx + u * 0.06f, cy - u * 0.30f),
                size = Size(u * 0.36f, u * 0.60f),
                style = Stroke(width = u * 0.065f, cap = StrokeCap.Round)
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 7. Bespoke Animated Song Mascots (100% custom art for every bundled song!)
// ---------------------------------------------------------------------------

@Composable
fun SongMascotIcon(
    songId: String,
    modifier: Modifier = Modifier,
    animated: Boolean = true
) {
    val phase = if (animated) {
        val transition = rememberInfiniteTransition(label = "mascot_$songId")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
            label = "mascotPhase"
        )
        p
    } else 0.25f

    val bob = sin(phase * 2f * PI.toFloat())
    val pulse = 0.5f + 0.5f * bob

    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f

        when (songId) {
            "mary_little_lamb" -> drawCuteLambMascot(cx, cy + bob * u * 0.03f, u, pulse)
            "jingle_bells" -> drawChristmasTreeMascot(cx, cy, u, pulse)
            "jingle_bells_full" -> drawSnowmanMascot(cx, cy + bob * u * 0.025f, u, phase)
            "twinkle_star" -> drawTwinkleStarMascot(cx, cy, u, pulse)
            "baroon_miad" -> drawRainCloudMascot(cx, cy, u, phase)
            "atal_matal" -> drawCuteCowMascot(cx, cy + bob * u * 0.025f, u, bob)
            "happy_birthday" -> drawBirthdayCakeMascot(cx, cy, u, pulse)
            "ode_to_joy" -> drawViolinMascot(cx, cy, u, bob)
            "frere_jacques" -> drawSmilingSunMascot(cx, cy, u, phase)
            "gonjeshkak" -> drawSparrowMascot(cx, cy + bob * u * 0.03f, u, bob)
            else -> drawFallbackMusicBell(cx, cy, u, bob)
        }
    }
}

private fun DrawScope.drawCuteLambMascot(cx: Float, cy: Float, u: Float, pulse: Float) {
    drawArc(
        brush = Brush.horizontalGradient(listOf(Color(0xFF81D4FA), Color(0xFFB39DDB), Color(0xFF81D4FA))),
        startAngle = 192f,
        sweepAngle = 156f,
        useCenter = false,
        topLeft = Offset(cx - u * 0.38f, cy - u * 0.42f),
        size = Size(u * 0.76f, u * 0.68f),
        style = Stroke(width = u * 0.08f, cap = StrokeCap.Round)
    )
    drawOval(Color(0xFFFFD8C8), topLeft = Offset(cx - u * 0.39f, cy - u * 0.08f), size = Size(u * 0.16f, u * 0.24f))
    drawOval(Color(0xFFFFD8C8), topLeft = Offset(cx + u * 0.23f, cy - u * 0.08f), size = Size(u * 0.16f, u * 0.24f))

    val wool = Color(0xFFFFFBF4)
    val woolShade = Color(0xFFF3E6D3)
    val puffs = listOf(
        Offset(cx, cy - u * 0.24f) to u * 0.17f,
        Offset(cx - u * 0.16f, cy - u * 0.18f) to u * 0.15f,
        Offset(cx + u * 0.16f, cy - u * 0.18f) to u * 0.15f,
        Offset(cx - u * 0.22f, cy + u * 0.14f) to u * 0.15f,
        Offset(cx + u * 0.22f, cy + u * 0.14f) to u * 0.15f,
        Offset(cx, cy + u * 0.22f) to u * 0.18f
    )
    puffs.forEach { (pt, r) ->
        drawCircle(woolShade, radius = r * 1.06f, center = Offset(pt.x, pt.y + u * 0.02f))
        drawCircle(wool, radius = r, center = pt)
    }

    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFFEFE3), Color(0xFFFFD6BD))),
        radius = u * 0.22f,
        center = Offset(cx, cy + u * 0.01f)
    )
    drawCircle(wool, radius = u * 0.11f, center = Offset(cx - u * 0.08f, cy - u * 0.17f))
    drawCircle(wool, radius = u * 0.12f, center = Offset(cx + u * 0.06f, cy - u * 0.18f))

    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFF9EC7), Color(0xFFEC5B99))),
        topLeft = Offset(cx - u * 0.42f, cy - u * 0.12f),
        size = Size(u * 0.11f, u * 0.24f),
        cornerRadius = CornerRadius(u * 0.06f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF7BE0FF), Color(0xFF2EA7E0))),
        topLeft = Offset(cx + u * 0.31f, cy - u * 0.12f),
        size = Size(u * 0.11f, u * 0.24f),
        cornerRadius = CornerRadius(u * 0.06f)
    )

    drawCuteSmileFace(cx, cy + u * 0.03f, u * 0.22f)
    drawMiniSparkle(Offset(cx + u * 0.32f, cy - u * 0.32f - pulse * u * 0.04f), u * 0.09f, Color(0xFFFFC107))
}

private fun DrawScope.drawChristmasTreeMascot(cx: Float, cy: Float, u: Float, pulse: Float) {
    drawRoundRect(
        color = Color(0xFF8D5524),
        topLeft = Offset(cx - u * 0.09f, cy + u * 0.24f),
        size = Size(u * 0.18f, u * 0.18f),
        cornerRadius = CornerRadius(u * 0.04f)
    )
    fun tier(topY: Float, botY: Float, halfW: Float, light: Color, dark: Color) {
        val p = Path().apply {
            moveTo(cx, topY)
            lineTo(cx + halfW, botY)
            lineTo(cx - halfW, botY)
            close()
        }
        drawPath(p, brush = Brush.verticalGradient(listOf(light, dark), topY, botY))
    }
    tier(cy - u * 0.02f, cy + u * 0.28f, u * 0.37f, Color(0xFF2ED573), Color(0xFF138D4B))
    tier(cy - u * 0.18f, cy + u * 0.10f, u * 0.30f, Color(0xFF42E686), Color(0xFF1AA359))
    tier(cy - u * 0.34f, cy - u * 0.06f, u * 0.22f, Color(0xFF63F29E), Color(0xFF23B867))

    val ornAlpha = 0.72f + 0.28f * pulse
    drawCircle(Color(0xFFFF5252).copy(alpha = ornAlpha), radius = u * 0.055f, center = Offset(cx - u * 0.14f, cy + u * 0.17f))
    drawCircle(Color(0xFF40C4FF).copy(alpha = ornAlpha), radius = u * 0.055f, center = Offset(cx + u * 0.15f, cy + u * 0.16f))
    drawCircle(Color(0xFFFFD740).copy(alpha = ornAlpha), radius = u * 0.05f, center = Offset(cx + u * 0.02f, cy + u * 0.04f))
    drawCircle(Color(0xFFFF80AB).copy(alpha = ornAlpha), radius = u * 0.048f, center = Offset(cx - u * 0.09f, cy - u * 0.06f))

    drawPath(buildStarPath(cx, cy - u * 0.35f, u * 0.13f, u * 0.065f), color = Color(0xFFFFD740))
}

private fun DrawScope.drawSnowmanMascot(cx: Float, cy: Float, u: Float, phase: Float) {
    drawCircle(
        brush = Brush.radialGradient(listOf(Color.White, Color(0xFFD6ECFF))),
        radius = u * 0.23f,
        center = Offset(cx, cy + u * 0.18f)
    )
    drawCircle(
        brush = Brush.radialGradient(listOf(Color.White, Color(0xFFDCEFFF))),
        radius = u * 0.18f,
        center = Offset(cx, cy - u * 0.10f)
    )
    drawRoundRect(
        color = Color(0xFFEF3B39),
        topLeft = Offset(cx - u * 0.18f, cy + u * 0.01f),
        size = Size(u * 0.36f, u * 0.085f),
        cornerRadius = CornerRadius(u * 0.04f)
    )
    drawRoundRect(
        color = Color(0xFFD62828),
        topLeft = Offset(cx + u * 0.08f, cy + u * 0.05f),
        size = Size(u * 0.085f, u * 0.18f),
        cornerRadius = CornerRadius(u * 0.04f)
    )
    drawCircle(Color(0xFF23284A), radius = u * 0.028f, center = Offset(cx - u * 0.06f, cy - u * 0.13f))
    drawCircle(Color(0xFF23284A), radius = u * 0.028f, center = Offset(cx + u * 0.06f, cy - u * 0.13f))
    val carrot = Path().apply {
        moveTo(cx, cy - u * 0.10f)
        lineTo(cx + u * 0.15f, cy - u * 0.07f)
        lineTo(cx, cy - u * 0.04f)
        close()
    }
    drawPath(carrot, color = Color(0xFFFF7A18))
    drawRoundRect(Color(0xFF2B345A), topLeft = Offset(cx - u * 0.18f, cy - u * 0.28f), size = Size(u * 0.36f, u * 0.065f), cornerRadius = CornerRadius(u * 0.03f))
    drawRoundRect(Color(0xFF2B345A), topLeft = Offset(cx - u * 0.12f, cy - u * 0.44f), size = Size(u * 0.24f, u * 0.19f), cornerRadius = CornerRadius(u * 0.04f))
    drawRect(Color(0xFFEF3B39), topLeft = Offset(cx - u * 0.12f, cy - u * 0.31f), size = Size(u * 0.24f, u * 0.045f))
    val fy = cy - u * 0.35f + ((phase * 1.4f) % 1f) * u * 0.65f
    drawCircle(Color.White.copy(alpha = 0.85f), radius = u * 0.035f, center = Offset(cx - u * 0.32f, fy))
}

private fun DrawScope.drawTwinkleStarMascot(cx: Float, cy: Float, u: Float, pulse: Float) {
    val outer = u * (0.37f + pulse * 0.04f)
    val inner = outer * 0.52f
    val star = buildStarPath(cx, cy, outer, inner)
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0x66FFE066), Color.Transparent), Offset(cx, cy), u * 0.48f),
        radius = u * 0.48f,
        center = Offset(cx, cy)
    )
    drawPath(star, brush = Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFC933), Color(0xFFFF9100))))
    drawPath(star, color = Color(0xFFE07D00), style = Stroke(width = u * 0.045f, join = StrokeJoin.Round))
    drawCuteSmileFace(cx, cy + u * 0.03f, u * 0.23f)
    drawMiniSparkle(Offset(cx + u * 0.32f, cy - u * 0.28f), u * (0.08f + pulse * 0.05f), Color(0xFFFFD54F))
    drawMiniSparkle(Offset(cx - u * 0.33f, cy + u * 0.24f), u * (0.11f - pulse * 0.04f), Color(0xFF81D4FA))
}

private fun DrawScope.drawRainCloudMascot(cx: Float, cy: Float, u: Float, phase: Float) {
    for (i in 0..2) {
        val p = (phase + i * 0.33f) % 1f
        val dx = cx + (i - 1) * u * 0.19f
        val dy = cy + u * 0.06f + p * u * 0.32f
        val drop = Path().apply {
            moveTo(dx, dy - u * 0.08f)
            cubicTo(dx + u * 0.07f, dy + u * 0.02f, dx + u * 0.05f, dy + u * 0.08f, dx, dy + u * 0.08f)
            cubicTo(dx - u * 0.05f, dy + u * 0.08f, dx - u * 0.07f, dy + u * 0.02f, dx, dy - u * 0.08f)
            close()
        }
        drawPath(drop, color = Color(0xFF29B6F6).copy(alpha = 1f - p * 0.65f))
    }
    val cloudTop = Brush.verticalGradient(listOf(Color.White, Color(0xFFD6EFFF)))
    drawCircle(cloudTop, radius = u * 0.20f, center = Offset(cx, cy - u * 0.14f))
    drawCircle(cloudTop, radius = u * 0.17f, center = Offset(cx - u * 0.19f, cy - u * 0.05f))
    drawCircle(cloudTop, radius = u * 0.16f, center = Offset(cx + u * 0.19f, cy - u * 0.05f))
    drawRoundRect(
        brush = cloudTop,
        topLeft = Offset(cx - u * 0.28f, cy - u * 0.10f),
        size = Size(u * 0.56f, u * 0.22f),
        cornerRadius = CornerRadius(u * 0.11f)
    )
    drawCuteSmileFace(cx, cy - u * 0.05f, u * 0.20f)
}

private fun DrawScope.drawCuteCowMascot(cx: Float, cy: Float, u: Float, bob: Float) {
    drawOval(Color(0xFFFFD166), topLeft = Offset(cx - u * 0.23f, cy - u * 0.39f), size = Size(u * 0.10f, u * 0.18f))
    drawOval(Color(0xFFFFD166), topLeft = Offset(cx + u * 0.13f, cy - u * 0.39f), size = Size(u * 0.10f, u * 0.18f))
    rotate(bob * 6f, Offset(cx - u * 0.24f, cy - u * 0.16f)) {
        drawOval(Color(0xFF424769), topLeft = Offset(cx - u * 0.43f, cy - u * 0.22f), size = Size(u * 0.20f, u * 0.13f))
    }
    rotate(-bob * 6f, Offset(cx + u * 0.24f, cy - u * 0.16f)) {
        drawOval(Color(0xFF424769), topLeft = Offset(cx + u * 0.23f, cy - u * 0.22f), size = Size(u * 0.20f, u * 0.13f))
    }
    drawCircle(
        brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFEDF2FA))),
        radius = u * 0.28f,
        center = Offset(cx, cy - u * 0.02f)
    )
    drawCircle(Color(0xFF3A3F5C), radius = u * 0.11f, center = Offset(cx + u * 0.12f, cy - u * 0.17f))
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFC1D6), Color(0xFFFF96B8))),
        topLeft = Offset(cx - u * 0.24f, cy + u * 0.03f),
        size = Size(u * 0.48f, u * 0.27f)
    )
    drawCircle(Color(0xFFB54B72), radius = u * 0.032f, center = Offset(cx - u * 0.09f, cy + u * 0.14f))
    drawCircle(Color(0xFFB54B72), radius = u * 0.032f, center = Offset(cx + u * 0.09f, cy + u * 0.14f))
    drawCircle(Color(0xFF23223A), radius = u * 0.04f, center = Offset(cx - u * 0.11f, cy - u * 0.06f))
    drawCircle(Color(0xFF23223A), radius = u * 0.04f, center = Offset(cx + u * 0.11f, cy - u * 0.06f))
    drawCircle(Color.White, radius = u * 0.015f, center = Offset(cx - u * 0.12f, cy - u * 0.075f))
    drawCircle(Color.White, radius = u * 0.015f, center = Offset(cx + u * 0.10f, cy - u * 0.075f))
}

private fun DrawScope.drawBirthdayCakeMascot(cx: Float, cy: Float, u: Float, pulse: Float) {
    drawOval(Color(0xFFD6E9FF), topLeft = Offset(cx - u * 0.39f, cy + u * 0.25f), size = Size(u * 0.78f, u * 0.14f))
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFE5A8), Color(0xFFFFC168))),
        topLeft = Offset(cx - u * 0.31f, cy - u * 0.04f),
        size = Size(u * 0.62f, u * 0.34f),
        cornerRadius = CornerRadius(u * 0.09f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFF9EC7), Color(0xFFFF66A3))),
        topLeft = Offset(cx - u * 0.32f, cy - u * 0.08f),
        size = Size(u * 0.64f, u * 0.16f),
        cornerRadius = CornerRadius(u * 0.08f)
    )
    drawCircle(Color(0xFFFF66A3), radius = u * 0.07f, center = Offset(cx - u * 0.20f, cy + u * 0.08f))
    drawCircle(Color(0xFFFF66A3), radius = u * 0.08f, center = Offset(cx, cy + u * 0.10f))
    drawCircle(Color(0xFFFF66A3), radius = u * 0.065f, center = Offset(cx + u * 0.20f, cy + u * 0.07f))
    drawCircle(Color(0xFF4FC3F7), radius = u * 0.025f, center = Offset(cx - u * 0.16f, cy - u * 0.01f))
    drawCircle(Color(0xFFFFEB3B), radius = u * 0.025f, center = Offset(cx + u * 0.03f, cy - u * 0.02f))
    drawCircle(Color(0xFF69F0AE), radius = u * 0.025f, center = Offset(cx + u * 0.18f, cy - u * 0.01f))
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF64B5F6), Color(0xFF1E88E5))),
        topLeft = Offset(cx - u * 0.045f, cy - u * 0.27f),
        size = Size(u * 0.09f, u * 0.21f),
        cornerRadius = CornerRadius(u * 0.03f)
    )
    val flameH = u * (0.14f + pulse * 0.04f)
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0x88FFD54F), Color.Transparent), Offset(cx, cy - u * 0.34f), u * 0.18f),
        radius = u * 0.18f,
        center = Offset(cx, cy - u * 0.34f)
    )
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFF9100))),
        topLeft = Offset(cx - u * 0.055f, cy - u * 0.29f - flameH),
        size = Size(u * 0.11f, flameH)
    )
}

private fun DrawScope.drawViolinMascot(cx: Float, cy: Float, u: Float, bob: Float) {
    rotate(-28f + bob * 4f, Offset(cx, cy)) {
        drawRoundRect(Color(0xFF5D3418), topLeft = Offset(cx - u * 0.045f, cy - u * 0.42f), size = Size(u * 0.09f, u * 0.36f), cornerRadius = CornerRadius(u * 0.04f))
        drawCircle(Color(0xFF5D3418), radius = u * 0.065f, center = Offset(cx, cy - u * 0.42f))
        val wood = Brush.verticalGradient(listOf(Color(0xFFE99642), Color(0xFFB35316)))
        drawCircle(wood, radius = u * 0.16f, center = Offset(cx, cy - u * 0.04f))
        drawCircle(wood, radius = u * 0.21f, center = Offset(cx, cy + u * 0.18f))
        drawLine(Color(0xFFFFE5B4), Offset(cx - u * 0.02f, cy - u * 0.36f), Offset(cx - u * 0.02f, cy + u * 0.28f), u * 0.015f)
        drawLine(Color(0xFFFFE5B4), Offset(cx + u * 0.02f, cy - u * 0.36f), Offset(cx + u * 0.02f, cy + u * 0.28f), u * 0.015f)
        drawRoundRect(Color(0xFF47250F), topLeft = Offset(cx - u * 0.07f, cy + u * 0.24f), size = Size(u * 0.14f, u * 0.10f), cornerRadius = CornerRadius(u * 0.03f))
    }
    drawLine(Color(0xFF7B4119), Offset(cx - u * 0.36f, cy + u * 0.20f), Offset(cx + u * 0.36f, cy - u * 0.14f), u * 0.038f, StrokeCap.Round)
    drawMiniSparkle(Offset(cx - u * 0.28f, cy - u * 0.26f), u * 0.10f, Color(0xFFFFC107))
}

private fun DrawScope.drawSmilingSunMascot(cx: Float, cy: Float, u: Float, phase: Float) {
    val rays = 10
    rotate(phase * 36f, Offset(cx, cy)) {
        for (i in 0 until rays) {
            rotate(i * (360f / rays), Offset(cx, cy)) {
                drawLine(
                    color = Color(0xFFFFB300),
                    start = Offset(cx, cy - u * 0.31f),
                    end = Offset(cx, cy - u * 0.43f),
                    strokeWidth = u * 0.075f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFFF69E), Color(0xFFFFCA28), Color(0xFFFF9800))),
        radius = u * 0.26f,
        center = Offset(cx, cy)
    )
    drawCuteSmileFace(cx, cy + u * 0.02f, u * 0.25f)
}

private fun DrawScope.drawSparrowMascot(cx: Float, cy: Float, u: Float, bob: Float) {
    val tail = Path().apply {
        moveTo(cx - u * 0.20f, cy + u * 0.06f)
        lineTo(cx - u * 0.42f, cy - u * 0.08f)
        lineTo(cx - u * 0.36f, cy + u * 0.14f)
        close()
    }
    drawPath(tail, color = Color(0xFF1E88E5))
    drawOval(
        brush = Brush.radialGradient(listOf(Color(0xFF81D4FA), Color(0xFF29B6F6), Color(0xFF0288D1))),
        topLeft = Offset(cx - u * 0.28f, cy - u * 0.22f),
        size = Size(u * 0.54f, u * 0.46f)
    )
    drawOval(Color(0xFFE1F5FE), topLeft = Offset(cx - u * 0.14f, cy + u * 0.04f), size = Size(u * 0.34f, u * 0.18f))
    rotate(-12f + bob * 14f, Offset(cx - u * 0.04f, cy)) {
        drawOval(Color(0xFF039BE5), topLeft = Offset(cx - u * 0.18f, cy - u * 0.05f), size = Size(u * 0.24f, u * 0.15f))
    }
    val beak = Path().apply {
        moveTo(cx + u * 0.22f, cy - u * 0.08f)
        lineTo(cx + u * 0.41f, cy - u * 0.02f)
        lineTo(cx + u * 0.22f, cy + u * 0.05f)
        close()
    }
    drawPath(beak, color = Color(0xFFFF9100))
    drawCircle(Color(0xFF1A2238), radius = u * 0.045f, center = Offset(cx + u * 0.11f, cy - u * 0.09f))
    drawCircle(Color.White, radius = u * 0.017f, center = Offset(cx + u * 0.10f, cy - u * 0.105f))
    drawCircle(Color(0x77FF7A9A), radius = u * 0.045f, center = Offset(cx + u * 0.14f, cy - u * 0.01f))
}

private fun DrawScope.drawFallbackMusicBell(cx: Float, cy: Float, u: Float, bob: Float) {
    rotate(bob * 8f, Offset(cx, cy - u * 0.25f)) {
        val bell = Path().apply {
            moveTo(cx, cy - u * 0.32f)
            cubicTo(cx + u * 0.28f, cy - u * 0.30f, cx + u * 0.28f, cy + u * 0.10f, cx + u * 0.36f, cy + u * 0.24f)
            lineTo(cx - u * 0.36f, cy + u * 0.24f)
            cubicTo(cx - u * 0.28f, cy + u * 0.10f, cx - u * 0.28f, cy - u * 0.30f, cx, cy - u * 0.32f)
            close()
        }
        drawPath(bell, brush = Brush.verticalGradient(listOf(Color(0xFFFFF176), Color(0xFFFFA000))))
        drawCircle(Color(0xFFD87A00), radius = u * 0.08f, center = Offset(cx, cy + u * 0.30f))
    }
}
