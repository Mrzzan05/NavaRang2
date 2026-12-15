package com.mahsan.navarang.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.data.model.ColorProfile
import com.mahsan.navarang.data.model.Pitch
import com.mahsan.navarang.data.model.Song
import com.mahsan.navarang.ui.components.ChunkyButton
import com.mahsan.navarang.ui.components.ConcertCrownIcon
import com.mahsan.navarang.ui.components.DifficultyBadgeIcon
import com.mahsan.navarang.ui.components.EarGameOwlIcon
import com.mahsan.navarang.ui.components.GlossyStarIcon
import com.mahsan.navarang.ui.components.LiquidGlassSurface
import com.mahsan.navarang.ui.components.LiquidRoundButton
import com.mahsan.navarang.ui.components.LiquidSegmentItem
import com.mahsan.navarang.ui.components.LiquidSegmentedControl
import com.mahsan.navarang.ui.components.NavarangLogoBadge
import com.mahsan.navarang.ui.components.SettingsGearIcon
import com.mahsan.navarang.ui.components.SongMascotIcon
import com.mahsan.navarang.ui.components.StickerAlbumIcon
import com.mahsan.navarang.ui.components.XylophoneMiniIcon
import com.mahsan.navarang.ui.theme.Grape
import com.mahsan.navarang.ui.theme.GrapeEdge
import com.mahsan.navarang.ui.theme.Ink
import com.mahsan.navarang.ui.theme.InkSoft
import com.mahsan.navarang.ui.theme.Mint
import com.mahsan.navarang.ui.theme.MintEdge
import com.mahsan.navarang.ui.theme.Ocean
import com.mahsan.navarang.ui.theme.Sun
import com.mahsan.navarang.ui.theme.WarmBrown
import com.mahsan.navarang.ui.util.toFa
import com.mahsan.navarang.viewmodel.NavaRangUiState

@Composable
fun HomeScreen(
    state: NavaRangUiState,
    onSelectDifficulty: (String) -> Unit,
    onOpenSong: (Song) -> Unit,
    onOpenFreePlay: () -> Unit,
    onOpenEarGame: () -> Unit,
    onOpenStickers: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val filteredSongs = remember(state.songs, state.selectedDifficulty) {
        if (state.selectedDifficulty == "all") state.songs
        else state.songs.filter { it.difficulty.equals(state.selectedDifficulty, ignoreCase = true) }
    }
    val totalStars = remember(state.prefs.completedSteps) { state.prefs.completedSteps.count { !it.startsWith("concert:") } }
    val unlockedStickers = remember(state.songs, state.prefs.completedSteps) {
        state.songs.count { song -> song.steps.any { "${song.id}:${it.id}" in state.prefs.completedSteps } }
    }

    val filterSegments = remember {
        listOf(
            LiquidSegmentItem("all", "همه", Ocean) { sel -> DifficultyBadgeIcon("all", Modifier.size(18.dp), sel) },
            LiquidSegmentItem("easy", "آسان", Mint) { sel -> DifficultyBadgeIcon("easy", Modifier.size(18.dp), sel) },
            LiquidSegmentItem("medium", "متوسط", Color(0xFFFF9838)) { sel -> DifficultyBadgeIcon("medium", Modifier.size(18.dp), sel) },
            LiquidSegmentItem("hard", "قهرمان", Grape) { sel -> DifficultyBadgeIcon("hard", Modifier.size(18.dp), sel) }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxWidth < 680.dp

        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            LiquidGlassSurface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp), elevation = 8.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NavarangLogoBadge(modifier = Modifier.size(46.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(text = "نوارنگ", fontSize = if (compact) 20.sp else 23.sp, fontWeight = FontWeight.Black, color = Ink, lineHeight = 23.sp)
                            RainbowGlassBeads(profile = state.prefs.colorProfile)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)) {
                        LiquidGlassSurface(shape = RoundedCornerShape(50), tint = Sun, elevation = 5.dp) {
                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                GlossyStarIcon(filled = true, animated = true, modifier = Modifier.size(21.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = totalStars.toFa(), fontSize = 16.sp, fontWeight = FontWeight.Black, color = WarmBrown)
                            }
                        }
                        ChunkyButton(
                            label = if (compact) "آزاد" else "بازی آزاد",
                            face = Mint,
                            edge = MintEdge,
                            iconContent = { XylophoneMiniIcon(Modifier.size(25.dp), animated = true) },
                            height = 42.dp,
                            fontSize = 13.sp,
                            horizontalPadding = if (compact) 10.dp else 12.dp,
                            onClick = onOpenFreePlay
                        )
                        ChunkyButton(
                            label = if (compact) "گوش" else "گوش تیز",
                            face = Grape,
                            edge = GrapeEdge,
                            iconContent = { EarGameOwlIcon(Modifier.size(25.dp), animated = true) },
                            height = 42.dp,
                            fontSize = 13.sp,
                            horizontalPadding = if (compact) 10.dp else 12.dp,
                            onClick = onOpenEarGame
                        )
                        Box {
                            LiquidRoundButton(onClick = onOpenStickers, size = 43.dp) {
                                StickerAlbumIcon(Modifier.size(28.dp), animated = true)
                            }
                            if (unlockedStickers > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 3.dp, y = (-3).dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFF6EA8))
                                        .border(1.2.dp, Color.White, CircleShape)
                                        .padding(horizontal = 5.dp, vertical = 0.5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(unlockedStickers.toFa(), fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color.White, lineHeight = 10.sp)
                                }
                            }
                        }
                        LiquidRoundButton(onClick = onOpenSettings, size = 43.dp) {
                            SettingsGearIcon(Modifier.size(26.dp), animated = true)
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                LiquidSegmentedControl(
                    items = filterSegments,
                    selectedKey = state.selectedDifficulty,
                    onSelect = onSelectDifficulty,
                    modifier = Modifier.widthIn(max = 470.dp).fillMaxWidth(if (compact) 0.78f else 0.70f),
                    height = 40.dp,
                    fontSize = 12.5.sp
                )
                LiquidGlassSurface(shape = RoundedCornerShape(50), elevation = 4.dp) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        DifficultyBadgeIcon("all", Modifier.size(15.dp), selected = false)
                        Text(text = "${filteredSongs.size.toFa()} آهنگ", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = InkSoft)
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 232.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 4.dp, bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredSongs, key = { it.id }) { song ->
                    val earned = song.steps.count { "${song.id}:${it.id}" in state.prefs.completedSteps }
                    val hasConcertCrown = "concert:${song.id}" in state.prefs.completedSteps
                    SongCard(
                        song = song,
                        profile = state.prefs.colorProfile,
                        earnedStars = earned,
                        hasConcertCrown = hasConcertCrown,
                        onClick = { onOpenSong(song) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RainbowGlassBeads(profile: ColorProfile) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Pitch.entries.forEach { pitch ->
            val col = profile.styleFor(pitch).fill
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(lerp(col, Color.White, 0.55f), col, lerp(col, Color.Black, 0.2f))))
                    .border(0.8.dp, Color.White.copy(alpha = 0.85f), CircleShape)
            )
        }
    }
}

@Composable
private fun SongCard(
    song: Song,
    profile: ColorProfile,
    earnedStars: Int,
    hasConcertCrown: Boolean,
    onClick: () -> Unit
) {
    val currentOnClick by rememberUpdatedState(onClick)
    val cardTop: Color
    val cardBottom: Color
    val badgeColor: Color
    when (song.difficulty.lowercase()) {
        "medium" -> { cardTop = Color(0xECFFF6D4); cardBottom = Color(0xD8FFD18A); badgeColor = Color(0xFFFF922B) }
        "hard" -> { cardTop = Color(0xECF1E8FF); cardBottom = Color(0xD8CCB3FF); badgeColor = Grape }
        else -> { cardTop = Color(0xECE0FFF2); cardBottom = Color(0xD892F0C5); badgeColor = Mint }
    }

    val distinctPitches = remember(song.id) {
        song.steps.flatMap { it.notes }
            .mapNotNull { Pitch.fromSymbol(it.pitch) }
            .distinct()
            .sortedBy { it.diatonicIndex }
    }

    var pressed by remember { mutableStateOf(false) }
    val scale = animateFloatAsState(if (pressed) 0.95f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "cardPress")
    val shape = RoundedCornerShape(26.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .shadow(if (pressed) 2.dp else 9.dp, shape, ambientColor = badgeColor.copy(alpha = 0.34f), spotColor = badgeColor.copy(alpha = 0.40f))
            .clip(shape)
            .drawWithCache {
                val bg = Brush.verticalGradient(listOf(cardTop, cardBottom))
                val glossH = size.height * 0.42f
                val gloss = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.68f), Color.White.copy(alpha = 0.02f)), 0f, glossH)
                onDrawBehind {
                    drawRect(bg)
                    drawRoundRect(gloss, Offset(10.dp.toPx(), 2.dp.toPx()), Size(size.width - 20.dp.toPx(), glossH), CornerRadius(22.dp.toPx()))
                }
            }
            .border(
                width = if (hasConcertCrown) 2.2.dp else 1.6.dp,
                brush = if (hasConcertCrown) {
                    Brush.linearGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFCA28), Color.White))
                } else {
                    Brush.linearGradient(listOf(Color.White, Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.92f)))
                },
                shape = shape
            )
            .pointerInput(song.id) { detectTapGestures(onPress = { pressed = true; tryAwaitRelease(); pressed = false }, onTap = { currentOnClick() }) }
            .padding(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.45f))
                    )
                    SongMascotIcon(songId = song.id, modifier = Modifier.fillMaxSize(), animated = true)
                    if (hasConcertCrown) {
                        ConcertCrownIcon(modifier = Modifier.size(26.dp).align(Alignment.TopEnd).offset(x = 4.dp, y = (-5).dp), animated = true)
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(song.title, fontSize = 16.sp, fontWeight = FontWeight.Black, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    // Visual color-palette dots so 4–6 year olds immediately see how many colors this song uses!
                    Row(horizontalArrangement = Arrangement.spacedBy(3.5.dp), verticalAlignment = Alignment.CenterVertically) {
                        distinctPitches.forEach { pitch ->
                            val col = profile.styleFor(pitch).fill
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(col)
                                    .border(1.dp, Color.White.copy(alpha = 0.9f), CircleShape)
                            )
                        }
                    }
                    Text(song.subtitle, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = InkSoft, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Brush.verticalGradient(listOf(lerp(badgeColor, Color.White, 0.25f), badgeColor)))
                        .border(1.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        DifficultyBadgeIcon(song.difficulty, Modifier.size(14.dp), true)
                        Text(song.difficultyLabelFa, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.78f))
                        .border(1.dp, Color.White, RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 3.5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.5.dp)
                ) {
                    repeat(song.steps.size) { i ->
                        GlossyStarIcon(filled = i < earnedStars, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }
    }
}
