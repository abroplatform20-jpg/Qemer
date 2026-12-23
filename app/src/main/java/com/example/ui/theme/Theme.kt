package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val QemerColorScheme = darkColorScheme(
    primary = BrassGold,
    onPrimary = BasaltVoid,
    primaryContainer = BrassDeep,
    onPrimaryContainer = BrassBright,
    secondary = AcaciaSage,
    onSecondary = BasaltVoid,
    secondaryContainer = AcaciaDeep,
    onSecondaryContainer = ParchmentPrimary,
    tertiary = TerracottaWarm,
    onTertiary = ParchmentPrimary,
    tertiaryContainer = TerracottaSoft,
    onTertiaryContainer = ParchmentPrimary,
    background = BasaltVoid,
    onBackground = ParchmentPrimary,
    surface = BasaltDeep,
    onSurface = ParchmentPrimary,
    surfaceVariant = BasaltSurface,
    onSurfaceVariant = ParchmentSecondary,
    surfaceContainerLowest = BasaltVoid,
    surfaceContainerLow = BasaltDeep,
    surfaceContainer = BasaltSurface,
    surfaceContainerHigh = BasaltSurfaceHigh,
    outline = BasaltRim,
    outlineVariant = BrassMuted.copy(alpha = 0.35f),
    error = TerracottaWarm,
    onError = ParchmentPrimary,
)

private val QemerShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun QemerTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = QemerColorScheme,
        typography = QemerTypography,
        shapes = QemerShapes,
        content = content,
    )
}
