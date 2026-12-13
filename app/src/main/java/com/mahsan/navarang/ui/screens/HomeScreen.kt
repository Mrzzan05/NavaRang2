package com.mahsan.navarang.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.data.model.ColorProfile
import com.mahsan.navarang.data.model.Pitch
import com.mahsan.navarang.data.model.Song
import com.mahsan.navarang.ui.components.ChunkyButton
import com.mahsan.navarang.ui.components.DifficultyBadgeIcon
import com.mahsan.navarang.ui.components.GlossyStarIcon
import com.mahsan.navarang.ui.components.KidChip
import com.mahsan.navarang.ui.components.LiquidGlassSurface
import com.mahsan.navarang.ui.components.LiquidRoundButton
import com.mahsan.navarang.ui.components.NavarangLogoBadge
import com.mahsan.navarang.ui.components.SettingsGearIcon
import com.mahsan.navarang.ui.components.SongMascotIcon
import com.mahsan.navarang.ui.components.XylophoneMiniIcon
import com.mahsan.navarang.ui.theme.Grape
import com.mahsan.navarang.ui.theme.Ink
import com.mahsan.navarang.ui.theme.InkSoft
import com.mahsan.navarang.ui.theme.Mint
import com.mahsan.navarang.ui.theme.MintEdge
import com.mahsan.navarang.ui.theme.Ocean
import com.mahsan.navarang.ui.theme.Sun
import com.mahsan.navarang.ui.theme.WarmBrown
import com.mahsan.navarang.ui.util.toFa
import com.mahsan.navarang.viewmodel.NavaRangUiState

private data class Level(val key: String, val label: String, val chipColor: Color)

private val levels = listOf(
    Level("all", "همه", Ocean),
    Level("easy", "آسان", Mint),
    Level("medium", "متوسط", Color(0xFFFF9F43)),
    Level("hard", "پیشرفته", Grape)
)

@Composable
fun HomeScreen(
    state: NavaRangUiState,
    onSelectDifficulty: (String) -> Unit,
    onOpenSong: (Song) -> Unit,
    onOpenFreePlay: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val filteredSongs = if (state.selectedDifficulty == "all") {
        state.songs
    } else {
        state.songs.filter { it.difficulty.equals(state.selectedDifficulty, ignoreCase = true) }
    }
    val totalStars = state.prefs.completedSteps.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // ---------- Liquid Glass Header Bar ----------
        LiquidGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            elevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NavarangLogoBadge(modifier = Modifier.size(48.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "نوارنگ",
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Black,
                            color = Ink,
                            lineHeight = 26.sp
                        )
                        RainbowGlassBeads(profile = state.prefs.colorProfile)
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Glossy Golden Liquid Glass Star Counter
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(50),
                        tint = Sun,
                        elevation = 5.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlossyStarIcon(filled = true, animated = true, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = totalStars.toFa(),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = WarmBrown
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "ستاره",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = WarmBrown
                            )
                        }
                    }

                    ChunkyButton(
                        label = "بازی آزاد",
                        iconContent = { XylophoneMiniIcon(modifier = Modifier.size(24.dp)) },
                        face = Mint,
                        edge = MintEdge,
                        height = 42.dp,
                        onClick = onOpenFreePlay
                    )

                    LiquidRoundButton(onClick = onOpenSettings, size = 44.dp) {
                        SettingsGearIcon(modifier = Modifier.size(24.dp))
                    }
                }
            }
        }

        // ---------- Liquid Glass Level Filter Row ----------
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(levels) { level ->
                val isSelected = state.selectedDifficulty.equals(level.key, ignoreCase = true)
                KidChip(
                    label = level.label,
                    selected = isSelected,
                    selectedColor = level.chipColor,
                    leadingIcon = {
                        DifficultyBadgeIcon(
                            difficultyKey = level.key,
                            selected = isSelected,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = { onSelectDifficulty(level.key) }
                )
            }
        }

        // ---------- Liquid Glass Song Cards Grid ----------
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 235.dp),
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to Color.Transparent,
                            1f to Color.Black,
                            startY = 0f,
                            endY = 16.dp.toPx()
                        ),
                        blendMode = BlendMode.DstIn
                    )
                },
            contentPadding = PaddingValues(bottom = 18.dp, top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(filteredSongs, key = { it.id }) { song ->
                val earned = song.steps.count { "${song.id}:${it.id}" in state.prefs.completedSteps }
                SongCard(song = song, earnedStars = earned, onClick = { onOpenSong(song) })
            }
        }
    }
}

/** Glossy 3D marble beads showing the active bellz color profile. */
@Composable
private fun RainbowGlassBeads(profile: ColorProfile) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Pitch.entries.forEach { pitch ->
            val col = profile.styleFor(pitch).fill
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(lerp(col, Color.White, 0.55f), col, lerp(col, Color.Black, 0.2f))
                        )
                    )
                    .border(0.8.dp, Color.White.copy(alpha = 0.85f), CircleShape)
            )
        }
    }
}

@Composable
private fun SongCard(song: Song, earnedStars: Int, onClick: () -> Unit) {
    val cardTop: Color
    val cardBottom: Color
    val badgeColor: Color
    when (song.difficulty.lowercase()) {
        "medium" -> {
            cardTop = Color(0xE0FFF4CC)
            cardBottom = Color(0xCCFFD08A)
            badgeColor = Color(0xFFFF922B)
        }
        "hard" -> {
            cardTop = Color(0xE0EFE5FF)
            cardBottom = Color(0xCCCBB2FF)
            badgeColor = Grape
        }
        else -> {
            cardTop = Color(0xE0DCFFF0)
            cardBottom = Color(0xCC95F0C6)
            badgeColor = Mint
        }
    }

    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cardPress"
    )
    val shape = RoundedCornerShape(28.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .shadow(
                elevation = if (pressed) 3.dp else 10.dp,
                shape = shape,
                ambientColor = badgeColor.copy(alpha = 0.35f),
                spotColor = badgeColor.copy(alpha = 0.40f)
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(cardTop, cardBottom)))
            .drawBehind {
                // Curved liquid-glass reflection across the top of the card
                val glossH = size.height * 0.42f
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.62f), Color.White.copy(alpha = 0.02f)),
                        startY = 0f,
                        endY = glossH
                    ),
                    topLeft = Offset(10.dp.toPx(), 2.dp.toPx()),
                    size = Size(size.width - 20.dp.toPx(), glossH),
                    cornerRadius = CornerRadius(24.dp.toPx())
                )
            }
            .border(
                width = 1.8.dp,
                brush = Brush.linearGradient(listOf(Color.White, Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.90f))),
                shape = shape
            )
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
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Glossy Liquid Glass Medallion holding the bespoke animated Song Mascot
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .shadow(6.dp, CircleShape, ambientColor = badgeColor.copy(alpha = 0.3f))
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(listOf(Color.White, Color(0xFFEAF6FF)))
                        )
                        .border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    SongMascotIcon(
                        songId = song.id,
                        modifier = Modifier.size(54.dp),
                        animated = true
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = Ink,
                        maxLines = 2
                    )
                    Text(
                        text = song.subtitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkSoft,
                        maxLines = 2
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Glossy candy difficulty badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.verticalGradient(
                                listOf(lerp(badgeColor, Color.White, 0.25f), badgeColor)
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        DifficultyBadgeIcon(
                            difficultyKey = song.difficulty,
                            selected = true,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = song.difficultyLabelFa,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // Frosted star progress capsule with 3D GlossyStarIcons (zero emojis!)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.72f))
                        .border(1.dp, Color.White, RoundedCornerShape(50))
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    repeat(song.steps.size) { i ->
                        GlossyStarIcon(
                            filled = i < earnedStars,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}
