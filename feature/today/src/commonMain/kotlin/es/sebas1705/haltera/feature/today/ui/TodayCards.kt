package es.sebas1705.haltera.feature.today.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import es.sebas1705.haltera.core.ui.components.AppCard
import es.sebas1705.haltera.core.ui.components.AppTextButton
import es.sebas1705.haltera.core.ui.components.appCardColors
import es.sebas1705.haltera.core.ui.theme.HalteraTheme
import es.sebas1705.haltera.core.ui.theme.Spacing
import es.sebas1705.haltera.core.ui.theme.tabularFigures
import es.sebas1705.haltera.core.units.WeightUnit
import es.sebas1705.haltera.core.units.Weights
import es.sebas1705.haltera.data.models.BodyWeightEntry
import es.sebas1705.haltera.feature.today.resources.Res
import es.sebas1705.haltera.feature.today.resources.today_body_weight_none
import es.sebas1705.haltera.feature.today.resources.today_body_weight_title
import es.sebas1705.haltera.feature.today.resources.today_day_of
import es.sebas1705.haltera.feature.today.resources.today_flexible
import es.sebas1705.haltera.feature.today.resources.today_free_session
import es.sebas1705.haltera.feature.today.resources.today_free_session_name
import es.sebas1705.haltera.feature.today.resources.today_log_weight
import es.sebas1705.haltera.feature.today.resources.today_no_exercises
import es.sebas1705.haltera.feature.today.resources.today_no_routine_message
import es.sebas1705.haltera.feature.today.resources.today_no_routine_title
import es.sebas1705.haltera.feature.today.resources.today_no_training_days
import es.sebas1705.haltera.feature.today.resources.today_rest_hint
import es.sebas1705.haltera.feature.today.resources.today_rest_week
import es.sebas1705.haltera.feature.today.resources.today_rest_week_info
import es.sebas1705.haltera.feature.today.resources.today_rest_week_none
import es.sebas1705.haltera.feature.today.resources.today_rest_week_other_training
import es.sebas1705.haltera.feature.today.resources.today_rest_week_over
import es.sebas1705.haltera.feature.today.resources.today_rest_week_unplanned
import es.sebas1705.haltera.feature.today.resources.today_resume_action
import es.sebas1705.haltera.feature.today.resources.today_resume_elapsed
import es.sebas1705.haltera.feature.today.resources.today_resume_started
import es.sebas1705.haltera.feature.today.resources.today_months_short
import es.sebas1705.haltera.feature.today.resources.today_log_past_date_value
import es.sebas1705.haltera.feature.today.resources.today_resume_title
import es.sebas1705.haltera.feature.today.resources.today_start
import es.sebas1705.haltera.feature.today.resources.today_train_other_day
import es.sebas1705.haltera.feature.today.resources.today_trained
import es.sebas1705.haltera.feature.today.resources.today_unknown_exercise
import es.sebas1705.haltera.feature.today.resources.today_week_sessions
import es.sebas1705.haltera.feature.today.resources.today_week_sets
import es.sebas1705.haltera.feature.today.resources.today_week_title
import es.sebas1705.haltera.feature.today.resources.today_weight_value
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringArrayResource
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val ELAPSED_TICK_MS = 1_000L

/**
 * A session left open this long is no longer being trained: the card says when it started instead of counting
 * hours. Same threshold as the session screen opening it in log mode.
 */
internal const val STALE_SESSION_AFTER_MS = 12 * 60 * 60 * 1_000L

/** "Elapsed 23:41" while training; "Started 3 Nov 2026 · 18:22" for a session left open. */
@OptIn(ExperimentalTime::class)
@Composable
private fun resumeTimeText(startedAt: Long, now: Long): String {
    if (now - startedAt < STALE_SESSION_AFTER_MS) {
        return stringResource(Res.string.today_resume_elapsed, formatElapsed(now - startedAt))
    }
    val at = Instant.fromEpochMilliseconds(startedAt).toLocalDateTime(TimeZone.currentSystemDefault())
    val month = stringArrayResource(Res.array.today_months_short).getOrElse(at.month.ordinal) { "" }
    val date = stringResource(Res.string.today_log_past_date_value, at.day, month, at.year)
    val time = "${at.hour.toString().padStart(2, '0')}:${at.minute.toString().padStart(2, '0')}"
    return stringResource(Res.string.today_resume_started, date, time)
}

@OptIn(ExperimentalTime::class)
@Composable
internal fun ResumeCard(session: InProgressUi, onResume: () -> Unit, modifier: Modifier = Modifier) {
    val now by produceState(Clock.System.now().toEpochMilliseconds(), session.startedAt) {
        while (true) {
            value = Clock.System.now().toEpochMilliseconds()
            delay(ELAPSED_TICK_MS)
        }
    }
    AppCard(
        onClick = onResume,
        modifier = modifier.fillMaxWidth(),
        colors = appCardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(stringResource(Res.string.today_resume_title), style = MaterialTheme.typography.labelLarge)
            Text(
                session.dayName ?: stringResource(Res.string.today_free_session_name),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                resumeTimeText(session.startedAt, now),
                style = MaterialTheme.typography.bodyLarge.tabularFigures(),
            )
            Button(onClick = onResume, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(Res.string.today_resume_action))
            }
        }
    }
}

@Composable
internal fun PlanCard(
    plan: PlanUi,
    startEnabled: Boolean,
    onIntent: (TodayIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(
                plan.routineName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            val next = plan.next
            if (next == null) {
                Text(stringResource(Res.string.today_no_training_days), style = MaterialTheme.typography.bodyMedium)
            } else {
                Text(
                    stringResource(Res.string.today_day_of, next.dayIndex + 1, next.dayCount, next.dayName),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                if (next.showRestHint) RestHint()
                plan.restWeek?.let { RestWeekLine(it, plan.routineName) }
                // The primary action comes before the exercise list so it stays above the fold on
                // small phones with long days.
                Button(
                    onClick = { onIntent(TodayIntent.StartNextDay) },
                    enabled = startEnabled,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(Res.string.today_start))
                }
                if (next.exercises.isEmpty()) {
                    Text(stringResource(Res.string.today_no_exercises), style = MaterialTheme.typography.bodyMedium)
                } else {
                    Column {
                        next.exercises.forEachIndexed { index, slot ->
                            if (index > 0) HorizontalDivider()
                            SlotRow(slot)
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                if (plan.days.any { !it.isRest }) {
                    AppTextButton(onClick = { onIntent(TodayIntent.OpenDayPicker) }) {
                        Icon(Icons.Filled.DateRange, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(Res.string.today_train_other_day))
                    }
                }
                AppTextButton(onClick = { onIntent(TodayIntent.StartFree) }, enabled = startEnabled) {
                    Text(stringResource(Res.string.today_free_session))
                }
            }
        }
    }
}

@Composable
private fun RestWeekLine(week: RestWeekUi, routineName: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            when (week.wording) {
                RestWeekWording.OF_TARGET ->
                    stringResource(Res.string.today_rest_week, week.used, week.planned, routineName)
                RestWeekWording.OVER_TARGET -> pluralStringResource(
                    Res.plurals.today_rest_week_over,
                    week.used,
                    week.used,
                    week.planned,
                    routineName,
                )
                RestWeekWording.UNPLANNED -> pluralStringResource(
                    Res.plurals.today_rest_week_unplanned,
                    week.used,
                    week.used,
                    routineName,
                )
                RestWeekWording.NONE_PLANNED -> stringResource(Res.string.today_rest_week_none, routineName)
            },
            style = MaterialTheme.typography.bodyMedium.tabularFigures(),
            fontWeight = FontWeight.Medium,
        )
        if (week.otherTraining > 0) {
            Text(
                pluralStringResource(
                    Res.plurals.today_rest_week_other_training,
                    week.otherTraining,
                    week.otherTraining,
                ),
                style = MaterialTheme.typography.bodySmall.tabularFigures(),
            )
        }
        Text(
            stringResource(Res.string.today_rest_week_info),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun RestHint() {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = MaterialTheme.shapes.medium) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Info, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Text(stringResource(Res.string.today_rest_hint), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun SlotRow(slot: SlotUi) {
    val language = currentLanguage()
    val detail = when {
        slot.flexible -> stringResource(Res.string.today_flexible)
        else -> slot.variantName?.get(language) ?: slot.equipment?.let { equipmentLabel(it) }?.let { stringResource(it) }
    }
    Row(Modifier.fillMaxWidth().padding(vertical = Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                slot.name?.get(language) ?: stringResource(Res.string.today_unknown_exercise),
                style = MaterialTheme.typography.bodyLarge,
            )
            detail?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            prescriptionText(slot.sets, slot.prescription),
            style = MaterialTheme.typography.titleSmall.tabularFigures()
        )
    }
}

@Composable
internal fun NoRoutineCard(startEnabled: Boolean, onFreeSession: () -> Unit, modifier: Modifier = Modifier) {
    AppCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(stringResource(Res.string.today_no_routine_title), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(Res.string.today_no_routine_message), style = MaterialTheme.typography.bodyMedium)
            Button(onClick = onFreeSession, enabled = startEnabled, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(Res.string.today_free_session))
            }
        }
    }
}

@Composable
internal fun WeekCard(week: WeekUi, modifier: Modifier = Modifier) {
    AppCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(stringResource(Res.string.today_week_title), style = MaterialTheme.typography.titleMedium)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                week.days.forEach { day -> WeekDayCell(day) }
            }
            val sessions = pluralStringResource(Res.plurals.today_week_sessions, week.sessionCount, week.sessionCount)
            val sets = pluralStringResource(Res.plurals.today_week_sets, week.setCount, week.setCount)
            Text("$sessions · $sets", style = MaterialTheme.typography.bodyMedium.tabularFigures())
        }
    }
}

@Composable
private fun WeekDayCell(day: WeekDayUi) {
    val trained = stringResource(Res.string.today_trained)
    val colors = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = if (day.trained) Modifier.semantics { contentDescription = trained } else Modifier,
    ) {
        Text(
            stringResource(weekdayLabel(day.isoDayOfWeek)),
            style = MaterialTheme.typography.labelMedium,
            color = if (day.isToday) HalteraTheme.colors.accentText else colors.onSurfaceVariant,
        )
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (day.trained) colors.primary else colors.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                day.dayOfMonth.toString(),
                style = MaterialTheme.typography.labelLarge.tabularFigures(),
                fontWeight = if (day.isToday) FontWeight.SemiBold else FontWeight.Normal,
                color = if (day.trained) colors.onPrimary else colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun BodyWeightCard(
    latest: BodyWeightEntry?,
    unit: WeightUnit,
    onLog: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(modifier.fillMaxWidth()) {
        Row(Modifier.padding(Spacing.md), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(Res.string.today_body_weight_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    latest?.let {
                        stringResource(Res.string.today_weight_value, Weights.format(it.weightGrams, unit, decimals = 1), unitLabel(unit))
                    } ?: stringResource(Res.string.today_body_weight_none),
                    style = MaterialTheme.typography.headlineSmall.tabularFigures(),
                )
            }
            OutlinedButton(onClick = onLog) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(Res.string.today_log_weight))
            }
        }
    }
}
