package com.footballanalytics.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.footballanalytics.domain.model.Competition
import com.footballanalytics.domain.model.Match
import com.footballanalytics.domain.model.MatchStatus
import com.footballanalytics.domain.model.UiState
import com.footballanalytics.domain.usecase.GetCompetitionsUseCase
import com.footballanalytics.domain.usecase.GetMatchesUseCase
import com.footballanalytics.domain.usecase.GetStandingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.footballanalytics.domain.model.FilterOptions
import com.footballanalytics.domain.model.Result
import com.footballanalytics.domain.model.Standing
import kotlinx.coroutines.async

@HiltViewModel
class MainViewModel @Inject constructor(
    private val getCompetitionsUseCase: GetCompetitionsUseCase,
    private val getMatchesUseCase: GetMatchesUseCase,
    private val getStandingsUseCase: GetStandingsUseCase
) : ViewModel() {

    // ==================== State ====================

    private val _uiState = MutableStateFlow<UiState<MainScreenData>>(
        UiState.Loading("جاري تحميل البيانات...")
    )
    val uiState: StateFlow<UiState<MainScreenData>> = _uiState

    private val _selectedCompetition = MutableStateFlow<Competition?>(null)
    val selectedCompetition: StateFlow<Competition?> = _selectedCompetition

    private val _filterOptions = MutableStateFlow<FilterOptions>(FilterOptions())
    val filterOptions: StateFlow<FilterOptions> = _filterOptions

    // ==================== Data Classes ====================

    data class MainScreenData(
        val competitions: List<Competition> = emptyList(),
        val matches: List<Match> = emptyList(),
        val standings: List<Standing> = emptyList(),
        val liveMatches: List<Match> = emptyList()
    )

    // ==================== Actions ====================

    fun loadInitialData() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading("جاري تحميل البطولات...")
            loadCompetitions()
        }
    }

    private fun loadCompetitions() {
        viewModelScope.launch {
            val result = getCompetitionsUseCase()
            if (result.isSuccess) {
                val competitions = result.getOrNull()!!
                _uiState.value = UiState.Success(MainScreenData(competitions = competitions))

                // Auto-select first major competition if none selected
                if (_selectedCompetition.value == null) {
                    val majorComp = competitions.firstOrNull { it.type == "LEAGUE" && (it.code == "PL" || it.code == "PD" || it.code == "SA" || it.code == "BL1" || it.code == "FL1" || it.code == "CL") }
                        ?: competitions.firstOrNull { it.type == "LEAGUE" }
                    majorComp?.let { selectCompetition(it) }
                }
            } else {
                _uiState.value = UiState.Error(result.exceptionOrNull()?.message ?: "فشل تحميل البطولات")
            }
        }
    }

    fun selectCompetition(competition: Competition) {
        _selectedCompetition.value = competition
        loadCompetitionData(competition.id.toString())
    }

    private fun loadCompetitionData(competitionId: String) {
        viewModelScope.launch {
            _uiState.update { current ->
                when (current) {
                    is UiState.Success -> current.copy(data = current.data.copy(matches = emptyList(), standings = emptyList()))
                    else -> UiState.Loading("جاري تحميل بيانات ${_selectedCompetition.value?.name}...")
                }
            }

            // Load matches and standings in parallel
            val matchesDeferred = viewModelScope.async { getMatchesUseCase(competitionId = competitionId, limit = 50) }
            val standingsDeferred = viewModelScope.async { getStandingsUseCase(competitionId = competitionId) }

            val matchesResult = matchesDeferred.await()
            val standingsResult = standingsDeferred.await()

            val updatedData = _uiState.value.getOrNull()?.data ?: MainScreenData()

            if (matchesResult.isSuccess && standingsResult.isSuccess) {
                val matches = matchesResult.getOrNull()!!
                val standings = standingsResult.getOrNull()!!
                val liveMatches = matches.filter { it.status == MatchStatus.LIVE || it.status == MatchStatus.IN_PLAY }

                _uiState.value = UiState.Success(
                    updatedData.copy(
                        matches = matches,
                        standings = standings,
                        liveMatches = liveMatches
                    )
                )
            } else {
                val errorMsg = matchesResult.exceptionOrNull()?.message
                    ?: standingsResult.exceptionOrNull()?.message
                    ?: "فشل تحميل البيانات"
                _uiState.value = UiState.Error(errorMsg)
            }
        }
    }

    fun refreshCurrentCompetition() {
        _selectedCompetition.value?.let { loadCompetitionData(it.id.toString()) }
    }

    fun updateFilterOptions(options: FilterOptions) {
        _filterOptions.value = options
        // Apply filters would reload data with new params
    }

    // ==================== Helper ====================

    private inline fun <T> Result<T>.getOrNull(): T? = if (isSuccess) getOrThrow() else null
}