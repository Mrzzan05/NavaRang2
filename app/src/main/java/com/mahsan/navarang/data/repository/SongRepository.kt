package com.mahsan.navarang.data.repository

import android.content.Context
import android.util.Log
import com.mahsan.navarang.data.model.Song
import com.mahsan.navarang.data.model.SongIndex
import kotlinx.serialization.json.Json

class SongRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    fun loadAllSongs(): List<Song> {
        val indexText = context.assets.open("songs/index.json").bufferedReader().use { it.readText() }
        val index = json.decodeFromString<SongIndex>(indexText)
        return index.songs.mapNotNull { id ->
            runCatching {
                val songText = context.assets.open("songs/$id.json").bufferedReader().use { it.readText() }
                json.decodeFromString<Song>(songText)
            }.onFailure { error ->
                // A broken song must never crash the app, but it should not vanish silently either.
                Log.e("SongRepository", "Could not load song '$id'", error)
            }.getOrNull()
        }
    }
}
