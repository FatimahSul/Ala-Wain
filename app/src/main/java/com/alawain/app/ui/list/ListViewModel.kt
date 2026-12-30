package com.alawain.app.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.alawain.app.AlaWainApplication
import com.alawain.app.data.SettingsRepository
import com.alawain.app.data.TransactionRepository
import com.alawain.app.domain.DayGroup
import com.alawain.app.domain.TransactionFilter
import com.alawain.app.domain.groupByDay
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate

sealed interface ListContent {
    data object Loading : ListContent

    /** Nothing has been recorded at all. */
    data object Empty : ListContent

    /** There are transactions, but none fits the search and filters. */
    data object NoMatch : ListContent
    data class Days(val days: List<DayGroup>) : ListContent
}

class ListViewModel(
    repository: TransactionRepository,
    settings: SettingsRepository,
    private val today: () -> LocalDate = LocalDate::now,
) : ViewModel() {

    private val _filter = MutableStateFlow(TransactionFilter())

    /** Kept apart from [content], so typing in the search box never waits for the database. */
    val filter: StateFlow<TransactionFilter> = _filter

    @OptIn(ExperimentalCoroutinesApi::class)
    val content: StateFlow<ListContent> = combine(
        combine(_filter, settings.settings) { filter, saved -> filter to saved.cycleStartDay }
            .flatMapLatest { (filter, startDay) -> repository.observe(filter, today(), startDay) }
            .map { it.groupByDay() },
        repository.hasAny,
    ) { days, hasAny ->
        when {
            !hasAny -> ListContent.Empty
            days.isEmpty() -> ListContent.NoMatch
            else -> ListContent.Days(days)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListContent.Loading)

    fun changeFilter(change: (TransactionFilter) -> TransactionFilter) = _filter.update(change)

    fun clearFilters() {
        _filter.value = TransactionFilter()
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as AlaWainApplication
                ListViewModel(app.container.transactionRepository, app.container.settingsRepository)
            }
        }
    }
}
