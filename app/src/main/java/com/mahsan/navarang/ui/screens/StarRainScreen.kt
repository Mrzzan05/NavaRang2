package com.mahsan.navarang.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.data.model.BellBar
import com.mahsan.navarang.data.model.RahaInstrument
import com.mahsan.navarang.ui.components.BellzBoard
import com.mahsan.navarang.ui.components.ConcertCrownIcon
import com.mahsan.navarang.ui.components.DifficultyBadgeIcon
import com.mahsan.navarang.ui.components.GlossyStarIcon
import com.mahsan.navarang.ui.components.InstrumentSoundIcon
import com.mahsan.navarang.ui.components.LiquidGlassSurface
import com.mahsan.navarang.ui.components.LiquidHomeButton
import com.mahsan.navarang.ui.components.LiquidRoundButton
import com.mahsan.navarang.ui.components.LiquidSegmentItem
import com.mahsan.navarang.ui.components.LiquidSegmentedControl
import com.mahsan.navarang.ui.components.StarRainArcadeIcon
import com.mahsan.navarang.ui.theme.Berry
import com.mahsan.navarang.ui.theme.Grape
import com.mahsan.navarang.ui.theme.Ink
import com.mahsan.navarang.ui.theme.Mint
import com.mahsan.navarang.ui.theme.Ocean
import com.mahsan.navarang.ui.theme.Sun
import com.mahsan.navarang.ui.theme.WarmBrown
import com.mahsan.navarang.ui.util.AppStrings
import com.mahsan.navarang.ui.util.LocalAppLanguage
import com.mahsan.navarang.ui.util.formatLocalized
import com.mahsan.navarang.viewmodel.NavaRangUiState
import com.mahsan.navarang.viewmodel.StarRainLevel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class FallingStar(val id: Int, val barId: Int, var yFrac: Float, val wobblePhase: Float)
private data class PopSpark(val barId: Int, val yFrac: Float, var progress: Float, val color: Color)

@Composable
fun StarRainScreen(
    state: NavaRangUiState,
    onBack: () -> Unit,
    onSelectLevel: (StarRainLevel) -> Unit,
    onCycleInstrument: () -> Unit,
    onCatchStar: (BellBar) -> Unit,
    onMissBar: (BellBar) -> Unit,
    onStarEscaped: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val profile = state.prefs.colorProfile
    val level = state.starRainLevel
    val activeBars = remember(level) { (0..level.maxBarIndex).toSet() }
    val isPaused = state.celebrationMessage != null

    // Mutable lists mutated purely inside frame loop + tap handler (zero Compose recomposition per frame!)
    val stars = remember(state.starRainSessionId, level) { mutableListOf<FallingStar>() }
    val sparks = remember(state.starRainSessionId, level) { mutableListOf<PopSpark>() }
    var frameTick by remember { mutableLongStateOf(0L) }
    var guideBarId by remember(state.starRainSessionId, level) { mutableStateOf<Int?>(null) }

    LaunchedEffect(state.starRainSessionId, level, isPaused) {
        if (isPaused) return@LaunchedEffect
        var lastNanos = 0L
        var spawnAccumMs = level.spawnIntervalMs * 0.65f
        var nextStarId = 1
        var lastBarId = -1

        while (true) {
            withFrameNanos { now ->
                val dtSec = if (lastNanos == 0L) 0.016f else ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNanos = now

                spawnAccumMs += dtSec * 1000f
                if (spawnAccumMs >= level.spawnIntervalMs && stars.size < 4) {
                    spawnAccumMs = 0f
                    var candidate = Random.nextInt(0, level.maxBarIndex + 1)
                    if (candidate == lastBarId) candidate = (candidate + 1 + Random.nextInt(level.maxBarIndex)) % (level.maxBarIndex + 1)
                    lastBarId = candidate
                    stars.add(FallingStar(nextStarId++, candidate, 0.0f, Random.nextFloat() * 6.28f))
                }

                // Move stars down gently
                val iter = stars.iterator()
                while (iter.hasNext()) {
                    val s = iter.next()
                    s.yFrac += level.fallSpeedFrac * dtSec
                    if (s.yFrac >= 1.02f) {
                        val bar = RahaInstrument.bars.getOrNull(s.barId)
                        if (bar != null) {
                            sparks.add(PopSpark(s.barId, 0.96f, 0f, Color.White))
                        }
                        iter.remove()
                        onStarEscaped()
                    }
                }

                // Advance catch pop bursts
                val spIter = sparks.iterator()
                while (spIter.hasNext()) {
                    val sp = spIter.next()
                    sp.progress += dtSec * 2.4f
                    if (sp.progress >= 1f) spIter.remove()
                }

                // Helpful visual guide on Easy mode for the lowest star nearing the bars!
                val lowest = stars.maxByOrNull { it.yFrac }
                val newGuide = if (level == StarRainLevel.EASY && lowest != null && lowest.yFrac > 0.28f) lowest.barId else null
                if (guideBarId != newGuide) guideBarId = newGuide

                frameTick = now
            }
        }
    }

    val levelItems = remember(lang) {
        listOf(
            LiquidSegmentItem(StarRainLevel.EASY.key, "", Mint) { sel -> DifficultyBadgeIcon("easy", Modifier.size(18.dp), sel) },
            LiquidSegmentItem(StarRainLevel.MEDIUM.key, "", Color(0xFFFF9838)) { sel -> DifficultyBadgeIcon("medium", Modifier.size(18.dp), sel) },
            LiquidSegmentItem(StarRainLevel.HARD.key, "", Grape) { sel -> DifficultyBadgeIcon("hard", Modifier.size(18.dp), sel) }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxWidth < 680.dp

        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            // Top HUD bar
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                LiquidHomeButton(onClick = onBack, size = 42.dp, showLabel = false)

                LiquidGlassSurface(modifier = Modifier.height(42.dp), shape = RoundedCornerShape(50), elevation = 5.dp) {
                    Row(modifier = Modifier.padding(horizontal = 11.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StarRainArcadeIcon(animated = true, modifier = Modifier.size(25.dp))
                        if (!compact) {
                            Text(AppStrings.starRain(lang), fontSize = 14.5.sp, fontWeight = FontWeight.Black, color = Ink)
                        }
                    }
                }

                LiquidSegmentedControl(
                    items = levelItems,
                    selectedKey = level.key,
                    onSelect = { onSelectLevel(StarRainLevel.fromKey(it)) },
                    modifier = Modifier.width(114.dp),
                    height = 38.dp
                )

                // Visual progress bar toward round trophy!
                LiquidGlassSurface(modifier = Modifier.weight(1f).height(38.dp), shape = RoundedCornerShape(50), elevation = 4.dp) {
                    Row(modifier = Modifier.fillMaxSize().padding(horizontal = 11.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        GlossyStarIcon(filled = true, animated = state.starRainCombo >= 2, modifier = Modifier.size(20.dp))
                        val frac = (state.starRainScore.toFloat() / level.roundGoal.toFloat()).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(11.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFFE7EFFA))
                                .border(1.dp, Color.White, RoundedCornerShape(50))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(frac.coerceAtLeast(0.06f))
                                    .clip(RoundedCornerShape(50))
                                    .background(Brush.horizontalGradient(listOf(Sun, Berry, Mint)))
                            )
                        }
                        Text(
                            text = "${state.starRainScore.formatLocalized(lang)}/${level.roundGoal.formatLocalized(lang)}",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Black,
                            color = Ink
                        )
                    }
                }

                if (state.starRainCombo >= 2) {
                    LiquidGlassSurface(shape = RoundedCornerShape(50), tint = Berry, elevation = 5.dp) {
                        Text(
                            text = AppStrings.comboLabel(state.starRainCombo, lang),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }

                LiquidGlassSurface(shape = RoundedCornerShape(50), tint = Sun, elevation = 5.dp) {
                    Row(modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        ConcertCrownIcon(modifier = Modifier.size(18.dp), animated = false)
                        Text(state.prefs.starRainBestScore.formatLocalized(lang), fontSize = 13.sp, fontWeight = FontWeight.Black, color = WarmBrown)
                    }
                }

                LiquidRoundButton(onClick = onCycleInstrument, size = 40.dp) {
                    InstrumentSoundIcon(state.prefs.instrumentSound, Modifier.size(24.dp))
                }
            }

            // Falling Stars Sky Lane — pixel-aligned with the 15 bars right below!
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.48f)
                        .padding(start = 24.dp, end = 12.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Read frameTick so ONLY this Canvas invalidates on each vsync!
                        val tick = frameTick
                        val w = size.width
                        val h = size.height
                        val gap = 4.dp.toPx()
                        val n = RahaInstrument.bars.size
                        val colW = (w - gap * (n - 1)) / n
                        val starR = (colW * 0.44f).coerceIn(13.dp.toPx(), 23.dp.toPx())

                        // Subtle lane rails for active columns
                        for (i in 0..level.maxBarIndex) {
                            val cx = i * (colW + gap) + colW / 2f
                            val barColor = profile.styleFor(RahaInstrument.bars[i].pitch).fill
                            drawLine(
                                color = barColor.copy(alpha = 0.22f),
                                start = Offset(cx, 6.dp.toPx()),
                                end = Offset(cx, h - 4.dp.toPx()),
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }

                        // Draw falling smiling candy stars!
                        for (idx in stars.indices) {
                            val s = stars[idx]
                            val bar = RahaInstrument.bars.getOrNull(s.barId) ?: continue
                            val style = profile.styleFor(bar.pitch)
                            val cx = s.barId * (colW + gap) + colW / 2f + sin(s.yFrac * 10f + s.wobblePhase) * 2.5.dp.toPx()
                            val cy = starR + s.yFrac * (h - starR * 1.6f)

                            // Soft halo glow behind falling star
                            drawCircle(Color.White.copy(alpha = 0.48f), starR * 1.24f, Offset(cx, cy))
                            drawCircle(style.fill.copy(alpha = 0.30f), starR * 1.42f, Offset(cx, cy))

                            // Vibrant star shape
                            val starPath = buildFallingStarPath(cx, cy, starR, starR * 0.54f)
                            drawPath(starPath, style.fill)
                            drawPath(starPath, Color.White, style = Stroke(width = 2.4.dp.toPx(), join = StrokeJoin.Round))

                            // Cute kawaii eyes & smile!
                            val eyeC = style.content
                            drawCircle(eyeC, starR * 0.11f, Offset(cx - starR * 0.24f, cy - starR * 0.04f))
                            drawCircle(eyeC, starR * 0.11f, Offset(cx + starR * 0.24f, cy - starR * 0.04f))
                            drawArc(
                                color = eyeC,
                                startAngle = 20f,
                                sweepAngle = 140f,
                                useCenter = false,
                                topLeft = Offset(cx - starR * 0.18f, cy - starR * 0.02f),
                                size = Size(starR * 0.36f, starR * 0.24f),
                                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        // Catch sparkle bursts!
                        for (idx in sparks.indices) {
                            val sp = sparks[idx]
                            val p = sp.progress.coerceIn(0f, 1f)
                            val fade = 1f - p
                            val cx = sp.barId * (colW + gap) + colW / 2f
                            val cy = starR + sp.yFrac * (h - starR * 1.6f)
                            drawCircle(Color.White.copy(alpha = fade * 0.85f), starR * (0.5f + p * 1.4f), Offset(cx, cy), style = Stroke(width = 3.dp.toPx() * fade))
                            for (k in 0 until 8) {
                                val a = k * (2f * PI.toFloat() / 8f)
                                val r = starR * (0.4f + p * 1.6f)
                                drawCircle(
                                    color = if (k % 2 == 0) Color(0xFFFFF59D).copy(alpha = fade) else sp.color.copy(alpha = fade),
                                    radius = 4.dp.toPx() * (1f - p * 0.5f),
                                    center = Offset(cx + cos(a) * r, cy + sin(a) * r)
                                )
                            }
                        }
                        // Prevent unused warning on tick
                        if (tick < 0L) drawCircle(Color.Transparent, 0f, Offset.Zero)
                    }
                }
            }

            // BellzBoard below the falling stars!
            BellzBoard(
                colorProfile = profile,
                highlightedBarId = guideBarId,
                activeBarIds = activeBars,
                showNoteLetters = state.prefs.showNoteLetters,
                useSolfegeLetters = state.prefs.useSolfegeNames,
                instrumentSound = state.prefs.instrumentSound,
                showPointer = false,
                hitTick = state.noteTick,
                wrongTapBarId = state.wrongTapBarId,
                wrongTapTick = state.wrongTapTick,
                onBarTap = { bar ->
                    if (isPaused) return@BellzBoard
                    // Find the lowest star in this column!
                    val hitIdx = stars.indices
                        .filter { stars[it].barId == bar.id }
                        .maxByOrNull { stars[it].yFrac }
                    if (hitIdx != null) {
                        val caught = stars.removeAt(hitIdx)
                        sparks.add(PopSpark(bar.id, caught.yFrac, 0f, profile.styleFor(bar.pitch).fill))
                        onCatchStar(bar)
                    } else {
                        onMissBar(bar)
                    }
                },
                modifier = Modifier.weight(0.52f)
            )
        }
    }
}

private fun buildFallingStarPath(cx: Float, cy: Float, outerR: Float, innerR: Float): Path {
    val path = Path()
    val startAngle = -PI / 2.0
    val step = PI / 5.0
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val a = startAngle + i * step
        val x = cx + (cos(a) * r).toFloat()
        val y = cy + (sin(a) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
