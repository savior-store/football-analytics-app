package com.footballanalytics.data.model.footballdata

import com.squareup.moshi.Json
import kotlinx.serialization.Serializable

// ==================== Base Response Models ====================

@Serializable
data class CompetitionsResponse(
    @Json(name = "filters") val filters: Filters?,
    @Json(name = "competitions") val competitions: List<Competition>,
    @Json(name = "resultSet") val resultSet: ResultSet?
)

@Serializable
data class MatchesResponse(
    @Json(name = "filters") val filters: MatchFilters?,
    @Json(name = "matches") val matches: List<Match>,
    @Json(name = "resultSet") val resultSet: ResultSet?
)

@Serializable
data class StandingsResponse(
    @Json(name = "filters") val filters: StandingsFilters?,
    @Json(name = "competition") val competition: CompetitionRef?,
    @Json(name = "season") val season: Season?,
    @Json(name = "standings") val standings: List<StandingTable>
)

@Serializable
data class TeamsResponse(
    @Json(name = "filters") val filters: TeamFilters?,
    @Json(name = "teams") val teams: List<Team>,
    @Json(name = "resultSet") val resultSet: ResultSet?
)

@Serializable
data class TeamDetailsResponse(
    @Json(name = "team") val team: TeamDetail,
    @Json(name = "squad") val squad: List<Player>?
)

@Serializable
data class MatchDetailsResponse(
    @Json(name = "match") val match: MatchDetail,
    @Json(name = "head2head") val head2head: Head2Head?
)

@Serializable
data class AreasResponse(
    @Json(name = "areas") val areas: List<Area>,
    @Json(name = "resultSet") val resultSet: ResultSet?
)

// ==================== Core Models ====================

@Serializable
data class Competition(
    @Json(name = "id") val id: Int,
    @Json(name = "area") val area: Area,
    @Json(name = "name") val name: String,
    @Json(name = "code") val code: String?,
    @Json(name = "type") val type: String,
    @Json(name = "emblem") val emblem: String?,
    @Json(name = "plan") val plan: String,
    @Json(name = "currentSeason") val currentSeason: Season?,
    @Json(name = "numberOfAvailableSeasons") val numberOfAvailableSeasons: Int,
    @Json(name = "lastUpdated") val lastUpdated: String
)

@Serializable
data class CompetitionRef(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String,
    @Json(name = "code") val code: String?,
    @Json(name = "type") val type: String,
    @Json(name = "emblem") val emblem: String?
)

@Serializable
data class Season(
    @Json(name = "id") val id: Int,
    @Json(name = "startDate") val startDate: String,
    @Json(name = "endDate") val endDate: String,
    @Json(name = "currentMatchday") val currentMatchday: Int?,
    @Json(name = "winner") val winner: TeamRef? = null
)

@Serializable
data class TeamRef(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String,
    @Json(name = "shortName") val shortName: String?,
    @Json(name = "tla") val tla: String?,
    @Json(name = "crest") val crest: String?
)

@Serializable
data class Area(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String,
    @Json(name = "code") val code: String?,
    @Json(name = "flag") val flag: String?
)

@Serializable
data class Team(
    @Json(name = "id") val id: Int,
    @Json(name = "area") val area: Area,
    @Json(name = "name") val name: String,
    @Json(name = "shortName") val shortName: String?,
    @Json(name = "tla") val tla: String?,
    @Json(name = "crest") val crest: String?,
    @Json(name = "address") val address: String?,
    @Json(name = "website") val website: String?,
    @Json(name = "founded") val founded: Int?,
    @Json(name = "clubColors") val clubColors: String?,
    @Json(name = "venue") val venue: String?,
    @Json(name = "runningCompetitions") val runningCompetitions: List<CompetitionRef>?,
    @Json(name = "lastUpdated") val lastUpdated: String
)

@Serializable
data class TeamDetail(
    @Json(name = "id") val id: Int,
    @Json(name = "area") val area: Area,
    @Json(name = "name") val name: String,
    @Json(name = "shortName") val shortName: String?,
    @Json(name = "tla") val tla: String?,
    @Json(name = "crest") val crest: String?,
    @Json(name = "address") val address: String?,
    @Json(name = "website") val website: String?,
    @Json(name = "founded") val founded: Int?,
    @Json(name = "clubColors") val clubColors: String?,
    @Json(name = "venue") val venue: String?,
    @Json(name = "runningCompetitions") val runningCompetitions: List<CompetitionRef>?,
    @Json(name = "squad") val squad: List<Player>?,
    @Json(name = "staff") val staff: List<Staff>?,
    @Json(name = "lastUpdated") val lastUpdated: String
)

@Serializable
data class Player(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String,
    @Json(name = "position") val position: String?,
    @Json(name = "dateOfBirth") val dateOfBirth: String?,
    @Json(name = "nationality") val nationality: String?,
    @Json(name = "shirtNumber") val shirtNumber: Int?,
    @Json(name = "role") val role: String? = null
)

@Serializable
data class Staff(
    @Json(name = "id") val id: Int,
    @Json(name = "firstName") val firstName: String,
    @Json(name = "lastName") val lastName: String,
    @Json(name = "name") val name: String?,
    @Json(name = "dateOfBirth") val dateOfBirth: String?,
    @Json(name = "nationality") val nationality: String?,
    @Json(name = "role") val role: String?,
    @Json(name = "contract") val contract: Contract?
)

@Serializable
data class Contract(
    @Json(name = "start") val start: String?,
    @Json(name = "until") val until: String?
)

@Serializable
data class Match(
    @Json(name = "id") val id: Int,
    @Json(name = "utcDate") val utcDate: String,
    @Json(name = "status") val status: String,
    @Json(name = "matchday") val matchday: Int?,
    @Json(name = "stage") val stage: String?,
    @Json(name = "group") val group: String?,
    @Json(name = "lastUpdated") val lastUpdated: String,
    @Json(name = "homeTeam") val homeTeam: TeamScore,
    @Json(name = "awayTeam") val awayTeam: TeamScore,
    @Json(name = "score") val score: Score,
    @Json(name = "odds") val odds: Odds?,
    @Json(name = "referees") val referees: List<Referee>?,
    @Json(name = "competition") val competition: CompetitionRef?
)

@Serializable
data class MatchDetail(
    @Json(name = "id") val id: Int,
    @Json(name = "utcDate") val utcDate: String,
    @Json(name = "status") val status: String,
    @Json(name = "matchday") val matchday: Int?,
    @Json(name = "stage") val stage: String?,
    @Json(name = "group") val group: String?,
    @Json(name = "lastUpdated") val lastUpdated: String,
    @Json(name = "homeTeam") val homeTeam: TeamScore,
    @Json(name = "awayTeam") val awayTeam: TeamScore,
    @Json(name = "score") val score: Score,
    @Json(name = "odds") val odds: Odds?,
    @Json(name = "referees") val referees: List<Referee>?,
    @Json(name = "competition") val competition: CompetitionRef?,
    @Json(name = "season") val season: Season?
)

@Serializable
data class TeamScore(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String,
    @Json(name = "shortName") val shortName: String?,
    @Json(name = "tla") val tla: String?,
    @Json(name = "crest") val crest: String?,
    @Json(name = "score") val score: Int?
)

@Serializable
data class Score(
    @Json(name = "winner") val winner: String?, // HOME_TEAM, AWAY_TEAM, DRAW
    @Json(name = "duration") val duration: String?, // REGULAR, EXTRA_TIME, PENALTY_SHOOTOUT
    @Json(name = "fullTime") val fullTime: ScoreDetail,
    @Json(name = "halfTime") val halfTime: ScoreDetail?
)

@Serializable
data class ScoreDetail(
    @Json(name = "home") val home: Int?,
    @Json(name = "away") val away: Int?
)

@Serializable
data class Odds(
    @Json(name = "msg") val msg: String?,
    @Json(name = "homeWin") val homeWin: Float?,
    @Json(name = "draw") val draw: Float?,
    @Json(name = "awayWin") val awayWin: Float?,
    @Json(name = "homeWinFloat") val homeWinFloat: Float?,
    @Json(name = "drawFloat") val drawFloat: Float?,
    @Json(name = "awayWinFloat") val awayWinFloat: Float?
)

@Serializable
data class Referee(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String,
    @Json(name = "type") val type: String,
    @Json(name = "nationality") val nationality: String?
)

@Serializable
data class StandingTable(
    @Json(name = "stage") val stage: String?,
    @Json(name = "type") val type: String,
    @Json(name = "group") val group: String?,
    @Json(name = "table") val table: List<StandingEntry>
)

@Serializable
data class StandingEntry(
    @Json(name = "position") val position: Int,
    @Json(name = "team") val team: TeamRef,
    @Json(name = "playedGames") val playedGames: Int,
    @Json(name = "form") val form: String?,
    @Json(name = "won") val won: Int,
    @Json(name = "draw") val draw: Int,
    @Json(name = "lost") val lost: Int,
    @Json(name = "points") val points: Int,
    @Json(name = "goalsFor") val goalsFor: Int,
    @Json(name = "goalsAgainst") val goalsAgainst: Int,
    @Json(name = "goalDifference") val goalDifference: Int
)

@Serializable
data class Head2Head(
    @Json(name = "numberOfMatches") val numberOfMatches: Int,
    @Json(name = "totalGoals") val totalGoals: Int?,
    @Json(name = "homeTeam") val homeTeam: Head2HeadTeam,
    @Json(name = "awayTeam") val awayTeam: Head2HeadTeam,
    @Json(name = "matches") val matches: List<Match>
)

@Serializable
data class Head2HeadTeam(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String,
    @Json(name = "wins") val wins: Int,
    @Json(name = "draws") val draws: Int,
    @Json(name = "losses") val losses: Int
)

// ==================== Filter Models ====================

@Serializable
data class Filters(
    @Json(name = "areas") val areas: List<String>?,
    @Json(name = "plan") val plan: List<String>?,
    @Json(name = "permission") val permission: List<String>?
)

@Serializable
data class MatchFilters(
    @Json(name = "dateFrom") val dateFrom: String?,
    @Json(name = "dateTo") val dateTo: String?,
    @Json(name = "permission") val permission: List<String>?,
    @Json(name = "status") val status: List<String>?,
    @Json(name = "matchday") val matchday: List<Int>?,
    @Json(name = "competitions") val competitions: List<String>?,
    @Json(name = "limit") val limit: Int?
)

@Serializable
data class StandingsFilters(
    @Json(name = "season") val season: String?,
    @Json(name = "matchday") val matchday: Int?,
    @Json(name = "permission") val permission: List<String>?
)

@Serializable
data class TeamFilters(
    @Json(name = "permission") val permission: List<String>?,
    @Json(name = "season") val season: String?
)

@Serializable
data class ResultSet(
    @Json(name = "count") val count: Int,
    @Json(name = "competitions") val competitions: Int?,
    @Json(name = "matches") val matches: Int?,
    @Json(name = "first") val first: String?,
    @Json(name = "last") val last: String?,
    @Json(name = "played") val played: Int?
)

// ==================== Domain Models (App-specific) ====================

/**
 * Match status enum for easier handling
 */
enum class MatchStatus(val apiValue: String) {
    SCHEDULED("SCHEDULED"),
    LIVE("LIVE"),
    IN_PLAY("IN_PLAY"),
    PAUSED("PAUSED"),
    FINISHED("FINISHED"),
    POSTPONED("POSTPONED"),
    SUSPENDED("SUSPENDED"),
    CANCELLED("CANCELLED"),
    AWARDED("AWARDED");

    companion object {
        fun fromApi(value: String): MatchStatus {
            return values().firstOrNull { it.apiValue == value } ?: SCHEDULED
        }
    }
}

/**
 * Simplified match model for UI
 */
@Serializable
data class UiMatch(
    val id: Int,
    val utcDate: String,
    val status: MatchStatus,
    val matchday: Int?,
    val stage: String?,
    val group: String?,
    val homeTeam: UiTeamScore,
    val awayTeam: UiTeamScore,
    val score: UiScore,
    val odds: UiOdds?,
    val competition: UiCompetitionRef
)

@Serializable
data class UiTeamScore(
    val id: Int,
    val name: String,
    val shortName: String?,
    val tla: String?,
    val crest: String?,
    val score: Int?
)

@Serializable
data class UiScore(
    val winner: String?,
    val duration: String?,
    val fullTime: UiScoreDetail,
    val halfTime: UiScoreDetail?
)

@Serializable
data class UiScoreDetail(
    val home: Int?,
    val away: Int?
)

@Serializable
data class UiOdds(
    val homeWin: Float?,
    val draw: Float?,
    val awayWin: Float?
)

@Serializable
data class UiCompetitionRef(
    val id: Int,
    val name: String,
    val code: String?,
    val emblem: String?
)

/**
 * Extension functions for mapping
 */
fun Match.toUiMatch(): UiMatch {
    return UiMatch(
        id = id,
        utcDate = utcDate,
        status = MatchStatus.fromApi(status),
        matchday = matchday,
        stage = stage,
        group = group,
        homeTeam = homeTeam.toUiTeamScore(),
        awayTeam = awayTeam.toUiTeamScore(),
        score = score.toUiScore(),
        odds = odds?.toUiOdds(),
        competition = competition?.toUiCompetitionRef() ?: UiCompetitionRef(0, "", null, null)
    )
}

fun TeamScore.toUiTeamScore(): UiTeamScore {
    return UiTeamScore(
        id = id,
        name = name,
        shortName = shortName,
        tla = tla,
        crest = crest,
        score = score
    )
}

fun Score.toUiScore(): UiScore {
    return UiScore(
        winner = winner,
        duration = duration,
        fullTime = fullTime.toUiScoreDetail(),
        halfTime = halfTime?.toUiScoreDetail()
    )
}

fun ScoreDetail.toUiScoreDetail(): UiScoreDetail {
    return UiScoreDetail(home = home, away = away)
}

fun Odds.toUiOdds(): UiOdds {
    return UiOdds(
        homeWin = homeWin ?: homeWinFloat,
        draw = draw ?: drawFloat,
        awayWin = awayWin ?: awayWinFloat
    )
}

fun CompetitionRef.toUiCompetitionRef(): UiCompetitionRef {
    return UiCompetitionRef(id = id, name = name, code = code, emblem = emblem)
}