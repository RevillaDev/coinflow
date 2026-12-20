package com.revilla.labs.coinflow.feature.settings.impl.settings

sealed interface SettingsAction {
    data object RecurringExpensesClicked : SettingsAction
    data object BackClicked : SettingsAction
}
