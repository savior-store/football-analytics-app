package com.footballanalytics.data.model.footballdata

import com.footballanalytics.domain.model.Area as DomainArea
import com.footballanalytics.domain.model.Competition as DomainCompetition
import com.footballanalytics.domain.model.CompetitionRef as DomainCompetitionRef
import com.footballanalytics.domain.model.Head2HeadTeam as DomainHead2HeadTeam
import com.footballanalytics.domain.model.HeadToHeadData
import com.footballanalytics.domain.model.Match as DomainMatch
import com.footballanalytics.domain.model.MatchStatus
import com.footballanalytics.domain.model.Odds as DomainOdds
import com.footballanalytics.domain.model.Player as DomainPlayer
import com.footballanalytics.domain.model.Score as DomainScore
import com.footballanalytics.domain.model.ScoreDetail as DomainScoreDetail
import com.footballanalytics.domain.model.Season as DomainSeason
import com.footballanalytics.domain.model.Standing
import com.footballanalytics.domain.model.Team as DomainTeam
import com.footballanalytics.domain.model.TeamRef as DomainTeamRef
import com.footballanalytics.domain.model.TeamScore as DomainTeamScore

fun Competition.toDomain(): DomainCompetition = DomainCompetition(
    id = id,
    name = name,
    code = code,
    type = type,
    emblem = emblem,
    area = area.toDomain(),
    currentSeason = currentSeason?.toDomain(),
    lastUpdated = lastUpdated
)

fun Area.toDomain(): DomainArea = DomainArea(
    id = id,
    name = name,
    code = code,
    flag = flag
)

fun Season.toDomain(): DomainSeason = DomainSeason(
    id = id,
    startDate = startDate,
    endDate = endDate,
    currentMatchday = currentMatchday,
    winner = winner?.toDomain()
)

fun TeamRef.toDomain(): DomainTeamRef = DomainTeamRef(
    id = id,
    name = name,
    shortName = shortName,
    tla = tla,
    crest = crest
)

fun Team.toDomain(): DomainTeam = DomainTeam(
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

fun TeamDetail.toDomain(): DomainTeam = DomainTeam(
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

fun Player.toDomain(): DomainPlayer = DomainPlayer(
    id = id,
    name = name,
    position = position,
    dateOfBirth = dateOfBirth,
    nationality = nationality,
    shirtNumber = shirtNumber
)

fun Match.toDomain(): DomainMatch = DomainMatch(
    id = id,
    utcDate = utcDate,
    status = MatchStatus.fromApi(status),
    matchday = matchday,
    stage = stage,
    group = group,
    lastUpdated = lastUpdated,
    homeTeam = homeTeam.toDomain(),
    awayTeam = awayTeam.toDomain(),
    score = score.toDomain(),
    odds = odds?.toDomain(),
    competition = competition?.toDomainRef() ?: fallbackCompetitionRef(),
    season = null
)

fun MatchDetail.toDomain(): DomainMatch = DomainMatch(
    id = id,
    utcDate = utcDate,
    status = MatchStatus.fromApi(status),
    matchday = matchday,
    stage = stage,
    group = group,
    lastUpdated = lastUpdated,
    homeTeam = homeTeam.toDomain(),
    awayTeam = awayTeam.toDomain(),
    score = score.toDomain(),
    odds = odds?.toDomain(),
    competition = competition?.toDomainRef() ?: fallbackCompetitionRef(),
    season = season?.toDomain()
)

private fun fallbackCompetitionRef(): DomainCompetitionRef = DomainCompetitionRef(
    id = 0,
    name = "",
    code = null,
    emblem = null
)

fun TeamScore.toDomain(): DomainTeamScore = DomainTeamScore(
    id = id,
    name = name,
    shortName = shortName,
    tla = tla,
    crest = crest,
    score = score
)

fun Score.toDomain(): DomainScore = DomainScore(
    winner = winner,
    duration = duration,
    fullTime = fullTime.toDomain(),
    halfTime = halfTime?.toDomain()
)

fun ScoreDetail.toDomain(): DomainScoreDetail = DomainScoreDetail(
    home = home,
    away = away
)

fun Odds.toDomain(): DomainOdds = DomainOdds(
    homeWin = homeWin ?: homeWinFloat,
    draw = draw ?: drawFloat,
    awayWin = awayWin ?: awayWinFloat
)

fun CompetitionRef.toDomainRef(): DomainCompetitionRef = DomainCompetitionRef(
    id = id,
    name = name,
    code = code,
    emblem = emblem
)

fun StandingEntry.toDomain(): Standing = Standing(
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

fun Head2Head.toDomain(): HeadToHeadData = HeadToHeadData(
    numberOfMatches = numberOfMatches,
    totalGoals = totalGoals,
    homeTeam = homeTeam.toDomain(),
    awayTeam = awayTeam.toDomain(),
    matches = matches.map { it.toDomain() }
)

fun Head2HeadTeam.toDomain(): DomainHead2HeadTeam = DomainHead2HeadTeam(
    id = id,
    name = name,
    wins = wins,
    draws = draws,
    losses = losses
)
