package com.alawain.app.ui.budget

import android.database.SQLException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.alawain.app.AlaWainApplication
import com.alawain.app.data.BudgetRepository
import com.alawain.app.data.SettingsRepository
import com.alawain.app.data.TransactionRepository
import com.alawain.app.domain.BudgetLine
import com.alawain.app.domain.Category
import com.alawain.app.domain.Cycle
import com.alawain.app.domain.CycleSummary
import com.alawain.app.domain.Transaction
import com.alawain.app.domain.TransactionType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class BudgetUiState(
    val summary: CycleSummary,
    /** Null while the user has no total budget. */
    val totalHalalas: Long?,
    /** The fullest first. */
    val categories: List<BudgetLine>,
)

class BudgetViewModel(
    private val transactions: TransactionRepository,
    private val budgets: BudgetRepository,
    private val settings: SettingsRepository,
    private val today: () -> LocalDate = LocalDate::now,
) : ViewModel() {

    private val _failed = MutableStateFlow(false)
    val failed: StateFlow<Boolean> = _failed

    /** Null while loading. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<BudgetUiState?> = settings.settings
        .map { it.cycleStartDay }
        .distinctUntilChanged()
        .flatMapLatest(::observe)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private fun observe(startDay: Int): Flow<BudgetUiState> {
        val today = today()
        val cycle = Cycle.containing(today, startDay)
        return combine(
            transactions.observeBetween(cycle.start, cycle.end),
            budgets.observeLimits(cycle),
        ) { inCycle, limits ->
            BudgetUiState(
                summary = CycleSummary.of(inCycle, cycle, today, firstRecordedDate = null),
                totalHalalas = limits[null],
                categories = linesFor(limits, inCycle),
            )
        }
    }

    private fun linesFor(limits: Map<Category?, Long>, inCycle: List<Transaction>): List<BudgetLine> {
        val spent = inCycle
            .filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.category }
            .mapValues { (_, items) -> items.sumOf { it.amountHalalas } }
        return limits
            .mapNotNull { (category, limit) -> category?.let { BudgetLine(it, limit, spent[it] ?: 0) } }
            .sortedByDescending { it.spentHalalas.toDouble() / it.limitHalalas }
    }

    /** A null category sets the total. A null amount removes the limit. */
    fun setLimit(category: Category?, halalas: Long?) {
        val cycle = state.value?.summary?.cycle ?: return
        viewModelScope.launch {
            _failed.value = try {
                budgets.setLimit(category, halalas, cycle)
                false
            } catch (_: SQLException) {
                true
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as AlaWainApplication).container
                BudgetViewModel(
                    container.transactionRepository,
                    container.budgetRepository,
                    container.settingsRepository,
                )
            }
        }
    }
}
