package com.footballanalytics.domain.repository

import com.footballanalytics.domain.model.Competition
import com.footballanalytics.domain.model.HeadToHeadData
import com.footballanalytics.domain.model.Match
import com.footballanalytics.domain.model.Player
import com.footballanalytics.domain.model.Standing
import com.footballanalytics.domain.model.Team
import kotlinx.coroutines.flow.Flow
import com.footballanalytics.data.repository.MatchRepository
import com.footballanalytics.domain.model.Result

interface MatchRepository {

    // Competitions
    suspend fun getCompetitions(): Result<List<Competition>>
    suspend fun getCompetitionById(id: Int): Result<Competition>

    // Matches
    suspend fun getMatches(
        competitionId: String? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
        status: String? = null,
        limit: Int? = null
    ): Result<List<Match>>

    suspend fun getMatchById(matchId: Int): Result<Match>
    suspend fun getTeamMatches(
        teamId: Int,
        status: String? = null,
        limit: Int? = null,
        dateFrom: String? = null,
        dateTo: String? = null
    ): Result<List<Match>>

    // Teams
    suspend fun getTeams(competitionId: String, season: Int? = null): Result<List<Team>>
    suspend fun getTeamById(teamId: Int): Result<Team>
    suspend fun getTeamSquad(teamId: Int): Result<List<Player>>

    // Standings
    suspend fun getStandings(competitionId: String, season: Int? = null): Result<List<Standing>>

    // Head to Head
    suspend fun getHeadToHead(matchId: Int): Result<HeadToHeadData>

    // Live scores
    fun getLiveMatches(): Flow<Result<List<Match>>>
}