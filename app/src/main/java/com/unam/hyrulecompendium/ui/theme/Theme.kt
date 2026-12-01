package com.unam.hyrulecompendium.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val HyruleLightColorScheme = lightColorScheme(
    primary = ZonaiGreenDark,
    onPrimary = CardWhite,
    secondary = ForestGreen,
    onSecondary = CardWhite,
    tertiary = GoldAccent,
    onTertiary = CardWhite,
    background = ParchmentBackground,
    onBackground = InkBrownDark,
    surface = ParchmentCard,
    onSurface = InkBrownDark,
    surfaceVariant = ParchmentSurfaceTint,
    onSurfaceVariant = InkBrownMuted,
    outline = ParchmentBorderGold,
    error = ErrorCrimson,
    onError = CardWhite
)

@Composable
fun HyruleCompendiumTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HyruleLightColorScheme,
        typography = HyruleTypography,
        content = content
    )
}

