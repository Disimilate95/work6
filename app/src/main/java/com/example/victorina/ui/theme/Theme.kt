package com.example.victorina.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Цвета для правильного и неправильного ответа
val CorrectColor = Color(0xFF2E7D32)
val WrongColor = Color(0xFFC62828)

private val QuizColorScheme = lightColorScheme(
    primary = Color(0xFF3F51B5),
    primaryContainer = Color(0xFFDDE1FF),
    onPrimaryContainer = Color(0xFF1A237E),
    surfaceVariant = Color(0xFFEDEDF4),
    onSurfaceVariant = Color(0xFF45464F)
)

@Composable
fun QuizTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = QuizColorScheme,
        content = content
    )
}