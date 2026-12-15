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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MusicNote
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mahsan.navarang.data.model.ColorProfile
import com.mahsan.navarang.data.model.Pitch
import com.mahsan.navarang.data.model.Song
import com.mahsan.navarang.ui.components.ConcertCrownIcon
import com.mahsan.navarang.ui.components.DifficultyBadgeIcon
import com.mahsan.navarang.ui.components.GlossyStarIcon
import com.mahsan.navarang.ui.components.InstrumentArtIcon
import com.mahsan.navarang.ui.components.KittenPeekMascot
import com.mahsan.navarang.ui.components.LiquidGlassSurface
import com.mahsan.navarang.ui.components.LiquidHomeButton
import com.mahsan.navarang.ui.components.LiquidRoundButton
import com.mahsan.navarang.ui.components.LiquidSegmentItem
import com.mahsan.navarang.ui.components.LiquidSegmentedControl
import com.mahsan.navarang.ui.components.RoundIconButton
import com.mahsan.navarang.ui.components.SongMascotIcon
import com.mahsan.navarang.ui.components.WoodBoardSurface
import com.mahsan.navarang.ui.components.WoodHeaderPlaque
import com.mahsan.navarang.ui.components.WorldThemeIcon
import com.mahsan.navarang.ui.theme.GoldGlow
import com.mahsan.navarang.ui.theme.Grape
import com.mahsan.navarang.ui.theme.Ink
import com.mahsan.navarang.ui.theme.InkSoft
import com.mahsan.navarang.ui.theme.Mint
import com.mahsan.navarang.ui.theme.Ocean
import com.mahsan.navarang.ui.theme.Sun
import com.mahsan.navarang.ui.theme.WarmBrown
import com.mahsan.navarang.ui.theme.WoodText
import com.mahsan.navarang.ui.util.AppStrings
import com.mahsan.navarang.ui.util.LocalAppLanguage
import com.mahsan.navarang.ui.util.formatLocalized
import com.mahsan.navarang.viewmodel.NavaRangUiState

/**
 * Storybook Wooden Song Selection Board directly inspired by the top-right concept art panel:
 * Carved wooden header plaque, peeking tuxedo kitten resting paws on the wooden board,
 * and a silky 120 FPS LazyVerticalGrid of luminous glossy storybook song cards!
 */
@Composable
fun HomeScreen(
    state: NavaRangUiState,
    onBack: () -> Unit,
    onSelectDifficulty: (String) -> Unit,
    onOpenSong: (Song) -> Unit,
    onOpenWorldSelect: () -> Unit,
    onOpenInstrumentSelect: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val gridState = rememberLazyGridState()
    val isScrolling = gridState.isScrollInProgress

    val filteredSongs = remember(state.songs, state.selectedDifficulty) {
        if (state.selectedDifficulty == "all") state.songs
        else state.songs.filter { it.difficulty.equals(state.selectedDifficulty, ignoreCase = true) }
    }
    val totalStars = remember(state.prefs.completedSteps) { state.prefs.completedSteps.count { !it.startsWith("concert:") } }

    val filterSegments = remember(lang) {
        listOf(
            LiquidSegmentItem("all", AppStrings.all(lang), Ocean) { sel -> DifficultyBadgeIcon("all", Modifier.size(16.dp), sel) },
            LiquidSegmentItem("easy", AppStrings.easy(lang), Mint) { sel -> DifficultyBadgeIcon("easy", Modifier.size(16.dp), sel) },
            LiquidSegmentItem("medium", AppStrings.medium(lang), Color(0xFFFF9838)) { sel -> DifficultyBadgeIcon("medium", Modifier.size(16.dp), sel) },
            LiquidSegmentItem("hard", AppStrings.hard(lang), Grape) { sel -> DifficultyBadgeIcon("hard", Modifier.size(16.dp), sel) }
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        val compact = maxWidth < 740.dp

        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            // 1. Storybook Top Bar: Back + Carved Wooden Header + Difficulty Switcher + Quick Orbs
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RoundIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    tint = Color.White,
                    surfaceTint = Grape,
                    size = 42.dp,
                    onClick = onBack
                )

                WoodHeaderPlaque(
                    title = AppStrings.selectSong(lang),
                    leadingIcon = {
                        Icon(Icons.Rounded.MusicNote, null, tint = WoodText, modifier = Modifier.size(22.dp))
                    }
                )

                LiquidSegmentedControl(
                    items = filterSegments,
                    selectedKey = state.selectedDifficulty,
                    onSelect = onSelectDifficulty,
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(min = 210.dp, max = 380.dp),
                    height = 38.dp,
                    fontSize = if (compact) 11.sp else 12.sp
                )

                if (!compact) {
                    LiquidGlassSurface(shape = RoundedCornerShape(50), tint = Sun, elevation = 4.dp, modifier = Modifier.height(38.dp)) {
                        Row(modifier = Modifier.padding(horizontal = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                            GlossyStarIcon(filled = true, animated = false, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(text = totalStars.formatLocalized(lang), fontSize = 14.sp, fontWeight = FontWeight.Black, color = WarmBrown)
                        }
                    }
                }

                LiquidRoundButton(onClick = onOpenWorldSelect, size = 40.dp, tint = state.prefs.worldTheme.previewColor) {
                    WorldThemeIcon(state.prefs.worldTheme, Modifier.size(24.dp))
                }

                LiquidRoundButton(onClick = onOpenInstrumentSelect, size = 40.dp) {
                    InstrumentArtIcon(state.prefs.instrumentSound, Modifier.size(28.dp))
                }

                LiquidHomeButton(onClick = onBack, size = 40.dp)
            }

            // 2. Carved Wooden Song Board + Peeking Tuxedo Kitten resting paws on top edge!
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // Adorable tuxedo kitten peeking right over the top of the wooden board!
                KittenPeekMascot(
                    animated = !isScrolling,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 34.dp)
                        .offset(y = (-24).dp)
                        .size(width = 86.dp, height = 56.dp)
                        .zIndex(2f)
                )

                WoodBoardSurface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 12.dp),
                    cornerRadius = 26.dp,
                    showBlossoms = true
                ) {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Adaptive(minSize = if (compact) 210.dp else 230.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        contentPadding = PaddingValues(top = 6.dp, bottom = 14.dp, start = 4.dp, end = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(11.dp),
                        verticalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        items(filteredSongs, key = { it.id }, contentType = { "storybook_song_card" }) { song ->
                            val earned = song.steps.count { "${song.id}:${it.id}" in state.prefs.completedSteps }
                            val hasConcertCrown = "concert:${song.id}" in state.prefs.completedSteps
                            StorybookSongCard(
                                song = song,
                                profile = state.prefs.colorProfile,
                                earnedStars = earned,
                                hasConcertCrown = hasConcertCrown,
                                animateMascot = !isScrolling,
                                onClick = { onOpenSong(song) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Luminous Glossy Storybook Song Card sitting inside the carved wooden board!
 * Single-measured LiquidGlassSurface (zero matchParentSize collapse, zero Modifier.shadow lag = 120 FPS!).
 */
@Composable
private fun StorybookSongCard(
    song: Song,
    profile: ColorProfile,
    earnedStars: Int,
    hasConcertCrown: Boolean,
    animateMascot: Boolean,
    onClick: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val currentOnClick by rememberUpdatedState(onClick)
    val accentFace: Color
    val pastelTop: Color
    when (song.difficulty.lowercase()) {
        "medium" -> { accentFace = Color(0xFFFF9824); pastelTop = Color(0xFFFFF3D4) }
        "hard" -> { accentFace = Grape; pastelTop = Color(0xFFF1E8FF) }
        else -> { accentFace = Mint; pastelTop = Color(0xFFE1FFF1) }
    }

    val distinctPitches = remember(song.id) {
        song.steps.flatMap { it.notes }
            .mapNotNull { Pitch.fromSymbol(it.pitch) }
            .distinct()
            .sortedBy { it.diatonicIndex }
    }

    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "songCardPress"
    )

    LiquidGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .pointerInput(song.id) {
                detectTapGestures(
                    onPress = { pressed = true; tryAwaitRelease(); pressed = false },
                    onTap = { currentOnClick() }
                )
            },
        shape = RoundedCornerShape(22.dp),
        tint = if (hasConcertCrown) Color(0xFFFFF8DC) else null,
        glowBorderColor = if (hasConcertCrown) GoldGlow else null,
        borderWidth = if (hasConcertCrown) 2.8.dp else 2.dp,
        elevation = if (hasConcertCrown) 7.dp else 5.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawWithCache {
                    val softBg = Brush.verticalGradient(0f to pastelTop.copy(alpha = 0.72f), 0.65f to Color.Transparent)
                    onDrawBehind { drawRect(softBg) }
                }
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(pastelTop)
                        .border(2.2.dp, if (hasConcertCrown) GoldGlow else Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    SongMascotIcon(songId = song.id, modifier = Modifier.size(58.dp), animated = animateMascot)
                    if (hasConcertCrown) {
                        ConcertCrownIcon(
                            modifier = Modifier
                                .size(24.dp)
                                .align(Alignment.TopEnd)
                                .offset(x = 2.dp, y = (-3).dp),
                            animated = false
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.5.dp)) {
                    Text(
                        text = AppStrings.songTitle(song, lang),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(3.5.dp), verticalAlignment = Alignment.CenterVertically) {
                        distinctPitches.forEach { pitch ->
                            val col = profile.styleFor(pitch).fill
                            Box(
                                modifier = Modifier
                                    .size(10.5.dp)
                                    .clip(CircleShape)
                                    .background(col)
                                    .border(1.dp, Color.White, CircleShape)
                            )
                        }
                    }
                    Text(
                        text = AppStrings.songSubtitle(song, lang),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
                        .background(accentFace)
                        .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(50))
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        DifficultyBadgeIcon(song.difficulty, Modifier.size(13.dp), true)
                        Text(AppStrings.difficultyLabel(song.difficulty, lang), color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Black)
                    }
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x99FFFFFF))
                        .border(1.2.dp, Color.White, RoundedCornerShape(50))
                        .padding(horizontal = 7.dp, vertical = 2.5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    repeat(song.steps.size) { i ->
                        GlossyStarIcon(filled = i < earnedStars, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
