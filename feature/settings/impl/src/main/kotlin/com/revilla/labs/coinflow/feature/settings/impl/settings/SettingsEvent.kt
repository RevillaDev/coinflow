package com.revilla.labs.coinflow.feature.settings.impl.settings

sealed interface SettingsEvent {
    data object NavigateToRecurringExpenses : SettingsEvent
    data object NavigateBack : SettingsEvent
}
