package com.mahsan.navarang.ui.screens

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
import androidx.compose.foundation.layout.height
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
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.data.model.ColorProfile
import com.mahsan.navarang.data.model.Pitch
import com.mahsan.navarang.data.model.Song
import com.mahsan.navarang.ui.components.ChunkyButton
import com.mahsan.navarang.ui.components.KidChip
import com.mahsan.navarang.ui.components.RoundEmojiButton
import com.mahsan.navarang.ui.theme.Grape
import com.mahsan.navarang.ui.theme.GrapeEdge
import com.mahsan.navarang.ui.theme.Ink
import com.mahsan.navarang.ui.theme.InkSoft
import com.mahsan.navarang.ui.theme.Mint
import com.mahsan.navarang.ui.theme.MintEdge
import com.mahsan.navarang.ui.theme.Ocean
import com.mahsan.navarang.ui.theme.StarGold
import com.mahsan.navarang.ui.theme.Sun
import com.mahsan.navarang.ui.util.toFa
import com.mahsan.navarang.viewmodel.NavaRangUiState

private data class Level(val key: String, val label: String, val chipColor: Color)

private val levels = listOf(
    Level("all", "همه 🎵", Ocean),
    Level("easy", "آسان 🌱", Mint),
    Level("medium", "متوسط 🌟", Color(0xFFFF9F43)),
    Level("hard", "پیشرفته 🔥", Grape)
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
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // ---------- Header ----------
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🔔", fontSize = 34.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "نوارنگ",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = Ink
                    )
                    RainbowDots(profile = state.prefs.colorProfile)
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .shadow(4.dp, RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFFFF3C4))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⭐", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = totalStars.toFa(),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF8A5A00)
                    )
                }
                ChunkyButton(
                    label = "بازی آزاد",
                    emoji = "🎹",
                    face = Mint,
                    edge = MintEdge,
                    onClick = onOpenFreePlay
                )
                RoundEmojiButton(emoji = "⚙️", onClick = onOpenSettings)
            }
        }

        // ---------- Level filter ----------
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(levels) { level ->
                KidChip(
                    label = level.label,
                    selected = state.selectedDifficulty.equals(level.key, ignoreCase = true),
                    selectedColor = level.chipColor,
                    onClick = { onSelectDifficulty(level.key) }
                )
            }
        }

        // ---------- Songs ----------
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 230.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp, top = 4.dp),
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

/** A little rainbow made from the colors of the selected bellz profile. */
@Composable
private fun RainbowDots(profile: ColorProfile) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Pitch.entries.forEach { pitch ->
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(profile.styleFor(pitch).fill)
            )
        }
    }
}

@Composable
private fun SongCard(song: Song, earnedStars: Int, onClick: () -> Unit) {
    val gradient: List<Color>
    val badge: Color
    when (song.difficulty.lowercase()) {
        "medium" -> {
            gradient = listOf(Color(0xFFFFE9A8), Color(0xFFFFBE76))
            badge = Color(0xFFFF9F43)
        }
        "hard" -> {
            gradient = listOf(Color(0xFFE6D8FF), Color(0xFFB9A0F7))
            badge = Grape
        }
        else -> {
            gradient = listOf(Color(0xFFC3F5DA), Color(0xFF79E3AF))
            badge = Mint
        }
    }

    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cardPress"
    )
    val shape = RoundedCornerShape(26.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .shadow(8.dp, shape)
            .clip(shape)
            .background(Brush.linearGradient(gradient))
            .border(1.5.dp, Color.White.copy(alpha = 0.78f), shape)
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
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = song.emoji, fontSize = 34.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Ink,
                        maxLines = 2
                    )
                    Text(
                        text = song.subtitle,
                        fontSize = 12.sp,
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
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(badge)
                        .padding(horizontal = 12.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = song.difficultyLabelFa,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.65f))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    repeat(song.steps.size) { i ->
                        Text(
                            text = if (i < earnedStars) "⭐" else "☆",
                            fontSize = 16.sp,
                            color = if (i < earnedStars) StarGold else Color(0xFFB45309).copy(alpha = 0.42f)
                        )
                    }
                }
            }
        }
    }
}
