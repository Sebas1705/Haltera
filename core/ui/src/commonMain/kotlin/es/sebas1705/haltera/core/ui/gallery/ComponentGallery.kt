package es.sebas1705.haltera.core.ui.gallery

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import es.sebas1705.haltera.core.ui.components.AppCard
import es.sebas1705.haltera.core.ui.components.AppFilterChip
import es.sebas1705.haltera.core.ui.components.AppOutlinedTextField
import es.sebas1705.haltera.core.ui.components.AppTextButton
import es.sebas1705.haltera.core.ui.components.ExerciseFilterBar
import es.sebas1705.haltera.core.ui.components.FilterChipSpec
import es.sebas1705.haltera.core.ui.components.HalteraLogo
import es.sebas1705.haltera.core.ui.components.HealthDisclaimer
import es.sebas1705.haltera.core.ui.components.HealthDisclaimerKind
import es.sebas1705.haltera.core.ui.components.PrBadge
import es.sebas1705.haltera.core.ui.components.appCardColors
import es.sebas1705.haltera.core.ui.theme.HalteraTheme
import es.sebas1705.haltera.core.ui.theme.tabularFigures

// Sample content for the theme and component galleries. They exist for previews and screenshot tests (the
// reference for every theme change), so the sample text is not localised.

private const val SAMPLE_PROGRESS = 0.6f

/** Every text style of the theme, the brand colours and the Material colour roles the app relies on. */
@Composable
internal fun ThemeGallery(modifier: Modifier = Modifier) {
    Column(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TypeScale()
        Swatches(
            "Brand",
            listOf(
                "accent" to HalteraTheme.colors.accent,
                "accentText" to HalteraTheme.colors.accentText,
                "accentContainer" to HalteraTheme.colors.accentContainer,
                "success" to HalteraTheme.colors.success,
                "warning" to HalteraTheme.colors.warning,
                "error" to HalteraTheme.colors.error,
                "prGold" to HalteraTheme.colors.prGold,
            ),
        )
        val scheme = MaterialTheme.colorScheme
        Swatches(
            "Material",
            listOf(
                "primary" to scheme.primary,
                "primaryContainer" to scheme.primaryContainer,
                "secondaryContainer" to scheme.secondaryContainer,
                "tertiary" to scheme.tertiary,
                "background" to scheme.background,
                "surface" to scheme.surface,
                "containerLow" to scheme.surfaceContainerLow,
                "container" to scheme.surfaceContainer,
                "containerHigh" to scheme.surfaceContainerHigh,
                "outlineVariant" to scheme.outlineVariant,
            ),
        )
    }
}

@Composable
private fun TypeScale() {
    val type = MaterialTheme.typography
    val styles: List<Pair<String, TextStyle>> = listOf(
        "Display 142.5" to type.displaySmall.tabularFigures(),
        "Headline 3 × 8" to type.headlineSmall,
        "Title large" to type.titleLarge,
        "Title medium" to type.titleMedium,
        "Body large: the logbook" to type.bodyLarge,
        "Body medium: any date" to type.bodyMedium,
        "Label large" to type.labelLarge,
        "Label medium" to type.labelMedium,
    )
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        styles.forEach { (text, style) -> Text(text, style = style) }
    }
}

@Composable
private fun Swatches(title: String, colors: List<Pair<String, Color>>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            colors.forEach { (name, color) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(48.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.small)
                            .padding(1.dp)
                            .background(color, MaterialTheme.shapes.small),
                    )
                    Text(name, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

/** The controls and shared components as screens use them: buttons, cards, chips, inputs and badges. */
@Composable
internal fun ComponentGallery(modifier: Modifier = Modifier) {
    Column(modifier.padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Buttons()
            Cards()
            Selection()
        }
        SampleFilterBar()
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AppOutlinedTextField(value = "82.5", onValueChange = {}, label = { Text("Body weight (kg)") })
            LinearProgressIndicator(progress = { SAMPLE_PROGRESS }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                HalteraLogo(size = 48.dp)
                PrBadge()
            }
            HealthDisclaimer(HealthDisclaimerKind.GENERAL)
        }
    }
}

@Composable
private fun Buttons() {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = {}) { Text("Start") }
        FilledTonalButton(onClick = {}) { Text("Tonal") }
        OutlinedButton(onClick = {}) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Text("Outlined")
        }
        AppTextButton(onClick = {}) { Text("Text") }
        Button(onClick = {}, enabled = false) { Text("Disabled") }
    }
}

@Composable
private fun Cards() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppCard(Modifier.fillMaxWidth()) { CardBody("Card", "Push A · 5 exercises") }
        AppCard(
            Modifier.fillMaxWidth(),
            colors = appCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) { CardBody("Highlighted card", "This week: 3 sessions") }
        AppCard(
            Modifier.fillMaxWidth(),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
        ) { CardBody("Active card", "Last: 100 kg × 5") }
    }
}

@Composable
private fun CardBody(title: String, body: String) {
    Column(Modifier.padding(16.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Selection() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PrimaryTabRow(selectedTabIndex = 0) {
            Tab(
                selected = true,
                onClick = {},
                selectedContentColor = MaterialTheme.colorScheme.onSurface,
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                text = { Text("Activity") },
            )
            Tab(
                selected = false,
                onClick = {},
                selectedContentColor = MaterialTheme.colorScheme.onSurface,
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                text = { Text("Calendar") },
            )
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppFilterChip(
                selected = true,
                onClick = {},
                label = { Text("Selected") },
                leadingIcon = { Icon(Icons.Filled.Check, contentDescription = null) },
            )
            AppFilterChip(selected = false, onClick = {}, label = { Text("Unselected") })
            AssistChip(onClick = {}, label = { Text("Assist") })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = true, onCheckedChange = {})
            Checkbox(checked = false, onCheckedChange = {})
            Switch(checked = true, onCheckedChange = {})
            Switch(checked = false, onCheckedChange = {})
        }
    }
}

@Composable
private fun SampleFilterBar() {
    ExerciseFilterBar(
        filters = listOf(
            FilterChipSpec("Muscle", "Chest", listOf("Chest", "Back"), { it }, {}),
            FilterChipSpec<String>("Equipment", null, listOf("Barbell"), { it }, {}),
        ),
        anyLabel = "Any",
        clearLabel = "Clear",
        onClear = {},
    )
}
