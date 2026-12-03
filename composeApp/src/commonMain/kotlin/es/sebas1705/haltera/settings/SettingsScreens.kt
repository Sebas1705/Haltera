package es.sebas1705.haltera.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import es.sebas1705.haltera.account.AccountSection
import es.sebas1705.haltera.core.datastore.MAX_SHARE_NAME
import es.sebas1705.haltera.core.ui.adaptive.centeredContent
import es.sebas1705.haltera.core.ui.components.AppFilterChip
import es.sebas1705.haltera.core.ui.components.AppOutlinedTextField
import es.sebas1705.haltera.core.ui.components.AppTextButton
import es.sebas1705.haltera.core.ui.components.HalteraLogo
import es.sebas1705.haltera.core.ui.theme.FontLicence
import es.sebas1705.haltera.core.ui.theme.readFontLicences
import es.sebas1705.haltera.core.units.PlateCalculator
import es.sebas1705.haltera.core.units.WeightUnit
import es.sebas1705.haltera.core.units.Weights
import es.sebas1705.haltera.dataimport.DataImportSection
import es.sebas1705.haltera.export.DataExportSection
import es.sebas1705.haltera.health.IntegrationsSection
import es.sebas1705.haltera.resources.Res
import es.sebas1705.haltera.resources.back
import es.sebas1705.haltera.resources.credits_catalog
import es.sebas1705.haltera.resources.credits_catalog_text
import es.sebas1705.haltera.resources.credits_fonts
import es.sebas1705.haltera.resources.credits_foods
import es.sebas1705.haltera.resources.credits_foods_text
import es.sebas1705.haltera.resources.credits_license
import es.sebas1705.haltera.resources.credits_title
import es.sebas1705.haltera.resources.settings_about
import es.sebas1705.haltera.resources.settings_account
import es.sebas1705.haltera.resources.settings_bar_weight
import es.sebas1705.haltera.resources.settings_crash_reports
import es.sebas1705.haltera.resources.settings_crash_reports_hint
import es.sebas1705.haltera.resources.settings_credits
import es.sebas1705.haltera.resources.settings_integrations
import es.sebas1705.haltera.resources.settings_keep_screen_on
import es.sebas1705.haltera.resources.settings_plates
import es.sebas1705.haltera.resources.settings_privacy
import es.sebas1705.haltera.resources.settings_rest_sound
import es.sebas1705.haltera.resources.settings_rest_vibration
import es.sebas1705.haltera.resources.settings_share_name
import es.sebas1705.haltera.resources.settings_share_name_hint
import es.sebas1705.haltera.resources.settings_sharing
import es.sebas1705.haltera.resources.settings_title
import es.sebas1705.haltera.resources.settings_units
import es.sebas1705.haltera.resources.unit_kg
import es.sebas1705.haltera.resources.unit_lb
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Serializable
data object SettingsRoute

@Serializable
data object CreditsRoute

@Serializable
data object AboutRoute

fun NavGraphBuilder.settingsGraph(navController: NavController) {
    composable<SettingsRoute> {
        SettingsScreen(
            onBack = { navController.popBackStack() },
            onCredits = { navController.navigate(CreditsRoute) },
            onAbout = { navController.navigate(AboutRoute) },
        )
    }
    composable<CreditsRoute> { CreditsScreen(onBack = { navController.popBackStack() }) }
    composable<AboutRoute> {
        AboutScreen(onBack = { navController.popBackStack() }, onCredits = { navController.navigate(CreditsRoute) })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BackScaffold(title: StringResource, onBack: () -> Unit, content: @Composable (Modifier) -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.back))
                    }
                },
            )
        },
    ) { padding -> content(Modifier.padding(padding)) }
}

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onCredits: () -> Unit,
    onAbout: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsContent(
        state = state,
        onEvent = { viewModel.onEvent(it) },
        onBack = onBack,
        onCredits = onCredits,
        onAbout = onAbout,
        account = { AccountSection() },
        dataSections = { DataSections() },
        integrations = { IntegrationsSection() },
    )
}

/**
 * The Settings screen for a [state]. The account, data and integrations sections own their view models, so they
 * come in as slots (screenshot tests leave them empty).
 */
@Suppress("LongMethod", "LongParameterList") // One block per settings section.
@Composable
internal fun SettingsContent(
    state: SettingsState,
    onEvent: (SettingsIntent) -> Unit,
    onBack: () -> Unit,
    onCredits: () -> Unit,
    onAbout: () -> Unit,
    account: @Composable () -> Unit = {},
    dataSections: @Composable () -> Unit = {},
    integrations: @Composable () -> Unit = {},
) {
    val settings = state.settings
    BackScaffold(Res.string.settings_title, onBack) { modifier ->
        Column(modifier.fillMaxSize().centeredContent().verticalScroll(rememberScrollState())) {
            SectionTitle(Res.string.settings_account)
            account()
            HorizontalDivider(Modifier.padding(top = 16.dp, bottom = 8.dp))
            SectionTitle(Res.string.settings_units)
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WeightUnit.entries.forEach { unit ->
                    AppFilterChip(
                        selected = settings.unit == unit,
                        onClick = { onEvent(SettingsIntent.SetUnit(unit)) },
                        label = {
                            Text(
                                stringResource(if (unit == WeightUnit.KG) Res.string.unit_kg else Res.string.unit_lb)
                            )
                        },
                    )
                }
            }
            SectionTitle(Res.string.settings_bar_weight)
            ChipRow(
                options = barOptions(settings.unit),
                selected = { it == settings.barWeightGrams },
                unit = settings.unit,
                onClick = { onEvent(SettingsIntent.SetBarWeight(it)) },
            )
            SectionTitle(Res.string.settings_plates)
            ChipRow(
                options = PlateCalculator.defaultPlates(settings.unit),
                selected = { it in settings.availablePlatesGrams },
                unit = settings.unit,
                onClick = { onEvent(SettingsIntent.TogglePlate(it)) },
            )
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            SwitchRow(Res.string.settings_keep_screen_on, settings.keepScreenOn) {
                onEvent(SettingsIntent.SetKeepScreenOn(it))
            }
            SwitchRow(
                Res.string.settings_rest_sound,
                settings.restSound
            ) { onEvent(SettingsIntent.SetRestSound(it)) }
            SwitchRow(Res.string.settings_rest_vibration, settings.restVibration) {
                onEvent(SettingsIntent.SetRestVibration(it))
            }
            SharingSection(settings.shareName.orEmpty()) { onEvent(SettingsIntent.SetShareName(it)) }
            dataSections()
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            SectionTitle(Res.string.settings_integrations)
            integrations()
            if (state.crashReportsAvailable) {
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                SectionTitle(Res.string.settings_privacy)
                SwitchRow(
                    label = Res.string.settings_crash_reports,
                    checked = state.crashReports,
                    supporting = Res.string.settings_crash_reports_hint,
                ) { onEvent(SettingsIntent.SetCrashReports(it)) }
            }
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            AppTextButton(onClick = onAbout, modifier = Modifier.padding(horizontal = 8.dp)) {
                Text(stringResource(Res.string.settings_about))
            }
            AppTextButton(onClick = onCredits, modifier = Modifier.padding(horizontal = 8.dp)) {
                Text(stringResource(Res.string.settings_credits))
            }
        }
    }
}

/** Settings → Data: export, then import. */
@Composable
private fun DataSections() {
    DataExportSection()
    HorizontalDivider(Modifier.padding(vertical = 8.dp))
    DataImportSection()
}

@Suppress("MagicNumber") // Common bar weights.
private fun barOptions(unit: WeightUnit): List<Long> = when (unit) {
    WeightUnit.KG -> listOf(20_000L, 15_000L, 10_000L, 7_000L)
    WeightUnit.LB -> listOf(45.0, 35.0, 25.0, 15.0).map { Weights.lbToGrams(it) }
}

@Composable
private fun SectionTitle(text: StringResource) {
    Text(
        stringResource(text),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipRow(options: List<Long>, selected: (Long) -> Boolean, unit: WeightUnit, onClick: (Long) -> Unit) {
    val unitLabel = stringResource(if (unit == WeightUnit.KG) Res.string.unit_kg else Res.string.unit_lb)
    FlowRow(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { grams ->
            AppFilterChip(
                selected = selected(grams),
                onClick = { onClick(grams) },
                label = { Text("${Weights.format(grams, unit)} $unitLabel") },
            )
        }
    }
}

@Composable
private fun SwitchRow(
    label: StringResource,
    checked: Boolean,
    supporting: StringResource? = null,
    onChange: (Boolean) -> Unit,
) {
    ListItem(
        headlineContent = { Text(stringResource(label)) },
        supportingContent = supporting?.let { { Text(stringResource(it)) } },
        trailingContent = { Switch(checked = checked, onCheckedChange = onChange) },
        modifier = Modifier.fillMaxWidth(),
    )
}

/**
 * Credits: the exercise catalogue and food database attributions (translated summaries of the bundled
 * ATTRIBUTION.md and FOODS_ATTRIBUTION.md), the app
 * licence and the font licences, read from the bundled files. Licence texts stay in English (their legal form).
 */
@Composable
fun CreditsScreen(onBack: () -> Unit) {
    var license by remember { mutableStateOf("") }
    var fonts by remember { mutableStateOf(emptyList<FontLicence>()) }
    LaunchedEffect(Unit) {
        license = Res.readBytes("files/LICENSE.txt").decodeToString().reflowed()
        // The OFL keeps its own line breaks (banner, headings, numbered conditions).
        fonts = readFontLicences().map { it.copy(text = it.text.replace("\r\n", "\n").trim()) }
    }
    BackScaffold(Res.string.credits_title, onBack) { modifier ->
        Column(
            modifier.fillMaxSize().centeredContent().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HalteraLogo(size = 72.dp, modifier = Modifier.align(Alignment.CenterHorizontally))
            Text(stringResource(Res.string.credits_catalog), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(Res.string.credits_catalog_text), style = MaterialTheme.typography.bodyMedium)
            HorizontalDivider()
            Text(stringResource(Res.string.credits_foods), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(Res.string.credits_foods_text), style = MaterialTheme.typography.bodyMedium)
            HorizontalDivider()
            Text(stringResource(Res.string.credits_license), style = MaterialTheme.typography.titleMedium)
            Text(license, style = MaterialTheme.typography.bodySmall)
            HorizontalDivider()
            Text(stringResource(Res.string.credits_fonts), style = MaterialTheme.typography.titleMedium)
            fonts.forEach { font ->
                Text(font.family, style = MaterialTheme.typography.titleSmall)
                Text(font.text, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

/**
 * Joins the hard-wrapped lines of a licence text into paragraphs so it wraps to the screen: blank lines
 * separate paragraphs, single line breaks become spaces.
 */
internal fun String.reflowed(): String = replace("\r\n", "\n")
    .split(Regex("\n\\s*\n"))
    .joinToString("\n\n") { paragraph -> paragraph.lines().joinToString(" ") { it.trim() }.trim() }
    .trim()

/** "Your name for shared routines" (core design §10.1): stored as typed; blank shares no name. */
@Composable
private fun SharingSection(name: String, onChange: (String) -> Unit) {
    HorizontalDivider(Modifier.padding(vertical = 8.dp))
    SectionTitle(Res.string.settings_sharing)
    AppOutlinedTextField(
        value = name,
        onValueChange = { onChange(it.take(MAX_SHARE_NAME)) },
        label = { Text(stringResource(Res.string.settings_share_name)) },
        supportingText = { Text(stringResource(Res.string.settings_share_name_hint)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    )
    HorizontalDivider(Modifier.padding(vertical = 8.dp))
}
