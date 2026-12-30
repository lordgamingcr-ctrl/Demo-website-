package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = PureWhite,
    primaryContainer = SageTint,
    onPrimaryContainer = DeepPine,
    secondary = AntiqueBrass,
    onSecondary = DeepPine,
    secondaryContainer = AntiqueBrassSoft,
    onSecondaryContainer = CharcoalInk,
    tertiary = SageMuted,
    onTertiary = PureWhite,
    background = WarmCream,
    onBackground = CharcoalInk,
    surface = SoftIvory,
    onSurface = CharcoalInk,
    surfaceVariant = CreamVariant,
    onSurfaceVariant = SlateMuted,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = SoftIvory,
    surfaceContainer = WarmCream,
    surfaceContainerHigh = CreamVariant,
    outline = OutlineWarm,
    outlineVariant = CreamVariant,
    error = ErrorCrimson,
    onError = PureWhite,
)

private val DarkColorScheme = darkColorScheme(
    primary = AntiqueBrass,
    onPrimary = DeepPine,
    primaryContainer = ForestGreenLight,
    onPrimaryContainer = WarmCream,
    secondary = SageTint,
    onSecondary = DeepPine,
    background = DeepPine,
    onBackground = WarmCream,
    surface = ForestGreen,
    onSurface = WarmCream,
    surfaceVariant = ForestGreenLight,
    onSurfaceVariant = SageTint,
    outline = SageMuted,
    error = ErrorCrimson,
    onError = PureWhite,
)

val LiveInnShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun LiveInnStayTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = LiveInnShapes,
        content = content,
    )
}
