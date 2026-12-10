package es.sebas1705.haltera.feature.session.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import es.sebas1705.haltera.core.ui.adaptive.centeredContent
import es.sebas1705.haltera.core.ui.components.AppCard
import es.sebas1705.haltera.core.ui.components.PrBadge
import es.sebas1705.haltera.core.ui.theme.HalteraTheme
import es.sebas1705.haltera.core.ui.theme.tabularFigures
import es.sebas1705.haltera.core.units.WeightUnit
import es.sebas1705.haltera.domain.usecases.session.Trend
import es.sebas1705.haltera.domain.usecases.stats.RecordKind
import es.sebas1705.haltera.feature.session.load.LoadDetail
import es.sebas1705.haltera.feature.session.resources.Res
import es.sebas1705.haltera.feature.session.resources.session_record_heaviest
import es.sebas1705.haltera.feature.session.resources.session_record_one_rm
import es.sebas1705.haltera.feature.session.resources.session_record_reps
import es.sebas1705.haltera.feature.session.resources.session_record_volume
import es.sebas1705.haltera.feature.session.resources.session_summary_compare_title
import es.sebas1705.haltera.feature.session.resources.session_summary_done
import es.sebas1705.haltera.feature.session.resources.session_summary_duration
import es.sebas1705.haltera.feature.session.resources.session_summary_improved
import es.sebas1705.haltera.feature.session.resources.session_summary_improved_value
import es.sebas1705.haltera.feature.session.resources.session_summary_increase_line
import es.sebas1705.haltera.feature.session.resources.session_summary_increases
import es.sebas1705.haltera.feature.session.resources.session_summary_no_records
import es.sebas1705.haltera.feature.session.resources.session_summary_records
import es.sebas1705.haltera.feature.session.resources.session_summary_sets
import es.sebas1705.haltera.feature.session.resources.session_summary_title
import es.sebas1705.haltera.feature.session.resources.session_trend_better
import es.sebas1705.haltera.feature.session.resources.session_trend_first
import es.sebas1705.haltera.feature.session.resources.session_trend_lower
import es.sebas1705.haltera.feature.session.resources.session_trend_same
import es.sebas1705.haltera.feature.session.timer.TimerMath
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Finish summary: duration, sets, how many exercises improved, each exercise against the last time (best set then
 * → today), new PRs and progression increases earned. No volume: it stays in the Progress statistics.
 */
@Composable
internal fun SummaryView(summary: FinishSummary, unit: WeightUnit, onDone: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().centeredContent().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(Res.string.session_summary_title), style = MaterialTheme.typography.headlineMedium)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Metric(
                Res.string.session_summary_duration,
                TimerMath.formatElapsed(summary.durationMs),
                Modifier.weight(1f)
            )
            Metric(Res.string.session_summary_sets, summary.completedSets.toString(), Modifier.weight(1f))
            Metric(
                Res.string.session_summary_improved,
                if (summary.compared == 0) {
                    "—"
                } else {
                    stringResource(Res.string.session_summary_improved_value, summary.improved, summary.compared)
                },
                Modifier.weight(1f),
            )
        }
        if (summary.comparisons.isNotEmpty()) {
            Text(stringResource(Res.string.session_summary_compare_title), style = MaterialTheme.typography.titleMedium)
            summary.comparisons.forEach { ComparisonRow(it, unit) }
        }
        Text(stringResource(Res.string.session_summary_records), style = MaterialTheme.typography.titleMedium)
        if (summary.records.isEmpty()) {
            Text(stringResource(Res.string.session_summary_no_records), style = MaterialTheme.typography.bodyMedium)
        }
        summary.records.forEach { RecordRow(it) }
        if (summary.increases.isNotEmpty()) {
            Text(stringResource(Res.string.session_summary_increases), style = MaterialTheme.typography.titleMedium)
            summary.increases.forEach { line ->
                val detail = if (line.plate) LoadDetail.encode(LoadDetail.MachinePlate) else null
                Text(
                    "↑ ${line.name.fullTitle()}: " + stringResource(
                        Res.string.session_summary_increase_line,
                        loadText(line.fromGrams, detail, line.loadType, unit),
                        loadText(line.toGrams, detail, line.loadType, unit),
                    ),
                    style = MaterialTheme.typography.bodyLarge.tabularFigures(),
                    color = HalteraTheme.colors.prGold,
                )
            }
        }
        Button(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth()
        ) { Text(stringResource(Res.string.session_summary_done)) }
    }
}

@Composable
private fun Metric(label: StringResource, value: String, modifier: Modifier = Modifier) {
    AppCard(modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(stringResource(label), style = MaterialTheme.typography.labelMedium)
            Text(value, style = MaterialTheme.typography.titleLarge.tabularFigures())
        }
    }
}

/** "Chest Fly · Dumbbell", then "12 kg × 10 → 14 kg × 8" and the verdict ("Better", "Same", "Lower", "First time"). */
@Composable
private fun ComparisonRow(line: ComparisonLine, unit: WeightUnit) {
    val comparison = line.comparison
    val today = setValuesText(comparison.current, line.trackingType, line.loadType, unit)
    val values = comparison.previous?.let { before ->
        stringResource(
            Res.string.session_summary_increase_line,
            setValuesText(before, line.trackingType, line.loadType, unit),
            today,
        )
    } ?: today
    val verdict = when (comparison.trend) {
        Trend.BETTER -> Res.string.session_trend_better
        Trend.SAME -> Res.string.session_trend_same
        Trend.LOWER -> Res.string.session_trend_lower
        Trend.FIRST_TIME -> Res.string.session_trend_first
        Trend.UNCOMPARABLE -> null
    }
    Column {
        Text(line.name.fullTitle(), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(values, style = MaterialTheme.typography.bodyMedium.tabularFigures())
            verdict?.let {
                Text(
                    stringResource(it),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (comparison.trend == Trend.BETTER) {
                        HalteraTheme.colors.success
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

private fun recordLabel(kind: RecordKind): StringResource = when (kind) {
    RecordKind.HEAVIEST_LOAD -> Res.string.session_record_heaviest
    RecordKind.ESTIMATED_ONE_RM -> Res.string.session_record_one_rm
    RecordKind.MOST_REPS -> Res.string.session_record_reps
    RecordKind.SESSION_VOLUME -> Res.string.session_record_volume
}

@Composable
private fun RecordRow(line: RecordLine) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(line.name.fullTitle(), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            PrBadge()
        }
        Text(
            line.kinds.sortedBy { it.ordinal }.map { stringResource(recordLabel(it)) }.joinToString(" · "),
            style = MaterialTheme.typography.bodyMedium,
            color = HalteraTheme.colors.prGold,
        )
    }
}
