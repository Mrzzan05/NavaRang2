package com.mahsan.navarang

import com.mahsan.navarang.data.model.InstrumentSound
import com.mahsan.navarang.data.model.Pitch
import com.mahsan.navarang.data.model.RahaInstrument
import com.mahsan.navarang.data.model.Song
import com.mahsan.navarang.data.model.SongIndex
import com.mahsan.navarang.ui.util.AppLanguage
import com.mahsan.navarang.ui.util.AppStrings
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Runs on every push (GitHub Actions). If you add or edit a song JSON and break something,
 * the build fails here with a message that says exactly which song and which note is wrong.
 */
class SongJsonValidationTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val songsDir = File("src/main/assets/songs")
    private val drawablesDir = File("src/main/res/drawable-nodpi")
    private val rawDir = File("src/main/res/raw")
    private val allowedDifficulties = setOf("easy", "medium", "hard")

    private fun readIndex(): SongIndex {
        assertTrue("songs directory must exist at ${songsDir.absolutePath}", songsDir.exists())
        val indexFile = File(songsDir, "index.json")
        assertTrue("index.json must exist", indexFile.exists())
        return json.decodeFromString<SongIndex>(indexFile.readText())
    }

    @Test
    fun indexIsNotEmptyAndHasNoDuplicates() {
        val index = readIndex()
        assertFalse("index.json must not be empty", index.songs.isEmpty())
        assertEquals("index.json lists a song twice", index.songs.size, index.songs.toSet().size)
    }

    @Test
    fun everySongFileIsRegisteredInIndex() {
        val index = readIndex().songs.toSet()
        val onDisk = songsDir.listFiles { f -> f.extension == "json" && f.name != "index.json" }!!
            .map { it.nameWithoutExtension }
            .toSet()
        val orphans = onDisk - index
        assertTrue("Song files not listed in index.json (they would never show up in the app): $orphans", orphans.isEmpty())
    }

    @Test
    fun everySongHasMatchingMascotArtwork() {
        val index = readIndex()
        index.songs.forEach { songId ->
            val iconFile = File(drawablesDir, "ic_song_$songId.webp")
            assertTrue("Missing mascot artwork drawable: ${iconFile.path}", iconFile.exists())
        }
    }

    @Test
    fun storybookWorldsMascotsAndInstrumentAssetsExist() {
        listOf(
            "bg_world_sky.webp",
            "bg_world_ocean.webp",
            "bg_world_night.webp",
            "bg_world_forest.webp",
            "mascot_kitten_hero.webp",
            "mascot_kitten_peek.webp",
            "ic_inst_glockenspiel.webp",
            "ic_inst_marimba.webp",
            "ic_inst_musicbox.webp"
        ).forEach { name ->
            assertTrue("Missing storybook artwork: $name", File(drawablesDir, name).exists())
        }
        assertEquals("App must default to Persian (FA)", AppLanguage.FA, AppLanguage.fromId(null))
        assertEquals("App must default to Persian (FA) on unknown id", AppLanguage.FA, AppLanguage.fromId("unknown"))
        assertEquals("English selection must still work", AppLanguage.EN, AppLanguage.fromId("en"))
    }

    @Test
    fun allThreeInstrumentsAndSfxAudioFilesExist() {
        val prefixes = listOf("bell", "marimba", "musicbox")
        val notes = listOf("c5", "d5", "e5", "f5", "g5", "a5", "b5", "c6", "d6", "e6", "f6", "g6", "a6", "b6", "c7")
        prefixes.forEach { prefix ->
            notes.forEach { note ->
                val wav = File(rawDir, "${prefix}_$note.wav")
                assertTrue("Missing audio sample: ${wav.path}", wav.exists())
            }
        }
        listOf("sfx_star_pop.wav", "sfx_wrong_boop.wav", "sfx_cheer_chime.wav", "sfx_concert_fanfare.wav").forEach { name ->
            assertTrue("Missing SFX sample: $name", File(rawDir, name).exists())
        }
        RahaInstrument.bars.forEach { bar ->
            InstrumentSound.entries.forEach { inst ->
                assertNotEquals("Sound resId must be non-zero for ${bar.pitch}${bar.octave} $inst", 0, bar.soundFor(inst))
            }
        }
    }

    @Test
    fun allBundledSongJsonFilesAreValid() {
        val index = readIndex()
        val seenIds = mutableSetOf<String>()

        index.songs.forEach { songId ->
            val file = File(songsDir, "$songId.json")
            assertTrue("Missing song file: $songId.json", file.exists())

            val song = json.decodeFromString<Song>(file.readText())
            assertEquals("Song id inside $songId.json must equal the file name", songId, song.id)
            assertTrue("Duplicate song id: ${song.id}", seenIds.add(song.id))
            assertTrue("Song title must not be blank in $songId", song.title.isNotBlank())
            assertTrue("English title missing for $songId", AppStrings.songTitle(song, AppLanguage.EN).isNotBlank())
            assertTrue(
                "Unknown difficulty '${song.difficulty}' in $songId (use easy / medium / hard)",
                song.difficulty.lowercase() in allowedDifficulties
            )
            assertTrue("defaultBpm out of range (40..200) in $songId", song.defaultBpm in 40..200)
            assertFalse("Song must have at least one step in $songId", song.steps.isEmpty())

            val stepIds = song.steps.map { it.id }
            assertEquals("Step ids must be 1,2,3,... in order in $songId", (1..song.steps.size).toList(), stepIds)

            song.steps.forEach { step ->
                assertTrue("Step ${step.id} in $songId needs a title", step.title.isNotBlank())
                assertFalse("Step ${step.id} in $songId has no notes", step.notes.isEmpty())
                step.notes.forEachIndexed { index, note ->
                    val where = "$songId step ${step.id} note ${index + 1}"
                    val pitch = Pitch.fromSymbol(note.pitch)
                    assertNotNull("Invalid pitch '${note.pitch}' in $where", pitch)
                    val validOctave = note.octave in 1..2 || (note.octave == 3 && pitch == Pitch.C)
                    assertTrue("Invalid octave ${note.octave} for ${note.pitch} in $where", validOctave)
                    assertNotNull("No physical bar found for ${note.pitch}${note.octave} in $where", RahaInstrument.findBar(pitch!!, note.octave))
                    assertTrue("Beats must be between 0 and 8 in $where", note.beats > 0.0 && note.beats <= 8.0)
                }
            }
        }
    }
}
