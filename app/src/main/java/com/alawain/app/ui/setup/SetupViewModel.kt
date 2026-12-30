package com.alawain.app.ui.setup

import android.database.SQLException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.alawain.app.AlaWainApplication
import com.alawain.app.data.BudgetRepository
import com.alawain.app.data.SettingsRepository
import com.alawain.app.domain.Cycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

class SetupViewModel(
    private val settings: SettingsRepository,
    private val budgets: BudgetRepository,
    private val today: () -> LocalDate = LocalDate::now,
) : ViewModel() {

    private val _failed = MutableStateFlow(false)
    val failed: StateFlow<Boolean> = _failed

    /** Marks the setup as done last, so if anything fails the user sees this screen again. */
    fun finish(startDay: Int, budgetHalalas: Long?) {
        viewModelScope.launch {
            _failed.value = try {
                settings.setCycleStartDay(startDay)
                if (budgetHalalas != null) {
                    budgets.setLimit(null, budgetHalalas, Cycle.containing(today(), startDay))
                }
                settings.setSetupDone(true)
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
                SetupViewModel(container.settingsRepository, container.budgetRepository)
            }
        }
    }
}
