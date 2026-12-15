package com.mahsan.navarang.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.mahsan.navarang.R
import com.mahsan.navarang.data.model.InstrumentSound
import com.mahsan.navarang.data.model.WorldTheme
import com.mahsan.navarang.data.repository.NotationMode
import com.mahsan.navarang.viewmodel.PlaySpeed
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

enum class CoachMood { IDLE, LISTENING, CHEERING, GENTLE_NUDGE }

@DrawableRes
fun songDrawableRes(songId: String): Int = when (songId) {
    "mary_little_lamb" -> R.drawable.ic_song_mary_little_lamb
    "jingle_bells" -> R.drawable.ic_song_jingle_bells
    "jingle_bells_full" -> R.drawable.ic_song_jingle_bells_full
    "twinkle_star" -> R.drawable.ic_song_twinkle_star
    "baroon_miad" -> R.drawable.ic_song_baroon_miad
    "atal_matal" -> R.drawable.ic_song_atal_matal
    "tab_tab_abbasi" -> R.drawable.ic_song_tab_tab_abbasi
    "old_macdonald" -> R.drawable.ic_song_old_macdonald
    "wheels_on_the_bus" -> R.drawable.ic_song_wheels_on_the_bus
    "happy_birthday" -> R.drawable.ic_song_happy_birthday
    "ode_to_joy" -> R.drawable.ic_song_ode_to_joy
    "frere_jacques" -> R.drawable.ic_song_frere_jacques
    "gonjeshkak" -> R.drawable.ic_song_gonjeshkak
    "khooneh_madarbozorg" -> R.drawable.ic_song_khooneh_madarbozorg
    "yankee_doodle" -> R.drawable.ic_song_yankee_doodle
    "ye_toop_daram" -> R.drawable.ic_song_ye_toop_daram
    "amoo_zanjirbaf" -> R.drawable.ic_song_amoo_zanjirbaf
    "row_your_boat" -> R.drawable.ic_song_row_your_boat
    "london_bridge" -> R.drawable.ic_song_london_bridge
    "baby_shark" -> R.drawable.ic_song_baby_shark
    "if_youre_happy" -> R.drawable.ic_song_if_youre_happy
    "brahms_lullaby" -> R.drawable.ic_song_brahms_lullaby
    "gol_e_gandom" -> R.drawable.ic_song_gol_e_gandom
    "fur_elise" -> R.drawable.ic_song_fur_elise
    "canon_in_c" -> R.drawable.ic_song_canon_in_c
    else -> R.drawable.ic_ui_logo
}

@Composable
private fun AnimatedWebpIcon(
    @DrawableRes resId: Int,
    modifier: Modifier = Modifier,
    animated: Boolean = false,
    phaseOffset: Float = 0f,
    tiltDeg: Float = 3.5f,
    bobPx: Float = 2.5f,
    breathe: Float = 0.03f,
    colorFilter: ColorFilter? = null
) {
    val phaseState = LocalAmbientPhase.current
    val animMod = if (animated) {
        Modifier.graphicsLayer {
            val a = (phaseState.value + phaseOffset) * (2f * PI).toFloat()
            val s = sin(a)
            translationY = s * bobPx
            rotationZ = cos(a) * tiltDeg
            val sc = 1f + s * breathe
            scaleX = sc
            scaleY = sc
        }
    } else Modifier

    Image(
        painter = painterResource(id = resId),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        colorFilter = colorFilter,
        modifier = modifier.then(animMod)
    )
}

@Composable
fun SongMascotIcon(songId: String, modifier: Modifier = Modifier, animated: Boolean = true, colorFilter: ColorFilter? = null) {
    val offset = ((songId.hashCode() and 0xFF) / 255f)
    AnimatedWebpIcon(songDrawableRes(songId), modifier, animated, offset, 2.8f, 2.2f, 0.026f, colorFilter)
}

@Composable fun HomeCottageIcon(modifier: Modifier = Modifier) = AnimatedWebpIcon(R.drawable.ic_ui_home, modifier)
@Composable fun NavarangLogoBadge(modifier: Modifier = Modifier) = AnimatedWebpIcon(R.drawable.ic_ui_logo, modifier, true, 0f, 3.8f, 1.8f, 0.03f)
@Composable fun XylophoneMiniIcon(modifier: Modifier = Modifier, animated: Boolean = false) = AnimatedWebpIcon(R.drawable.ic_ui_freeplay, modifier, animated, 0.15f, 5f, 1.8f, 0.03f)
@Composable fun SettingsGearIcon(modifier: Modifier = Modifier, animated: Boolean = false) = AnimatedWebpIcon(R.drawable.ic_ui_settings, modifier, animated, 0.45f, 8f, 0.8f, 0.02f)
@Composable fun ListeningHeadphoneMascot(modifier: Modifier = Modifier, isPlaying: Boolean = false) = AnimatedWebpIcon(R.drawable.ic_ui_listen, modifier, isPlaying, 0f, 7.5f, 2.4f, 0.055f)
@Composable fun RedFlagIcon(modifier: Modifier = Modifier) = AnimatedWebpIcon(R.drawable.ic_ui_flag, modifier, true, 0f, 5.5f, 1.5f, 0.02f)
@Composable fun MalletTapIcon(modifier: Modifier = Modifier) = AnimatedWebpIcon(R.drawable.ic_ui_practice, modifier, true, 0f, 10f, 2.2f, 0.035f)
@Composable fun EarGameOwlIcon(modifier: Modifier = Modifier, animated: Boolean = true) = AnimatedWebpIcon(R.drawable.ic_ui_ear_game, modifier, animated, 0.2f, 4.5f, 2.4f, 0.035f)
@Composable fun StickerAlbumIcon(modifier: Modifier = Modifier, animated: Boolean = false) = AnimatedWebpIcon(R.drawable.ic_ui_stickers, modifier, animated, 0.6f, 4f, 2.0f, 0.03f)
@Composable fun ConcertCrownIcon(modifier: Modifier = Modifier, animated: Boolean = true) = AnimatedWebpIcon(R.drawable.ic_ui_concert, modifier, animated, 0.1f, 5f, 2.4f, 0.04f)
@Composable fun KittenHeroMascot(modifier: Modifier = Modifier, animated: Boolean = true) = AnimatedWebpIcon(R.drawable.mascot_kitten_hero, modifier, animated, 0f, 2.6f, 4.5f, 0.025f)
@Composable fun KittenPeekMascot(modifier: Modifier = Modifier, animated: Boolean = true) = AnimatedWebpIcon(R.drawable.mascot_kitten_peek, modifier, animated, 0.25f, 2.2f, 2.5f, 0.018f)

@DrawableRes
fun instrumentDrawableRes(instrument: InstrumentSound): Int = when (instrument) {
    InstrumentSound.GLOCKENSPIEL -> R.drawable.ic_inst_glockenspiel
    InstrumentSound.MARIMBA -> R.drawable.ic_inst_marimba
    InstrumentSound.MUSIC_BOX -> R.drawable.ic_inst_musicbox
}

@Composable
fun InstrumentArtIcon(instrument: InstrumentSound, modifier: Modifier = Modifier, animated: Boolean = false) =
    AnimatedWebpIcon(instrumentDrawableRes(instrument), modifier, animated, instrument.ordinal * 0.28f, 3.8f, 3.0f, 0.03f)

@Composable
fun SpeedAnimalIcon(speed: PlaySpeed, modifier: Modifier = Modifier, animated: Boolean = false) {
    val res = when (speed) {
        PlaySpeed.SLOW -> R.drawable.ic_ui_speed_slow
        PlaySpeed.NORMAL -> R.drawable.ic_ui_speed_normal
        PlaySpeed.FAST -> R.drawable.ic_ui_speed_fast
    }
    AnimatedWebpIcon(
        resId = res,
        modifier = modifier,
        animated = animated,
        phaseOffset = 0f,
        tiltDeg = if (speed == PlaySpeed.FAST) 6.5f else 3.2f,
        bobPx = if (speed == PlaySpeed.FAST) 3.8f else 2.2f,
        breathe = 0.035f
    )
}

private fun buildStarPath(cx: Float, cy: Float, outerR: Float, innerR: Float, points: Int = 5): Path {
    val path = Path()
    val startAngle = -PI / 2.0
    val step = PI / points
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) outerR else innerR
        val a = startAngle + i * step
        val x = cx + (cos(a) * r).toFloat()
        val y = cy + (sin(a) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun DrawScope.drawMiniSparkle(center: Offset, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - r)
        cubicTo(center.x, center.y - r * 0.18f, center.x + r * 0.18f, center.y, center.x + r, center.y)
        cubicTo(center.x + r * 0.18f, center.y, center.x, center.y + r * 0.18f, center.x, center.y + r)
        cubicTo(center.x, center.y + r * 0.18f, center.x - r * 0.18f, center.y, center.x - r, center.y)
        cubicTo(center.x - r * 0.18f, center.y, center.x, center.y - r * 0.18f, center.x, center.y - r)
        close()
    }
    drawPath(path, color = color)
}

@Composable
fun GlossyStarIcon(filled: Boolean, modifier: Modifier = Modifier, withFace: Boolean = false, animated: Boolean = false) {
    if (filled && !withFace) {
        AnimatedWebpIcon(R.drawable.ic_ui_star_full, modifier, animated, 0f, 4f, 1.5f, 0.045f)
        return
    }
    val phaseState = LocalAmbientPhase.current
    Canvas(modifier = modifier) {
        val pulse = if (animated) 1f + sin(phaseState.value * 2f * PI.toFloat()) * 0.05f else 1f
        val u = min(size.width, size.height) * pulse
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outerR = u * 0.46f
        val innerR = u * 0.24f
        val star = buildStarPath(cx, cy, outerR, innerR)
        if (filled) {
            drawCircle(Color(0x55FFE14D), outerR * 1.15f, Offset(cx, cy))
            drawPath(star, Brush.verticalGradient(listOf(Color(0xFFFFF28C), Color(0xFFFFC933), Color(0xFFFF9800)), cy - outerR, cy + outerR))
            drawPath(star, Color(0xFFE07D00), style = Stroke(width = (u * 0.055f).coerceAtLeast(1.4f), join = StrokeJoin.Round))
            val fu = u * 0.28f
            val fcy = cy + u * 0.04f
            drawCircle(Color(0xFF2D2345), fu * 0.14f, Offset(cx - fu * 0.34f, fcy - fu * 0.08f))
            drawCircle(Color.White, fu * 0.045f, Offset(cx - fu * 0.38f, fcy - fu * 0.12f))
            drawCircle(Color(0xFF2D2345), fu * 0.14f, Offset(cx + fu * 0.34f, fcy - fu * 0.08f))
            drawCircle(Color.White, fu * 0.045f, Offset(cx + fu * 0.30f, fcy - fu * 0.12f))
            drawCircle(Color(0x88FF8DA1), fu * 0.16f, Offset(cx - fu * 0.52f, fcy + fu * 0.14f))
            drawCircle(Color(0x88FF8DA1), fu * 0.16f, Offset(cx + fu * 0.52f, fcy + fu * 0.14f))
            drawArc(Color(0xFF3E294D), 20f, 140f, false, Offset(cx - fu * 0.24f, fcy - fu * 0.04f), Size(fu * 0.48f, fu * 0.34f), style = Stroke(width = (fu * 0.11f).coerceAtLeast(1.4f), cap = StrokeCap.Round))
        } else {
            drawPath(star, color = Color.White.copy(alpha = 0.42f))
            drawPath(star, color = Color(0x99B4821C), style = Stroke(width = (u * 0.06f).coerceAtLeast(1.3f), join = StrokeJoin.Round))
        }
    }
}

/** Expressive little golden star friend who guides 4–6 year old kids visually without needing text! */
@Composable
fun MusicalStarCoachMascot(mood: CoachMood, modifier: Modifier = Modifier) {
    val phaseState = LocalAmbientPhase.current
    Canvas(modifier = modifier) {
        val wave = sin(phaseState.value * 4f * PI.toFloat())
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f + when (mood) {
            CoachMood.CHEERING -> -abs(wave) * u * 0.09f
            CoachMood.LISTENING -> wave * u * 0.05f
            else -> wave * u * 0.03f
        }
        val rot = when (mood) {
            CoachMood.GENTLE_NUDGE -> sin(phaseState.value * 6f * PI.toFloat()) * 9f
            CoachMood.LISTENING -> cos(phaseState.value * 2f * PI.toFloat()) * 7f
            CoachMood.CHEERING -> wave * 8f
            CoachMood.IDLE -> wave * 4f
        }
        val outerR = u * 0.44f
        val innerR = u * 0.24f
        rotate(rot, Offset(cx, cy)) {
            val star = buildStarPath(cx, cy, outerR, innerR)
            val fillTop = if (mood == CoachMood.CHEERING) Color(0xFFFFFA9C) else Color(0xFFFFF28C)
            val fillBot = if (mood == CoachMood.GENTLE_NUDGE) Color(0xFFFFA726) else Color(0xFFFFB300)
            drawPath(star, Brush.verticalGradient(listOf(fillTop, fillBot), cy - outerR, cy + outerR))
            drawPath(star, Color(0xFFCC7000), style = Stroke(width = (u * 0.06f).coerceAtLeast(1.4f), join = StrokeJoin.Round))

            val fu = u * 0.30f
            val fcy = cy + u * 0.04f
            // Eyes
            if (mood == CoachMood.CHEERING) {
                // Joyful ^ ^ eyes
                drawArc(Color(0xFF2D2345), 200f, 140f, false, Offset(cx - fu * 0.48f, fcy - fu * 0.16f), Size(fu * 0.28f, fu * 0.24f), style = Stroke(width = (fu * 0.13f).coerceAtLeast(1.4f), cap = StrokeCap.Round))
                drawArc(Color(0xFF2D2345), 200f, 140f, false, Offset(cx + fu * 0.20f, fcy - fu * 0.16f), Size(fu * 0.28f, fu * 0.24f), style = Stroke(width = (fu * 0.13f).coerceAtLeast(1.4f), cap = StrokeCap.Round))
            } else {
                drawCircle(Color(0xFF2D2345), fu * 0.14f, Offset(cx - fu * 0.32f, fcy - fu * 0.06f))
                drawCircle(Color.White, fu * 0.05f, Offset(cx - fu * 0.36f, fcy - fu * 0.10f))
                drawCircle(Color(0xFF2D2345), fu * 0.14f, Offset(cx + fu * 0.32f, fcy - fu * 0.06f))
                drawCircle(Color.White, fu * 0.05f, Offset(cx + fu * 0.28f, fcy - fu * 0.10f))
            }
            // Rosy cheeks
            drawCircle(Color(0x99FF80A0), fu * 0.15f, Offset(cx - fu * 0.50f, fcy + fu * 0.13f))
            drawCircle(Color(0x99FF80A0), fu * 0.15f, Offset(cx + fu * 0.50f, fcy + fu * 0.13f))
            // Mouth
            if (mood == CoachMood.GENTLE_NUDGE) {
                // Cute curious little "o"
                drawCircle(Color(0xFF3E294D), fu * 0.10f, Offset(cx, fcy + fu * 0.14f))
            } else {
                drawArc(Color(0xFF3E294D), 18f, 144f, false, Offset(cx - fu * 0.24f, fcy - fu * 0.02f), Size(fu * 0.48f, fu * 0.34f), style = Stroke(width = (fu * 0.11f).coerceAtLeast(1.4f), cap = StrokeCap.Round))
            }
        }
        if (mood == CoachMood.CHEERING) {
            drawMiniSparkle(Offset(cx + u * 0.38f, cy - u * 0.34f), u * 0.13f, Color(0xFFFFF59D))
            drawMiniSparkle(Offset(cx - u * 0.38f, cy - u * 0.30f), u * 0.10f, Color.White)
        }
    }
}

/** Visual icon for NotationMode (Colored Candy Dots / Note Letter / Musical Staff) so 4–6yo kids never need to read! */
@Composable
fun NotationModeIcon(mode: NotationMode, selected: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        when (mode) {
            NotationMode.COLORS -> {
                val r = u * 0.19f
                val c1 = if (selected) Color(0xFFFFF176) else Color(0xFF2272E0)
                val c2 = if (selected) Color(0xFFFF8A80) else Color(0xFFD92B2B)
                val c3 = if (selected) Color(0xFFA7FFEB) else Color(0xFF56C936)
                drawCircle(c1, r, Offset(cx - u * 0.27f, cy + u * 0.10f))
                drawCircle(c2, r, Offset(cx, cy - u * 0.14f))
                drawCircle(c3, r, Offset(cx + u * 0.27f, cy + u * 0.10f))
                drawCircle(Color.White.copy(alpha = 0.7f), r * 0.32f, Offset(cx - u * 0.31f, cy + u * 0.05f))
                drawCircle(Color.White.copy(alpha = 0.7f), r * 0.32f, Offset(cx - u * 0.04f, cy - u * 0.19f))
                drawCircle(Color.White.copy(alpha = 0.7f), r * 0.32f, Offset(cx + u * 0.23f, cy + u * 0.05f))
            }
            NotationMode.SOLFEGE -> {
                val col = if (selected) Color.White else Color(0xFF6B3FD8)
                drawCircle(col, u * 0.16f, Offset(cx - u * 0.14f, cy + u * 0.22f))
                drawLine(col, Offset(cx - u * 0.02f, cy + u * 0.20f), Offset(cx - u * 0.02f, cy - u * 0.28f), u * 0.10f, StrokeCap.Round)
                drawLine(col, Offset(cx - u * 0.02f, cy - u * 0.28f), Offset(cx + u * 0.28f, cy - u * 0.16f), u * 0.11f, StrokeCap.Round)
                drawMiniSparkle(Offset(cx + u * 0.28f, cy + u * 0.16f), u * 0.14f, if (selected) Color(0xFFFFF59D) else Color(0xFFFFB300))
            }
            NotationMode.STAFF -> {
                val lineCol = if (selected) Color.White.copy(alpha = 0.85f) else Color(0xFF1A7A58)
                val stroke = (u * 0.07f).coerceAtLeast(1.1f)
                for (i in -1..1) {
                    val y = cy + i * u * 0.22f
                    drawLine(lineCol, Offset(cx - u * 0.38f, y), Offset(cx + u * 0.38f, y), stroke, StrokeCap.Round)
                }
                val noteCol = if (selected) Color(0xFFFFF59D) else Color(0xFFFF7043)
                drawCircle(noteCol, u * 0.14f, Offset(cx - u * 0.06f, cy + u * 0.11f))
                drawLine(noteCol, Offset(cx + u * 0.05f, cy + u * 0.10f), Offset(cx + u * 0.05f, cy - u * 0.32f), u * 0.09f, StrokeCap.Round)
            }
        }
    }
}

/** Visual big-bars vs small-bars icon for Octave Shift so a 4yo instantly understands "big vs tiny bars"! */
@Composable
fun OctaveSizeBarsIcon(isHigh: Boolean, modifier: Modifier = Modifier) {
    val phaseState = LocalAmbientPhase.current
    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val cols = listOf(Color(0xFF2272E0), Color(0xFFF6D51E), Color(0xFF56C936))
        val barW = u * 0.20f
        val gap = u * 0.07f
        val totalW = barW * 3f + gap * 2f
        val startX = cx - totalW / 2f
        val heights = if (isHigh) listOf(0.46f, 0.38f, 0.30f) else listOf(0.82f, 0.72f, 0.62f)
        val bob = if (isHigh) sin(phaseState.value * 4f * PI.toFloat()) * u * 0.04f else 0f
        heights.forEachIndexed { idx, hf ->
            val bh = u * hf
            val x = startX + idx * (barW + gap)
            val y = cy - bh / 2f + bob
            drawRoundRect(cols[idx], Offset(x, y), Size(barW, bh), CornerRadius(barW * 0.4f))
            drawRoundRect(Color.White.copy(alpha = 0.85f), Offset(x, y), Size(barW, bh), CornerRadius(barW * 0.4f), style = Stroke(width = 1.2f))
        }
        if (isHigh) {
            drawMiniSparkle(Offset(cx + u * 0.32f, cy - u * 0.30f), u * 0.14f, Color(0xFFFFF59D))
        }
    }
}

/** Dancing animated sound wave equalizer bars for Listen / Playing states. */
@Composable
fun AnimatedSoundWaveIcon(color: Color, active: Boolean, modifier: Modifier = Modifier) {
    val phaseState = LocalAmbientPhase.current
    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val barW = u * 0.17f
        val gap = u * 0.10f
        val startX = cx - (barW * 3f + gap * 2f) / 2f
        val ph = phaseState.value * 6f * PI.toFloat()
        for (i in 0 until 3) {
            val factor = if (active) 0.32f + 0.54f * abs(sin(ph + i * 1.1f)) else listOf(0.42f, 0.72f, 0.50f)[i]
            val bh = u * factor
            val x = startX + i * (barW + gap)
            drawRoundRect(color, Offset(x, cy - bh / 2f), Size(barW, bh), CornerRadius(barW * 0.5f))
        }
    }
}

/** Magical rainbow arc + sparkle icon for Free Play's rainbow wave button. */
@Composable
fun RainbowWaveIcon(animated: Boolean, modifier: Modifier = Modifier) {
    val phaseState = LocalAmbientPhase.current
    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height * 0.68f
        val colors = listOf(Color(0xFFFF5A5F), Color(0xFFFFB703), Color(0xFF28D59C), Color(0xFF33A6FF))
        val sw = u * 0.11f
        val pulse = if (animated) 1f + sin(phaseState.value * 6f * PI.toFloat()) * 0.08f else 1f
        colors.forEachIndexed { idx, col ->
            val r = (u * 0.42f - idx * sw * 0.85f) * pulse
            if (r > 0f) {
                drawArc(
                    color = col,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(cx - r, cy - r),
                    size = Size(r * 2f, r * 2f),
                    style = Stroke(width = sw, cap = StrokeCap.Round)
                )
            }
        }
        val sp = if (animated) 0.8f + 0.4f * sin(phaseState.value * 8f * PI.toFloat()) else 1f
        drawMiniSparkle(Offset(cx + u * 0.32f, cy - u * 0.38f), u * 0.14f * sp, Color(0xFFFFF59D))
    }
}

@Composable
fun OctaveBellIcon(isHigh: Boolean, modifier: Modifier = Modifier) {
    val phaseState = LocalAmbientPhase.current
    Canvas(modifier = modifier) {
        val swing = sin(phaseState.value * 2f * PI.toFloat()) * 7f
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        rotate(swing, Offset(cx, cy - u * 0.30f)) {
            drawCircle(Color(0xFFD47B00), u * 0.09f, Offset(cx, cy + u * 0.30f))
            val bell = Path().apply {
                moveTo(cx, cy - u * 0.34f)
                cubicTo(cx + u * 0.28f, cy - u * 0.32f, cx + u * 0.28f, cy + u * 0.10f, cx + u * 0.36f, cy + u * 0.24f)
                lineTo(cx - u * 0.36f, cy + u * 0.24f)
                cubicTo(cx - u * 0.28f, cy + u * 0.10f, cx - u * 0.28f, cy - u * 0.32f, cx, cy - u * 0.34f)
                close()
            }
            val topCol = if (isHigh) Color(0xFFFFF39C) else Color(0xFFFFE270)
            val botCol = if (isHigh) Color(0xFFFFAB2E) else Color(0xFFE07D00)
            drawPath(bell, Brush.verticalGradient(listOf(topCol, botCol)))
            drawPath(bell, Color(0xFFB55D00), style = Stroke(width = u * 0.04f, join = StrokeJoin.Round))
            drawLine(Color.White.copy(alpha = 0.72f), Offset(cx - u * 0.12f, cy - u * 0.20f), Offset(cx - u * 0.18f, cy + u * 0.10f), u * 0.06f, StrokeCap.Round)
            drawCircle(Color(0xFFFFC107), u * 0.065f, Offset(cx, cy - u * 0.36f))
        }
        if (isHigh) drawMiniSparkle(Offset(cx + u * 0.34f, cy - u * 0.24f), u * 0.11f, Color(0xFFFFF59D))
    }
}

@Composable
fun SparkleCoachIcon(modifier: Modifier = Modifier) {
    val phaseState = LocalAmbientPhase.current
    Canvas(modifier = modifier) {
        val rot = sin(phaseState.value * 2f * PI.toFloat()) * 11f
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        rotate(rot, Offset(cx, cy)) {
            drawMiniSparkle(Offset(cx, cy), u * 0.42f, Color(0xFFFFB700))
            drawMiniSparkle(Offset(cx, cy), u * 0.24f, Color(0xFFFFF8C4))
        }
        drawMiniSparkle(Offset(cx + u * 0.30f, cy - u * 0.28f), u * 0.14f, Color(0xFFFF8C00))
    }
}

@Composable
fun DifficultyBadgeIcon(difficultyKey: String, modifier: Modifier = Modifier, selected: Boolean = false) {
    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        when (difficultyKey.lowercase()) {
            "easy" -> {
                val col = if (selected) Color(0xFFE8FFF4) else Color(0xFF1BBF7B)
                val leafL = Path().apply {
                    moveTo(cx, cy + u * 0.22f)
                    cubicTo(cx - u * 0.36f, cy + u * 0.18f, cx - u * 0.36f, cy - u * 0.24f, cx - u * 0.02f, cy - u * 0.10f)
                    close()
                }
                val leafR = Path().apply {
                    moveTo(cx, cy + u * 0.18f)
                    cubicTo(cx + u * 0.38f, cy + u * 0.10f, cx + u * 0.36f, cy - u * 0.32f, cx + u * 0.02f, cy - u * 0.14f)
                    close()
                }
                drawPath(leafL, color = col)
                drawPath(leafR, color = col)
                drawLine(col, Offset(cx, cy + u * 0.36f), Offset(cx, cy + u * 0.02f), u * 0.09f, StrokeCap.Round)
            }
            "medium" -> drawPath(buildStarPath(cx, cy, u * 0.42f, u * 0.21f), color = if (selected) Color(0xFFFFF7B2) else Color(0xFFFFA726))
            "hard" -> {
                val crown = Path().apply {
                    moveTo(cx - u * 0.34f, cy + u * 0.24f)
                    lineTo(cx - u * 0.40f, cy - u * 0.16f)
                    lineTo(cx - u * 0.15f, cy + u * 0.02f)
                    lineTo(cx, cy - u * 0.28f)
                    lineTo(cx + u * 0.15f, cy + u * 0.02f)
                    lineTo(cx + u * 0.40f, cy - u * 0.16f)
                    lineTo(cx + u * 0.34f, cy + u * 0.24f)
                    close()
                }
                drawPath(crown, color = if (selected) Color(0xFFFFEB85) else Color(0xFF8B5CF6))
            }
            else -> {
                val col = if (selected) Color.White else Color(0xFF2196F3)
                drawCircle(col, u * 0.13f, Offset(cx - u * 0.17f, cy + u * 0.22f))
                drawCircle(col, u * 0.13f, Offset(cx + u * 0.19f, cy + u * 0.15f))
                drawLine(col, Offset(cx - u * 0.07f, cy + u * 0.20f), Offset(cx - u * 0.07f, cy - u * 0.24f), u * 0.09f, StrokeCap.Round)
                drawLine(col, Offset(cx + u * 0.29f, cy + u * 0.13f), Offset(cx + u * 0.29f, cy - u * 0.30f), u * 0.09f, StrokeCap.Round)
                drawLine(col, Offset(cx - u * 0.07f, cy - u * 0.24f), Offset(cx + u * 0.29f, cy - u * 0.30f), u * 0.12f, StrokeCap.Round)
            }
        }
    }
}

@Composable
fun NoteLetterBadgeIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF66B8FF), Color(0xFF217CE0))), Offset(u * 0.08f, u * 0.08f), Size(u * 0.84f, u * 0.84f), CornerRadius(u * 0.24f))
        drawArc(Color.White, 42f, 276f, false, Offset(u * 0.28f, u * 0.28f), Size(u * 0.44f, u * 0.44f), style = Stroke(width = u * 0.11f, cap = StrokeCap.Round))
    }
}

@Composable
fun SoundToggleIcon(muted: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val bodyColor = if (muted) Color(0xFFE55353) else Color(0xFF1BBF7B)
        val speaker = Path().apply {
            moveTo(cx - u * 0.32f, cy - u * 0.13f); lineTo(cx - u * 0.14f, cy - u * 0.13f)
            lineTo(cx + u * 0.06f, cy - u * 0.30f); lineTo(cx + u * 0.06f, cy + u * 0.30f)
            lineTo(cx - u * 0.14f, cy + u * 0.13f); lineTo(cx - u * 0.32f, cy + u * 0.13f); close()
        }
        drawPath(speaker, color = bodyColor)
        if (muted) {
            drawLine(bodyColor, Offset(cx + u * 0.16f, cy - u * 0.14f), Offset(cx + u * 0.36f, cy + u * 0.14f), u * 0.08f, StrokeCap.Round)
            drawLine(bodyColor, Offset(cx + u * 0.36f, cy - u * 0.14f), Offset(cx + u * 0.16f, cy + u * 0.14f), u * 0.08f, StrokeCap.Round)
        } else {
            drawArc(bodyColor, -45f, 90f, false, Offset(cx + u * 0.02f, cy - u * 0.20f), Size(u * 0.26f, u * 0.40f), style = Stroke(width = u * 0.075f, cap = StrokeCap.Round))
            drawArc(bodyColor.copy(alpha = 0.65f), -48f, 96f, false, Offset(cx + u * 0.06f, cy - u * 0.30f), Size(u * 0.36f, u * 0.60f), style = Stroke(width = u * 0.065f, cap = StrokeCap.Round))
        }
    }
}

/** Cute icon for each of the 4 selectable storybook game worlds. */
@Composable
fun WorldThemeIcon(world: WorldTheme, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        when (world) {
            WorldTheme.SKY -> {
                drawCircle(Color(0xFFFFCA28), u * 0.25f, Offset(cx - u * 0.14f, cy - u * 0.14f))
                drawCircle(Color.White, u * 0.21f, Offset(cx + u * 0.10f, cy + u * 0.10f))
                drawCircle(Color.White, u * 0.16f, Offset(cx - u * 0.08f, cy + u * 0.14f))
                drawCircle(Color.White, u * 0.15f, Offset(cx + u * 0.24f, cy + u * 0.14f))
            }
            WorldTheme.OCEAN -> {
                drawCircle(Color(0xFF00BCD4), u * 0.40f, Offset(cx, cy))
                // Cute orange tropical fish inside
                drawOval(Color(0xFFFF8A5B), Offset(cx - u * 0.18f, cy - u * 0.12f), Size(u * 0.40f, u * 0.25f))
                drawCircle(Color(0xFFFFD54F), u * 0.11f, Offset(cx - u * 0.22f, cy))
                drawCircle(Color(0xFF1E2952), u * 0.045f, Offset(cx + u * 0.10f, cy - u * 0.02f))
            }
            WorldTheme.NIGHT -> {
                drawCircle(Color(0xFF392F8C), u * 0.42f, Offset(cx, cy))
                drawCircle(Color(0xFFFFE57F), u * 0.26f, Offset(cx - u * 0.04f, cy))
                drawCircle(Color(0xFF392F8C), u * 0.22f, Offset(cx + u * 0.09f, cy - u * 0.07f))
                drawMiniSparkle(Offset(cx + u * 0.22f, cy - u * 0.16f), u * 0.11f, Color(0xFFFFF59D))
            }
            WorldTheme.FOREST -> {
                drawLine(Color(0xFF8D5524), Offset(cx, cy + u * 0.36f), Offset(cx, cy + u * 0.04f), u * 0.14f, StrokeCap.Round)
                drawCircle(Color(0xFF38B856), u * 0.28f, Offset(cx, cy - u * 0.10f))
                drawCircle(Color(0xFF66DB78), u * 0.16f, Offset(cx - u * 0.14f, cy - u * 0.02f))
                drawCircle(Color(0xFFFF80AB), u * 0.08f, Offset(cx + u * 0.12f, cy - u * 0.08f))
            }
        }
    }
}

/** Cute icon for the 3 switchable musical instruments (Glockenspiel Bell / Wooden Marimba / Fairy Music Box). */
@Composable
fun InstrumentSoundIcon(instrument: InstrumentSound, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        when (instrument) {
            InstrumentSound.GLOCKENSPIEL -> {
                drawCircle(Color(0xFFD98600), u * 0.10f, Offset(cx, cy + u * 0.32f))
                val bell = Path().apply {
                    moveTo(cx, cy - u * 0.34f)
                    cubicTo(cx + u * 0.30f, cy - u * 0.30f, cx + u * 0.28f, cy + u * 0.10f, cx + u * 0.36f, cy + u * 0.24f)
                    lineTo(cx - u * 0.36f, cy + u * 0.24f)
                    cubicTo(cx - u * 0.28f, cy + u * 0.10f, cx - u * 0.30f, cy - u * 0.30f, cx, cy - u * 0.34f)
                    close()
                }
                drawPath(bell, Color(0xFFFFCA28))
                drawPath(bell, Color(0xFFB55D00), style = Stroke(width = u * 0.055f, join = StrokeJoin.Round))
                drawMiniSparkle(Offset(cx + u * 0.32f, cy - u * 0.26f), u * 0.12f, Color(0xFFFFF59D))
            }
            InstrumentSound.MARIMBA -> {
                // Warm wooden rosewood bars
                val barCols = listOf(Color(0xFFC86D3B), Color(0xFFA85428), Color(0xFF8C411D))
                val bw = u * 0.21f
                val gap = u * 0.07f
                val startX = cx - (bw * 3f + gap * 2f) / 2f
                listOf(0.76f, 0.62f, 0.48f).forEachIndexed { i, hf ->
                    val bh = u * hf
                    val x = startX + i * (bw + gap)
                    drawRoundRect(barCols[i], Offset(x, cy - bh / 2f), Size(bw, bh), CornerRadius(bw * 0.35f))
                    drawCircle(Color(0xFFFFE0B2), bw * 0.16f, Offset(x + bw / 2f, cy - bh * 0.30f))
                    drawCircle(Color(0xFFFFE0B2), bw * 0.16f, Offset(x + bw / 2f, cy + bh * 0.30f))
                }
            }
            InstrumentSound.MUSIC_BOX -> {
                // Dreamy purple wind-up music box with golden musical note
                drawRoundRect(Color(0xFF9C6BFF), Offset(cx - u * 0.32f, cy - u * 0.06f), Size(u * 0.64f, u * 0.42f), CornerRadius(u * 0.12f))
                drawRoundRect(Color(0xFF6B3FD8), Offset(cx - u * 0.32f, cy - u * 0.06f), Size(u * 0.64f, u * 0.42f), CornerRadius(u * 0.12f), style = Stroke(width = u * 0.05f))
                // Golden winding key on top & musical sparkle
                drawCircle(Color(0xFFFFD54F), u * 0.11f, Offset(cx - u * 0.04f, cy - u * 0.24f))
                drawLine(Color(0xFFFFD54F), Offset(cx + u * 0.04f, cy - u * 0.24f), Offset(cx + u * 0.04f, cy - u * 0.42f), u * 0.07f, StrokeCap.Round)
                drawLine(Color(0xFFFFD54F), Offset(cx + u * 0.04f, cy - u * 0.42f), Offset(cx + u * 0.22f, cy - u * 0.34f), u * 0.08f, StrokeCap.Round)
                drawMiniSparkle(Offset(cx - u * 0.28f, cy - u * 0.28f), u * 0.10f, Color(0xFFFFF59D))
            }
        }
    }
}

/** Vibrant falling rainbow star icon for the Star Rain Arcade Mini-Game! */
@Composable
fun StarRainArcadeIcon(animated: Boolean = true, modifier: Modifier = Modifier) {
    val phaseState = LocalAmbientPhase.current
    Canvas(modifier = modifier) {
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val dy = if (animated) sin(phaseState.value * 4f * PI.toFloat()) * u * 0.08f else 0f
        val cy = size.height * 0.56f + dy
        // Rainbow falling tail lines
        drawLine(Color(0xFFFF80AB), Offset(cx - u * 0.22f, cy - u * 0.44f), Offset(cx - u * 0.08f, cy - u * 0.14f), u * 0.09f, StrokeCap.Round)
        drawLine(Color(0xFFFFF176), Offset(cx, cy - u * 0.48f), Offset(cx, cy - u * 0.16f), u * 0.10f, StrokeCap.Round)
        drawLine(Color(0xFF80D8FF), Offset(cx + u * 0.22f, cy - u * 0.44f), Offset(cx + u * 0.08f, cy - u * 0.14f), u * 0.09f, StrokeCap.Round)
        val star = buildStarPath(cx, cy, u * 0.34f, u * 0.17f)
        drawPath(star, Color(0xFFFFD54F))
        drawPath(star, Color(0xFFE07D00), style = Stroke(width = u * 0.055f, join = StrokeJoin.Round))
    }
}

/** Adorable bouncing cartoon pointing finger for the zero-text first-launch kid guide! */
@Composable
fun PointingHandGuideIcon(modifier: Modifier = Modifier) {
    val phaseState = LocalAmbientPhase.current
    Canvas(modifier = modifier) {
        val bob = sin(phaseState.value * 6f * PI.toFloat()) * size.minDimension * 0.08f
        val u = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f + bob
        // Glow ring around fingertip
        drawCircle(Color(0x66FFF176), u * 0.24f, Offset(cx, cy - u * 0.26f))
        // Palm
        drawRoundRect(Color(0xFFFFE0B2), Offset(cx - u * 0.22f, cy - u * 0.02f), Size(u * 0.44f, u * 0.36f), CornerRadius(u * 0.16f))
        // Pointing index finger straight up
        drawRoundRect(Color(0xFFFFE0B2), Offset(cx - u * 0.09f, cy - u * 0.36f), Size(u * 0.18f, u * 0.40f), CornerRadius(u * 0.09f))
        // Outline
        drawRoundRect(Color(0xFFC67B3C), Offset(cx - u * 0.22f, cy - u * 0.02f), Size(u * 0.44f, u * 0.36f), CornerRadius(u * 0.16f), style = Stroke(width = u * 0.05f))
        drawRoundRect(Color(0xFFC67B3C), Offset(cx - u * 0.09f, cy - u * 0.36f), Size(u * 0.18f, u * 0.40f), CornerRadius(u * 0.09f), style = Stroke(width = u * 0.05f))
        // Cute wristband cuff
        drawRoundRect(Color(0xFF2BA2FF), Offset(cx - u * 0.19f, cy + u * 0.28f), Size(u * 0.38f, u * 0.12f), CornerRadius(u * 0.06f))
    }
}
