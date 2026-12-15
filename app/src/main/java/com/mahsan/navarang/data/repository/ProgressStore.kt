package com.mahsan.navarang.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mahsan.navarang.data.model.ColorProfile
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
    val showNoteLetters: Boolean = false,
    val useSolfegeNames: Boolean = true,
    val notationMode: NotationMode = NotationMode.COLORS,
    val muted: Boolean = false,
    val completedSteps: Set<String> = emptySet(),
    val earBestStreak: Int = 0
)

class ProgressStore(private val context: Context) {
    private object Keys {
        val COLOR_PROFILE = stringPreferencesKey("color_profile")
        val SHOW_LETTERS = booleanPreferencesKey("show_letters")
        val USE_SOLFEGE = booleanPreferencesKey("use_solfege")
        val NOTATION_MODE = stringPreferencesKey("notation_mode")
        val MUTED = booleanPreferencesKey("muted")
        val COMPLETED_STEPS = stringSetPreferencesKey("completed_steps")
        val EAR_BEST_STREAK = intPreferencesKey("ear_best_streak")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            colorProfile = ColorProfile.fromId(prefs[Keys.COLOR_PROFILE]),
            showNoteLetters = prefs[Keys.SHOW_LETTERS] ?: false,
            useSolfegeNames = prefs[Keys.USE_SOLFEGE] ?: true,
            notationMode = NotationMode.fromId(prefs[Keys.NOTATION_MODE]),
            muted = prefs[Keys.MUTED] ?: false,
            completedSteps = prefs[Keys.COMPLETED_STEPS] ?: emptySet(),
            earBestStreak = prefs[Keys.EAR_BEST_STREAK] ?: 0
        )
    }

    suspend fun setColorProfile(profile: ColorProfile) { context.dataStore.edit { it[Keys.COLOR_PROFILE] = profile.id } }
    suspend fun setShowNoteLetters(show: Boolean) { context.dataStore.edit { it[Keys.SHOW_LETTERS] = show } }
    suspend fun setUseSolfegeNames(useSolfege: Boolean) { context.dataStore.edit { it[Keys.USE_SOLFEGE] = useSolfege } }
    suspend fun setNotationMode(mode: NotationMode) { context.dataStore.edit { it[Keys.NOTATION_MODE] = mode.id } }
    suspend fun setMuted(muted: Boolean) { context.dataStore.edit { it[Keys.MUTED] = muted } }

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
}
