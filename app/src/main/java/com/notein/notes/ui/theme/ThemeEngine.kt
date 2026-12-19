package com.notein.notes.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.notein.notes.data.preferences.AppLanguage
import com.notein.notes.data.preferences.AppSettings
import com.notein.notes.data.preferences.CardStyle
import com.notein.notes.data.preferences.ThemeMode

@Immutable
data class NoteinThemeTokens(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val cardBackground: Color,
    val cardBackgroundAlt: Color,
    val navBarBackground: Color,
    val accent: Color,
    val accentBright: Color,
    val accentDim: Color,
    val glowColor: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val danger: Color,
    val success: Color,
    val glowIntensity: Float,
    val cornerRadius: Dp,
    val cardStyle: CardStyle,
    val fontScale: Float
)

val LocalNoteinTheme = staticCompositionLocalOf<NoteinThemeTokens> {
    error("NoteinThemeTokens not provided")
}

@Composable
fun NoteinTheme(
    settings: AppSettings,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (settings.themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemDark
    }

    val rawAccent = Color(settings.activeAccentArgb.toInt())
    val accent by animateColorAsState(targetValue = rawAccent, animationSpec = tween(320), label = "accent")
    val accentBright by animateColorAsState(
        targetValue = lerp(rawAccent, Color.White, 0.32f),
        animationSpec = tween(320),
        label = "accentBright"
    )
    val accentDim by animateColorAsState(
        targetValue = lerp(rawAccent, Color.Black, 0.35f),
        animationSpec = tween(320),
        label = "accentDim"
    )

    val background by animateColorAsState(
        targetValue = if (isDark) Color(0xFF05070B) else Color(0xFFF3F5F9),
        animationSpec = tween(320),
        label = "bg"
    )
    val surface by animateColorAsState(
        targetValue = if (isDark) Color(0xFF0A0F1A) else Color(0xFFFFFFFF),
        animationSpec = tween(320),
        label = "surface"
    )
    val cardBg by animateColorAsState(
        targetValue = if (isDark) Color(0xFF0D1422) else Color(0xFFFFFFFF),
        animationSpec = tween(320),
        label = "cardBg"
    )
    val cardBgAlt by animateColorAsState(
        targetValue = if (isDark) Color(0xFF121B2E) else Color(0xFFF8FAFC),
        animationSpec = tween(320),
        label = "cardBgAlt"
    )
    val navBg by animateColorAsState(
        targetValue = if (isDark) Color(0xE6090D16) else Color(0xF2FFFFFF),
        animationSpec = tween(320),
        label = "navBg"
    )
    val textPrimary by animateColorAsState(
        targetValue = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A),
        animationSpec = tween(320),
        label = "textPrimary"
    )
    val textSecondary by animateColorAsState(
        targetValue = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569),
        animationSpec = tween(320),
        label = "textSecondary"
    )

    val tokens = NoteinThemeTokens(
        isDark = isDark,
        background = background,
        surface = surface,
        cardBackground = cardBg,
        cardBackgroundAlt = cardBgAlt,
        navBarBackground = navBg,
        accent = accent,
        accentBright = accentBright,
        accentDim = accentDim,
        glowColor = accent.copy(alpha = (0.55f * settings.glowIntensity).coerceIn(0f, 0.85f)),
        textPrimary = textPrimary,
        textSecondary = textSecondary,
        danger = Color(0xFFEF4444),
        success = Color(0xFF22C55E),
        glowIntensity = settings.glowIntensity,
        cornerRadius = settings.cornerRadiusDp.dp,
        cardStyle = settings.cardStyle,
        fontScale = settings.fontSizeScale
    )

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color(0xFF05070B),
            secondary = accentBright,
            background = background,
            onBackground = textPrimary,
            surface = surface,
            onSurface = textPrimary,
            surfaceVariant = cardBg,
            onSurfaceVariant = textSecondary,
            outline = accent.copy(alpha = 0.6f),
            error = tokens.danger
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            secondary = accentDim,
            background = background,
            onBackground = textPrimary,
            surface = surface,
            onSurface = textPrimary,
            surfaceVariant = cardBgAlt,
            onSurfaceVariant = textSecondary,
            outline = accent.copy(alpha = 0.6f),
            error = tokens.danger
        )
    }

    val scale = settings.fontSizeScale
    val typography = Typography(
        headlineMedium = TextStyle(fontSize = (24 * scale).sp, fontWeight = FontWeight.Bold),
        titleLarge = TextStyle(fontSize = (20 * scale).sp, fontWeight = FontWeight.Bold),
        titleMedium = TextStyle(fontSize = (16 * scale).sp, fontWeight = FontWeight.SemiBold),
        bodyLarge = TextStyle(fontSize = (16 * scale).sp, lineHeight = (26 * scale).sp),
        bodyMedium = TextStyle(fontSize = (14 * scale).sp, lineHeight = (21 * scale).sp),
        labelMedium = TextStyle(fontSize = (12 * scale).sp, fontWeight = FontWeight.Medium)
    )

    val layoutDirection = if (settings.language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
    val strings = if (settings.language == AppLanguage.AR) ArabicStrings else EnglishStrings

    CompositionLocalProvider(
        LocalNoteinTheme provides tokens,
        LocalLayoutDirection provides layoutDirection,
        LocalStrings provides strings
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
