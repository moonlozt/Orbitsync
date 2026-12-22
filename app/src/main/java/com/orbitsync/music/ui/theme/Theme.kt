package com.orbitsync.music.ui.theme

import android.graphics.Typeface
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.io.File

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class AccentPreset(val label: String, val swatchDark: Color, val swatchLight: Color) {
    MONOCHROME("Monochrome", Color(0xFFFFFFFF), Color(0xFF141414)),
    LUNAR("Lunar", Color(0xFF7CB4FF), Color(0xFF1F57A8)),
    SOLAR("Solar", Color(0xFFFFB95C), Color(0xFFA65B00)),
    NEBULA("Nebula", Color(0xFFBA9BFF), Color(0xFF6339C4)),
    VERDANT("Verdant", Color(0xFF6CE0A3), Color(0xFF157A4B)),
}

enum class PlayerBackdropStyle(val label: String, val description: String) {
    MINIMAL("Minimal", "Clean flat canvas"),
    AMBIENT("Ambient", "Soft radial glow"),
    CINEMA("Cinema", "Deep spotlight contrast"),
}

enum class ArtworkCornerStyle(val label: String, val heroRadius: Dp, val miniRadius: Dp) {
    SHARP("Sharp", 10.dp, 8.dp),
    ROUNDED("Rounded", 20.dp, 16.dp),
    SOFT("Soft", 28.dp, 22.dp),
}

enum class DisplayDensityPreset(val label: String, val scale: Float, val percentLabel: String) {
    COMPACT("Compact", 0.92f, "92%"),
    NATIVE("Native", 1.00f, "100%"),
    COZY("Cozy", 1.08f, "108%"),
}

enum class StartDestination(val label: String) {
    HOME("Home"),
    SEARCH("Search"),
    LIBRARY("Library"),
}

enum class PlayerButtonStyle(val label: String, val subtitle: String) {
    EXPRESSIVE("Studio", "Bold borderless transport controls"),
    CLASSIC("Classic", "Circular Play, Prev, and Next"),
    MINIMAL("Minimal", "Borderless icons & subtle center Play"),
    SQUIRCLE("Squircle", "Symmetric rounded-square studio keys"),
}

enum class SeekBarStyle(val label: String, val subtitle: String) {
    EXPRESSIVE("Expressive", "Segmented capsule with vertical handle"),
    SLIM("Slim", "Clean thin track with circular thumb"),
    PILL("Thick", "Smooth rounded capsule progress bar"),
    WAVE("Wave", "Audio waveform progress scrubber"),
}

enum class PlayerControlsLayout(val label: String, val subtitle: String) {
    CONNECTED_BAR("Swipe-up sheet", "Swipe up from bottom to open Up next & Lyrics"),
    SPOTIFY_SHEET("Floating dock", "Quick bottom pills plus swipe-up sheet"),
    FLOATING_PILLS("Minimal handle", "Subtle grabber bar; swipe up for Up next & Lyrics"),
}

enum class AppFontStyle(val label: String, val fontFamily: FontFamily) {
    SYSTEM("System", FontFamily.Default),
    CLEAN("Condensed", FontFamily.SansSerif),
    SERIF("Editorial", FontFamily.Serif),
    MONO("Mono", FontFamily.Monospace),
    CUSTOM("Custom", FontFamily.Default),
}

private fun resolveAppFontFamily(fontStyle: AppFontStyle, customFontPath: String): FontFamily {
    if (fontStyle == AppFontStyle.CUSTOM && customFontPath.isNotBlank()) {
        val file = File(customFontPath)
        if (file.exists() && file.length() > 128L) {
            val loaded = runCatching { FontFamily(Typeface.createFromFile(file)) }.getOrNull()
            if (loaded != null) return loaded
        }
    }
    return when (fontStyle) {
        AppFontStyle.SYSTEM -> FontFamily.Default
        AppFontStyle.CLEAN -> runCatching {
            FontFamily(Typeface.create("sans-serif-condensed", Typeface.NORMAL))
        }.getOrElse { FontFamily.SansSerif }
        AppFontStyle.SERIF -> FontFamily(Typeface.SERIF)
        AppFontStyle.MONO -> FontFamily(Typeface.MONOSPACE)
        AppFontStyle.CUSTOM -> FontFamily.Default
    }
}

private fun orbitsyncTypography(family: FontFamily): Typography {
    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = family),
        displayMedium = base.displayMedium.copy(fontFamily = family),
        displaySmall = base.displaySmall.copy(fontFamily = family),
        headlineLarge = base.headlineLarge.copy(fontFamily = family),
        headlineMedium = base.headlineMedium.copy(fontFamily = family),
        headlineSmall = base.headlineSmall.copy(fontFamily = family),
        titleLarge = base.titleLarge.copy(fontFamily = family),
        titleMedium = base.titleMedium.copy(fontFamily = family),
        titleSmall = base.titleSmall.copy(fontFamily = family),
        bodyLarge = base.bodyLarge.copy(fontFamily = family),
        bodyMedium = base.bodyMedium.copy(fontFamily = family),
        bodySmall = base.bodySmall.copy(fontFamily = family),
        labelLarge = base.labelLarge.copy(fontFamily = family),
        labelMedium = base.labelMedium.copy(fontFamily = family),
        labelSmall = base.labelSmall.copy(fontFamily = family),
    )
}

/**
 * Orbitsync Material 3 Light tonal surface ramp with curated palette overrides.
 */
private fun orbitsyncLightColors(accent: AccentPreset): ColorScheme {
    val base = lightColorScheme(
        primary = Color(0xFF000000),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF3B3B3B),
        onPrimaryContainer = Color(0xFFFFFFFF),
        secondary = Color(0xFF5E5E5E),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFD4D4D4),
        onSecondaryContainer = Color(0xFF1B1B1B),
        background = Color(0xFFF9F9F9),
        onBackground = Color(0xFF1B1B1B),
        surface = Color(0xFFF9F9F9),
        onSurface = Color(0xFF1B1B1B),
        surfaceVariant = Color(0xFFE2E2E2),
        onSurfaceVariant = Color(0xFF474747),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF3F3F3),
        surfaceContainer = Color(0xFFEEEEEE),
        surfaceContainerHigh = Color(0xFFE8E8E8),
        surfaceContainerHighest = Color(0xFFE2E2E2),
        outline = Color(0xFF777777),
        outlineVariant = Color(0xFFC6C6C6),
    )
    return when (accent) {
        AccentPreset.MONOCHROME -> base
        AccentPreset.LUNAR -> base.copy(
            primary = Color(0xFF1F57A8),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFD1E4FF),
            onPrimaryContainer = Color(0xFF0A244D),
            secondary = Color(0xFF456085),
            secondaryContainer = Color(0xFFD8E5F8),
            onSecondaryContainer = Color(0xFF122640),
            background = Color(0xFFF6F9FE),
            surface = Color(0xFFF6F9FE),
            onSurface = Color(0xFF121B28),
            onSurfaceVariant = Color(0xFF435368),
            surfaceVariant = Color(0xFFDCE5F2),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFEDF3FC),
            surfaceContainer = Color(0xFFE5EEF9),
            surfaceContainerHigh = Color(0xFFDCE7F6),
            surfaceContainerHighest = Color(0xFFD2DFF2),
            outline = Color(0xFF6E8099),
            outlineVariant = Color(0xFFB9C9DF),
        )
        AccentPreset.SOLAR -> base.copy(
            primary = Color(0xFFA65B00),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFFFDFB8),
            onPrimaryContainer = Color(0xFF3A1E00),
            secondary = Color(0xFF805D39),
            secondaryContainer = Color(0xFFF6E3CE),
            onSecondaryContainer = Color(0xFF33200D),
            background = Color(0xFFFDF9F4),
            surface = Color(0xFFFDF9F4),
            onSurface = Color(0xFF231910),
            onSurfaceVariant = Color(0xFF634F3C),
            surfaceVariant = Color(0xFFF1E5D8),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF9F1E7),
            surfaceContainer = Color(0xFFF4E9DC),
            surfaceContainerHigh = Color(0xFFEEE0D0),
            surfaceContainerHighest = Color(0xFFE8D7C4),
            outline = Color(0xFF8C7560),
            outlineVariant = Color(0xFFD9C5B0),
        )
        AccentPreset.NEBULA -> base.copy(
            primary = Color(0xFF6339C4),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFE5DBFF),
            onPrimaryContainer = Color(0xFF210B57),
            secondary = Color(0xFF63528A),
            secondaryContainer = Color(0xFFE7DFFA),
            onSecondaryContainer = Color(0xFF22163D),
            background = Color(0xFFF9F7FE),
            surface = Color(0xFFF9F7FE),
            onSurface = Color(0xFF1A1428),
            onSurfaceVariant = Color(0xFF53486B),
            surfaceVariant = Color(0xFFE5DEF4),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF3EEFC),
            surfaceContainer = Color(0xFFECE5F9),
            surfaceContainerHigh = Color(0xFFE4DBF5),
            surfaceContainerHighest = Color(0xFFDDD2F1),
            outline = Color(0xFF7B6E99),
            outlineVariant = Color(0xFFC8BCE0),
        )
        AccentPreset.VERDANT -> base.copy(
            primary = Color(0xFF157A4B),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFC6F4DB),
            onPrimaryContainer = Color(0xFF042E1B),
            secondary = Color(0xFF3F6B56),
            secondaryContainer = Color(0xFFD4EEE0),
            onSecondaryContainer = Color(0xFF0E2B1E),
            background = Color(0xFFF5FBF7),
            surface = Color(0xFFF5FBF7),
            onSurface = Color(0xFF112119),
            onSurfaceVariant = Color(0xFF425C4F),
            surfaceVariant = Color(0xFFD8EBE0),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFEBF6F0),
            surfaceContainer = Color(0xFFE2F1E9),
            surfaceContainerHigh = Color(0xFFD8EBE1),
            surfaceContainerHighest = Color(0xFFCEE5D9),
            outline = Color(0xFF6B8778),
            outlineVariant = Color(0xFFB5D1C2),
        )
    }
}

/**
 * Orbitsync Material 3 OLED Dark (#090909) tonal surface ramp with curated palette overrides.
 */
private fun orbitsyncDarkColors(pureOled: Boolean, accent: AccentPreset): ColorScheme {
    val ground = if (pureOled) Color(0xFF090909) else Color(0xFF131313)
    val base = darkColorScheme(
        primary = Color(0xFFFFFFFF),
        onPrimary = Color(0xFF1B1B1B),
        primaryContainer = Color(0xFFD4D4D4),
        onPrimaryContainer = Color(0xFF000000),
        secondary = Color(0xFFC6C6C6),
        onSecondary = Color(0xFF1B1B1B),
        secondaryContainer = Color(0xFF474747),
        onSecondaryContainer = Color(0xFFF1F1F1),
        background = ground,
        onBackground = Color(0xFFE2E2E2),
        surface = ground,
        onSurface = Color(0xFFE2E2E2),
        surfaceVariant = Color(0xFF353535),
        onSurfaceVariant = Color(0xFFC6C6C6),
        surfaceContainerLowest = Color(0xFF0E0E0E),
        surfaceContainerLow = Color(0xFF1B1B1B),
        surfaceContainer = Color(0xFF1F1F1F),
        surfaceContainerHigh = Color(0xFF2A2A2A),
        surfaceContainerHighest = Color(0xFF353535),
        outline = Color(0xFF919191),
        outlineVariant = Color(0xFF474747),
    )
    return when (accent) {
        AccentPreset.MONOCHROME -> base
        AccentPreset.LUNAR -> base.copy(
            primary = Color(0xFF7CB4FF),
            onPrimary = Color(0xFF071E3D),
            primaryContainer = Color(0xFF1D3B66),
            onPrimaryContainer = Color(0xFFDCEBFF),
            secondary = Color(0xFFA2C2EE),
            onSecondary = Color(0xFF0E223D),
            secondaryContainer = Color(0xFF203047),
            onSecondaryContainer = Color(0xFFE0ECFF),
            onBackground = Color(0xFFE6EEFA),
            onSurface = Color(0xFFE6EEFA),
            surfaceVariant = Color(0xFF243145),
            onSurfaceVariant = Color(0xFFAEBED4),
            surfaceContainerLowest = Color(0xFF0B0F16),
            surfaceContainerLow = Color(0xFF101621),
            surfaceContainer = Color(0xFF151E2C),
            surfaceContainerHigh = Color(0xFF1E293B),
            surfaceContainerHighest = Color(0xFF28374E),
            outline = Color(0xFF7B90AD),
            outlineVariant = Color(0xFF324561),
        )
        AccentPreset.SOLAR -> base.copy(
            primary = Color(0xFFFFB95C),
            onPrimary = Color(0xFF381E00),
            primaryContainer = Color(0xFF5C3A12),
            onPrimaryContainer = Color(0xFFFFE5C2),
            secondary = Color(0xFFE6C197),
            onSecondary = Color(0xFF36210B),
            secondaryContainer = Color(0xFF3E2E1D),
            onSecondaryContainer = Color(0xFFFFE8CE),
            onBackground = Color(0xFFF5ECE0),
            onSurface = Color(0xFFF5ECE0),
            surfaceVariant = Color(0xFF382C20),
            onSurfaceVariant = Color(0xFFCBB9A6),
            surfaceContainerLowest = Color(0xFF120E0A),
            surfaceContainerLow = Color(0xFF1A140E),
            surfaceContainer = Color(0xFF221A12),
            surfaceContainerHigh = Color(0xFF2E2419),
            surfaceContainerHighest = Color(0xFF3C2F21),
            outline = Color(0xFF9E8973),
            outlineVariant = Color(0xFF4F3E2D),
        )
        AccentPreset.NEBULA -> base.copy(
            primary = Color(0xFFBA9BFF),
            onPrimary = Color(0xFF240B59),
            primaryContainer = Color(0xFF42297A),
            onPrimaryContainer = Color(0xFFEDE4FF),
            secondary = Color(0xFFC8B4F2),
            onSecondary = Color(0xFF251547),
            secondaryContainer = Color(0xFF33274D),
            onSecondaryContainer = Color(0xFFEEE6FF),
            onBackground = Color(0xFFECE6F7),
            onSurface = Color(0xFFECE6F7),
            surfaceVariant = Color(0xFF2E2642),
            onSurfaceVariant = Color(0xFFBDB2D6),
            surfaceContainerLowest = Color(0xFF0E0B15),
            surfaceContainerLow = Color(0xFF161221),
            surfaceContainer = Color(0xFF1D182C),
            surfaceContainerHigh = Color(0xFF27203B),
            surfaceContainerHighest = Color(0xFF342B4E),
            outline = Color(0xFF8C7EAD),
            outlineVariant = Color(0xFF433863),
        )
        AccentPreset.VERDANT -> base.copy(
            primary = Color(0xFF6CE0A3),
            onPrimary = Color(0xFF052E19),
            primaryContainer = Color(0xFF184D33),
            onPrimaryContainer = Color(0xFFD6FCE6),
            secondary = Color(0xFF9AD9B8),
            onSecondary = Color(0xFF0B2B1B),
            secondaryContainer = Color(0xFF1D382B),
            onSecondaryContainer = Color(0xFFDDF7E9),
            onBackground = Color(0xFFE3F2EA),
            onSurface = Color(0xFFE3F2EA),
            surfaceVariant = Color(0xFF21362C),
            onSurfaceVariant = Color(0xFFA9C7B7),
            surfaceContainerLowest = Color(0xFF0A110E),
            surfaceContainerLow = Color(0xFF0F1A15),
            surfaceContainer = Color(0xFF15241D),
            surfaceContainerHigh = Color(0xFF1E3228),
            surfaceContainerHighest = Color(0xFF284235),
            outline = Color(0xFF779988),
            outlineVariant = Color(0xFF324F41),
        )
    }
}

@Composable
fun OrbitsyncTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    pureOledBlack: Boolean = true,
    dynamicColor: Boolean = false,
    accentPreset: AccentPreset = AccentPreset.MONOCHROME,
    displayDensity: DisplayDensityPreset = DisplayDensityPreset.NATIVE,
    fontStyle: AppFontStyle = AppFontStyle.SYSTEM,
    customFontPath: String = "",
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    val colors = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) {
                val dyn = dynamicDarkColorScheme(context)
                dyn.copy(background = Color(0xFF090909), surface = Color(0xFF090909))
            } else {
                dynamicLightColorScheme(context)
            }
        }
        isDark -> orbitsyncDarkColors(pureOled = true, accent = accentPreset)
        else -> orbitsyncLightColors(accentPreset)
    }

    val baseDensity = LocalDensity.current
    val scaledDensity = Density(
        density = baseDensity.density * displayDensity.scale,
        fontScale = baseDensity.fontScale,
    )

    val resolvedFamily = remember(fontStyle, customFontPath) {
        resolveAppFontFamily(fontStyle, customFontPath)
    }
    val typography = remember(resolvedFamily) { orbitsyncTypography(resolvedFamily) }

    CompositionLocalProvider(LocalDensity provides scaledDensity) {
        MaterialTheme(
            colorScheme = colors,
            typography = typography,
        ) {
            CompositionLocalProvider(
                LocalTextStyle provides MaterialTheme.typography.bodyLarge.copy(fontFamily = resolvedFamily),
                content = content,
            )
        }
    }
}
