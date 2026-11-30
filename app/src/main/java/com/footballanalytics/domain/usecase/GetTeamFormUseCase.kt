package com.footballanalytics.domain.usecase

import com.footballanalytics.domain.model.TeamForm
import com.footballanalytics.domain.repository.PredictionRepository
import javax.inject.Inject

class GetTeamFormUseCase @Inject constructor(
    private val repository: PredictionRepository
) {
    suspend operator fun invoke(teamId: Int, lastNMatches: Int = 10): Result<TeamForm> =
        repository.getTeamForm(teamId, lastNMatches)
}
