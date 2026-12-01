package com.adyen.testcards.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

private object AdyenColors {
    // Brand green.
    val Green20 = Color(0xFFCEF2DD)
    val Green30 = Color(0xFF60D58F)
    val Green40 = Color(0xFF0ABF53)
    val Green50 = Color(0xFF07863A)
    val Green60 = Color(0xFF055F29)
    val Green70 = Color(0xFF03431D)

    // Interactive blue.
    val Blue10 = Color(0xFFE5EFFF)
    val Blue30 = Color(0xFF599BFF)
    val Blue40 = Color(0xFF0066FF)
    val Blue50 = Color(0xFF0048B3)
    val Blue70 = Color(0xFF002459)

    // Critical red.
    val Red10 = Color(0xFFFCE5E5)
    val Red20 = Color(0xFFFACCCC)
    val Red40 = Color(0xFFE50000)
    val Red70 = Color(0xFF720000)

    // Neutrals, from white to navy.
    val White = Color(0xFFFFFFFF)
    val Black = Color(0xFF000000)
    val Neutral05 = Color(0xFFF3F6F9)
    val Neutral10 = Color(0xFFEEF1F5)
    val Neutral15 = Color(0xFFE3E6EB)
    val Neutral20 = Color(0xFFDCE0E5)
    val Neutral30 = Color(0xFFA5AFBD)
    val Neutral40 = Color(0xFF8390A3)
    val Neutral50 = Color(0xFF69778C)
    val Neutral60 = Color(0xFF394962)
    val Neutral70 = Color(0xFF20304C)
    val Navy = Color(0xFF00112C)

    // Dark surfaces between navy and Neutral70, for the surface container roles in dark mode.
    val NavyLowest = Color(0xFF000B1F)
    val NavyLow = Color(0xFF061833)
    val NavyContainer = Color(0xFF0B1D3A)
    val NavyHigh = Color(0xFF142742)
    val NavyHighest = Color(0xFF1B2E4A)
}

// The brand green (Green40) is the primary color in both themes. White text on it is hard to read, so content on
// primary is navy.
internal val lightScheme = lightColorScheme(
    primary = AdyenColors.Green40,
    onPrimary = AdyenColors.Navy,
    primaryContainer = AdyenColors.Green20,
    onPrimaryContainer = AdyenColors.Green70,
    inversePrimary = AdyenColors.Green30,
    secondary = AdyenColors.Blue40,
    onSecondary = AdyenColors.White,
    secondaryContainer = AdyenColors.Blue10,
    onSecondaryContainer = AdyenColors.Blue70,
    tertiary = AdyenColors.Neutral60,
    onTertiary = AdyenColors.White,
    tertiaryContainer = AdyenColors.Neutral15,
    onTertiaryContainer = AdyenColors.Navy,
    error = AdyenColors.Red40,
    onError = AdyenColors.White,
    errorContainer = AdyenColors.Red10,
    onErrorContainer = AdyenColors.Red70,
    background = AdyenColors.White,
    onBackground = AdyenColors.Navy,
    surface = AdyenColors.White,
    onSurface = AdyenColors.Navy,
    surfaceVariant = AdyenColors.Neutral10,
    onSurfaceVariant = AdyenColors.Neutral60,
    surfaceTint = AdyenColors.Green40,
    inverseSurface = AdyenColors.Navy,
    inverseOnSurface = AdyenColors.White,
    outline = AdyenColors.Neutral40,
    outlineVariant = AdyenColors.Neutral20,
    // Black like Material's default: a colored scrim tints the app behind sheets and dialogs.
    scrim = AdyenColors.Black,
    surfaceBright = AdyenColors.White,
    surfaceDim = AdyenColors.Neutral20,
    surfaceContainerLowest = AdyenColors.White,
    surfaceContainerLow = AdyenColors.Neutral05,
    surfaceContainer = AdyenColors.Neutral10,
    surfaceContainerHigh = AdyenColors.Neutral15,
    surfaceContainerHighest = AdyenColors.Neutral20,
)

internal val darkScheme = darkColorScheme(
    primary = AdyenColors.Green40,
    onPrimary = AdyenColors.Navy,
    primaryContainer = AdyenColors.Green60,
    onPrimaryContainer = AdyenColors.Green20,
    inversePrimary = AdyenColors.Green50,
    secondary = AdyenColors.Blue30,
    onSecondary = AdyenColors.Blue70,
    secondaryContainer = AdyenColors.Blue50,
    onSecondaryContainer = AdyenColors.Blue10,
    tertiary = AdyenColors.Neutral30,
    onTertiary = AdyenColors.Navy,
    tertiaryContainer = AdyenColors.Neutral60,
    onTertiaryContainer = AdyenColors.Neutral05,
    error = AdyenColors.Red20,
    onError = AdyenColors.Red70,
    errorContainer = AdyenColors.Red70,
    onErrorContainer = AdyenColors.Red10,
    background = AdyenColors.Navy,
    onBackground = AdyenColors.White,
    surface = AdyenColors.Navy,
    onSurface = AdyenColors.White,
    surfaceVariant = AdyenColors.Neutral70,
    onSurfaceVariant = AdyenColors.Neutral30,
    surfaceTint = AdyenColors.Green40,
    inverseSurface = AdyenColors.White,
    inverseOnSurface = AdyenColors.Navy,
    outline = AdyenColors.Neutral50,
    outlineVariant = AdyenColors.Neutral60,
    scrim = AdyenColors.Black,
    surfaceBright = AdyenColors.Neutral70,
    surfaceDim = AdyenColors.Navy,
    surfaceContainerLowest = AdyenColors.NavyLowest,
    surfaceContainerLow = AdyenColors.NavyLow,
    surfaceContainer = AdyenColors.NavyContainer,
    surfaceContainerHigh = AdyenColors.NavyHigh,
    surfaceContainerHighest = AdyenColors.NavyHighest,
)
