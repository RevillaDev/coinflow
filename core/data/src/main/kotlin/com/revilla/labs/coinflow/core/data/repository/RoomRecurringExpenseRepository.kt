package com.revilla.labs.coinflow.core.data.repository

import com.revilla.labs.coinflow.core.data.mapper.toEntity
import com.revilla.labs.coinflow.core.data.mapper.toRecurringExpense
import com.revilla.labs.coinflow.core.database.dao.ExpenseDao
import com.revilla.labs.coinflow.core.database.dao.RecurringExpenseDao
import com.revilla.labs.coinflow.core.domain.repository.RecurringExpenseRepository
import com.revilla.labs.coinflow.core.model.RecurringExpense
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomRecurringExpenseRepository @Inject constructor(
    private val recurringExpenseDao: RecurringExpenseDao,
    private val expenseDao: ExpenseDao,
) : RecurringExpenseRepository {

    override fun observeRecurringExpenses(): Flow<List<RecurringExpense>> =
        recurringExpenseDao.observeAll().map { entities -> entities.map { entity -> entity.toRecurringExpense() } }

    override fun observeRecurringExpense(id: Long): Flow<RecurringExpense?> =
        recurringExpenseDao.observeById(id).map { entity -> entity?.toRecurringExpense() }

    override suspend fun addRecurringExpense(recurringExpense: RecurringExpense): Long =
        recurringExpenseDao.insert(recurringExpense.toEntity())

    override suspend fun updateRecurringExpense(recurringExpense: RecurringExpense) =
        recurringExpenseDao.update(recurringExpense.toEntity())

    override suspend fun deleteRecurringExpense(id: Long) {
        expenseDao.clearRecurringExpense(id)
        recurringExpenseDao.deleteById(id)
    }
}
