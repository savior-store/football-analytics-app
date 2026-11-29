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

