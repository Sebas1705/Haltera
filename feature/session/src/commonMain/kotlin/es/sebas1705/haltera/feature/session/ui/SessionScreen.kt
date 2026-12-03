package es.sebas1705.haltera.feature.session.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.sebas1705.haltera.core.ui.adaptive.centeredContent
import es.sebas1705.haltera.core.ui.components.AppTextButton
import es.sebas1705.haltera.core.ui.components.EmptyState
import es.sebas1705.haltera.core.ui.components.HalteraTopBar
import es.sebas1705.haltera.core.ui.components.LoadingScreen
import es.sebas1705.haltera.core.ui.icons.HalteraIcons
import es.sebas1705.haltera.feature.session.platform.ExactAlarmExplanation
import es.sebas1705.haltera.feature.session.platform.KeepScreenOn
import es.sebas1705.haltera.feature.session.platform.RequestSessionPermissions
import es.sebas1705.haltera.feature.session.resources.Res
import es.sebas1705.haltera.feature.session.resources.session_add_exercise
import es.sebas1705.haltera.feature.session.resources.session_delete
import es.sebas1705.haltera.feature.session.resources.session_discard
import es.sebas1705.haltera.feature.session.resources.session_empty
import es.sebas1705.haltera.feature.session.resources.session_empty_title
import es.sebas1705.haltera.feature.session.resources.session_finish
import es.sebas1705.haltera.feature.session.resources.session_free
import es.sebas1705.haltera.feature.session.resources.session_log_date
import es.sebas1705.haltera.feature.session.resources.session_missing
import es.sebas1705.haltera.feature.session.resources.session_months_short
import es.sebas1705.haltera.feature.session.resources.session_more
import es.sebas1705.haltera.feature.session.resources.session_save
import es.sebas1705.haltera.feature.session.timer.TimerMath
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * The session [sessionId] (spec §5), live or in log mode ([SessionState.logMode]). [onFinished] leaves after
 * finishing or discarding a live session; log mode leaves with [onBack]. [onOpenStatistics] and
 * [onOpenDescription] open an exercise's progress and description on top of the session, which keeps running.
 */
@OptIn(ExperimentalComposeUiApi::class) // BackHandler
@Suppress("LongParameterList") // The shell's navigation callbacks.
@Composable
fun SessionScreen(
    sessionId: String,
    onBack: () -> Unit,
    onFinished: () -> Unit,
    onOpenStatistics: (exerciseId: String, variantId: String) -> Unit = { _, _ -> },
    onOpenDescription: (exerciseId: String) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SessionViewModel = koinViewModel(key = "session-$sessionId") { parametersOf(sessionId) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val language = uiLanguage()
    LaunchedEffect(language) { viewModel.onEvent(SessionIntent.SetLanguage(language)) }
    LaunchedEffect(state.closed) { if (state.closed) onBack() }
    LaunchedEffect(state.link) {
        when (val link = state.link) {
            is ExerciseLink.Statistics -> onOpenStatistics(link.exerciseId, link.variantId)
            is ExerciseLink.Description -> onOpenDescription(link.exerciseId)
            null -> return@LaunchedEffect
        }
        viewModel.onEvent(SessionIntent.LinkOpened)
    }
    LaunchedEffect(state.discarded) {
        if (state.discarded) if (state.logMode) onBack() else onFinished()
    }
    // Log mode: the system back asks like the back arrow when nothing was logged (an empty session is not kept).
    BackHandler(enabled = state.logMode && !state.closed && !state.discarded) {
        viewModel.onEvent(SessionIntent.RequestLeave)
    }
    KeepScreenOn(enabled = state.live && state.settings.keepScreenOn)
    if (state.live) {
        RequestSessionPermissions()
        ExactAlarmExplanation()
    }

    SessionContent(state, viewModel::onEvent, onBack, onFinished, modifier)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SessionContent(
    state: SessionState,
    onEvent: (SessionIntent) -> Unit,
    onBack: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val now by rememberNow()
    Scaffold(
        modifier = modifier,
        topBar = { SessionTopBar(state, now, onEvent, onBack) },
        bottomBar = {
            if (state.live) {
                RestBanner(
                    timer = state.timer,
                    now = now,
                    onAdjust = { onEvent(SessionIntent.AdjustRest(it)) },
                    onSkip = { onEvent(SessionIntent.SkipRest) },
                    onStop = { onEvent(SessionIntent.StopTimedSet) },
                )
            }
        },
    ) { padding ->
        val summary = state.summary
        when {
            state.loading || state.discarded || state.closed -> LoadingScreen(Modifier.padding(padding))
            state.missing -> Centered(stringResource(Res.string.session_missing), Modifier.padding(padding))
            // A live session finished here returns to Today; a logged or edited one goes back where it came from.
            summary != null -> SummaryView(
                summary = summary,
                unit = state.settings.unit,
                onDone = if (state.finishedHere) onFinished else onBack,
                modifier = Modifier.padding(padding),
            )
            else -> ExerciseList(state, onEvent, padding)
        }
    }
    SessionOverlays(state, onEvent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SessionTopBar(state: SessionState, now: Long, onEvent: (SessionIntent) -> Unit, onBack: () -> Unit) {
    // Log mode shows when it happened; a live session its running time.
    val subtitle = when {
        state.startedAt <= 0 -> null
        state.logMode -> logDate(state.startedAt)
        else -> TimerMath.formatElapsed((state.endedAt ?: now) - state.startedAt)
    }
    HalteraTopBar(
        title = state.dayName ?: stringResource(Res.string.session_free),
        subtitle = subtitle,
        // The running time is read between sets: as large as the title, in Barlow. A log date stays small.
        subtitleStyle = if (state.logMode) MaterialTheme.typography.bodySmall else MaterialTheme.typography.titleMedium,
        onBack = { if (state.logMode) onEvent(SessionIntent.RequestLeave) else onBack() },
        actions = {
            if (state.editable) {
                IconButton(onClick = { onEvent(SessionIntent.OpenAddExercise) }) {
                    Icon(Icons.Filled.Add, contentDescription = stringResource(Res.string.session_add_exercise))
                }
                if (state.logMode) {
                    AppTextButton(onClick = { onEvent(SessionIntent.Save) }, enabled = !state.busy) {
                        Text(stringResource(Res.string.session_save))
                    }
                } else {
                    AppTextButton(onClick = { onEvent(SessionIntent.RequestFinish) }, enabled = !state.busy) {
                        Text(stringResource(Res.string.session_finish))
                    }
                }
                OverflowMenu(
                    label = if (state.logMode) Res.string.session_delete else Res.string.session_discard,
                    onDiscard = { onEvent(SessionIntent.RequestDiscard) },
                )
            }
        },
    )
}

/** "12 Oct 2026 · 18:00" in the device time zone. */
@OptIn(ExperimentalTime::class)
@Composable
private fun logDate(millis: Long): String {
    val at = Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.currentSystemDefault())
    val month = stringArrayResource(Res.array.session_months_short).getOrElse(at.month.ordinal) { "" }
    val time = "${at.hour.toString().padStart(2, '0')}:${at.minute.toString().padStart(2, '0')}"
    return stringResource(Res.string.session_log_date, at.day, month, at.year, time)
}

@Composable
private fun OverflowMenu(label: StringResource, onDiscard: () -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = stringResource(Res.string.session_more))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(label)) },
                onClick = {
                    open = false
                    onDiscard()
                },
            )
        }
    }
}

@Composable
private fun ExerciseList(state: SessionState, onEvent: (SessionIntent) -> Unit, padding: PaddingValues) {
    if (state.cards.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            EmptyState(
                title = stringResource(Res.string.session_empty_title),
                body = stringResource(Res.string.session_empty),
                icon = HalteraIcons.Dumbbell,
            )
        }
        return
    }
    val actions = remember(onEvent) {
        CardActions(
            onToggleSet = { onEvent(SessionIntent.ToggleSet(it)) },
            onStartTimed = { onEvent(SessionIntent.StartTimedSet(it)) },
            onEditSet = { onEvent(SessionIntent.EditSet(it)) },
            onAddSet = { onEvent(SessionIntent.AddSet(it)) },
            onChooseVariant = { card, variant -> onEvent(SessionIntent.ChooseVariant(card, variant)) },
            onMove = { card, delta -> onEvent(SessionIntent.MoveExercise(card, delta)) },
            onRemove = { onEvent(SessionIntent.RemoveExercise(it)) },
            onStatistics = { onEvent(SessionIntent.OpenStatistics(it)) },
            onDescription = { onEvent(SessionIntent.OpenDescription(it)) },
        )
    }
    val current = state.currentCardId
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding).centeredContent(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(state.cards, key = { it.id }) { card ->
            ExerciseCardView(
                card = card,
                current = card.id == current,
                editable = state.editable,
                settings = state.settings,
                actions = actions,
            )
        }
    }
}

@Composable
private fun SessionOverlays(state: SessionState, onEvent: (SessionIntent) -> Unit) {
    val dismiss = { onEvent(SessionIntent.DismissDialog) }
    when (state.dialog) {
        SessionDialog.ConfirmFinish -> ConfirmFinishDialog(state.hasPendingSets, onConfirm = {
            onEvent(SessionIntent.ConfirmFinish)
        }, onDismiss = dismiss)
        SessionDialog.ConfirmDiscard -> ConfirmDiscardDialog(onConfirm = {
            onEvent(SessionIntent.ConfirmDiscard)
        }, onDismiss = dismiss)
        SessionDialog.ConfirmDelete -> ConfirmDeleteDialog(onConfirm = {
            onEvent(SessionIntent.ConfirmDiscard)
        }, onDismiss = dismiss)
        SessionDialog.EmptyLog -> EmptyLogDialog(
            logMode = state.logMode,
            onDelete = { onEvent(SessionIntent.ConfirmDiscard) },
            onKeepEditing = dismiss
        )
        SessionDialog.AddExercise -> AddExerciseDialog(
            picker = state.picker,
            onQuery = { onEvent(SessionIntent.SearchExercises(it)) },
            onPick = { onEvent(SessionIntent.AddExercise(it)) },
            onDismiss = dismiss,
        )
        null -> Unit
    }
    val editor = state.editor ?: return
    val card = state.cards.firstOrNull { it.id == editor.cardId } ?: return
    SetEditorSheet(
        card = card,
        draft = editor.draft,
        settings = state.settings,
        steps = VariantSteps(editor.weightStep, editor.plateStep) { step, plates ->
            onEvent(SessionIntent.SetLoadStep(step, plates))
        },
        onChange = { onEvent(SessionIntent.ChangeDraft(it)) },
        onSave = { onEvent(SessionIntent.SaveDraft) },
        onDelete = { onEvent(SessionIntent.DeleteEditedSet) },
        onDismiss = { onEvent(SessionIntent.CloseEditor) },
    )
}

@Composable
private fun Centered(text: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}
