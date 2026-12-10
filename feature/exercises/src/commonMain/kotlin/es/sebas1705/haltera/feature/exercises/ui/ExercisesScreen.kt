package es.sebas1705.haltera.feature.exercises.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.sebas1705.haltera.core.ui.adaptive.centeredContent
import es.sebas1705.haltera.core.ui.components.AppFilterChip
import es.sebas1705.haltera.core.ui.components.AppOutlinedTextField
import es.sebas1705.haltera.core.ui.components.AppTextButton
import es.sebas1705.haltera.core.ui.components.EmptyState
import es.sebas1705.haltera.core.ui.components.ErrorScreen
import es.sebas1705.haltera.core.ui.components.ExerciseFilterBar
import es.sebas1705.haltera.core.ui.components.FilterChipSpec
import es.sebas1705.haltera.core.ui.components.LoadingScreen
import es.sebas1705.haltera.core.ui.theme.Spacing
import es.sebas1705.haltera.data.models.Equipment
import es.sebas1705.haltera.data.models.ExerciseCategory
import es.sebas1705.haltera.data.models.Muscle
import es.sebas1705.haltera.feature.exercises.model.initialOf
import es.sebas1705.haltera.feature.exercises.resources.Res
import es.sebas1705.haltera.feature.exercises.resources.exercises_custom_badge
import es.sebas1705.haltera.feature.exercises.resources.exercises_empty_message
import es.sebas1705.haltera.feature.exercises.resources.exercises_empty_title
import es.sebas1705.haltera.feature.exercises.resources.exercises_error
import es.sebas1705.haltera.feature.exercises.resources.exercises_filter_any
import es.sebas1705.haltera.feature.exercises.resources.exercises_filter_category
import es.sebas1705.haltera.feature.exercises.resources.exercises_filter_clear
import es.sebas1705.haltera.feature.exercises.resources.exercises_filter_equipment
import es.sebas1705.haltera.feature.exercises.resources.exercises_filter_muscle
import es.sebas1705.haltera.feature.exercises.resources.exercises_hidden_chip
import es.sebas1705.haltera.feature.exercises.resources.exercises_hidden_text
import es.sebas1705.haltera.feature.exercises.resources.exercises_hidden_title
import es.sebas1705.haltera.feature.exercises.resources.exercises_new
import es.sebas1705.haltera.feature.exercises.resources.exercises_restore
import es.sebas1705.haltera.feature.exercises.resources.exercises_restore_failed
import es.sebas1705.haltera.feature.exercises.resources.exercises_restore_named
import es.sebas1705.haltera.feature.exercises.resources.exercises_search_clear
import es.sebas1705.haltera.feature.exercises.resources.exercises_search_hint
import es.sebas1705.haltera.feature.exercises.ui.common.label
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Exercises tab root: search, filter chips and the exercise list. The shell draws the top bar. */
@Composable
internal fun ExercisesScreen(
    onOpenExercise: (String) -> Unit,
    onCreateExercise: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExercisesViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val language = Locale.current.language
    LaunchedEffect(language) { viewModel.onEvent(ExercisesIntent.SetLanguage(language)) }

    ExercisesContent(
        state = state,
        onIntent = viewModel::onEvent,
        onOpenExercise = onOpenExercise,
        onCreateExercise = onCreateExercise,
        modifier = modifier,
    )
}

/** The stateless body of [ExercisesScreen]: renders [state] and reports taps as [ExercisesIntent]s. */
@Composable
internal fun ExercisesContent(
    state: ExercisesState,
    onIntent: (ExercisesIntent) -> Unit,
    onOpenExercise: (String) -> Unit,
    onCreateExercise: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbar = remember { SnackbarHostState() }
    val restoreFailed = stringResource(Res.string.exercises_restore_failed)
    LaunchedEffect(state.restoreFailed) {
        if (state.restoreFailed) {
            snackbar.showSnackbar(restoreFailed)
            onIntent(ExercisesIntent.RestoreFailedShown)
        }
    }

    Scaffold(
        modifier = modifier,
        // The shell's Scaffold already applies the system insets.
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateExercise) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(Res.string.exercises_new))
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            SearchField(
                query = state.query,
                onQueryChange = { onIntent(ExercisesIntent.QueryChanged(it)) },
            )
            FilterRow(state = state, onIntent = onIntent)
            HorizontalDivider()
            when {
                state.error -> ErrorScreen(
                    message = stringResource(Res.string.exercises_error),
                    onRetry = { onIntent(ExercisesIntent.Retry) },
                )
                state.showingHidden -> HiddenList(
                    items = state.hidden,
                    onOpenExercise = onOpenExercise,
                    onRestore = { onIntent(ExercisesIntent.Restore(it)) },
                )
                state.loading && state.items.isEmpty() -> LoadingScreen()
                state.items.isEmpty() -> NoExercises(
                    showClear = state.hasFilters,
                    onClear = { onIntent(ExercisesIntent.ClearFilters) },
                )
                else -> ExerciseList(items = state.items, onOpenExercise = onOpenExercise)
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    val keyboard = LocalSoftwareKeyboardController.current
    AppOutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = { Text(stringResource(Res.string.exercises_search_hint)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = stringResource(Res.string.exercises_search_clear))
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
    )
}

@Composable
private fun FilterRow(state: ExercisesState, onIntent: (ExercisesIntent) -> Unit) {
    ExerciseFilterBar(
        filters = listOf(
            FilterChipSpec(
                title = stringResource(Res.string.exercises_filter_category),
                selected = state.category,
                options = ExerciseCategory.entries,
                optionLabel = { stringResource(it.label) },
                onSelect = { onIntent(ExercisesIntent.CategorySelected(it)) },
            ),
            FilterChipSpec(
                title = stringResource(Res.string.exercises_filter_muscle),
                selected = state.muscle,
                options = Muscle.entries,
                optionLabel = { stringResource(it.label) },
                onSelect = { onIntent(ExercisesIntent.MuscleSelected(it)) },
            ),
            FilterChipSpec(
                title = stringResource(Res.string.exercises_filter_equipment),
                selected = state.equipment,
                options = Equipment.entries,
                optionLabel = { stringResource(it.label) },
                onSelect = { onIntent(ExercisesIntent.EquipmentSelected(it)) },
            ),
        ),
        anyLabel = stringResource(Res.string.exercises_filter_any),
        clearLabel = stringResource(Res.string.exercises_filter_clear),
        onClear = { onIntent(ExercisesIntent.ClearFilters) },
        leading = {
            // Only while something is hidden: the way back to a deleted exercise that has history.
            if (state.hidden.isNotEmpty()) {
                AppFilterChip(
                    selected = state.showingHidden,
                    onClick = { onIntent(ExercisesIntent.ToggleHidden) },
                    label = { Text(stringResource(Res.string.exercises_hidden_chip, state.hidden.size), maxLines = 1) },
                )
            }
        },
    )
}

/** The hidden (soft-deleted) custom exercises, each with Restore; a tap opens its detail (with its own banner). */
@Composable
private fun HiddenList(items: List<ExerciseRow>, onOpenExercise: (String) -> Unit, onRestore: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().centeredContent(),
        contentPadding = PaddingValues(bottom = 88.dp),
    ) {
        item(key = "hidden-header", contentType = "header") {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(stringResource(Res.string.exercises_hidden_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(Res.string.exercises_hidden_text),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(items, key = { it.id }, contentType = { "hidden" }) { row ->
            Row(
                modifier = Modifier.fillMaxWidth().clickable(role = Role.Button) {
                    onOpenExercise(row.id)
                }.padding(start = 16.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = row.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(vertical = Spacing.sm),
                )
                val restoreLabel = stringResource(Res.string.exercises_restore_named, row.name)
                AppTextButton(
                    onClick = { onRestore(row.id) },
                    modifier = Modifier.semantics { contentDescription = restoreLabel },
                ) { Text(stringResource(Res.string.exercises_restore)) }
            }
        }
    }
}

@Composable
private fun ExerciseList(items: List<ExerciseRow>, onOpenExercise: (String) -> Unit) {
    val listState = rememberLazyListState()
    // Ranked results: when the best match changes, show the list from the top (items are keyed, so the list
    // would otherwise stay on the previously first row wherever it moved).
    LaunchedEffect(items.firstOrNull()?.id) { listState.scrollToItem(0) }
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().centeredContent(),
        // Room for the floating action button over the last row.
        contentPadding = PaddingValues(bottom = 88.dp),
    ) {
        items(items, key = { it.id }, contentType = { "exercise" }) { row ->
            ExerciseRowItem(row = row, onClick = { onOpenExercise(row.id) })
        }
    }
}

@Composable
private fun ExerciseRowItem(row: ExerciseRow, onClick: () -> Unit) {
    val muscleName = row.mainMuscle?.let { stringResource(it.label) }
    val equipment = row.equipment.map { stringResource(it.label) }
    // "Chest · Barbell · Dumbbell": the material is secondary text, not chips competing with the name.
    val details = listOfNotNull(muscleName).plus(equipment).joinToString(" · ")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = ROW_MIN_HEIGHT)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.md, vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        ExerciseThumbnail(framePath = row.thumbnail, initial = initialOf(muscleName.orEmpty()))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = row.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (row.custom) CustomBadge()
            }
            if (details.isNotEmpty()) {
                Text(
                    text = details,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private val ROW_MIN_HEIGHT = 64.dp

@Composable
internal fun SmallChip(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

@Composable
internal fun CustomBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Text(
            text = stringResource(Res.string.exercises_custom_badge),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

@Composable
private fun NoExercises(showClear: Boolean, onClear: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        EmptyState(
            title = stringResource(Res.string.exercises_empty_title),
            body = stringResource(Res.string.exercises_empty_message),
            action = if (showClear) {
                { AppTextButton(onClick = onClear) { Text(stringResource(Res.string.exercises_filter_clear)) } }
            } else {
                null
            },
        )
    }
}
