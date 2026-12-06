package com.revilla.labs.coinflow.feature.expense.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class EditExpenseKey(val expenseId: Long) : NavKey
