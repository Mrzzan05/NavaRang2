package com.mahsan.navarang.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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

private fun lighten(c: Color, f: Float): Color = lerp(c, Color.White, f)
private fun darken(c: Color, f: Float): Color = lerp(c, Color.Black, f)

/**
 * The on-screen Raha 2-octave bellz.
 *
 * - Physically left-to-right (longest/lowest C bar on the left, shortest C bar on the right).
 * - Cherry-red Raha outer frame with a warm cream inner bed so every rainbow bar pops cleanly.
 * - Dedicated top headroom lane so the bouncing target finger never clips.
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
    val outerShape = RoundedCornerShape(26.dp)
    val innerShape = RoundedCornerShape(20.dp)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        // Outer cherry-red Raha frame
        Box(
            modifier = modifier
                .fillMaxWidth()
                .shadow(10.dp, outerShape)
                .clip(outerShape)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFD9383A), Color(0xFFB71C1C), Color(0xFF8E1414))
                    )
                )
                .padding(6.dp)
        ) {
            // Clean warm-cream inner tray so all 7 colors (including red & dimmed bars) look crisp
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(innerShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFFFFFAF4), Color(0xFFFFF1E2))
                        )
                    )
                    .border(1.5.dp, Color(0xFFEBD5C1), innerShape)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                // Subtle dual horizontal mounting rails behind the bars
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 24.dp),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFE6CCB2).copy(alpha = 0.65f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFE6CCB2).copy(alpha = 0.65f))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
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

    val barAlpha by animateFloatAsState(
        targetValue = if (isDimmed) 0.28f else 1f,
        label = "barAlpha"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "barPress"
    )
    val pop = remember { Animatable(1f) }
    LaunchedEffect(isTarget, hitTick) {
        if (isTarget) {
            pop.snapTo(0.91f)
            pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
    }

    val shape = RoundedCornerShape(14.dp)

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Dedicated 26dp top pointer lane so the bouncing finger never clips!
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isTarget && showPointer) {
                TargetPointer()
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            val barHeight: Dp = (maxHeight * (bar.heightFraction * 0.90f)).coerceAtLeast(48.dp)

            if (isTarget) {
                TargetGlow(barHeight = barHeight)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight)
                    .scale(pressScale * pop.value)
                    .alpha(barAlpha)
                    .shadow(if (pressed || isDimmed) 1.dp else 6.dp, shape)
                    .clip(shape)
                    .background(
                        Brush.horizontalGradient(
                            0f to darken(style.fill, 0.12f),
                            0.28f to lighten(style.fill, 0.28f),
                            0.72f to style.fill,
                            1f to darken(style.fill, 0.16f)
                        )
                    )
                    .border(
                        width = if (isTarget) 3.5.dp else 1.5.dp,
                        color = if (isTarget) Color(0xFFFFEB3B) else style.border,
                        shape = shape
                    )
                    .pointerInput(bar.id) {
                        detectTapGestures(
                            onPress = {
                                pressed = true
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onBarTap(bar)
                                tryAwaitRelease()
                                pressed = false
                            }
                        )
                    }
            ) {
                // Glossy highlight stripe
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 12.dp, start = 4.dp)
                        .width(3.5.dp)
                        .fillMaxHeight(0.52f)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = if (pressed) 0.6f else 0.38f))
                )
                // Top & bottom mounting pins (like real Raha bellz)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 7.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF7F1D1D).copy(alpha = 0.55f))
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 7.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.24f))
                )
                if (showNoteLetters) {
                    Text(
                        text = bar.pitch.symbol,
                        modifier = Modifier.align(Alignment.Center),
                        color = style.content,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
private fun BoxScope.TargetGlow(barHeight: Dp) {
    val transition = rememberInfiniteTransition(label = "targetGlow")
    val glow by transition.animateFloat(
        initialValue = 0.30f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glowAlpha"
    )
    Box(
        modifier = Modifier
            .align(Alignment.Center)
            .fillMaxWidth()
            .height(barHeight + 8.dp)
            .scale(1.07f)
            .clip(RoundedCornerShape(17.dp))
            .background(Color(0xFFFACC15).copy(alpha = glow))
    )
}

@Composable
private fun TargetPointer() {
    val transition = rememberInfiniteTransition(label = "targetPointer")
    val bounce by transition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pointerBounce"
    )
    Text(
        text = "👇",
        fontSize = 20.sp,
        modifier = Modifier.offset(y = bounce.dp)
    )
}
