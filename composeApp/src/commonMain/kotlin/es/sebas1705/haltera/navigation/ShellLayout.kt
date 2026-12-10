@file:Suppress("MatchingDeclarationName") // The layout and its navigation-mode decision live together.

package es.sebas1705.haltera.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import es.sebas1705.haltera.core.ui.adaptive.HeightClass
import es.sebas1705.haltera.core.ui.adaptive.LocalWindowSize
import es.sebas1705.haltera.core.ui.components.HalteraLogo
import es.sebas1705.haltera.core.ui.components.HalteraTopBar
import es.sebas1705.haltera.core.ui.theme.Spacing
import es.sebas1705.haltera.resources.Res
import es.sebas1705.haltera.resources.settings_title
import org.jetbrains.compose.resources.stringResource

/** How the tabs are presented. */
enum class ShellNavigation { NONE, BOTTOM_BAR, RAIL }

/** No tab chrome on nested screens; otherwise a rail on wide windows and landscape phones, a bottom bar elsewhere. */
fun shellNavigation(onTabRoot: Boolean, useRail: Boolean): ShellNavigation = when {
    !onTabRoot -> ShellNavigation.NONE
    useRail -> ShellNavigation.RAIL
    else -> ShellNavigation.BOTTOM_BAR
}

/**
 * The stateless layout of the app shell around the navigation content. [selected] is the current tab on a tab root
 * and null on nested screens, which draw their own chrome.
 *
 * - Compact windows: a top bar with the tab title and Settings, and a bottom navigation bar.
 * - Rail mode ([useRail]): a navigation rail over the full window height (logo on top, Settings at the foot);
 *   the tab title bar sits over the content pane only. In rail mode the shell places the system-bar and display
 *   cutout insets itself, so the rail background reaches the window edges.
 *
 * [banner] is shown above the content on tab roots. [content] receives the modifier that fills the free space.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShellLayout(
    selected: Tab?,
    useRail: Boolean,
    onSelectTab: (Tab) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    banner: @Composable () -> Unit = {},
    content: @Composable (Modifier) -> Unit,
) {
    val navigation = shellNavigation(onTabRoot = selected != null, useRail = useRail)
    val title = selected?.let { stringResource(it.label) }
    val settingsLabel = stringResource(Res.string.settings_title)
    Scaffold(
        modifier = modifier,
        topBar = {
            if (navigation == ShellNavigation.BOTTOM_BAR && title != null) {
                HalteraTopBar(title = title, actions = { SettingsAction(settingsLabel, onOpenSettings) })
            }
        },
        bottomBar = {
            if (navigation == ShellNavigation.BOTTOM_BAR) ShellBottomBar(selected, onSelectTab)
        },
        // Rail windows place the system insets themselves, so the rail reaches the window edges.
        contentWindowInsets = if (useRail) WindowInsets(0) else ScaffoldDefaults.contentWindowInsets,
    ) { padding ->
        // The shell consumes its insets so nested screens' own Scaffolds and top bars do not add the
        // status and navigation bar insets a second time.
        Row(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            if (navigation == ShellNavigation.RAIL && selected != null) {
                ShellRail(selected, settingsLabel, onSelectTab, onOpenSettings)
            }
            Column(Modifier.weight(1f).windowInsetsPadding(paneInsets(useRail, navigation))) {
                if (navigation == ShellNavigation.RAIL && title != null) {
                    HalteraTopBar(title = title, windowInsets = WindowInsets(0))
                }
                if (navigation != ShellNavigation.NONE) banner()
                content(Modifier.weight(1f))
            }
        }
    }
}

/** System insets for the content pane in rail windows; the rail itself covers the start side when shown. */
@Composable
private fun paneInsets(useRail: Boolean, navigation: ShellNavigation): WindowInsets = when {
    !useRail -> WindowInsets(0)
    navigation == ShellNavigation.RAIL ->
        systemInsets().only(WindowInsetsSides.Vertical + WindowInsetsSides.End)
    else -> systemInsets()
}

@Composable
private fun systemInsets(): WindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)

@Composable
private fun SettingsAction(label: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) { Icon(Icons.Filled.Settings, contentDescription = label) }
}

@Composable
private fun ShellBottomBar(selected: Tab?, onSelectTab: (Tab) -> Unit) {
    NavigationBar {
        Tab.entries.forEach { item ->
            NavigationBarItem(
                selected = item == selected,
                onClick = { onSelectTab(item) },
                icon = { Icon(item.icon, contentDescription = null) },
                label = { Text(stringResource(item.label)) },
            )
        }
    }
}

/**
 * The full-height rail: the Haltera mark as a decorative header, the five tabs and Settings, which is not a tab and
 * is never selected. Settings is pinned at the foot; on a short window ([compact]) everything shares one scrolling
 * column instead, so no destination is cut off or hidden.
 */
@Composable
private fun ShellRail(
    selected: Tab,
    settingsLabel: String,
    onSelectTab: (Tab) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val compact = LocalWindowSize.current.height == HeightClass.COMPACT
    NavigationRail(
        header = { HalteraLogo(size = if (compact) 32.dp else 40.dp) },
        windowInsets = systemInsets().only(WindowInsetsSides.Start + WindowInsetsSides.Vertical),
    ) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 0.dp else Spacing.xs),
        ) {
            Tab.entries.forEach { item ->
                NavigationRailItem(
                    selected = item == selected,
                    onClick = { onSelectTab(item) },
                    icon = { Icon(item.icon, contentDescription = null) },
                    label = { Text(stringResource(item.label)) },
                )
            }
            if (compact) SettingsItem(settingsLabel, onOpenSettings)
        }
        if (!compact) SettingsItem(settingsLabel, onOpenSettings)
    }
}

@Composable
private fun SettingsItem(label: String, onClick: () -> Unit) {
    NavigationRailItem(
        selected = false,
        onClick = onClick,
        icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
        label = { Text(label) },
    )
}
