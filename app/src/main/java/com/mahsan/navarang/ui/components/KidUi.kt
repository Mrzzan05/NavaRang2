package com.mahsan.navarang.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.ui.theme.Ink

/**
 * Big, soft "candy" button with a darker bottom edge that squishes down when pressed.
 * Built on raw pointer input so it also reacts instantly (on touch down visuals, on tap action).
 */
@Composable
fun ChunkyButton(
    label: String,
    face: Color,
    edge: Color,
    modifier: Modifier = Modifier,
    emoji: String? = null,
    contentColor: Color = Color.White,
    height: Dp = 46.dp,
    fontSize: TextUnit = 15.sp,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val depth = 5.dp
    val offsetY by animateDpAsState(if (pressed) depth else 0.dp, label = "chunkyDepth")
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier.pointerInput(Unit) {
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
                .clip(shape)
                .background(edge)
        )
        Box(
            modifier = Modifier
                .padding(bottom = depth)
                .offset(y = offsetY)
                .height(height)
                .clip(shape)
                .background(face)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                if (emoji != null) {
                    Text(text = emoji, fontSize = (fontSize.value + 5f).sp)
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = label,
                    color = contentColor,
                    fontSize = fontSize,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
    }
}

/** Round white button holding a single emoji (back, settings, ...). */
@Composable
fun RoundEmojiButton(
    emoji: String,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .size(size)
            .offset(y = if (pressed) 3.dp else 0.dp)
            .shadow(if (pressed) 1.dp else 5.dp, CircleShape)
            .clip(CircleShape)
            .background(Color.White)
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
        contentAlignment = Alignment.Center
    ) {
        Text(text = emoji, fontSize = (size.value * 0.5f).sp)
    }
}

/** Pill chip used for filters / toggles. */
@Composable
fun KidChip(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(shape)
            .background(if (selected) selectedColor else Color.White.copy(alpha = 0.85f))
            .border(2.dp, if (selected) Color.White else Color(0xFFD7DBF5), shape)
            .pointerInput(Unit) { detectTapGestures(onTap = { onClick() }) }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (selected) Color.White else Ink,
            maxLines = 1
        )
    }
}
