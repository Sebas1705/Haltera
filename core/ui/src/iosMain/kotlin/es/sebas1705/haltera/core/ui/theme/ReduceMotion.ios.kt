package es.sebas1705.haltera.core.ui.theme

import androidx.compose.runtime.Composable
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled

@Composable
actual fun rememberSystemReduceMotion(): Boolean = UIAccessibilityIsReduceMotionEnabled()
