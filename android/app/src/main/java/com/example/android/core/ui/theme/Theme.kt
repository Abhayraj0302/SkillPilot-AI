package com.example.android.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.example.android.core.ui.components.ProvideShimmerProgress

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF191B18),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD2F535),
    onPrimaryContainer = Color(0xFF191B18),
    secondary = Color(0xFFD2F535),
    onSecondary = Color(0xFF191B18),
    secondaryContainer = Color(0xFFE2E6DC),
    onSecondaryContainer = Color(0xFF191B18),
    tertiary = Color(0xFFD2F535),
    onTertiary = Color(0xFF191B18),
    background = Color(0xFFE9ECE3),
    onBackground = Color(0xFF191B18),
    surface = Color(0xFFF7F9F4),
    onSurface = Color(0xFF191B18),
    surfaceVariant = Color(0xFFE2E6DC),
    onSurfaceVariant = Color(0xFF5B5F56),
    outline = Color(0xFFDCE0D5),
    outlineVariant = Color(0xFFDCE0D5)
)

val MaterialTheme.skillPilotColors: SkillPilotExtendedColors
    @Composable
    @ReadOnlyComposable
    get() = LocalSkillPilotExtendedColors.current

@Composable
fun SkillPilotTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalSkillPilotExtendedColors provides LightExtendedColors) {
        ProvideShimmerProgress {
            MaterialTheme(
                colorScheme = LightColorScheme,
                typography = Typography,
                shapes = Shapes,
                content = content
            )
        }
    }
}
