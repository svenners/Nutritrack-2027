package com.nutritrack.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// NutriTrack Design System Palette
val PrimaryGreen = Color(0xFF006948)
val OnPrimaryWhite = Color(0xFFFFFFFF)
val PrimaryContainerGreen = Color(0xFF00855D)
val OnPrimaryContainerMint = Color(0xFFF5FFF7)
val PrimaryFixedMint = Color(0xFF85F8C4)
val PrimaryFixedDim = Color(0xFF68DBA9)
val OnPrimaryFixedDark = Color(0xFF002114)
val OnPrimaryFixedVariant = Color(0xFF005137)

val SecondaryAmber = Color(0xFF855300)
val OnSecondaryWhite = Color(0xFFFFFFFF)
val SecondaryContainerOrange = Color(0xFFFEA619)
val OnSecondaryContainerBrown = Color(0xFF684000)
val SecondaryFixedPeach = Color(0xFFFFDDB8)
val OnSecondaryFixedDark = Color(0xFF2A1700)

val TertiaryBlue = Color(0xFF0058BE)
val OnTertiaryWhite = Color(0xFFFFFFFF)
val TertiaryContainerBlue = Color(0xFF2170E4)
val OnTertiaryContainerWhite = Color(0xFFFEFCFF)
val TertiaryFixedBlue = Color(0xFFD8E2FF)
val OnTertiaryFixedVariant = Color(0xFF004395)

val ErrorRed = Color(0xFFBA1A1A)
val ErrorContainerLight = Color(0xFFFFDAD6)
val ErrorDark = Color(0xFFFFB4AB)
val OnErrorDark = Color(0xFF690005)
val ErrorContainerDark = Color(0xFF93000A)
val CoralOverflow = Color(0xFFFF6B5B)

val SurfaceLight = Color(0xFFEEF2F6)
val SurfaceContainerLowest = Color(0xFFFFFFFF)
val SurfaceContainerLow = Color(0xFFE5EBF1)
val SurfaceContainer = Color(0xFFDCE4EC)
val SurfaceContainerHigh = Color(0xFFD0DCE7)
val SurfaceContainerHighest = Color(0xFFC3D2E0)

val OnSurfaceDark = Color(0xFF131B2E)
val OnSurfaceVariant = Color(0xFF3D4A42)
val OutlineGray = Color(0xFF6D7A72)
val OutlineVariant = Color(0xFFB5C3CF)
val InverseSurfaceDark = Color(0xFF283044)
val InverseOnSurfaceLight = Color(0xFFEEF0FF)

// Macro Pill Colors (Light defaults preserved for backward compatibility)
val FatPillBg = Color(0xFFFEE2E2)
val FatPillText = Color(0xFFDC2626)
val CarbsPillBg = Color(0xFFDBEAFE)
val CarbsPillText = Color(0xFF2563EB)
val ProteinPillBg = Color(0xFFFEF3C7)
val ProteinPillText = Color(0xFFD97706)

// Hydration & Fasting Accents
val WaterBlue = Color(0xFF0284C7)
val WaterSky = Color(0xFF38BDF8)
val WaterLightBg = Color(0xFFE0F2FE)
val FastingPurple = Color(0xFF7C3AED)
val FastingLightBg = Color(0xFFEDE9FE)

// Dark Theme equivalents (clear elevation contrast between canvas and cards)
val PrimaryDark = Color(0xFF68DBA9)
val OnPrimaryDark = Color(0xFF003824)
val PrimaryContainerDark = Color(0xFF005137)
val SecondaryDark = Color(0xFFFFB95F)
val TertiaryDark = Color(0xFFADC6FF)
val SurfaceDark = Color(0xFF0A0F1A)
val SurfaceContainerLowestDark = Color(0xFF1A2438)
val SurfaceContainerLowDark = Color(0xFF222E46)
val SurfaceContainerDark = Color(0xFF2B3956)
val SurfaceContainerHighDark = Color(0xFF344566)
val SurfaceContainerHighestDark = Color(0xFF3E5176)
val OnSurfaceDarkTheme = Color(0xFFEEF0FF)
val OnSurfaceVariantDarkTheme = Color(0xFFBCCAC0)

// AMOLED Pure Black Theme equivalents
val SurfaceAmoled = Color(0xFF000000)
val SurfaceContainerLowestAmoled = Color(0xFF151C28)
val SurfaceContainerLowAmoled = Color(0xFF1E2738)
val SurfaceContainerAmoled = Color(0xFF263246)
val SurfaceContainerHighAmoled = Color(0xFF2F3D55)
val SurfaceContainerHighestAmoled = Color(0xFF394964)

@Immutable
data class NutriExtendedColors(
    val fatPillBg: Color,
    val fatPillText: Color,
    val carbsPillBg: Color,
    val carbsPillText: Color,
    val proteinPillBg: Color,
    val proteinPillText: Color,
    val waterAccent: Color,
    val waterWaveLight: Color,
    val waterCardBg: Color,
    val fastingAccent: Color,
    val fastingCardBg: Color,
    val calorieRingStart: Color,
    val calorieRingEnd: Color,
    val overflowAccent: Color
)

val LightNutriExtendedColors = NutriExtendedColors(
    fatPillBg = FatPillBg,
    fatPillText = FatPillText,
    carbsPillBg = CarbsPillBg,
    carbsPillText = CarbsPillText,
    proteinPillBg = ProteinPillBg,
    proteinPillText = ProteinPillText,
    waterAccent = WaterBlue,
    waterWaveLight = WaterSky,
    waterCardBg = WaterLightBg,
    fastingAccent = FastingPurple,
    fastingCardBg = FastingLightBg,
    calorieRingStart = Color(0xFF006948),
    calorieRingEnd = Color(0xFF22C55E),
    overflowAccent = CoralOverflow
)

val DarkNutriExtendedColors = NutriExtendedColors(
    fatPillBg = Color(0xFF3B1920),
    fatPillText = Color(0xFFFCA5A5),
    carbsPillBg = Color(0xFF162844),
    carbsPillText = Color(0xFF93C5FD),
    proteinPillBg = Color(0xFF3A2812),
    proteinPillText = Color(0xFFFCD34D),
    waterAccent = Color(0xFF38BDF8),
    waterWaveLight = Color(0xFF0284C7),
    waterCardBg = Color(0xFF0C2233),
    fastingAccent = Color(0xFFA78BFA),
    fastingCardBg = Color(0xFF1E1633),
    calorieRingStart = Color(0xFF34D399),
    calorieRingEnd = Color(0xFF85F8C4),
    overflowAccent = Color(0xFFFF8A7A)
)

val LocalNutriColors = staticCompositionLocalOf { LightNutriExtendedColors }
