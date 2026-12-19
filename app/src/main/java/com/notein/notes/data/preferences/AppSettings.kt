package com.notein.notes.data.preferences

import kotlinx.serialization.Serializable

enum class ThemeMode { DARK, LIGHT, SYSTEM }

enum class BorderColorPreset(val defaultArgb: Long) {
    GOLD(0xFFF5C451L),
    BLUE(0xFF3B82F6L),
    PURPLE(0xFFA855F7L),
    CYAN(0xFF06B6D4L),
    GREEN(0xFF22C55EL),
    RED(0xFFEF4444L),
    PINK(0xFFEC4899L),
    ORANGE(0xFFF97316L),
    WHITE(0xFFF1F5F9L),
    CUSTOM(0xFFF5C451L)
}

enum class CardStyle { GLOW_GRADIENT, MINIMAL_OUTLINE, GLASS_DARK }
enum class SortOrder { UPDATED_DESC, CREATED_DESC, TITLE_ASC }
enum class DefaultNoteBehavior { OPEN_VIEW, OPEN_EDITOR }
enum class AppLanguage { AR, EN }

@Serializable
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val borderColorPreset: BorderColorPreset = BorderColorPreset.GOLD,
    val customBorderColorArgb: Long = 0xFFF5C451L,
    val glowIntensity: Float = 0.75f,
    val cardStyle: CardStyle = CardStyle.GLOW_GRADIENT,
    val cornerRadiusDp: Float = 18f,
    val fontSizeScale: Float = 1.0f,
    val autoSaveEnabled: Boolean = true,
    val defaultSortOrder: SortOrder = SortOrder.UPDATED_DESC,
    val showNotePreview: Boolean = true,
    val defaultNoteBehavior: DefaultNoteBehavior = DefaultNoteBehavior.OPEN_VIEW,
    val biometricEnabled: Boolean = false,
    val autoLockEnabled: Boolean = true,
    val appLockEnabled: Boolean = false,
    val trashAutoCleanupDays: Int = 30,
    val language: AppLanguage = AppLanguage.AR,
    val lastBackupTimestamp: Long = 0L,
    val lastBackupNoteCount: Int = 0,
    val lastBackupSizeBytes: Long = 0L
) {
    val activeAccentArgb: Long
        get() = if (borderColorPreset == BorderColorPreset.CUSTOM) {
            customBorderColorArgb
        } else {
            borderColorPreset.defaultArgb
        }
}
