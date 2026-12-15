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
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.ui.zIndex
import com.mahsan.navarang.data.model.Song
import com.mahsan.navarang.ui.components.AnimatedSoundWaveIcon
import com.mahsan.navarang.ui.components.ConcertCrownIcon
import com.mahsan.navarang.ui.components.GlossyStarIcon
import com.mahsan.navarang.ui.components.KittenPeekMascot
import com.mahsan.navarang.ui.components.LiquidGlassSurface
import com.mahsan.navarang.ui.components.LiquidHomeButton
import com.mahsan.navarang.ui.components.RoundIconButton
import com.mahsan.navarang.ui.components.SongMascotIcon
import com.mahsan.navarang.ui.components.StickerAlbumIcon
import com.mahsan.navarang.ui.components.WoodBoardSurface
import com.mahsan.navarang.ui.components.WoodHeaderPlaque
import com.mahsan.navarang.ui.theme.GoldGlow
import com.mahsan.navarang.ui.theme.Grape
import com.mahsan.navarang.ui.theme.Ink
import com.mahsan.navarang.ui.theme.InkSoft
import com.mahsan.navarang.ui.theme.Mint
import com.mahsan.navarang.ui.theme.Sun
import com.mahsan.navarang.ui.theme.ToyCreamSoft
import com.mahsan.navarang.ui.theme.WarmBrown
import com.mahsan.navarang.ui.util.AppStrings
import com.mahsan.navarang.ui.util.LocalAppLanguage
import com.mahsan.navarang.ui.util.formatLocalized
import com.mahsan.navarang.viewmodel.NavaRangUiState

@Composable
fun StickerAlbumScreen(
    state: NavaRangUiState,
    onBack: () -> Unit,
    onPlayPreview: (Song) -> Unit,
    onOpenSong: (Song) -> Unit
) {
    val lang = LocalAppLanguage.current
    val gridState = rememberLazyGridState()
    val isScrolling = gridState.isScrollInProgress

    val unlockedCount = remember(state.songs, state.prefs.completedSteps) {
        state.songs.count { song -> song.steps.any { "${song.id}:${it.id}" in state.prefs.completedSteps } }
    }
    val crownCount = remember(state.songs, state.prefs.completedSteps) {
        state.songs.count { song -> "concert:${song.id}" in state.prefs.completedSteps }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxWidth < 680.dp

        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RoundIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    tint = Color.White,
                    surfaceTint = Grape,
                    size = 42.dp,
                    onClick = onBack
                )

                WoodHeaderPlaque(
                    title = AppStrings.stickerAlbum(lang, compact),
                    leadingIcon = { StickerAlbumIcon(modifier = Modifier.size(25.dp), animated = false) }
                )

                Spacer(modifier = Modifier.weight(1f))

                LiquidGlassSurface(shape = RoundedCornerShape(50), tint = Mint, elevation = 5.dp, modifier = Modifier.height(38.dp)) {
                    Row(modifier = Modifier.padding(horizontal = 11.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        GlossyStarIcon(filled = true, animated = false, modifier = Modifier.size(18.dp))
                        Text("${unlockedCount.formatLocalized(lang)} / ${state.songs.size.formatLocalized(lang)}", fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                }

                LiquidGlassSurface(shape = RoundedCornerShape(50), tint = Sun, elevation = 5.dp, modifier = Modifier.height(38.dp)) {
                    Row(modifier = Modifier.padding(horizontal = 11.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        ConcertCrownIcon(modifier = Modifier.size(19.dp), animated = false)
                        Text(text = AppStrings.crownsCount(crownCount, lang, compact), fontSize = 13.sp, fontWeight = FontWeight.Black, color = WarmBrown)
                    }
                }

                LiquidHomeButton(onClick = onBack, size = 40.dp)
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                KittenPeekMascot(
                    animated = !isScrolling,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 36.dp)
                        .offset(y = (-22).dp)
                        .size(width = 82.dp, height = 54.dp)
                        .zIndex(2f)
                )

                WoodBoardSurface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 10.dp),
                    cornerRadius = 26.dp,
                    showBlossoms = true
                ) {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Adaptive(minSize = 144.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        contentPadding = PaddingValues(top = 6.dp, bottom = 14.dp, start = 4.dp, end = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(11.dp),
                        verticalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        items(state.songs, key = { it.id }, contentType = { "sticker_card" }) { song ->
                            val isUnlocked = song.steps.any { "${song.id}:${it.id}" in state.prefs.completedSteps }
                            val hasCrown = "concert:${song.id}" in state.prefs.completedSteps
                            val isPlaying = state.playingStickerSongId == song.id
                            StickerCard(song, isUnlocked, hasCrown, isPlaying, animate = isUnlocked && isPlaying && !isScrolling) {
                                if (isUnlocked) onPlayPreview(song) else onOpenSong(song)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StickerCard(song: Song, unlocked: Boolean, hasCrown: Boolean, isPlaying: Boolean, animate: Boolean, onTap: () -> Unit) {
    val lang = LocalAppLanguage.current
    val currentOnTap by rememberUpdatedState(onTap)
    val scale = animateFloatAsState(if (isPlaying) 1.05f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "stickerPop")
    val lockedFilter = remember { ColorFilter.tint(Color(0x997B90B3), BlendMode.SrcAtop) }

    LiquidGlassSurface(
        modifier = Modifier
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .fillMaxWidth()
            .pointerInput(song.id, unlocked) { detectTapGestures(onTap = { currentOnTap() }) },
        shape = RoundedCornerShape(22.dp),
        tint = when {
            isPlaying -> Sun
            hasCrown -> Color(0xFFFFF4C2)
            else -> null
        },
        glowBorderColor = if (isPlaying || hasCrown) GoldGlow else null,
        elevation = if (isPlaying) 8.dp else if (unlocked) 6.dp else 4.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                SongMascotIcon(song.id, Modifier.fillMaxSize().alpha(if (unlocked) 1f else 0.52f), animate, if (unlocked) null else lockedFilter)
                if (!unlocked) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.5.dp, Color(0xFFB3C8E6), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Lock, null, tint = InkSoft, modifier = Modifier.size(16.dp))
                    }
                } else if (hasCrown) {
                    ConcertCrownIcon(modifier = Modifier.size(25.dp).align(Alignment.TopEnd).offset(x = 4.dp, y = (-5).dp), animated = false)
                }
            }
            Text(
                text = AppStrings.songTitle(song, lang),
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
                    .background(if (unlocked) Color.White else ToyCreamSoft)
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
                        isPlaying -> AppStrings.stickerPlaying(lang)
                        unlocked -> AppStrings.stickerTapPlay(lang)
                        else -> AppStrings.stickerLocked(lang)
                    },
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (unlocked) Ink else InkSoft
                )
            }
        }
    }
}
