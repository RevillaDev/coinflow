package com.revilla.labs.coinflow.feature.settings.impl.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.revilla.labs.coinflow.core.navigation.Navigator
import com.revilla.labs.coinflow.core.ui.event.ObserveEvents
import com.revilla.labs.coinflow.feature.recurring.api.RecurringExpensesKey
import com.revilla.labs.coinflow.feature.settings.api.SettingsKey
import com.revilla.labs.coinflow.feature.settings.impl.settings.SettingsEvent
import com.revilla.labs.coinflow.feature.settings.impl.settings.SettingsScreen
import com.revilla.labs.coinflow.feature.settings.impl.settings.SettingsUiState
import com.revilla.labs.coinflow.feature.settings.impl.settings.SettingsViewModel

fun EntryProviderScope<NavKey>.settingsEntries(navigator: Navigator) {
    entry<SettingsKey> {
        val viewModel = hiltViewModel<SettingsViewModel>()
        val uiState by viewModel.uiState.observeAsState(SettingsUiState())
        ObserveEvents(viewModel.events) { event ->
            when (event) {
                SettingsEvent.NavigateToRecurringExpenses -> navigator.navigate(RecurringExpensesKey)
                SettingsEvent.NavigateBack -> navigator.goBack()
            }
        }
        SettingsScreen(uiState = uiState, onAction = viewModel::onAction)
    }
}
