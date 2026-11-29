package com.footballanalytics.data.model.thesportsdb

import com.squareup.moshi.Json
import com.footballanalytics.data.model.footballdata.Player
import com.footballanalytics.data.model.footballdata.Team
import com.footballanalytics.data.model.footballdata.TeamDetailsResponse
import com.footballanalytics.data.model.footballdata.TeamsResponse

// ==================== TheSportsDB Models ====================

data class LeaguesResponse(
    @Json(name = "leagues") val leagues: List<League>?
)

data class League(
    @Json(name = "idLeague") val idLeague: String,
    @Json(name = "strLeague") val strLeague: String,
    @Json(name = "strLeagueAlternate") val strLeagueAlternate: String?,
    @Json(name = "strSport") val strSport: String,
    @Json(name = "strCountry") val strCountry: String?,
    @Json(name = "strBadge") val strBadge: String?,
    @Json(name = "strLogo") val strLogo: String?,
    @Json(name = "strYoutube") val strYoutube: String?,
    @Json(name = "strDescriptionEN") val strDescriptionEN: String?,
    @Json(name = "strCurrentSeason") val strCurrentSeason: String?
)

data class LeagueDetailsResponse(
    @Json(name = "leagues") val leagues: List<League>?
)

data class EventsResponse(
    @Json(name = "events") val events: List<Event>?
)

data class Event(
    @Json(name = "idEvent") val idEvent: String,
    @Json(name = "idSoccerXML") val idSoccerXML: String?,
    @Json(name = "idAPIfootball") val idAPIfootball: String?,
    @Json(name = "strEvent") val strEvent: String,
    @Json(name = "strEventAlternate") val strEventAlternate: String?,
    @Json(name = "strFilename") val strFilename: String?,
    @Json(name = "strSport") val strSport: String,
    @Json(name = "idLeague") val idLeague: String,
    @Json(name = "strLeague") val strLeague: String,
    @Json(name = "strSeason") val strSeason: String,
    @Json(name = "strDescriptionEN") val strDescriptionEN: String?,
    @Json(name = "strHomeTeam") val strHomeTeam: String,
    @Json(name = "strAwayTeam") val strAwayTeam: String,
    @Json(name = "intHomeScore") val intHomeScore: String?,
    @Json(name = "intAwayScore") val intAwayScore: String?,
    @Json(name = "intRound") val intRound: String?,
    @Json(name = "intHomeShots") val intHomeShots: String?,
    @Json(name = "intAwayShots") val intAwayShots: String?,
    @Json(name = "intSpectators") val intSpectators: String?,
    @Json(name = "strOfficial") val strOfficial: String?,
    @Json(name = "strTimestamp") val strTimestamp: String,
    @Json(name = "dateEvent") val dateEvent: String,
    @Json(name = "dateEventLocal") val dateEventLocal: String?,
    @Json(name = "strTime") val strTime: String?,
    @Json(name = "strTimeLocal") val strTimeLocal: String?,
    @Json(name = "strTVStation") val strTVStation: String?,
    @Json(name = "strResult") val strResult: String?, // "H" / "A" / "D"
    @Json(name = "strVenue") val strVenue: String?,
    @Json(name = "strCountry") val strCountry: String?,
    @Json(name = "strCity") val strCity: String?,
    @Json(name = "strPoster") val strPoster: String?,
    @Json(name = "strSquare") val strSquare: String?,
    @Json(name = "strFanart") val strFanart: String?,
    @Json(name = "strThumb") val strThumb: String?,
    @Json(name = "strBanner") val strBanner: String?,
    @Json(name = "strMap") val strMap: String?,
    @Json(name = "strTweet1") val strTweet1: String?,
    @Json(name = "strTweet2") val strTweet2: String?,
    @Json(name = "strTweet3") val strTweet3: String?,
    @Json(name = "strVideo") val strVideo: String?,
    @Json(name = "strStatus") val strStatus: String?,
    @Json(name = "strPostponed") val strPostponed: String?,
    @Json(name = "strLocked") val strLocked: String?
)

data class TableResponse(
    @Json(name = "table") val table: List<TableEntry>?
)

data class TableEntry(
    @Json(name = "idTeam") val idTeam: String,
    @Json(name = "intRank") val intRank: String,
    @Json(name = "strTeam") val strTeam: String,
    @Json(name = "intPlayed") val intPlayed: String,
    @Json(name = "intWin") val intWin: String,
    @Json(name = "intLoss") val intLoss: String,
    @Json(name = "intDraw") val intDraw: String,
    @Json(name = "intGoalsFor") val intGoalsFor: String,
    @Json(name = "intGoalsAgainst") val intGoalsAgainst: String,
    @Json(name = "intGoalDifference") val intGoalDifference: String,
    @Json(name = "intPoints") val intPoints: String,
    @Json(name = "strForm") val strForm: String?,
    @Json(name = "strDescription") val strDescription: String?
)

data class TeamsResponse(
    @Json(name = "teams") val teams: List<Team>?
)

data class Team(
    @Json(name = "idTeam") val idTeam: String,
    @Json(name = "idSoccerXML") val idSoccerXML: String?,
    @Json(name = "idAPIfootball") val idAPIfootball: String?,
    @Json(name = "strTeam") val strTeam: String,
    @Json(name = "strTeamShort") val strTeamShort: String?,
    @Json(name = "strAlternate") val strAlternate: String?,
    @Json(name = "intFormedYear") val intFormedYear: String?,
    @Json(name = "strSport") val strSport: String,
    @Json(name = "strLeague") val strLeague: String?,
    @Json(name = "idLeague") val idLeague: String?,
    @Json(name = "strStadium") val strStadium: String?,
    @Json(name = "strStadiumThumb") val strStadiumThumb: String?,
    @Json(name = "strStadiumDescription") val strStadiumDescription: String?,
    @Json(name = "strStadiumLocation") val strStadiumLocation: String?,
    @Json(name = "intStadiumCapacity") val intStadiumCapacity: String?,
    @Json(name = "strWebsite") val strWebsite: String?,
    @Json(name = "strFacebook") val strFacebook: String?,
    @Json(name = "strTwitter") val strTwitter: String?,
    @Json(name = "strInstagram") val strInstagram: String?,
    @Json(name = "strDescriptionEN") val strDescriptionEN: String?,
    @Json(name = "strDescriptionDE") val strDescriptionDE: String?,
    @Json(name = "strDescriptionFR") val strDescriptionFR: String?,
    @Json(name = "strDescriptionCN") val strDescriptionCN: String?,
    @Json(name = "strDescriptionIT") val strDescriptionIT: String?,
    @Json(name = "strDescriptionJP") val strDescriptionJP: String?,
    @Json(name = "strDescriptionRU") val strDescriptionRU: String?,
    @Json(name = "strDescriptionES") val strDescriptionES: String?,
    @Json(name = "strDescriptionPT") val strDescriptionPT: String?,
    @Json(name = "strDescriptionSE") val strDescriptionSE: String?,
    @Json(name = "strDescriptionNL") val strDescriptionNL: String?,
    @Json(name = "strDescriptionHU") val strDescriptionHU: String?,
    @Json(name = "strDescriptionNO") val strDescriptionNO: String?,
    @Json(name = "strDescriptionPL") val strDescriptionPL: String?,
    @Json(name = "strGender") val strGender: String?,
    @Json(name = "strCountry") val strCountry: String?,
    @Json(name = "strTeamBadge") val strTeamBadge: String?,
    @Json(name = "strTeamJersey") val strTeamJersey: String?,
    @Json(name = "strTeamLogo") val strTeamLogo: String?,
    @Json(name = "strTeamFanart1") val strTeamFanart1: String?,
    @Json(name = "strTeamFanart2") val strTeamFanart2: String?,
    @Json(name = "strTeamFanart3") val strTeamFanart3: String?,
    @Json(name = "strTeamFanart4") val strTeamFanart4: String?,
    @Json(name = "strTeamBanner") val strTeamBanner: String?,
    @Json(name = "strYoutube") val strYoutube: String?,
    @Json(name = "strLocked") val strLocked: String?,
    @Json(name = "strKeywords") val strKeywords: String?
)

data class TeamDetailsResponse(
    @Json(name = "teams") val teams: List<Team>?
)

data class PlayerDetailsResponse(
    @Json(name = "players") val players: List<Player>?
)

data class Player(
    @Json(name = "idPlayer") val idPlayer: String,
    @Json(name = "idTeam") val idTeam: String?,
    @Json(name = "strPlayer") val strPlayer: String,
    @Json(name = "strTeam") val strTeam: String?,
    @Json(name = "strNationality") val strNationality: String?,
    @Json(name = "strBirthLocation") val strBirthLocation: String?,
    @Json(name = "dateBorn") val dateBorn: String?,
    @Json(name = "strPosition") val strPosition: String?,
    @Json(name = "strSide") val strSide: String?,
    @Json(name = "strHeight") val strHeight: String?,
    @Json(name = "strWeight") val strWeight: String?,
    @Json(name = "strDescriptionEN") val strDescriptionEN: String?,
    @Json(name = "strCutout") val strCutout: String?,
    @Json(name = "strRender") val strRender: String?,
    @Json(name = "strThumb") val strThumb: String?,
    @Json(name = "strBanner") val strBanner: String?,
    @Json(name = "strKit") val strKit: String?,
    @Json(name = "intLoved") val intLoved: String?,
    @Json(name = "strGender") val strGender: String?,
    @Json(name = "strStatus") val strStatus: String?,
    @Json(name = "strSigned") val strSigned: String?,
    @Json(name = "strWage") val strWage: String?
)

data class PlayersResponse(
    @Json(name = "player") val player: List<Player>?
)