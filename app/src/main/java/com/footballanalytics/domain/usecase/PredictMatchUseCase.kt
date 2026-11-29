package com.footballanalytics.domain.usecase

import com.footballanalytics.domain.model.MatchPrediction
import com.footballanalytics.domain.repository.PredictionRepository
import javax.inject.Inject
import com.footballanalytics.domain.model.Result

class PredictMatchUseCase @Inject constructor(
    private val repository: PredictionRepository
) {
    suspend operator fun invoke(matchId: Int): Result<MatchPrediction> = repository.getMatchPrediction(matchId)

    suspend fun predictCustom(homeTeamId: Int, awayTeamId: Int, competitionId: Int? = null): Result<MatchPrediction> =
        repository.predictMatch(homeTeamId, awayTeamId, competitionId)
}