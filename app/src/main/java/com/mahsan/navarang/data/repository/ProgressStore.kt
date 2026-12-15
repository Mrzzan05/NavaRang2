package com.mahsan.navarang.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mahsan.navarang.data.model.ColorProfile
import com.mahsan.navarang.data.model.InstrumentSound
import com.mahsan.navarang.data.model.WorldTheme
import com.mahsan.navarang.ui.util.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "navarang_prefs")

enum class NotationMode(val id: String, val labelFa: String) {
    COLORS("colors", "رنگی"),
    SOLFEGE("solfege", "نام نت"),
    STAFF("staff", "حامل");

    companion object {
        fun fromId(id: String?): NotationMode =
            entries.firstOrNull { it.id == id } ?: COLORS
    }
}

data class UserPreferences(
    val colorProfile: ColorProfile = ColorProfile.RAHA_2_OCTAVE,
    val worldTheme: WorldTheme = WorldTheme.SKY,
    val instrumentSound: InstrumentSound = InstrumentSound.GLOCKENSPIEL,
    val language: AppLanguage = AppLanguage.defaultForDevice(),
    val showNoteLetters: Boolean = false,
    val useSolfegeNames: Boolean = true,
    val notationMode: NotationMode = NotationMode.COLORS,
    val voiceEnabled: Boolean = true,
    val muted: Boolean = false,
    val completedSteps: Set<String> = emptySet(),
    val earBestStreak: Int = 0,
    val starRainBestScore: Int = 0,
    val hasSeenHomeTour: Boolean = false,
    val hasSeenPlayTour: Boolean = false
)

class ProgressStore(private val context: Context) {
    private object Keys {
        val COLOR_PROFILE = stringPreferencesKey("color_profile")
        val WORLD_THEME = stringPreferencesKey("world_theme")
        val INSTRUMENT_SOUND = stringPreferencesKey("instrument_sound")
        val LANGUAGE = stringPreferencesKey("app_language")
        val SHOW_LETTERS = booleanPreferencesKey("show_letters")
        val USE_SOLFEGE = booleanPreferencesKey("use_solfege")
        val NOTATION_MODE = stringPreferencesKey("notation_mode")
        val VOICE_ENABLED = booleanPreferencesKey("voice_enabled")
        val MUTED = booleanPreferencesKey("muted")
        val COMPLETED_STEPS = stringSetPreferencesKey("completed_steps")
        val EAR_BEST_STREAK = intPreferencesKey("ear_best_streak")
        val STAR_RAIN_BEST = intPreferencesKey("star_rain_best")
        val SEEN_HOME_TOUR = booleanPreferencesKey("seen_home_tour")
        val SEEN_PLAY_TOUR = booleanPreferencesKey("seen_play_tour")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            colorProfile = ColorProfile.fromId(prefs[Keys.COLOR_PROFILE]),
            worldTheme = WorldTheme.fromId(prefs[Keys.WORLD_THEME]),
            instrumentSound = InstrumentSound.fromId(prefs[Keys.INSTRUMENT_SOUND]),
            language = AppLanguage.fromId(prefs[Keys.LANGUAGE]),
            showNoteLetters = prefs[Keys.SHOW_LETTERS] ?: false,
            useSolfegeNames = prefs[Keys.USE_SOLFEGE] ?: true,
            notationMode = NotationMode.fromId(prefs[Keys.NOTATION_MODE]),
            voiceEnabled = prefs[Keys.VOICE_ENABLED] ?: true,
            muted = prefs[Keys.MUTED] ?: false,
            completedSteps = prefs[Keys.COMPLETED_STEPS] ?: emptySet(),
            earBestStreak = prefs[Keys.EAR_BEST_STREAK] ?: 0,
            starRainBestScore = prefs[Keys.STAR_RAIN_BEST] ?: 0,
            hasSeenHomeTour = prefs[Keys.SEEN_HOME_TOUR] ?: false,
            hasSeenPlayTour = prefs[Keys.SEEN_PLAY_TOUR] ?: false
        )
    }

    suspend fun setColorProfile(profile: ColorProfile) { context.dataStore.edit { it[Keys.COLOR_PROFILE] = profile.id } }
    suspend fun setWorldTheme(world: WorldTheme) { context.dataStore.edit { it[Keys.WORLD_THEME] = world.id } }
    suspend fun setInstrumentSound(inst: InstrumentSound) { context.dataStore.edit { it[Keys.INSTRUMENT_SOUND] = inst.id } }
    suspend fun setLanguage(language: AppLanguage) { context.dataStore.edit { it[Keys.LANGUAGE] = language.id } }
    suspend fun setShowNoteLetters(show: Boolean) { context.dataStore.edit { it[Keys.SHOW_LETTERS] = show } }
    suspend fun setUseSolfegeNames(useSolfege: Boolean) { context.dataStore.edit { it[Keys.USE_SOLFEGE] = useSolfege } }
    suspend fun setNotationMode(mode: NotationMode) { context.dataStore.edit { it[Keys.NOTATION_MODE] = mode.id } }
    suspend fun setVoiceEnabled(enabled: Boolean) { context.dataStore.edit { it[Keys.VOICE_ENABLED] = enabled } }
    suspend fun setMuted(muted: Boolean) { context.dataStore.edit { it[Keys.MUTED] = muted } }
    suspend fun markHomeTourSeen() { context.dataStore.edit { it[Keys.SEEN_HOME_TOUR] = true } }
    suspend fun markPlayTourSeen() { context.dataStore.edit { it[Keys.SEEN_PLAY_TOUR] = true } }
    suspend fun resetTours() {
        context.dataStore.edit {
            it[Keys.SEEN_HOME_TOUR] = false
            it[Keys.SEEN_PLAY_TOUR] = false
        }
    }

    suspend fun markStepCompleted(songId: String, stepId: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_STEPS] ?: emptySet()
            prefs[Keys.COMPLETED_STEPS] = current + "$songId:$stepId"
        }
    }

    suspend fun markConcertCompleted(songId: String, stepIds: List<Int>) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_STEPS] ?: emptySet()
            prefs[Keys.COMPLETED_STEPS] = current + stepIds.map { "$songId:$it" } + "concert:$songId"
        }
    }

    suspend fun updateEarBestStreak(streak: Int) {
        context.dataStore.edit { prefs ->
            val prev = prefs[Keys.EAR_BEST_STREAK] ?: 0
            if (streak > prev) prefs[Keys.EAR_BEST_STREAK] = streak
        }
    }

    suspend fun updateStarRainBestScore(score: Int) {
        context.dataStore.edit { prefs ->
            val prev = prefs[Keys.STAR_RAIN_BEST] ?: 0
            if (score > prev) prefs[Keys.STAR_RAIN_BEST] = score
        }
    }
}
