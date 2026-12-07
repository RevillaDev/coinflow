package com.revilla.labs.coinflow.feature.home.impl.domain

import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money

data class CategoryShare(
    val category: Category,
    val amount: Money,
    val percentage: Int,
)
