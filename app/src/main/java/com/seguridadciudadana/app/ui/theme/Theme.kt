package com.seguridadciudadana.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import androidx.compose.ui.graphics.Color

class ThemePreference(val dark: Boolean, val setDark: (Boolean) -> Unit)
val LocalThemePreference = staticCompositionLocalOf { ThemePreference(false) {} }


private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = SurfaceLight,
    primaryContainer = PrimaryBlueContainer,
    onPrimaryContainer = PrimaryBlue,
    secondary = SecondaryBlue,
    onSecondary = SurfaceLight,
    secondaryContainer = SurfaceVariantLight,
    onSecondaryContainer = NavyBlue,
    tertiary = StatusInProgress,
    onTertiary = SurfaceLight,
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceLight,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondary,
    outline = BorderLight,
    outlineVariant = BorderLight.copy(alpha = 0.6f),
    error = EmergencyRed,
    onError = SurfaceLight,
    errorContainer = EmergencyRedContainer,
    onErrorContainer = EmergencyRedDark
)

private val DarkColorScheme = darkColorScheme(
    primary = ElectricBlueGlow,
    onPrimary = NavyBlue,
    primaryContainer = SurfaceDark,
    onPrimaryContainer = ElectricBlueGlow,
    secondary = SecondaryBlue,
    onSecondary = NavyBlue,
    secondaryContainer = SurfaceVariantDark,
    onSecondaryContainer = TextPrimaryDark,
    tertiary = StatusInProgress,
    onTertiary = SurfaceLight,
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = TextSecondaryDark,
    outlineVariant = SurfaceVariantDark,
    error = Color(0xFFFFB4AB),
    onError = EmergencyRedDark,
    errorContainer = EmergencyRedDark,
    onErrorContainer = EmergencyRedContainer
)

@Composable
fun SeguridadCiudadanaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val preferences = remember { context.getSharedPreferences("appearance", Context.MODE_PRIVATE) }
    var selectedDark by remember { mutableStateOf(preferences.getBoolean("dark", darkTheme)) }
    val view = androidx.compose.ui.platform.LocalView.current
    SideEffect {
        (view.context as? android.app.Activity)?.window?.let { window ->
            androidx.core.view.WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !selectedDark
                isAppearanceLightNavigationBars = !selectedDark
            }
        }
    }
    val preference = ThemePreference(selectedDark) { value ->
        preferences.edit().putBoolean("dark", value).apply()
        selectedDark = value
    }
    val colorScheme = if (selectedDark) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    CompositionLocalProvider(LocalThemePreference provides preference) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
