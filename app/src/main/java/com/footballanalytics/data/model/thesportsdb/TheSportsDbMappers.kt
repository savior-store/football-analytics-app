package com.footballanalytics.data.model.thesportsdb

import com.footballanalytics.domain.model.Match as DomainMatch
import com.footballanalytics.domain.model.MatchStatus
import com.footballanalytics.domain.model.Standing
import com.footballanalytics.domain.model.Team as DomainTeam
import com.footballanalytics.data.model.footballdata.Match
import com.footballanalytics.data.model.footballdata.Team

fun Team.toDomain(): DomainTeam {
    return DomainTeam(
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

fun Event.toDomain(): DomainMatch {
    val homeScore = intHomeScore?.toIntOrNull()
    val awayScore = intAwayScore?.toIntOrNull()
    val status = when (strStatus) {
        "Match Finished" -> com.footballanalytics.domain.model.MatchStatus.FINISHED
        "In Progress" -> com.footballanalytics.domain.model.MatchStatus.LIVE
        "Postponed" -> com.footballanalytics.domain.model.MatchStatus.POSTPONED
        else -> com.footballanalytics.domain.model.MatchStatus.SCHEDULED
    }

    return DomainMatch(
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
