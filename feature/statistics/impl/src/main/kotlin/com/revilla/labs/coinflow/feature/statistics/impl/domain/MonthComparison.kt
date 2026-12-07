package com.revilla.labs.coinflow.feature.statistics.impl.domain

import com.revilla.labs.coinflow.core.model.Category
import java.time.YearMonth

data class MonthComparison(
    val previousMonth: YearMonth,
    val changePercentage: Int,
    val topCategory: Category?,
)
