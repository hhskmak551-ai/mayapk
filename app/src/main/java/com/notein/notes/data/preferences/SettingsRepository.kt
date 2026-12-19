package com.notein.notes.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "notein_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val BORDER_PRESET = stringPreferencesKey("border_preset")
        val CUSTOM_BORDER_ARGB = longPreferencesKey("custom_border_argb")
        val GLOW_INTENSITY = floatPreferencesKey("glow_intensity")
        val CARD_STYLE = stringPreferencesKey("card_style")
        val CORNER_RADIUS = floatPreferencesKey("corner_radius")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val AUTO_SAVE = booleanPreferencesKey("auto_save")
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val SHOW_PREVIEW = booleanPreferencesKey("show_preview")
        val DEFAULT_BEHAVIOR = stringPreferencesKey("default_behavior")
        val BIOMETRIC = booleanPreferencesKey("biometric")
        val AUTO_LOCK = booleanPreferencesKey("auto_lock")
        val APP_LOCK = booleanPreferencesKey("app_lock")
        val TRASH_DAYS = intPreferencesKey("trash_days")
        val LANGUAGE = stringPreferencesKey("language")
        val LAST_BACKUP_TS = longPreferencesKey("last_backup_ts")
        val LAST_BACKUP_COUNT = intPreferencesKey("last_backup_count")
        val LAST_BACKUP_SIZE = longPreferencesKey("last_backup_size")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.DARK,
            borderColorPreset = prefs[Keys.BORDER_PRESET]?.let { runCatching { BorderColorPreset.valueOf(it) }.getOrNull() } ?: BorderColorPreset.GOLD,
            customBorderColorArgb = prefs[Keys.CUSTOM_BORDER_ARGB] ?: 0xFFF5C451L,
            glowIntensity = prefs[Keys.GLOW_INTENSITY] ?: 0.75f,
            cardStyle = prefs[Keys.CARD_STYLE]?.let { runCatching { CardStyle.valueOf(it) }.getOrNull() } ?: CardStyle.GLOW_GRADIENT,
            cornerRadiusDp = prefs[Keys.CORNER_RADIUS] ?: 18f,
            fontSizeScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            autoSaveEnabled = prefs[Keys.AUTO_SAVE] ?: true,
            defaultSortOrder = prefs[Keys.SORT_ORDER]?.let { runCatching { SortOrder.valueOf(it) }.getOrNull() } ?: SortOrder.UPDATED_DESC,
            showNotePreview = prefs[Keys.SHOW_PREVIEW] ?: true,
            defaultNoteBehavior = prefs[Keys.DEFAULT_BEHAVIOR]?.let { runCatching { DefaultNoteBehavior.valueOf(it) }.getOrNull() } ?: DefaultNoteBehavior.OPEN_VIEW,
            biometricEnabled = prefs[Keys.BIOMETRIC] ?: false,
            autoLockEnabled = prefs[Keys.AUTO_LOCK] ?: true,
            appLockEnabled = prefs[Keys.APP_LOCK] ?: false,
            trashAutoCleanupDays = prefs[Keys.TRASH_DAYS] ?: 30,
            language = prefs[Keys.LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() } ?: AppLanguage.AR,
            lastBackupTimestamp = prefs[Keys.LAST_BACKUP_TS] ?: 0L,
            lastBackupNoteCount = prefs[Keys.LAST_BACKUP_COUNT] ?: 0,
            lastBackupSizeBytes = prefs[Keys.LAST_BACKUP_SIZE] ?: 0L
        )
    }

    val hasPinFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        !prefs[Keys.PIN_HASH].isNullOrBlank()
    }

    suspend fun getPinRecord(): Pair<String, String>? {
        val prefs = context.dataStore.data.first()
        val hash = prefs[Keys.PIN_HASH] ?: return null
        val salt = prefs[Keys.PIN_SALT] ?: return null
        return hash to salt
    }

    suspend fun savePinRecord(hash: String, salt: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PIN_HASH] = hash
            prefs[Keys.PIN_SALT] = salt
        }
    }

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val current = settingsFlow.first()
        val next = transform(current)
        saveFullSettings(next)
    }

    suspend fun saveFullSettings(s: AppSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = s.themeMode.name
            prefs[Keys.BORDER_PRESET] = s.borderColorPreset.name
            prefs[Keys.CUSTOM_BORDER_ARGB] = s.customBorderColorArgb
            prefs[Keys.GLOW_INTENSITY] = s.glowIntensity
            prefs[Keys.CARD_STYLE] = s.cardStyle.name
            prefs[Keys.CORNER_RADIUS] = s.cornerRadiusDp
            prefs[Keys.FONT_SCALE] = s.fontSizeScale
            prefs[Keys.AUTO_SAVE] = s.autoSaveEnabled
            prefs[Keys.SORT_ORDER] = s.defaultSortOrder.name
            prefs[Keys.SHOW_PREVIEW] = s.showNotePreview
            prefs[Keys.DEFAULT_BEHAVIOR] = s.defaultNoteBehavior.name
            prefs[Keys.BIOMETRIC] = s.biometricEnabled
            prefs[Keys.AUTO_LOCK] = s.autoLockEnabled
            prefs[Keys.APP_LOCK] = s.appLockEnabled
            prefs[Keys.TRASH_DAYS] = s.trashAutoCleanupDays
            prefs[Keys.LANGUAGE] = s.language.name
            prefs[Keys.LAST_BACKUP_TS] = s.lastBackupTimestamp
            prefs[Keys.LAST_BACKUP_COUNT] = s.lastBackupNoteCount
            prefs[Keys.LAST_BACKUP_SIZE] = s.lastBackupSizeBytes
        }
    }
}
