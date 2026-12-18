package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils

private fun buildRefinedDarkScheme(
    primary: Color,
    onPrimary: Color,
    primaryContainer: Color,
    onPrimaryContainer: Color,
    secondary: Color = SlateSecondaryDark,
    secondaryContainer: Color = SlateSecondaryContainerDark,
    tertiary: Color = SlateTertiaryDark,
    background: Color = SlateBgDark,
    surface: Color = SlateSurfaceDark,
    surfaceLow: Color = SlateSurfaceContainerLowDark,
    surfaceContainer: Color = SlateSurfaceContainerDark,
    surfaceHigh: Color = SlateSurfaceContainerHighDark,
    surfaceHighest: Color = SlateSurfaceContainerHighestDark
): ColorScheme = darkColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    onSecondary = SlateOnSecondaryDark,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = SlateOnSecondaryContainerDark,
    tertiary = tertiary,
    onTertiary = SlateOnTertiaryDark,
    tertiaryContainer = SlateTertiaryContainerDark,
    onTertiaryContainer = SlateOnTertiaryContainerDark,
    background = background,
    onBackground = SlateOnSurfaceDark,
    surface = surface,
    onSurface = SlateOnSurfaceDark,
    surfaceVariant = surfaceHigh,
    onSurfaceVariant = SlateOnSurfaceVariantDark,
    surfaceContainerLowest = SlateSurfaceContainerLowestDark,
    surfaceContainerLow = surfaceLow,
    surfaceContainer = surfaceContainer,
    surfaceContainerHigh = surfaceHigh,
    surfaceContainerHighest = surfaceHighest,
    outline = SlateOutlineDark,
    outlineVariant = SlateOutlineVariantDark
)

private fun buildRefinedLightScheme(
    primary: Color,
    primaryContainer: Color,
    onPrimaryContainer: Color,
    secondary: Color = SlateSecondaryLight,
    tertiary: Color = SlateTertiaryLight,
    background: Color = SlateBgLight
): ColorScheme = lightColorScheme(
    primary = primary,
    onPrimary = Color.White,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    onSecondary = Color.White,
    secondaryContainer = SlateSecondaryContainerLight,
    onSecondaryContainer = SlateOnSecondaryContainerLight,
    tertiary = tertiary,
    onTertiary = Color.White,
    tertiaryContainer = SlateTertiaryContainerLight,
    onTertiaryContainer = SlateOnTertiaryContainerLight,
    background = background,
    onBackground = SlateOnSurfaceLight,
    surface = background,
    onSurface = SlateOnSurfaceLight,
    surfaceVariant = SlateSurfaceContainerHighLight,
    onSurfaceVariant = SlateOnSurfaceVariantLight,
    surfaceContainerLowest = SlateSurfaceContainerLowestLight,
    surfaceContainerLow = SlateSurfaceContainerLowLight,
    surfaceContainer = SlateSurfaceContainerLight,
    surfaceContainerHigh = SlateSurfaceContainerHighLight,
    surfaceContainerHighest = SlateSurfaceContainerHighestLight,
    outline = SlateOutlineLight,
    outlineVariant = SlateOutlineVariantLight
)

private val SlateDarkColorScheme = buildRefinedDarkScheme(
    primary = SlatePrimaryDark,
    onPrimary = SlateOnPrimaryDark,
    primaryContainer = SlateContainerDark,
    onPrimaryContainer = SlateOnContainerDark
)

private val SlateLightColorScheme = buildRefinedLightScheme(
    primary = SlatePrimaryLight,
    primaryContainer = SlateContainerLight,
    onPrimaryContainer = SlateOnContainerLight
)

private val DeepTealDarkColorScheme = buildRefinedDarkScheme(
    primary = DeepTealPrimaryDark,
    onPrimary = DeepTealOnPrimaryDark,
    primaryContainer = DeepTealContainerDark,
    onPrimaryContainer = DeepTealOnContainerDark,
    background = DeepTealBgDark,
    surface = DeepTealSurfaceDark,
    surfaceLow = Color(0xFF141D1B),
    surfaceContainer = Color(0xFF1A2422),
    surfaceHigh = DeepTealContainerHighDark,
    surfaceHighest = Color(0xFF283431)
)

private val DeepTealLightColorScheme = buildRefinedLightScheme(
    primary = DeepTealPrimaryLight,
    primaryContainer = DeepTealContainerLight,
    onPrimaryContainer = DeepTealOnContainerLight,
    background = DeepTealBgLight
)

private val OceanDarkColorScheme = buildRefinedDarkScheme(
    primary = OceanPrimaryDark,
    onPrimary = OceanOnPrimaryDark,
    primaryContainer = OceanContainerDark,
    onPrimaryContainer = OceanOnContainerDark,
    secondary = OceanSecondaryDark,
    secondaryContainer = OceanContainerSecDark,
    tertiary = OceanTertiaryDark,
    background = OceanBgDark,
    surface = OceanSurfaceDark
)

private val OceanLightColorScheme = buildRefinedLightScheme(
    primary = OceanPrimaryLight,
    primaryContainer = OceanContainerLight,
    onPrimaryContainer = OceanOnContainerLight,
    secondary = OceanSecondaryLight,
    tertiary = OceanTertiaryLight,
    background = OceanBgLight
)

private val EmeraldDarkColorScheme = buildRefinedDarkScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = EmeraldOnPrimaryDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = EmeraldOnContainerDark,
    secondary = EmeraldSecondaryDark,
    tertiary = EmeraldTertiaryDark,
    background = EmeraldBgDark,
    surface = EmeraldSurfaceDark
)

private val EmeraldLightColorScheme = buildRefinedLightScheme(
    primary = EmeraldPrimaryLight,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = EmeraldOnContainerLight,
    background = EmeraldBgLight
)

private val SunsetDarkColorScheme = buildRefinedDarkScheme(
    primary = SunsetPrimaryDark,
    onPrimary = SunsetOnPrimaryDark,
    primaryContainer = SunsetContainerDark,
    onPrimaryContainer = SunsetOnContainerDark,
    secondary = SunsetSecondaryDark,
    tertiary = SunsetTertiaryDark,
    background = SunsetBgDark,
    surface = SunsetSurfaceDark
)

private val SunsetLightColorScheme = buildRefinedLightScheme(
    primary = SunsetPrimaryLight,
    primaryContainer = SunsetContainerLight,
    onPrimaryContainer = SunsetOnContainerLight,
    background = SunsetBgLight
)

private val VioletDarkColorScheme = buildRefinedDarkScheme(
    primary = VioletPrimaryDark,
    onPrimary = VioletOnPrimaryDark,
    primaryContainer = VioletContainerDark,
    onPrimaryContainer = VioletOnContainerDark,
    secondary = VioletSecondaryDark,
    tertiary = VioletTertiaryDark,
    background = VioletBgDark,
    surface = VioletSurfaceDark
)

private val VioletLightColorScheme = buildRefinedLightScheme(
    primary = VioletPrimaryLight,
    primaryContainer = VioletContainerLight,
    onPrimaryContainer = VioletOnContainerLight,
    background = VioletBgLight
)

private val GraphiteDarkColorScheme = buildRefinedDarkScheme(
    primary = GraphitePrimaryDark,
    onPrimary = GraphiteOnPrimaryDark,
    primaryContainer = GraphiteContainerDark,
    onPrimaryContainer = GraphiteOnContainerDark,
    background = GraphiteBgDark,
    surface = GraphiteSurfaceDark
)

private val GraphiteLightColorScheme = buildRefinedLightScheme(
    primary = GraphitePrimaryLight,
    primaryContainer = GraphiteContainerLight,
    onPrimaryContainer = GraphiteOnContainerLight,
    background = GraphiteBgLight
)

private val IndigoDarkColorScheme = buildRefinedDarkScheme(
    primary = IndigoPrimaryDark,
    onPrimary = IndigoOnPrimaryDark,
    primaryContainer = IndigoContainerDark,
    onPrimaryContainer = IndigoOnContainerDark,
    background = IndigoBgDark,
    surface = IndigoSurfaceDark
)

private val IndigoLightColorScheme = buildRefinedLightScheme(
    primary = IndigoPrimaryLight,
    primaryContainer = IndigoContainerLight,
    onPrimaryContainer = IndigoOnContainerLight,
    background = IndigoBgLight
)

private fun parseCustomSeedColorScheme(hex: String, darkTheme: Boolean): ColorScheme? {
    val clean = hex.trim().removePrefix("#")
    if (clean.length != 6 && clean.length != 8) return null
    val parsedInt = runCatching {
        android.graphics.Color.parseColor("#$clean")
    }.getOrNull() ?: return null
    val base = Color(parsedInt)
    return if (darkTheme) {
        val lifted = Color(ColorUtils.blendARGB(parsedInt, android.graphics.Color.WHITE, 0.36f))
        val onPrim = if (lifted.luminance() > 0.45f) Color(0xFF0E1419) else Color.White
        val container = Color(ColorUtils.blendARGB(parsedInt, android.graphics.Color.BLACK, 0.35f))
        val onContainer = Color(ColorUtils.blendARGB(parsedInt, android.graphics.Color.WHITE, 0.72f))
        buildRefinedDarkScheme(
            primary = lifted,
            onPrimary = onPrim,
            primaryContainer = container,
            onPrimaryContainer = onContainer
        )
    } else {
        val deep = Color(ColorUtils.blendARGB(parsedInt, android.graphics.Color.BLACK, 0.14f))
        val container = Color(ColorUtils.blendARGB(parsedInt, android.graphics.Color.WHITE, 0.78f))
        val onContainer = Color(ColorUtils.blendARGB(parsedInt, android.graphics.Color.BLACK, 0.65f))
        buildRefinedLightScheme(
            primary = if (base.luminance() > 0.65f) deep else base,
            primaryContainer = container,
            onPrimaryContainer = onContainer
        )
    }
}

private fun ColorScheme.withAmoledBlack(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0B0D10),
    surfaceContainer = Color(0xFF11151A),
    surfaceContainerHigh = Color(0xFF191E24),
    surfaceContainerHighest = Color(0xFF222830),
    surfaceVariant = Color(0xFF181D23)
)

val VolnaShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun VolnaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    accentPreset: String = "slate",
    amoledMode: Boolean = false,
    useCustomFont: Boolean = true,
    customAccentHex: String = "#006B58",
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val baseScheme = when (accentPreset) {
        "slate" -> if (darkTheme) SlateDarkColorScheme else SlateLightColorScheme
        "teal" -> if (darkTheme) DeepTealDarkColorScheme else DeepTealLightColorScheme
        "ocean" -> if (darkTheme) OceanDarkColorScheme else OceanLightColorScheme
        "emerald" -> if (darkTheme) EmeraldDarkColorScheme else EmeraldLightColorScheme
        "sunset" -> if (darkTheme) SunsetDarkColorScheme else SunsetLightColorScheme
        "violet" -> if (darkTheme) VioletDarkColorScheme else VioletLightColorScheme
        "graphite" -> if (darkTheme) GraphiteDarkColorScheme else GraphiteLightColorScheme
        "indigo" -> if (darkTheme) IndigoDarkColorScheme else IndigoLightColorScheme
        "custom" -> parseCustomSeedColorScheme(customAccentHex, darkTheme)
            ?: if (darkTheme) DeepTealDarkColorScheme else DeepTealLightColorScheme
        "dynamic" -> when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            darkTheme -> SlateDarkColorScheme
            else -> SlateLightColorScheme
        }
        else -> when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            darkTheme -> SlateDarkColorScheme
            else -> SlateLightColorScheme
        }
    }

    val colorScheme = remember(baseScheme, darkTheme, amoledMode) {
        if (darkTheme && amoledMode) baseScheme.withAmoledBlack() else baseScheme
    }
    val typography = remember(useCustomFont) { buildVolnaTypography(useCustomFont) }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = VolnaShapes,
        content = content
    )
}
