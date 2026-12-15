package com.mahsan.navarang.data.model

import kotlinx.serialization.Serializable

@Serializable
data class SongIndex(
    val songs: List<String>
)

@Serializable
data class Song(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val category: String = "کودکانه",
    val difficulty: String = "easy",
    val defaultBpm: Int = 110,
    val defaultOctave: Int = 1,
    val emoji: String = "🎵",
    val steps: List<SongStep>
) {
    val difficultyLabelFa: String
        get() = when (difficulty.lowercase()) {
            "easy" -> "آسان"
            "medium" -> "متوسط"
            "hard" -> "پیشرفته"
            else -> "آسان"
        }
}

@Serializable
data class SongStep(
    val id: Int,
    val title: String,
    val hint: String = "",
    val notes: List<SongNote>
)

@Serializable
data class SongNote(
    val pitch: String,
    val octave: Int = 1,
    val beats: Double = 1.0
)
