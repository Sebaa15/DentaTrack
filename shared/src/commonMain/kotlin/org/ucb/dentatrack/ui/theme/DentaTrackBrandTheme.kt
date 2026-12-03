package org.ucb.dentatrack.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import edu.ucb.ds.theme.ThemeMode

@Composable
fun DentaTrackBrandTheme(
    mode: ThemeMode,
    content: @Composable () -> Unit
) {
    val useExistingColors =
        mode == ThemeMode.DARK ||
                mode == ThemeMode.HIGH_CONTRAST ||
                (mode == ThemeMode.SYSTEM && isSystemInDarkTheme())

    val original = MaterialTheme.colorScheme

    val colors = if (useExistingColors) {
        original
    } else {
        original.copy(
            primary = Color(0xFF1B6B5B),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFE8F3EE),
            onPrimaryContainer = Color(0xFF155747),
            background = Color(0xFFF7F5F0),
            onBackground = Color(0xFF2D3640),
            surface = Color.White,
            onSurface = Color(0xFF2D3640),
            surfaceVariant = Color(0xFFE8F3EE),
            onSurfaceVariant = Color(0xFF60756E),
            inverseSurface = Color(0xFF2D3640),
            inverseOnSurface = Color.White,
            outline = Color(0xFF91A99F),
            outlineVariant = Color(0xFFDCE6E0),
            error = Color(0xFFE76A4B)
        )
    }

    MaterialTheme(
        colorScheme = colors,
        typography = MaterialTheme.typography,
        shapes = MaterialTheme.shapes,
        content = content
    )
}