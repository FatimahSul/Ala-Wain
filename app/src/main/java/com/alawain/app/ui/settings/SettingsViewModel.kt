package com.alawain.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.alawain.app.AlaWainApplication
import com.alawain.app.data.AppSettings
import com.alawain.app.data.Appearance
import com.alawain.app.data.SettingsRepository
import com.alawain.app.data.ThemeName
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {

    /** Null until the saved settings are read, so the app never flashes the wrong theme. */
    val settings: StateFlow<AppSettings?> = repository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun setTheme(theme: ThemeName) {
        viewModelScope.launch { repository.setTheme(theme) }
    }

    fun setAppearance(appearance: Appearance) {
        viewModelScope.launch { repository.setAppearance(appearance) }
    }

    fun setCycleStartDay(day: Int) {
        viewModelScope.launch { repository.setCycleStartDay(day) }
    }

    fun setBudgetAlerts(on: Boolean) {
        viewModelScope.launch { repository.setBudgetAlerts(on) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as AlaWainApplication
                SettingsViewModel(app.container.settingsRepository)
            }
        }
    }
}
