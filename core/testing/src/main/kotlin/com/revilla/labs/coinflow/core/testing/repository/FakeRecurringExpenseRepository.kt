package com.revilla.labs.coinflow.core.testing.repository

import com.revilla.labs.coinflow.core.domain.repository.RecurringExpenseRepository
import com.revilla.labs.coinflow.core.model.RecurringExpense
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeRecurringExpenseRepository : RecurringExpenseRepository {

    private val recurringExpenses = MutableStateFlow<List<RecurringExpense>>(emptyList())
    private var nextId = 1L

    val savedRecurringExpenses: List<RecurringExpense>
        get() = recurringExpenses.value

    var writeFailure: Exception? = null

    override fun observeRecurringExpenses(): Flow<List<RecurringExpense>> =
        recurringExpenses.map { stored -> stored.sortedWith(compareBy({ it.dayOfMonth }, { it.id })) }

    override fun observeRecurringExpense(id: Long): Flow<RecurringExpense?> =
        recurringExpenses.map { stored -> stored.firstOrNull { recurring -> recurring.id == id } }

    override suspend fun addRecurringExpense(recurringExpense: RecurringExpense): Long {
        writeFailure?.let { failure -> throw failure }
        val id = nextId++
        recurringExpenses.update { stored -> stored + recurringExpense.copy(id = id) }
        return id
    }

    override suspend fun updateRecurringExpense(recurringExpense: RecurringExpense) {
        writeFailure?.let { failure -> throw failure }
        recurringExpenses.update { stored ->
            stored.map { current -> if (current.id == recurringExpense.id) recurringExpense else current }
        }
    }

    override suspend fun deleteRecurringExpense(id: Long) {
        writeFailure?.let { failure -> throw failure }
        recurringExpenses.update { stored -> stored.filterNot { recurring -> recurring.id == id } }
    }
}
