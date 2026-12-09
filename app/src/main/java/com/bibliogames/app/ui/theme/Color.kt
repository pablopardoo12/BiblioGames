package com.bibliogames.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

private val PolarNight = Color(0xFF111B24)
private val Slate = Color(0xFF20303E)
private val Ice = Color(0xFFA5E4F9)
private val Steel = Color(0xFF6595C4)
private val Snow = Color(0xFFF0F7FF)

// Los roles fijos mantienen los mismos tonos al cambiar de tema.
private val IceLight = Color(0xFFCCEFFB)
private val IceDeep = Color(0xFF004D61)
private val IceInk = Color(0xFF002D3A)
private val SteelLight = Color(0xFFD4E7FF)
private val SteelPale = Color(0xFFAACBEF)
private val SteelDeep = Color(0xFF284968)
private val SteelInk = Color(0xFF10283E)
private val MintLight = Color(0xFFC0EFE4)
private val Mint = Color(0xFF98D4C5)
private val MintDeep = Color(0xFF205249)
private val MintInk = Color(0xFF072F29)

private val LightPrimary = Color(0xFF00647D)
private val LightText = Color(0xFF172936)

internal val ArcticDark = darkColorScheme(
    primary = Ice,
    onPrimary = IceInk,
    primaryContainer = IceDeep,
    onPrimaryContainer = IceLight,
    inversePrimary = LightPrimary,
    secondary = Steel,
    onSecondary = Color(0xFF071929),
    secondaryContainer = SteelDeep,
    onSecondaryContainer = SteelLight,
    tertiary = Mint,
    onTertiary = MintInk,
    tertiaryContainer = MintDeep,
    onTertiaryContainer = MintLight,
    background = PolarNight,
    onBackground = Snow,
    surface = Slate,
    onSurface = Snow,
    surfaceVariant = Color(0xFF344754),
    onSurfaceVariant = Color(0xFFBDCDD8),
    surfaceTint = Ice,
    inverseSurface = Snow,
    inverseOnSurface = LightText,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF91A4B1),
    outlineVariant = Color(0xFF475B69),
    scrim = Color.Black,
    surfaceDim = PolarNight,
    surfaceBright = Color(0xFF354754),
    surfaceContainerLowest = Color(0xFF0C151D),
    surfaceContainerLow = Color(0xFF15222D),
    surfaceContainer = Color(0xFF192834),
    surfaceContainerHigh = Color(0xFF1D2C39),
    surfaceContainerHighest = Slate,
    primaryFixed = IceLight,
    primaryFixedDim = Ice,
    onPrimaryFixed = IceInk,
    onPrimaryFixedVariant = IceDeep,
    secondaryFixed = SteelLight,
    secondaryFixedDim = SteelPale,
    onSecondaryFixed = SteelInk,
    onSecondaryFixedVariant = SteelDeep,
    tertiaryFixed = MintLight,
    tertiaryFixedDim = Mint,
    onTertiaryFixed = MintInk,
    onTertiaryFixedVariant = MintDeep,
)

internal val ArcticLight = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = IceLight,
    onPrimaryContainer = IceInk,
    inversePrimary = Ice,
    secondary = Color(0xFF375E85),
    onSecondary = Color.White,
    secondaryContainer = SteelLight,
    onSecondaryContainer = SteelInk,
    tertiary = Color(0xFF28675A),
    onTertiary = Color.White,
    tertiaryContainer = MintLight,
    onTertiaryContainer = MintInk,
    background = Snow,
    onBackground = LightText,
    surface = Color(0xFFF8FBFF),
    onSurface = LightText,
    surfaceVariant = Color(0xFFD9E5EE),
    onSurfaceVariant = Color(0xFF405361),
    surfaceTint = LightPrimary,
    inverseSurface = Slate,
    inverseOnSurface = Snow,
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF637786),
    outlineVariant = Color(0xFFB4C5D1),
    scrim = Color.Black,
    surfaceDim = Color(0xFFD3DFE8),
    surfaceBright = Color(0xFFFAFCFF),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF4F9FD),
    surfaceContainer = Color(0xFFEAF2F8),
    surfaceContainerHigh = Color(0xFFE4EDF4),
    surfaceContainerHighest = Color(0xFFDDE8F0),
    primaryFixed = IceLight,
    primaryFixedDim = Ice,
    onPrimaryFixed = IceInk,
    onPrimaryFixedVariant = IceDeep,
    secondaryFixed = SteelLight,
    secondaryFixedDim = SteelPale,
    onSecondaryFixed = SteelInk,
    onSecondaryFixedVariant = SteelDeep,
    tertiaryFixed = MintLight,
    tertiaryFixedDim = Mint,
    onTertiaryFixed = MintInk,
    onTertiaryFixedVariant = MintDeep,
)
