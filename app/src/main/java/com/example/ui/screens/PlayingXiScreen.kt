package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import com.example.data.local.entity.PlayerEntity
import com.example.data.local.entity.TeamEntity
import com.example.data.model.PlayerRole
import com.example.ui.components.AddOrEditPlayerDialog
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.ScorerTopBar
import com.example.ui.components.TeamLogoBadge
import com.example.ui.theme.BgDark
import com.example.ui.theme.CricketGreen
import com.example.ui.theme.MutedText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleGold
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCharcoal
import com.example.ui.theme.SurfaceElevated
import com.example.ui.viewmodel.MainViewModel

@Composable
fun PlayingXiScreen(
    viewModel: MainViewModel,
    teams: List<TeamEntity>,
    players: List<PlayerEntity>,
    inProgressMatches: List<MatchEntity>,
    onBack: () -> Unit,
    onStartNewMatch: () -> Unit
) {
    val teamsMap = remember(teams) { teams.associateBy { it.id } }
    var selectedMatchId by remember { mutableLongStateOf(inProgressMatches.firstOrNull()?.id ?: -1L) }
    var selectedTeamId by remember { mutableLongStateOf(teams.firstOrNull { it.isHomeTeam }?.id ?: 1L) }

    LaunchedEffect(inProgressMatches) {
        if (selectedMatchId == -1L && inProgressMatches.isNotEmpty()) {
            selectedMatchId = inProgressMatches.first().id
        }
    }

    val activeBundle by viewModel.observeMatchBundle(selectedMatchId)
        .collectAsStateWithLifecycle(initialValue = null)

    val selectedTeam = teamsMap[selectedTeamId]
    val squadPlayers = remember(players, selectedTeamId) {
        players.filter { it.teamId == selectedTeamId }
    }

    var orderedSelectedIds by remember { mutableStateOf<List<Long>>(emptyList()) }

    LaunchedEffect(selectedMatchId, selectedTeamId, activeBundle, squadPlayers) {
        val bundle = activeBundle
        if (bundle != null && (bundle.match.team1Id == selectedTeamId || bundle.match.team2Id == selectedTeamId)) {
            val savedXi = bundle.playingXi
                .filter { it.teamId == selectedTeamId }
                .sortedBy { it.battingOrder }
                .map { it.playerId }
            orderedSelectedIds = if (savedXi.isNotEmpty()) savedXi else squadPlayers.take(11).map { it.id }
        } else {
            orderedSelectedIds = squadPlayers.take(11).map { it.id }
        }
    }

    var showAddPlayerDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BgDark,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ScorerTopBar(
                title = "Playing XI",
                subtitle = "${orderedSelectedIds.size}/11 Selected",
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
            if (inProgressMatches.isNotEmpty()) {
                Text(
                    text = "ACTIVE MATCH LINEUP",
                    style = MaterialTheme.typography.labelSmall,
                    color = SubtleGold,
                    modifier = Modifier.padding(start = 16.dp, top = 10.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(inProgressMatches, key = { it.id }) { m ->
                        val t1 = teamsMap[m.team1Id]?.shortCode ?: "T1"
                        val t2 = teamsMap[m.team2Id]?.shortCode ?: "T2"
                        FilterChip(
                            selected = m.id == selectedMatchId,
                            onClick = {
                                selectedMatchId = m.id
                                selectedTeamId = m.team1Id
                            },
                            label = { Text("$t1 vs $t2 (Inn ${m.currentInnings})") },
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

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(teams, key = { it.id }) { team ->
                    FilterChip(
                        selected = team.id == selectedTeamId,
                        onClick = { selectedTeamId = team.id },
                        label = { Text(team.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SubtleGold,
                            selectedLabelColor = BgDark,
                            containerColor = SurfaceCharcoal,
                            labelColor = MutedText
                        )
                    )
                }
            }

            if (selectedTeam != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, SurfaceBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TeamLogoBadge(
                            isSuperShaheen = selectedTeam.isHomeTeam,
                            logoPath = selectedTeam.logoPath,
                            shortCode = selectedTeam.shortCode,
                            size = 40.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${selectedTeam.name} Playing XI",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                            Text(
                                text = "${orderedSelectedIds.size} selected (tap to toggle, arrows for batting order)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedText
                            )
                        }
                        TextButton(onClick = { showAddPlayerDialog = true }) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp), tint = SubtleGold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add", color = PureWhite)
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Selected XI in batting order first
                val selectedPlayers = orderedSelectedIds.mapNotNull { id -> squadPlayers.firstOrNull { it.id == id } }
                val benchPlayers = squadPlayers.filter { it.id !in orderedSelectedIds }

                if (selectedPlayers.isNotEmpty()) {
                    item {
                        Text(
                            text = "PLAYING XI (${selectedPlayers.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = SubtleGold
                        )
                    }
                    itemsIndexed(selectedPlayers, key = { _, p -> "xi_${p.id}" }) { index, player ->
                        val role = PlayerRole.fromString(player.role)
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
                            border = BorderStroke(1.dp, CricketGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    orderedSelectedIds = orderedSelectedIds.filterNot { it == player.id }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${index + 1}.",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SubtleGold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(26.dp)
                                )
                                PlayerAvatar(
                                    fullName = player.fullName,
                                    jerseyNumber = player.jerseyNumber,
                                    photoPath = player.photoPath,
                                    size = 38.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(player.fullName, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                    Text("#${player.jerseyNumber} • ${role.label}", style = MaterialTheme.typography.labelSmall, color = MutedText)
                                }
                                IconButton(
                                    onClick = {
                                        if (index > 0) {
                                            val mutable = orderedSelectedIds.toMutableList()
                                            val tmp = mutable[index - 1]
                                            mutable[index - 1] = mutable[index]
                                            mutable[index] = tmp
                                            orderedSelectedIds = mutable
                                        }
                                    },
                                    enabled = index > 0
                                ) {
                                    Icon(Icons.Default.ArrowUpward, contentDescription = "Move Up", tint = PureWhite)
                                }
                                IconButton(
                                    onClick = {
                                        if (index < selectedPlayers.lastIndex) {
                                            val mutable = orderedSelectedIds.toMutableList()
                                            val tmp = mutable[index + 1]
                                            mutable[index + 1] = mutable[index]
                                            mutable[index] = tmp
                                            orderedSelectedIds = mutable
                                        }
                                    },
                                    enabled = index < selectedPlayers.lastIndex
                                ) {
                                    Icon(Icons.Default.ArrowDownward, contentDescription = "Move Down", tint = PureWhite)
                                }
                                Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = CricketGreen)
                            }
                        }
                    }
                }

                if (benchPlayers.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "BENCH / SQUAD (${benchPlayers.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MutedText
                        )
                    }
                    items(benchPlayers, key = { "bench_${it.id}" }) { player ->
                        val role = PlayerRole.fromString(player.role)
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
                            border = BorderStroke(1.dp, SurfaceBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = orderedSelectedIds.size < 11) {
                                    if (orderedSelectedIds.size < 11) {
                                        orderedSelectedIds = orderedSelectedIds + player.id
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PlayerAvatar(
                                    fullName = player.fullName,
                                    jerseyNumber = player.jerseyNumber,
                                    photoPath = player.photoPath,
                                    size = 38.dp,
                                    accentColor = SurfaceBorder
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(player.fullName, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                    Text("#${player.jerseyNumber} • ${role.label}", style = MaterialTheme.typography.labelSmall, color = MutedText)
                                }
                                Icon(Icons.Outlined.Circle, contentDescription = "Select", tint = MutedText)
                            }
                        }
                    }
                }
            }

            Surface(
                color = SurfaceCharcoal,
                border = BorderStroke(1.dp, SurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (activeBundle != null && (activeBundle?.match?.team1Id == selectedTeamId || activeBundle?.match?.team2Id == selectedTeamId)) {
                        Button(
                            onClick = {
                                viewModel.savePlayingXiForMatch(selectedMatchId, selectedTeamId, orderedSelectedIds)
                            },
                            enabled = orderedSelectedIds.size >= 2,
                            colors = ButtonDefaults.buttonColors(containerColor = CricketGreen, contentColor = PureWhite),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_playing_xi_button")
                        ) {
                            Text("Save Playing XI to Match")
                        }
                    } else {
                        Button(
                            onClick = onStartNewMatch,
                            colors = ButtonDefaults.buttonColors(containerColor = CricketGreen, contentColor = PureWhite),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Use Lineup in New Match")
                        }
                    }
                }
            }
        }
    }

    if (showAddPlayerDialog && selectedTeam != null) {
        AddOrEditPlayerDialog(
            title = "Add Player to ${selectedTeam.name}",
            confirmLabel = "Add & Select",
            onDismiss = { showAddPlayerDialog = false },
            onConfirm = { name, jersey, role, photoPath ->
                viewModel.addPlayer(selectedTeam.id, name, jersey, role, photoPath) { newId ->
                    if (orderedSelectedIds.size < 11) {
                        orderedSelectedIds = orderedSelectedIds + newId
                    }
                }
                showAddPlayerDialog = false
            }
        )
    }
}
