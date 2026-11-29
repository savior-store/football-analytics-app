package com.footballanalytics.domain.usecase

import com.footballanalytics.domain.model.Match
import com.footballanalytics.domain.repository.MatchRepository
import javax.inject.Inject

class GetTeamMatchesUseCase @Inject constructor(
    private val repository: MatchRepository
) {
    operator fun invoke(
        teamId: Int,
        status: String? = null,
        limit: Int? = null,
        dateFrom: String? = null,
        dateTo: String? = null
    ): Result<List<Match>> = repository.getTeamMatches(teamId, status, limit, dateFrom, dateTo)
}