package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.BackupRestoreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveScoringScreen
import com.example.ui.screens.ManagePlayersScreen
import com.example.ui.screens.ManageTeamsScreen
import com.example.ui.screens.MatchHistoryScreen
import com.example.ui.screens.NewMatchSetupScreen
import com.example.ui.screens.PlayerStatsScreen
import com.example.ui.screens.PlayingXiScreen
import com.example.ui.screens.ScorecardScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CricketGreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceElevated
import com.example.ui.viewmodel.MainViewModel

object Routes {
    const val HOME = "home"
    const val NEW_MATCH = "new_match"
    const val MANAGE_TEAMS = "manage_teams"
    const val MANAGE_PLAYERS = "manage_players"
    const val PLAYING_XI = "playing_xi"
    const val RESUME_MATCH = "resume_match"
    const val MATCH_HISTORY = "match_history"
    const val PLAYER_STATS = "player_stats"
    const val BACKUP_RESTORE = "backup_restore"
    const val SETTINGS = "settings"
    const val LIVE_SCORING = "live_scoring/{matchId}"
    const val SCORECARD = "scorecard/{matchId}"

    fun managePlayers(teamId: Long? = null): String =
        if (teamId != null) "$MANAGE_PLAYERS?teamId=$teamId" else MANAGE_PLAYERS

    fun liveScoring(matchId: Long): String = "live_scoring/$matchId"
    fun scorecard(matchId: Long): String = "scorecard/$matchId"
}

@Composable
fun ScorerAppRoot(
    viewModel: MainViewModel = viewModel()
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val teams by viewModel.teams.collectAsStateWithLifecycle()
    val players by viewModel.allActivePlayers.collectAsStateWithLifecycle()
    val allMatches by viewModel.allMatches.collectAsStateWithLifecycle()
    val inProgressMatches by viewModel.inProgressMatches.collectAsStateWithLifecycle()
    val careerStats by viewModel.careerStats.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Routes.HOME
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    teams = teams,
                    inProgressMatches = inProgressMatches,
                    completedMatchCount = allMatches.count { it.status == "COMPLETED" },
                    playerCount = players.size,
                    onNewMatch = { navController.navigate(Routes.NEW_MATCH) },
                    onManageTeams = { navController.navigate(Routes.MANAGE_TEAMS) },
                    onManagePlayers = { navController.navigate(Routes.managePlayers()) },
                    onPlayingXi = { navController.navigate(Routes.PLAYING_XI) },
                    onResumeMatch = { navController.navigate(Routes.RESUME_MATCH) },
                    onQuickResumeMatch = { matchId -> navController.navigate(Routes.liveScoring(matchId)) },
                    onMatchHistory = { navController.navigate(Routes.MATCH_HISTORY) },
                    onPlayerStats = { navController.navigate(Routes.PLAYER_STATS) },
                    onBackupRestore = { navController.navigate(Routes.BACKUP_RESTORE) },
                    onSettings = { navController.navigate(Routes.SETTINGS) }
                )
            }

            composable(Routes.MANAGE_TEAMS) {
                ManageTeamsScreen(
                    teams = teams,
                    players = players,
                    onBack = { navController.popBackStack() },
                    onOpenTeamRoster = { teamId -> navController.navigate(Routes.managePlayers(teamId)) },
                    onAddOpponent = { name, shortCode, logoPath ->
                        viewModel.addOpponentTeam(name, shortCode, logoPath)
                    },
                    onUpdateOpponent = { team -> viewModel.updateOpponentTeam(team) },
                    onDeleteOpponent = { teamId -> viewModel.deleteOpponentTeam(teamId) }
                )
            }

            composable(
                route = "${Routes.MANAGE_PLAYERS}?teamId={teamId}",
                arguments = listOf(navArgument("teamId") {
                    type = NavType.LongType
                    defaultValue = -1L
                })
            ) { backStackEntry ->
                val argTeamId = backStackEntry.arguments?.getLong("teamId")?.takeIf { it > 0 }
                ManagePlayersScreen(
                    teams = teams,
                    players = players,
                    initialTeamId = argTeamId,
                    onBack = { navController.popBackStack() },
                    onAddPlayer = { teamId, name, jersey, role, photoPath ->
                        viewModel.addPlayer(teamId, name, jersey, role, photoPath)
                    },
                    onUpdatePlayer = { player -> viewModel.updatePlayer(player) },
                    onReplacePlayer = { oldP, name, jersey, role, photoPath ->
                        viewModel.replacePlayer(oldP, name, jersey, role, photoPath)
                    },
                    onDeletePlayer = { playerId -> viewModel.deletePlayer(playerId) }
                )
            }

            composable(Routes.PLAYING_XI) {
                PlayingXiScreen(
                    viewModel = viewModel,
                    teams = teams,
                    players = players,
                    inProgressMatches = inProgressMatches,
                    onBack = { navController.popBackStack() },
                    onStartNewMatch = { navController.navigate(Routes.NEW_MATCH) }
                )
            }

            composable(Routes.NEW_MATCH) {
                NewMatchSetupScreen(
                    viewModel = viewModel,
                    teams = teams,
                    players = players,
                    matches = allMatches,
                    settings = settings,
                    onBack = { navController.popBackStack() },
                    onMatchStarted = { matchId ->
                        navController.navigate(Routes.liveScoring(matchId)) {
                            popUpTo(Routes.HOME)
                        }
                    }
                )
            }

            composable(
                route = Routes.LIVE_SCORING,
                arguments = listOf(navArgument("matchId") { type = NavType.LongType })
            ) { backStackEntry ->
                val matchId = backStackEntry.arguments?.getLong("matchId") ?: 0L
                LiveScoringScreen(
                    matchId = matchId,
                    viewModel = viewModel,
                    settings = settings,
                    onBack = { navController.popBackStack() },
                    onOpenScorecard = { id -> navController.navigate(Routes.scorecard(id)) }
                )
            }

            composable(
                route = Routes.SCORECARD,
                arguments = listOf(navArgument("matchId") { type = NavType.LongType })
            ) { backStackEntry ->
                val matchId = backStackEntry.arguments?.getLong("matchId") ?: 0L
                ScorecardScreen(
                    matchId = matchId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.RESUME_MATCH) {
                MatchHistoryScreen(
                    viewModel = viewModel,
                    teams = teams,
                    matches = allMatches,
                    resumeOnlyMode = true,
                    onBack = { navController.popBackStack() },
                    onResumeMatch = { id -> navController.navigate(Routes.liveScoring(id)) },
                    onViewScorecard = { id -> navController.navigate(Routes.scorecard(id)) },
                    onNewMatch = { navController.navigate(Routes.NEW_MATCH) }
                )
            }

            composable(Routes.MATCH_HISTORY) {
                MatchHistoryScreen(
                    viewModel = viewModel,
                    teams = teams,
                    matches = allMatches,
                    resumeOnlyMode = false,
                    onBack = { navController.popBackStack() },
                    onResumeMatch = { id -> navController.navigate(Routes.liveScoring(id)) },
                    onViewScorecard = { id -> navController.navigate(Routes.scorecard(id)) },
                    onNewMatch = { navController.navigate(Routes.NEW_MATCH) }
                )
            }

            composable(Routes.PLAYER_STATS) {
                PlayerStatsScreen(
                    stats = careerStats,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.BACKUP_RESTORE) {
                BackupRestoreScreen(
                    viewModel = viewModel,
                    teams = teams,
                    matches = allMatches,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    viewModel = viewModel,
                    settings = settings,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = SurfaceElevated,
                contentColor = PureWhite,
                actionColor = CricketGreen
            )
        }
    }
}
