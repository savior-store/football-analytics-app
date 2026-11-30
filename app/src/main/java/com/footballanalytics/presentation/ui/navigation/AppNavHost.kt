package com.footballanalytics.presentation.ui.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.footballanalytics.presentation.ui.home.HomeScreen
import com.footballanalytics.presentation.ui.matches.MatchDetailScreen
import com.footballanalytics.presentation.ui.teams.TeamDetailScreen
import com.footballanalytics.presentation.viewmodel.MainViewModel
import com.footballanalytics.presentation.viewmodel.MatchDetailViewModel
import com.footballanalytics.presentation.viewmodel.TeamDetailViewModel

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    NavHost(navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                onCompetitionClick = { competition ->
                    navController.navigate("home") // Refresh current competition
                },
                onMatchClick = { match ->
                    navController.navigate("match/${match.id}")
                }
            )
        }

        composable(
            route = "match/{matchId}",
            arguments = listOf(androidx.navigation.navArgument("matchId") { type = androidx.navigation.NavType.IntType })
        ) { backStackEntry ->
            val matchId = backStackEntry.arguments?.getInt("matchId") ?: 0
            MatchDetailScreen(matchId = matchId)
        }

        composable(
            route = "team/{teamId}",
            arguments = listOf(androidx.navigation.navArgument("teamId") { type = androidx.navigation.NavType.IntType })
        ) { backStackEntry ->
            val teamId = backStackEntry.arguments?.getInt("teamId") ?: 0
            TeamDetailScreen(teamId = teamId)
        }
    }
}