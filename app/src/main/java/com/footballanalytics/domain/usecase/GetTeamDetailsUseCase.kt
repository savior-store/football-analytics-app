package com.footballanalytics.domain.usecase

import com.footballanalytics.domain.model.Player
import com.footballanalytics.domain.model.Team
import com.footballanalytics.domain.repository.MatchRepository
import javax.inject.Inject
import com.footballanalytics.domain.model.Result

class GetTeamDetailsUseCase @Inject constructor(
    private val repository: MatchRepository
) {
    suspend operator fun invoke(teamId: Int): Result<Team> = repository.getTeamById(teamId)

    suspend fun getSquad(teamId: Int): Result<List<Player>> = repository.getTeamSquad(teamId)
}