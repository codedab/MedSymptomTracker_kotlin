package com.codedab.medsymptom.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MedBlue = Color(0xFF1565C0)
private val MedBlueDark = Color(0xFF003C8F)
private val MedGreen = Color(0xFF2E7D32)

private val LightColors =
    lightColorScheme(
        primary = MedBlue,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFBBDEFB),
        secondary = MedGreen,
        tertiary = Color(0xFF6A1B9A),
        background = Color(0xFFF8F9FA),
        surface = Color.White,
    )

private val DarkColors =
    darkColorScheme(
        primary = Color(0xFF90CAF9),
        onPrimary = Color(0xFF003C8F),
        secondary = Color(0xFFA5D6A7),
        background = Color(0xFF121212),
        surface = Color(0xFF1E1E1E),
    )

@Composable
fun medSymptomTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content,
    )
}
