package com.alawain.app.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.alawain.app.BuildConfig
import com.alawain.app.R
import com.alawain.app.data.AppSettings
import com.alawain.app.data.Appearance
import com.alawain.app.data.ThemeName
import com.alawain.app.domain.Money
import com.alawain.app.domain.SampleNote
import com.alawain.app.ui.budget.BudgetScreen
import com.alawain.app.ui.budget.BudgetViewModel
import com.alawain.app.ui.budget.alertText
import com.alawain.app.ui.common.LightStatusBarIcons
import com.alawain.app.ui.common.SampleBanner
import com.alawain.app.ui.common.label
import com.alawain.app.ui.entry.EntryResult
import com.alawain.app.ui.entry.EntryScreen
import com.alawain.app.ui.entry.EntryViewModel
import com.alawain.app.ui.home.HomeScreen
import com.alawain.app.ui.home.HomeViewModel
import com.alawain.app.ui.insights.InsightsScreen
import com.alawain.app.ui.insights.InsightsViewModel
import com.alawain.app.ui.list.ListScreen
import com.alawain.app.ui.list.ListViewModel
import com.alawain.app.ui.settings.DataViewModel
import com.alawain.app.ui.settings.SettingsScreen
import com.alawain.app.ui.theme.AppTheme

/** The whole app below the theme: one bar, short messages, and the screen the user is on. */
@Composable
fun AlaWainApp(
    settings: AppSettings,
    onThemeChange: (ThemeName) -> Unit,
    onAppearanceChange: (Appearance) -> Unit,
    onCycleStartDayChange: (Int) -> Unit,
    onBudgetAlertsChange: (Boolean) -> Unit,
    navController: NavHostController = rememberNavController(),
) {
    val entry by navController.currentBackStackEntryAsState()
    val currentTab = Tab.entries.firstOrNull { entry?.destination?.hasRoute(it.route::class) == true }
    val messages: MessageViewModel = viewModel(factory = MessageViewModel.Factory)
    val data: DataViewModel = viewModel(factory = DataViewModel.Factory)
    val snackbar = remember { SnackbarHostState() }
    val message by messages.message.collectAsStateWithLifecycle()
    ShowMessages(
        message = message,
        snackbar = snackbar,
        onUndo = messages::undo,
        onOpenBudget = { navController.openTab(Tab.BUDGET) },
        onDone = messages::dismiss,
    )

    val sampleNotes = SampleNote.entries.associateWith { stringResource(it.label) }
    // Changing the data always ends on the home screen, where the change shows.
    val goHomeOrExplain = { worked: Boolean ->
        if (worked) navController.popBackStack(HomeRoute, inclusive = false) else messages.show(AppMessage.DataFailed())
        Unit
    }
    val showSample = {
        messages.clear()
        data.showSample(sampleNotes, goHomeOrExplain)
        Unit
    }
    val showOwn = {
        messages.clear()
        data.showOwn(goHomeOrExplain)
        Unit
    }

    Scaffold(
        containerColor = AppTheme.colors.ground,
        // Each screen keeps clear of the system bars itself, because the entry screen colours that area.
        contentWindowInsets = WindowInsets(0),
        snackbarHost = {
            SnackbarHost(snackbar, if (currentTab == null) Modifier.navigationBarsPadding() else Modifier) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(18.dp),
                    containerColor = AppTheme.colors.hero,
                    contentColor = AppTheme.colors.onHero,
                    actionColor = AppTheme.colors.onHero,
                )
            }
        },
        bottomBar = {
            if (currentTab != null) {
                Column {
                    if (settings.sampleData) SampleBanner(onLeave = showOwn)
                    BottomBar(
                        selected = currentTab,
                        onSelect = navController::openTab,
                        onAdd = { navController.openOnce(EntryRoute()) },
                    )
                }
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
                val viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
                val state by viewModel.state.collectAsStateWithLifecycle()
                HomeScreen(
                    state = state,
                    onOpenSettings = {
                        messages.clearUnlessUndo()
                        navController.openOnce(SettingsRoute)
                    },
                    onOpenActivity = { navController.openTab(Tab.ACTIVITY) },
                    onOpenInsights = { navController.openTab(Tab.INSIGHTS) },
                    onOpen = { navController.openOnce(EntryRoute(it.id)) },
                    onAdd = { navController.openOnce(EntryRoute()) },
                    onTrySample = showSample,
                )
            }
            composable<ActivityRoute> {
                val viewModel: ListViewModel = viewModel(factory = ListViewModel.Factory)
                val filter by viewModel.filter.collectAsStateWithLifecycle()
                val content by viewModel.content.collectAsStateWithLifecycle()
                ListScreen(
                    filter = filter,
                    content = content,
                    onFilterChange = viewModel::changeFilter,
                    onClearFilters = viewModel::clearFilters,
                    onOpen = { navController.openOnce(EntryRoute(it.id)) },
                    onAdd = { navController.openOnce(EntryRoute()) },
                )
            }
            composable<InsightsRoute> {
                val viewModel: InsightsViewModel = viewModel(factory = InsightsViewModel.Factory)
                val state by viewModel.state.collectAsStateWithLifecycle()
                InsightsScreen(state, onAdd = { navController.openOnce(EntryRoute()) }, onTrySample = showSample)
            }
            composable<BudgetRoute> {
                val viewModel: BudgetViewModel = viewModel(factory = BudgetViewModel.Factory)
                val state by viewModel.state.collectAsStateWithLifecycle()
                val failed by viewModel.failed.collectAsStateWithLifecycle()
                BudgetScreen(state, failed, onSetLimit = viewModel::setLimit)
            }
            composable<EntryRoute> { backStackEntry ->
                val id = backStackEntry.toRoute<EntryRoute>().transactionId
                val viewModel: EntryViewModel = viewModel(factory = EntryViewModel.factory(id))
                val state by viewModel.state.collectAsStateWithLifecycle()

                LightStatusBarIcons()
                LaunchedEffect(state.finished) {
                    when (val result = state.finished) {
                        null -> return@LaunchedEffect
                        is EntryResult.Saved ->
                            messages.show(result.alert?.let { AppMessage.Budget(it) } ?: AppMessage.Saved())
                        is EntryResult.Deleted -> messages.show(AppMessage.Deleted(result.transaction))
                        EntryResult.Missing -> Unit
                    }
                    navController.goBackFrom<EntryRoute>()
                }
                EntryScreen(
                    state = state,
                    onEdit = viewModel::edit,
                    onSave = viewModel::save,
                    onDelete = viewModel::delete,
                    onCancel = { navController.goBackFrom<EntryRoute>() },
                )
            }
            composable<SettingsRoute> {
                SettingsScreen(
                    settings = settings,
                    versionName = BuildConfig.VERSION_NAME,
                    onThemeChange = onThemeChange,
                    onAppearanceChange = onAppearanceChange,
                    onCycleStartDayChange = onCycleStartDayChange,
                    onBudgetAlertsChange = onBudgetAlertsChange,
                    onShowSample = showSample,
                    onShowOwn = showOwn,
                    onDeleteAll = {
                        messages.clear()
                        data.deleteOwn { worked ->
                            goHomeOrExplain(worked)
                            if (worked) messages.show(AppMessage.AllDeleted())
                        }
                    },
                    onDone = { navController.goBackFrom<SettingsRoute>() },
                )
            }
        }
    }
}

@Composable
private fun ShowMessages(
    message: AppMessage?,
    snackbar: SnackbarHostState,
    onUndo: (AppMessage.Deleted) -> Unit,
    onOpenBudget: () -> Unit,
    onDone: (AppMessage) -> Unit,
) {
    val text = when (message) {
        null -> return
        is AppMessage.Saved -> stringResource(R.string.message_saved)
        is AppMessage.Deleted ->
            stringResource(R.string.message_deleted, Money.format(message.transaction.amountHalalas))
        is AppMessage.UndoFailed -> stringResource(R.string.error_undo)
        is AppMessage.AllDeleted -> stringResource(R.string.message_all_deleted)
        is AppMessage.DataFailed -> stringResource(R.string.error_data)
        is AppMessage.Budget -> alertText(message.alert)
    }
    val action = when (message) {
        is AppMessage.Deleted -> stringResource(R.string.action_undo)
        is AppMessage.Budget -> stringResource(R.string.nav_budget)
        else -> null
    }
    LaunchedEffect(message) {
        val result = snackbar.showSnackbar(
            message = text,
            actionLabel = action,
            duration = if (action != null) SnackbarDuration.Long else SnackbarDuration.Short,
        )
        if (result == SnackbarResult.ActionPerformed) {
            when (message) {
                is AppMessage.Deleted -> onUndo(message)
                is AppMessage.Budget -> onOpenBudget()
                else -> Unit
            }
        }
        onDone(message)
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
