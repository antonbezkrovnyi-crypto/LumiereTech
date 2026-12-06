package ua.lumieretech.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = Ink,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE4E7F0),
    onPrimaryContainer = Ink,
    secondary = Amber,
    onSecondary = Color(0xFF2A1D00),
    secondaryContainer = AmberSoft,
    onSecondaryContainer = Color(0xFF3D2B00),
    tertiary = AmberDeep,
    onTertiary = Color.White,
    background = Cream,
    onBackground = InkDark,
    surface = Cream,
    onSurface = InkDark,
    surfaceVariant = Color(0xFFEFEAE0),
    onSurfaceVariant = Color(0xFF5B5A57),
    surfaceContainerHighest = Color.White,
    outline = Color(0xFFCFC8B8),
    outlineVariant = Color(0xFFE3DDCF),
)

private val DarkColorScheme = darkColorScheme(
    primary = Amber,
    onPrimary = Color(0xFF2A1D00),
    primaryContainer = Color(0xFF3A4260),
    onPrimaryContainer = Color(0xFFE4E7F0),
    secondary = Amber,
    onSecondary = Color(0xFF2A1D00),
    secondaryContainer = Color(0xFF4A3A12),
    onSecondaryContainer = Color(0xFFFFE2A0),
    tertiary = Color(0xFFFFE2A0),
    onTertiary = Color(0xFF2A1D00),
    background = InkDark,
    onBackground = Color(0xFFF1EDE3),
    surface = InkDark,
    onSurface = Color(0xFFF1EDE3),
    surfaceVariant = Color(0xFF262C3D),
    onSurfaceVariant = Color(0xFFB9B6AE),
    surfaceContainerHighest = Color(0xFF1F2536),
    outline = Color(0xFF4B5163),
    outlineVariant = Color(0xFF30364A),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun LumiereTechTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content,
    )
}