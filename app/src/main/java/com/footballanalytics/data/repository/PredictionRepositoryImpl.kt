package com.footballanalytics.data.repository

import com.footballanalytics.data.api.FootballDataApiService
import com.footballanalytics.domain.model.Match
import com.footballanalytics.domain.model.MatchPrediction
import com.footballanalytics.domain.model.MatchResult
import com.footballanalytics.domain.model.PredictedScore
import com.footballanalytics.domain.model.PredictionFactor
import com.footballanalytics.domain.model.Result as MatchOutcome
import com.footballanalytics.domain.model.TeamAnalytics
import com.footballanalytics.domain.model.TeamForm
import com.footballanalytics.domain.repository.MatchRepository
import com.footballanalytics.domain.repository.PredictionRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.exp
import kotlin.random.Random
import com.footballanalytics.domain.model.Result

@Singleton
class PredictionRepositoryImpl @Inject constructor(
    private val matchRepository: MatchRepository,
    private val footballDataApi: FootballDataApiService,
    private val authToken: String
) : PredictionRepository {

    private val modelVersion = "1.0.0"
    private val modelAccuracy = 0.68f // Placeholder - would be calculated from backtesting

    override suspend fun getMatchPrediction(matchId: Int): Result<MatchPrediction> {
        return try {
            val matchResult = matchRepository.getMatchById(matchId)
            if (matchResult.isFailure) {
                return Result.failure(matchResult.exceptionOrNull()!!)
            }

            val match = matchResult.getOrNull()!!
            val homeTeamId = match.homeTeam.id
            val awayTeamId = match.awayTeam.id
            val competitionId = match.competition.id

            predictMatch(homeTeamId, awayTeamId, competitionId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun predictMatch(
        homeTeamId: Int,
        awayTeamId: Int,
        competitionId: Int?
    ): Result<MatchPrediction> {
        return try {
            // Fetch recent form for both teams
            val homeFormResult = matchRepository.getTeamMatches(homeTeamId, null, 10, null, null)
            val awayFormResult = matchRepository.getTeamMatches(awayTeamId, null, 10, null, null)

            if (homeFormResult.isFailure || awayFormResult.isFailure) {
                return Result.failure(Exception("Failed to fetch team form data"))
            }

            val homeMatches = homeFormResult.getOrNull()!!
            val awayMatches = awayFormResult.getOrNull()!!

            // Calculate team strengths
            val homeStrength = calculateTeamStrength(homeTeamId, homeMatches, true)
            val awayStrength = calculateTeamStrength(awayTeamId, awayMatches, false)

            // Calculate home advantage
            val homeAdvantage = 0.15f // ~15% boost for home team

            // Poisson-based prediction
            val lambdaHome = maxOf(0.1f, homeStrength.attack * awayStrength.defense * (1 + homeAdvantage))
            val lambdaAway = maxOf(0.1f, awayStrength.attack * homeStrength.defense * (1 - homeAdvantage * 0.5f))

            // Calculate probabilities for 0-5 goals
            val maxGoals = 6
            val homeGoalProbs = DoubleArray(maxGoals) { goals -> poissonProbability(goals, lambdaHome) }
            val awayGoalProbs = DoubleArray(maxGoals) { goals -> poissonProbability(goals, lambdaAway) }

            // Calculate match outcome probabilities
            var homeWinProb = 0.0
            var drawProb = 0.0
            var awayWinProb = 0.0

            for (h in 0 until maxGoals) {
                for (a in 0 until maxGoals) {
                    val prob = homeGoalProbs[h] * awayGoalProbs[a]
                    when {
                        h > a -> homeWinProb += prob
                        h == a -> drawProb += prob
                        else -> awayWinProb += prob
                    }
                }
            }

            // Normalize
            val total = homeWinProb + drawProb + awayWinProb
            homeWinProb /= total
            drawProb /= total
            awayWinProb /= total

            // Most likely score
            var maxProb = 0.0
            var predictedHome = 1
            var predictedAway = 1

            for (h in 0 until maxGoals) {
                for (a in 0 until maxGoals) {
                    val prob = homeGoalProbs[h] * awayGoalProbs[a]
                    if (prob > maxProb) {
                        maxProb = prob
                        predictedHome = h
                        predictedAway = a
                    }
                }
            }

            // Confidence based on probability spread
            val confidence = (maxOf(homeWinProb, maxOf(drawProb, awayWinProb)) - 0.33) * 3 // Normalize to 0-1

            // Factors
            val factors = buildPredictionFactors(homeStrength, awayStrength, homeAdvantage)

            val prediction = MatchPrediction(
                matchId = 0, // Will be set by caller
                homeWinProbability = homeWinProb.toFloat(),
                drawProbability = drawProb.toFloat(),
                awayWinProbability = awayWinProb.toFloat(),
                predictedScore = PredictedScore(
                    homeGoals = predictedHome,
                    awayGoals = predictedAway,
                    homeGoalsRange = maxOf(0, predictedHome - 1)..minOf(5, predictedHome + 1),
                    awayGoalsRange = maxOf(0, predictedAway - 1)..minOf(5, predictedAway + 1)
                ),
                confidence = confidence.toFloat().coerceIn(0f, 1f),
                factors = factors,
                timestamp = System.currentTimeMillis()
            )

            Result.success(prediction)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPredictionsForMatches(matchIds: List<Int>): Result<List<MatchPrediction>> {
        val predictions = mutableListOf<MatchPrediction>()
        for (matchId in matchIds) {
            val result = getMatchPrediction(matchId)
            if (result.isSuccess) {
                predictions.add(result.getOrNull()!!)
            }
        }
        return Result.success(predictions)
    }

    override suspend fun getTeamAnalytics(teamId: Int, season: String?): Result<TeamAnalytics> {
        // Implementation would fetch detailed stats
        return Result.failure(UnsupportedOperationException("Not implemented yet"))
    }

    override suspend fun getTeamForm(teamId: Int, lastNMatches: Int): Result<TeamForm> {
        return try {
            val result = matchRepository.getTeamMatches(teamId, "FINISHED", lastNMatches, null, null)
            if (result.isFailure) {
                return Result.failure(result.exceptionOrNull()!!)
            }

            val matches = result.getOrNull()!!
            val recentResults = matches.map { match ->
                val isHome = match.homeTeam.id == teamId
                val goalsFor = if (isHome) match.score.fullTime.home ?: 0 else match.score.fullTime.away ?: 0
                val goalsAgainst = if (isHome) match.score.fullTime.away ?: 0 else match.score.fullTime.home ?: 0
                val opponentId = if (isHome) match.awayTeam.id else match.homeTeam.id
                val opponentName = if (isHome) match.awayTeam.name else match.homeTeam.name

                val resultType = when {
                    goalsFor > goalsAgainst -> MatchOutcome.WIN
                    goalsFor == goalsAgainst -> MatchOutcome.DRAW
                    else -> MatchOutcome.LOSS
                }

                MatchResult(
                    matchId = match.id,
                    isHome = isHome,
                    opponentId = opponentId,
                    opponentName = opponentName,
                    result = resultType,
                    goalsFor = goalsFor,
                    goalsAgainst = goalsAgainst,
                    date = match.utcDate
                )
            }

            val formString = recentResults.map { when (it.result) {
                MatchOutcome.WIN -> "W"
                MatchOutcome.DRAW -> "D"
                MatchOutcome.LOSS -> "L"
            } }.joinToString("")

            val goalsScored = recentResults.sumOf { it.goalsFor }
            val goalsConceded = recentResults.sumOf { it.goalsAgainst }
            val cleanSheets = recentResults.count { it.goalsAgainst == 0 }

            Result.success(TeamForm(
                teamId = teamId,
                lastMatches = recentResults,
                goalsScored = goalsScored,
                goalsConceded = goalsConceded,
                cleanSheets = cleanSheets,
                formString = formString
            ))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateModel(): Result<Boolean> {
        // In a real app, this would retrain the model with latest data
        return Result.success(true)
    }

    override fun getModelVersion(): String = modelVersion

    override fun getModelAccuracy(): Float = modelAccuracy

    // ==================== Private Helper Functions ====================

    private data class TeamStrength(
        val attack: Float,
        val defense: Float,
        val form: Float
    )

    private fun calculateTeamStrength(teamId: Int, matches: List<Match>, isHome: Boolean): TeamStrength {
        if (matches.isEmpty()) {
            return TeamStrength(1.0f, 1.0f, 0.5f)
        }

        var goalsScored = 0
        var goalsConceded = 0
        var recentFormScore = 0.0

        for ((index, match) in matches.withIndex()) {
            val isHomeMatch = match.homeTeam.id == teamId
            val gf = if (isHomeMatch) match.score.fullTime.home ?: 0 else match.score.fullTime.away ?: 0
            val ga = if (isHomeMatch) match.score.fullTime.away ?: 0 else match.score.fullTime.home ?: 0

            goalsScored += gf
            goalsConceded += ga

            // Weight recent matches more heavily
            val weight = 1.0 - (index * 0.05)
            val resultScore = when {
                gf > ga -> 1.0
                gf == ga -> 0.5
                else -> 0.0
            }
            recentFormScore += resultScore * weight
        }

        val avgGoalsScored = goalsScored.toFloat() / matches.size
        val avgGoalsConceded = goalsConceded.toFloat() / matches.size
        val formFactor = (recentFormScore / matches.size).toFloat()

        // Normalize against league average (assumed 1.4 goals per game)
        val leagueAvgGoals = 1.4f
        val attack = (avgGoalsScored / leagueAvgGoals).coerceIn(0.3f, 3.0f)
        val defense = (leagueAvgGoals / maxOf(avgGoalsConceded, 0.5f)).coerceIn(0.3f, 3.0f)

        return TeamStrength(attack, defense, formFactor)
    }

    private fun poissonProbability(k: Int, lambda: Float): Double {
        if (lambda <= 0) return if (k == 0) 1.0 else 0.0
        var prob = exp(-lambda.toDouble())
        for (i in 1..k) {
            prob *= lambda / i
        }
        return prob
    }

    private fun buildPredictionFactors(
        homeStrength: TeamStrength,
        awayStrength: TeamStrength,
        homeAdvantage: Float
    ): List<PredictionFactor> {
        return listOf(
            PredictionFactor(
                name = "قوة الهجوم المنزلي",
                weight = homeStrength.attack,
                description = "متوسط أهداف الفريق المضيف مقارنة بمعدل الدوري",
                value = homeStrength.attack
            ),
            PredictionFactor(
                name = "قوة الدفاع الضيف",
                weight = awayStrength.defense,
                description = "قدرة الفريق الضيف على منع الأهداف",
                value = awayStrength.defense
            ),
            PredictionFactor(
                name = "قوة الهجوم الضيف",
                weight = awayStrength.attack,
                description = "متوسط أهداف الفريق الضيف مقارنة بمعدل الدوري",
                value = awayStrength.attack
            ),
            PredictionFactor(
                name = "قوة الدفاع المنزلي",
                weight = homeStrength.defense,
                description = "قدرة الفريق المضيف على منع الأهداف",
                value = homeStrength.defense
            ),
            PredictionFactor(
                name = "أفضلية الملعب",
                weight = homeAdvantage,
                description = "تأثير اللعب على أرض الفريق",
                value = homeAdvantage
            ),
            PredictionFactor(
                name = "فورما الفريق المضيف",
                weight = homeStrength.form,
                description = "أداء الفريق المضيف في المباريات الأخيرة",
                value = homeStrength.form
            ),
            PredictionFactor(
                name = "فورما الفريق الضيف",
                weight = awayStrength.form,
                description = "أداء الفريق الضيف في المباريات الأخيرة",
                value = awayStrength.form
            )
        )
    }
}