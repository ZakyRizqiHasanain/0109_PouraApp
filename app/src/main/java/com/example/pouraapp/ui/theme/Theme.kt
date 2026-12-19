package com.example.pouraapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PouraLightColorScheme = lightColorScheme(
    primary = EspressoPrimary,
    onPrimary = Color.White,
    primaryContainer = SoftLatteContainer,
    onPrimaryContainer = EspressoDark,
    secondary = CaramelSecondary,
    onSecondary = Color.White,
    background = CreamBackground,
    onBackground = EspressoDark,
    surface = CreamSurface,
    onSurface = EspressoDark,
    surfaceVariant = SoftLatteContainer,
    onSurfaceVariant = EspressoPrimary
)

@Composable
fun PouraAppTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PouraLightColorScheme,
        typography = Typography,
        content = content
    )
}
