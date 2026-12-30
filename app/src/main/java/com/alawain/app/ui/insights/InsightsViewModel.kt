package com.alawain.app.ui.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.alawain.app.AlaWainApplication
import com.alawain.app.data.BudgetRepository
import com.alawain.app.data.SettingsRepository
import com.alawain.app.data.TransactionRepository
import com.alawain.app.domain.Analytics
import com.alawain.app.domain.Cycle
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

sealed interface InsightsUiState {
    data object Loading : InsightsUiState

    /** Nothing has been recorded at all. */
    data class Empty(val cycle: Cycle) : InsightsUiState
    data class Ready(val analytics: Analytics) : InsightsUiState
}

class InsightsViewModel(
    private val repository: TransactionRepository,
    private val budgets: BudgetRepository,
    settings: SettingsRepository,
    private val today: () -> LocalDate = LocalDate::now,
) : ViewModel() {

    /** Starts over when the screen returns after a while, like the home screen, so the date is never old. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<InsightsUiState> = settings.settings
        .map { it.cycleStartDay }
        .distinctUntilChanged()
        .flatMapLatest(::observe)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InsightsUiState.Loading)

    private fun observe(startDay: Int): Flow<InsightsUiState> {
        val today = today()
        val cycle = Cycle.containing(today, startDay)
        return combine(
            repository.observeBetween(Analytics.cyclesUpTo(cycle).last().start, cycle.end),
            repository.firstDate,
            budgets.observeLimits(cycle),
        ) { transactions, firstDate, limits ->
            if (firstDate == null) {
                InsightsUiState.Empty(cycle)
            } else {
                InsightsUiState.Ready(Analytics.of(transactions, cycle, today, firstDate, limits[null]))
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as AlaWainApplication
                InsightsViewModel(
                    app.container.transactionRepository,
                    app.container.budgetRepository,
                    app.container.settingsRepository,
                )
            }
        }
    }
}
