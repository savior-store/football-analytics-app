package com.footballanalytics.domain.model
import com.footballanalytics.data.model.footballdata.Area
import com.footballanalytics.data.model.footballdata.Competition
import com.footballanalytics.data.model.footballdata.CompetitionRef
import com.footballanalytics.data.model.footballdata.Head2HeadTeam
import com.footballanalytics.data.model.footballdata.Match
import com.footballanalytics.data.model.footballdata.MatchStatus
import com.footballanalytics.data.model.footballdata.Odds
import com.footballanalytics.data.model.footballdata.Player
import com.footballanalytics.data.model.footballdata.Score
import com.footballanalytics.data.model.footballdata.ScoreDetail
import com.footballanalytics.data.model.footballdata.Season
import com.footballanalytics.data.model.footballdata.Team
import com.footballanalytics.data.model.footballdata.TeamRef
import com.footballanalytics.data.model.footballdata.TeamScore


// ==================== Core Domain Models ====================

data class Competition(
    val id: Int,
    val name: String,
    val code: String?,
    val type: String,
    val emblem: String?,
    val area: Area,
    val currentSeason: Season?,
    val lastUpdated: String
)

data class Area(
    val id: Int,
    val name: String,
    val code: String?,
    val flag: String?
)

data class Season(
    val id: Int,
    val startDate: String,
    val endDate: String,
    val currentMatchday: Int?,
    val winner: TeamRef?
)

data class TeamRef(
    val id: Int,
    val name: String,
    val shortName: String?,
    val tla: String?,
    val crest: String?
)

data class Team(
    val id: Int,
    val name: String,
    val shortName: String?,
    val tla: String?,
    val crest: String?,
    val area: Area,
    val venue: String?,
    val clubColors: String?,
    val founded: Int?,
    val lastUpdated: String
)

data class Player(
    val id: Int,
    val name: String,
    val position: String?,
    val dateOfBirth: String?,
    val nationality: String?,
    val shirtNumber: Int?
)

data class Match(
    val id: Int,
    val utcDate: String,
    val status: MatchStatus,
    val matchday: Int?,
    val stage: String?,
    val group: String?,
    val lastUpdated: String,
    val homeTeam: TeamScore,
    val awayTeam: TeamScore,
    val score: Score,
    val odds: Odds?,
    val competition: CompetitionRef,
    val season: Season? = null
)

data class TeamScore(
    val id: Int,
    val name: String,
    val shortName: String?,
    val tla: String?,
    val crest: String?,
    val score: Int?
)

data class Score(
    val winner: String?, // HOME_TEAM, AWAY_TEAM, DRAW
    val duration: String?, // REGULAR, EXTRA_TIME, PENALTY_SHOOTOUT
    val fullTime: ScoreDetail,
    val halfTime: ScoreDetail?
)

data class ScoreDetail(
    val home: Int?,
    val away: Int?
)

data class Odds(
    val homeWin: Float?,
    val draw: Float?,
    val awayWin: Float?
)

data class CompetitionRef(
    val id: Int,
    val name: String,
    val code: String?,
    val emblem: String?
)

data class Standing(
    val position: Int,
    val team: TeamRef,
    val playedGames: Int,
    val form: String?,
    val won: Int,
    val draw: Int,
    val lost: Int,
    val points: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val goalDifference: Int
)

data class HeadToHeadData(
    val numberOfMatches: Int,
    val totalGoals: Int?,
    val homeTeam: Head2HeadTeam,
    val awayTeam: Head2HeadTeam,
    val matches: List<Match>
)

data class Head2HeadTeam(
    val id: Int,
    val name: String,
    val wins: Int,
    val draws: Int,
    val losses: Int
)

// ==================== Match Status Enum ====================

enum class MatchStatus(val apiValue: String, val displayName: String) {
    SCHEDULED("SCHEDULED", "مجدولة"),
    LIVE("LIVE", "مباشرة"),
    IN_PLAY("IN_PLAY", "جارية"),
    PAUSED("PAUSED", "متوقفة"),
    FINISHED("FINISHED", "منتهية"),
    POSTPONED("POSTPONED", "مؤجلة"),
    SUSPENDED("SUSPENDED", "معلقة"),
    CANCELLED("CANCELLED", "ملغية"),
    AWARDED("AWARDED", "محتسبة");

    companion object {
        fun fromApi(value: String): MatchStatus {
            return values().firstOrNull { it.apiValue == value } ?: SCHEDULED
        }
    }
}

// ==================== Prediction Models ====================

data class MatchPrediction(
    val matchId: Int,
    val homeWinProbability: Float,
    val drawProbability: Float,
    val awayWinProbability: Float,
    val predictedScore: PredictedScore,
    val confidence: Float,
    val factors: List<PredictionFactor>,
    val timestamp: Long
)

data class PredictedScore(
    val homeGoals: Int,
    val awayGoals: Int,
    val homeGoalsRange: IntRange,
    val awayGoalsRange: IntRange
)

data class PredictionFactor(
    val name: String,
    val weight: Float,
    val description: String,
    val value: Float
)

data class TeamForm(
    val teamId: Int,
    val lastMatches: List<MatchResult>,
    val goalsScored: Int,
    val goalsConceded: Int,
    val cleanSheets: Int,
    val formString: String // e.g., "WDLWW"
)

data class MatchResult(
    val matchId: Int,
    val isHome: Boolean,
    val opponentId: Int,
    val opponentName: String,
    val result: Result, // WIN, DRAW, LOSS
    val goalsFor: Int,
    val goalsAgainst: Int,
    val date: String
)

enum class Result {
    WIN, DRAW, LOSS
}

// ==================== Analytics Models ====================

data class TeamAnalytics(
    val teamId: Int,
    val teamName: String,
    val season: String,
    val overallStats: TeamStats,
    val homeStats: TeamStats,
    val awayStats: TeamStats,
    val recentForm: TeamForm,
    val topScorers: List<PlayerStat>,
    val disciplinaryRecord: DisciplinaryRecord
)

data class TeamStats(
    val played: Int,
    val won: Int,
    val drawn: Int,
    val lost: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val goalDifference: Int,
    val points: Int,
    val pointsPerGame: Float,
    val winPercentage: Float,
    val cleanSheets: Int,
    val failedToScore: Int
)

data class PlayerStat(
    val player: Player,
    val goals: Int,
    val assists: Int,
    val appearances: Int,
    val minutesPlayed: Int,
    val rating: Float?
)

data class DisciplinaryRecord(
    val yellowCards: Int,
    val redCards: Int,
    val foulsCommitted: Int,
    val foulsSuffered: Int
)

data class LeagueAnalytics(
    val competitionId: Int,
    val competitionName: String,
    val season: String,
    val totalMatches: Int,
    val totalGoals: Int,
    val averageGoalsPerMatch: Float,
    val homeWins: Int,
    val draws: Int,
    val awayWins: Int,
    val topScorers: List<PlayerStat>,
    val mostCleanSheets: List<TeamCleanSheet>,
    val biggestWins: List<Match>,
    val highestScoringMatches: List<Match>
)

data class TeamCleanSheet(
    val team: TeamRef,
    val cleanSheets: Int,
    val matchesPlayed: Int
)

// ==================== UI State Models ====================

sealed interface UiState<out T> {
    data class Loading<T>(val message: String? = null) : UiState<T>
    data class Success<T>(val data: T) : UiState<T>
    data class Error<T>(val message: String, val throwable: Throwable? = null) : UiState<T>
    data class Empty<T>(val message: String) : UiState<T>
}

data class FilterOptions(
    val selectedCompetitions: List<Int> = emptyList(),
    val selectedTeams: List<Int> = emptyList(),
    val dateFrom: String? = null,
    val dateTo: String? = null,
    val statuses: List<MatchStatus> = emptyList(),
    val sortBy: SortOption = SortOption.DATE_DESC
)

enum class SortOption(val displayName: String) {
    DATE_ASC("الأقدم أولاً"),
    DATE_DESC("الأحدث أولاً"),
    MATCHDAY_ASC("الجولة تصاعدي"),
    MATCHDAY_DESC("الجولة تنازلي")
}

// ==================== Notification Models ====================

data class MatchNotification(
    val id: String,
    val matchId: Int,
    val type: NotificationType,
    val title: String,
    val body: String,
    val timestamp: Long,
    val isRead: Boolean = false
)

enum class NotificationType(val displayName: String) {
    MATCH_START("بداية المباراة"),
    GOAL("هدف"),
    HALF_TIME("نهاية الشوط الأول"),
    FULL_TIME("نهاية المباراة"),
    RED_CARD("بطاقة حمراء"),
    PENALTY("ركلة جزاء"),
    RESULT("نتيجة المباراة"),
    LINEUP("تشكيلة الفريق")
}