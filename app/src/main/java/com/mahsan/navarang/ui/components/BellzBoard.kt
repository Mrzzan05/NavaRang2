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
 * The on-screen Raha bellz.
 *
 * - Bars are laid out physically left-to-right (big/low bar on the left) even though the app UI is RTL.
 * - Bars react on touch DOWN (not on release) so playing feels like a real instrument.
 * - [highlightedBarId] glows; with [showPointer] a bouncing finger also points at it.
 * - [hitTick] changes every time the demo plays a note so repeated notes still "pop".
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
        Box(
            modifier = modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(26.dp))
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFB07A4A), Color(0xFF8B5A33), Color(0xFF6E4524))
                    )
                )
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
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

    val dimAlpha by animateFloatAsState(if (isDimmed) 0.38f else 1f, label = "barAlpha")
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "barPress"
    )
    val pop = remember { Animatable(1f) }
    LaunchedEffect(isTarget, hitTick) {
        if (isTarget) {
            pop.snapTo(0.9f)
            pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
    }

    val shape = RoundedCornerShape(16.dp)

    BoxWithConstraints(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
    ) {
        val barHeight: Dp = maxHeight * (bar.heightFraction * 0.80f)

        if (isTarget) {
            TargetGlow(barHeight = barHeight)
        }

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .height(barHeight)
                .scale(pressScale * pop.value)
                .shadow(if (pressed) 2.dp else 7.dp, shape)
                .clip(shape)
                .background(
                    Brush.horizontalGradient(
                        0f to darken(style.fill, 0.14f),
                        0.30f to lighten(style.fill, 0.30f),
                        0.70f to style.fill,
                        1f to darken(style.fill, 0.18f)
                    )
                )
                .border(
                    width = if (isTarget) 4.dp else 2.dp,
                    color = if (isTarget) Color(0xFFFFF176) else style.border,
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
                    .padding(top = 14.dp, start = 5.dp)
                    .width(4.dp)
                    .fillMaxHeight(0.55f)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = if (pressed) 0.55f else 0.35f))
            )
            // Mounting holes
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.28f))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.28f))
            )
            if (showNoteLetters) {
                Text(
                    text = bar.pitch.symbol,
                    modifier = Modifier.align(Alignment.Center),
                    color = style.content,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black
                )
            }
            // Dimming veil for bars that are not part of the current step
            if (dimAlpha < 1f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF6E4524).copy(alpha = 1f - dimAlpha))
                )
            }
        }

        if (isTarget && showPointer) {
            TargetPointer(barHeight = barHeight)
        }
    }
}

@Composable
private fun BoxScope.TargetGlow(barHeight: Dp) {
    val transition = rememberInfiniteTransition(label = "targetGlow")
    val glow by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glowAlpha"
    )
    Box(
        modifier = Modifier
            .align(Alignment.Center)
            .fillMaxWidth()
            .height(barHeight + 16.dp)
            .scale(1.18f)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFFFFF59D).copy(alpha = glow))
    )
}

@Composable
private fun BoxScope.TargetPointer(barHeight: Dp) {
    val transition = rememberInfiniteTransition(label = "targetPointer")
    val bounce by transition.animateFloat(
        initialValue = 0f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pointerBounce"
    )
    Text(
        text = "👇",
        fontSize = 24.sp,
        modifier = Modifier
            .align(Alignment.Center)
            .offset(y = -(barHeight / 2) - 20.dp - bounce.dp)
    )
}
