package com.revilla.labs.coinflow.feature.home.impl.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.revilla.labs.coinflow.feature.home.impl.domain.ObserveMonthSummaryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val observeMonthSummary: ObserveMonthSummaryUseCase,
    private val clock: Clock,
) : ViewModel() {

    val uiState: LiveData<HomeUiState> = MutableLiveData(HomeUiState())

    private val _events = Channel<HomeEvent>(Channel.BUFFERED)
    val events: Flow<HomeEvent> = _events.receiveAsFlow()

    fun onAction(action: HomeAction) = Unit
}
