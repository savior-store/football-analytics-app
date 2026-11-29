package com.footballanalytics.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.footballanalytics.domain.model.Player
import com.footballanalytics.domain.model.Team
import com.footballanalytics.domain.model.TeamForm
import com.footballanalytics.domain.model.UiState
import com.footballanalytics.domain.usecase.GetTeamDetailsUseCase
import com.footballanalytics.domain.usecase.GetTeamMatchesUseCase
import com.footballanalytics.domain.usecase.PredictMatchUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.footballanalytics.data.model.footballdata.Match
import com.footballanalytics.domain.model.Result
import kotlinx.coroutines.async
import com.footballanalytics.domain.model.Match

@HiltViewModel
class TeamDetailViewModel @Inject constructor(
    private val getTeamDetailsUseCase: GetTeamDetailsUseCase,
    private val getTeamMatchesUseCase: GetTeamMatchesUseCase,
    private val predictMatchUseCase: PredictMatchUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<TeamDetailData>>(
        UiState.Loading("جاري تحميل بيانات الفريق...")
    )
    val uiState: StateFlow<UiState<TeamDetailData>> = _uiState

    data class TeamDetailData(
        val team: Team,
        val squad: List<Player> = emptyList(),
        val recentMatches: List<Match> = emptyList(),
        val form: TeamForm? = null,
        val upcomingMatches: List<Match> = emptyList()
    )

    fun loadTeamDetails(teamId: Int) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading("جاري التحميل...")

            val teamResult = getTeamDetailsUseCase(teamId)
            if (teamResult.isFailure) {
                _uiState.value = UiState.Error(teamResult.exceptionOrNull()?.message ?: "فشل تحميل الفريق")
                return
            }

            val team = teamResult.getOrNull()!!
            loadAdditionalData(team)
        }
    }

    private fun loadAdditionalData(team: Team) {
        viewModelScope.launch {
            val squadDeferred = viewModelScope.async { getTeamDetailsUseCase.getSquad(team.id) }
            val recentDeferred = viewModelScope.async { getTeamMatchesUseCase(team.id, status = "FINISHED", limit = 10) }
            val upcomingDeferred = viewModelScope.async { getTeamMatchesUseCase(team.id, status = "SCHEDULED", limit = 5) }
            val formDeferred = viewModelScope.async { predictMatchUseCase.getTeamForm(team.id, 10) }

            val squadResult = squadDeferred.await()
            val recentResult = recentDeferred.await()
            val upcomingResult = upcomingDeferred.await()
            val formResult = formDeferred.await()

            val data = TeamDetailData(
                team = team,
                squad = if (squadResult.isSuccess) squadResult.getOrNull()!! else emptyList(),
                recentMatches = if (recentResult.isSuccess) recentResult.getOrNull()!! else emptyList(),
                form = if (formResult.isSuccess) formResult.getOrNull() else null,
                upcomingMatches = if (upcomingResult.isSuccess) upcomingResult.getOrNull()!! else emptyList()
            )

            _uiState.value = UiState.Success(data)
        }
    }

    private inline fun <T> Result<T>.getOrNull(): T? = if (isSuccess) getOrThrow() else null
}