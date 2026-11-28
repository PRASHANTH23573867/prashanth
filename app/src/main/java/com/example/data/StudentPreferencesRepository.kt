package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studentPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "vidya_tutor_prefs"
)

data class StudentPreferences(
    val language: TutorLanguage = TutorLanguage.ENGLISH,
    val learningLevel: LearningLevel = LearningLevel.UNSPECIFIED,
    val isVoiceEnabled: Boolean = false,
    val isGuidedMode: Boolean = true
)

class StudentPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("tutor_language")
        val LEVEL = stringPreferencesKey("learning_level")
        val VOICE_ENABLED = booleanPreferencesKey("voice_enabled")
        val GUIDED_MODE = booleanPreferencesKey("guided_mode")
    }

    val preferencesFlow: Flow<StudentPreferences> = context.studentPrefsDataStore.data.map { prefs ->
        StudentPreferences(
            language = TutorLanguage.fromCode(prefs[Keys.LANGUAGE]),
            learningLevel = LearningLevel.fromId(prefs[Keys.LEVEL]),
            isVoiceEnabled = prefs[Keys.VOICE_ENABLED] ?: false,
            isGuidedMode = prefs[Keys.GUIDED_MODE] ?: true
        )
    }

    suspend fun setLanguage(language: TutorLanguage) {
        context.studentPrefsDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun setLearningLevel(level: LearningLevel) {
        context.studentPrefsDataStore.edit { prefs ->
            prefs[Keys.LEVEL] = level.id
        }
    }

    suspend fun setVoiceEnabled(enabled: Boolean) {
        context.studentPrefsDataStore.edit { prefs ->
            prefs[Keys.VOICE_ENABLED] = enabled
        }
    }

    suspend fun setGuidedMode(enabled: Boolean) {
        context.studentPrefsDataStore.edit { prefs ->
            prefs[Keys.GUIDED_MODE] = enabled
        }
    }
}
