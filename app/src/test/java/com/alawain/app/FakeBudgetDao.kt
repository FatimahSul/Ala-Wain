package com.alawain.app

import com.alawain.app.data.BudgetDao
import com.alawain.app.data.SentAlert
import com.alawain.app.domain.BudgetChange
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.LocalDate

/** Keeps budgets in a list. The real queries are tested on an emulator in BudgetDaoTest. */
class FakeBudgetDao : BudgetDao {
    val changes = MutableStateFlow<List<BudgetChange>>(emptyList())
    private val sent = mutableSetOf<SentAlert>()

    override fun observeAll() = changes

    override suspend fun deleteFrom(scope: String, date: LocalDate) {
        changes.value = changes.value.filterNot { it.scope == scope && it.effectiveFrom >= date }
    }

    override suspend fun insert(change: BudgetChange) {
        changes.value += change
    }

    override suspend fun forgetAlertsFrom(scope: String, date: LocalDate) {
        sent.removeAll { it.scope == scope && it.cycleStart >= date }
    }

    override suspend fun sentAlerts(cycleStart: LocalDate) = sent.filter { it.cycleStart == cycleStart }

    override suspend fun rememberAlerts(alerts: List<SentAlert>) {
        sent += alerts
    }

    override suspend fun deleteAllBudgets() {
        changes.value = emptyList()
    }

    override suspend fun deleteAllAlerts() = sent.clear()
}
