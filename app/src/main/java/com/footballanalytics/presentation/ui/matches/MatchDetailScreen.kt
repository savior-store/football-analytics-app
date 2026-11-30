package com.footballanalytics.presentation.ui.matches

import android.os.Bundle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.footballanalytics.R
import com.footballanalytics.domain.model.HeadToHeadData
import com.footballanalytics.domain.model.Match
import com.footballanalytics.domain.model.MatchPrediction
import com.footballanalytics.domain.model.MatchStatus
import com.footballanalytics.domain.model.UiState
import com.footballanalytics.presentation.ui.theme.FootballAnalyticsTheme
import com.footballanalytics.presentation.ui.utils.formatFullDateTime
import com.footballanalytics.presentation.viewmodel.MatchDetailViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme

import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailScreen(
    matchId: Int,
    modifier: Modifier = Modifier
) {
    val viewModel: MatchDetailViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val state: UiState<MatchDetailViewModel.MatchDetailData> = uiState

    LaunchedEffect(matchId) {
        if (state is UiState.Loading) viewModel.loadMatchDetails(matchId)
    }

    FootballAnalyticsTheme {
        Box(modifier = modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Top
            ) {
                TopAppBar(
                    title = { Text("تفاصيل المباراة", fontWeight = FontWeight.Bold) },
                    navigationIcon = { IconButton(onClick = { /* navigate back */ }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }},
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    actions = {
                        IconButton(onClick = { viewModel.refreshPrediction(matchId) }) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "تحديث التنبؤ"
                            )
                        }
                    }
                )

                when (state) {
                    is UiState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    is UiState.Error -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(state.message, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                        }
                    }
                    is UiState.Success -> {
                        val data = state.data
                        MatchDetailContent(data = data)
                    }
                    is UiState.Empty -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(state.message)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MatchDetailContent(data: MatchDetailViewModel.MatchDetailData) {
    val match = data.match
    val prediction = data.prediction

    androidx.compose.foundation.layout.Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Match Header
        MatchHeaderCard(match = match)

        // Score Card
        MatchScoreCard(match = match)

        // Prediction Card
        prediction?.let {
            PredictionCard(prediction = it, matchId = match.id)
        }

        // Team Forms
        if (data.homeTeamRecentForm.isNotEmpty() || data.awayTeamRecentForm.isNotEmpty()) {
            TeamFormSection(
                homeTeamName = match.homeTeam.name,
                homeTeamForm = data.homeTeamRecentForm,
                awayTeamName = match.awayTeam.name,
                awayTeamForm = data.awayTeamRecentForm
            )
        }

        // Head to Head
        data.headToHead?.let { h2h ->
            HeadToHeadSection(headToHead = h2h)
        }

        // Match Info
        MatchInfoCard(match = match)
    }
}

@Composable
fun MatchHeaderCard(match: Match) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(16.dp)
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = match.competition.name,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                MatchStatusBadge(status = match.status, isLive = match.status == MatchStatus.LIVE || match.status == MatchStatus.IN_PLAY)
            }

            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TeamView(team = match.homeTeam, isHome = true)
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "ضد", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = formatFullDateTime(match.utcDate),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TeamView(team = match.awayTeam, isHome = false)
            }
        }
    }
}

@Composable
fun MatchScoreCard(match: Match) {
    val homeScore = match.score.fullTime.home
    val awayScore = match.score.fullTime.away
    val halfTimeHome = match.score.halfTime?.home
    val halfTimeAway = match.score.halfTime?.away

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(text = "النتيجة", fontSize = 18.sp, fontWeight = FontWeight.Bold)

            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TeamScoreView(team = match.homeTeam, score = homeScore, isHome = true)
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (match.status == MatchStatus.FINISHED) {
                            "${homeScore ?: 0} - ${awayScore ?: 0}"
                        } else if (match.status == MatchStatus.LIVE || match.status == MatchStatus.IN_PLAY) {
                            "${homeScore ?: 0} - ${awayScore ?: 0}"
                        } else {
                            "-"
                        },
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (match.status == MatchStatus.FINISHED && halfTimeHome != null && halfTimeAway != null) {
                        Text(
                            text = "الشوط الأول: $halfTimeHome - $halfTimeAway",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                TeamScoreView(team = match.awayTeam, score = awayScore, isHome = false)
            }
        }
    }
}

@Composable
fun RowScope.TeamScoreView(team: com.footballanalytics.domain.model.TeamScore, score: Int?, isHome: Boolean) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.weight(1f),
        horizontalArrangement = if (isHome) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(team.crest)
                .crossfade(true)
                .build(),
            contentDescription = team.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(48.dp).clip(androidx.compose.foundation.shape.CircleShape)
        )
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Text(
                text = team.shortName ?: team.tla ?: team.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                textAlign = if (isHome) TextAlign.End else TextAlign.Start
            )
            Text(
                text = score?.toString() ?: "-",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = if (isHome) TextAlign.End else TextAlign.Start
            )
        }
    }
}

@Composable
fun PredictionCard(prediction: MatchPrediction, matchId: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(16.dp)
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "🤖 تنبؤ الذكاء الاصطناعي", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                ConfidenceBadge(confidence = prediction.confidence)
            }

            // Predicted Score
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "النتيجة المتوقعة",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${prediction.predictedScore.homeGoals} - ${prediction.predictedScore.awayGoals}",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "نطاق: ${prediction.predictedScore.homeGoalsRange.start}-${prediction.predictedScore.homeGoalsRange.last} : ${prediction.predictedScore.awayGoalsRange.start}-${prediction.predictedScore.awayGoalsRange.last}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Probabilities
            androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                ProbabilityBar(label = "فوز المضيف", probability = prediction.homeWinProbability, color = MaterialTheme.colorScheme.primary)
                ProbabilityBar(label = "تعادل", probability = prediction.drawProbability, color = MaterialTheme.colorScheme.secondary)
                ProbabilityBar(label = "فوز الضيف", probability = prediction.awayWinProbability, color = MaterialTheme.colorScheme.tertiary)
            }

            // Factors
            if (prediction.factors.isNotEmpty()) {
                Text(text = "عوامل التنبؤ", fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.fillMaxWidth().padding(top = 16.dp))
                androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    prediction.factors.forEach { factor ->
                        FactorRow(factor = factor)
                    }
                }
            }
        }
    }
}

@Composable
fun ProbabilityBar(label: String, probability: Float, color: Color) {
    val percent = (probability * 100).toInt()

    androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontSize = 14.sp)
            Text(text = "$percent%", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = color)
        }
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .padding(top = 4.dp)
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxWidth(probability.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(color)
            )
        }
    }
}

@Composable
fun ConfidenceBadge(confidence: Float) {
    val (text, color) = when {
        confidence > 0.7 -> "ثقة عالية" to Color.Green
        confidence > 0.4 -> "ثقة متوسطة" to Color(0xFFFF9800)
        else -> "ثقة منخفضة" to Color.Red
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text = text, fontSize = 10.sp, color = Color.White)
    }
}

@Composable
fun FactorRow(factor: com.footballanalytics.domain.model.PredictionFactor) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = factor.name, fontSize = 12.sp)
        Text(text = factor.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}

@Composable
fun TeamFormSection(
    homeTeamName: String,
    homeTeamForm: List<Match>,
    awayTeamName: String,
    awayTeamForm: List<Match>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(text = "فورما الفريقين (آخر 5 مباريات)", fontSize = 18.sp, fontWeight = FontWeight.Bold)

            TeamFormRow(teamName = homeTeamName, matches = homeTeamForm, isHome = true)
            androidx.compose.material3.HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            TeamFormRow(teamName = awayTeamName, matches = awayTeamForm, isHome = false)
        }
    }
}

@Composable
fun TeamFormRow(teamName: String, matches: List<Match>, isHome: Boolean) {
    androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(text = teamName, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            matches.take(5).forEach { match ->
                val isHomeMatch = match.homeTeam.name == teamName
                val gf = if (isHomeMatch) match.score.fullTime.home ?: 0 else match.score.fullTime.away ?: 0
                val ga = if (isHomeMatch) match.score.fullTime.away ?: 0 else match.score.fullTime.home ?: 0
                val resultChar = when {
                    gf > ga -> "W"
                    gf == ga -> "D"
                    else -> "L"
                }
                val resultColor = when (resultChar) {
                    "W" -> Color.Green
                    "D" -> Color(0xFFFF9800)
                    else -> Color.Red
                }

                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.size(36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = resultChar, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = resultColor)
                }
            }
        }
    }
}

@Composable
fun HeadToHeadSection(headToHead: HeadToHeadData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(text = "المواجهات المباشرة", fontSize = 18.sp, fontWeight = FontWeight.Bold)

            // Summary
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                H2HStat(teamName = headToHead.homeTeam.name, wins = headToHead.homeTeam.wins, draws = headToHead.homeTeam.draws, losses = headToHead.homeTeam.losses)
                androidx.compose.foundation.layout.Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "مجموع المباريات", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = headToHead.numberOfMatches.toString(), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    headToHead.totalGoals?.let { goals ->
                        Text(text = "إجمالي الأهداف: $goals", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                H2HStat(teamName = headToHead.awayTeam.name, wins = headToHead.awayTeam.wins, draws = headToHead.awayTeam.draws, losses = headToHead.awayTeam.losses)
            }

            // Recent H2H matches
            if (headToHead.matches.isNotEmpty()) {
                Text(text = "آخر المواجهات", fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.fillMaxWidth().padding(top = 16.dp))
                LazyColumn(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    items(headToHead.matches.take(5)) { match ->
                        H2HMatchRow(match = match)
                    }
                }
            }
        }
    }
}

@Composable
fun RowScope.H2HStat(teamName: String, wins: Int, draws: Int, losses: Int) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = teamName, fontSize = 12.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, textAlign = TextAlign.Center)
        androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.padding(top = 4.dp)) {
            StatBox(label = "ف", value = wins, color = Color.Green)
            StatBox(label = "ت", value = draws, color = Color(0xFFFF9800))
            StatBox(label = "خ", value = losses, color = Color.Red)
        }
    }
}

@Composable
fun StatBox(label: String, value: Int, color: Color) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .width(36.dp)
            .height(36.dp)
            .padding(horizontal = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.layout.Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = label, fontSize = 10.sp, color = color)
            Text(text = value.toString(), fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun H2HMatchRow(match: Match) {
    val homeScore = match.score.fullTime.home
    val awayScore = match.score.fullTime.away

    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = match.homeTeam.shortName ?: match.homeTeam.tla ?: match.homeTeam.name, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(text = "${homeScore ?: 0} - ${awayScore ?: 0}", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
        Text(text = match.awayTeam.shortName ?: match.awayTeam.tla ?: match.awayTeam.name, fontSize = 12.sp, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
    }
}

@Composable
fun MatchInfoCard(match: Match) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(text = "معلومات المباراة", fontSize = 18.sp, fontWeight = FontWeight.Bold)

            InfoRow(label = "المرحلة", value = match.stage ?: "غير محددة")
            InfoRow(label = "الجولة", value = match.matchday?.toString() ?: "غير محددة")
            InfoRow(label = "المجموعة", value = match.group ?: "غير محددة")
            InfoRow(label = "الحالة", value = match.status.displayName)
            match.odds?.let { odds ->
                InfoRow(label = "نسب الرهان", value = "1: ${odds.homeWin?.let { String.format("%.2f", it) }} | X: ${odds.draw?.let { String.format("%.2f", it) }} | 2: ${odds.awayWin?.let { String.format("%.2f", it) }}")
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 14.sp)
    }
}

@Composable
fun RowScope.TeamView(team: com.footballanalytics.domain.model.TeamScore, isHome: Boolean) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.weight(1f),
        horizontalArrangement = if (isHome) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(team.crest)
                .crossfade(true)
                .build(),
            contentDescription = team.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(40.dp).clip(androidx.compose.foundation.shape.CircleShape)
        )
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(horizontal = 8.dp).fillMaxWidth()
        ) {
            Text(
                text = team.shortName ?: team.tla ?: team.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                textAlign = if (isHome) TextAlign.End else TextAlign.Start,
                maxLines = 1
            )
        }
    }
}

@Composable
fun MatchStatusBadge(status: MatchStatus, isLive: Boolean) {
    val (text, color) = when (status) {
        MatchStatus.LIVE, MatchStatus.IN_PLAY -> "مباشرة" to Color.Red
        MatchStatus.FINISHED -> "منتهية" to MaterialTheme.colorScheme.primary
        MatchStatus.SCHEDULED -> "مجدولة" to MaterialTheme.colorScheme.onSurfaceVariant
        MatchStatus.POSTPONED -> "مؤجلة" to Color(0xFFFF9800)
        else -> status.displayName to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = Modifier
            .padding(4.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(color)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text = text, fontSize = 10.sp, color = Color.White)
    }
}