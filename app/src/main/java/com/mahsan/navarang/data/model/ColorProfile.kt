package com.mahsan.navarang.data.model

import androidx.compose.ui.graphics.Color

data class BarColorStyle(
    val nameFa: String,
    val fill: Color,
    val border: Color,
    val content: Color
)

enum class ColorProfile(val id: String, val titleFa: String, val subtitleFa: String) {
    RAHA_2_OCTAVE(
        id = "raha",
        titleFa = "بلز رها ۲ اکتاو (پیش‌فرض)",
        subtitleFa = "آبی، بنفش، قرمز، نارنجی، زرد، سبز روشن، سبز تیره"
    ),
    BOOMWHACKER(
        id = "boomwhacker",
        titleFa = "رنگ‌بندی استاندارد بین‌المللی",
        subtitleFa = "قرمز، نارنجی، زرد، سبز روشن، سبز تیره، بنفش، صورتی"
    );

    fun styleFor(pitch: Pitch): BarColorStyle = when (this) {
        RAHA_2_OCTAVE -> when (pitch) {
            Pitch.C -> BarColorStyle("آبی", Color(0xFF2272E0), Color(0xFF1752A8), Color.White)
            Pitch.D -> BarColorStyle("بنفش", Color(0xFF7B3FD0), Color(0xFF5629A0), Color.White)
            Pitch.E -> BarColorStyle("قرمز", Color(0xFFD92B2B), Color(0xFF9E1B1B), Color.White)
            Pitch.F -> BarColorStyle("نارنجی", Color(0xFFF28522), Color(0xFFBA5F0C), Color.White)
            Pitch.G -> BarColorStyle("زرد", Color(0xFFF6D51E), Color(0xFFC2A406), Color(0xFF1E293B))
            Pitch.A -> BarColorStyle("سبز روشن", Color(0xFF56C936), Color(0xFF2D8A16), Color.White)
            Pitch.B -> BarColorStyle("سبز تیره", Color(0xFF0E7C4B), Color(0xFF074D2E), Color.White)
        }
        BOOMWHACKER -> when (pitch) {
            Pitch.C -> BarColorStyle("قرمز", Color(0xFFE53935), Color(0xFFB71C1C), Color.White)
            Pitch.D -> BarColorStyle("نارنجی", Color(0xFFFB8C00), Color(0xFFE65100), Color.White)
            Pitch.E -> BarColorStyle("زرد", Color(0xFFFDD835), Color(0xFFF9A825), Color(0xFF1E293B))
            Pitch.F -> BarColorStyle("سبز روشن", Color(0xFF43A047), Color(0xFF1B5E20), Color.White)
            Pitch.G -> BarColorStyle("سبز آبی", Color(0xFF00897B), Color(0xFF004D40), Color.White)
            Pitch.A -> BarColorStyle("بنفش", Color(0xFF5E35B1), Color(0xFF311B92), Color.White)
            Pitch.B -> BarColorStyle("صورتی", Color(0xFFD81B60), Color(0xFF880E4F), Color.White)
        }
    }

    companion object {
        fun fromId(id: String?): ColorProfile =
            entries.firstOrNull { it.id == id } ?: RAHA_2_OCTAVE
    }
}
