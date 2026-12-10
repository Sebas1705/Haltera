package es.sebas1705.haltera.feature.session.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import es.sebas1705.haltera.core.ui.theme.DarkBrandColors
import es.sebas1705.haltera.core.ui.theme.HalteraTheme
import es.sebas1705.haltera.core.ui.theme.Spacing
import es.sebas1705.haltera.core.ui.theme.tabularFigures
import es.sebas1705.haltera.feature.session.resources.Res
import es.sebas1705.haltera.feature.session.resources.session_get_ready
import es.sebas1705.haltera.feature.session.resources.session_rest
import es.sebas1705.haltera.feature.session.resources.session_rest_minus
import es.sebas1705.haltera.feature.session.resources.session_rest_plus
import es.sebas1705.haltera.feature.session.resources.session_skip
import es.sebas1705.haltera.feature.session.resources.session_stop
import es.sebas1705.haltera.feature.session.resources.session_work
import es.sebas1705.haltera.feature.session.timer.TimerMath
import es.sebas1705.haltera.feature.session.timer.TimerPhase
import es.sebas1705.haltera.feature.session.timer.TimerSnapshot
import org.jetbrains.compose.resources.stringResource

private const val REST_STEP_S = 15

/** Rest / timed-set banner rendered from absolute instants: `endsAt − now`. Hidden when idle. */
@Composable
internal fun RestBanner(
    timer: TimerSnapshot,
    now: Long,
    onAdjust: (Int) -> Unit,
    onSkip: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val phase = TimerMath.phase(timer, now)
    if (phase == TimerPhase.IDLE) return
    val remaining = TimerMath.formatSeconds(TimerMath.remainingSeconds(timer, now))
    val colors = bannerColors()
    // Graphite with iron orange only on the progress and the main action (design study H5): a solid orange band
    // covered a tenth of the screen for every rest.
    Surface(modifier = modifier.fillMaxWidth(), color = colors.container, contentColor = colors.content) {
        Column(Modifier.navigationBarsPadding().padding(horizontal = Spacing.md, vertical = Spacing.xs)) {
            if (phase == TimerPhase.REST) {
                LinearProgressIndicator(
                    progress = { TimerMath.restFraction(timer, now) },
                    modifier = Modifier.fillMaxWidth(),
                    color = HalteraTheme.colors.accent,
                    trackColor = colors.content.copy(alpha = TRACK_ALPHA),
                )
            }
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite }) {
                    val title = when (phase) {
                        TimerPhase.COUNTDOWN -> Res.string.session_get_ready
                        TimerPhase.WORK -> Res.string.session_work
                        else -> Res.string.session_rest
                    }
                    Text(
                        stringResource(title),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.content.copy(alpha = LABEL_ALPHA),
                        maxLines = 1,
                    )
                    Text(remaining, style = MaterialTheme.typography.headlineMedium.tabularFigures())
                }
                RestActions(phase, colors.content, onAdjust, onSkip, onStop)
            }
        }
    }
}

/** −15 s, +15 s and Skip while resting; Stop during a countdown or a timed set. */
@Composable
private fun RestActions(
    phase: TimerPhase,
    content: Color,
    onAdjust: (Int) -> Unit,
    onSkip: () -> Unit,
    onStop: () -> Unit,
) {
    val tonal = ButtonDefaults.filledTonalButtonColors(
        containerColor = content.copy(alpha = TONAL_ALPHA),
        contentColor = content
    )
    val solid = ButtonDefaults.buttonColors(
        containerColor = HalteraTheme.colors.accent,
        contentColor = HalteraTheme.colors.onAccent,
    )
    // Three buttons with the default 24 dp padding leave the title too little room on a 360 dp phone.
    val padding = PaddingValues(horizontal = Spacing.sm)
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        when (phase) {
            TimerPhase.REST -> {
                FilledTonalButton(
                    onClick = { onAdjust(-REST_STEP_S) },
                    colors = tonal,
                    contentPadding = padding,
                ) { Text(stringResource(Res.string.session_rest_minus)) }
                FilledTonalButton(
                    onClick = { onAdjust(REST_STEP_S) },
                    colors = tonal,
                    contentPadding = padding,
                ) { Text(stringResource(Res.string.session_rest_plus)) }
                Button(onClick = onSkip, colors = solid, contentPadding = padding) {
                    Text(stringResource(Res.string.session_skip))
                }
            }
            else -> Button(
                onClick = onStop,
                colors = solid
            ) { Text(stringResource(Res.string.session_stop)) }
        }
    }
}

private class BannerColors(val container: Color, val content: Color)

/**
 * Graphite with chalk text in both themes. In dark the cards are already graphite, so the banner takes the
 * highest container step to stay apart from them.
 */
@Composable
private fun bannerColors(): BannerColors {
    val brand = HalteraTheme.colors
    val container = if (brand.surface == brand.graphite) brand.surfaceContainerHighest else brand.graphite
    return BannerColors(container, DarkBrandColors.onSurface)
}

private const val TRACK_ALPHA = 0.2f
private const val LABEL_ALPHA = 0.8f
private const val TONAL_ALPHA = 0.14f
