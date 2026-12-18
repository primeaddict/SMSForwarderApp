package ch.benlu.smsforwarderapp.ui.theme

import android.app.Activity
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

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryBlueDark,
    onPrimary = Color(0xFF003258), // Dark blue for contrast
    primaryContainer = PrimaryBlueDarkVariant,
    onPrimaryContainer = Color.White,

    secondary = SecondaryBlueDark,
    onSecondary = Color(0xFF001F2A),
    secondaryContainer = Color(0xFF004D61),
    onSecondaryContainer = Color.White,

    tertiary = TertiaryBlueDark,
    onTertiary = Color(0xFF001D32),
    tertiaryContainer = Color(0xFF004862),
    onTertiaryContainer = Color.White,

    error = ErrorDark,
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),

    background = BackgroundDark,
    onBackground = Color(0xFFE3E2E6),
    surface = SurfaceDark,
    onSurface = Color(0xFFE3E2E6),
    surfaceVariant = Color(0xFF43474E),
    onSurfaceVariant = Color(0xFFC3C6CF),

    outline = Color(0xFF8D9199),
    outlineVariant = Color(0xFF43474E),
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = PrimaryBlueLight,
    onPrimaryContainer = Color(0xFF001D35),

    secondary = SecondaryBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF81D4FA),
    onSecondaryContainer = Color(0xFF001F2A),

    tertiary = TertiaryBlue,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF64B5F6),
    onTertiaryContainer = Color(0xFF001D32),

    error = ErrorLight,
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),

    background = BackgroundLight,
    onBackground = Color(0xFF1A1C1E),
    surface = SurfaceLight,
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFE1E2EC),
    onSurfaceVariant = Color(0xFF43474E),

    outline = Color(0xFF74777F),
    outlineVariant = Color(0xFFC3C6CF),
)

@Composable
fun SMSForwarderAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color disabled by default to maintain trustworthy blue brand colors
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}