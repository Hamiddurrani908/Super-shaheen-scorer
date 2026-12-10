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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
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
import com.example.ui.theme.SurfaceInput
import com.example.ui.theme.WicketRed

@Composable
fun ManagePlayersScreen(
    teams: List<TeamEntity>,
    players: List<PlayerEntity>,
    initialTeamId: Long?,
    onBack: () -> Unit,
    onAddPlayer: (teamId: Long, fullName: String, jersey: Int, role: PlayerRole, photoPath: String?) -> Unit,
    onUpdatePlayer: (PlayerEntity) -> Unit,
    onReplacePlayer: (oldPlayer: PlayerEntity, newName: String, newJersey: Int, newRole: PlayerRole, newPhotoPath: String?) -> Unit,
    onDeletePlayer: (Long) -> Unit
) {
    val defaultTeamId = remember(teams, initialTeamId) {
        initialTeamId ?: teams.firstOrNull { it.isHomeTeam }?.id ?: teams.firstOrNull()?.id ?: 1L
    }
    var selectedTeamId by remember { mutableLongStateOf(defaultTeamId) }

    LaunchedEffect(teams, initialTeamId) {
        if (initialTeamId != null) {
            selectedTeamId = initialTeamId
        } else if (teams.none { it.id == selectedTeamId }) {
            teams.firstOrNull()?.let { selectedTeamId = it.id }
        }
    }

    val selectedTeam = teams.firstOrNull { it.id == selectedTeamId }
    val teamPlayers = remember(players, selectedTeamId) {
        players.filter { it.teamId == selectedTeamId }
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var editingPlayer by remember { mutableStateOf<PlayerEntity?>(null) }
    var replacingPlayer by remember { mutableStateOf<PlayerEntity?>(null) }
    var deletingPlayer by remember { mutableStateOf<PlayerEntity?>(null) }

    Scaffold(
        containerColor = BgDark,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ScorerTopBar(
                title = "Manage Players",
                subtitle = selectedTeam?.name ?: "Squad Roster",
                onBack = onBack
            )
        },
        floatingActionButton = {
            if (selectedTeam != null) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = CricketGreen,
                    contentColor = PureWhite,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .testTag("add_player_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Player")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            // Team selector chips keeping Super Shaheen and Opponent players strictly separated
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(teams, key = { it.id }) { team ->
                    FilterChip(
                        selected = team.id == selectedTeamId,
                        onClick = { selectedTeamId = team.id },
                        label = {
                            Text(
                                text = if (team.isHomeTeam) "★ ${team.name}" else team.name,
                                fontWeight = if (team.isHomeTeam) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CricketGreen,
                            selectedLabelColor = PureWhite,
                            containerColor = SurfaceCharcoal,
                            labelColor = MutedText
                        )
                    )
                }
            }

            if (selectedTeam != null) {
                Surface(
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, SurfaceBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TeamLogoBadge(
                            isSuperShaheen = selectedTeam.isHomeTeam,
                            logoPath = selectedTeam.logoPath,
                            shortCode = selectedTeam.shortCode,
                            size = 42.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedTeam.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                            Text(
                                text = "${teamPlayers.size} active players • Separate squad",
                                style = MaterialTheme.typography.labelSmall,
                                color = SubtleGold
                            )
                        }
                        TextButton(onClick = { showAddDialog = true }) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp), tint = SubtleGold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add", color = PureWhite)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (teamPlayers.isEmpty()) {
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
                        Text(
                            text = "No players in ${selectedTeam?.name ?: "this team"} yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tap + to add players with jersey numbers, photos, and roles.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedText
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(teamPlayers, key = { it.id }) { player ->
                        val role = PlayerRole.fromString(player.role)
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
                            border = BorderStroke(1.dp, SurfaceBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PlayerAvatar(
                                    fullName = player.fullName,
                                    jerseyNumber = player.jerseyNumber,
                                    photoPath = player.photoPath,
                                    size = 48.dp,
                                    accentColor = if (selectedTeam?.isHomeTeam == true) CricketGreen else SubtleGold
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = player.fullName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = SurfaceInput
                                        ) {
                                            Text(
                                                text = "#${player.jerseyNumber}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = SubtleGold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = CricketGreen.copy(alpha = 0.22f)
                                        ) {
                                            Text(
                                                text = role.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PureWhite,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                IconButton(onClick = { editingPlayer = player }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Player", tint = PureWhite)
                                }
                                IconButton(onClick = { replacingPlayer = player }) {
                                    Icon(Icons.Default.SwapHoriz, contentDescription = "Replace Player", tint = SubtleGold)
                                }
                                IconButton(onClick = { deletingPlayer = player }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Player", tint = WicketRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog && selectedTeam != null) {
        AddOrEditPlayerDialog(
            title = "Add Player to ${selectedTeam.name}",
            confirmLabel = "Add Player",
            onDismiss = { showAddDialog = false },
            onConfirm = { name, jersey, role, photoPath ->
                onAddPlayer(selectedTeam.id, name, jersey, role, photoPath)
                showAddDialog = false
            }
        )
    }

    editingPlayer?.let { target ->
        AddOrEditPlayerDialog(
            title = "Edit Player",
            confirmLabel = "Save Changes",
            initialPlayer = target,
            onDismiss = { editingPlayer = null },
            onConfirm = { name, jersey, role, photoPath ->
                onUpdatePlayer(
                    target.copy(
                        fullName = name,
                        jerseyNumber = jersey,
                        role = role.name,
                        photoPath = photoPath
                    )
                )
                editingPlayer = null
            }
        )
    }

    replacingPlayer?.let { target ->
        AddOrEditPlayerDialog(
            title = "Replace ${target.fullName}",
            confirmLabel = "Replace Player",
            onDismiss = { replacingPlayer = null },
            onConfirm = { name, jersey, role, photoPath ->
                onReplacePlayer(target, name, jersey, role, photoPath)
                replacingPlayer = null
            }
        )
    }

    deletingPlayer?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingPlayer = null },
            containerColor = SurfaceCharcoal,
            title = { Text("Remove ${target.fullName}?", color = PureWhite) },
            text = {
                Text(
                    "Player will be removed from the active squad. Any past match scorecards are safely preserved.",
                    color = MutedText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePlayer(target.id)
                        deletingPlayer = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WicketRed, contentColor = PureWhite)
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingPlayer = null }) {
                    Text("Cancel", color = MutedText)
                }
            }
        )
    }
}
