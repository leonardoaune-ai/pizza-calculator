package com.leonardoaune.pizzacalculator.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun PizzaCalculatorTheme(content: @Composable () -> Unit) {
    val colorScheme = if (isSystemInDarkTheme()) {
        darkColorScheme(
            primary = Color(0xFFFFB77A),
            onPrimary = Color(0xFF4A2800),
            primaryContainer = Color(0xFF693B00),
            onPrimaryContainer = Color(0xFFFFDCC2),
            background = Color(0xFF1F1A16),
            onBackground = Color(0xFFEDE0D4),
            surface = Color(0xFF1F1A16),
            onSurface = Color(0xFFEDE0D4),
            surfaceVariant = Color(0xFF52443A),
            onSurfaceVariant = Color(0xFFD8C3B4)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF8B4B00),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFFFDCC2),
            onPrimaryContainer = Color(0xFF2E1600),
            background = Color(0xFFFFF8F4),
            onBackground = Color(0xFF221A14),
            surface = Color(0xFFFFF8F4),
            onSurface = Color(0xFF221A14),
            surfaceVariant = Color(0xFFF2E2D7),
            onSurfaceVariant = Color(0xFF55443A)
        )
    }

    MaterialTheme(colorScheme = colorScheme, content = content)
}
