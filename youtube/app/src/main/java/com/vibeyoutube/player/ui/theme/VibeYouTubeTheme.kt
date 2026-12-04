package com.vibeyoutube.player.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import android.content.res.Configuration
import com.vibeyoutube.player.R

// Color scheme extensions for glass colors
val androidx.compose.material3.ColorScheme.glassSurface: Color
    get() = if (isDark) Color(0xBF1C1C1E) else Color(0xE6FFFFFF)

val androidx.compose.material3.ColorScheme.glassSurfaceVariant: Color
    get() = if (isDark) Color(0x992C2C2E) else Color(0xCCF0F0F8)

val androidx.compose.material3.ColorScheme.glassBorder: Color
    get() = if (isDark) Color(0x4DFFFFFF) else Color(0x33FFFFFF)

val androidx.compose.material3.ColorScheme.glassHighlight: Color
    get() = if (isDark) Color(0x26FFFFFF) else Color(0x4DFFFFFF)

val androidx.compose.material3.ColorScheme.glassShadow: Color
    get() = if (isDark) Color(0x4D000000) else Color(0x1A000000)

val androidx.compose.material3.ColorScheme.divider: Color
    get() = if (isDark) Color(0x1AFFFFFF) else Color(0x1A000000)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF7C4DFF),
    primaryContainer = Color(0xFFEDE7FF),
    secondary = Color(0xFF00C9A7),
    secondaryContainer = Color(0xFFCCF8E8),
    tertiary = Color(0xFFFF6B35),
    tertiaryContainer = Color(0xFFFFE0D6),
    surface = Color.White,
    surfaceVariant = Color(0xFFF0F0F8),
    background = Color(0xFFFAFAFC),
    error = Color(0xFFBA1A1A),
    onPrimary = Color.White,
    onPrimaryContainer = Color(0xFF1F005A),
    onSecondary = Color(0xFF00201A),
    onSecondaryContainer = Color(0xFF00392F),
    onTertiary = Color(0xFF3D1400),
    onTertiaryContainer = Color(0xFF59250E),
    onSurface = Color(0xFF1A1B20),
    onSurfaceVariant = Color(0xFF44464F),
    onBackground = Color(0xFF1A1B20),
    onError = Color.White,
    outline = Color(0xFF73747D),
    outlineVariant = Color(0xFFC4C5CE),
    inverseSurface = Color(0xFF2E3035),
    inverseOnSurface = Color(0xFFF0F0F8),
    inversePrimary = Color(0xFFD0BCFF),
    surfaceTint = Color(0xFF7C4DFF),
    scrim = Color.Black
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFB39DFF),
    primaryContainer = Color(0xFF3A1F6E),
    secondary = Color(0xFF80F0D9),
    secondaryContainer = Color(0xFF003D33),
    tertiary = Color(0xFFFFB39D),
    tertiaryContainer = Color(0xFF5C2600),
    surface = Color(0xFF1C1C1E),
    surfaceVariant = Color(0xFF2C2C2E),
    background = Color(0xFF0E0E10),
    error = Color(0xFFFFB4AB),
    onPrimary = Color(0xFF1F005A),
    onPrimaryContainer = Color(0xFFEDE7FF),
    onSecondary = Color(0xFF00201A),
    onSecondaryContainer = Color(0xFFCCF8E8),
    onTertiary = Color(0xFF3D1400),
    onTertiaryContainer = Color(0xFFFFE0D6),
    onSurface = Color(0xFFF0F0F8),
    onSurfaceVariant = Color(0xFFC4C5CE),
    onBackground = Color(0xFFF0F0F8),
    onError = Color(0xFF690005),
    outline = Color(0xFF8E8E93),
    outlineVariant = Color(0xFF48484A),
    inverseSurface = Color(0xFFF0F0F8),
    inverseOnSurface = Color(0xFF1C1C1E),
    inversePrimary = Color(0xFF7C4DFF),
    surfaceTint = Color(0xFFB39DFF),
    scrim = Color.Black
)

private val AmoledColorScheme = darkColorScheme(
    primary = Color(0xFFB39DFF),
    primaryContainer = Color(0xFF3A1F6E),
    secondary = Color(0xFF80F0D9),
    secondaryContainer = Color(0xFF003D33),
    tertiary = Color(0xFFFFB39D),
    tertiaryContainer = Color(0xFF5C2600),
    surface = Color.Black,
    surfaceVariant = Color(0xFF141414),
    background = Color.Black,
    error = Color(0xFFFFB4AB),
    onPrimary = Color(0xFF1F005A),
    onPrimaryContainer = Color(0xFFEDE7FF),
    onSecondary = Color(0xFF00201A),
    onSecondaryContainer = Color(0xFFCCF8E8),
    onTertiary = Color(0xFF3D1400),
    onTertiaryContainer = Color(0xFFFFE0D6),
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFFC4C5CE),
    onBackground = Color.White,
    onError = Color(0xFF690005),
    outline = Color(0xFF8E8E93),
    outlineVariant = Color(0xFF48484A),
    inverseSurface = Color.White,
    inverseOnSurface = Color.Black,
    inversePrimary = Color(0xFF7C4DFF),
    surfaceTint = Color(0xFFB39DFF),
    scrim = Color.Black
)

enum class ThemeMode {
    SYSTEM, LIGHT, DARK, AMOLED
}

@Composable
fun VibeYouTubeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when (themeMode) {
        ThemeMode.LIGHT -> LightColorScheme
        ThemeMode.DARK -> DarkColorScheme
        ThemeMode.AMOLED -> AmoledColorScheme
        ThemeMode.SYSTEM -> if (darkTheme) DarkColorScheme else LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}

// Typography
object Typography {
    val headlineLarge = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = -0.5.sp
    )

    val headlineMedium = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = -0.25.sp
    )

    val headlineSmall = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    )

    val titleLarge = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    )

    val titleMedium = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp
    )

    val titleSmall = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )

    val bodyLarge = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    )

    val bodyMedium = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )

    val bodySmall = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )

    val labelLarge = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )

    val labelMedium = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )

    val labelSmall = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp
    )
}

// Shapes
object Shapes {
    val small = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
    val medium = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
    val large = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
    val extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(32.dp)
}

// Helper to get colors in composables
@Composable
fun rememberThemeMode(): androidx.compose.runtime.MutableState<ThemeMode> {
    return remember { mutableStateOf(ThemeMode.SYSTEM) }
}