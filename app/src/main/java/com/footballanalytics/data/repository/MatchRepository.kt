package com.footballanalytics.data.repository

import com.footballanalytics.data.api.FootballDataApiService
import com.footballanalytics.data.api.TheSportsDbApiService
import com.footballanalytics.data.model.footballdata.toDomain
import com.footballanalytics.data.model.thesportsdb.toDomain
import com.footballanalytics.domain.model.Competition
import com.footballanalytics.domain.model.HeadToHeadData
import com.footballanalytics.domain.model.Match
import com.footballanalytics.domain.model.Player
import com.footballanalytics.domain.model.Standing
import com.footballanalytics.domain.model.Team
import com.footballanalytics.domain.repository.MatchRepository as DomainMatchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import com.footballanalytics.domain.model.Result

class MatchRepository @Inject constructor(
    private val footballDataApi: FootballDataApiService,
    private val sportsDbApi: TheSportsDbApiService,
    private val authToken: String
) : DomainMatchRepository {

    // ==================== Competitions ====================

    override suspend fun getCompetitions(): Result<List<Competition>> {
        return try {
            val response = footballDataApi.getCompetitions(authToken)
            if (response.isSuccessful && response.body() != null) {
                val competitions = response.body()!!.competitions.map { it.toDomain() }
                Result.success(competitions)
            } else {
                Result.failure(Exception("Failed to fetch competitions: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCompetitionById(id: Int): Result<Competition> {
        return try {
            val response = footballDataApi.getCompetitions(authToken)
            if (response.isSuccessful && response.body() != null) {
                val competition = response.body()!!.competitions
                    .firstOrNull { it.id == id }
                    ?.toDomain()
                competition?.let { Result.success(it) } 
                    ?: Result.failure(Exception("Competition not found"))
            } else {
                Result.failure(Exception("Failed to fetch competition: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== Matches ====================

    override suspend fun getMatches(
        competitionId: String?,
        dateFrom: String?,
        dateTo: String?,
        status: String?,
        limit: Int?
    ): Result<List<Match>> {
        return try {
            val response = if (competitionId != null) {
                footballDataApi.getCompetitionMatches(
                    authToken = authToken,
                    competitionId = competitionId,
                    status = status,
                    dateFrom = dateFrom,
                    dateTo = dateTo,
                    limit = limit
                )
            } else {
                footballDataApi.getMatches(
                    authToken = authToken,
                    dateFrom = dateFrom,
                    dateTo = dateTo,
                    status = status,
                    competitions = competitionId,
                    limit = limit
                )
            }

            if (response.isSuccessful && response.body() != null) {
                val matches = response.body()!!.matches.map { it.toDomain() }
                Result.success(matches)
            } else {
                Result.failure(Exception("Failed to fetch matches: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getMatchById(matchId: Int): Result<Match> {
        return try {
            val response = footballDataApi.getMatchDetails(authToken, matchId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.match.toDomain())
            } else {
                Result.failure(Exception("Failed to fetch match: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getTeamMatches(
        teamId: Int,
        status: String?,
        limit: Int?,
        dateFrom: String?,
        dateTo: String?
    ): Result<List<Match>> {
        return try {
            val response = footballDataApi.getTeamMatches(
                authToken = authToken,
                teamId = teamId,
                status = status,
                limit = limit,
                dateFrom = dateFrom,
                dateTo = dateTo
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.matches.map { it.toDomain() })
            } else {
                Result.failure(Exception("Failed to fetch team matches: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== Teams ====================

    override suspend fun getTeams(competitionId: String, season: Int?): Result<List<Team>> {
        return try {
            val response = footballDataApi.getCompetitionTeams(authToken, competitionId, season)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.teams!!.map { it.toDomain() })
            } else {
                // Fallback to TheSportsDB
                getTeamsFromSportsDb(competitionId)
            }
        } catch (e: Exception) {
            getTeamsFromSportsDb(competitionId)
        }
    }

    private suspend fun getTeamsFromSportsDb(leagueName: String): Result<List<Team>> {
        return try {
            val response = sportsDbApi.getTeamsByLeague(leagueName)
            if (response.isSuccessful && response.body()?.teams != null) {
                Result.success(response.body()!!.teams!!.map { it.toDomain() })
            } else {
                Result.failure(Exception("Failed to fetch teams from TheSportsDB"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getTeamById(teamId: Int): Result<Team> {
        return try {
            val response = footballDataApi.getTeamDetails(authToken, teamId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.team.toDomain())
            } else {
                Result.failure(Exception("Failed to fetch team: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getTeamSquad(teamId: Int): Result<List<Player>> {
        return try {
            val response = footballDataApi.getTeamDetails(authToken, teamId)
            if (response.isSuccessful && response.body()?.squad != null) {
                Result.success(response.body()!!.squad!!.map { it.toDomain() })
            } else {
                Result.failure(Exception("Failed to fetch squad: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== Standings ====================

    override suspend fun getStandings(competitionId: String, season: Int?): Result<List<Standing>> {
        return try {
            val response = footballDataApi.getCompetitionStandings(authToken, competitionId, season)
            if (response.isSuccessful && response.body() != null) {
                val standings = response.body()!!.standings
                    .flatMap { table -> table.table.map { it.toDomain() } }
                Result.success(standings)
            } else {
                Result.failure(Exception("Failed to fetch standings: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== Head to Head ====================

    override suspend fun getHeadToHead(matchId: Int): Result<HeadToHeadData> {
        return try {
            val response = footballDataApi.getMatchDetails(authToken, matchId)
            if (response.isSuccessful && response.body()?.head2head != null) {
                Result.success(response.body()!!.head2head!!.toDomain())
            } else {
                Result.failure(Exception("No head-to-head data available"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== Live Scores ====================

    override fun getLiveMatches(): Flow<Result<List<Match>>> {
        return flow {
            while (true) {
                val result = getMatches(status = "LIVE", limit = 50)
                emit(result)
                try {
                    Thread.sleep(30000) // Update every 30 seconds
                } catch (e: InterruptedException) {
                    break
                }
            }
        }
    }
}

