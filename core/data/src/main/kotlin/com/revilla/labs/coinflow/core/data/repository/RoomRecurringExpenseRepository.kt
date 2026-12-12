package com.revilla.labs.coinflow.core.data.repository

import com.revilla.labs.coinflow.core.database.dao.ExpenseDao
import com.revilla.labs.coinflow.core.database.dao.RecurringExpenseDao
import com.revilla.labs.coinflow.core.domain.repository.RecurringExpenseRepository
import com.revilla.labs.coinflow.core.model.RecurringExpense
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

@Suppress("UnusedPrivateProperty")
class RoomRecurringExpenseRepository @Inject constructor(
    private val recurringExpenseDao: RecurringExpenseDao,
    private val expenseDao: ExpenseDao,
) : RecurringExpenseRepository {

    override fun observeRecurringExpenses(): Flow<List<RecurringExpense>> = flowOf(emptyList())

    override fun observeRecurringExpense(id: Long): Flow<RecurringExpense?> = flowOf(null)

    override suspend fun addRecurringExpense(recurringExpense: RecurringExpense): Long = 0

    override suspend fun updateRecurringExpense(recurringExpense: RecurringExpense) = Unit

    override suspend fun deleteRecurringExpense(id: Long) = Unit
}
