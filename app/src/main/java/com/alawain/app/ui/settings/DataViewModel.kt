package com.alawain.app.ui.settings

import android.database.SQLException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.alawain.app.AlaWainApplication
import com.alawain.app.data.DataManager
import com.alawain.app.domain.SampleNote
import kotlinx.coroutines.launch
import java.io.IOException

/** Actions on all the data at once. Each one reports whether it worked. */
class DataViewModel(private val data: DataManager) : ViewModel() {

    fun showSample(notes: Map<SampleNote, String>, onResult: (Boolean) -> Unit) =
        report(onResult) { data.showSample(notes) }

    fun showOwn(onResult: (Boolean) -> Unit) = report(onResult) { data.showOwn() }

    fun deleteOwn(onResult: (Boolean) -> Unit) = report(onResult) { data.deleteOwn() }

    private fun report(onResult: (Boolean) -> Unit, action: suspend () -> Unit) {
        viewModelScope.launch {
            onResult(
                try {
                    action()
                    true
                } catch (_: SQLException) {
                    false
                } catch (_: IOException) {
                    // The switch between own and sample data is a saved setting, and a full disk can refuse it.
                    false
                },
            )
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as AlaWainApplication
                DataViewModel(app.container.dataManager)
            }
        }
    }
}
