package com.footballanalytics.domain.usecase

import com.footballanalytics.domain.model.Match
import com.footballanalytics.domain.repository.MatchRepository
import javax.inject.Inject

class GetMatchesUseCase @Inject constructor(
    private val repository: MatchRepository
) {
    suspend operator fun invoke(
        competitionId: String? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
        status: String? = null,
        limit: Int? = null
    ): Result<List<Match>> = repository.getMatches(competitionId, dateFrom, dateTo, status, limit)
}