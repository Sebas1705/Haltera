package es.sebas1705.haltera.core.ui.theme

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * True when the user asked the system to reduce motion (Android "Remove animations", iOS "Reduce Motion").
 * [AppTheme] provides it; decorative motion checks it and falls back to a still, instant change.
 */
val LocalReduceMotion = staticCompositionLocalOf { false }

/**
 * Reads the platform's reduce-motion setting and keeps it up to date while it is composed. Android: the
 * animator duration scale is 0 ("Remove animations"). iOS: `UIAccessibilityIsReduceMotionEnabled`.
 */
@Composable
expect fun rememberSystemReduceMotion(): Boolean

/** Android's animator duration scale of 0 ("Remove animations") means reduce motion; an unreadable scale does not. */
internal fun isReduceMotion(animatorDurationScale: Float?): Boolean = animatorDurationScale == 0f

/** The spec for a visual change: [normal] usually, an instant [snap] when motion is reduced. */
fun <T> motionSpec(reduceMotion: Boolean, normal: AnimationSpec<T>): AnimationSpec<T> =
    if (reduceMotion) snap() else normal

/** [motionSpec] with the spec of the current [LocalReduceMotion]. */
@Composable
fun <T> rememberMotionSpec(normal: AnimationSpec<T>): AnimationSpec<T> =
    motionSpec(LocalReduceMotion.current, normal)
