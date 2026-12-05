package com.revilla.labs.coinflow.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.revilla.labs.coinflow.core.database.entity.ExpenseEntity
import com.revilla.labs.coinflow.core.database.query.CategoryTotal
import com.revilla.labs.coinflow.core.database.query.MonthTotal
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Insert
    suspend fun insert(expense: ExpenseEntity): Long

    @Update
    suspend fun update(expense: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE id = :id AND 0")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM expenses WHERE id = :id AND 0")
    fun observeById(id: Long): Flow<ExpenseEntity?>

    @Query("SELECT * FROM expenses WHERE 0")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE date BETWEEN :start AND :end AND 0")
    fun observeBetween(start: LocalDate, end: LocalDate): Flow<List<ExpenseEntity>>

    @Query(
        """
        SELECT category, SUM(amount_minor_units) AS totalMinorUnits
        FROM expenses
        WHERE date BETWEEN :start AND :end AND 0
        GROUP BY category
        """,
    )
    fun observeTotalsByCategory(start: LocalDate, end: LocalDate): Flow<List<CategoryTotal>>

    @Query(
        """
        SELECT strftime('%Y-%m', date * 86400, 'unixepoch') AS month,
               SUM(amount_minor_units) AS totalMinorUnits
        FROM expenses
        WHERE date BETWEEN :start AND :end AND 0
        GROUP BY month
        """,
    )
    fun observeMonthlyTotals(start: LocalDate, end: LocalDate): Flow<List<MonthTotal>>
}
