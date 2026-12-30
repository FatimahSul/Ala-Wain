package com.alawain.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.alawain.app.AlaWainApplication
import com.alawain.app.data.BudgetRepository
import com.alawain.app.data.SettingsRepository
import com.alawain.app.data.TransactionRepository
import com.alawain.app.domain.Cycle
import com.alawain.app.domain.CycleSummary
import com.alawain.app.domain.Insight
import com.alawain.app.domain.Transaction
import com.alawain.app.domain.insightsFor
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

sealed interface HomeUiState {
    data object Loading : HomeUiState

    /** Nothing has been recorded at all. */
    data class Empty(val cycle: Cycle) : HomeUiState
    data class Ready(
        val summary: CycleSummary,
        val latest: List<Transaction>,
        val limitHalalas: Long?,
        /** The most useful one right now, if there is enough data for any. */
        val insight: Insight?,
    ) : HomeUiState
}

class HomeViewModel(
    private val repository: TransactionRepository,
    private val budgets: BudgetRepository,
    settings: SettingsRepository,
    private val today: () -> LocalDate = LocalDate::now,
) : ViewModel() {

    /**
     * Stops a few seconds after the screen is hidden and starts over when it returns.
     * That also asks for today's date again, so a phone left overnight wakes up on the right day.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<HomeUiState> = settings.settings
        .map { it.cycleStartDay }
        .distinctUntilChanged()
        .flatMapLatest(::observe)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState.Loading)

    private fun observe(startDay: Int): Flow<HomeUiState> {
        val today = today()
        val cycle = Cycle.containing(today, startDay)
        return combine(
            repository.observeBetween(cycle.previous.start, cycle.end),
            repository.observeLatest(LATEST_COUNT),
            repository.firstDate,
            budgets.observeLimits(cycle),
        ) { transactions, latest, firstDate, limits ->
            if (firstDate == null) {
                HomeUiState.Empty(cycle)
            } else {
                HomeUiState.Ready(
                    summary = CycleSummary.of(transactions, cycle, today, firstDate),
                    latest = latest,
                    limitHalalas = limits[null],
                    insight = insightsFor(transactions, cycle, today, firstDate, limits[null]).firstOrNull(),
                )
            }
        }
    }

    companion object {
        private const val LATEST_COUNT = 5

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as AlaWainApplication
                HomeViewModel(
                    app.container.transactionRepository,
                    app.container.budgetRepository,
                    app.container.settingsRepository,
                )
            }
        }
    }
}
