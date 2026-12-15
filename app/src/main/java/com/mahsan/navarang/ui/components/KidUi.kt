package com.mahsan.navarang.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.ui.theme.Ink
import com.mahsan.navarang.ui.theme.ToyBorder
import com.mahsan.navarang.ui.theme.ToyCream
import com.mahsan.navarang.ui.theme.ToyLedge
import kotlin.math.PI
import kotlin.math.sin

/**
 * Tactile opaque Toy-Box container with crisp solid 3D bottom ledge.
 * Zero RenderNode elevation shadows = locked 120 FPS even on scrolling grids & budget phones!
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    tint: Color? = null,
    elevation: Dp = 4.dp,
    borderWidth: Dp = 2.dp,
    touchPoint: Offset? = null,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val faceColor = tint ?: ToyCream
    val ledgeColor = if (tint != null) lerp(tint, Color.Black, 0.24f) else ToyLedge
    val borderColor = if (tint != null) lerp(tint, Color.White, 0.42f) else ToyBorder
    val ledgeDp = (elevation * 0.45f).coerceIn(2.5.dp, 4.5.dp)

    Box(modifier = modifier) {
        // Solid 3D toy base ledge (replaces expensive GPU elevation shadow!)
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = ledgeDp)
                .clip(shape)
                .background(ledgeColor)
        )
        // Crisp opaque toy face with subtle top candy highlight
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(bottom = ledgeDp)
                .clip(shape)
                .background(faceColor)
                .drawWithCache {
                    val highlight = Color.White.copy(alpha = if (tint != null) 0.24f else 0.72f)
                    onDrawBehind {
                        drawRoundRect(
                            color = highlight,
                            topLeft = Offset(size.width * 0.06f, 2.dp.toPx()),
                            size = Size(size.width * 0.88f, (size.height * 0.26f).coerceAtMost(10.dp.toPx())),
                            cornerRadius = CornerRadius(12.dp.toPx())
                        )
                    }
                }
                .border(borderWidth, borderColor, shape),
            contentAlignment = contentAlignment,
            content = content
        )
    }
}

data class LiquidSegmentItem(
    val key: String,
    val label: String = "",
    val activeColor: Color,
    val icon: (@Composable (selected: Boolean) -> Unit)? = null
)

@Composable
fun LiquidSegmentedControl(
    items: List<LiquidSegmentItem>,
    selectedKey: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 42.dp,
    fontSize: TextUnit = 13.sp
) {
    if (items.isEmpty()) return
    val currentOnSelect by rememberUpdatedState(onSelect)
    val selectedIndex = items.indexOfFirst { it.key.equals(selectedKey, ignoreCase = true) }.coerceAtLeast(0)
    val activeTint by animateColorAsState(targetValue = items[selectedIndex].activeColor, label = "segTint")
    val activeLedge = lerp(activeTint, Color.Black, 0.24f)

    LiquidGlassSurface(
        modifier = modifier.height(height),
        shape = RoundedCornerShape(50),
        elevation = 5.dp,
        borderWidth = 2.dp,
        contentAlignment = Alignment.CenterStart
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(3.dp)) {
            val slotW = maxWidth / items.size
            val lensOffset by animateDpAsState(
                targetValue = slotW * selectedIndex,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                label = "toySegmentSlide"
            )

            Box(
                modifier = Modifier
                    .offset(x = lensOffset)
                    .width(slotW)
                    .fillMaxHeight()
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(top = 2.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(activeLedge)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(bottom = 2.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(activeTint)
                        .border(1.5.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(50))
                )
            }

            Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                items.forEachIndexed { idx, item ->
                    val isSelected = idx == selectedIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(50))
                            .pointerInput(item.key) { detectTapGestures(onTap = { currentOnSelect(item.key) }) },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            item.icon?.invoke(isSelected)
                            if (item.label.isNotEmpty()) {
                                Text(
                                    text = item.label,
                                    fontSize = fontSize,
                                    fontWeight = FontWeight.Black,
                                    color = if (isSelected) Color.White else Ink,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Tactile chunky 3D Toy-Box button that physically presses down into its solid colored ledge! */
@Composable
fun ChunkyButton(
    label: String,
    face: Color,
    edge: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconContent: (@Composable () -> Unit)? = null,
    contentColor: Color = Color.White,
    height: Dp = 44.dp,
    fontSize: TextUnit = 14.sp,
    pulsing: Boolean = false,
    horizontalPadding: Dp = 13.dp,
    onClick: () -> Unit
) {
    val currentOnClick by rememberUpdatedState(onClick)
    var pressed by remember { mutableStateOf(false) }
    val depth = 4.dp
    val offsetY by animateDpAsState(if (pressed) depth else 0.dp, label = "toyBtnDepth")
    val phaseState = LocalAmbientPhase.current
    val shape = RoundedCornerShape(50)

    Box(
        modifier = modifier
            .graphicsLayer {
                if (pulsing && !pressed) {
                    val s = 1f + (0.5f + 0.5f * sin(phaseState.value * 4f * PI.toFloat())) * 0.045f
                    scaleX = s
                    scaleY = s
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { pressed = true; tryAwaitRelease(); pressed = false },
                    onTap = { currentOnClick() }
                )
            }
    ) {
        // Solid 3D bottom ledge
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = depth)
                .clip(shape)
                .background(edge)
        )
        // Chunky tactile button face
        Box(
            modifier = Modifier
                .padding(bottom = depth)
                .offset(y = offsetY)
                .height(height)
                .clip(shape)
                .background(face)
                .drawWithCache {
                    val shine = Color.White.copy(alpha = 0.28f)
                    onDrawBehind {
                        drawRoundRect(
                            color = shine,
                            topLeft = Offset(size.width * 0.08f, 2.5.dp.toPx()),
                            size = Size(size.width * 0.84f, size.height * 0.30f),
                            cornerRadius = CornerRadius(14.dp.toPx())
                        )
                    }
                }
                .border(2.dp, Color.White.copy(alpha = 0.65f), shape)
                .padding(horizontal = horizontalPadding),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                if (iconContent != null) {
                    iconContent()
                    if (label.isNotEmpty()) Spacer(modifier = Modifier.width(6.dp))
                } else if (icon != null) {
                    Icon(icon, null, tint = contentColor, modifier = Modifier.size((fontSize.value + 7f).dp))
                    if (label.isNotEmpty()) Spacer(modifier = Modifier.width(5.dp))
                }
                if (label.isNotEmpty()) {
                    Text(text = label, color = contentColor, fontSize = fontSize, fontWeight = FontWeight.Black, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun LiquidHomeButton(onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = 44.dp, showLabel: Boolean = false) {
    val currentOnClick by rememberUpdatedState(onClick)
    var pressed by remember { mutableStateOf(false) }
    val scale = animateFloatAsState(if (pressed) 0.90f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "homePress")
    LiquidGlassSurface(
        modifier = modifier
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .size(width = if (showLabel) size + 6.dp else size, height = size)
            .pointerInput(Unit) {
                detectTapGestures(onPress = { pressed = true; tryAwaitRelease(); pressed = false }, onTap = { currentOnClick() })
            },
        shape = RoundedCornerShape(16.dp),
        elevation = if (pressed) 2.dp else 6.dp
    ) {
        if (showLabel) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                HomeCottageIcon(modifier = Modifier.size(size * 0.56f))
                Text(text = "خانه", fontSize = 9.sp, fontWeight = FontWeight.Black, color = Ink, lineHeight = 10.sp)
            }
        } else {
            HomeCottageIcon(modifier = Modifier.size(size * 0.72f))
        }
    }
}

@Composable
fun LiquidRoundButton(onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = 44.dp, tint: Color? = null, content: @Composable BoxScope.() -> Unit) {
    val currentOnClick by rememberUpdatedState(onClick)
    var pressed by remember { mutableStateOf(false) }
    val scale = animateFloatAsState(if (pressed) 0.90f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "orbPress")
    LiquidGlassSurface(
        modifier = modifier
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .size(size)
            .pointerInput(Unit) {
                detectTapGestures(onPress = { pressed = true; tryAwaitRelease(); pressed = false }, onTap = { currentOnClick() })
            },
        shape = CircleShape,
        tint = tint,
        elevation = if (pressed) 2.dp else 6.dp,
        content = content
    )
}

@Composable
fun RoundIconButton(icon: ImageVector, modifier: Modifier = Modifier, size: Dp = 44.dp, tint: Color = Ink, onClick: () -> Unit) {
    LiquidRoundButton(onClick = onClick, modifier = modifier, size = size) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(size * 0.54f))
    }
}

@Composable
fun KidChip(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    height: Dp = 40.dp,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val currentOnClick by rememberUpdatedState(onClick)
    var pressed by remember { mutableStateOf(false) }
    val scale = animateFloatAsState(if (pressed) 0.93f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "chipScale")
    val animatedTint by animateColorAsState(if (selected) selectedColor else ToyCream, label = "chipColor")
    LiquidGlassSurface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                alpha = if (enabled) 1f else 0.52f
            }
            .height(height)
            .pointerInput(enabled) {
                if (enabled) {
                    detectTapGestures(onPress = { pressed = true; tryAwaitRelease(); pressed = false }, onTap = { currentOnClick() })
                }
            },
        shape = RoundedCornerShape(50),
        tint = if (selected) animatedTint else null,
        elevation = if (selected) 6.dp else 5.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (label.isEmpty()) 9.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (leadingIcon != null) leadingIcon()
            if (label.isNotEmpty()) {
                Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Black, color = if (selected) Color.White else Ink, maxLines = 1)
            }
        }
    }
}
