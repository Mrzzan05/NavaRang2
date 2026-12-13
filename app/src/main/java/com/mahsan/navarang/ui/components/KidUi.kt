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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.ui.theme.GlassBorderBright
import com.mahsan.navarang.ui.theme.GlassBorderSoft
import com.mahsan.navarang.ui.theme.GlassFillBottom
import com.mahsan.navarang.ui.theme.GlassFillMid
import com.mahsan.navarang.ui.theme.GlassFillTop
import com.mahsan.navarang.ui.theme.Ink

/**
 * Translucent Liquid Glass container with prismatic specular border, curved upper liquid sheen,
 * and subtle bottom refractive light catch. Works smoothly on minSdk 24+.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    tint: Color? = null,
    elevation: Dp = 8.dp,
    borderWidth: Dp = 1.5.dp,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val bgBrush = if (tint != null) {
        Brush.verticalGradient(
            0f to lerp(tint, Color.White, 0.52f).copy(alpha = 0.88f),
            0.48f to tint.copy(alpha = 0.78f),
            1f to lerp(tint, Color.Black, 0.08f).copy(alpha = 0.86f)
        )
    } else {
        Brush.verticalGradient(
            0f to GlassFillTop,
            0.52f to GlassFillMid,
            1f to GlassFillBottom
        )
    }

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            GlassBorderBright,
            tint?.let { lerp(it, Color.White, 0.72f).copy(alpha = 0.75f) } ?: GlassBorderSoft,
            Color.White.copy(alpha = 0.90f)
        )
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = (tint ?: Color(0xFF1F63B0)).copy(alpha = 0.28f),
                spotColor = (tint ?: Color(0xFF1F63B0)).copy(alpha = 0.34f)
            )
            .clip(shape)
            .background(bgBrush)
            .drawBehind {
                val insetX = size.width * 0.05f
                val glossH = (size.height * 0.44f).coerceAtLeast(6.dp.toPx())
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.62f),
                            Color.White.copy(alpha = 0.04f)
                        ),
                        startY = 0f,
                        endY = glossH
                    ),
                    topLeft = Offset(insetX, 1.5.dp.toPx()),
                    size = Size(size.width - insetX * 2f, glossH),
                    cornerRadius = CornerRadius(glossH * 0.55f)
                )
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.24f)),
                        startY = size.height * 0.72f,
                        endY = size.height
                    )
                )
            }
            .border(borderWidth, borderBrush, shape),
        contentAlignment = contentAlignment,
        content = content
    )
}

/**
 * Glossy Liquid Candy Glass button with squishy spring compression, luminous translucent color,
 * inner specular meniscus, and custom animated icon support.
 */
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
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "glassBtnScale"
    )
    val depth = 3.5.dp
    val offsetY by animateDpAsState(if (pressed) depth else 0.dp, label = "glassBtnDepth")
    val shape = RoundedCornerShape(50)

    Box(
        modifier = modifier
            .scale(pressScale)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = { onClick() }
                )
            }
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = depth)
                .shadow(if (pressed) 2.dp else 8.dp, shape, ambientColor = edge, spotColor = edge)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(edge.copy(alpha = 0.92f), lerp(edge, Color.Black, 0.16f))
                    )
                )
        )
        Box(
            modifier = Modifier
                .padding(bottom = depth)
                .offset(y = offsetY)
                .height(height)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        0f to lerp(face, Color.White, 0.34f),
                        0.48f to face,
                        1f to lerp(face, edge, 0.55f)
                    )
                )
                .drawBehind {
                    val glossH = size.height * 0.48f
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.58f), Color.White.copy(alpha = 0.03f)),
                            startY = 0f,
                            endY = glossH
                        ),
                        topLeft = Offset(size.width * 0.06f, 2.dp.toPx()),
                        size = Size(size.width * 0.88f, glossH),
                        cornerRadius = CornerRadius(glossH * 0.6f)
                    )
                }
                .border(
                    width = 1.5.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.92f), Color.White.copy(alpha = 0.30f))
                    ),
                    shape = shape
                )
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                if (iconContent != null) {
                    iconContent()
                    Spacer(modifier = Modifier.width(6.dp))
                } else if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size((fontSize.value + 7f).dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = label,
                    color = contentColor,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }
        }
    }
}

/** Cozy Liquid Glass Cottage Home button matching the redesigned UI. */
@Composable
fun LiquidHomeButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    showLabel: Boolean = false
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "homePress"
    )
    LiquidGlassSurface(
        modifier = modifier
            .scale(scale)
            .size(width = if (showLabel) size + 8.dp else size, height = size)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = { onClick() }
                )
            },
        shape = RoundedCornerShape(18.dp),
        elevation = if (pressed) 2.dp else 8.dp
    ) {
        if (showLabel) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                HomeCottageIcon(modifier = Modifier.size(size * 0.56f))
                Text(
                    text = "خانه",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    color = Ink,
                    lineHeight = 10.sp
                )
            }
        } else {
            HomeCottageIcon(modifier = Modifier.size(size * 0.72f))
        }
    }
}

/** Round Liquid Glass orb holding any custom animated composable icon. */
@Composable
fun LiquidRoundButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    tint: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "orbPress"
    )
    LiquidGlassSurface(
        modifier = modifier
            .scale(scale)
            .size(size)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = { onClick() }
                )
            },
        shape = CircleShape,
        tint = tint,
        elevation = if (pressed) 2.dp else 7.dp,
        content = content
    )
}

/** Round Liquid Glass orb holding a vector icon. */
@Composable
fun RoundIconButton(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    tint: Color = Ink,
    onClick: () -> Unit
) {
    LiquidRoundButton(onClick = onClick, modifier = modifier, size = size) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size * 0.54f)
        )
    }
}

/** Translucent Liquid Glass pill chip with optional animated leading icon. */
@Composable
fun KidChip(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    height: Dp = 38.dp,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "chipScale"
    )
    val animatedTint by animateColorAsState(
        targetValue = if (selected) selectedColor else Color.Transparent,
        label = "chipColor"
    )
    val shape = RoundedCornerShape(50)

    LiquidGlassSurface(
        modifier = modifier
            .scale(scale)
            .height(height)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = { onClick() }
                )
            },
        shape = shape,
        tint = if (selected) animatedTint else null,
        elevation = if (selected) 7.dp else 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                leadingIcon()
            }
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = if (selected) Color.White else Ink,
                maxLines = 1
            )
        }
    }
}
