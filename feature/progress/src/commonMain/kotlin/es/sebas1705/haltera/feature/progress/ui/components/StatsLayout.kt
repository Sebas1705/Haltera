package es.sebas1705.haltera.feature.progress.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridScope
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import es.sebas1705.haltera.core.ui.components.AppFilterChip
import es.sebas1705.haltera.core.ui.adaptive.WideContentMaxWidth
import es.sebas1705.haltera.core.ui.adaptive.centeredContent
import es.sebas1705.haltera.core.ui.components.SectionCard
import es.sebas1705.haltera.core.ui.components.StatCard
import es.sebas1705.haltera.core.ui.theme.Spacing
import es.sebas1705.haltera.core.units.Numbers
import es.sebas1705.haltera.domain.usecases.stats.Comparison
import es.sebas1705.haltera.domain.usecases.stats.Metric
import es.sebas1705.haltera.domain.usecases.stats.StatsPeriod
import es.sebas1705.haltera.feature.progress.resources.*
import org.jetbrains.compose.resources.stringResource

/** Cards narrower than this share a row: one column on phones, two or more on tablets. */
private val MIN_COLUMN_WIDTH = 340.dp

/**
 * The scrolling body of a statistics tab: a staggered grid of cards that becomes two columns on wide
 * screens. Its width is capped at [WideContentMaxWidth] and centred, so charts do not stretch on tablets.
 * Use [fullWidth] for headers and wide content.
 */
@Composable
internal fun StatsGrid(modifier: Modifier = Modifier, content: LazyStaggeredGridScope.() -> Unit) {
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(MIN_COLUMN_WIDTH),
        modifier = modifier.fillMaxHeight().centeredContent(WideContentMaxWidth),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalItemSpacing = 12.dp,
        content = content,
    )
}

internal fun LazyStaggeredGridScope.fullWidth(key: String, content: @Composable () -> Unit) =
    item(key = key, span = StaggeredGridItemSpan.FullLine) { content() }

/** A titled [SectionCard] with an optional ⓘ for [metric] and a [subtitle] line. */
@Composable
internal fun MetricSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    metric: Metric? = null,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    SectionCard(
        title = title,
        modifier = modifier,
        subtitle = subtitle,
        action = metric?.let { { MetricInfoButton(it, label = title) } },
        content = content,
    )
}

/** Period chips (4 weeks / 3 months / 12 months / all). */
@Composable
internal fun PeriodSelector(selected: StatsPeriod, onSelect: (StatsPeriod) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatsPeriod.entries.forEach { period ->
            AppFilterChip(
                selected = period == selected,
                onClick = { onSelect(period) },
                label = { Text(periodLabel(period)) },
            )
        }
    }
}

@Composable
internal fun periodLabel(period: StatsPeriod): String = stringResource(
    when (period) {
        StatsPeriod.FOUR_WEEKS -> Res.string.progress_period_4w
        StatsPeriod.THREE_MONTHS -> Res.string.progress_period_3m
        StatsPeriod.TWELVE_MONTHS -> Res.string.progress_period_12m
        StatsPeriod.ALL -> Res.string.progress_period_all
    },
)

/**
 * Tiles in rows of two on phones and three on wider screens. With [metrics] the section gets one "How is it
 * calculated?" ⓘ above the tiles that explains all of them.
 */
@Composable
internal fun TileGrid(
    tiles: List<@Composable (Modifier) -> Unit>,
    modifier: Modifier = Modifier,
    metrics: List<Metric> = emptyList(),
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        // Fewer tiles than columns share the whole row instead of leaving empty cells (N5).
        val columns = (if (maxWidth < 560.dp) 2 else 3).coerceAtMost(tiles.size.coerceAtLeast(1))
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            tiles.chunked(columns).forEach { row ->
                EqualHeightRow(row, columns)
            }
            // One "How is it calculated?" for the whole grid; tapping a tile explains that tile (H6).
            if (metrics.isNotEmpty()) SectionInfoButton(metrics)
        }
    }
}

/**
 * A comparison tile: a core [StatCard] with [title], the [value] and, when there is a comparison period, the change
 * as "▲ +3 (+20 %)" in a neutral colour (a change is described, not judged). Tapping it opens the explanation of
 * [metric].
 */
@Composable
internal fun ComparisonTile(
    title: String,
    value: String,
    comparison: Comparison?,
    formatDelta: (Double) -> String,
    metric: Metric,
    modifier: Modifier = Modifier,
    footnote: String? = null,
    /** Shown when there is neither a change nor a [footnote]; "No previous period" by default. */
    noComparison: String? = null,
) {
    val change = comparison?.let { changeText(it, formatDelta) } ?: footnote
    var info by remember { mutableStateOf(false) }
    StatCard(
        label = title,
        value = value,
        modifier = modifier,
        supporting = change ?: noComparison ?: stringResource(Res.string.progress_change_none),
        onClick = { info = true },
    )
    if (info) MetricInfoDialog(metric) { info = false }
}

/** "▲ +2.5 kg (+4 %)", "▼ −1 (−10 %)", "= no change" or "▲ +3 (new)" when the previous value was 0. */
@Composable
internal fun changeText(comparison: Comparison, formatDelta: (Double) -> String): String? {
    val delta = comparison.delta ?: return null
    val percent = comparison.percent
    return when (comparison.direction) {
        Comparison.Direction.NONE -> null
        Comparison.Direction.SAME -> stringResource(Res.string.progress_change_same)
        else -> {
            val arrow = if (comparison.direction == Comparison.Direction.UP) "▲" else "▼"
            val amount = signed(delta, formatDelta)
            if (percent == null) {
                stringResource(Res.string.progress_change_from_zero, arrow, amount)
            } else {
                stringResource(Res.string.progress_change_value, arrow, amount, signedPercent(percent))
            }
        }
    }
}

/** "+2.5 kg" / "−2.5 kg". */
internal fun signed(value: Double, format: (Double) -> String): String =
    (if (value > 0) "+" else if (value < 0) "−" else "") + format(kotlin.math.abs(value))

internal fun signedPercent(percent: Double): String = signed(percent) { Numbers.percent(it) }

/**
 * One row of [TileGrid]: [columns] equal cells, every tile as tall as the tallest one so a wrapped label does not
 * leave a step. The tiles are measured once to find that height and composed again at it (intrinsic measurements
 * do not work with auto-sized text).
 */
@Composable
private fun EqualHeightRow(row: List<@Composable (Modifier) -> Unit>, columns: Int) {
    SubcomposeLayout(Modifier.fillMaxWidth()) { constraints ->
        val gap = Spacing.sm.roundToPx()
        val cellWidth = ((constraints.maxWidth - gap * (columns - 1)) / columns).coerceAtLeast(0)
        val cell = Constraints(minWidth = cellWidth, maxWidth = cellWidth)
        val height = subcompose(RowSlot.PROBE) { row.forEach { tile -> Box { tile(Modifier.fillMaxWidth()) } } }
            .maxOfOrNull { it.measure(cell).height } ?: 0
        val placeables = subcompose(RowSlot.CONTENT) {
            row.forEach { tile -> Box(propagateMinConstraints = true) { tile(Modifier.fillMaxSize()) } }
        }.map { it.measure(Constraints.fixed(cellWidth, height)) }
        layout(constraints.maxWidth, height) {
            placeables.forEachIndexed { index, placeable -> placeable.placeRelative(index * (cellWidth + gap), 0) }
        }
    }
}

private enum class RowSlot { PROBE, CONTENT }
