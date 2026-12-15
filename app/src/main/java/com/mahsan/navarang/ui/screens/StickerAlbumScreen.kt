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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.data.model.Song
import com.mahsan.navarang.ui.components.AnimatedSoundWaveIcon
import com.mahsan.navarang.ui.components.ConcertCrownIcon
import com.mahsan.navarang.ui.components.GlossyStarIcon
import com.mahsan.navarang.ui.components.LiquidGlassSurface
import com.mahsan.navarang.ui.components.LiquidHomeButton
import com.mahsan.navarang.ui.components.SongMascotIcon
import com.mahsan.navarang.ui.components.StickerAlbumIcon
import com.mahsan.navarang.ui.theme.Ink
import com.mahsan.navarang.ui.theme.InkSoft
import com.mahsan.navarang.ui.theme.Mint
import com.mahsan.navarang.ui.theme.Sun
import com.mahsan.navarang.ui.theme.WarmBrown
import com.mahsan.navarang.ui.util.toFa
import com.mahsan.navarang.viewmodel.NavaRangUiState

@Composable
fun StickerAlbumScreen(
    state: NavaRangUiState,
    onBack: () -> Unit,
    onPlayPreview: (Song) -> Unit,
    onOpenSong: (Song) -> Unit
) {
    val unlockedCount = remember(state.songs, state.prefs.completedSteps) {
        state.songs.count { song -> song.steps.any { "${song.id}:${it.id}" in state.prefs.completedSteps } }
    }
    val crownCount = remember(state.songs, state.prefs.completedSteps) {
        state.songs.count { song -> "concert:${song.id}" in state.prefs.completedSteps }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxWidth < 680.dp

        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 7.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidHomeButton(onClick = onBack, size = 44.dp, showLabel = false)

                LiquidGlassSurface(modifier = Modifier.height(42.dp), shape = RoundedCornerShape(50), elevation = 6.dp) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        StickerAlbumIcon(animated = true, modifier = Modifier.size(27.dp))
                        Text(
                            text = if (compact) "برچسب‌ها" else "آلبوم برچسب‌های موسیقی",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Black,
                            color = Ink
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                LiquidGlassSurface(shape = RoundedCornerShape(50), tint = Mint, elevation = 5.dp) {
                    Row(modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        GlossyStarIcon(filled = true, animated = false, modifier = Modifier.size(18.dp))
                        Text("${unlockedCount.toFa()} / ${state.songs.size.toFa()}", fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                }

                LiquidGlassSurface(shape = RoundedCornerShape(50), tint = Sun, elevation = 5.dp) {
                    Row(modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        ConcertCrownIcon(animated = false, modifier = Modifier.size(20.dp))
                        Text(
                            text = if (compact) crownCount.toFa() else "${crownCount.toFa()} تاج",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = WarmBrown
                        )
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 146.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 2.dp, bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.songs, key = { it.id }) { song ->
                    val isUnlocked = song.steps.any { "${song.id}:${it.id}" in state.prefs.completedSteps }
                    val hasCrown = "concert:${song.id}" in state.prefs.completedSteps
                    val isPlaying = state.playingStickerSongId == song.id
                    StickerCard(song, isUnlocked, hasCrown, isPlaying) {
                        if (isUnlocked) onPlayPreview(song) else onOpenSong(song)
                    }
                }
            }
        }
    }
}

@Composable
private fun StickerCard(song: Song, unlocked: Boolean, hasCrown: Boolean, isPlaying: Boolean, onTap: () -> Unit) {
    val currentOnTap by rememberUpdatedState(onTap)
    val scale = animateFloatAsState(if (isPlaying) 1.06f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "stickerPop")
    val lockedFilter = remember { ColorFilter.tint(Color(0x997B90B3), BlendMode.SrcAtop) }

    LiquidGlassSurface(
        modifier = Modifier
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .fillMaxWidth()
            .pointerInput(song.id, unlocked) { detectTapGestures(onTap = { currentOnTap() }) },
        shape = RoundedCornerShape(24.dp),
        tint = when {
            isPlaying -> Sun
            hasCrown -> Color(0xFFFFE58F)
            else -> null
        },
        elevation = if (isPlaying) 12.dp else if (unlocked) 7.dp else 3.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(modifier = Modifier.size(76.dp), contentAlignment = Alignment.Center) {
                SongMascotIcon(song.id, Modifier.fillMaxSize().alpha(if (unlocked) 1f else 0.52f), unlocked, if (unlocked) null else lockedFilter)
                if (!unlocked) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.88f))
                            .border(1.5.dp, Color(0xFF9EB5D8), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Lock, null, tint = InkSoft, modifier = Modifier.size(16.dp))
                    }
                } else if (hasCrown) {
                    ConcertCrownIcon(modifier = Modifier.size(26.dp).align(Alignment.TopEnd).offset(x = 5.dp, y = (-5).dp), animated = true)
                }
            }
            Text(
                text = song.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = if (unlocked) Ink else InkSoft,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (unlocked) Color.White.copy(alpha = 0.82f) else Color.White.copy(alpha = 0.45f))
                    .padding(horizontal = 9.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isPlaying) {
                    AnimatedSoundWaveIcon(color = WarmBrown, active = true, modifier = Modifier.size(13.dp))
                } else if (unlocked) {
                    Icon(Icons.Rounded.MusicNote, null, tint = Mint, modifier = Modifier.size(13.dp))
                }
                Text(
                    text = when {
                        isPlaying -> "داره می‌خونه!"
                        unlocked -> "بزن بخونه!"
                        else -> "بزن باز شه!"
                    },
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (unlocked) Ink else InkSoft
                )
            }
        }
    }
}
