package es.sebas1705.haltera.core.ui.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import es.sebas1705.haltera.core.ui.components.EmptyNote
import es.sebas1705.haltera.core.ui.components.EmptyState
import es.sebas1705.haltera.core.ui.components.HalteraTopBar
import es.sebas1705.haltera.core.ui.components.InfoButton
import es.sebas1705.haltera.core.ui.components.LinearMeter
import es.sebas1705.haltera.core.ui.components.NumberText
import es.sebas1705.haltera.core.ui.components.SectionCard
import es.sebas1705.haltera.core.ui.components.SectionHeader
import es.sebas1705.haltera.core.ui.components.StatCard
import es.sebas1705.haltera.core.ui.icons.HalteraIcons
import es.sebas1705.haltera.core.ui.theme.HalteraTheme
import es.sebas1705.haltera.core.ui.theme.Spacing

private const val SAMPLE_STEPS = 0.72f
private const val SAMPLE_PROTEIN = 0.45f

/**
 * The screen patterns built from the shared components: top bar, section headers and cards, stat tiles, meters,
 * empty states and the app's own icons. Sample text is not localised (see [ComponentGallery]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PatternGallery(modifier: Modifier = Modifier) {
    Column(modifier.padding(bottom = Spacing.md)) {
        HalteraTopBar(
            title = "Progress",
            subtitle = "Last 30 days",
            onBack = {},
            actions = { IconButton(onClick = {}) { Icon(Icons.Filled.Settings, contentDescription = null) } },
            windowInsets = WindowInsets(0),
        )
        Column(Modifier.padding(horizontal = Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            SectionHeader(
                "Volume",
                trailing = { InfoButton(contentDescription = "How is it calculated?", onClick = {}) }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                StatCard("Total volume", "12,480", Modifier.weight(1f), unit = "kg", supporting = "+8% vs previous")
                StatCard("Sessions", "14", Modifier.weight(1f), supporting = "3.5 a week", onClick = {})
            }
            SectionCard(title = "Today", subtitle = "Steps and protein") {
                Meter("Steps", "7,214 / 10,000", SAMPLE_STEPS, null)
                Meter("Protein", "72 / 160 g", SAMPLE_PROTEIN, HalteraTheme.colors.success)
            }
            AppIcons()
            EmptyNote("Log two sessions to see a trend.")
        }
        EmptyState(
            title = "No routines yet",
            body = "Create one or log a free session; routines are optional.",
            icon = HalteraIcons.Dumbbell,
            action = { OutlinedButton(onClick = {}) { Text("New routine") } },
        )
    }
}

@Composable
private fun Meter(label: String, value: String, fraction: Float, color: Color?) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            NumberText(value, style = MaterialTheme.typography.bodyMedium)
        }
        if (color == null) LinearMeter(fraction) else LinearMeter(fraction, color = color)
    }
}

@Composable
private fun AppIcons() {
    val icons = listOf(
        HalteraIcons.Dumbbell,
        HalteraIcons.TrendingUp,
        HalteraIcons.Nutrition,
        HalteraIcons.FileImport,
        HalteraIcons.Barcode,
        HalteraIcons.QrCode,
        HalteraIcons.Statistics,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
        icons.forEach { Icon(it, contentDescription = it.name) }
    }
}
