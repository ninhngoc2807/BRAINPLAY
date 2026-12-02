package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AccentTheme
import com.example.model.ThemeMode

@Immutable
data class BrainPlayExtendedColors(
    val isDark: Boolean,
    val glassSurface: Color,
    val glassSurfaceElevated: Color,
    val glassBorderHighlight: Color,
    val glassBorderSubtle: Color,
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val goldAccent: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val primaryGlow: Color,
    val cardCornerRadius: Dp = 24.dp
)

val LocalBrainPlayColors = staticCompositionLocalOf {
    BrainPlayExtendedColors(
        isDark = false,
        glassSurface = PorcelainWhite.copy(alpha = 0.86f),
        glassSurfaceElevated = PorcelainWhite.copy(alpha = 0.94f),
        glassBorderHighlight = PorcelainWhite,
        glassBorderSubtle = SlateBorder,
        backgroundTop = CreamMist,
        backgroundBottom = PorcelainWhite,
        goldAccent = SunGold,
        goldContainer = SunGoldSoft,
        onGoldContainer = SlateInk,
        primaryGlow = EmeraldSoft,
        cardCornerRadius = 24.dp
    )
}

val LocalReduceMotion = staticCompositionLocalOf { false }

@Composable
fun BrainPlayTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    accentTheme: AccentTheme = AccentTheme.EMERALD,
    reduceMotion: Boolean = false,
    fontScaleMultiplier: Float = 1.0f,
    cardCornerDp: Int = 24,
    glassAlpha: Float = 0.68f,
    content: @Composable () -> Unit
) {
    val isAmoled = themeMode == ThemeMode.AMOLED
    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val (primary, primaryDark, primaryContainer) = when (accentTheme) {
        AccentTheme.EMERALD -> Triple(EmeraldPrimary, EmeraldDeep, EmeraldSoft)
        AccentTheme.OCEAN -> Triple(OceanPrimary, OceanDeep, OceanSoft)
        AccentTheme.BERRY -> Triple(BerryPrimary, BerryDeep, BerrySoft)
        AccentTheme.AMBER -> Triple(AmberPrimary, AmberDeep, AmberSoft)
        AccentTheme.CYBER -> Triple(CyberPrimary, CyberDeep, CyberSoft)
        AccentTheme.PASTEL -> Triple(PastelPrimary, PastelDeep, PastelSoft)
    }

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = primaryDark.copy(alpha = 0.35f),
            onPrimaryContainer = primaryContainer,
            secondary = SunGold,
            onSecondary = SlateInk,
            secondaryContainer = SunGoldDeep.copy(alpha = 0.28f),
            onSecondaryContainer = SunGoldSoft,
            tertiary = InfoBlue,
            onTertiary = Color.White,
            background = if (isAmoled) AmoledBlack else NightCanvas,
            onBackground = NightInk,
            surface = if (isAmoled) Color(0xFF080C14) else NightSurface,
            onSurface = NightInk,
            surfaceVariant = NightSurfaceHigh,
            onSurfaceVariant = NightMuted,
            outline = NightBorder,
            error = CoralError,
            onError = Color.White,
            errorContainer = CoralError.copy(alpha = 0.25f),
            onErrorContainer = CoralErrorContainer
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = primaryContainer,
            onPrimaryContainer = primaryDark,
            secondary = SunGold,
            onSecondary = SlateInk,
            secondaryContainer = SunGoldSoft,
            onSecondaryContainer = SlateInk,
            tertiary = InfoBlue,
            onTertiary = Color.White,
            background = CreamMist,
            onBackground = SlateInk,
            surface = PorcelainWhite,
            onSurface = SlateInk,
            surfaceVariant = SoftMintTint,
            onSurfaceVariant = SlateMuted,
            outline = SlateBorder,
            error = CoralError,
            onError = Color.White,
            errorContainer = CoralErrorContainer,
            onErrorContainer = CoralError
        )
    }

    val clampedGlass = glassAlpha.coerceIn(0.35f, 0.96f)
    val corner = cardCornerDp.coerceIn(10, 32).dp
    val shapes = Shapes(
        extraSmall = RoundedCornerShape((cardCornerDp * 0.42f).toInt().coerceAtLeast(6).dp),
        small = RoundedCornerShape((cardCornerDp * 0.60f).toInt().coerceAtLeast(8).dp),
        medium = RoundedCornerShape((cardCornerDp * 0.85f).toInt().coerceAtLeast(10).dp),
        large = RoundedCornerShape(corner),
        extraLarge = RoundedCornerShape((cardCornerDp + 8).dp)
    )

    val extendedColors = if (isDark) {
        val baseSurface = if (isAmoled) Color(0xFF0A0F1A) else NightSurface
        BrainPlayExtendedColors(
            isDark = true,
            glassSurface = baseSurface.copy(alpha = (clampedGlass - 0.08f).coerceIn(0.30f, 0.94f)),
            glassSurfaceElevated = NightSurfaceHigh.copy(alpha = (clampedGlass + 0.06f).coerceIn(0.45f, 0.96f)),
            glassBorderHighlight = Color.White.copy(alpha = 0.32f),
            glassBorderSubtle = primary.copy(alpha = 0.28f),
            backgroundTop = if (isAmoled) AmoledBlack else NightCanvas,
            backgroundBottom = if (isAmoled) Color(0xFF050811) else NightSurface,
            goldAccent = SunGold,
            goldContainer = SunGoldDeep.copy(alpha = 0.25f),
            onGoldContainer = SunGoldSoft,
            primaryGlow = primary.copy(alpha = 0.34f),
            cardCornerRadius = corner
        )
    } else {
        BrainPlayExtendedColors(
            isDark = false,
            glassSurface = PorcelainWhite.copy(alpha = clampedGlass),
            glassSurfaceElevated = PorcelainWhite.copy(alpha = (clampedGlass + 0.14f).coerceIn(0.55f, 0.98f)),
            glassBorderHighlight = Color.White.copy(alpha = 0.98f),
            glassBorderSubtle = primary.copy(alpha = 0.24f),
            backgroundTop = CreamMist,
            backgroundBottom = PorcelainWhite,
            goldAccent = SunGold,
            goldContainer = SunGoldSoft,
            onGoldContainer = SlateInk,
            primaryGlow = primaryContainer.copy(alpha = 0.78f),
            cardCornerRadius = corner
        )
    }

    val currentDensity = LocalDensity.current
    val scaledDensity = Density(
        density = currentDensity.density,
        fontScale = currentDensity.fontScale * fontScaleMultiplier.coerceIn(0.85f, 1.30f)
    )

    CompositionLocalProvider(
        LocalBrainPlayColors provides extendedColors,
        LocalReduceMotion provides reduceMotion,
        LocalDensity provides scaledDensity
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BrainPlayTypography,
            shapes = shapes,
            content = content
        )
    }
}
