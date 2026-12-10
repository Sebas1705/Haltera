@file:Suppress("MatchingDeclarationName") // Route objects and their graph builder live together.

package es.sebas1705.haltera.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import es.sebas1705.haltera.account.CloudBackupCard
import es.sebas1705.haltera.core.ui.adaptive.LocalWindowSize
import es.sebas1705.haltera.core.ui.icons.HalteraIcons
import es.sebas1705.haltera.feature.exercises.navigation.ExerciseDetailRoute
import es.sebas1705.haltera.feature.exercises.navigation.ExercisesRoute
import es.sebas1705.haltera.feature.exercises.navigation.exercisesGraph
import es.sebas1705.haltera.feature.nutrition.navigation.NutritionRoute
import es.sebas1705.haltera.feature.nutrition.navigation.nutritionGraph
import es.sebas1705.haltera.feature.progress.navigation.ExerciseProgressRoute
import es.sebas1705.haltera.feature.progress.navigation.ProgressRoute
import es.sebas1705.haltera.feature.progress.navigation.progressGraph
import es.sebas1705.haltera.feature.routines.navigation.RoutinesRoute
import es.sebas1705.haltera.feature.routines.navigation.routinesGraph
import es.sebas1705.haltera.feature.session.navigation.SessionRoute
import es.sebas1705.haltera.feature.session.navigation.sessionGraph
import es.sebas1705.haltera.feature.today.navigation.TodayRoute
import es.sebas1705.haltera.feature.today.navigation.todayGraph
import es.sebas1705.haltera.resources.Res
import es.sebas1705.haltera.resources.tab_exercises
import es.sebas1705.haltera.resources.tab_nutrition
import es.sebas1705.haltera.resources.tab_progress
import es.sebas1705.haltera.resources.tab_routines
import es.sebas1705.haltera.resources.tab_today
import es.sebas1705.haltera.settings.SettingsRoute
import es.sebas1705.haltera.settings.settingsGraph
import es.sebas1705.haltera.share.IncomingRoutineChannel
import kotlin.reflect.KClass
import org.jetbrains.compose.resources.StringResource
import org.koin.compose.koinInject

/** The five tabs (spec §7, nutrition design §4). Their routes are the features' top-level route objects. */
enum class Tab(val route: Any, val routeClass: KClass<*>, val label: StringResource, val icon: ImageVector) {
    TODAY(TodayRoute, TodayRoute::class, Res.string.tab_today, Icons.Filled.Home),
    ROUTINES(RoutinesRoute, RoutinesRoute::class, Res.string.tab_routines, Icons.AutoMirrored.Filled.List),
    EXERCISES(ExercisesRoute, ExercisesRoute::class, Res.string.tab_exercises, HalteraIcons.Dumbbell),
    NUTRITION(NutritionRoute, NutritionRoute::class, Res.string.tab_nutrition, HalteraIcons.Nutrition),
    PROGRESS(ProgressRoute, ProgressRoute::class, Res.string.tab_progress, HalteraIcons.TrendingUp),
}

private fun NavDestination?.currentTab(): Tab? =
    Tab.entries.firstOrNull { tab -> this?.hierarchy?.any { it.hasRoute(tab.routeClass) } == true }

/**
 * App shell: tab navigation on the five tab roots (see [ShellLayout]); nested feature screens and the
 * live session draw their own chrome. The tabs are a bottom bar on compact windows and a full-height
 * navigation rail on medium/expanded widths and on landscape phones.
 */
@Composable
fun MainShell(navController: NavHostController = rememberNavController()) {
    val backStack by navController.currentBackStackEntryAsState()
    val tab = backStack?.destination?.currentTab()
    val onTabRoot = tab != null && backStack?.destination?.hasRoute(tab.routeClass) == true
    val useRail = LocalWindowSize.current.useNavigationRail
    ShowIncomingRoutine(navController)

    ShellLayout(
        selected = if (onTabRoot) tab else null,
        useRail = useRail,
        onSelectTab = { navController.navigateToTab(it) },
        onOpenSettings = { navController.navigate(SettingsRoute) },
        banner = {
            // One-time cloud copy question (or notice) on top of Today; it dismisses itself.
            if (tab == Tab.TODAY) {
                CloudBackupCard(onOpenSettings = { navController.navigate(SettingsRoute) })
            }
        },
    ) { contentModifier ->
        ShellNavHost(navController, contentModifier)
    }
}

/** A routine opened from outside the app: the Routines tab root shows its import preview. */
@Composable
private fun ShowIncomingRoutine(navController: NavHostController) {
    val incoming by koinInject<IncomingRoutineChannel>().value.collectAsState()
    LaunchedEffect(incoming) {
        if (incoming != null) {
            navController.navigate(RoutinesRoute) {
                popUpTo(navController.graph.findStartDestination().id)
                launchSingleTop = true
            }
        }
    }
}

@Composable
private fun ShellNavHost(navController: NavHostController, modifier: Modifier) {
    NavHost(navController = navController, startDestination = TodayRoute, modifier = modifier) {
        val openSession: (String) -> Unit = { id -> navController.navigate(SessionRoute(id)) }
        todayGraph(
            navController,
            onOpenSession = openSession,
            onOpenNutrition = { navController.navigateToTab(Tab.NUTRITION) },
        )
        routinesGraph(navController)
        exercisesGraph(navController)
        nutritionGraph(navController)
        progressGraph(
            navController,
            onOpenSession = openSession,
            // The exercise name in a saved session and the exercise progress open its detail (and its Restore banner).
            onOpenExerciseDetail = { exerciseId ->
                navController.navigate(ExerciseDetailRoute(exerciseId)) { launchSingleTop = true }
            },
        )
        sessionGraph(
            navController,
            onFinished = { navController.popBackStack(TodayRoute, inclusive = false) },
            // Opened on top of the session, which stays on the back stack (and keeps running): back returns to it.
            onOpenExerciseProgress = { exerciseId, variantId ->
                navController.navigate(ExerciseProgressRoute(exerciseId, variantId)) { launchSingleTop = true }
            },
            onOpenExerciseDetail = { exerciseId ->
                navController.navigate(ExerciseDetailRoute(exerciseId)) { launchSingleTop = true }
            },
        )
        settingsGraph(navController)
    }
}

/** Switches tab keeping one back stack per tab. */
fun NavHostController.navigateToTab(tab: Tab) = navigate(tab.route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}
