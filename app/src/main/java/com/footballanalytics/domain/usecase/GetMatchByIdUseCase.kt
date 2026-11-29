package com.footballanalytics.domain.usecase

import com.footballanalytics.domain.model.Match
import com.footballanalytics.domain.repository.MatchRepository
import javax.inject.Inject
import com.footballanalytics.domain.model.Result

class GetMatchByIdUseCase @Inject constructor(
    private val repository: MatchRepository
) {
    suspend operator fun invoke(matchId: Int): Result<Match> = repository.getMatchById(matchId)
}
