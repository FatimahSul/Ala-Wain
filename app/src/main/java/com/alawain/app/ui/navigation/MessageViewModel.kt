package com.alawain.app.ui.navigation

import android.database.SQLException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.alawain.app.AlaWainApplication
import com.alawain.app.data.TransactionRepository
import com.alawain.app.domain.BudgetAlert
import com.alawain.app.domain.Transaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Not data objects on purpose: saving twice in a row must show two messages. */
sealed interface AppMessage {
    class Saved : AppMessage
    class Deleted(val transaction: Transaction) : AppMessage
    class UndoFailed : AppMessage
    class AllDeleted : AppMessage
    class DataFailed : AppMessage
    class Budget(val alert: BudgetAlert) : AppMessage
}

/** The short message at the bottom. It outlives the screen that caused it, so undo keeps working. */
class MessageViewModel(private val repository: TransactionRepository) : ViewModel() {

    private val _message = MutableStateFlow<AppMessage?>(null)
    val message: StateFlow<AppMessage?> = _message

    fun show(message: AppMessage) {
        _message.value = message
    }

    /** Only clears the message that finished, not a newer one that replaced it. */
    fun dismiss(shown: AppMessage) {
        _message.compareAndSet(shown, null)
    }

    /** An undo must not put a transaction into other data, or bring one back after everything was deleted. */
    fun clear() {
        _message.value = null
    }

    /** Settings has buttons where the message shows, and it would catch their taps. An undo is worth keeping. */
    fun clearUnlessUndo() {
        if (_message.value !is AppMessage.Deleted) clear()
    }

    fun undo(deleted: AppMessage.Deleted) {
        viewModelScope.launch {
            try {
                repository.save(deleted.transaction)
            } catch (_: SQLException) {
                show(AppMessage.UndoFailed())
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as AlaWainApplication
                MessageViewModel(app.container.transactionRepository)
            }
        }
    }
}
