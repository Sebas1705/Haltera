package es.sebas1705.haltera.feature.routines.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.sebas1705.haltera.core.ui.adaptive.ContentMaxWidth
import es.sebas1705.haltera.core.ui.adaptive.LocalWindowSize
import es.sebas1705.haltera.core.ui.adaptive.centeredContent
import es.sebas1705.haltera.core.ui.components.AppCard
import es.sebas1705.haltera.core.ui.components.ConfirmDialog
import es.sebas1705.haltera.core.ui.components.AppTextButton
import es.sebas1705.haltera.core.ui.components.EmptyState
import es.sebas1705.haltera.core.ui.components.LoadingScreen
import es.sebas1705.haltera.core.ui.components.SectionHeader
import es.sebas1705.haltera.core.ui.components.appCardColors
import es.sebas1705.haltera.core.ui.icons.HalteraIcons
import es.sebas1705.haltera.core.ui.theme.Spacing
import es.sebas1705.haltera.data.models.Routine
import es.sebas1705.haltera.data.models.RoutineTemplate
import es.sebas1705.haltera.domain.usecases.routinescore.RoutineScore
import es.sebas1705.haltera.feature.routines.resources.Res
import es.sebas1705.haltera.feature.routines.resources.routines_active
import es.sebas1705.haltera.feature.routines.resources.routines_add_routine
import es.sebas1705.haltera.feature.routines.resources.routines_cancel
import es.sebas1705.haltera.feature.routines.resources.routines_day_default_name
import es.sebas1705.haltera.feature.routines.resources.routines_delete
import es.sebas1705.haltera.feature.routines.resources.routines_delete_routine_message
import es.sebas1705.haltera.feature.routines.resources.routines_delete_routine_title
import es.sebas1705.haltera.feature.routines.resources.routines_empty_message
import es.sebas1705.haltera.feature.routines.resources.routines_empty_title
import es.sebas1705.haltera.feature.routines.resources.routines_error
import es.sebas1705.haltera.feature.routines.resources.routines_catalogue_section
import es.sebas1705.haltera.feature.routines.resources.routines_from_catalogue
import es.sebas1705.haltera.feature.routines.resources.routines_import
import es.sebas1705.haltera.feature.routines.resources.routines_import_file
import es.sebas1705.haltera.feature.routines.resources.routines_import_scan
import es.sebas1705.haltera.feature.routines.resources.routines_more_actions
import es.sebas1705.haltera.feature.routines.resources.routines_new_routine
import es.sebas1705.haltera.feature.routines.resources.routines_new_routine_default_name
import es.sebas1705.haltera.feature.routines.resources.routines_see_all
import es.sebas1705.haltera.feature.routines.resources.routines_set_active
import es.sebas1705.haltera.feature.routines.resources.routines_set_inactive
import es.sebas1705.haltera.feature.routines.resources.routines_untitled
import es.sebas1705.haltera.feature.routines.share.RoutineShareBridge
import es.sebas1705.haltera.feature.routines.ui.components.ScoreBadge
import es.sebas1705.haltera.feature.routines.ui.components.cycleLabel
import es.sebas1705.haltera.feature.routines.ui.components.levelLabel
import es.sebas1705.haltera.feature.routines.ui.components.trainingDays
import es.sebas1705.haltera.feature.routines.ui.components.routineSummary
import es.sebas1705.haltera.feature.routines.ui.share.ExportMenuItems
import es.sebas1705.haltera.feature.routines.ui.share.ExportOverlays
import es.sebas1705.haltera.feature.routines.ui.share.ImportSource
import es.sebas1705.haltera.feature.routines.ui.share.RoutineExportViewModel
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

/** Routines tab root: my routines with the active badge, and the ways to add one. */
@Composable
@Suppress("LongMethod") // Wires the list, the add/import buttons and the export overlays.
internal fun RoutinesScreen(
    onOpenRoutine: (routineId: String) -> Unit,
    onOpenCatalogue: () -> Unit,
    onOpenTemplate: (templateId: String) -> Unit,
    onImport: (ImportSource) -> Unit,
    viewModel: RoutinesViewModel = koinViewModel(),
    export: RoutineExportViewModel = koinViewModel(),
    bridge: RoutineShareBridge = koinInject(),
) {
    val incoming by bridge.incoming.collectAsStateWithLifecycle()
    // A routine opened from outside the app (file or share sheet) goes straight to the import preview.
    LaunchedEffect(incoming) { if (incoming != null) onImport(ImportSource.INCOMING) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val newName = stringResource(Res.string.routines_new_routine_default_name)
    val firstDay = stringResource(Res.string.routines_day_default_name, 1)
    val create: () -> Unit = { viewModel.onEvent(RoutinesIntent.Create(newName, firstDay)) }

    LaunchedEffect(state.openRoutineId) {
        state.openRoutineId?.let { id ->
            viewModel.onEvent(RoutinesIntent.OpenHandled)
            onOpenRoutine(id)
        }
    }
    LaunchedEffect(state.error) {
        if (state.error) {
            snackbar.showSnackbar(getString(Res.string.routines_error))
            viewModel.onEvent(RoutinesIntent.ErrorShown)
        }
    }

    RoutinesContent(
        state = state,
        snackbar = snackbar,
        onCreate = create,
        onOpenRoutine = onOpenRoutine,
        onOpenCatalogue = onOpenCatalogue,
        onOpenTemplate = onOpenTemplate,
        onImport = onImport,
        onIntent = viewModel::onEvent,
        exportItems = { routineId, closeMenu -> ExportMenuItems(routineId, export, closeMenu) },
    )

    state.pendingDelete?.let { routine ->
        ConfirmDialog(
            title = stringResource(Res.string.routines_delete_routine_title),
            text = stringResource(Res.string.routines_delete_routine_message, routine.name),
            confirmLabel = stringResource(Res.string.routines_delete),
            dismissLabel = stringResource(Res.string.routines_cancel),
            destructive = true,
            onConfirm = { viewModel.onEvent(RoutinesIntent.ConfirmDelete) },
            onDismiss = { viewModel.onEvent(RoutinesIntent.DismissDelete) },
        )
    }
    ExportOverlays(export)
}

/**
 * The stateless body of the routines tab: loading, empty or the grid of cards. Everything it needs comes in as
 * parameters so it can be rendered without a ViewModel; [exportItems] draws the share entries of a card's menu.
 */
@Composable
internal fun RoutinesContent(
    state: RoutinesState,
    snackbar: SnackbarHostState,
    onCreate: () -> Unit,
    onOpenRoutine: (routineId: String) -> Unit,
    onOpenCatalogue: () -> Unit,
    onOpenTemplate: (templateId: String) -> Unit,
    onImport: (ImportSource) -> Unit,
    onIntent: (RoutinesIntent) -> Unit,
    exportItems: @Composable (routineId: String, closeMenu: () -> Unit) -> Unit,
) {
    Scaffold(
        // The shell already pads the tab roots for the system bars.
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            if (state.routines.isNotEmpty()) {
                AddButtons(
                    onCreate = { if (!state.creating) onCreate() },
                    onOpenCatalogue,
                    onImport
                )
            }
        },
    ) { padding ->
        when {
            state.loading -> LoadingScreen(Modifier.padding(padding))
            state.routines.isEmpty() -> EmptyRoutines(
                onCreate = onCreate,
                onOpenCatalogue = onOpenCatalogue,
                onImport = onImport,
                modifier = Modifier.padding(padding),
            )
            // One column on phones, a grid of cards on wide windows (F3).
            else -> LazyVerticalGrid(
                columns = GridCells.Adaptive(CARD_MIN_WIDTH),
                modifier = Modifier.fillMaxSize().padding(padding).centeredContent(gridMaxWidth()),
                // Room for the add button.
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.routines, key = { it.id }) { routine ->
                    RoutineCard(
                        routine = routine,
                        score = state.scores[routine.id],
                        onOpen = { onOpenRoutine(routine.id) },
                        onSetActive = { onIntent(RoutinesIntent.SetActive(routine.id, it)) },
                        onDelete = { onIntent(RoutinesIntent.RequestDelete(routine)) },
                        exportItems = exportItems,
                    )
                }
                catalogueSection(state, onOpenCatalogue, onOpenTemplate)
            }
        }
    }
}

@Composable
private fun RoutineCard(
    routine: Routine,
    score: RoutineScore?,
    onOpen: () -> Unit,
    onSetActive: (Boolean) -> Unit,
    onDelete: () -> Unit,
    exportItems: @Composable (routineId: String, closeMenu: () -> Unit) -> Unit,
) {
    AppCard(
        modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onOpen),
        colors = if (routine.isActive) {
            appCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        } else {
            appCardColors()
        },
    ) {
        Row(Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        routine.name.ifBlank { stringResource(Res.string.routines_untitled) },
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (routine.isActive) ActiveBadge()
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        routineSummary(routine.days.map { it.kind }, routine.restPolicy),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (routine.isActive) {
                        // Opaque backing, so the score colour is not tinted by the accent container.
                        Surface(color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.small) {
                            ScoreBadge(score)
                        }
                    } else {
                        ScoreBadge(score)
                    }
                }
                if (routine.description.isNotBlank()) {
                    Text(
                        routine.description,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            RoutineMenu(routine, onSetActive, onDelete, exportItems)
        }
    }
}

/** "From the catalogue": a few famous routines below the user's own, with "See all" for the whole catalogue. */
private fun LazyGridScope.catalogueSection(
    state: RoutinesState,
    onOpenCatalogue: () -> Unit,
    onOpenTemplate: (templateId: String) -> Unit,
) {
    if (state.suggestions.isEmpty()) return
    item(key = "catalogue-header", span = { GridItemSpan(maxLineSpan) }, contentType = "header") {
        SectionHeader(
            text = stringResource(Res.string.routines_catalogue_section),
            trailing = {
                AppTextButton(onClick = onOpenCatalogue) { Text(stringResource(Res.string.routines_see_all)) }
            },
        )
    }
    items(state.suggestions, key = { "template-${it.id}" }, contentType = { "template" }) { template ->
        SuggestionCard(template, state.language) { onOpenTemplate(template.id) }
    }
}

@Composable
private fun SuggestionCard(template: RoutineTemplate, language: String, onClick: () -> Unit) {
    AppCard(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick)) {
        Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
            Text(
                template.name.get(language),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                cycleLabel(template.days.size, trainingDays(template.days.map { it.kind })) + " · " +
                    levelLabel(template.level),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Cards narrower than this share a row: one column on phones, a grid on tablets. */
internal val CARD_MIN_WIDTH = 340.dp

/** Max width of a card grid: the reading width on phones, wider when there is room for columns. */
@Composable
internal fun gridMaxWidth(): Dp = if (LocalWindowSize.current.isExpanded) 1200.dp else ContentMaxWidth

/**
 * One "New routine" button that opens the ways to add a routine (F11): empty, from the catalogue,
 * from a file or from a QR code. Three stacked FABs covered a third of a small phone.
 */
@Composable
private fun AddButtons(onCreate: () -> Unit, onOpenCatalogue: () -> Unit, onImport: (ImportSource) -> Unit) {
    var menu by remember { mutableStateOf(false) }
    Box {
        ExtendedFloatingActionButton(
            onClick = { menu = true },
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text(stringResource(Res.string.routines_add_routine)) },
        )
        // Inset from the screen edges (N7): the menu opens over the FAB, not flush against the side.
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, offset = DpOffset((-16).dp, 8.dp)) {
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.routines_new_routine)) },
                leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null) },
                onClick = {
                    menu = false
                    onCreate()
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.routines_from_catalogue)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                onClick = {
                    menu = false
                    onOpenCatalogue()
                },
            )
            HorizontalDivider()
            ImportMenuItems(onImport) { menu = false }
        }
    }
}

@Composable
private fun RoutineMenu(
    routine: Routine,
    onSetActive: (Boolean) -> Unit,
    onDelete: () -> Unit,
    exportItems: @Composable (routineId: String, closeMenu: () -> Unit) -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { menu = true }) {
            Icon(
                Icons.Filled.MoreVert,
                contentDescription = stringResource(Res.string.routines_more_actions, routine.name)
            )
        }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            DropdownMenuItem(
                text = {
                    Text(
                        stringResource(
                            if (routine.isActive) Res.string.routines_set_inactive else Res.string.routines_set_active
                        ),
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Star, contentDescription = null) },
                onClick = {
                    menu = false
                    onSetActive(!routine.isActive)
                },
            )
            exportItems(routine.id) { menu = false }
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.routines_delete)) },
                leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null) },
                onClick = {
                    menu = false
                    onDelete()
                },
            )
        }
    }
}

/**
 * "Active" marker: a check and a label in the content colour. The selected state is carried by the card's
 * accent container (and a screen reader reads the label); a filled orange pill on top of it was a third colour.
 */
@Composable
internal fun ActiveBadge() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(ACTIVE_ICON_SIZE))
        Text(
            stringResource(Res.string.routines_active),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
    }
}

private val ACTIVE_ICON_SIZE = 16.dp

@Composable
private fun EmptyRoutines(
    onCreate: () -> Unit,
    onOpenCatalogue: () -> Unit,
    onImport: (ImportSource) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        EmptyState(
            title = stringResource(Res.string.routines_empty_title),
            body = stringResource(Res.string.routines_empty_message),
            action = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Button(onClick = onOpenCatalogue, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Search, contentDescription = null)
                        Text(stringResource(Res.string.routines_from_catalogue), Modifier.padding(start = 8.dp))
                    }
                    OutlinedButton(onClick = onCreate, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Text(stringResource(Res.string.routines_new_routine), Modifier.padding(start = 8.dp))
                    }
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { ImportMenuButton(onImport) }
                }
            },
        )
    }
}

/** "Import" with a menu: from a file or by scanning a QR code. */
@Composable
private fun ImportMenuButton(onImport: (ImportSource) -> Unit) {
    var menu by remember { mutableStateOf(false) }
    Box {
        ExtendedFloatingActionButton(
            onClick = { menu = true },
            icon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null) },
            text = { Text(stringResource(Res.string.routines_import)) },
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        )
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            ImportMenuItems(onImport) { menu = false }
        }
    }
}

@Composable
private fun ImportMenuItems(onImport: (ImportSource) -> Unit, closeMenu: () -> Unit) {
    DropdownMenuItem(
        text = { Text(stringResource(Res.string.routines_import_file)) },
        leadingIcon = { Icon(HalteraIcons.FileImport, contentDescription = null) },
        onClick = {
            closeMenu()
            onImport(ImportSource.FILE)
        },
    )
    DropdownMenuItem(
        text = { Text(stringResource(Res.string.routines_import_scan)) },
        leadingIcon = { Icon(HalteraIcons.QrCode, contentDescription = null) },
        onClick = {
            closeMenu()
            onImport(ImportSource.SCAN)
        },
    )
}
