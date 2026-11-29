package com.footballanalytics.domain.usecase

import com.footballanalytics.domain.model.Player
import com.footballanalytics.domain.model.Team
import com.footballanalytics.domain.repository.MatchRepository
import javax.inject.Inject

class GetTeamDetailsUseCase @Inject constructor(
    private val repository: MatchRepository
) {
    operator fun invoke(teamId: Int): Result<Team> = repository.getTeamById(teamId)

    fun getSquad(teamId: Int): Result<List<Player>> = repository.getTeamSquad(teamId)
}