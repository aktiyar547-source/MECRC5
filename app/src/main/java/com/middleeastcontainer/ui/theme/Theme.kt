package com.middleeastcontainer.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SteelScheme = darkColorScheme(
    primary = SignalAmber,
    onPrimary = SteelDeep,
    primaryContainer = SignalDeep,
    onPrimaryContainer = SteelDeep,
    secondary = VerifiedGreen,
    background = SteelBase,
    onBackground = Mist,
    surface = SteelBase,
    onSurface = Mist,
    surfaceVariant = SteelRaised,
    onSurfaceVariant = MistMuted,
    outline = SteelHair,
    error = AlertRed,
)

private val DaylightScheme = lightColorScheme(
    primary = SignalDeep,
    onPrimary = PaperSurface,
    primaryContainer = SignalAmber,
    onPrimaryContainer = Ink,
    secondary = VerifiedGreen,
    background = PaperCool,
    onBackground = Ink,
    surface = PaperSurface,
    onSurface = Ink,
    surfaceVariant = PaperCool,
    onSurfaceVariant = InkMuted,
    outline = PaperHair,
    error = AlertRed,
)

/** Defaults to the steel scheme — inspectors mostly work in low light or shade. */
@Composable
fun MecrcTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) SteelScheme else DaylightScheme,
        typography = MecrcTypography,
        content = content,
    )
}
