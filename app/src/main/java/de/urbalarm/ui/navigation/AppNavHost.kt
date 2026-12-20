package de.urbalarm.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import de.urbalarm.ui.screens.alarmeditor.AlarmEditorScreen
import de.urbalarm.ui.screens.alarmeditor.AlarmEditorViewModel
import de.urbalarm.ui.screens.earlywake.EarlyWakeScreen
import de.urbalarm.ui.screens.licenses.LicensesScreen
import de.urbalarm.ui.screens.earlywake.EarlyWakeViewModel
import de.urbalarm.ui.screens.scanner.ScannerMode
import de.urbalarm.ui.screens.scanner.ScannerScreen
import de.urbalarm.ui.screens.setup.SetupScreen
import de.urbalarm.ui.screens.scanner.ScannerViewModel
import de.urbalarm.ui.screens.alarms.AlarmListScreen
import de.urbalarm.ui.screens.codes.CodesScreen
import de.urbalarm.ui.screens.settings.SettingsScreen
import de.urbalarm.ui.screens.stats.StatsScreen

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    appViewModel: AppViewModel = hiltViewModel(),
) {
    // Beim allerersten Start direkt in den Einrichtungsassistenten
    val setupCompleted by appViewModel.setupCompleted.collectAsStateWithLifecycle()
    LaunchedEffect(setupCompleted) {
        if (setupCompleted == false) navController.navigate(AppRoutes.SETUP)
    }

    // Die Statusleiste übernehmen die einzelnen Screens über ihre TopAppBar
    val backStackEntry by navController.currentBackStackEntryAsState()
    val isTopLevel = TopLevelDestination.entries.any { it.route == backStackEntry?.destination?.route }

    Scaffold(
        bottomBar = { if (isTopLevel) AppBottomBar(navController) },
        contentWindowInsets = WindowInsets(0),
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.Alarms.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(TopLevelDestination.Alarms.route) {
                AlarmListScreen(
                    onOpenEditor = { id -> navController.navigate(AppRoutes.alarmEditor(id)) },
                    onEarlyWake = { id -> navController.navigate(AppRoutes.earlyWake(id)) },
                )
            }
            composable(
                route = AppRoutes.ALARM_EDITOR_PATTERN,
                arguments = listOf(navArgument(AlarmEditorViewModel.ARG_ALARM_ID) { type = NavType.LongType }),
            ) {
                AlarmEditorScreen(onClose = { navController.popBackStack() })
            }
            composable(TopLevelDestination.Codes.route) {
                CodesScreen(onOpenScanner = { mode -> navController.navigate(AppRoutes.scanner(mode)) })
            }
            composable(TopLevelDestination.Stats.route) { StatsScreen() }
            composable(TopLevelDestination.Settings.route) {
                SettingsScreen(
                    onOpenSetup = { navController.navigate(AppRoutes.SETUP) },
                    onOpenLicenses = { navController.navigate(AppRoutes.LICENSES) },
                )
            }
            composable(AppRoutes.LICENSES) {
                LicensesScreen(onBack = { navController.popBackStack() })
            }
            composable(AppRoutes.SETUP) {
                SetupScreen(
                    onOpenCodes = { navController.navigate(TopLevelDestination.Codes.route) },
                    onOpenCalibration = { navController.navigate(AppRoutes.scanner(ScannerMode.Calibrate)) },
                    onFinished = { navController.popBackStack(TopLevelDestination.Alarms.route, inclusive = false) },
                )
            }
            composable(
                route = AppRoutes.EARLY_WAKE_PATTERN,
                arguments = listOf(navArgument(EarlyWakeViewModel.ARG_ALARM_ID) { type = NavType.LongType }),
            ) {
                EarlyWakeScreen(onClose = { navController.popBackStack() })
            }
            composable(
                route = AppRoutes.SCANNER_PATTERN,
                arguments = listOf(navArgument(ScannerViewModel.ARG_MODE) { type = NavType.StringType }),
            ) {
                ScannerScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}

@Composable
private fun AppBottomBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    NavigationBar {
        TopLevelDestination.entries.forEach { destination ->
            val selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(destination.route) {
                        // Tabs verhalten sich wie gewohnt: kein endlos wachsender Backstack
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(destination.icon, contentDescription = null) },
                label = { Text(stringResource(destination.labelRes)) },
            )
        }
    }
}
