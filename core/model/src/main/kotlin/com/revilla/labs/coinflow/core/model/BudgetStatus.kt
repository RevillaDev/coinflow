package com.revilla.labs.coinflow.core.model

enum class BudgetStatus {
    ON_TRACK,
    NEAR_LIMIT,
    OVER_BUDGET;

    companion object {
        private const val NEAR_LIMIT_PERCENTAGE = 85L
        private const val WHOLE_PERCENTAGE = 100L

        fun of(spent: Money, limit: Money): BudgetStatus = when {
            spent > limit -> OVER_BUDGET
            spent > Money.ZERO && spent.reaches(NEAR_LIMIT_PERCENTAGE, of = limit) -> NEAR_LIMIT
            else -> ON_TRACK
        }

        private fun Money.reaches(percentage: Long, of: Money): Boolean =
            minorUnits * WHOLE_PERCENTAGE >= of.minorUnits * percentage
    }
}
