package com.mahsan.navarang.data.model

import androidx.annotation.RawRes
import com.mahsan.navarang.R

enum class InstrumentSound(val id: String) {
    GLOCKENSPIEL("glockenspiel"),
    MARIMBA("marimba"),
    MUSIC_BOX("music_box");

    fun next(): InstrumentSound = entries[(ordinal + 1) % entries.size]

    companion object {
        fun fromId(id: String?): InstrumentSound =
            entries.firstOrNull { it.id == id } ?: GLOCKENSPIEL
    }
}

enum class Pitch(val symbol: String, val solfegeFa: String, val solfegeEn: String, val diatonicIndex: Int) {
    C("C", "دو", "Do", 0),
    D("D", "ر", "Re", 1),
    E("E", "می", "Mi", 2),
    F("F", "فا", "Fa", 3),
    G("G", "سل", "Sol", 4),
    A("A", "لا", "La", 5),
    B("B", "سی", "Si", 6);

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
    @RawRes val soundResId: Int,
    @RawRes val marimbaResId: Int,
    @RawRes val musicBoxResId: Int
) {
    val staffStep: Int
        get() = (octave - 1) * 7 + pitch.diatonicIndex

    @RawRes
    fun soundFor(instrument: InstrumentSound): Int = when (instrument) {
        InstrumentSound.GLOCKENSPIEL -> soundResId
        InstrumentSound.MARIMBA -> marimbaResId
        InstrumentSound.MUSIC_BOX -> musicBoxResId
    }
}

object RahaInstrument {
    val bars: List<BellBar> = listOf(
        BellBar(0,  Pitch.C, 1, 1.00f, R.raw.bell_c5, R.raw.marimba_c5, R.raw.musicbox_c5),
        BellBar(1,  Pitch.D, 1, 0.96f, R.raw.bell_d5, R.raw.marimba_d5, R.raw.musicbox_d5),
        BellBar(2,  Pitch.E, 1, 0.92f, R.raw.bell_e5, R.raw.marimba_e5, R.raw.musicbox_e5),
        BellBar(3,  Pitch.F, 1, 0.88f, R.raw.bell_f5, R.raw.marimba_f5, R.raw.musicbox_f5),
        BellBar(4,  Pitch.G, 1, 0.84f, R.raw.bell_g5, R.raw.marimba_g5, R.raw.musicbox_g5),
        BellBar(5,  Pitch.A, 1, 0.80f, R.raw.bell_a5, R.raw.marimba_a5, R.raw.musicbox_a5),
        BellBar(6,  Pitch.B, 1, 0.76f, R.raw.bell_b5, R.raw.marimba_b5, R.raw.musicbox_b5),
        BellBar(7,  Pitch.C, 2, 0.72f, R.raw.bell_c6, R.raw.marimba_c6, R.raw.musicbox_c6),
        BellBar(8,  Pitch.D, 2, 0.68f, R.raw.bell_d6, R.raw.marimba_d6, R.raw.musicbox_d6),
        BellBar(9,  Pitch.E, 2, 0.64f, R.raw.bell_e6, R.raw.marimba_e6, R.raw.musicbox_e6),
        BellBar(10, Pitch.F, 2, 0.60f, R.raw.bell_f6, R.raw.marimba_f6, R.raw.musicbox_f6),
        BellBar(11, Pitch.G, 2, 0.56f, R.raw.bell_g6, R.raw.marimba_g6, R.raw.musicbox_g6),
        BellBar(12, Pitch.A, 2, 0.52f, R.raw.bell_a6, R.raw.marimba_a6, R.raw.musicbox_a6),
        BellBar(13, Pitch.B, 2, 0.48f, R.raw.bell_b6, R.raw.marimba_b6, R.raw.musicbox_b6),
        BellBar(14, Pitch.C, 3, 0.44f, R.raw.bell_c7, R.raw.marimba_c7, R.raw.musicbox_c7)
    )

    fun findBar(pitch: Pitch, octave: Int): BellBar? =
        bars.firstOrNull { it.pitch == pitch && it.octave == octave }
}
