package com.revilla.labs.coinflow.core.database.query

import com.revilla.labs.coinflow.core.model.Category

data class CategoryTotal(
    val category: Category,
    val totalMinorUnits: Long,
)
