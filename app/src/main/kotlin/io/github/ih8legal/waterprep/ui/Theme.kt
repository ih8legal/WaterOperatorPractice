package io.github.ih8legal.waterprep.ui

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

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val context = LocalContext.current
    val colors =
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
                if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            dark -> darkColorScheme(primary = Color(0xFF86D0EE), secondary = Color(0xFFB4CAD5))
            else -> lightColorScheme(primary = Color(0xFF0B5C7A), secondary = Color(0xFF4D616B))
        }
    MaterialTheme(colorScheme = colors, content = content)
}

/** Right answers are green whatever the phone's own colors are. */
@Composable
fun rightContainer() = if (isSystemInDarkTheme()) Color(0xFF1E4D2B) else Color(0xFFCDEFD3)

@Composable
fun onRightContainer() = if (isSystemInDarkTheme()) Color(0xFFCDEFD3) else Color(0xFF0B3818)
