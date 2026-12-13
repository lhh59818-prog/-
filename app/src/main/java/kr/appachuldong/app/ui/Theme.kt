package kr.appachuldong.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Orange = Color(0xFFFF7A1A)
val Navy = Color(0xFF1F2A44)
val Cream = Color(0xFFFFFBF5)
val Peach = Color(0xFFFFE3C2)

private val scheme = lightColorScheme(
    primary = Orange,
    onPrimary = Color.White,
    primaryContainer = Peach,
    onPrimaryContainer = Navy,
    secondary = Navy,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3E8F4),
    onSecondaryContainer = Navy,
    background = Cream,
    onBackground = Navy,
    surface = Cream,
    onSurface = Navy,
    surfaceVariant = Color(0xFFF4ECE2),
    onSurfaceVariant = Color(0xFF5A5F6E),
    surfaceContainer = Color(0xFFFFF3E6),
    surfaceContainerHigh = Color(0xFFFFEEDC),
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}
