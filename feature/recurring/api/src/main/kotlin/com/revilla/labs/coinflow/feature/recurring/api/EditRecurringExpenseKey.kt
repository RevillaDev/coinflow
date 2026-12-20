package com.revilla.labs.coinflow.feature.recurring.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class EditRecurringExpenseKey(val recurringExpenseId: Long) : NavKey
