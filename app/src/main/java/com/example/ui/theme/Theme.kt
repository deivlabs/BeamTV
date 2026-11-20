package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BeamDarkColorScheme = darkColorScheme(
    primary = BeamCyan,
    onPrimary = MidnightBg,
    primaryContainer = BeamCyanContainer,
    onPrimaryContainer = BeamCyanBright,
    secondary = SuccessEmerald,
    onSecondary = MidnightBg,
    secondaryContainer = SlateContainerHigh,
    onSecondaryContainer = TextPrimary,
    tertiary = WarningAmber,
    onTertiary = MidnightBg,
    background = MidnightBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateContainer,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = MidnightBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = SlateContainer,
    surfaceContainerHigh = SlateContainerHigh,
    outline = HairlineBorder,
    outlineVariant = SlateContainerHigh,
    error = DangerCoral,
    onError = MidnightBg
)

private val BeamIncognitoColorScheme = BeamDarkColorScheme.copy(
    primary = IncognitoViolet,
    primaryContainer = IncognitoContainer,
    onPrimaryContainer = IncognitoVioletBright
)

val BeamShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun BeamTvTheme(
    isIncognito: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (isIncognito) BeamIncognitoColorScheme else BeamDarkColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = BeamTypography,
        shapes = BeamShapes,
        content = content
    )
}
