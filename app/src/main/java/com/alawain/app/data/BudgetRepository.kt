package com.alawain.app.data

import com.alawain.app.domain.BudgetAlert
import com.alawain.app.domain.BudgetChange
import com.alawain.app.domain.BudgetLine
import com.alawain.app.domain.Category
import com.alawain.app.domain.Cycle
import com.alawain.app.domain.Transaction
import com.alawain.app.domain.TransactionType
import com.alawain.app.domain.limitsFor
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/** @param source the database in use, like in [TransactionRepository]. */
@OptIn(ExperimentalCoroutinesApi::class)
class BudgetRepository(
    private val source: Flow<BudgetDao>,
    private val transactions: TransactionRepository,
    private val settings: SettingsRepository,
) {
    constructor(dao: BudgetDao, transactions: TransactionRepository, settings: SettingsRepository) :
        this(flowOf(dao), transactions, settings)

    /** The null key is the total budget. */
    fun observeLimits(cycle: Cycle): Flow<Map<Category?, Long>> =
        source.flatMapLatest { it.observeAll() }.map { it.limitsFor(cycle) }

    /** Applies to [cycle] and the ones after it. Null removes the limit. Earlier cycles keep theirs. */
    suspend fun setLimit(category: Category?, halalas: Long?, cycle: Cycle) {
        source.first().replaceFrom(BudgetChange(BudgetChange.scopeOf(category), cycle.start, halalas))
    }

    /** Call after saving [saved]. Returns what to tell the user, once per limit and threshold in a cycle. */
    suspend fun alertAfter(saved: Transaction, today: LocalDate): BudgetAlert? {
        val preferences = settings.settings.first()
        val cycle = Cycle.containing(today, preferences.cycleStartDay)
        val matters = saved.type == TransactionType.EXPENSE && saved.date in cycle.start..cycle.end
        if (!preferences.budgetAlerts || !matters) return null

        val limits = observeLimits(cycle).first()
        val expenses = transactions.observeBetween(cycle.start, cycle.end).first()
            .filter { it.type == TransactionType.EXPENSE }
        val lines = listOf(null, saved.category).mapNotNull { category ->
            val limit = limits[category] ?: return@mapNotNull null
            val spent = expenses.filter { category == null || it.category == category }.sumOf { it.amountHalalas }
            BudgetLine(category, limit, spent)
        }
        val dao = source.first()
        val sent = dao.sentAlerts(cycle.start)
        val alert = BudgetAlert.next(
            lines = lines,
            sent = lines.associate { line ->
                val scope = BudgetChange.scopeOf(line.category)
                line.category to sent.filter { it.scope == scope }.map { it.threshold }.toSet()
            },
        ) ?: return null

        // Passing 100% in one go also counts as having passed 80%.
        val passed = BudgetAlert.THRESHOLDS.filter { it <= alert.threshold }
        val scope = BudgetChange.scopeOf(alert.line.category)
        dao.rememberAlerts(passed.map { SentAlert(cycle.start, scope, it) })
        return alert
    }
}
