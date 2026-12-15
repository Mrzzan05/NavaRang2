package com.mahsan.navarang.data.model

import androidx.annotation.RawRes
import com.mahsan.navarang.R

enum class Pitch(val symbol: String, val solfegeFa: String, val diatonicIndex: Int) {
    C("C", "دو", 0), D("D", "ر", 1), E("E", "می", 2), F("F", "فا", 3),
    G("G", "سل", 4), A("A", "لا", 5), B("B", "سی", 6);

    companion object {
        fun fromSymbol(symbol: String): Pitch? =
            entries.firstOrNull { it.symbol.equals(symbol.trim(), ignoreCase = true) }
    }
}

data class BellBar(
    val id: Int,
    val pitch: Pitch,
    val octave: Int,
    val heightFraction: Float,
    @RawRes val soundResId: Int
) {
    val staffStep: Int
        get() = (octave - 1) * 7 + pitch.diatonicIndex
}

object RahaInstrument {
    val bars: List<BellBar> = listOf(
        BellBar(0,  Pitch.C, 1, 1.00f, R.raw.bell_c5),
        BellBar(1,  Pitch.D, 1, 0.96f, R.raw.bell_d5),
        BellBar(2,  Pitch.E, 1, 0.92f, R.raw.bell_e5),
        BellBar(3,  Pitch.F, 1, 0.88f, R.raw.bell_f5),
        BellBar(4,  Pitch.G, 1, 0.84f, R.raw.bell_g5),
        BellBar(5,  Pitch.A, 1, 0.80f, R.raw.bell_a5),
        BellBar(6,  Pitch.B, 1, 0.76f, R.raw.bell_b5),
        BellBar(7,  Pitch.C, 2, 0.72f, R.raw.bell_c6),
        BellBar(8,  Pitch.D, 2, 0.68f, R.raw.bell_d6),
        BellBar(9,  Pitch.E, 2, 0.64f, R.raw.bell_e6),
        BellBar(10, Pitch.F, 2, 0.60f, R.raw.bell_f6),
        BellBar(11, Pitch.G, 2, 0.56f, R.raw.bell_g6),
        BellBar(12, Pitch.A, 2, 0.52f, R.raw.bell_a6),
        BellBar(13, Pitch.B, 2, 0.48f, R.raw.bell_b6),
        BellBar(14, Pitch.C, 3, 0.44f, R.raw.bell_c7)
    )

    fun findBar(pitch: Pitch, octave: Int): BellBar? =
        bars.firstOrNull { it.pitch == pitch && it.octave == octave }
}
