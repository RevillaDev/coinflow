package com.revilla.labs.coinflow.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.revilla.labs.coinflow.core.model.BudgetScope
import java.time.YearMonth

@Entity(
    tableName = "budgets",
    indices = [Index(value = ["month", "scope"], unique = true)],
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val month: YearMonth,
    val scope: BudgetScope,
    @ColumnInfo(name = "limit_minor_units")
    val limitMinorUnits: Long,
)
