package com.nutritrack.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = PrimaryFixedMint,
    secondary = SecondaryDark,
    secondaryContainer = OnSecondaryContainerBrown,
    tertiary = TertiaryDark,
    tertiaryContainer = OnTertiaryFixedVariant,
    background = SurfaceDark,
    onBackground = OnSurfaceDarkTheme,
    surface = SurfaceDark,
    onSurface = OnSurfaceDarkTheme,
    surfaceVariant = SurfaceContainerDark,
    onSurfaceVariant = OnSurfaceVariantDarkTheme,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    outline = OutlineGray,
    outlineVariant = OnSurfaceVariant,
    error = ErrorRed
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = OnPrimaryWhite,
    primaryContainer = PrimaryContainerGreen,
    onPrimaryContainer = OnPrimaryContainerMint,
    secondary = SecondaryAmber,
    onSecondary = OnSecondaryWhite,
    secondaryContainer = SecondaryContainerOrange,
    onSecondaryContainer = OnSecondaryContainerBrown,
    tertiary = TertiaryBlue,
    onTertiary = OnTertiaryWhite,
    tertiaryContainer = TertiaryContainerBlue,
    onTertiaryContainer = OnTertiaryContainerWhite,
    background = SurfaceLight,
    onBackground = OnSurfaceDark,
    surface = SurfaceLight,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceContainerHighest,
    onSurfaceVariant = OnSurfaceVariant,
    surfaceContainerLowest = SurfaceContainerLowest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,
    outline = OutlineGray,
    outlineVariant = OutlineVariant,
    inverseSurface = InverseSurfaceDark,
    inverseOnSurface = InverseOnSurfaceLight,
    error = ErrorRed,
    errorContainer = ErrorContainerLight
)

@Composable
fun NutriTrackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
