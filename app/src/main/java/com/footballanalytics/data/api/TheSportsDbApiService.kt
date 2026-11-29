package com.footballanalytics.data.api

import com.footballanalytics.data.model.thesportsdb.*
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query
import com.footballanalytics.data.model.footballdata.TeamDetailsResponse
import com.footballanalytics.data.model.footballdata.TeamsResponse
import com.footballanalytics.data.model.thesportsdb.EventsResponse
import com.footballanalytics.data.model.thesportsdb.LeagueDetailsResponse
import com.footballanalytics.data.model.thesportsdb.LeaguesResponse
import com.footballanalytics.data.model.thesportsdb.PlayerDetailsResponse
import com.footballanalytics.data.model.thesportsdb.PlayersResponse
import com.footballanalytics.data.model.thesportsdb.TableResponse

interface TheSportsDbApiService {

    @GET("search_all_leagues.php")
    suspend fun getAllLeagues(): Response<LeaguesResponse>

    @GET("lookupleague.php")
    suspend fun getLeagueDetails(
        @Query("id") leagueId: String
    ): Response<LeagueDetailsResponse>

    @GET("eventsseason.php")
    suspend fun getLeagueEvents(
        @Query("id") leagueId: String,
        @Query("s") season: String
    ): Response<EventsResponse>

    @GET("eventsnextleague.php")
    suspend fun getNextLeagueEvents(
        @Query("id") leagueId: String
    ): Response<EventsResponse>

    @GET("eventspastleague.php")
    suspend fun getPastLeagueEvents(
        @Query("id") leagueId: String
    ): Response<EventsResponse>

    @GET("lookuptable.php")
    suspend fun getLeagueTable(
        @Query("l") leagueId: String,
        @Query("s") season: String
    ): Response<TableResponse>

    @GET("search_all_teams.php")
    suspend fun getTeamsByLeague(
        @Query("l") leagueName: String
    ): Response<TeamsResponse>

    @GET("lookupteam.php")
    suspend fun getTeamDetails(
        @Query("id") teamId: String
    ): Response<TeamDetailsResponse>

    @GET("lookuppLayer.php")
    suspend fun getPlayerDetails(
        @Query("id") playerId: String
    ): Response<PlayerDetailsResponse>

    @GET("searchplayers.php")
    suspend fun searchPlayers(
        @Query("t") teamName: String
    ): Response<PlayersResponse>

    @GET("searchevents.php")
    suspend fun searchEvents(
        @Query("e") eventName: String
    ): Response<EventsResponse>

    @GET("eventstoday.php")
    suspend fun getTodayEvents(): Response<EventsResponse>

    @GET("eventsnext.php")
    suspend fun getNextEvents(
        @Query("t") teamName: String
    ): Response<EventsResponse>

    @GET("eventslast.php")
    suspend fun getLastEvents(
        @Query("t") teamName: String
    ): Response<EventsResponse>

    companion object {
        const val BASE_URL = "https://www.thesportsdb.com/api/v1/json/3/"
    }
}