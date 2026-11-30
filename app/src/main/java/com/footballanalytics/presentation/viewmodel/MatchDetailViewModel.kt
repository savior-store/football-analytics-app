package com.footballanalytics.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.footballanalytics.domain.model.HeadToHeadData
import com.footballanalytics.domain.model.Match
import com.footballanalytics.domain.model.MatchPrediction
import com.footballanalytics.domain.model.UiState
import com.footballanalytics.domain.usecase.GetHeadToHeadUseCase
import com.footballanalytics.domain.usecase.GetTeamMatchesUseCase
import com.footballanalytics.domain.usecase.GetMatchByIdUseCase
import com.footballanalytics.domain.usecase.PredictMatchUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MatchDetailViewModel @Inject constructor(
    private val getMatchByIdUseCase: GetMatchByIdUseCase,
    private val getTeamMatchesUseCase: GetTeamMatchesUseCase,
    private val getHeadToHeadUseCase: GetHeadToHeadUseCase,
    private val predictMatchUseCase: PredictMatchUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<MatchDetailData>>(
        UiState.Loading("جاري تحميل تفاصيل المباراة...")
    )
    val uiState: StateFlow<UiState<MatchDetailData>> = _uiState

    data class MatchDetailData(
        val match: Match,
        val headToHead: HeadToHeadData? = null,
        val prediction: MatchPrediction? = null,
        val homeTeamRecentForm: List<Match> = emptyList(),
        val awayTeamRecentForm: List<Match> = emptyList()
    )

    fun loadMatchDetails(matchId: Int) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading("جاري التحميل...")

            val matchResult = getMatchByIdUseCase(matchId)
            if (matchResult.isFailure) {
                _uiState.value = UiState.Error(matchResult.exceptionOrNull()?.message ?: "فشل تحميل المباراة")
                return@launch
            }

            val match = matchResult.getOrNull()!!
            loadAdditionalData(match)
        }
    }

    private suspend fun loadAdditionalData(match: Match) {
        coroutineScope {
            // Load head-to-head, prediction, and recent form in parallel
            val h2hDeferred = async { getHeadToHeadUseCase(match.id) }
            val predictionDeferred = async { predictMatchUseCase(match.id) }
            val homeFormDeferred = async { getTeamMatchesUseCase(match.homeTeam.id, null, 5, null, null) }
            val awayFormDeferred = async { getTeamMatchesUseCase(match.awayTeam.id, null, 5, null, null) }

            val h2hResult = h2hDeferred.await()
            val predictionResult = predictionDeferred.await()
            val homeFormResult = homeFormDeferred.await()
            val awayFormResult = awayFormDeferred.await()

            val data = MatchDetailData(
                match = match,
                headToHead = if (h2hResult.isSuccess) h2hResult.getOrNull() else null,
                prediction = if (predictionResult.isSuccess) predictionResult.getOrNull() else null,
                homeTeamRecentForm = if (homeFormResult.isSuccess) homeFormResult.getOrNull()!! else emptyList(),
                awayTeamRecentForm = if (awayFormResult.isSuccess) awayFormResult.getOrNull()!! else emptyList()
            )

            _uiState.value = UiState.Success(data)
        }
    }

    fun refreshPrediction(matchId: Int) {
        viewModelScope.launch {
            val result = predictMatchUseCase(matchId)
            if (result.isSuccess) {
                _uiState.update { current ->
                    if (current is UiState.Success) {
                        current.copy(data = current.data.copy(prediction = result.getOrNull()))
                    } else current
                }
            }
        }
    }

    private inline fun <T> kotlin.Result<T>.getOrNull(): T? = if (isSuccess) getOrThrow() else null
}