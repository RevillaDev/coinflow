package com.revilla.labs.coinflow.core.model

enum class BudgetStatus {
    ON_TRACK,
    NEAR_LIMIT,
    OVER_BUDGET;

    companion object {
        fun of(spent: Money, limit: Money): BudgetStatus = ON_TRACK
    }
}
