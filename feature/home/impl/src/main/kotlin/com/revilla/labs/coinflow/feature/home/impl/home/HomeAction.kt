package com.revilla.labs.coinflow.feature.home.impl.home

import java.time.YearMonth

sealed interface HomeAction {
    data object MonthSelectorClicked : HomeAction
    data object SettingsClicked : HomeAction
    data class MonthSelected(val month: YearMonth) : HomeAction
    data object MonthPickerDismissed : HomeAction
    data object SeeCategoryDetailClicked : HomeAction
    data object SeeAllTransactionsClicked : HomeAction
    data class TransactionClicked(val expenseId: Long) : HomeAction
}
