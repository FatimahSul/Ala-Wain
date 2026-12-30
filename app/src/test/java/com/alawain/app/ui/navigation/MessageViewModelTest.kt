package com.alawain.app.ui.navigation

import com.alawain.app.FakeTransactionDao
import com.alawain.app.data.TransactionRepository
import com.alawain.app.domain.Category
import com.alawain.app.domain.Transaction
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import java.time.LocalDate

class MessageViewModelTest {

    @Test
    fun `opening settings clears a message but keeps an undo`() {
        val messages = MessageViewModel(TransactionRepository(FakeTransactionDao()))
        messages.show(AppMessage.Saved())
        messages.clearUnlessUndo()
        assertNull(messages.message.value)

        val deleted = AppMessage.Deleted(
            Transaction(
                type = Category.DINING.type,
                amountHalalas = 100,
                category = Category.DINING,
                date = LocalDate.of(2027, 1, 5),
                createdAt = 0,
            ),
        )
        messages.show(deleted)
        messages.clearUnlessUndo()
        assertSame(deleted, messages.message.value)
    }
}
