package com.revilla.labs.coinflow.feature.statistics.impl.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.revilla.labs.coinflow.feature.statistics.api.StatisticsKey
import com.revilla.labs.coinflow.feature.statistics.impl.statistics.StatisticsScreen
import com.revilla.labs.coinflow.feature.statistics.impl.statistics.StatisticsUiState
import com.revilla.labs.coinflow.feature.statistics.impl.statistics.StatisticsViewModel

fun EntryProviderScope<NavKey>.statisticsEntries() {
    entry<StatisticsKey> {
        val viewModel = hiltViewModel<StatisticsViewModel>()
        val uiState by viewModel.uiState.observeAsState(StatisticsUiState())
        StatisticsScreen(uiState = uiState, onAction = viewModel::onAction)
    }
}
