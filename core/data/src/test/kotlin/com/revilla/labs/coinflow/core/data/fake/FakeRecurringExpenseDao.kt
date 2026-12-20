package com.revilla.labs.coinflow.core.data.fake

import com.revilla.labs.coinflow.core.database.dao.RecurringExpenseDao
import com.revilla.labs.coinflow.core.database.entity.RecurringExpenseEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeRecurringExpenseDao : RecurringExpenseDao {

    private val recurringExpenses = MutableStateFlow<List<RecurringExpenseEntity>>(emptyList())
    private var nextId = 1L

    val storedRecurringExpenses: List<RecurringExpenseEntity>
        get() = recurringExpenses.value

    override suspend fun insert(recurringExpense: RecurringExpenseEntity): Long {
        val id = nextId++
        recurringExpenses.update { stored -> stored + recurringExpense.copy(id = id) }
        return id
    }

    override suspend fun update(recurringExpense: RecurringExpenseEntity) {
        recurringExpenses.update { stored ->
            stored.map { current -> if (current.id == recurringExpense.id) recurringExpense else current }
        }
    }

    override suspend fun deleteById(id: Long) {
        recurringExpenses.update { stored -> stored.filterNot { recurring -> recurring.id == id } }
    }

    override fun observeById(id: Long): Flow<RecurringExpenseEntity?> =
        recurringExpenses.map { stored -> stored.firstOrNull { recurring -> recurring.id == id } }

    override fun observeAll(): Flow<List<RecurringExpenseEntity>> =
        recurringExpenses.map { stored -> stored.sortedWith(compareBy({ it.dayOfMonth }, { it.id })) }
}
