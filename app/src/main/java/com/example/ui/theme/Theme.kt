package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = SandalwoodGold,
    secondary = SandalwoodTeal,
    tertiary = PeachSand,
    background = DarkSlateBg,
    surface = DarkSlateCard,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onBackground = Color(0xFFEEEAE5),
    onSurface = Color(0xFFEEEAE5)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SandalwoodGold,
    secondary = SandalwoodTeal,
    tertiary = PeachSand,
    background = Color(0xFFFDFBF7),
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF2C1E14),
    onSurface = Color(0xFF2C1E14)
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
