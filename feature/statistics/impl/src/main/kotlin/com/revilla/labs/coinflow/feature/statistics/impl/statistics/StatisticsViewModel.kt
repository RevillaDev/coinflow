package com.revilla.labs.coinflow.feature.statistics.impl.statistics

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.revilla.labs.coinflow.feature.statistics.impl.domain.ObserveStatisticsUseCase
import com.revilla.labs.coinflow.feature.statistics.impl.domain.StatisticsPeriod
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StatisticsViewModel @Inject constructor(
    observeStatistics: ObserveStatisticsUseCase,
) : ViewModel() {

    private val period = MutableStateFlow(StatisticsPeriod.MONTH)

    val uiState: LiveData<StatisticsUiState> = period
        .flatMapLatest { selected -> observeStatistics(selected) }
        .map { statistics ->
            StatisticsUiState(
                period = statistics.period,
                total = statistics.total,
                categoryShares = statistics.categoryShares,
                monthlyTrend = statistics.monthlyTrend,
                monthlyAverage = statistics.monthlyAverage,
                monthComparison = statistics.monthComparison,
                isLoading = false,
            )
        }
        .asLiveData()

    fun onAction(action: StatisticsAction) {
        when (action) {
            is StatisticsAction.PeriodSelected -> period.value = action.period
        }
    }
}
