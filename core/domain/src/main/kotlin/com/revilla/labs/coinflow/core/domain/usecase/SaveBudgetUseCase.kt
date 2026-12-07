package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.domain.repository.BudgetRepository
import com.revilla.labs.coinflow.core.model.Budget
import javax.inject.Inject

class SaveBudgetUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
) {

    suspend operator fun invoke(budget: Budget): Long = budgetRepository.saveBudget(budget)
}
