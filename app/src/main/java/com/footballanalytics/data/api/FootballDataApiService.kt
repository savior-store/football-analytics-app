package com.footballanalytics.data.api

import com.footballanalytics.data.model.footballdata.*
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query
import com.footballanalytics.data.model.footballdata.AreasResponse
import com.footballanalytics.data.model.footballdata.CompetitionsResponse
import com.footballanalytics.data.model.footballdata.MatchDetailsResponse
import com.footballanalytics.data.model.footballdata.MatchesResponse
import com.footballanalytics.data.model.footballdata.StandingsResponse
import com.footballanalytics.data.model.footballdata.TeamDetailsResponse
import com.footballanalytics.data.model.footballdata.TeamsResponse

interface FootballDataApiService {

    @GET("v4/competitions")
    suspend fun getCompetitions(
        @Header("X-Auth-Token") authToken: String
    ): Response<CompetitionsResponse>

    @GET("v4/competitions/{competitionId}/matches")
    suspend fun getCompetitionMatches(
        @Header("X-Auth-Token") authToken: String,
        @Path("competitionId") competitionId: String,
        @Query("status") status: String? = null,
        @Query("matchday") matchday: Int? = null,
        @Query("dateFrom") dateFrom: String? = null,
        @Query("dateTo") dateTo: String? = null,
        @Query("limit") limit: Int? = null
    ): Response<MatchesResponse>

    @GET("v4/competitions/{competitionId}/standings")
    suspend fun getCompetitionStandings(
        @Header("X-Auth-Token") authToken: String,
        @Path("competitionId") competitionId: String,
        @Query("season") season: Int? = null,
        @Query("matchday") matchday: Int? = null
    ): Response<StandingsResponse>

    @GET("v4/competitions/{competitionId}/teams")
    suspend fun getCompetitionTeams(
        @Header("X-Auth-Token") authToken: String,
        @Path("competitionId") competitionId: String,
        @Query("season") season: Int? = null
    ): Response<TeamsResponse>

    @GET("v4/teams/{teamId}")
    suspend fun getTeamDetails(
        @Header("X-Auth-Token") authToken: String,
        @Path("teamId") teamId: Int
    ): Response<TeamDetailsResponse>

    @GET("v4/teams/{teamId}/matches")
    suspend fun getTeamMatches(
        @Header("X-Auth-Token") authToken: String,
        @Path("teamId") teamId: Int,
        @Query("status") status: String? = null,
        @Query("limit") limit: Int? = null,
        @Query("dateFrom") dateFrom: String? = null,
        @Query("dateTo") dateTo: String? = null,
        @Query("competitions") competitions: String? = null
    ): Response<MatchesResponse>

    @GET("v4/matches/{matchId}")
    suspend fun getMatchDetails(
        @Header("X-Auth-Token") authToken: String,
        @Path("matchId") matchId: Int
    ): Response<MatchDetailsResponse>

    @GET("v4/matches")
    suspend fun getMatches(
        @Header("X-Auth-Token") authToken: String,
        @Query("dateFrom") dateFrom: String? = null,
        @Query("dateTo") dateTo: String? = null,
        @Query("status") status: String? = null,
        @Query("competitions") competitions: String? = null,
        @Query("limit") limit: Int? = null
    ): Response<MatchesResponse>

    @GET("v4/areas")
    suspend fun getAreas(
        @Header("X-Auth-Token") authToken: String
    ): Response<AreasResponse>

    @GET("v4/areas/{areaId}/competitions")
    suspend fun getAreaCompetitions(
        @Header("X-Auth-Token") authToken: String,
        @Path("areaId") areaId: Int
    ): Response<CompetitionsResponse>

    companion object {
        const val BASE_URL = "https://api.football-data.org/"
    }
}