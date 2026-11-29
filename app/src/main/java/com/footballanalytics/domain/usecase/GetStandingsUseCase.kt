package com.footballanalytics.domain.usecase

import com.footballanalytics.domain.model.Standing
import com.footballanalytics.domain.repository.MatchRepository
import javax.inject.Inject
import com.footballanalytics.domain.model.Result

class GetStandingsUseCase @Inject constructor(
    private val repository: MatchRepository
) {
    suspend operator fun invoke(competitionId: String, season: Int? = null): Result<List<Standing>> =
        repository.getStandings(competitionId, season)
}