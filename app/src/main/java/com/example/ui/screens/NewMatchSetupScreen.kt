package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.MatchEntity
import com.example.data.local.entity.PlayerEntity
import com.example.data.local.entity.TeamEntity
import com.example.data.model.MatchType
import com.example.data.model.ScorerSettings
import com.example.ui.components.AddOrEditPlayerDialog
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
import com.example.ui.theme.SurfaceInput
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import java.util.Locale

private enum class SetupMode {
    CHOOSER,
    FIRST_INNINGS,
    SECOND_INNINGS
}

@Composable
fun NewMatchSetupScreen(
    viewModel: MainViewModel,
    teams: List<TeamEntity>,
    players: List<PlayerEntity>,
    matches: List<MatchEntity>,
    settings: ScorerSettings,
    onBack: () -> Unit,
    onMatchStarted: (Long) -> Unit
) {
    var mode by remember { mutableStateOf(SetupMode.CHOOSER) }

    Scaffold(
        containerColor = BgDark,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ScorerTopBar(
                title = when (mode) {
                    SetupMode.CHOOSER -> "New Match"
                    SetupMode.FIRST_INNINGS -> "First Innings Setup"
                    SetupMode.SECOND_INNINGS -> "Second Innings Setup"
                },
                subtitle = "SUPER SHAHEEN SCORER",
                onBack = {
                    if (mode == SetupMode.CHOOSER) onBack() else mode = SetupMode.CHOOSER
                }
            )
        }
    ) { innerPadding ->
        when (mode) {
            SetupMode.CHOOSER -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .navigationBarsPadding()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, SubtleGold.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TeamLogoBadge(
                                isSuperShaheen = true,
                                logoPath = null,
                                shortCode = "SS",
                                size = 60.dp
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "Choose Innings Mode",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite
                                )
                                Text(
                                    text = "Start a full match from Ball 1 or jump straight into a 2nd Innings chase.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedText
                                )
                            }
                        }
                    }

                    Card(
                        onClick = { mode = SetupMode.FIRST_INNINGS },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
                        border = BorderStroke(1.5.dp, CricketGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("choose_first_innings_card")
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = CricketGreen
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SportsCricket,
                                        contentDescription = null,
                                        tint = PureWhite,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = "FIRST INNINGS",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Full Match Setup",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SubtleGold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Select teams, tournament, overs, toss, Playing XI for both sides, opening batters, and opening bowler.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedText
                            )
                        }
                    }

                    Card(
                        onClick = { mode = SetupMode.SECOND_INNINGS },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
                        border = BorderStroke(1.5.dp, SubtleGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("choose_second_innings_card")
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SubtleGold
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = BgDark,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = "SECOND INNINGS",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Direct Chase Scoring",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SubtleGold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Start scoring the 2nd innings directly with target runs, current score, wickets, overs, and auto-calculated RRR.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedText
                            )
                        }
                    }
                }
            }

            SetupMode.FIRST_INNINGS -> {
                FirstInningsSetupForm(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .navigationBarsPadding(),
                    viewModel = viewModel,
                    teams = teams,
                    players = players,
                    settings = settings,
                    onMatchStarted = onMatchStarted
                )
            }

            SetupMode.SECOND_INNINGS -> {
                SecondInningsSetupForm(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .navigationBarsPadding(),
                    viewModel = viewModel,
                    teams = teams,
                    players = players,
                    matches = matches,
                    settings = settings,
                    onMatchStarted = onMatchStarted
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FirstInningsSetupForm(
    modifier: Modifier,
    viewModel: MainViewModel,
    teams: List<TeamEntity>,
    players: List<PlayerEntity>,
    settings: ScorerSettings,
    onMatchStarted: (Long) -> Unit
) {
    val scope = rememberCoroutineScope()
    val homeTeam = teams.firstOrNull { it.isHomeTeam }
    val opponentTeams = teams.filter { !it.isHomeTeam }

    var team1Id by remember { mutableLongStateOf(homeTeam?.id ?: teams.firstOrNull()?.id ?: 1L) }
    var team2Id by remember { mutableLongStateOf(opponentTeams.firstOrNull()?.id ?: -1L) }

    LaunchedEffect(teams) {
        if (team1Id <= 0 && homeTeam != null) team1Id = homeTeam.id
        if (team2Id <= 0 || teams.none { it.id == team2Id }) {
            team2Id = teams.firstOrNull { it.id != team1Id }?.id ?: -1L
        }
    }

    var tournamentName by remember { mutableStateOf("Super Shaheen Trophy") }
    var matchStage by remember { mutableStateOf("League Match") }
    var venue by remember { mutableStateOf(settings.defaultVenue) }
    var matchType by remember { mutableStateOf(MatchType.T20) }
    var oversText by remember { mutableStateOf(settings.defaultOvers.toString()) }

    var tossWinnerId by remember { mutableLongStateOf(team1Id) }
    var tossDecision by remember { mutableStateOf("BAT") }

    LaunchedEffect(team1Id, team2Id) {
        if (tossWinnerId != team1Id && tossWinnerId != team2Id) {
            tossWinnerId = team1Id
        }
    }

    val battingTeamId = if (tossDecision == "BAT") tossWinnerId else if (tossWinnerId == team1Id) team2Id else team1Id
    val bowlingTeamId = if (battingTeamId == team1Id) team2Id else team1Id

    val team1Players = remember(players, team1Id) { players.filter { it.teamId == team1Id } }
    val team2Players = remember(players, team2Id) { players.filter { it.teamId == team2Id } }

    var team1Xi by remember(team1Id) { mutableStateOf(team1Players.take(11).map { it.id }) }
    var team2Xi by remember(team2Id) { mutableStateOf(team2Players.take(11).map { it.id }) }

    LaunchedEffect(team1Players) {
        if (team1Xi.isEmpty() && team1Players.isNotEmpty()) {
            team1Xi = team1Players.take(11).map { it.id }
        }
    }
    LaunchedEffect(team2Players) {
        if (team2Xi.isEmpty() && team2Players.isNotEmpty()) {
            team2Xi = team2Players.take(11).map { it.id }
        }
    }

    val battingXiPlayers = remember(battingTeamId, team1Xi, team2Xi, players) {
        val ids = if (battingTeamId == team1Id) team1Xi else team2Xi
        ids.mapNotNull { id -> players.firstOrNull { it.id == id } }
    }
    val bowlingXiPlayers = remember(bowlingTeamId, team1Xi, team2Xi, players) {
        val ids = if (bowlingTeamId == team1Id) team1Xi else team2Xi
        ids.mapNotNull { id -> players.firstOrNull { it.id == id } }
    }

    var strikerId by remember { mutableLongStateOf(-1L) }
    var nonStrikerId by remember { mutableLongStateOf(-1L) }
    var bowlerId by remember { mutableLongStateOf(-1L) }

    LaunchedEffect(battingXiPlayers) {
        if (battingXiPlayers.none { it.id == strikerId }) {
            strikerId = battingXiPlayers.getOrNull(0)?.id ?: -1L
        }
        if (battingXiPlayers.none { it.id == nonStrikerId } || nonStrikerId == strikerId) {
            nonStrikerId = battingXiPlayers.firstOrNull { it.id != strikerId }?.id ?: -1L
        }
    }
    LaunchedEffect(bowlingXiPlayers) {
        if (bowlingXiPlayers.none { it.id == bowlerId }) {
            bowlerId = bowlingXiPlayers.lastOrNull()?.id ?: bowlingXiPlayers.firstOrNull()?.id ?: -1L
        }
    }

    var showNewTeamDialog by remember { mutableStateOf(false) }
    var addPlayerForTeamId by remember { mutableStateOf<Long?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val team1 = teams.firstOrNull { it.id == team1Id }
    val team2 = teams.firstOrNull { it.id == team2Id }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Teams selection card
        item {
            SectionCard(title = "1. Teams") {
                TeamDropdown(
                    label = "Team 1",
                    teams = teams,
                    selectedId = team1Id,
                    onSelect = { id -> if (id != team2Id) team1Id = id }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        TeamDropdown(
                            label = "Team 2 (Opponent)",
                            teams = teams.filter { it.id != team1Id },
                            selectedId = team2Id,
                            onSelect = { team2Id = it }
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { showNewTeamDialog = true },
                        border = BorderStroke(1.dp, CricketGreen),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(54.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = SubtleGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New", color = PureWhite)
                    }
                }
                if (team1 != null && team2 != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TeamLogoBadge(team1.isHomeTeam, team1.logoPath, team1.shortCode, 46.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("VS", style = MaterialTheme.typography.headlineLarge, color = SubtleGold)
                        Spacer(modifier = Modifier.width(12.dp))
                        TeamLogoBadge(team2.isHomeTeam, team2.logoPath, team2.shortCode, 46.dp)
                    }
                }
            }
        }

        // Match Details
        item {
            SectionCard(title = "2. Match Details") {
                OutlinedTextField(
                    value = tournamentName,
                    onValueChange = { tournamentName = it },
                    label = { Text("Tournament / Series Name") },
                    singleLine = true,
                    colors = scorerTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = matchStage,
                        onValueChange = { matchStage = it },
                        label = { Text("Match Stage") },
                        singleLine = true,
                        colors = scorerTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = oversText,
                        onValueChange = { input -> oversText = input.filter { it.isDigit() }.take(2) },
                        label = { Text("Overs") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = scorerTextFieldColors(),
                        modifier = Modifier.width(100.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = venue,
                    onValueChange = { venue = it },
                    label = { Text("Match Venue") },
                    singleLine = true,
                    colors = scorerTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text("Match Type", style = MaterialTheme.typography.labelLarge, color = MutedText)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MatchType.entries.forEach { type ->
                        FilterChip(
                            selected = matchType == type,
                            onClick = {
                                matchType = type
                                if (type != MatchType.CUSTOM) {
                                    oversText = type.defaultOvers.toString()
                                }
                            },
                            label = { Text(type.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CricketGreen,
                                selectedLabelColor = PureWhite,
                                containerColor = SurfaceInput,
                                labelColor = MutedText
                            )
                        )
                    }
                }
            }
        }

        // Toss & Batting/Bowling assignment
        if (team1 != null && team2 != null) {
            item {
                SectionCard(title = "3. Toss & Decision") {
                    Text("Toss Winner", style = MaterialTheme.typography.labelLarge, color = MutedText)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(team1, team2).forEach { t ->
                            FilterChip(
                                selected = tossWinnerId == t.id,
                                onClick = { tossWinnerId = t.id },
                                label = { Text(t.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CricketGreen,
                                    selectedLabelColor = PureWhite,
                                    containerColor = SurfaceInput,
                                    labelColor = MutedText
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Toss Decision", style = MaterialTheme.typography.labelLarge, color = MutedText)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("BAT" to "Bat First", "BOWL" to "Bowl First").forEach { (code, label) ->
                            FilterChip(
                                selected = tossDecision == code,
                                onClick = { tossDecision = code },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SubtleGold,
                                    selectedLabelColor = BgDark,
                                    containerColor = SurfaceInput,
                                    labelColor = MutedText
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val batName = teams.firstOrNull { it.id == battingTeamId }?.name ?: ""
                    val bowlName = teams.firstOrNull { it.id == bowlingTeamId }?.name ?: ""
                    Text(
                        text = "Batting: $batName  •  Bowling: $bowlName",
                        style = MaterialTheme.typography.labelLarge,
                        color = SubtleGold
                    )
                }
            }

            // Playing XI Selection for both teams
            item {
                SectionCard(title = "4. Playing XI (Both Teams)") {
                    PlayingXiSelectorBlock(
                        team = team1,
                        players = team1Players,
                        selectedIds = team1Xi,
                        onToggle = { pid ->
                            team1Xi = if (pid in team1Xi) team1Xi - pid else if (team1Xi.size < 11) team1Xi + pid else team1Xi
                        },
                        onAddNewPlayer = { addPlayerForTeamId = team1.id }
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    PlayingXiSelectorBlock(
                        team = team2,
                        players = team2Players,
                        selectedIds = team2Xi,
                        onToggle = { pid ->
                            team2Xi = if (pid in team2Xi) team2Xi - pid else if (team2Xi.size < 11) team2Xi + pid else team2Xi
                        },
                        onAddNewPlayer = { addPlayerForTeamId = team2.id }
                    )
                }
            }

            // Openers & Opening Bowler
            item {
                SectionCard(title = "5. Opening Batsmen & Bowler") {
                    PlayerDropdown(
                        label = "Opening Striker",
                        players = battingXiPlayers,
                        selectedId = strikerId,
                        onSelect = { id ->
                            strikerId = id
                            if (nonStrikerId == id) {
                                nonStrikerId = battingXiPlayers.firstOrNull { it.id != id }?.id ?: -1L
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    PlayerDropdown(
                        label = "Non-Striker",
                        players = battingXiPlayers.filter { it.id != strikerId },
                        selectedId = nonStrikerId,
                        onSelect = { nonStrikerId = it }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    PlayerDropdown(
                        label = "Opening Bowler",
                        players = bowlingXiPlayers,
                        selectedId = bowlerId,
                        onSelect = { bowlerId = it }
                    )
                }
            }
        }

        if (errorMsg != null) {
            item {
                Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
        }

        item {
            Button(
                onClick = {
                    val overs = oversText.toIntOrNull()?.coerceIn(1, 90) ?: settings.defaultOvers
                    val batXi = if (battingTeamId == team1Id) team1Xi else team2Xi
                    val bowlXi = if (bowlingTeamId == team1Id) team1Xi else team2Xi
                    when {
                        team2Id <= 0 || team1Id == team2Id -> errorMsg = "Please select or create an opponent team."
                        batXi.size < 2 -> errorMsg = "Batting team needs at least 2 players in Playing XI."
                        bowlXi.isEmpty() -> errorMsg = "Bowling team needs at least 1 player in Playing XI."
                        strikerId <= 0 || nonStrikerId <= 0 || bowlerId <= 0 ->
                            errorMsg = "Select opening striker, non-striker, and opening bowler."
                        else -> {
                            errorMsg = null
                            scope.launch {
                                val matchId = viewModel.repository.createFirstInningsMatch(
                                    team1Id = team1Id,
                                    team2Id = team2Id,
                                    tournamentName = tournamentName,
                                    matchStage = matchStage,
                                    venue = venue,
                                    matchType = matchType.label,
                                    totalOvers = overs,
                                    tossWinnerTeamId = tossWinnerId,
                                    tossDecision = tossDecision,
                                    battingTeamId = battingTeamId,
                                    bowlingTeamId = bowlingTeamId,
                                    battingXiIds = batXi,
                                    bowlingXiIds = bowlXi,
                                    strikerId = strikerId,
                                    nonStrikerId = nonStrikerId,
                                    bowlerId = bowlerId
                                )
                                onMatchStarted(matchId)
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CricketGreen, contentColor = PureWhite),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("start_first_innings_button")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("START LIVE MATCH", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showNewTeamDialog) {
        TeamEditorDialog(
            initialTeam = null,
            onDismiss = { showNewTeamDialog = false },
            onConfirm = { name, shortCode, logoPath ->
                viewModel.addOpponentTeam(name, shortCode, logoPath) { newId ->
                    team2Id = newId
                }
                showNewTeamDialog = false
            }
        )
    }

    addPlayerForTeamId?.let { targetTeamId ->
        val tName = teams.firstOrNull { it.id == targetTeamId }?.name ?: "Team"
        AddOrEditPlayerDialog(
            title = "Add Player to $tName",
            confirmLabel = "Add to XI",
            onDismiss = { addPlayerForTeamId = null },
            onConfirm = { name, jersey, role, photoPath ->
                viewModel.addPlayer(targetTeamId, name, jersey, role, photoPath) { newId ->
                    if (targetTeamId == team1Id && team1Xi.size < 11) {
                        team1Xi = team1Xi + newId
                    } else if (targetTeamId == team2Id && team2Xi.size < 11) {
                        team2Xi = team2Xi + newId
                    }
                }
                addPlayerForTeamId = null
            }
        )
    }
}

@Composable
private fun SecondInningsSetupForm(
    modifier: Modifier,
    viewModel: MainViewModel,
    teams: List<TeamEntity>,
    players: List<PlayerEntity>,
    matches: List<MatchEntity>,
    settings: ScorerSettings,
    onMatchStarted: (Long) -> Unit
) {
    val scope = rememberCoroutineScope()
    val homeTeam = teams.firstOrNull { it.isHomeTeam }
    val opponentTeams = teams.filter { !it.isHomeTeam }

    var battingTeamId by remember { mutableLongStateOf(homeTeam?.id ?: 1L) }
    var bowlingTeamId by remember { mutableLongStateOf(opponentTeams.firstOrNull()?.id ?: -1L) }

    LaunchedEffect(teams) {
        if (bowlingTeamId <= 0 || teams.none { it.id == bowlingTeamId }) {
            bowlingTeamId = teams.firstOrNull { it.id != battingTeamId }?.id ?: -1L
        }
    }

    var targetText by remember { mutableStateOf("150") }
    var currentScoreText by remember { mutableStateOf("0") }
    var wicketsText by remember { mutableStateOf("0") }
    var completedOversText by remember { mutableStateOf("0") }
    var completedBallsText by remember { mutableStateOf("0") }
    var totalOversText by remember { mutableStateOf(settings.defaultOvers.toString()) }

    val battingPlayers = remember(players, battingTeamId) { players.filter { it.teamId == battingTeamId } }
    val bowlingPlayers = remember(players, bowlingTeamId) { players.filter { it.teamId == bowlingTeamId } }

    var strikerId by remember { mutableLongStateOf(-1L) }
    var nonStrikerId by remember { mutableLongStateOf(-1L) }
    var bowlerId by remember { mutableLongStateOf(-1L) }

    LaunchedEffect(battingPlayers) {
        if (battingPlayers.none { it.id == strikerId }) strikerId = battingPlayers.getOrNull(0)?.id ?: -1L
        if (battingPlayers.none { it.id == nonStrikerId } || nonStrikerId == strikerId) {
            nonStrikerId = battingPlayers.firstOrNull { it.id != strikerId }?.id ?: -1L
        }
    }
    LaunchedEffect(bowlingPlayers) {
        if (bowlingPlayers.none { it.id == bowlerId }) bowlerId = bowlingPlayers.firstOrNull()?.id ?: -1L
    }

    var showNewTeamDialog by remember { mutableStateOf(false) }
    var addPlayerForTeamId by remember { mutableStateOf<Long?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    // Live auto-calculations
    val target = targetText.toIntOrNull() ?: 1
    val score = currentScoreText.toIntOrNull() ?: 0
    val wickets = (wicketsText.toIntOrNull() ?: 0).coerceIn(0, 9)
    val cOvers = (completedOversText.toIntOrNull() ?: 0).coerceAtLeast(0)
    val cBalls = (completedBallsText.toIntOrNull() ?: 0).coerceIn(0, 5)
    val totalOvers = (totalOversText.toIntOrNull() ?: settings.defaultOvers).coerceIn(1, 90)
    val legalBalls = cOvers * 6 + cBalls
    val totalMatchBalls = totalOvers * 6
    val runsRequired = (target - score).coerceAtLeast(0)
    val ballsRemaining = (totalMatchBalls - legalBalls).coerceAtLeast(0)
    val crr = if (legalBalls > 0) (score * 6.0) / legalBalls else 0.0
    val rrr = if (ballsRemaining > 0 && runsRequired > 0) (runsRequired * 6.0) / ballsRemaining else 0.0

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Optional auto-target import from an existing match
        val firstInningsMatches = matches.filter { !it.isSecondInningsDirectSetup }.take(5)
        if (firstInningsMatches.isNotEmpty()) {
            item {
                SectionCard(title = "Auto-Fill Target from Saved Match (Optional)") {
                    val teamsMap = teams.associateBy { it.id }
                    Text(
                        text = "Tap a match or enter target manually below:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    firstInningsMatches.forEach { m ->
                        val t1 = teamsMap[m.team1Id]?.shortCode ?: "T1"
                        val t2 = teamsMap[m.team2Id]?.shortCode ?: "T2"
                        TextButton(
                            onClick = {
                                scope.launch {
                                    val inningsList = viewModel.repository.database.matchDao().getInningsForMatch(m.id)
                                    val inn1 = inningsList.firstOrNull { it.inningsNumber == 1 }
                                    if (inn1 != null) {
                                        battingTeamId = inn1.bowlingTeamId
                                        bowlingTeamId = inn1.battingTeamId
                                        targetText = (inn1.totalRuns + 1).toString()
                                        totalOversText = m.totalOvers.toString()
                                    }
                                }
                            }
                        ) {
                            Text("Use $t1 vs $t2 (${m.totalOvers} ov)", color = SubtleGold)
                        }
                    }
                }
            }
        }

        item {
            SectionCard(title = "1. Teams") {
                TeamDropdown(
                    label = "Batting Team (Chasing)",
                    teams = teams,
                    selectedId = battingTeamId,
                    onSelect = { id -> if (id != bowlingTeamId) battingTeamId = id }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        TeamDropdown(
                            label = "Bowling Team (Defending)",
                            teams = teams.filter { it.id != battingTeamId },
                            selectedId = bowlingTeamId,
                            onSelect = { bowlingTeamId = it }
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { showNewTeamDialog = true },
                        border = BorderStroke(1.dp, CricketGreen),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(54.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = SubtleGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New", color = PureWhite)
                    }
                }
            }
        }

        item {
            SectionCard(title = "2. Chase State & Target") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = targetText,
                        onValueChange = { targetText = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text("Target Runs") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = scorerTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = totalOversText,
                        onValueChange = { totalOversText = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Total Overs") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = scorerTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = currentScoreText,
                        onValueChange = { currentScoreText = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text("Current Score") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = scorerTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = wicketsText,
                        onValueChange = { wicketsText = it.filter { c -> c.isDigit() }.take(1) },
                        label = { Text("Wickets Fallen") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = scorerTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = completedOversText,
                        onValueChange = { completedOversText = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Completed Overs") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = scorerTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = completedBallsText,
                        onValueChange = { input ->
                            val d = input.filter { c -> c.isDigit() }.take(1)
                            completedBallsText = if ((d.toIntOrNull() ?: 0) <= 5) d else "5"
                        },
                        label = { Text("Completed Balls (0-5)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = scorerTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceInput,
                    border = BorderStroke(1.dp, CricketGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CalcStat("NEED", "$runsRequired")
                        CalcStat("BALLS LEFT", "$ballsRemaining")
                        CalcStat("CRR", String.format(Locale.US, "%.2f", crr))
                        CalcStat("RRR", String.format(Locale.US, "%.2f", rrr))
                    }
                }
            }
        }

        item {
            SectionCard(title = "3. Current Batters & Bowler") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Batting Team Players", style = MaterialTheme.typography.labelLarge, color = SubtleGold)
                    TextButton(onClick = { addPlayerForTeamId = battingTeamId }) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp), tint = SubtleGold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Batter", color = PureWhite)
                    }
                }
                PlayerDropdown(
                    label = "Striker",
                    players = battingPlayers,
                    selectedId = strikerId,
                    onSelect = { id ->
                        strikerId = id
                        if (nonStrikerId == id) nonStrikerId = battingPlayers.firstOrNull { it.id != id }?.id ?: -1L
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                PlayerDropdown(
                    label = "Non-Striker",
                    players = battingPlayers.filter { it.id != strikerId },
                    selectedId = nonStrikerId,
                    onSelect = { nonStrikerId = it }
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Bowling Team Player", style = MaterialTheme.typography.labelLarge, color = SubtleGold)
                    if (bowlingTeamId > 0) {
                        TextButton(onClick = { addPlayerForTeamId = bowlingTeamId }) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp), tint = SubtleGold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Bowler", color = PureWhite)
                        }
                    }
                }
                PlayerDropdown(
                    label = "Current Bowler",
                    players = bowlingPlayers,
                    selectedId = bowlerId,
                    onSelect = { bowlerId = it }
                )
            }
        }

        if (errorMsg != null) {
            item {
                Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
        }

        item {
            Button(
                onClick = {
                    when {
                        bowlingTeamId <= 0 || battingTeamId == bowlingTeamId ->
                            errorMsg = "Select both Batting and Bowling teams."
                        battingPlayers.size < 2 || bowlingPlayers.isEmpty() ->
                            errorMsg = "Both teams need players (use Add Batter / Add Bowler above)."
                        strikerId <= 0 || nonStrikerId <= 0 || bowlerId <= 0 ->
                            errorMsg = "Select Striker, Non-Striker, and Current Bowler."
                        else -> {
                            errorMsg = null
                            scope.launch {
                                val matchId = viewModel.repository.createSecondInningsDirectMatch(
                                    battingTeamId = battingTeamId,
                                    bowlingTeamId = bowlingTeamId,
                                    tournamentName = "Super Shaheen Chase",
                                    matchStage = "2nd Innings",
                                    venue = settings.defaultVenue,
                                    matchType = "${totalOvers} Overs",
                                    totalOvers = totalOvers,
                                    targetRuns = target,
                                    startingScore = score,
                                    startingWickets = wickets,
                                    completedOvers = cOvers,
                                    completedBalls = cBalls,
                                    battingXiIds = battingPlayers.take(11).map { it.id },
                                    bowlingXiIds = bowlingPlayers.take(11).map { it.id },
                                    strikerId = strikerId,
                                    nonStrikerId = nonStrikerId,
                                    bowlerId = bowlerId
                                )
                                onMatchStarted(matchId)
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CricketGreen, contentColor = PureWhite),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("start_second_innings_button")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("START 2ND INNINGS SCORING", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showNewTeamDialog) {
        TeamEditorDialog(
            initialTeam = null,
            onDismiss = { showNewTeamDialog = false },
            onConfirm = { name, shortCode, logoPath ->
                viewModel.addOpponentTeam(name, shortCode, logoPath) { newId ->
                    bowlingTeamId = newId
                }
                showNewTeamDialog = false
            }
        )
    }

    addPlayerForTeamId?.let { targetTeamId ->
        val tName = teams.firstOrNull { it.id == targetTeamId }?.name ?: "Team"
        AddOrEditPlayerDialog(
            title = "Add Player to $tName",
            confirmLabel = "Add Player",
            onDismiss = { addPlayerForTeamId = null },
            onConfirm = { name, jersey, role, photoPath ->
                viewModel.addPlayer(targetTeamId, name, jersey, role, photoPath) { newId ->
                    if (targetTeamId == battingTeamId) {
                        if (strikerId <= 0) strikerId = newId else if (nonStrikerId <= 0) nonStrikerId = newId
                    } else if (targetTeamId == bowlingTeamId && bowlerId <= 0) {
                        bowlerId = newId
                    }
                }
                addPlayerForTeamId = null
            }
        )
    }
}

@Composable
private fun CalcStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MutedText)
        Text(value, style = MaterialTheme.typography.titleMedium, color = SubtleGold, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
        border = BorderStroke(1.dp, SurfaceBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = SubtleGold,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TeamDropdown(
    label: String,
    teams: List<TeamEntity>,
    selectedId: Long,
    onSelect: (Long) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedTeam = teams.firstOrNull { it.id == selectedId }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedTeam?.name ?: "Select Team",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = scorerTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = SurfaceElevated
        ) {
            teams.forEach { team ->
                DropdownMenuItem(
                    text = { Text(team.name, color = PureWhite) },
                    onClick = {
                        onSelect(team.id)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerDropdown(
    label: String,
    players: List<PlayerEntity>,
    selectedId: Long,
    onSelect: (Long) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = players.firstOrNull { it.id == selectedId }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selected?.let { "#${it.jerseyNumber} ${it.fullName}" } ?: "Select Player",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = scorerTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = SurfaceElevated
        ) {
            players.forEach { p ->
                DropdownMenuItem(
                    text = { Text("#${p.jerseyNumber} ${p.fullName}", color = PureWhite) },
                    onClick = {
                        onSelect(p.id)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlayingXiSelectorBlock(
    team: TeamEntity,
    players: List<PlayerEntity>,
    selectedIds: List<Long>,
    onToggle: (Long) -> Unit,
    onAddNewPlayer: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TeamLogoBadge(team.isHomeTeam, team.logoPath, team.shortCode, 28.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${team.name} (${selectedIds.size}/11)",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite
                )
            }
            TextButton(onClick = onAddNewPlayer) {
                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp), tint = SubtleGold)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Player", color = SubtleGold)
            }
        }
        if (players.isEmpty()) {
            Text(
                text = "No players in ${team.name}. Tap 'Add Player' to add players now.",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedText
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                players.forEach { p ->
                    val isSelected = p.id in selectedIds
                    FilterChip(
                        selected = isSelected,
                        onClick = { onToggle(p.id) },
                        leadingIcon = if (isSelected) {
                            { Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        label = { Text("#${p.jerseyNumber} ${p.fullName}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CricketGreen,
                            selectedLabelColor = PureWhite,
                            selectedLeadingIconColor = PureWhite,
                            containerColor = SurfaceInput,
                            labelColor = MutedText
                        )
                    )
                }
            }
        }
    }
}
