package com.footballanalytics.presentation.ui.home

import android.os.Bundle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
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
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.footballanalytics.R
import com.footballanalytics.domain.model.Competition
import com.footballanalytics.domain.model.Match
import com.footballanalytics.domain.model.MatchStatus
import com.footballanalytics.domain.model.UiState
import com.footballanalytics.presentation.ui.theme.FootballAnalyticsTheme
import com.footballanalytics.presentation.ui.utils.formatDate
import com.footballanalytics.presentation.ui.utils.formatTime
import com.footballanalytics.presentation.viewmodel.MainViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.BadgeDefaults

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onCompetitionClick: (Competition) -> Unit,
    onMatchClick: (Match) -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: MainViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedCompetition by viewModel.selectedCompetition.collectAsStateWithLifecycle()
    val state: UiState<MainViewModel.MainScreenData> = uiState

    LaunchedEffect(Unit) {
        if (state is UiState.Loading) viewModel.loadInitialData()
    }

    FootballAnalyticsTheme {
        Box(modifier = modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Top
            ) {
                // Top App Bar
                TopAppBar(
                    title = { Text("تحليل المباريات", fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    actions = {
                        IconButton(onClick = { viewModel.refreshCurrentCompetition() }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = stringResource(R.string.refresh)
                            )
                        }
                    }
                )

                // Content
                when (state) {
                    is UiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    is UiState.Error -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = state.message,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    is UiState.Success -> {
                        val data = state.data

                        if (data.competitions.isNotEmpty()) {
                            CompetitionsList(
                                competitions = data.competitions,
                                selectedCompetition = selectedCompetition,
                                onClick = onCompetitionClick
                            )
                        }

                        val selected = selectedCompetition
                        if (selected != null) {
                            if (data.liveMatches.isNotEmpty()) {
                                LiveMatchesSection(matches = data.liveMatches, onMatchClick = onMatchClick)
                            }

                            MatchesSection(
                                title = "مباريات ${selected.name}",
                                matches = data.matches,
                                onMatchClick = onMatchClick
                            )
                        }
                    }
                    is UiState.Empty -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(state.message)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CompetitionsList(
    competitions: List<Competition>,
    selectedCompetition: Competition?,
    onClick: (Competition) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            Text(
                text = "البطولات المتاحة",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )
            LazyColumn(
                modifier = Modifier.padding(16.dp)
            ) {
                items(competitions.filter { it.type == "LEAGUE" }) { competition ->
                    CompetitionItem(
                        competition = competition,
                        isSelected = selectedCompetition?.id == competition.id,
                        onClick = { onClick(competition) }
                    )
                }
            }
        }
    }
}

@Composable
fun CompetitionItem(
    competition: Competition,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .then(if (isSelected) Modifier.border(2.dp, MaterialTheme.colorScheme.primary) else Modifier),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(competition.emblem)
                    .crossfade(true)
                    .build(),
                contentDescription = competition.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp))
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp)
            ) {
                Text(
                    text = competition.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = competition.area.name,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "محدد",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun LiveMatchesSection(matches: List<Match>, onMatchClick: (Match) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "مباريات مباشرة 🔴",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Red
                )
                Text(
                    text = "${matches.size} مباراة",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            LazyColumn(
                modifier = Modifier.padding(16.dp)
            ) {
                items(matches) { match ->
                    MatchCard(match = match, isLive = true, onClick = { onMatchClick(match) })
                }
            }
        }
    }
}

@Composable
fun MatchesSection(
    title: String,
    matches: List<Match>,
    onMatchClick: (Match) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )
            LazyColumn(
                modifier = Modifier.padding(16.dp)
            ) {
                items(matches) { match ->
                    MatchCard(match = match, onClick = { onMatchClick(match) })
                }
            }
        }
    }
}

@Composable
fun MatchCard(
    match: Match,
    isLive: Boolean = false,
    onClick: () -> Unit
) {
    val homeScore = match.score.fullTime.home
    val awayScore = match.score.fullTime.away

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (isLive) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Match header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = match.competition.name,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                MatchStatusBadge(status = match.status, isLive = isLive)
            }

            // Teams and score
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TeamView(
                    team = match.homeTeam,
                    score = homeScore,
                    isHome = true
                )

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (match.status == MatchStatus.FINISHED) {
                            "${homeScore ?: 0} - ${awayScore ?: 0}"
                        } else if (match.status == MatchStatus.LIVE || match.status == MatchStatus.IN_PLAY) {
                            "${homeScore ?: 0} - ${awayScore ?: 0}  ⚽"
                        } else {
                            formatTime(match.utcDate)
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (match.status != MatchStatus.FINISHED && match.status != MatchStatus.LIVE && match.status != MatchStatus.IN_PLAY) {
                        Text(
                            text = formatDate(match.utcDate),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                TeamView(
                    team = match.awayTeam,
                    score = awayScore,
                    isHome = false
                )
            }

            // Odds if available
            match.odds?.let { odds ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    OddsView(label = "1", value = odds.homeWin)
                    OddsView(label = "X", value = odds.draw)
                    OddsView(label = "2", value = odds.awayWin)
                }
            }
        }
    }
}

@Composable
fun RowScope.TeamView(team: com.footballanalytics.domain.model.TeamScore, score: Int?, isHome: Boolean) {
    Row(
        modifier = Modifier.weight(1f),
        horizontalArrangement = if (isHome) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!isHome) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(team.crest)
                    .crossfade(true)
                    .build(),
                contentDescription = team.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(32.dp).clip(androidx.compose.foundation.shape.CircleShape)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        ) {
            Text(
                text = team.shortName ?: team.tla ?: team.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                textAlign = if (isHome) TextAlign.End else TextAlign.Start,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (isHome) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(team.crest)
                    .crossfade(true)
                    .build(),
                contentDescription = team.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(32.dp).clip(androidx.compose.foundation.shape.CircleShape)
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
            .clip(RoundedCornerShape(4.dp))
            .background(color)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text = text, fontSize = 10.sp, color = Color.White)
    }
}

@Composable
fun OddsView(label: String, value: Float?) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value?.let { String.format("%.2f", it) } ?: "-",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
