package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.MatchEntity
import com.example.data.local.entity.TeamEntity
import com.example.ui.components.ScorerTopBar
import com.example.ui.components.TeamLogoBadge
import com.example.ui.theme.BgDark
import com.example.ui.theme.CricketGreen
import com.example.ui.theme.MutedText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleGold
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCharcoal
import com.example.ui.theme.WicketRed
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class HistoryFilter(val label: String) {
    ALL("All"),
    COMPLETED("Completed"),
    IN_PROGRESS("Unfinished")
}

@Composable
fun MatchHistoryScreen(
    viewModel: MainViewModel,
    teams: List<TeamEntity>,
    matches: List<MatchEntity>,
    resumeOnlyMode: Boolean,
    onBack: () -> Unit,
    onResumeMatch: (Long) -> Unit,
    onViewScorecard: (Long) -> Unit,
    onNewMatch: () -> Unit
) {
    val teamsMap = remember(teams) { teams.associateBy { it.id } }
    val allInnings by viewModel.repository.database.matchDao().observeAllInnings()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val inningsByMatch = remember(allInnings) { allInnings.groupBy { it.matchId } }

    var filter by remember {
        mutableStateOf(if (resumeOnlyMode) HistoryFilter.IN_PROGRESS else HistoryFilter.ALL)
    }
    var deletingMatch by remember { mutableStateOf<MatchEntity?>(null) }

    val filteredMatches = remember(matches, filter) {
        when (filter) {
            HistoryFilter.ALL -> matches
            HistoryFilter.COMPLETED -> matches.filter { it.status == "COMPLETED" }
            HistoryFilter.IN_PROGRESS -> matches.filter { it.status == "IN_PROGRESS" }
        }
    }

    Scaffold(
        containerColor = BgDark,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ScorerTopBar(
                title = if (resumeOnlyMode) "Resume Match" else "Match History",
                subtitle = "${filteredMatches.size} match${if (filteredMatches.size == 1) "" else "es"}",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            if (!resumeOnlyMode) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HistoryFilter.entries.forEach { f ->
                        FilterChip(
                            selected = filter == f,
                            onClick = { filter = f },
                            label = { Text(f.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CricketGreen,
                                selectedLabelColor = PureWhite,
                                containerColor = SurfaceCharcoal,
                                labelColor = MutedText
                            )
                        )
                    }
                }
            }

            if (filteredMatches.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceCharcoal,
                    border = BorderStroke(1.dp, SurfaceBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.History, contentDescription = null, tint = MutedText, modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (resumeOnlyMode) "No unfinished matches" else "No matches recorded yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Start a new match and all ball-by-ball progress will save automatically offline.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedText
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onNewMatch,
                            colors = ButtonDefaults.buttonColors(containerColor = CricketGreen, contentColor = PureWhite)
                        ) {
                            Text("Start New Match")
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredMatches, key = { it.id }) { match ->
                        val t1 = teamsMap[match.team1Id]
                        val t2 = teamsMap[match.team2Id]
                        val innList = inningsByMatch[match.id].orEmpty().sortedBy { it.inningsNumber }
                        val dateStr = SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.getDefault()).format(Date(match.createdAt))
                        val isLive = match.status == "IN_PROGRESS"

                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
                            border = BorderStroke(1.dp, if (isLive) CricketGreen else SurfaceBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isLive) CricketGreen else SurfaceBorder.copy(alpha = 0.45f)
                                    ) {
                                        Text(
                                            text = if (isLive) "IN PROGRESS" else "COMPLETED",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureWhite,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(dateStr, style = MaterialTheme.typography.labelSmall, color = MutedText)
                                        IconButton(
                                            onClick = { deletingMatch = match },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete Match", tint = WicketRed, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TeamLogoBadge(t1?.isHomeTeam == true, t1?.logoPath, t1?.shortCode ?: "T1", 36.dp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(t1?.name ?: "Team 1", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                        val inn1 = innList.firstOrNull { it.battingTeamId == match.team1Id }
                                        if (inn1 != null) {
                                            Text(
                                                text = "${inn1.totalRuns}/${inn1.wickets} (${inn1.legalBalls / 6}.${inn1.legalBalls % 6} ov)",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = SubtleGold
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TeamLogoBadge(t2?.isHomeTeam == true, t2?.logoPath, t2?.shortCode ?: "T2", 36.dp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(t2?.name ?: "Team 2", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                        val inn2 = innList.firstOrNull { it.battingTeamId == match.team2Id }
                                        if (inn2 != null) {
                                            Text(
                                                text = "${inn2.totalRuns}/${inn2.wickets} (${inn2.legalBalls / 6}.${inn2.legalBalls % 6} ov)",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = SubtleGold
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (match.resultSummary.isNotBlank()) match.resultSummary else "${match.tournamentName} • ${match.venue}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (match.resultSummary.isNotBlank()) SubtleGold else MutedText
                                )

                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (isLive) {
                                        Button(
                                            onClick = { onResumeMatch(match.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = CricketGreen, contentColor = PureWhite),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("resume_match_${match.id}")
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Resume")
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { onViewScorecard(match.id) },
                                        border = BorderStroke(1.dp, SubtleGold),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("view_scorecard_${match.id}")
                                    ) {
                                        Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp), tint = SubtleGold)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Scorecard", color = PureWhite)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    deletingMatch?.let { m ->
        AlertDialog(
            onDismissRequest = { deletingMatch = null },
            containerColor = SurfaceCharcoal,
            title = { Text("Delete Match?", color = PureWhite) },
            text = { Text("Removes this match and its ball-by-ball scorecard permanently.", color = MutedText) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteMatch(m.id)
                        deletingMatch = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WicketRed, contentColor = PureWhite)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deletingMatch = null }) { Text("Cancel", color = MutedText) }
            }
        )
    }
}
