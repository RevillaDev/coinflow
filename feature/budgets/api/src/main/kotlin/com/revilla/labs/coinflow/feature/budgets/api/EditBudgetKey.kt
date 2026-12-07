package com.revilla.labs.coinflow.feature.budgets.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class EditBudgetKey(val budgetId: Long) : NavKey
