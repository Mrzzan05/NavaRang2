package com.mahsan.navarang.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.data.model.WorldTheme
import com.mahsan.navarang.ui.components.LiquidHomeButton
import com.mahsan.navarang.ui.components.RoundIconButton
import com.mahsan.navarang.ui.components.WoodBoardSurface
import com.mahsan.navarang.ui.components.WoodHeaderPlaque
import com.mahsan.navarang.ui.components.WorldThemeIcon
import com.mahsan.navarang.ui.components.backgroundDrawableRes
import com.mahsan.navarang.ui.theme.GoldGlow
import com.mahsan.navarang.ui.theme.Grape
import com.mahsan.navarang.ui.theme.Mint
import com.mahsan.navarang.ui.theme.Ocean
import com.mahsan.navarang.ui.theme.WoodText
import com.mahsan.navarang.ui.util.AppStrings
import com.mahsan.navarang.ui.util.LocalAppLanguage

/**
 * Storybook 4-World Selection screen matching the middle-center concept art panel:
 * Carved wooden frame with 4 lush illustrated portal cards & golden glow on active world.
 */
@Composable
fun WorldSelectScreen(
    selectedWorld: WorldTheme,
    onSelectWorld: (WorldTheme) -> Unit,
    onBack: () -> Unit
) {
    val lang = LocalAppLanguage.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoundIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                tint = Color.White,
                surfaceTint = Grape,
                onClick = onBack
            )
            WoodHeaderPlaque(
                title = AppStrings.selectWorld(lang),
                leadingIcon = {
                    WorldThemeIcon(world = selectedWorld, modifier = Modifier.size(26.dp))
                }
            )
            LiquidHomeButton(onClick = onBack, size = 44.dp)
        }

        // Carved Wooden Board with 4 Illustrated World Cards
        WoodBoardSurface(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            cornerRadius = 28.dp,
            showBlossoms = true,
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WorldTheme.entries.forEach { world ->
                    WorldPortalCard(
                        world = world,
                        title = AppStrings.worldName(world, lang),
                        selected = world == selectedWorld,
                        onClick = { onSelectWorld(world) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun WorldPortalCard(
    world: WorldTheme,
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnClick by rememberUpdatedState(onClick)
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.94f
            selected -> 1.035f
            else -> 0.985f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "worldPortalScale"
    )

    val bannerBg = when (world) {
        WorldTheme.SKY -> Brush.horizontalGradient(listOf(Color(0xFFFFF5D6), Color(0xFFFFE7A8)))
        WorldTheme.OCEAN -> Brush.horizontalGradient(listOf(Color(0xFFD8F7FF), Color(0xFFB5ECFF)))
        WorldTheme.NIGHT -> Brush.horizontalGradient(listOf(Color(0xFFE7DEFF), Color(0xFFD4C4FF)))
        WorldTheme.FOREST -> Brush.horizontalGradient(listOf(Color(0xFFE3FAD8), Color(0xFFC5F2B8)))
    }
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .border(
                width = if (selected) 4.dp else 2.5.dp,
                color = if (selected) GoldGlow else Color.White.copy(alpha = 0.88f),
                shape = shape
            )
            .pointerInput(world.id) {
                detectTapGestures(
                    onPress = { pressed = true; tryAwaitRelease(); pressed = false },
                    onTap = { currentOnClick() }
                )
            }
    ) {
        // Painted illustrated world portrait
        Image(
            painter = painterResource(world.backgroundDrawableRes()),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle top glossy highlight veil
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.28f)
                .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.34f), Color.Transparent)))
        )

        // Selected golden glow checkmark badge
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Mint)
                    .border(2.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(19.dp))
            }
        }

        // Cream storybook title banner pinned neatly at bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(7.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(bannerBg)
                .border(1.5.dp, if (selected) Ocean else Color.White, RoundedCornerShape(14.dp))
                .padding(horizontal = 6.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = WoodText,
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 16.sp
            )
        }
    }
}
