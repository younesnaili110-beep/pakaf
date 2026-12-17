package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

enum class AccentThemePreset(
    val id: String,
    val labelAr: String,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color
) {
    AURORA("aurora", "أورورا سماوي", SkyCyan, EmeraldGlow, AuroraViolet),
    EMERALD("emerald", "زمردي عميق", EmeraldBright, AuroraTeal, SkyCyan),
    AMBER("amber", "ذهبي تحفيزي", AuroraAmber, SkyCyan, EmeraldGlow),
    VIOLET("violet", "بنفسجي ليلي", AuroraViolet, SkyCyanBright, EmeraldBright);

    companion object {
        fun fromId(id: String): AccentThemePreset =
            entries.firstOrNull { it.id == id } ?: AURORA
    }
}

private val BacShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BacAssistantTheme(
    accentPreset: AccentThemePreset = AccentThemePreset.AURORA,
    content: @Composable () -> Unit
) {
    val colorScheme = darkColorScheme(
        primary = accentPreset.primary,
        onPrimary = OnAccentDark,
        primaryContainer = accentPreset.primary.copy(alpha = 0.20f),
        onPrimaryContainer = TextPrimary,
        secondary = accentPreset.secondary,
        onSecondary = OnAccentDark,
        secondaryContainer = accentPreset.secondary.copy(alpha = 0.20f),
        onSecondaryContainer = TextPrimary,
        tertiary = accentPreset.tertiary,
        onTertiary = OnAccentDark,
        tertiaryContainer = accentPreset.tertiary.copy(alpha = 0.20f),
        onTertiaryContainer = TextPrimary,
        background = AuroraVoid,
        onBackground = TextPrimary,
        surface = AuroraMidnight,
        onSurface = TextPrimary,
        surfaceVariant = AuroraSurface,
        onSurfaceVariant = TextSecondary,
        surfaceContainerLowest = AuroraVoid,
        surfaceContainerLow = AuroraMidnight,
        surfaceContainer = AuroraSurface,
        surfaceContainerHigh = AuroraSurfaceHigh,
        surfaceContainerHighest = AuroraSurfaceGlass,
        outline = AuroraOutline,
        outlineVariant = AuroraOutlineSubtle,
        error = AuroraRose,
        onError = OnAccentDark
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BacTypography,
            shapes = BacShapes,
            content = content
        )
    }
}
