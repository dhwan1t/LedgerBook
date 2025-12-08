package com.ledgerbook.udhaar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = TextWhite,
    primaryContainer = PrimaryBlueLight,
    onPrimaryContainer = TextPrimary,
    secondary = PrimaryBlueDark,
    onSecondary = TextWhite,
    background = BackgroundLightGray,
    onBackground = TextPrimary,
    surface = CardBackground,
    onSurface = TextPrimary,
    error = NegativeRed,
    onError = TextWhite
)

@Composable
fun UdhaarLedgerTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
