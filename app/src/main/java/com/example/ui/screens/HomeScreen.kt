package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.MatchEntity
import com.example.data.local.entity.TeamEntity
import com.example.ui.theme.BgDark
import com.example.ui.theme.CricketGreen
import com.example.ui.theme.CricketGreenDark
import com.example.ui.theme.MutedText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleGold
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCharcoal
import com.example.ui.theme.SurfaceElevated

private data class HomeMenuItem(
    val number: Int,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val testTag: String,
    val badgeText: String? = null,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    teams: List<TeamEntity>,
    inProgressMatches: List<MatchEntity>,
    completedMatchCount: Int,
    playerCount: Int,
    onNewMatch: () -> Unit,
    onManageTeams: () -> Unit,
    onManagePlayers: () -> Unit,
    onPlayingXi: () -> Unit,
    onResumeMatch: () -> Unit,
    onQuickResumeMatch: (Long) -> Unit,
    onMatchHistory: () -> Unit,
    onPlayerStats: () -> Unit,
    onBackupRestore: () -> Unit,
    onSettings: () -> Unit
) {
    val teamsMap = teams.associateBy { it.id }
    val latestLiveMatch = inProgressMatches.firstOrNull()

    val menuItems = listOf(
        HomeMenuItem(
            number = 1,
            title = "New Match",
            subtitle = "1st or 2nd Innings",
            icon = Icons.Default.AddCircle,
            testTag = "home_new_match",
            onClick = onNewMatch
        ),
        HomeMenuItem(
            number = 5,
            title = "Resume Match",
            subtitle = if (inProgressMatches.isEmpty()) "No live match" else "${inProgressMatches.size} live match",
            icon = Icons.Default.PlayArrow,
            testTag = "home_resume_match",
            badgeText = if (inProgressMatches.isNotEmpty()) "${inProgressMatches.size}" else null,
            onClick = onResumeMatch
        ),
        HomeMenuItem(
            number = 2,
            title = "Manage Teams",
            subtitle = "${teams.size} saved teams",
            icon = Icons.Default.Groups,
            testTag = "home_manage_teams",
            onClick = onManageTeams
        ),
        HomeMenuItem(
            number = 3,
            title = "Manage Players",
            subtitle = "$playerCount squad players",
            icon = Icons.Default.Person,
            testTag = "home_manage_players",
            onClick = onManagePlayers
        ),
        HomeMenuItem(
            number = 4,
            title = "Playing XI",
            subtitle = "Squad & batting order",
            icon = Icons.AutoMirrored.Filled.FormatListBulleted,
            testTag = "home_playing_xi",
            onClick = onPlayingXi
        ),
        HomeMenuItem(
            number = 6,
            title = "Match History",
            subtitle = "$completedMatchCount completed",
            icon = Icons.Default.History,
            testTag = "home_match_history",
            onClick = onMatchHistory
        ),
        HomeMenuItem(
            number = 7,
            title = "Player Statistics",
            subtitle = "Career batting & bowling",
            icon = Icons.Default.BarChart,
            testTag = "home_player_stats",
            onClick = onPlayerStats
        ),
        HomeMenuItem(
            number = 8,
            title = "Backup & Restore",
            subtitle = "Local JSON & PDF",
            icon = Icons.Default.Backup,
            testTag = "home_backup_restore",
            onClick = onBackupRestore
        ),
        HomeMenuItem(
            number = 9,
            title = "Settings",
            subtitle = "Overs, extras & rules",
            icon = Icons.Default.Settings,
            testTag = "home_settings",
            onClick = onSettings
        )
    )

    Scaffold(
        containerColor = BgDark,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero Official Super Shaheen Header Card
                item(span = { GridItemSpan(2) }) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SurfaceCharcoal,
                        border = BorderStroke(1.dp, SubtleGold.copy(alpha = 0.45f)),
                        tonalElevation = 4.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            SurfaceElevated,
                                            SurfaceCharcoal
                                        )
                                    )
                                )
                                .padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                // Official Super Shaheen Logo displayed prominently without cropping/distortion
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFFD6D6D6),
                                    border = BorderStroke(2.dp, SubtleGold),
                                    modifier = Modifier.size(92.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.logo_super_shaheen),
                                        contentDescription = "Official Super Shaheen Logo",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(4.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = CricketGreen.copy(alpha = 0.25f),
                                        border = BorderStroke(1.dp, CricketGreen)
                                    ) {
                                        Text(
                                            text = "OFFLINE CRICKET SCORER",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SubtleGold,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "TEAM SCORER",
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "SUPER SHAHEEN",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SubtleGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Official Club Scoring & Stats",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedText
                                    )
                                }
                            }
                        }
                    }
                }

                // Primary CTA Bar: Start New Match / Quick Resume Live Match
                item(span = { GridItemSpan(2) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onNewMatch,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CricketGreen,
                                contentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("hero_new_match_button")
                        ) {
                            Icon(Icons.Default.SportsCricket, contentDescription = null)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "START NEW MATCH",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (latestLiveMatch != null) {
                            val t1 = teamsMap[latestLiveMatch.team1Id]?.name ?: "Team 1"
                            val t2 = teamsMap[latestLiveMatch.team2Id]?.name ?: "Team 2"
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = CricketGreenDark.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, CricketGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onQuickResumeMatch(latestLiveMatch.id) }
                                    .testTag("quick_resume_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = CricketGreen
                                    ) {
                                        Text(
                                            text = "LIVE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureWhite,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "$t1 vs $t2",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PureWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Innings ${latestLiveMatch.currentInnings} • Tap to resume scoring",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SubtleGold
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Resume Match",
                                        tint = PureWhite
                                    )
                                }
                            }
                        }
                    }
                }

                // 9-option Dashboard Grid
                items(menuItems, key = { it.number }) { item ->
                    Card(
                        onClick = item.onClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
                        border = BorderStroke(1.dp, SurfaceBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(106.dp)
                            .testTag(item.testTag)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = CricketGreen.copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, CricketGreen.copy(alpha = 0.6f))
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title,
                                        tint = SubtleGold,
                                        modifier = Modifier
                                            .padding(7.dp)
                                            .size(20.dp)
                                    )
                                }

                                if (item.badgeText != null) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = CricketGreen
                                    ) {
                                        Text(
                                            text = item.badgeText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureWhite,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Column {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
