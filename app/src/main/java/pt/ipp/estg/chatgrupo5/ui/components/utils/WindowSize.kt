package pt.ipp.estg.chatgrupo5.ui.components.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration

@Composable
fun rememberWindowSize(): WindowSize {
    val configuration = LocalConfiguration.current
    return when {
        configuration.screenWidthDp >= 840 -> WindowSize.Expanded  // Tablet modo horizontal
        configuration.screenWidthDp >= 600 -> WindowSize.Medium    // Tablet modo vertical
        else -> WindowSize.Compact //telemoveis
    }
}

enum class WindowSize {
    Compact,
    Medium,
    Expanded
}