package com.alawain.app.ui.entry

import android.database.SQLException
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.alawain.app.AlaWainApplication
import com.alawain.app.data.TransactionRepository
import com.alawain.app.domain.BudgetAlert
import com.alawain.app.domain.Transaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class EntryUiState(
    val form: EntryForm,
    val isEditing: Boolean,
    val isLoading: Boolean = false,
    val isBusy: Boolean = false,
    val problems: Set<EntryProblem> = emptySet(),
    val failure: EntryFailure? = null,
    val finished: EntryResult? = null,
)

enum class EntryFailure { SAVE, DELETE }

sealed interface EntryResult {
    /** With a budget alert when this expense caused one. */
    data class Saved(val alert: BudgetAlert? = null) : EntryResult
    data class Deleted(val transaction: Transaction) : EntryResult

    /** The transaction no longer exists, so there is nothing to edit. */
    data object Missing : EntryResult
}

class EntryViewModel(
    private val transactionId: Long,
    private val repository: TransactionRepository,
    private val savedState: SavedStateHandle,
    today: LocalDate = LocalDate.now(),
    private val now: () -> Long = System::currentTimeMillis,
    private val alertAfter: suspend (Transaction) -> BudgetAlert? = { null },
) : ViewModel() {

    private data class Progress(
        val isLoading: Boolean = false,
        val isBusy: Boolean = false,
        val problems: Set<EntryProblem> = emptySet(),
        val failure: EntryFailure? = null,
        val finished: EntryResult? = null,
    )

    private val isEditing = transactionId != NEW
    private val form = savedState.getMutableStateFlow(FORM_KEY, EntryForm(date = today))
    private val progress = MutableStateFlow(Progress(isLoading = isEditing))
    private var original: Transaction? = null

    val state: StateFlow<EntryUiState> = combine(form, progress, ::toUiState)
        .stateIn(viewModelScope, SharingStarted.Eagerly, toUiState(form.value, progress.value))

    init {
        if (isEditing) loadOriginal()
    }

    private fun loadOriginal() {
        viewModelScope.launch {
            val found = repository.find(transactionId)
            if (found == null) {
                progress.update { it.copy(finished = EntryResult.Missing) }
                return@launch
            }
            original = found
            // After Android restores the screen, the user's unsaved changes win.
            if (savedState.get<Boolean>(LOADED_KEY) != true) {
                form.value = EntryForm.from(found)
                savedState[LOADED_KEY] = true
            }
            progress.update { it.copy(isLoading = false) }
        }
    }

    fun edit(change: (EntryForm) -> EntryForm) {
        form.update(change)
        // A message goes away as soon as its problem is fixed, and none appears while typing.
        progress.update { it.copy(problems = it.problems intersect form.value.problems(), failure = null) }
    }

    fun save() {
        if (progress.value.isBusy || progress.value.isLoading) return
        val transaction = form.value.toTransaction(
            id = transactionId,
            createdAt = original?.createdAt ?: now(),
        )
        if (transaction == null) {
            progress.update { it.copy(problems = form.value.problems()) }
            return
        }
        finishWith(EntryFailure.SAVE) {
            repository.save(transaction)
            EntryResult.Saved(alertOrNull(transaction))
        }
    }

    fun delete() {
        val transaction = original ?: return
        if (progress.value.isBusy) return
        finishWith(EntryFailure.DELETE) {
            repository.delete(transaction)
            EntryResult.Deleted(transaction)
        }
    }

    /** The expense is already saved here, so a problem with the alert must not look like a failed save. */
    private suspend fun alertOrNull(transaction: Transaction): BudgetAlert? = try {
        alertAfter(transaction)
    } catch (_: SQLException) {
        null
    }

    /** Stays busy after success, so a second tap while the screen closes does nothing. */
    private fun finishWith(failure: EntryFailure, action: suspend () -> EntryResult) {
        progress.update { it.copy(isBusy = true, failure = null) }
        viewModelScope.launch {
            try {
                val result = action()
                progress.update { it.copy(finished = result) }
            } catch (_: SQLException) {
                progress.update { it.copy(isBusy = false, failure = failure) }
            }
        }
    }

    private fun toUiState(form: EntryForm, progress: Progress) = EntryUiState(
        form = form,
        isEditing = isEditing,
        isLoading = progress.isLoading,
        isBusy = progress.isBusy,
        problems = progress.problems,
        failure = progress.failure,
        finished = progress.finished,
    )

    companion object {
        const val NEW = 0L
        private const val FORM_KEY = "form"
        private const val LOADED_KEY = "loaded"

        fun factory(transactionId: Long): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as AlaWainApplication
                EntryViewModel(
                    transactionId = transactionId,
                    repository = app.container.transactionRepository,
                    savedState = createSavedStateHandle(),
                    alertAfter = { app.container.budgetRepository.alertAfter(it, LocalDate.now()) },
                )
            }
        }
    }
}
