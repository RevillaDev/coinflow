package com.revilla.labs.coinflow.core.model

data class CategoryShare(
    val category: Category,
    val amount: Money,
    val percentage: Int,
)
