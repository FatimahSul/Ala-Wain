package com.alawain.app.ui.navigation

import androidx.annotation.StringRes
import com.alawain.app.R
import kotlinx.serialization.Serializable

@Serializable data object HomeRoute
@Serializable data object ActivityRoute
@Serializable data object InsightsRoute
@Serializable data object BudgetRoute
@Serializable data object AddTransactionRoute
@Serializable data object SettingsRoute

/** The four screens in the bottom bar, in reading order. */
enum class Tab(val route: Any, @param:StringRes val label: Int) {
    HOME(HomeRoute, R.string.nav_home),
    ACTIVITY(ActivityRoute, R.string.nav_activity),
    INSIGHTS(InsightsRoute, R.string.nav_insights),
    BUDGET(BudgetRoute, R.string.nav_budget),
}
