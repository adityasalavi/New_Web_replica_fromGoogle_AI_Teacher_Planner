package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightPlannerColorScheme = lightColorScheme(
    primary = Blue700,
    onPrimary = PureWhite,
    primaryContainer = Blue50,
    onPrimaryContainer = Blue900,
    secondary = Slate800,
    onSecondary = PureWhite,
    secondaryContainer = Slate100,
    onSecondaryContainer = Slate900,
    tertiary = Emerald700,
    onTertiary = PureWhite,
    tertiaryContainer = Emerald50,
    onTertiaryContainer = Emerald800,
    background = CanvasBg,
    onBackground = Slate900,
    surface = PureWhite,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    outline = Slate300,
    outlineVariant = Slate200,
    error = Red700,
    onError = PureWhite,
    errorContainer = Red50,
    onErrorContainer = Red800
)

private val PlannerShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp)
)

@Composable
fun MonthlyPlannerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightPlannerColorScheme,
        typography = PlannerTypography,
        shapes = PlannerShapes,
        content = content
    )
}
