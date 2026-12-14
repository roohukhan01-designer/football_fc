package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val StadiumDarkColorScheme = darkColorScheme(
    primary = ElectricLime,
    onPrimary = StadiumNight,
    primaryContainer = PitchElevated,
    onPrimaryContainer = ElectricLime,
    secondary = ChampionshipGold,
    onSecondary = StadiumNight,
    secondaryContainer = Color(0xFF33290C),
    onSecondaryContainer = ChampionshipGold,
    tertiary = ChampionsBlue,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF102447),
    onTertiaryContainer = Color(0xFFC9DEFF),
    error = PenaltyCrimson,
    onError = Color.White,
    background = StadiumNight,
    onBackground = MintText,
    surface = TurfDeep,
    onSurface = MintText,
    surfaceVariant = PitchCard,
    onSurfaceVariant = MutedSlate,
    outline = OutlineSubtle,
    outlineVariant = Color(0xFF1C3A2E)
)

private val PenaltyProShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PenaltyProTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StadiumDarkColorScheme,
        typography = PenaltyProTypography,
        shapes = PenaltyProShapes,
        content = content
    )
}
