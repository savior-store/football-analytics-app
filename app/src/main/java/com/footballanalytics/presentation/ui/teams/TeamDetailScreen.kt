package com.footballanalytics.presentation.ui.teams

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.footballanalytics.R
import com.footballanalytics.domain.model.Match
import com.footballanalytics.domain.model.Player
import com.footballanalytics.domain.model.Team
import com.footballanalytics.domain.model.TeamForm
import com.footballanalytics.domain.model.UiState
import com.footballanalytics.presentation.ui.theme.FootballAnalyticsTheme
import com.footballanalytics.presentation.ui.utils.formatDate
import com.footballanalytics.presentation.ui.utils.formatFullDateTime
import com.footballanalytics.presentation.viewmodel.TeamDetailViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamDetailScreen(
    teamId: Int,
    modifier: Modifier = Modifier
) {
    val viewModel: TeamDetailViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val state: UiState<TeamDetailViewModel.TeamDetailData> = uiState

    LaunchedEffect(teamId) {
        if (state is UiState.Loading) viewModel.loadTeamDetails(teamId)
    }

    FootballAnalyticsTheme {
        Box(modifier = modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Top
            ) {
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
                        TeamDetailContent(data = data)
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
fun TeamDetailContent(data: TeamDetailViewModel.TeamDetailData) {
    val team = data.team
    val squad = data.squad
    val recentMatches = data.recentMatches
    val form = data.form
    val upcomingMatches = data.upcomingMatches

    androidx.compose.foundation.layout.Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Team Header
        TeamHeaderCard(team = team)

        // Form Summary
        form?.let {
            TeamFormSummaryCard(form = it)
        }

        // Upcoming Matches
        if (upcomingMatches.isNotEmpty()) {
            UpcomingMatchesSection(matches = upcomingMatches)
        }

        // Recent Matches
        if (recentMatches.isNotEmpty()) {
            RecentMatchesSection(matches = recentMatches)
        }

        // Squad
        if (squad.isNotEmpty()) {
            SquadSection(squad = squad)
        }
    }
}

@Composable
fun TeamHeaderCard(team: Team) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(24.dp)
        ) {
            // Crest
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(team.crest)
                    .crossfade(true)
                    .build(),
                contentDescription = team.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .align(Alignment.CenterHorizontally)
            )

            androidx.compose.foundation.layout.Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = team.name,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                team.shortName?.let {
                    Text(text = it, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                androidx.compose.foundation.layout.Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    team.founded?.let {
                        Text(text = "تأسس: $it", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    team.venue?.let {
                        androidx.compose.foundation.layout.Row(modifier = Modifier.padding(start = 16.dp)) {
                            Text(text = "الملعب: $it", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                team.clubColors?.let {
                    Text(text = "الألوان: $it", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}

@Composable
fun TeamFormSummaryCard(form: TeamForm) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(text = "فورما آخر 10 مباريات", fontSize = 18.sp, fontWeight = FontWeight.Bold)

            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FormStat(label = "لعب", value = form.lastMatches.size.toString())
                FormStat(label = "فوز", value = form.lastMatches.count { it.result == com.footballanalytics.domain.model.Result.WIN }.toString(), color = Color.Green)
                FormStat(label = "تعادل", value = form.lastMatches.count { it.result == com.footballanalytics.domain.model.Result.DRAW }.toString(), color = Color(0xFFFF9800))
                FormStat(label = "خسارة", value = form.lastMatches.count { it.result == com.footballanalytics.domain.model.Result.LOSS }.toString(), color = Color.Red)
                FormStat(label = "أهداف", value = "${form.goalsScored}:${form.goalsConceded}")
                FormStat(label = "نظافة", value = form.cleanSheets.toString(), color = MaterialTheme.colorScheme.primary)
            }

            // Form string
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(text = "التسلسل: ", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                form.formString.forEachIndexed { index, char ->
                    val color = when (char) {
                        'W' -> Color.Green
                        'D' -> Color(0xFFFF9800)
                        'L' -> Color.Red
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                    Text(text = char.toString(), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color, modifier = Modifier.padding(horizontal = 4.dp))
                }
            }
        }
    }
}

@Composable
fun FormStat(label: String, value: String, color: Color = MaterialTheme.colorScheme.onSurface) {
    androidx.compose.foundation.layout.Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color)
        Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun UpcomingMatchesSection(matches: List<Match>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(text = "المباريات القادمة", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            LazyColumn(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                items(matches) { match ->
                    TeamMatchRow(match = match, teamName = match.homeTeam.name)
                }
            }
        }
    }
}

@Composable
fun RecentMatchesSection(matches: List<Match>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(text = "آخر المباريات", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            LazyColumn(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                items(matches) { match ->
                    TeamMatchRow(match = match, teamName = match.homeTeam.name)
                }
            }
        }
    }
}

@Composable
fun TeamMatchRow(match: Match, teamName: String) {
    val isHome = match.homeTeam.name == teamName
    val opponent = if (isHome) match.awayTeam else match.homeTeam
    val gf = if (isHome) match.score.fullTime.home ?: 0 else match.score.fullTime.away ?: 0
    val ga = if (isHome) match.score.fullTime.away ?: 0 else match.score.fullTime.home ?: 0

    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Date and competition
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.Start
        ) {
            Text(text = formatDate(match.utcDate), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = match.competition.name, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }

        // Teams and score
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.weight(2f),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TeamMiniView(team = match.homeTeam, score = if (isHome) gf else ga, isHome = true)
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.padding(horizontal = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (match.status == com.footballanalytics.domain.model.MatchStatus.FINISHED) {
                    Text(text = "$gf - $ga", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    ResultBadge(gf = gf, ga = ga)
                } else {
                    Text(text = formatDate(match.utcDate, "HH:mm"), fontSize = 14.sp)
                    Text(text = match.status.displayName, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            TeamMiniView(team = match.awayTeam, score = if (isHome) ga else gf, isHome = false)
        }

        // Venue
        Text(text = match.competition.name, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f).wrapContentWidth(Alignment.End))
    }
}

@Composable
fun RowScope.TeamMiniView(team: com.footballanalytics.domain.model.TeamScore, score: Int, isHome: Boolean) {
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
            modifier = Modifier.size(28.dp).clip(CircleShape)
        )
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            Text(
                text = team.shortName ?: team.tla ?: team.name,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                textAlign = if (isHome) TextAlign.End else TextAlign.Start,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ResultBadge(gf: Int, ga: Int) {
    val (text, color) = when {
        gf > ga -> "✓" to Color.Green
        gf == ga -> "=" to Color(0xFFFF9800)
        else -> "✗" to Color.Red
    }
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .size(20.dp)
            .background(color.copy(alpha = 0.2f))
            .clip(RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun SquadSection(squad: List<Player>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(text = "التشكيلة (${squad.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold)

            // Group by position
            val grouped = squad.groupBy { getPositionGroup(it.position) }

            val positionOrder = listOf("حارس مرمى", "مدافع", "لاعب وسط", "مهاجم", "غير محدد")
            positionOrder.forEach { position ->
                val players = grouped[position]
                if (players != null && players.isNotEmpty()) {
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                    ) {
                        Text(text = position, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                        ) {
                            items(players.sortedBy { it.shirtNumber ?: 99 }) { player ->
                                PlayerRow(player = player)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerRow(player: Player) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = player.shirtNumber?.toString() ?: "", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(32.dp))
        Text(text = player.name, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        player.position?.let {
            Text(text = it, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        player.nationality?.let {
            Text(text = it, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

fun getPositionGroup(position: String?): String {
    return when (position?.uppercase()) {
        "GOALKEEPER", "GK" -> "حارس مرمى"
        "DEFENDER", "DF", "CENTRE_BACK", "LEFT_BACK", "RIGHT_BACK", "FULL_BACK" -> "مدافع"
        "MIDFIELDER", "MF", "CENTRAL_MIDFIELDER", "DEFENSIVE_MIDFIELDER", "ATTACKING_MIDFIELDER", "LEFT_MIDFIELDER", "RIGHT_MIDFIELDER", "WINGER" -> "لاعب وسط"
        "FORWARD", "FW", "STRIKER", "CENTRE_FORWARD" -> "مهاجم"
        else -> "غير محدد"
    }
}