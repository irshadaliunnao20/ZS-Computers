package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = Amber400,
    onPrimary = Navy950,
    primaryContainer = Amber600,
    onPrimaryContainer = Amber100,
    secondary = Blue700,
    onSecondary = Color.White,
    tertiary = Emerald500,
    onTertiary = Navy950,
    background = Navy950,
    onBackground = Color.White,
    surface = Navy900,
    onSurface = Color.White,
    surfaceVariant = Navy800,
    onSurfaceVariant = Slate200,
    outline = Slate700
  )

private val LightColorScheme =
  lightColorScheme(
    primary = NavyBlue,
    onPrimary = Color.White,
    primaryContainer = Amber100,
    onPrimaryContainer = Navy950,
    secondary = Amber500,
    onSecondary = Navy950,
    tertiary = Emerald600,
    onTertiary = Color.White,
    background = Slate50,
    onBackground = Navy900,
    surface = Color.White,
    onSurface = Navy900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Gray600,
    outline = Slate200
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
