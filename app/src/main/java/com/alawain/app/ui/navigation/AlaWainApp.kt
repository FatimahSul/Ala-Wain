package com.alawain.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.alawain.app.R
import com.alawain.app.data.AppSettings
import com.alawain.app.data.Appearance
import com.alawain.app.data.ThemeName
import com.alawain.app.ui.common.UnderConstructionScreen
import com.alawain.app.ui.settings.SettingsScreen
import com.alawain.app.ui.theme.AppTheme

/** The whole app below the theme: one bar, and the screen the user is on. */
@Composable
fun AlaWainApp(
    settings: AppSettings,
    onThemeChange: (ThemeName) -> Unit,
    onAppearanceChange: (Appearance) -> Unit,
    navController: NavHostController = rememberNavController(),
) {
    val entry by navController.currentBackStackEntryAsState()
    val currentTab = Tab.entries.firstOrNull { entry?.destination?.hasRoute(it.route::class) == true }

    Scaffold(
        containerColor = AppTheme.colors.ground,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (currentTab != null) {
                BottomBar(
                    selected = currentTab,
                    onSelect = navController::openTab,
                    onAdd = { navController.openOnce(AddTransactionRoute) },
                )
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding),
        ) {
            composable<HomeRoute> {
                UnderConstructionScreen(stringResource(R.string.app_name)) {
                    SettingsButton(onClick = { navController.openOnce(SettingsRoute) })
                }
            }
            composable<ActivityRoute> { UnderConstructionScreen(stringResource(R.string.nav_activity)) }
            composable<InsightsRoute> { UnderConstructionScreen(stringResource(R.string.nav_insights)) }
            composable<BudgetRoute> { UnderConstructionScreen(stringResource(R.string.nav_budget)) }
            composable<AddTransactionRoute> {
                UnderConstructionScreen(stringResource(R.string.action_add)) {
                    TextButton(onClick = { navController.goBackFrom<AddTransactionRoute>() }) {
                        Text(stringResource(R.string.action_cancel), color = AppTheme.colors.link)
                    }
                }
            }
            composable<SettingsRoute> {
                SettingsScreen(
                    settings = settings,
                    onThemeChange = onThemeChange,
                    onAppearanceChange = onAppearanceChange,
                    onDone = { navController.goBackFrom<SettingsRoute>() },
                )
            }
        }
    }
}

/** Switches tab without piling up copies of it, and brings back where the user was in it. */
private fun NavHostController.openTab(tab: Tab) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private fun NavHostController.openOnce(route: Any) = navigate(route) { launchSingleTop = true }

/** Closes a screen once, even if its button is tapped twice while it is closing. */
private inline fun <reified T : Any> NavHostController.goBackFrom() {
    if (currentDestination?.hasRoute(T::class) == true) popBackStack()
}

@Composable
private fun SettingsButton(onClick: () -> Unit) {
    val colors = AppTheme.colors
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(colors.soft)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_settings),
            contentDescription = stringResource(R.string.settings_title),
            tint = colors.ink,
            modifier = Modifier.size(20.dp),
        )
    }
}
