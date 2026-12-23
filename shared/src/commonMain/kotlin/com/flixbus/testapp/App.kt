package com.flixbus.testapp

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.flixbus.testapp.presentation.TimetableScreen

@Composable
fun App() {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else LightColors) {
        TimetableScreen()
    }
}

// Pure black text in light mode; dark mode keeps Material's defaults.
private val LightColors = lightColorScheme(onBackground = Color.Black, onSurface = Color.Black)
