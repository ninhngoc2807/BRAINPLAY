package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AccentTheme
import com.example.model.AiPersonality
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

private val Context.dataStore by preferencesDataStore(name = "brainplay_prefs")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_THEME = stringPreferencesKey("accent_theme")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SELECTED_GRADE = intPreferencesKey("selected_grade")
        val ADMIN_PIN_HASH = stringPreferencesKey("admin_pin_hash")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_TIME = stringPreferencesKey("reminder_time")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val CARD_CORNER_DP = intPreferencesKey("card_corner_dp")
        val GLASS_ALPHA = floatPreferencesKey("glass_alpha")
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
        val AI_PERSONALITY = stringPreferencesKey("ai_personality")
        val CURRICULUM_ONLY = booleanPreferencesKey("curriculum_only")
        val TTS_SPEED = floatPreferencesKey("tts_speed")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: AppLanguage.VI.code),
            themeMode = ThemeMode.fromCode(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.code),
            accentTheme = AccentTheme.fromCode(prefs[Keys.ACCENT_THEME] ?: AccentTheme.EMERALD.code),
            reduceMotion = prefs[Keys.REDUCE_MOTION] ?: false,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            selectedGrade = prefs[Keys.SELECTED_GRADE] ?: 8,
            adminPinHash = prefs[Keys.ADMIN_PIN_HASH] ?: sha256("2026"),
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            reminderTime = prefs[Keys.REMINDER_TIME] ?: "19:30",
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.30f),
            cardCornerDp = (prefs[Keys.CARD_CORNER_DP] ?: 24).coerceIn(10, 32),
            glassAlpha = (prefs[Keys.GLASS_ALPHA] ?: 0.68f).coerceIn(0.35f, 0.96f),
            dailyGoalMinutes = (prefs[Keys.DAILY_GOAL_MINUTES] ?: 30).coerceIn(15, 120),
            aiPersonality = AiPersonality.fromCode(prefs[Keys.AI_PERSONALITY] ?: AiPersonality.ENCOURAGING.code),
            curriculumOnlyMode = prefs[Keys.CURRICULUM_ONLY] ?: true,
            ttsSpeed = (prefs[Keys.TTS_SPEED] ?: 1.0f).coerceIn(0.75f, 1.5f)
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.code }
    }

    suspend fun setAccentTheme(accent: AccentTheme) {
        context.dataStore.edit { it[Keys.ACCENT_THEME] = accent.code }
    }

    suspend fun setReduceMotion(reduce: Boolean) {
        context.dataStore.edit { it[Keys.REDUCE_MOTION] = reduce }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setSelectedGrade(grade: Int) {
        context.dataStore.edit { it[Keys.SELECTED_GRADE] = grade.coerceIn(1, 12) }
    }

    suspend fun updateAdminPin(newPin: String) {
        context.dataStore.edit { it[Keys.ADMIN_PIN_HASH] = sha256(newPin.trim()) }
    }

    suspend fun setReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REMINDER_ENABLED] = enabled }
    }

    suspend fun setReminderTime(time: String) {
        context.dataStore.edit { it[Keys.REMINDER_TIME] = time }
    }

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.30f) }
    }

    suspend fun setCardCornerDp(dp: Int) {
        context.dataStore.edit { it[Keys.CARD_CORNER_DP] = dp.coerceIn(10, 32) }
    }

    suspend fun setGlassAlpha(alpha: Float) {
        context.dataStore.edit { it[Keys.GLASS_ALPHA] = alpha.coerceIn(0.35f, 0.96f) }
    }

    suspend fun setDailyGoalMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL_MINUTES] = minutes.coerceIn(15, 120) }
    }

    suspend fun setAiPersonality(personality: AiPersonality) {
        context.dataStore.edit { it[Keys.AI_PERSONALITY] = personality.code }
    }

    suspend fun setCurriculumOnlyMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CURRICULUM_ONLY] = enabled }
    }

    suspend fun setTtsSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.TTS_SPEED] = speed.coerceIn(0.75f, 1.5f) }
    }

    companion object {
        fun sha256(input: String): String {
            val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }
}
