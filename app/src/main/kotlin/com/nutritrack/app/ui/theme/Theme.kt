package com.nutritrack.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = PrimaryFixedMint,
    secondary = SecondaryDark,
    onSecondary = OnSecondaryFixedDark,
    secondaryContainer = OnSecondaryContainerBrown,
    onSecondaryContainer = SecondaryFixedPeach,
    tertiary = TertiaryDark,
    onTertiary = OnTertiaryFixedVariant,
    tertiaryContainer = OnTertiaryFixedVariant,
    onTertiaryContainer = TertiaryFixedBlue,
    background = SurfaceDark,
    onBackground = OnSurfaceDarkTheme,
    surface = SurfaceDark,
    onSurface = OnSurfaceDarkTheme,
    surfaceVariant = SurfaceContainerDark,
    onSurfaceVariant = OnSurfaceVariantDarkTheme,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighestDark,
    outline = OutlineGray,
    outlineVariant = OnSurfaceVariant,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark
)

private val AmoledColorScheme = DarkColorScheme.copy(
    background = SurfaceAmoled,
    surface = SurfaceAmoled,
    surfaceContainerLowest = SurfaceContainerLowestAmoled,
    surfaceContainerLow = SurfaceContainerLowAmoled,
    surfaceContainer = SurfaceContainerAmoled,
    surfaceContainerHigh = SurfaceContainerHighAmoled,
    surfaceContainerHighest = SurfaceContainerHighestAmoled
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
    amoledMode: Boolean = false,
    dynamicColor: Boolean = false,
    useMetricUnits: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val isDarkEffective = darkTheme || amoledMode
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val base = if (isDarkEffective) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            if (amoledMode) base.copy(background = SurfaceAmoled, surface = SurfaceAmoled) else base
        }
        amoledMode -> AmoledColorScheme
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val extendedColors = if (isDarkEffective) DarkNutriExtendedColors else LightNutriExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDarkEffective
                controller.isAppearanceLightNavigationBars = !isDarkEffective
            }
        }
    }

    CompositionLocalProvider(
        LocalNutriColors provides extendedColors,
        LocalUseMetricUnits provides useMetricUnits
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
