package es.sebas1705.haltera.feature.session.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import es.sebas1705.haltera.core.datastore.UserSettings
import es.sebas1705.haltera.core.units.WeightUnit
import es.sebas1705.haltera.core.units.Weights
import es.sebas1705.haltera.core.ui.theme.HalteraTheme
import es.sebas1705.haltera.core.ui.theme.Spacing
import es.sebas1705.haltera.core.ui.theme.tabularFigures
import es.sebas1705.haltera.data.models.LoadType
import es.sebas1705.haltera.data.models.SetKind
import es.sebas1705.haltera.data.models.SetLog
import es.sebas1705.haltera.data.models.TrackingType
import es.sebas1705.haltera.domain.usecases.progression.Suggestion
import es.sebas1705.haltera.feature.session.load.Prefill
import es.sebas1705.haltera.feature.session.load.isMachinePlate
import es.sebas1705.haltera.feature.session.resources.Res
import es.sebas1705.haltera.feature.session.resources.session_band_level
import es.sebas1705.haltera.feature.session.resources.session_bodyweight
import es.sebas1705.haltera.feature.session.resources.session_edit_set
import es.sebas1705.haltera.feature.session.resources.session_increase_marker
import es.sebas1705.haltera.feature.session.resources.session_no_load
import es.sebas1705.haltera.feature.session.resources.session_plate_number
import es.sebas1705.haltera.feature.session.resources.session_previous_description
import es.sebas1705.haltera.feature.session.resources.session_previous_none
import es.sebas1705.haltera.feature.session.resources.session_set_complete
import es.sebas1705.haltera.feature.session.resources.session_set_start_timer
import es.sebas1705.haltera.feature.session.resources.session_table_band
import es.sebas1705.haltera.feature.session.resources.session_table_meters
import es.sebas1705.haltera.feature.session.resources.session_table_previous
import es.sebas1705.haltera.feature.session.resources.session_table_reps
import es.sebas1705.haltera.feature.session.resources.session_table_seconds
import es.sebas1705.haltera.feature.session.resources.session_table_set
import es.sebas1705.haltera.feature.session.resources.session_warmup_complete
import org.jetbrains.compose.resources.stringResource

/** A value column of the set table, in the order they are shown. */
private enum class ValueColumn(val width: Dp) {
    LOAD(76.dp), DISTANCE(64.dp), DURATION(56.dp), REPS(48.dp),
}

private val NumberWidth = 36.dp
private val TouchTarget = 48.dp
private val RowHeight = 52.dp

/** Half the gap between two rows, so consecutive done rows read as separate rows. */
private val RowGap = 1.dp

private fun columnsOf(trackingType: TrackingType, loadType: LoadType): List<ValueColumn> = buildList {
    if (Prefill.tracksLoad(trackingType, loadType)) add(ValueColumn.LOAD)
    if (trackingType.tracksDistance) add(ValueColumn.DISTANCE)
    if (trackingType.tracksDuration) add(ValueColumn.DURATION)
    if (trackingType.tracksReps) add(ValueColumn.REPS)
}

/**
 * The sets of an exercise as a table (design study H5): number, what was done last time, the values in large
 * tabular figures and the done check. A done row also gets a soft green fill, so it is told apart without
 * relying on the check's colour alone. Tapping the values opens the set editor.
 */
@Composable
internal fun SetTable(card: ExerciseCard, editable: Boolean, settings: UserSettings, actions: CardActions) {
    val columns = columnsOf(card.trackingType, card.loadType)
    // Timed sets have a start button before the check; done rows keep its room so the columns stay aligned.
    val timed = editable && card.trackingType == TrackingType.TIME
    HeaderRow(columns, card.loadType, settings.unit, timed)
    card.sets.forEachIndexed { index, set ->
        SetTableRow(
            card = card,
            set = set,
            number = workingNumber(card.sets, index),
            previous = card.previous.getOrNull(index),
            columns = columns,
            timed = timed,
            editable = editable,
            settings = settings,
            actions = actions,
        )
    }
}

@Composable
private fun HeaderRow(columns: List<ValueColumn>, loadType: LoadType, unit: WeightUnit, timed: Boolean) {
    val style = MaterialTheme.typography.labelMedium
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    // The table is read row by row (each row describes itself), so the headers are not announced on their own.
    Row(
        Modifier.fillMaxWidth().padding(
            start = Spacing.md,
            end = Spacing.xs,
            top = Spacing.xxs
        ).clearAndSetSemantics {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(Res.string.session_table_set),
            Modifier.width(NumberWidth),
            style = style,
            color = color,
            maxLines = 1
        )
        Text(
            stringResource(Res.string.session_table_previous),
            Modifier.weight(1f).padding(horizontal = Spacing.xs),
            style = style,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        columns.forEach { column ->
            Text(
                headerLabel(column, loadType, unit),
                Modifier.width(column.width),
                style = style,
                color = color,
                textAlign = TextAlign.End,
                maxLines = 1,
            )
        }
        if (timed) Spacer(Modifier.width(TouchTarget))
        Spacer(Modifier.width(TouchTarget))
    }
}

@Composable
private fun headerLabel(column: ValueColumn, loadType: LoadType, unit: WeightUnit): String = when (column) {
    ValueColumn.LOAD if loadType == LoadType.BAND -> stringResource(Res.string.session_table_band)
    ValueColumn.LOAD -> unitLabel(unit)
    ValueColumn.DISTANCE -> stringResource(Res.string.session_table_meters)
    ValueColumn.DURATION -> stringResource(Res.string.session_table_seconds)
    ValueColumn.REPS -> stringResource(Res.string.session_table_reps)
}

@Suppress("LongParameterList") // One table row: the set, its neighbours and how to show it.
@Composable
private fun SetTableRow(
    card: ExerciseCard,
    set: SetLog,
    number: Int,
    previous: SetLog?,
    columns: List<ValueColumn>,
    timed: Boolean,
    editable: Boolean,
    settings: UserSettings,
    actions: CardActions,
) {
    val increase = card.suggestion is Suggestion.Increase && set.kind == SetKind.WORKING && !set.completed
    val description = rowDescription(card, set, previous, increase, settings.unit)
    val editLabel = stringResource(Res.string.session_edit_set)
    val fill = if (set.completed) HalteraTheme.colors.success.copy(alpha = DONE_FILL_ALPHA) else Color.Transparent
    Row(
        modifier = Modifier.fillMaxWidth().padding(
            horizontal = Spacing.xs,
            vertical = RowGap
        ).clip(MaterialTheme.shapes.small)
            .background(fill).heightIn(min = RowHeight).padding(start = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Kind markers are neutral: an amber "W" read as a warning (design study H5).
        val markerColor = if (set.kind == SetKind.WORKING) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }
        Text(
            text = kindShort(set.kind) ?: number.toString(),
            style = MaterialTheme.typography.titleSmall.tabularFigures(),
            color = markerColor,
            modifier = Modifier.width(NumberWidth),
        )
        Row(
            modifier = Modifier.weight(1f).heightIn(min = TouchTarget)
                .clickable(enabled = editable, role = Role.Button) { actions.onEditSet(set.id) }
                // One announcement per row instead of each cell: the values with their units, then last time.
                .clearAndSetSemantics {
                    contentDescription = description
                    if (editable) {
                        role = Role.Button
                        onClick(label = editLabel) {
                            actions.onEditSet(set.id)
                            true
                        }
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = previous?.let { compactValues(it, columns, card.loadType, settings.unit) } ?: "—",
                modifier = Modifier.weight(1f).padding(horizontal = Spacing.xs),
                style = MaterialTheme.typography.bodySmall.tabularFigures(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            columns.forEach { column ->
                ValueCell(column, set, card.loadType, settings.unit, increase && column == ValueColumn.LOAD)
            }
        }
        RowEnd(card, set, number, timed, editable, actions)
    }
}

/** What a screen reader says for a row: "60 kg × 8. Previous: 57.5 kg × 8", plus the increase marker. */
@Composable
private fun rowDescription(
    card: ExerciseCard,
    set: SetLog,
    previous: SetLog?,
    increase: Boolean,
    unit: WeightUnit
): String {
    val values = setValuesText(set, card.trackingType, card.loadType, unit, spoken = true)
    val previousSpoken = previous?.let { setValuesText(it, card.trackingType, card.loadType, unit, spoken = true) }
        ?: stringResource(Res.string.session_previous_none)
    val description = "$values. ${stringResource(Res.string.session_previous_description, previousSpoken)}"
    return if (increase) "$description. ${stringResource(Res.string.session_increase_marker)}" else description
}

/** The start button of a timed set (its room kept once done) and the done check. */
@Suppress("LongParameterList") // The row's set and the card's actions.
@Composable
private fun RowEnd(
    card: ExerciseCard,
    set: SetLog,
    number: Int,
    timed: Boolean,
    editable: Boolean,
    actions: CardActions
) {
    if (timed && set.completed) Spacer(Modifier.width(TouchTarget))
    if (timed && !set.completed) {
        IconButton(onClick = { actions.onStartTimed(set.id) }) {
            Icon(Icons.Filled.PlayArrow, contentDescription = stringResource(Res.string.session_set_start_timer))
        }
    }
    // Warm-ups have no working-set number: they are announced as "Warm-up 1 done".
    val doneLabel = if (set.kind == SetKind.WARMUP) {
        stringResource(Res.string.session_warmup_complete, warmupNumber(card.sets, set))
    } else {
        stringResource(Res.string.session_set_complete, number)
    }
    Checkbox(
        checked = set.completed,
        onCheckedChange = if (editable) ({ actions.onToggleSet(set.id) }) else null,
        modifier = Modifier.size(TouchTarget).semantics { contentDescription = doneLabel },
        colors = CheckboxDefaults.colors(
            checkedColor = HalteraTheme.colors.accent,
            checkmarkColor = HalteraTheme.colors.onAccent,
            uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    )
}

@Composable
private fun RowScope.ValueCell(
    column: ValueColumn,
    set: SetLog,
    loadType: LoadType,
    unit: WeightUnit,
    increase: Boolean
) {
    Row(
        Modifier.width(column.width),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = cellText(column, set, loadType, unit),
            style = MaterialTheme.typography.titleLarge.tabularFigures(),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (increase) {
            Text(
                "↑",
                color = HalteraTheme.colors.prGold,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 2.dp),
            )
        }
    }
}

/** One value as shown in its column, without the unit the header already gives: "107.5", "8", "45". */
@Composable
private fun cellText(column: ValueColumn, set: SetLog, loadType: LoadType, unit: WeightUnit): String = when (column) {
    ValueColumn.LOAD -> loadCell(set, loadType, unit)
    ValueColumn.DISTANCE -> (set.distanceM ?: 0).toString()
    ValueColumn.DURATION -> (set.durationS ?: 0).toString()
    ValueColumn.REPS -> (set.reps ?: 0).toString()
}

/** A load in the load column: the number in the user's unit, "BW", "+10", "#5" (machine plate) or a band level. */
@Composable
private fun loadCell(set: SetLog, loadType: LoadType, unit: WeightUnit): String {
    val grams = set.loadGrams
    return when {
        loadType == LoadType.BODYWEIGHT && (grams == null || grams == 0L) -> stringResource(
            Res.string.session_bodyweight
        )
        grams == null -> stringResource(Res.string.session_no_load)
        loadType == LoadType.BAND -> grams.toString()
        loadType == LoadType.MACHINE && isMachinePlate(set.loadDetail) -> stringResource(
            Res.string.session_plate_number,
            grams.toInt()
        )
        loadType == LoadType.BODYWEIGHT && grams > 0 -> "+${Weights.format(grams, unit)}"
        loadType == LoadType.BODYWEIGHT -> "−${Weights.format(-grams, unit)}"
        else -> Weights.format(grams, unit)
    }
}

/** Last time's set in the "previous" column: "105 × 8", "45", "1000 · 300". */
@Composable
private fun compactValues(set: SetLog, columns: List<ValueColumn>, loadType: LoadType, unit: WeightUnit): String {
    val main = columns.filter { it != ValueColumn.REPS }.map { column ->
        if (column == ValueColumn.LOAD && loadType == LoadType.BAND) {
            stringResource(Res.string.session_band_level, (set.loadGrams ?: 0L).toInt())
        } else {
            cellText(column, set, loadType, unit)
        }
    }.joinToString(" · ")
    val reps = if (ValueColumn.REPS in columns) (set.reps ?: 0).toString() else null
    return when {
        reps == null -> main
        main.isEmpty() -> "× $reps"
        else -> "$main × $reps"
    }
}

/** 1-based number among the working-type sets (warm-ups show "W" instead). */
private fun workingNumber(sets: List<SetLog>, index: Int): Int =
    sets.take(index + 1).count { it.kind != SetKind.WARMUP }

/** 1-based number of [set] among the warm-ups of [sets]. */
private fun warmupNumber(sets: List<SetLog>, set: SetLog): Int {
    val index = sets.indexOfFirst { it === set }.takeIf { it >= 0 } ?: sets.indexOf(set)
    return sets.take(index + 1).count { it.kind == SetKind.WARMUP }.coerceAtLeast(1)
}

/** The soft green behind a done row: visible in both themes, quiet enough to keep the numbers readable. */
private const val DONE_FILL_ALPHA = 0.12f
