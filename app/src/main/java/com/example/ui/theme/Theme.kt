package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val StudioDarkColorScheme = darkColorScheme(
    primary = StudioPrimaryPurple,
    onPrimary = StudioTextWhite,
    secondary = StudioSecondaryCyan,
    onSecondary = StudioTextWhite,
    tertiary = StudioAccentPink,
    background = StudioBlack,
    onBackground = StudioTextWhite,
    surface = StudioDarkSurface,
    onSurface = StudioTextWhite,
    surfaceVariant = StudioCard,
    onSurfaceVariant = StudioTextGray,
    error = StudioErrorRed,
    onError = StudioTextWhite
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Default to Dark Studio theme for professional creative studio feel
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StudioDarkColorScheme,
        typography = Typography,
        content = content
    )
}
