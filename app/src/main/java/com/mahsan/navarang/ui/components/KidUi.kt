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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    tint: Color? = null,
    elevation: Dp = 8.dp,
    borderWidth: Dp = 1.6.dp,
    touchPoint: Offset? = null,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val shadowColor = (tint ?: Color(0xFF1B5CA8)).copy(alpha = 0.28f)
    val borderBrush = remember(tint) {
        if (tint != null) {
            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.96f), lerp(tint, Color.White, 0.72f).copy(alpha = 0.80f), Color(0x99A5F3FC), Color.White.copy(alpha = 0.92f)))
        } else {
            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.96f), Color(0xB8B8E6FF), Color(0x99F8C8E8), Color.White.copy(alpha = 0.92f)))
        }
    }

    Box(
        modifier = modifier
            .shadow(elevation = elevation, shape = shape, ambientColor = shadowColor, spotColor = shadowColor)
            .clip(shape)
            .drawWithCache {
                val baseFill = if (tint != null) {
                    Brush.verticalGradient(0f to lerp(tint, Color.White, 0.48f).copy(alpha = 0.90f), 0.45f to tint.copy(alpha = 0.80f), 1f to lerp(tint, Color.Black, 0.10f).copy(alpha = 0.88f))
                } else {
                    Brush.verticalGradient(0f to Color(0xD9FFFFFF), 0.46f to Color(0x7EE6F5FF), 1f to Color(0xB8F0FAFF))
                }
                val prismSheen = Brush.linearGradient(listOf(Color(0x22A5F3FC), Color(0x18FFFFFF), Color(0x20FBCFE8), Color(0x1AE0F2FE)), Offset.Zero, Offset(size.width, size.height))
                val insetX = size.width * 0.045f
                val glossH = (size.height * 0.44f).coerceAtLeast(6.dp.toPx())
                val meniscusBrush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.68f), Color.White.copy(alpha = 0.04f)), 0f, glossH)
                val bottomCaustic = Brush.verticalGradient(listOf(Color.Transparent, (tint?.let { lerp(it, Color.White, 0.65f) } ?: Color.White).copy(alpha = 0.30f)), size.height * 0.70f, size.height)
                onDrawBehind {
                    drawRect(brush = baseFill)
                    drawRect(brush = prismSheen)
                    drawRoundRect(meniscusBrush, Offset(insetX, 1.5.dp.toPx()), Size(size.width - insetX * 2f, glossH), CornerRadius(glossH * 0.55f))
                    drawRect(brush = bottomCaustic)
                    if (touchPoint != null) {
                        val r = size.maxDimension * 0.42f
                        drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.55f), Color.Transparent), touchPoint, r), r, touchPoint)
                    }
                }
            }
            .border(borderWidth, borderBrush, shape),
        contentAlignment = contentAlignment,
        content = content
    )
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
    height: Dp = 40.dp,
    fontSize: TextUnit = 13.sp
) {
    if (items.isEmpty()) return
    val currentOnSelect by rememberUpdatedState(onSelect)
    val selectedIndex = items.indexOfFirst { it.key.equals(selectedKey, ignoreCase = true) }.coerceAtLeast(0)
    val activeTint by animateColorAsState(targetValue = items[selectedIndex].activeColor, label = "segTint")

    LiquidGlassSurface(modifier = modifier.height(height), shape = RoundedCornerShape(50), elevation = 6.dp, borderWidth = 1.5.dp, contentAlignment = Alignment.CenterStart) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(3.dp)) {
            val slotW = maxWidth / items.size
            val lensOffset by animateDpAsState(slotW * selectedIndex, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow), label = "liquidLensSlide")

            Box(
                modifier = Modifier
                    .offset(x = lensOffset)
                    .width(slotW)
                    .fillMaxHeight()
                    .shadow(5.dp, RoundedCornerShape(50), ambientColor = activeTint, spotColor = activeTint)
                    .clip(RoundedCornerShape(50))
                    .drawWithCache {
                        val lensFill = Brush.verticalGradient(0f to lerp(activeTint, Color.White, 0.36f), 0.48f to activeTint, 1f to lerp(activeTint, Color.Black, 0.14f))
                        val lensGloss = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.62f), Color.White.copy(alpha = 0.04f)), 0f, size.height * 0.50f)
                        onDrawBehind {
                            drawRect(lensFill)
                            drawRoundRect(lensGloss, Offset(size.width * 0.08f, 1.5.dp.toPx()), Size(size.width * 0.84f, size.height * 0.46f), CornerRadius(size.height * 0.4f))
                        }
                    }
                    .border(1.2.dp, Color.White.copy(alpha = 0.88f), RoundedCornerShape(50))
            )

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
                                Text(text = item.label, fontSize = fontSize, fontWeight = FontWeight.Black, color = if (isSelected) Color.White else Ink, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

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
    horizontalPadding: Dp = 12.dp,
    onClick: () -> Unit
) {
    val currentOnClick by rememberUpdatedState(onClick)
    var pressed by remember { mutableStateOf(false) }
    var touchOffset by remember { mutableStateOf<Offset?>(null) }
    val pressScale = animateFloatAsState(if (pressed) 0.92f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium), label = "glassBtnScale")
    val phaseState = LocalAmbientPhase.current
    val depth = 3.5.dp
    val offsetY by animateDpAsState(if (pressed) depth else 0.dp, label = "glassBtnDepth")
    val shape = RoundedCornerShape(50)

    Box(
        modifier = modifier
            .graphicsLayer {
                val pulseBoost = if (pulsing && !pressed) 1f + (0.5f + 0.5f * sin(phaseState.value * 4f * PI.toFloat())) * 0.045f else 1f
                val s = pressScale.value * pulseBoost
                scaleX = s
                scaleY = s
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { pos -> pressed = true; touchOffset = pos; tryAwaitRelease(); pressed = false; touchOffset = null },
                    onTap = { currentOnClick() }
                )
            }
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = depth)
                .shadow(if (pressed) 2.dp else if (pulsing) 11.dp else 8.dp, shape, ambientColor = edge, spotColor = edge)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(edge.copy(alpha = 0.92f), lerp(edge, Color.Black, 0.16f))))
        )
        Box(
            modifier = Modifier
                .padding(bottom = depth)
                .offset(y = offsetY)
                .height(height)
                .clip(shape)
                .drawWithCache {
                    val fill = Brush.verticalGradient(0f to lerp(face, Color.White, 0.36f), 0.48f to face, 1f to lerp(face, edge, 0.55f))
                    val glossH = size.height * 0.48f
                    val gloss = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.62f), Color.White.copy(alpha = 0.03f)), 0f, glossH)
                    onDrawBehind {
                        drawRect(fill)
                        drawRoundRect(gloss, Offset(size.width * 0.06f, 2.dp.toPx()), Size(size.width * 0.88f, glossH), CornerRadius(glossH * 0.6f))
                        val tp = touchOffset
                        if (tp != null) {
                            val r = size.maxDimension * 0.48f
                            drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.48f), Color.Transparent), tp, r), r, tp)
                        }
                    }
                }
                .border(1.5.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.94f), Color.White.copy(alpha = 0.32f))), shape)
                .padding(horizontal = horizontalPadding),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                if (iconContent != null) {
                    iconContent()
                    if (label.isNotEmpty()) Spacer(modifier = Modifier.width(5.dp))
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
fun LiquidHomeButton(onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = 46.dp, showLabel: Boolean = false) {
    val currentOnClick by rememberUpdatedState(onClick)
    var pressed by remember { mutableStateOf(false) }
    var touchOffset by remember { mutableStateOf<Offset?>(null) }
    val scale = animateFloatAsState(if (pressed) 0.90f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "homePress")
    LiquidGlassSurface(
        modifier = modifier
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .size(width = if (showLabel) size + 6.dp else size, height = size)
            .pointerInput(Unit) {
                detectTapGestures(onPress = { pos -> pressed = true; touchOffset = pos; tryAwaitRelease(); pressed = false; touchOffset = null }, onTap = { currentOnClick() })
            },
        shape = RoundedCornerShape(18.dp),
        elevation = if (pressed) 2.dp else 8.dp,
        touchPoint = touchOffset
    ) {
        if (showLabel) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                HomeCottageIcon(modifier = Modifier.size(size * 0.58f))
                Text(text = "خانه", fontSize = 9.sp, fontWeight = FontWeight.Black, color = Ink, lineHeight = 10.sp)
            }
        } else {
            HomeCottageIcon(modifier = Modifier.size(size * 0.76f))
        }
    }
}

@Composable
fun LiquidRoundButton(onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = 44.dp, tint: Color? = null, content: @Composable BoxScope.() -> Unit) {
    val currentOnClick by rememberUpdatedState(onClick)
    var pressed by remember { mutableStateOf(false) }
    var touchOffset by remember { mutableStateOf<Offset?>(null) }
    val scale = animateFloatAsState(if (pressed) 0.90f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "orbPress")
    LiquidGlassSurface(
        modifier = modifier
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .size(size)
            .pointerInput(Unit) {
                detectTapGestures(onPress = { pos -> pressed = true; touchOffset = pos; tryAwaitRelease(); pressed = false; touchOffset = null }, onTap = { currentOnClick() })
            },
        shape = CircleShape,
        tint = tint,
        elevation = if (pressed) 2.dp else 7.dp,
        touchPoint = touchOffset,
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
    height: Dp = 38.dp,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val currentOnClick by rememberUpdatedState(onClick)
    var pressed by remember { mutableStateOf(false) }
    var touchOffset by remember { mutableStateOf<Offset?>(null) }
    val scale = animateFloatAsState(if (pressed) 0.94f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "chipScale")
    val animatedTint by animateColorAsState(if (selected) selectedColor else Color.Transparent, label = "chipColor")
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
                    detectTapGestures(onPress = { pos -> pressed = true; touchOffset = pos; tryAwaitRelease(); pressed = false; touchOffset = null }, onTap = { currentOnClick() })
                }
            },
        shape = RoundedCornerShape(50),
        tint = if (selected) animatedTint else null,
        elevation = if (selected) 7.dp else 4.dp,
        touchPoint = touchOffset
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
