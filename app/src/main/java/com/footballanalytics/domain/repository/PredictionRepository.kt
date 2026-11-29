package com.footballanalytics.domain.repository

import com.footballanalytics.domain.model.Match
import com.footballanalytics.domain.model.MatchPrediction
import com.footballanalytics.domain.model.TeamAnalytics
import com.footballanalytics.domain.model.TeamForm
import com.footballanalytics.data.model.footballdata.Team
import com.footballanalytics.domain.model.Result

interface PredictionRepository {

    // ML Predictions
    suspend fun getMatchPrediction(matchId: Int): Result<MatchPrediction>
    suspend fun predictMatch(homeTeamId: Int, awayTeamId: Int, competitionId: Int?): Result<MatchPrediction>
    suspend fun getPredictionsForMatches(matchIds: List<Int>): Result<List<MatchPrediction>>

    // Team Analytics
    suspend fun getTeamAnalytics(teamId: Int, season: String?): Result<TeamAnalytics>
    suspend fun getTeamForm(teamId: Int, lastNMatches: Int): Result<TeamForm>

    // Model Management
    suspend fun updateModel(): Result<Boolean>
    fun getModelVersion(): String
    fun getModelAccuracy(): Float
}