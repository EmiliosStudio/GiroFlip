package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GiroFlipColorScheme = darkColorScheme(
    primary = AcidLime,
    onPrimary = AsphaltNight,
    primaryContainer = AcidLimeContainer,
    onPrimaryContainer = AcidLime,
    secondary = ElectricCyan,
    onSecondary = AsphaltNight,
    secondaryContainer = ElectricCyanContainer,
    onSecondaryContainer = ElectricCyan,
    tertiary = BlazeTangerine,
    onTertiary = AsphaltNight,
    tertiaryContainer = BlazeTangerineContainer,
    onTertiaryContainer = BlazeTangerine,
    error = CrimsonBail,
    onError = ChalkWhite,
    errorContainer = CrimsonBailContainer,
    onErrorContainer = CrimsonBail,
    background = AsphaltNight,
    onBackground = ChalkWhite,
    surface = ConcreteSurface,
    onSurface = ChalkWhite,
    surfaceVariant = ConcreteElevated,
    onSurfaceVariant = SmokeMuted,
    surfaceContainerLowest = AsphaltNight,
    surfaceContainerLow = ConcreteSurface,
    surfaceContainer = ConcreteElevated,
    surfaceContainerHigh = ConcreteHigh,
    surfaceContainerHighest = ConcreteHigh,
    outline = ConcreteOutline,
    outlineVariant = ConcreteElevated
)

val GiroFlipShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun GiroFlipTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GiroFlipColorScheme,
        typography = GiroFlipTypography,
        shapes = GiroFlipShapes,
        content = content
    )
}
