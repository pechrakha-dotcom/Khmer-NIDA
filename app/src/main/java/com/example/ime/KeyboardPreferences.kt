package com.example.ime

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.khmerNidaDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "khmer_nida_settings"
)

enum class PhysicalBarMode {
    SLIM_STATUS_BAR,
    ALWAYS_FULL_KEYBOARD,
    AUTO_HIDE
}

enum class KeyboardThemeMode {
    SYSTEM,
    DARK,
    LIGHT
}

enum class AppLanguage {
    KHMER,
    ENGLISH
}

data class KeyboardSettings(
    val shortcutCtrlSpace: Boolean = true,
    val shortcutAltShift: Boolean = true,
    val shortcutShiftSpace: Boolean = false,
    val shortcutCapsLock: Boolean = false,
    val useZwspSpace: Boolean = false,
    val physicalBarMode: PhysicalBarMode = PhysicalBarMode.SLIM_STATUS_BAR,
    val showQwertyHints: Boolean = true,
    val hapticFeedback: Boolean = true,
    val startInKhmer: Boolean = true,
    val themeMode: KeyboardThemeMode = KeyboardThemeMode.SYSTEM,
    val appLanguage: AppLanguage = AppLanguage.KHMER
)

class KeyboardPreferencesRepository(private val context: Context) {

    private object Keys {
        val SHORTCUT_CTRL_SPACE = booleanPreferencesKey("shortcut_ctrl_space")
        val SHORTCUT_ALT_SHIFT = booleanPreferencesKey("shortcut_alt_shift")
        val SHORTCUT_SHIFT_SPACE = booleanPreferencesKey("shortcut_shift_space")
        val SHORTCUT_CAPS_LOCK = booleanPreferencesKey("shortcut_caps_lock")
        val USE_ZWSP_SPACE = booleanPreferencesKey("use_zwsp_space")
        val PHYSICAL_BAR_MODE = stringPreferencesKey("physical_bar_mode")
        val SHOW_QWERTY_HINTS = booleanPreferencesKey("show_qwerty_hints")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        val START_IN_KHMER = booleanPreferencesKey("start_in_khmer")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
    }

    val settingsFlow: Flow<KeyboardSettings> = context.khmerNidaDataStore.data.map { prefs ->
        KeyboardSettings(
            shortcutCtrlSpace = prefs[Keys.SHORTCUT_CTRL_SPACE] ?: true,
            shortcutAltShift = prefs[Keys.SHORTCUT_ALT_SHIFT] ?: true,
            shortcutShiftSpace = prefs[Keys.SHORTCUT_SHIFT_SPACE] ?: false,
            shortcutCapsLock = prefs[Keys.SHORTCUT_CAPS_LOCK] ?: false,
            useZwspSpace = prefs[Keys.USE_ZWSP_SPACE] ?: false,
            physicalBarMode = prefs[Keys.PHYSICAL_BAR_MODE]
                ?.let { runCatching { PhysicalBarMode.valueOf(it) }.getOrNull() }
                ?: PhysicalBarMode.SLIM_STATUS_BAR,
            showQwertyHints = prefs[Keys.SHOW_QWERTY_HINTS] ?: true,
            hapticFeedback = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
            startInKhmer = prefs[Keys.START_IN_KHMER] ?: true,
            themeMode = prefs[Keys.THEME_MODE]
                ?.let { runCatching { KeyboardThemeMode.valueOf(it) }.getOrNull() }
                ?: KeyboardThemeMode.SYSTEM,
            appLanguage = prefs[Keys.APP_LANGUAGE]
                ?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
                ?: AppLanguage.KHMER
        )
    }

    suspend fun setShortcutCtrlSpace(enabled: Boolean) {
        context.khmerNidaDataStore.edit { it[Keys.SHORTCUT_CTRL_SPACE] = enabled }
    }

    suspend fun setShortcutAltShift(enabled: Boolean) {
        context.khmerNidaDataStore.edit { it[Keys.SHORTCUT_ALT_SHIFT] = enabled }
    }

    suspend fun setShortcutShiftSpace(enabled: Boolean) {
        context.khmerNidaDataStore.edit { it[Keys.SHORTCUT_SHIFT_SPACE] = enabled }
    }

    suspend fun setShortcutCapsLock(enabled: Boolean) {
        context.khmerNidaDataStore.edit { it[Keys.SHORTCUT_CAPS_LOCK] = enabled }
    }

    suspend fun setUseZwspSpace(enabled: Boolean) {
        context.khmerNidaDataStore.edit { it[Keys.USE_ZWSP_SPACE] = enabled }
    }

    suspend fun setPhysicalBarMode(mode: PhysicalBarMode) {
        context.khmerNidaDataStore.edit { it[Keys.PHYSICAL_BAR_MODE] = mode.name }
    }

    suspend fun setShowQwertyHints(enabled: Boolean) {
        context.khmerNidaDataStore.edit { it[Keys.SHOW_QWERTY_HINTS] = enabled }
    }

    suspend fun setHapticFeedback(enabled: Boolean) {
        context.khmerNidaDataStore.edit { it[Keys.HAPTIC_FEEDBACK] = enabled }
    }

    suspend fun setStartInKhmer(enabled: Boolean) {
        context.khmerNidaDataStore.edit { it[Keys.START_IN_KHMER] = enabled }
    }

    suspend fun setThemeMode(mode: KeyboardThemeMode) {
        context.khmerNidaDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.khmerNidaDataStore.edit { it[Keys.APP_LANGUAGE] = language.name }
    }
}
