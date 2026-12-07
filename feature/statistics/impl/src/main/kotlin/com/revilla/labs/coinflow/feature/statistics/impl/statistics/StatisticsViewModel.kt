package com.revilla.labs.coinflow.feature.statistics.impl.statistics

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.revilla.labs.coinflow.feature.statistics.impl.domain.ObserveStatisticsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val observeStatistics: ObserveStatisticsUseCase,
) : ViewModel() {

    val uiState: LiveData<StatisticsUiState> = MutableLiveData(StatisticsUiState())

    fun onAction(action: StatisticsAction) = Unit
}
