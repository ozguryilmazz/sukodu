package com.eggsoftware.sukodu.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Onaylanan ekran taslağındaki renkler. */
object SudokuColors {
    val Background = Color(0xFFFAFBFF)
    val Ink = Color(0xFF1D2B5C)
    val Accent = Color(0xFF3558C8)
    val AccentSoft = Color(0xFFE4EAFB)
    val Muted = Color(0xFF8A90A2)
    val ThinLine = Color(0xFFC9CEDC)
    val Error = Color(0xFFD93F3F)
    val ErrorSoft = Color(0xFFFBE3E3)
    val Related = Color(0xFFEEF2FC)
    val SameDigit = Color(0xFFCCD8F6)
    val Selected = Color(0xFF9DB4F0)
}

@Composable
fun SudokuTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = SudokuColors.Accent,
            onPrimary = Color.White,
            primaryContainer = SudokuColors.AccentSoft,
            onPrimaryContainer = SudokuColors.Accent,
            background = SudokuColors.Background,
            surface = SudokuColors.Background,
            onBackground = SudokuColors.Ink,
            onSurface = SudokuColors.Ink,
            error = SudokuColors.Error,
        ),
        content = content,
    )
}
