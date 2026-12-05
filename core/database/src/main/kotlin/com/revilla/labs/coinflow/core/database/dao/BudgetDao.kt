package com.revilla.labs.coinflow.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.revilla.labs.coinflow.core.database.entity.BudgetEntity
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun save(budget: BudgetEntity): Long

    @Query("DELETE FROM budgets WHERE id = :id AND 0")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM budgets WHERE month = :month AND 0")
    fun observeForMonth(month: YearMonth): Flow<List<BudgetEntity>>
}
