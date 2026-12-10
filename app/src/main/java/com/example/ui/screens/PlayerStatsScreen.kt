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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.PlayerCareerStats
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.ScorerTopBar
import com.example.ui.components.scorerTextFieldColors
import com.example.ui.theme.BgDark
import com.example.ui.theme.CricketGreen
import com.example.ui.theme.MutedText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleGold
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCharcoal
import com.example.ui.theme.SurfaceInput

private enum class StatsSort(val label: String) {
    RUNS("Most Runs"),
    WICKETS("Most Wickets"),
    STRIKE_RATE("Strike Rate"),
    ECONOMY("Best Economy")
}

@Composable
fun PlayerStatsScreen(
    stats: List<PlayerCareerStats>,
    onBack: () -> Unit
) {
    // Strictly separate Super Shaheen vs Opponent player statistics
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Super Shaheen, 1 = Opponents
    var sortMode by remember { mutableStateOf(StatsSort.RUNS) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredStats = remember(stats, selectedTab, sortMode, searchQuery) {
        val byGroup = if (selectedTab == 0) {
            stats.filter { it.isSuperShaheen }
        } else {
            stats.filter { !it.isSuperShaheen }
        }
        val byQuery = if (searchQuery.isBlank()) byGroup else {
            byGroup.filter {
                it.playerName.contains(searchQuery, ignoreCase = true) ||
                    it.teamName.contains(searchQuery, ignoreCase = true)
            }
        }
        when (sortMode) {
            StatsSort.RUNS -> byQuery.sortedByDescending { it.totalRuns }
            StatsSort.WICKETS -> byQuery.sortedByDescending { it.wickets }
            StatsSort.STRIKE_RATE -> byQuery.sortedByDescending { it.strikeRate }
            StatsSort.ECONOMY -> byQuery.sortedWith(compareBy({ if (it.bowlingBalls == 0) Double.MAX_VALUE else it.economyRate }))
        }
    }

    Scaffold(
        containerColor = BgDark,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ScorerTopBar(
                title = "Player Statistics",
                subtitle = "Career Batting & Bowling",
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
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = SurfaceCharcoal,
                contentColor = PureWhite,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = SubtleGold
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            text = "SUPER SHAHEEN",
                            color = if (selectedTab == 0) SubtleGold else MutedText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            text = "OPPONENTS",
                            color = if (selectedTab == 1) SubtleGold else MutedText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search player or team...", color = MutedText) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MutedText) },
                    singleLine = true,
                    colors = scorerTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StatsSort.entries.forEach { s ->
                        FilterChip(
                            selected = sortMode == s,
                            onClick = { sortMode = s },
                            label = { Text(s.label, style = MaterialTheme.typography.labelSmall) },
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

            if (filteredStats.isEmpty()) {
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
                        Text("No player statistics found", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        Text(
                            text = "Complete a match to see automatically calculated career batting and bowling records.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedText
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredStats, key = { it.playerId }) { p ->
                        PlayerCareerStatCard(stat = p)
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun PlayerCareerStatCard(stat: PlayerCareerStats) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
        border = BorderStroke(1.dp, SurfaceBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PlayerAvatar(
                    fullName = stat.playerName,
                    jerseyNumber = stat.jerseyNumber,
                    photoPath = stat.photoPath,
                    size = 46.dp,
                    accentColor = if (stat.isSuperShaheen) CricketGreen else SubtleGold
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(stat.playerName, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                    Text(
                        text = "#${stat.jerseyNumber} • ${stat.role.label} • ${stat.teamName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SubtleGold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SurfaceInput
                ) {
                    Text(
                        text = "${stat.matchesPlayed} M",
                        style = MaterialTheme.typography.labelMedium,
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = SurfaceBorder)
            Spacer(modifier = Modifier.height(8.dp))

            Text("BATTING", style = MaterialTheme.typography.labelSmall, color = SubtleGold, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatCell("INN", "${stat.inningsBatted}")
                StatCell("RUNS", "${stat.totalRuns}", highlight = true)
                StatCell("HS", stat.highestScoreFormatted)
                StatCell("NO", "${stat.notOuts}")
                StatCell("AVG", stat.battingAverageFormatted)
                StatCell("SR", stat.strikeRateFormatted)
                StatCell("4s/6s", "${stat.fours}/${stat.sixes}")
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text("BOWLING", style = MaterialTheme.typography.labelSmall, color = SubtleGold, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatCell("OV", stat.oversBowledFormatted)
                StatCell("RUNS", "${stat.runsConceded}")
                StatCell("WKTS", "${stat.wickets}", highlight = true)
                StatCell("AVG", stat.bowlingAverageFormatted)
                StatCell("ECON", stat.economyFormatted)
                StatCell("BB", stat.bestBowlingFormatted)
            }
        }
    }
}

@Composable
private fun StatCell(label: String, value: String, highlight: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MutedText)
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = if (highlight) SubtleGold else PureWhite,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium
        )
    }
}
