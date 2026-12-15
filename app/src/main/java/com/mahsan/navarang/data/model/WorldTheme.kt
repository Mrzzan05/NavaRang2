package com.mahsan.navarang.data.model

import androidx.compose.ui.graphics.Color

enum class WorldTheme(
    val id: String,
    val previewColor: Color,
    val previewEdge: Color
) {
    SKY("sky", Color(0xFF4BB8FF), Color(0xFF1D83D4)),
    OCEAN("ocean", Color(0xFF18C2C8), Color(0xFF0A8592)),
    NIGHT("night", Color(0xFF4C3B9E), Color(0xFF281D66)),
    FOREST("forest", Color(0xFF4DC968), Color(0xFF248E3F));

    fun next(): WorldTheme = entries[(ordinal + 1) % entries.size]

    companion object {
        fun fromId(id: String?): WorldTheme =
            entries.firstOrNull { it.id == id } ?: SKY
    }
}
