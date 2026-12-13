package com.mahsan.navarang.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mahsan.navarang.data.model.ColorProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "navarang_prefs")

data class UserPreferences(
    val colorProfile: ColorProfile = ColorProfile.RAHA_2_OCTAVE,
    val showNoteLetters: Boolean = false,
    val muted: Boolean = false,
    val completedSteps: Set<String> = emptySet() // "songId:stepId"
)

class ProgressStore(private val context: Context) {
    private object Keys {
        val COLOR_PROFILE = stringPreferencesKey("color_profile")
        val SHOW_LETTERS = booleanPreferencesKey("show_letters")
        val MUTED = booleanPreferencesKey("muted")
        val COMPLETED_STEPS = stringSetPreferencesKey("completed_steps")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            colorProfile = ColorProfile.fromId(prefs[Keys.COLOR_PROFILE]),
            showNoteLetters = prefs[Keys.SHOW_LETTERS] ?: false,
            muted = prefs[Keys.MUTED] ?: false,
            completedSteps = prefs[Keys.COMPLETED_STEPS] ?: emptySet()
        )
    }

    suspend fun setColorProfile(profile: ColorProfile) {
        context.dataStore.edit { it[Keys.COLOR_PROFILE] = profile.id }
    }

    suspend fun setShowNoteLetters(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_LETTERS] = show }
    }

    suspend fun setMuted(muted: Boolean) {
        context.dataStore.edit { it[Keys.MUTED] = muted }
    }

    suspend fun markStepCompleted(songId: String, stepId: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_STEPS] ?: emptySet()
            prefs[Keys.COMPLETED_STEPS] = current + "$songId:$stepId"
        }
    }
}
