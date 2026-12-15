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
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.input.pointer.pointerInput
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
import com.mahsan.navarang.ui.components.StarRainArcadeIcon
import com.mahsan.navarang.ui.components.StickerAlbumIcon
import com.mahsan.navarang.ui.components.WorldThemeIcon
import com.mahsan.navarang.ui.components.XylophoneMiniIcon
import com.mahsan.navarang.ui.theme.Berry
import com.mahsan.navarang.ui.theme.BerryEdge
import com.mahsan.navarang.ui.theme.Grape
import com.mahsan.navarang.ui.theme.GrapeEdge
import com.mahsan.navarang.ui.theme.Ink
import com.mahsan.navarang.ui.theme.InkSoft
import com.mahsan.navarang.ui.theme.Mint
import com.mahsan.navarang.ui.theme.MintEdge
import com.mahsan.navarang.ui.theme.Ocean
import com.mahsan.navarang.ui.theme.Sun
import com.mahsan.navarang.ui.theme.ToyCream
import com.mahsan.navarang.ui.theme.WarmBrown
import com.mahsan.navarang.ui.util.AppStrings
import com.mahsan.navarang.ui.util.LocalAppLanguage
import com.mahsan.navarang.ui.util.formatLocalized
import com.mahsan.navarang.viewmodel.NavaRangUiState

@Composable
fun HomeScreen(
    state: NavaRangUiState,
    onSelectDifficulty: (String) -> Unit,
    onOpenSong: (Song) -> Unit,
    onOpenFreePlay: () -> Unit,
    onOpenEarGame: () -> Unit,
    onOpenStarRain: () -> Unit,
    onOpenStickers: () -> Unit,
    onCycleWorld: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val gridState = rememberLazyGridState()
    val isScrolling = gridState.isScrollInProgress

    val filteredSongs = remember(state.songs, state.selectedDifficulty) {
        if (state.selectedDifficulty == "all") state.songs
        else state.songs.filter { it.difficulty.equals(state.selectedDifficulty, ignoreCase = true) }
    }
    val totalStars = remember(state.prefs.completedSteps) { state.prefs.completedSteps.count { !it.startsWith("concert:") } }
    val unlockedStickers = remember(state.songs, state.prefs.completedSteps) {
        state.songs.count { song -> song.steps.any { "${song.id}:${it.id}" in state.prefs.completedSteps } }
    }

    val filterSegments = remember(lang) {
        listOf(
            LiquidSegmentItem("all", AppStrings.all(lang), Ocean) { sel -> DifficultyBadgeIcon("all", Modifier.size(18.dp), sel) },
            LiquidSegmentItem("easy", AppStrings.easy(lang), Mint) { sel -> DifficultyBadgeIcon("easy", Modifier.size(18.dp), sel) },
            LiquidSegmentItem("medium", AppStrings.medium(lang), Color(0xFFFF9838)) { sel -> DifficultyBadgeIcon("medium", Modifier.size(18.dp), sel) },
            LiquidSegmentItem("hard", AppStrings.hard(lang), Grape) { sel -> DifficultyBadgeIcon("hard", Modifier.size(18.dp), sel) }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxWidth < 740.dp

        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            // Chunky opaque Toy-Box Top Header
            LiquidGlassSurface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), elevation = 7.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NavarangLogoBadge(modifier = Modifier.size(44.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(text = AppStrings.appName(lang), fontSize = if (compact) 19.sp else 22.sp, fontWeight = FontWeight.Black, color = Ink, lineHeight = 22.sp)
                            RainbowToyBeads(profile = state.prefs.colorProfile)
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 7.dp)) {
                        LiquidGlassSurface(shape = RoundedCornerShape(50), tint = Sun, elevation = 5.dp) {
                            Row(modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                GlossyStarIcon(filled = true, animated = false, modifier = Modifier.size(19.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(text = totalStars.formatLocalized(lang), fontSize = 15.sp, fontWeight = FontWeight.Black, color = WarmBrown)
                            }
                        }

                        ChunkyButton(
                            label = AppStrings.freePlay(lang, compact),
                            face = Mint,
                            edge = MintEdge,
                            iconContent = { XylophoneMiniIcon(Modifier.size(22.dp), animated = false) },
                            height = 40.dp,
                            fontSize = 12.5.sp,
                            horizontalPadding = if (compact) 9.dp else 11.dp,
                            onClick = onOpenFreePlay
                        )

                        ChunkyButton(
                            label = AppStrings.earGame(lang, compact),
                            face = Grape,
                            edge = GrapeEdge,
                            iconContent = { EarGameOwlIcon(Modifier.size(22.dp), animated = false) },
                            height = 40.dp,
                            fontSize = 12.5.sp,
                            horizontalPadding = if (compact) 9.dp else 11.dp,
                            onClick = onOpenEarGame
                        )

                        // Brand new Star Rain Arcade Mini-Game!
                        ChunkyButton(
                            label = AppStrings.starRain(lang, compact),
                            face = Berry,
                            edge = BerryEdge,
                            iconContent = { StarRainArcadeIcon(animated = !isScrolling, modifier = Modifier.size(22.dp)) },
                            height = 40.dp,
                            fontSize = 12.5.sp,
                            horizontalPadding = if (compact) 9.dp else 11.dp,
                            onClick = onOpenStarRain
                        )

                        Box {
                            LiquidRoundButton(onClick = onOpenStickers, size = 41.dp) {
                                StickerAlbumIcon(Modifier.size(26.dp), animated = false)
                            }
                            if (unlockedStickers > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 3.dp, y = (-3).dp)
                                        .clip(CircleShape)
                                        .background(Berry)
                                        .border(1.2.dp, Color.White, CircleShape)
                                        .padding(horizontal = 5.dp, vertical = 0.5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(unlockedStickers.formatLocalized(lang), fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color.White, lineHeight = 10.sp)
                                }
                            }
                        }

                        // 1-Tap World Theme Switcher Orb!
                        LiquidRoundButton(onClick = onCycleWorld, size = 41.dp, tint = state.prefs.worldTheme.previewColor) {
                            WorldThemeIcon(state.prefs.worldTheme, Modifier.size(26.dp))
                        }

                        LiquidRoundButton(onClick = onOpenSettings, size = 41.dp) {
                            SettingsGearIcon(Modifier.size(25.dp), animated = false)
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                LiquidSegmentedControl(
                    items = filterSegments,
                    selectedKey = state.selectedDifficulty,
                    onSelect = onSelectDifficulty,
                    modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(if (compact) 0.78f else 0.68f),
                    height = 40.dp,
                    fontSize = 12.5.sp
                )
                LiquidGlassSurface(shape = RoundedCornerShape(50), elevation = 5.dp) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        DifficultyBadgeIcon("all", Modifier.size(15.dp), selected = false)
                        Text(text = AppStrings.songsCount(filteredSongs.size, lang), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = InkSoft)
                    }
                }
            }

            // Silky 120 FPS Toy-Box Grid (zero per-card GPU elevation shadows, pauses bobbing during scroll!)
            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Adaptive(minSize = 232.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 3.dp, bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredSongs, key = { it.id }, contentType = { "song_card" }) { song ->
                    val earned = song.steps.count { "${song.id}:${it.id}" in state.prefs.completedSteps }
                    val hasConcertCrown = "concert:${song.id}" in state.prefs.completedSteps
                    ToySongCard(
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

@Composable
private fun RainbowToyBeads(profile: ColorProfile) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Pitch.entries.forEach { pitch ->
            val col = profile.styleFor(pitch).fill
            Box(
                modifier = Modifier
                    .size(9.5.dp)
                    .clip(CircleShape)
                    .background(col)
                    .border(1.dp, Color.White, CircleShape)
            )
        }
    }
}

/**
 * Tactile 3D Opaque Toy-Box Song Card!
 * Uses a solid 4.5dp colored toy base ledge instead of Modifier.shadow -> zero GPU shadow stutter at 120 FPS!
 */
@Composable
private fun ToySongCard(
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
    val accentLedge: Color
    val softTint: Color
    when (song.difficulty.lowercase()) {
        "medium" -> { accentFace = Color(0xFFFF9824); accentLedge = Color(0xFFD97706); softTint = Color(0xFFFFF8E7) }
        "hard" -> { accentFace = Grape; accentLedge = GrapeEdge; softTint = Color(0xFFF6F1FF) }
        else -> { accentFace = Mint; accentLedge = MintEdge; softTint = Color(0xFFECFFF6) }
    }

    val distinctPitches = remember(song.id) {
        song.steps.flatMap { it.notes }
            .mapNotNull { Pitch.fromSymbol(it.pitch) }
            .distinct()
            .sortedBy { it.diatonicIndex }
    }

    var pressed by remember { mutableStateOf(false) }
    val scale = animateFloatAsState(if (pressed) 0.96f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "cardPress")
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .pointerInput(song.id) { detectTapGestures(onPress = { pressed = true; tryAwaitRelease(); pressed = false }, onTap = { currentOnClick() }) }
    ) {
        // Solid 3D Toy Ledge underneath card
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 5.dp)
                .clip(shape)
                .background(if (hasConcertCrown) Color(0xFFE09F00) else accentLedge.copy(alpha = 0.72f))
        )
        // Opaque warm creamy Toy-Box card face
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 5.dp)
                .clip(shape)
                .background(ToyCream)
                .border(
                    width = if (hasConcertCrown) 2.5.dp else 2.dp,
                    color = if (hasConcertCrown) Sun else accentFace.copy(alpha = 0.45f),
                    shape = shape
                )
                .padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(softTint)
                        .border(2.dp, accentFace.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    SongMascotIcon(songId = song.id, modifier = Modifier.size(62.dp), animated = animateMascot)
                    if (hasConcertCrown) {
                        ConcertCrownIcon(modifier = Modifier.size(25.dp).align(Alignment.TopEnd).offset(x = 3.dp, y = (-4).dp), animated = false)
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = AppStrings.songTitle(song, lang),
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Black,
                        color = Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    // Colorful candy beads showing the exact notes used in this song
                    Row(horizontalArrangement = Arrangement.spacedBy(3.5.dp), verticalAlignment = Alignment.CenterVertically) {
                        distinctPitches.forEach { pitch ->
                            val col = profile.styleFor(pitch).fill
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(col)
                                    .border(1.dp, Color.White, CircleShape)
                            )
                        }
                    }
                    Text(
                        text = AppStrings.songSubtitle(song, lang),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(accentFace)
                        .padding(horizontal = 10.dp, vertical = 3.5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        DifficultyBadgeIcon(song.difficulty, Modifier.size(14.dp), true)
                        Text(AppStrings.difficultyLabel(song.difficulty, lang), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(softTint)
                        .border(1.5.dp, accentFace.copy(alpha = 0.25f), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.5.dp)
                ) {
                    repeat(song.steps.size) { i ->
                        GlossyStarIcon(filled = i < earnedStars, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
