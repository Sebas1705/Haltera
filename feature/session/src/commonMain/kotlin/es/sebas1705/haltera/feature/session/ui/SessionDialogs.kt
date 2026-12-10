package es.sebas1705.haltera.feature.session.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import es.sebas1705.haltera.core.ui.components.AppOutlinedTextField
import es.sebas1705.haltera.core.ui.components.AppTextButton
import es.sebas1705.haltera.core.ui.components.ConfirmDialog as HalteraConfirmDialog
import es.sebas1705.haltera.core.ui.theme.HalteraTheme
import es.sebas1705.haltera.data.models.Exercise
import es.sebas1705.haltera.feature.session.resources.Res
import es.sebas1705.haltera.feature.session.resources.session_cancel
import es.sebas1705.haltera.feature.session.resources.session_delete
import es.sebas1705.haltera.feature.session.resources.session_delete_text
import es.sebas1705.haltera.feature.session.resources.session_delete_title
import es.sebas1705.haltera.feature.session.resources.session_discard
import es.sebas1705.haltera.feature.session.resources.session_discard_text
import es.sebas1705.haltera.feature.session.resources.session_discard_title
import es.sebas1705.haltera.feature.session.resources.session_empty_live_keep
import es.sebas1705.haltera.feature.session.resources.session_empty_live_text
import es.sebas1705.haltera.feature.session.resources.session_empty_log_keep
import es.sebas1705.haltera.feature.session.resources.session_empty_log_text
import es.sebas1705.haltera.feature.session.resources.session_empty_log_title
import es.sebas1705.haltera.feature.session.resources.session_finish
import es.sebas1705.haltera.feature.session.resources.session_finish_text
import es.sebas1705.haltera.feature.session.resources.session_finish_text_all_done
import es.sebas1705.haltera.feature.session.resources.session_finish_title
import es.sebas1705.haltera.feature.session.resources.session_no_results
import es.sebas1705.haltera.feature.session.resources.session_search_hint
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.semantics.Role

/** Warns that unticked sets will be dropped only when there are some ([pendingSets]). */
@Composable
internal fun ConfirmFinishDialog(pendingSets: Boolean, onConfirm: () -> Unit, onDismiss: () -> Unit) = ConfirmDialog(
    Res.string.session_finish_title,
    if (pendingSets) Res.string.session_finish_text else Res.string.session_finish_text_all_done,
    Res.string.session_finish,
    onConfirm,
    onDismiss,
)

@Composable
internal fun ConfirmDiscardDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) = ConfirmDialog(
    Res.string.session_discard_title,
    Res.string.session_discard_text,
    Res.string.session_discard,
    onConfirm,
    onDismiss,
    destructive = true,
)

/** Log mode: deletes a saved session (the only confirmation the logbook asks for). */
@Composable
internal fun ConfirmDeleteDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) = ConfirmDialog(
    Res.string.session_delete_title,
    Res.string.session_delete_text,
    Res.string.session_delete,
    onConfirm,
    onDismiss,
    destructive = true,
)

/**
 * Nothing logged yet: an empty session is not kept. Log mode: keep logging or delete the session; a live session:
 * keep training or discard it.
 */
@Composable
internal fun EmptyLogDialog(logMode: Boolean, onDelete: () -> Unit, onKeepEditing: () -> Unit) = AlertDialog(
    onDismissRequest = onKeepEditing,
    title = { Text(stringResource(Res.string.session_empty_log_title)) },
    text = {
        Text(
            stringResource(if (logMode) Res.string.session_empty_log_text else Res.string.session_empty_live_text)
        )
    },
    confirmButton = {
        AppTextButton(onClick = onKeepEditing) {
            Text(stringResource(if (logMode) Res.string.session_empty_log_keep else Res.string.session_empty_live_keep))
        }
    },
    dismissButton = {
        AppTextButton(onClick = onDelete) {
            Text(stringResource(if (logMode) Res.string.session_delete else Res.string.session_discard))
        }
    },
)

@Composable
private fun ConfirmDialog(
    title: StringResource,
    text: StringResource,
    confirm: StringResource,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
) {
    HalteraConfirmDialog(
        title = stringResource(title),
        text = stringResource(text),
        confirmLabel = stringResource(confirm),
        dismissLabel = stringResource(Res.string.session_cancel),
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        destructive = destructive,
    )
}

/**
 * Exercise picker (`ExerciseRepository.search`). Tapping an exercise with one variant adds it; with
 * several, it expands to its variants.
 */
@Composable
internal fun AddExerciseDialog(
    picker: ExercisePicker,
    onQuery: (String) -> Unit,
    onPick: (variantId: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            AppOutlinedTextField(
                value = picker.query,
                onValueChange = onQuery,
                singleLine = true,
                placeholder = { Text(stringResource(Res.string.session_search_hint)) },
                modifier = Modifier.fillMaxWidth(),
            )
        },
        text = {
            if (picker.results.isEmpty()) {
                Text(stringResource(Res.string.session_no_results))
            } else {
                val listState = rememberLazyListState()
                // Ranked results: show the best match when it changes (keyed items would keep the old scroll anchor).
                LaunchedEffect(picker.results.first().id) { listState.scrollToItem(0) }
                LazyColumn(Modifier.heightIn(max = 420.dp), state = listState) {
                    items(picker.results, key = { it.id }) { exercise ->
                        ExerciseResult(exercise, expanded == exercise.id, onPick) {
                            expanded = if (expanded == exercise.id) null else exercise.id
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { AppTextButton(onClick = onDismiss) { Text(stringResource(Res.string.session_cancel)) } },
    )
}

@Composable
private fun ExerciseResult(exercise: Exercise, expanded: Boolean, onPick: (String) -> Unit, onExpand: () -> Unit) {
    val language = uiLanguage()
    val variants = exercise.variants.filterNot { it.deprecated }
    Column(Modifier.fillMaxWidth()) {
        Text(
            exercise.name.get(language),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button) {
                if (variants.size == 1) onPick(variants.first().id) else onExpand()
            }.padding(vertical = 12.dp),
        )
        if (expanded) {
            variants.forEach { variant ->
                Text(
                    variant.name?.get(language) ?: stringResource(equipmentLabel(variant.equipment)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = HalteraTheme.colors.accentText,
                    modifier = Modifier.fillMaxWidth().heightIn(
                        min = 48.dp
                    ).clickable(role = Role.Button) { onPick(variant.id) }
                        .padding(start = 16.dp, top = 12.dp, bottom = 12.dp),
                )
            }
        }
    }
}
