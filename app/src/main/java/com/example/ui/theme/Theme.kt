package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CharlyzonDarkColorScheme = darkColorScheme(
    primary = CharlyzonGold,
    onPrimary = DeepSpaceNavy,
    primaryContainer = CharlyzonGoldDeep,
    onPrimaryContainer = CharlyzonGoldBright,
    secondary = NeonGreen,
    onSecondary = DeepSpaceNavy,
    secondaryContainer = DeepGreenContainer,
    onSecondaryContainer = NeonGreen,
    tertiary = WarningAmber,
    onTertiary = DeepSpaceNavy,
    tertiaryContainer = WarningAmberContainer,
    onTertiaryContainer = WarningAmber,
    error = AlertCoral,
    onError = TextPrimary,
    errorContainer = AlertCoralContainer,
    onErrorContainer = AlertCoral,
    background = DeepSpaceNavy,
    onBackground = TextPrimary,
    surface = LabNavySurface,
    onSurface = TextPrimary,
    surfaceVariant = LabCardSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = DeepSpaceNavy,
    surfaceContainerLow = LabNavySurface,
    surfaceContainer = LabCardSurface,
    surfaceContainerHigh = LabElevatedSurface,
    outline = LabBorderBlue,
    outlineVariant = CharlyzonGold.copy(alpha = 0.28f)
)

val CharlyzonShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CharlyzonTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CharlyzonDarkColorScheme,
        typography = Typography,
        shapes = CharlyzonShapes,
        content = content
    )
}
