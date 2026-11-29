package com.footballanalytics.data.repository

import com.footballanalytics.data.api.FootballDataApiService
import com.footballanalytics.data.api.TheSportsDbApiService
import com.footballanalytics.data.model.footballdata.*
import com.footballanalytics.domain.model.Match
import com.footballanalytics.domain.model.Team
import com.footballanalytics.domain.model.Competition
import com.footballanalytics.domain.model.Player
import com.footballanalytics.domain.model.Standing
import com.footballanalytics.domain.repository.MatchRepository as DomainMatchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import retrofit2.Response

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
        competitionId: String? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
        status: String? = null,
        limit: Int? = null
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
        status: String? = null,
        limit: Int? = null,
        dateFrom: String? = null,
        dateTo: String? = null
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

    override suspend fun getTeams(competitionId: String, season: Int? = null): Result<List<Team>> {
        return try {
            val response = footballDataApi.getCompetitionTeams(authToken, competitionId, season)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.teams.map { it.toDomain() })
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
                Result.success(response.body()!!.teams.map { it.toDomain() })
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

    override suspend fun getStandings(competitionId: String, season: Int? = null): Result<List<Standing>> {
        return try {
            val response = footballDataApi.getCompetitionStandings(authToken, competitionId, season)
            if (response.isSuccessful && response.body() != null) {
                val standings = response.body()!!.standings
                    .flatMap { it.table.map { it.toDomain(it.position) } }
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

// ==================== Domain Model Extensions ====================

package com.footballanalytics.data.model.footballdata

import com.footballanalytics.domain.model.*

fun Competition.toDomain(): Competition {
    return Competition(
        id = id,
        name = name,
        code = code,
        type = type,
        emblem = emblem,
        area = area.toDomain(),
        currentSeason = currentSeason?.toDomain(),
        lastUpdated = lastUpdated
    )
}

fun Area.toDomain(): com.footballanalytics.domain.model.Area {
    return com.footballanalytics.domain.model.Area(
        id = id,
        name = name,
        code = code,
        flag = flag
    )
}

fun Season.toDomain(): com.footballanalytics.domain.model.Season {
    return com.footballanalytics.domain.model.Season(
        id = id,
        startDate = startDate,
        endDate = endDate,
        currentMatchday = currentMatchday,
        winner = winner?.toDomain()
    )
}

fun TeamRef.toDomain(): com.footballanalytics.domain.model.TeamRef {
    return com.footballanalytics.domain.model.TeamRef(
        id = id,
        name = name,
        shortName = shortName,
        tla = tla,
        crest = crest
    )
}

fun Team.toDomain(): Team {
    return Team(
        id = id,
        name = name,
        shortName = shortName,
        tla = tla,
        crest = crest,
        area = area.toDomain(),
        venue = venue,
        clubColors = clubColors,
        founded = founded,
        lastUpdated = lastUpdated
    )
}

fun TeamDetail.toDomain(): Team {
    return Team(
        id = id,
        name = name,
        shortName = shortName,
        tla = tla,
        crest = crest,
        area = area.toDomain(),
        venue = venue,
        clubColors = clubColors,
        founded = founded,
        lastUpdated = lastUpdated
    )
}

fun Player.toDomain(): Player {
    return Player(
        id = id,
        name = name,
        position = position,
        dateOfBirth = dateOfBirth,
        nationality = nationality,
        shirtNumber = shirtNumber
    )
}

fun Match.toDomain(): Match {
    return Match(
        id = id,
        utcDate = utcDate,
        status = com.footballanalytics.domain.model.MatchStatus.fromApi(status),
        matchday = matchday,
        stage = stage,
        group = group,
        lastUpdated = lastUpdated,
        homeTeam = homeTeam.toDomain(),
        awayTeam = awayTeam.toDomain(),
        score = score.toDomain(),
        odds = odds?.toDomain(),
        competition = competition?.toDomainRef()
    )
}

fun MatchDetail.toDomain(): Match {
    return Match(
        id = id,
        utcDate = utcDate,
        status = com.footballanalytics.domain.model.MatchStatus.fromApi(status),
        matchday = matchday,
        stage = stage,
        group = group,
        lastUpdated = lastUpdated,
        homeTeam = homeTeam.toDomain(),
        awayTeam = awayTeam.toDomain(),
        score = score.toDomain(),
        odds = odds?.toDomain(),
        competition = competition?.toDomainRef(),
        season = season?.toDomain()
    )
}

fun TeamScore.toDomain(): com.footballanalytics.domain.model.TeamScore {
    return com.footballanalytics.domain.model.TeamScore(
        id = id,
        name = name,
        shortName = shortName,
        tla = tla,
        crest = crest,
        score = score
    )
}

fun Score.toDomain(): com.footballanalytics.domain.model.Score {
    return com.footballanalytics.domain.model.Score(
        winner = winner,
        duration = duration,
        fullTime = fullTime.toDomain(),
        halfTime = halfTime?.toDomain()
    )
}

fun ScoreDetail.toDomain(): com.footballanalytics.domain.model.ScoreDetail {
    return com.footballanalytics.domain.model.ScoreDetail(home = home, away = away)
}

fun Odds.toDomain(): com.footballanalytics.domain.model.Odds {
    return com.footballanalytics.domain.model.Odds(
        homeWin = homeWin ?: homeWinFloat,
        draw = draw ?: drawFloat,
        awayWin = awayWin ?: awayWinFloat
    )
}

fun CompetitionRef.toDomainRef(): com.footballanalytics.domain.model.CompetitionRef {
    return com.footballanalytics.domain.model.CompetitionRef(
        id = id,
        name = name,
        code = code,
        emblem = emblem
    )
}

fun StandingEntry.toDomain(position: Int): Standing {
    return Standing(
        position = position,
        team = team.toDomain(),
        playedGames = playedGames,
        form = form,
        won = won,
        draw = draw,
        lost = lost,
        points = points,
        goalsFor = goalsFor,
        goalsAgainst = goalsAgainst,
        goalDifference = goalDifference
    )
}

fun Head2Head.toDomain(): HeadToHeadData {
    return HeadToHeadData(
        numberOfMatches = numberOfMatches,
        totalGoals = totalGoals,
        homeTeam = homeTeam.toDomain(),
        awayTeam = awayTeam.toDomain(),
        matches = matches.map { it.toDomain() }
    )
}

fun Head2HeadTeam.toDomain(): com.footballanalytics.domain.model.Head2HeadTeam {
    return com.footballanalytics.domain.model.Head2HeadTeam(
        id = id,
        name = name,
        wins = wins,
        draws = draws,
        losses = losses
    )
}

// TheSportsDB Extensions
package com.footballanalytics.data.model.thesportsdb

import com.footballanalytics.domain.model.*

fun Team.toDomain(): Team {
    return Team(
        id = idTeam.toIntOrNull() ?: 0,
        name = strTeam,
        shortName = strTeamShort,
        tla = strAlternate,
        crest = strTeamBadge,
        area = com.footballanalytics.domain.model.Area(0, strCountry ?: "", null, null),
        venue = strStadium,
        clubColors = null,
        founded = intFormedYear?.toIntOrNull(),
        lastUpdated = ""
    )
}

fun Event.toDomain(): Match {
    val homeScore = intHomeScore?.toIntOrNull()
    val awayScore = intAwayScore?.toIntOrNull()
    val status = when (strStatus) {
        "Match Finished" -> com.footballanalytics.domain.model.MatchStatus.FINISHED
        "In Progress" -> com.footballanalytics.domain.model.MatchStatus.LIVE
        "Postponed" -> com.footballanalytics.domain.model.MatchStatus.POSTPONED
        else -> com.footballanalytics.domain.model.MatchStatus.SCHEDULED
    }

    return Match(
        id = idEvent.toIntOrNull() ?: 0,
        utcDate = "${dateEvent}T${strTime ?: "00:00"}:00Z",
        status = status,
        matchday = intRound?.toIntOrNull(),
        stage = null,
        group = null,
        lastUpdated = strTimestamp,
        homeTeam = com.footballanalytics.domain.model.TeamScore(
            id = 0, name = strHomeTeam, shortName = null, tla = null, crest = null, score = homeScore
        ),
        awayTeam = com.footballanalytics.domain.model.TeamScore(
            id = 0, name = strAwayTeam, shortName = null, tla = null, crest = null, score = awayScore
        ),
        score = com.footballanalytics.domain.model.Score(
            winner = when (strResult) {
                "H" -> "HOME_TEAM"
                "A" -> "AWAY_TEAM"
                "D" -> "DRAW"
                else -> null
            },
            duration = "REGULAR",
            fullTime = com.footballanalytics.domain.model.ScoreDetail(homeScore, awayScore),
            halfTime = null
        ),
        odds = null,
        competition = com.footballanalytics.domain.model.CompetitionRef(
            id = idLeague.toIntOrNull() ?: 0,
            name = strLeague,
            code = null,
            emblem = null
        )
    )
}

fun TableEntry.toDomain(): Standing {
    return Standing(
        position = intRank.toIntOrNull() ?: 0,
        team = com.footballanalytics.domain.model.TeamRef(
            id = idTeam.toIntOrNull() ?: 0,
            name = strTeam,
            shortName = null,
            tla = null,
            crest = null
        ),
        playedGames = intPlayed.toIntOrNull() ?: 0,
        form = strForm,
        won = intWin.toIntOrNull() ?: 0,
        draw = intDraw.toIntOrNull() ?: 0,
        lost = intLoss.toIntOrNull() ?: 0,
        points = intPoints.toIntOrNull() ?: 0,
        goalsFor = intGoalsFor.toIntOrNull() ?: 0,
        goalsAgainst = intGoalsAgainst.toIntOrNull() ?: 0,
        goalDifference = intGoalDifference.toIntOrNull() ?: 0
    )
}