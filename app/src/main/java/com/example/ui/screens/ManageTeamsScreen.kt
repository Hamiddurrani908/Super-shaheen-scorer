package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ScorerApplication
import com.example.data.local.entity.PlayerEntity
import com.example.data.local.entity.TeamEntity
import com.example.ui.components.ScorerTopBar
import com.example.ui.components.TeamLogoBadge
import com.example.ui.components.scorerTextFieldColors
import com.example.ui.theme.BgDark
import com.example.ui.theme.CricketGreen
import com.example.ui.theme.MutedText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleGold
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCharcoal
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.WicketRed
import kotlinx.coroutines.launch

@Composable
fun ManageTeamsScreen(
    teams: List<TeamEntity>,
    players: List<PlayerEntity>,
    onBack: () -> Unit,
    onOpenTeamRoster: (Long) -> Unit,
    onAddOpponent: (name: String, shortCode: String, logoPath: String?) -> Unit,
    onUpdateOpponent: (TeamEntity) -> Unit,
    onDeleteOpponent: (Long) -> Unit
) {
    val homeTeam = teams.firstOrNull { it.isHomeTeam }
    val opponentTeams = teams.filter { !it.isHomeTeam }
    val playerCounts = remember(players) { players.groupingBy { it.teamId }.eachCount() }

    var showTeamDialog by remember { mutableStateOf(false) }
    var editingTeam by remember { mutableStateOf<TeamEntity?>(null) }
    var deletingTeam by remember { mutableStateOf<TeamEntity?>(null) }

    Scaffold(
        containerColor = BgDark,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ScorerTopBar(
                title = "Manage Teams",
                subtitle = "Super Shaheen & Opponents",
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTeam = null
                    showTeamDialog = true
                },
                containerColor = CricketGreen,
                contentColor = PureWhite,
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("add_opponent_team_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Opponent Team")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (homeTeam != null) {
                item {
                    Text(
                        text = "OFFICIAL HOME TEAM",
                        style = MaterialTheme.typography.labelLarge,
                        color = SubtleGold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceElevated),
                        border = BorderStroke(1.5.dp, SubtleGold.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TeamLogoBadge(
                                isSuperShaheen = true,
                                logoPath = null,
                                shortCode = homeTeam.shortCode,
                                size = 68.dp
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = homeTeam.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${playerCounts[homeTeam.id] ?: 0} Permanent Squad Players",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedText
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { onOpenTeamRoster(homeTeam.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CricketGreen, contentColor = PureWhite),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("open_super_shaheen_squad")
                                ) {
                                    Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Manage Squad")
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "OPPONENT TEAMS (${opponentTeams.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = SubtleGold
                    )
                    TextButton(
                        onClick = {
                            editingTeam = null
                            showTeamDialog = true
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = CricketGreen)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New Opponent", color = PureWhite)
                    }
                }
            }

            if (opponentTeams.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceCharcoal,
                        border = BorderStroke(1.dp, SurfaceBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Groups,
                                contentDescription = null,
                                tint = MutedText,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No opponent teams saved yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                            Text(
                                text = "Tap + to create separate opponent teams with logos and rosters.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedText
                            )
                        }
                    }
                }
            } else {
                items(opponentTeams, key = { it.id }) { team ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
                        border = BorderStroke(1.dp, SurfaceBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TeamLogoBadge(
                                isSuperShaheen = false,
                                logoPath = team.logoPath,
                                shortCode = team.shortCode,
                                size = 54.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = team.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                                Text(
                                    text = "${team.shortCode} • ${playerCounts[team.id] ?: 0} players",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedText
                                )
                            }
                            OutlinedButton(
                                onClick = { onOpenTeamRoster(team.id) },
                                border = BorderStroke(1.dp, CricketGreen),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Players", color = PureWhite, style = MaterialTheme.typography.labelMedium)
                            }
                            IconButton(
                                onClick = {
                                    editingTeam = team
                                    showTeamDialog = true
                                }
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Team", tint = SubtleGold)
                            }
                            IconButton(onClick = { deletingTeam = team }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Team", tint = WicketRed)
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    if (showTeamDialog) {
        TeamEditorDialog(
            initialTeam = editingTeam,
            onDismiss = { showTeamDialog = false },
            onConfirm = { name, shortCode, logoPath ->
                val target = editingTeam
                if (target == null) {
                    onAddOpponent(name, shortCode, logoPath)
                } else {
                    onUpdateOpponent(target.copy(name = name, shortCode = shortCode, logoPath = logoPath))
                }
                showTeamDialog = false
            }
        )
    }

    deletingTeam?.let { team ->
        AlertDialog(
            onDismissRequest = { deletingTeam = null },
            containerColor = SurfaceCharcoal,
            title = { Text("Delete ${team.name}?", color = PureWhite) },
            text = {
                Text(
                    "This removes the opponent team and its saved roster. Super Shaheen players are never affected.",
                    color = MutedText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteOpponent(team.id)
                        deletingTeam = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WicketRed, contentColor = PureWhite)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingTeam = null }) {
                    Text("Cancel", color = MutedText)
                }
            }
        )
    }
}

@Composable
fun TeamEditorDialog(
    initialTeam: TeamEntity?,
    onDismiss: () -> Unit,
    onConfirm: (name: String, shortCode: String, logoPath: String?) -> Unit
) {
    val context = LocalContext.current
    val mediaManager = remember { (context.applicationContext as ScorerApplication).mediaManager }
    val scope = rememberCoroutineScope()

    var teamName by remember { mutableStateOf(initialTeam?.name ?: "") }
    var shortCode by remember { mutableStateOf(initialTeam?.shortCode ?: "") }
    var logoPath by remember { mutableStateOf(initialTeam?.logoPath) }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri: Uri? ->
            if (uri != null) {
                scope.launch {
                    val saved = mediaManager.savePickedImage(uri, "team_logo")
                    if (saved != null) logoPath = saved
                }
            }
        }
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCharcoal,
        title = {
            Text(
                text = if (initialTeam == null) "Add Opponent Team" else "Edit Opponent Team",
                color = PureWhite
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TeamLogoBadge(
                        isSuperShaheen = false,
                        logoPath = logoPath,
                        shortCode = shortCode.ifBlank { "OPP" },
                        size = 58.dp
                    )
                    TextButton(
                        onClick = {
                            logoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp), tint = SubtleGold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (logoPath == null) "Select Team Logo" else "Change Logo", color = SubtleGold)
                    }
                }
                OutlinedTextField(
                    value = teamName,
                    onValueChange = { teamName = it },
                    label = { Text("Team Name") },
                    singleLine = true,
                    colors = scorerTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("opponent_team_name_input")
                )
                OutlinedTextField(
                    value = shortCode,
                    onValueChange = { shortCode = it.uppercase().take(4) },
                    label = { Text("Short Code (e.g., RYK)") },
                    singleLine = true,
                    colors = scorerTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = teamName.trim()
                    if (cleanName.isNotEmpty()) {
                        val code = shortCode.trim().ifBlank {
                            cleanName.split(" ").filter { it.isNotBlank() }.take(3)
                                .joinToString("") { it.first().uppercase() }.ifBlank { "OPP" }
                        }
                        onConfirm(cleanName, code, logoPath)
                    }
                },
                enabled = teamName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CricketGreen, contentColor = PureWhite),
                modifier = Modifier.testTag("save_opponent_team_button")
            ) {
                Text("Save Team")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MutedText)
            }
        }
    )
}
