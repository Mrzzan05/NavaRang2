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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.ui.theme.GoldGlow
import com.mahsan.navarang.ui.theme.Ink
import com.mahsan.navarang.ui.theme.ParchmentBottom
import com.mahsan.navarang.ui.theme.ParchmentEdge
import com.mahsan.navarang.ui.theme.ParchmentTop
import com.mahsan.navarang.ui.theme.ToyCream
import com.mahsan.navarang.ui.theme.WoodBorder
import com.mahsan.navarang.ui.theme.WoodDeep
import com.mahsan.navarang.ui.theme.WoodLight
import com.mahsan.navarang.ui.theme.WoodMid
import com.mahsan.navarang.ui.theme.WoodText
import com.mahsan.navarang.ui.util.LocalAppLanguage
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Luminous Storybook Glossy Glass Surface.
 * Single-measured Box (NEVER collapses to 0dp!) with zero RenderNode shadow lag = 120 FPS everywhere.
 * Features jewel/milky luminous gradient, 3D tinted base ledge, specular meniscus highlight & prism rim.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    tint: Color? = null,
    elevation: Dp = 5.dp,
    borderWidth: Dp = 2.dp,
    touchPoint: Offset? = null,
    glowBorderColor: Color? = null,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val ledgeDp = (elevation * 0.48f).coerceIn(2.dp, 4.5.dp)

    Box(
        modifier = modifier
            .drawWithCache {
                val ledgePx = ledgeDp.toPx()
                val faceH = (size.height - ledgePx).coerceAtLeast(1f)
                val faceSize = Size(size.width, faceH)
                val outline = shape.createOutline(faceSize, layoutDirection, this)

                val ledgeColor = when {
                    glowBorderColor != null -> lerp(glowBorderColor, Color(0xFF9C5400), 0.35f)
                    tint != null -> lerp(tint, Color(0xFF141B3A), 0.30f).copy(alpha = 0.92f)
                    else -> Color(0x66406299)
                }
                val topFace = if (tint != null) lerp(tint, Color.White, 0.26f) else Color(0xF6FFFFFF)
                val midFace = if (tint != null) tint else Color(0xEEEDF7FF)
                val botFace = if (tint != null) lerp(tint, Color(0xFF1E2952), 0.14f) else Color(0xF2FFFDF6)
                val faceBrush = Brush.verticalGradient(0f to topFace, 0.48f to midFace, 1f to botFace, endY = faceH)
                val shineBrush = Brush.verticalGradient(
                    0f to Color.White.copy(alpha = if (tint != null) 0.46f else 0.85f),
                    1f to Color.White.copy(alpha = 0f),
                    endY = (faceH * 0.42f).coerceAtMost(22.dp.toPx())
                )
                val rimColor = glowBorderColor ?: if (tint != null) Color.White.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.94f)
                val rimStroke = Stroke(width = borderWidth.toPx())
                val haloStroke = Stroke(width = (borderWidth + 3.dp).toPx())
                val shineInsetX = (size.width * 0.08f).coerceAtLeast(5.dp.toPx())
                val shineW = (size.width - shineInsetX * 2f).coerceAtLeast(0f)
                val shineH = (faceH * 0.30f).coerceIn(4.dp.toPx(), 13.dp.toPx())

                onDrawBehind {
                    // Optional golden storybook selection halo
                    if (glowBorderColor != null) {
                        drawOutline(outline, glowBorderColor.copy(alpha = 0.42f), style = haloStroke)
                    }
                    // Tactile 3D bottom ledge (zero elevation-shadow lag)
                    translate(top = ledgePx) {
                        drawOutline(outline, ledgeColor)
                    }
                    // Luminous glossy face
                    drawOutline(outline, faceBrush)
                    // Specular glossy top meniscus pill
                    if (shineW > 4f) {
                        drawRoundRect(
                            brush = shineBrush,
                            topLeft = Offset(shineInsetX, 2.dp.toPx()),
                            size = Size(shineW, shineH),
                            cornerRadius = CornerRadius(shineH * 0.5f)
                        )
                    }
                    // Crisp bright prism rim
                    drawOutline(outline, rimColor, style = rimStroke)
                }
            }
            .padding(bottom = ledgeDp),
        contentAlignment = contentAlignment,
        content = content
    )
}

/**
 * Carved Storybook Wooden Board directly inspired by the Song/World/Instrument panels in the concept art!
 * Single-measured Box with wood grain, brass pins, warm shadow rim, and optional corner wildflowers.
 */
@Composable
fun WoodBoardSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    showBlossoms: Boolean = true,
    contentAlignment: Alignment = Alignment.TopCenter,
    content: @Composable BoxScope.() -> Unit
) {
    val depthDp = 6.dp
    Box(
        modifier = modifier
            .drawWithCache {
                val depthPx = depthDp.toPx()
                val cr = CornerRadius(cornerRadius.toPx())
                val faceH = (size.height - depthPx).coerceAtLeast(1f)
                val faceSize = Size(size.width, faceH)
                val woodBrush = Brush.verticalGradient(
                    0f to WoodLight,
                    0.35f to WoodMid,
                    0.82f to Color(0xFFB56625),
                    1f to WoodDeep,
                    endY = faceH
                )
                val bevelTop = Brush.verticalGradient(
                    0f to Color(0x70FFF0C4),
                    1f to Color.Transparent,
                    endY = 18.dp.toPx()
                )
                val grainColor = Color(0x286B340E)
                val boltColor = Color(0xFFFFD86B)
                val boltRim = Color(0xFF7A410E)
                val borderW = 3.dp.toPx()

                onDrawBehind {
                    // Solid 3D carved wood shadow base
                    drawRoundRect(
                        color = WoodBorder,
                        topLeft = Offset(0f, depthPx),
                        size = faceSize,
                        cornerRadius = cr
                    )
                    // Main warm caramel wood board
                    drawRoundRect(
                        brush = woodBrush,
                        topLeft = Offset.Zero,
                        size = faceSize,
                        cornerRadius = cr
                    )
                    // Subtle warm horizontal wood plank grain lines
                    val plankCount = 4
                    for (i in 1 until plankCount) {
                        val y = faceH * (i / plankCount.toFloat())
                        drawLine(grainColor, Offset(14.dp.toPx(), y), Offset(size.width - 14.dp.toPx(), y), strokeWidth = 1.6.dp.toPx())
                    }
                    // Warm glossy top bevel highlight
                    drawRoundRect(
                        brush = bevelTop,
                        topLeft = Offset(6.dp.toPx(), 2.dp.toPx()),
                        size = Size((size.width - 12.dp.toPx()).coerceAtLeast(0f), 14.dp.toPx()),
                        cornerRadius = CornerRadius(12.dp.toPx())
                    )
                    // Dark carved outer border + bright inner rim
                    drawRoundRect(
                        color = WoodBorder,
                        topLeft = Offset(borderW * 0.5f, borderW * 0.5f),
                        size = Size((size.width - borderW).coerceAtLeast(1f), (faceH - borderW).coerceAtLeast(1f)),
                        cornerRadius = cr,
                        style = Stroke(width = borderW)
                    )
                    // Four tiny golden brass rivets in corners
                    val inset = 13.dp.toPx()
                    val pinR = 3.2.dp.toPx()
                    listOf(
                        Offset(inset, inset),
                        Offset(size.width - inset, inset),
                        Offset(inset, faceH - inset),
                        Offset(size.width - inset, faceH - inset)
                    ).forEach { pt ->
                        drawCircle(boltRim, pinR + 1.2.dp.toPx(), pt)
                        drawCircle(boltColor, pinR, pt)
                    }
                    // Cute blooming corner flowers & leaves framing the bottom edges
                    if (showBlossoms && size.width > 120.dp.toPx() && faceH > 80.dp.toPx()) {
                        val leaf = Color(0xFF4CC662)
                        val leftCorner = Offset(14.dp.toPx(), faceH - 6.dp.toPx())
                        val rightCorner = Offset(size.width - 14.dp.toPx(), faceH - 6.dp.toPx())
                        // Small green leaf tufts
                        drawCircle(leaf, 9.dp.toPx(), Offset(leftCorner.x + 12.dp.toPx(), leftCorner.y))
                        drawCircle(Color(0xFF39A84E), 7.dp.toPx(), Offset(leftCorner.x - 2.dp.toPx(), leftCorner.y - 8.dp.toPx()))
                        drawCircle(leaf, 9.dp.toPx(), Offset(rightCorner.x - 12.dp.toPx(), rightCorner.y))
                        drawCircle(Color(0xFF39A84E), 7.dp.toPx(), Offset(rightCorner.x + 2.dp.toPx(), rightCorner.y - 8.dp.toPx()))

                        // Pink & yellow storybook blossoms
                        drawTinyBlossom(Offset(leftCorner.x + 4.dp.toPx(), leftCorner.y - 2.dp.toPx()), 5.5.dp.toPx(), Color(0xFFFF7EB6))
                        drawTinyBlossom(Offset(leftCorner.x + 20.dp.toPx(), leftCorner.y + 1.dp.toPx()), 4.5.dp.toPx(), Color(0xFFFFD84D))
                        drawTinyBlossom(Offset(rightCorner.x - 4.dp.toPx(), rightCorner.y - 2.dp.toPx()), 5.5.dp.toPx(), Color(0xFFFF7EB6))
                        drawTinyBlossom(Offset(rightCorner.x - 20.dp.toPx(), rightCorner.y + 1.dp.toPx()), 4.5.dp.toPx(), Color(0xFFB388FF))
                    }
                }
            }
            .padding(bottom = depthDp),
        contentAlignment = contentAlignment,
        content = content
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawTinyBlossom(center: Offset, r: Float, petalColor: Color) {
    for (i in 0 until 5) {
        val a = (i * 72.0) * PI / 180.0
        val px = center.x + (cos(a) * r * 0.85f).toFloat()
        val py = center.y + (sin(a) * r * 0.85f).toFloat()
        drawCircle(petalColor, r * 0.56f, Offset(px, py))
    }
    drawCircle(Color(0xFFFFF59D), r * 0.48f, center)
}

/** Carved storybook wooden header sign plaque ("انتخاب آهنگ", "انتخاب دنیا", "انتخاب ساز"). */
@Composable
fun WoodHeaderPlaque(
    title: String,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val depthDp = 4.dp
    Box(
        modifier = modifier
            .drawWithCache {
                val depthPx = depthDp.toPx()
                val faceH = (size.height - depthPx).coerceAtLeast(1f)
                val cr = CornerRadius(18.dp.toPx())
                val brush = Brush.verticalGradient(0f to Color(0xFFF3B86C), 0.5f to WoodLight, 1f to WoodMid, endY = faceH)
                val borderW = 2.5.dp.toPx()
                onDrawBehind {
                    drawRoundRect(WoodBorder, Offset(0f, depthPx), Size(size.width, faceH), cr)
                    drawRoundRect(brush, Offset.Zero, Size(size.width, faceH), cr)
                    drawRoundRect(
                        Color(0x66FFF4CE),
                        Offset(10.dp.toPx(), 2.5.dp.toPx()),
                        Size((size.width - 20.dp.toPx()).coerceAtLeast(0f), 7.dp.toPx()),
                        CornerRadius(6.dp.toPx())
                    )
                    drawRoundRect(
                        WoodBorder,
                        Offset(borderW * 0.5f, borderW * 0.5f),
                        Size((size.width - borderW).coerceAtLeast(1f), (faceH - borderW).coerceAtLeast(1f)),
                        cr,
                        style = Stroke(width = borderW)
                    )
                }
            }
            .padding(bottom = depthDp)
            .padding(horizontal = 18.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (leadingIcon != null) leadingIcon()
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = WoodText,
                maxLines = 1
            )
        }
    }
}

/** Warm parchment storybook panel (ideal for Parent Gate & Victory dialogs). */
@Composable
fun ParchmentSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val depthDp = 5.dp
    Box(
        modifier = modifier
            .drawWithCache {
                val depthPx = depthDp.toPx()
                val faceH = (size.height - depthPx).coerceAtLeast(1f)
                val cr = CornerRadius(cornerRadius.toPx())
                val bg = Brush.verticalGradient(0f to ParchmentTop, 1f to ParchmentBottom, endY = faceH)
                val borderW = 3.dp.toPx()
                onDrawBehind {
                    drawRoundRect(WoodBorder, Offset(0f, depthPx), Size(size.width, faceH), cr)
                    drawRoundRect(bg, Offset.Zero, Size(size.width, faceH), cr)
                    drawRoundRect(
                        ParchmentEdge,
                        Offset(borderW * 0.5f, borderW * 0.5f),
                        Size((size.width - borderW).coerceAtLeast(1f), (faceH - borderW).coerceAtLeast(1f)),
                        cr,
                        style = Stroke(width = borderW)
                    )
                }
            }
            .padding(bottom = depthDp),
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
    height: Dp = 42.dp,
    fontSize: TextUnit = 13.sp
) {
    if (items.isEmpty()) return
    val currentOnSelect by rememberUpdatedState(onSelect)
    val selectedIndex = items.indexOfFirst { it.key.equals(selectedKey, ignoreCase = true) }.coerceAtLeast(0)
    val activeTint by animateColorAsState(targetValue = items[selectedIndex].activeColor, label = "segTint")
    val activeTop = lerp(activeTint, Color.White, 0.25f)
    val activeLedge = lerp(activeTint, Color.Black, 0.28f)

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
                label = "glossySegmentSlide"
            )

            // Sliding luminous glossy pill indicator (single-Box, zero collapse!)
            Box(
                modifier = Modifier
                    .offset(x = lensOffset)
                    .width(slotW)
                    .fillMaxHeight()
                    .drawWithCache {
                        val depth = 2.dp.toPx()
                        val faceH = (size.height - depth).coerceAtLeast(1f)
                        val cr = CornerRadius(faceH * 0.5f)
                        val brush = Brush.verticalGradient(0f to activeTop, 1f to activeTint, endY = faceH)
                        onDrawBehind {
                            drawRoundRect(activeLedge, Offset(0f, depth), Size(size.width, faceH), cr)
                            drawRoundRect(brush, Offset.Zero, Size(size.width, faceH), cr)
                            drawRoundRect(
                                Color.White.copy(alpha = 0.36f),
                                Offset(size.width * 0.12f, 2.dp.toPx()),
                                Size(size.width * 0.76f, (faceH * 0.30f).coerceAtLeast(3.dp.toPx())),
                                CornerRadius(10.dp.toPx())
                            )
                            drawRoundRect(
                                Color.White.copy(alpha = 0.65f),
                                Offset(0.8.dp.toPx(), 0.8.dp.toPx()),
                                Size((size.width - 1.6.dp.toPx()).coerceAtLeast(1f), (faceH - 1.6.dp.toPx()).coerceAtLeast(1f)),
                                cr,
                                style = Stroke(width = 1.5.dp.toPx())
                            )
                        }
                    }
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

/** Tactile glossy candy 3D button — presses physically into its luminous colored base! */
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
    horizontalPadding: Dp = 14.dp,
    onClick: () -> Unit
) {
    val currentOnClick by rememberUpdatedState(onClick)
    var pressed by remember { mutableStateOf(false) }
    val depth = 4.5.dp
    val offsetY by animateDpAsState(if (pressed) depth else 0.dp, label = "candyBtnDepth")
    val phaseState = LocalAmbientPhase.current
    val shape = RoundedCornerShape(50)

    Box(
        modifier = modifier
            .graphicsLayer {
                if (pulsing && !pressed) {
                    val s = 1f + (0.5f + 0.5f * sin(phaseState.value * 4f * PI.toFloat())) * 0.048f
                    scaleX = s
                    scaleY = s
                }
            }
            .drawWithCache {
                val depthPx = depth.toPx()
                val baseH = (size.height - depthPx).coerceAtLeast(1f)
                val cr = CornerRadius(baseH * 0.5f)
                onDrawBehind {
                    drawRoundRect(
                        color = edge,
                        topLeft = Offset(0f, depthPx),
                        size = Size(size.width, baseH),
                        cornerRadius = cr
                    )
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { pressed = true; tryAwaitRelease(); pressed = false },
                    onTap = { currentOnClick() }
                )
            }
            .padding(bottom = depth)
    ) {
        // Glossy candy button face
        Box(
            modifier = Modifier
                .offset(y = offsetY)
                .height(height)
                .clip(shape)
                .drawWithCache {
                    val topCol = lerp(face, Color.White, 0.28f)
                    val botCol = lerp(face, edge, 0.24f)
                    val brush = Brush.verticalGradient(0f to topCol, 0.55f to face, 1f to botCol)
                    val shine = Brush.verticalGradient(0f to Color.White.copy(alpha = 0.52f), 1f to Color.Transparent, endY = size.height * 0.44f)
                    onDrawBehind {
                        drawRect(brush)
                        drawRoundRect(
                            brush = shine,
                            topLeft = Offset(size.width * 0.08f, 2.5.dp.toPx()),
                            size = Size(size.width * 0.84f, size.height * 0.34f),
                            cornerRadius = CornerRadius(size.height * 0.2f)
                        )
                    }
                }
                .border(2.dp, Color.White.copy(alpha = 0.72f), shape)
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

/** Glossy jewel dock button with short label — matches the Title Hub bottom dock in concept art! */
@Composable
fun GlossyDockOrb(
    label: String,
    faceColor: Color,
    edgeColor: Color,
    modifier: Modifier = Modifier,
    orbSize: Dp = 54.dp,
    onClick: () -> Unit,
    icon: @Composable BoxScope.() -> Unit
) {
    val currentOnClick by rememberUpdatedState(onClick)
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) 0.90f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "dockOrbPress")

    Column(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { pressed = true; tryAwaitRelease(); pressed = false },
                    onTap = { currentOnClick() }
                )
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        LiquidGlassSurface(
            modifier = Modifier.size(orbSize),
            shape = RoundedCornerShape(18.dp),
            tint = faceColor,
            elevation = if (pressed) 2.dp else 7.dp,
            borderWidth = 2.2.dp,
            content = icon
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(edgeColor.copy(alpha = 0.88f))
                .border(1.2.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(50))
                .padding(horizontal = 8.dp, vertical = 1.5.dp)
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
fun LiquidHomeButton(onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = 44.dp, showLabel: Boolean = false) {
    val lang = LocalAppLanguage.current
    val currentOnClick by rememberUpdatedState(onClick)
    var pressed by remember { mutableStateOf(false) }
    val scale = animateFloatAsState(if (pressed) 0.90f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "homePress")
    LiquidGlassSurface(
        modifier = modifier
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .size(width = if (showLabel) size + 8.dp else size, height = size)
            .pointerInput(Unit) {
                detectTapGestures(onPress = { pressed = true; tryAwaitRelease(); pressed = false }, onTap = { currentOnClick() })
            },
        shape = RoundedCornerShape(16.dp),
        elevation = if (pressed) 2.dp else 6.dp
    ) {
        if (showLabel) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                HomeCottageIcon(modifier = Modifier.size(size * 0.56f))
                Text(
                    text = if (lang.isPersian) "خانه" else "Home",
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

@Composable
fun LiquidRoundButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    tint: Color? = null,
    glowBorderColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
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
        glowBorderColor = glowBorderColor,
        elevation = if (pressed) 2.dp else 6.dp,
        content = content
    )
}

@Composable
fun RoundIconButton(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    tint: Color = Ink,
    surfaceTint: Color? = null,
    onClick: () -> Unit
) {
    LiquidRoundButton(onClick = onClick, modifier = modifier, size = size, tint = surfaceTint) {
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
        glowBorderColor = if (selected) GoldGlow.copy(alpha = 0.65f) else null,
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
