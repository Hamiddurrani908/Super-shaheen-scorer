package com.example.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.PlayerEntity
import com.example.data.model.DismissalType
import com.example.data.model.ExtraType
import com.example.data.model.InningsScorecard
import com.example.data.model.ScorerSettings
import com.example.data.repository.CricketRepository
import com.example.data.repository.ScorecardCalculator
import com.example.ui.components.AddOrEditPlayerDialog
import com.example.ui.components.ScorerTopBar
import com.example.ui.components.TeamLogoBadge
import com.example.ui.components.scorerTextFieldColors
import com.example.ui.theme.BgDark
import com.example.ui.theme.BoundaryBlue
import com.example.ui.theme.CricketGreen
import com.example.ui.theme.CricketGreenDark
import com.example.ui.theme.ExtraAmber
import com.example.ui.theme.MutedText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SixPurple
import com.example.ui.theme.SubtleGold
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCharcoal
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceInput
import com.example.ui.theme.WicketRed
import com.example.ui.theme.WicketRedBg
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun LiveScoringScreen(
    matchId: Long,
    viewModel: MainViewModel,
    settings: ScorerSettings,
    onBack: () -> Unit,
    onOpenScorecard: (Long) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val bundle by viewModel.observeMatchBundle(matchId).collectAsStateWithLifecycle(initialValue = null)

    if (settings.keepScreenOn) {
        DisposableEffect(Unit) {
            val window = (context as? Activity)?.window
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            onDispose {
                window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }

    val currentBundle = bundle
    if (currentBundle == null) {
        Scaffold(
            containerColor = BgDark,
            topBar = { ScorerTopBar(title = "Live Scorer", onBack = onBack) }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Loading match...", color = MutedText)
            }
        }
        return
    }

    val match = currentBundle.match
    val teamsMap = listOfNotNull(currentBundle.team1, currentBundle.team2).associateBy { it.id }
    val activeInnings = currentBundle.innings.firstOrNull { it.inningsNumber == match.currentInnings }
        ?: currentBundle.innings.lastOrNull()

    if (activeInnings == null) {
        Scaffold(
            containerColor = BgDark,
            topBar = { ScorerTopBar(title = "Live Scorer", onBack = onBack) }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("No innings found for this match.", color = MutedText)
            }
        }
        return
    }

    val battingTeam = teamsMap[activeInnings.battingTeamId]
    val bowlingTeam = teamsMap[activeInnings.bowlingTeamId]
    val inningsEvents = remember(currentBundle.ballEvents, activeInnings.id) {
        currentBundle.ballEvents.filter { it.inningsId == activeInnings.id }
    }
    val battingXi = remember(currentBundle.playingXi, activeInnings.battingTeamId) {
        currentBundle.playingXi.filter { it.teamId == activeInnings.battingTeamId }
    }
    val bowlingXi = remember(currentBundle.playingXi, activeInnings.bowlingTeamId) {
        currentBundle.playingXi.filter { it.teamId == activeInnings.bowlingTeamId }
    }

    val scorecard: InningsScorecard = remember(currentBundle, activeInnings, inningsEvents) {
        ScorecardCalculator.buildInningsScorecard(
            match = match,
            innings = activeInnings,
            battingTeam = battingTeam,
            bowlingTeam = bowlingTeam,
            allPlayersMap = currentBundle.playersMap,
            playingXiForBattingTeam = battingXi,
            events = inningsEvents
        )
    }

    // Modal control states
    var showNextBatterDialog by remember { mutableStateOf(false) }
    var showSelectBowlerDialog by remember { mutableStateOf(false) }
    var showWicketDialog by remember { mutableStateOf(false) }
    var activeExtraDialog by remember { mutableStateOf<ExtraType?>(null) }
    var showStartSecondInningsDialog by remember { mutableStateOf(false) }
    var showConfirmUndoDialog by remember { mutableStateOf(false) }
    var showEndInningsConfirm by remember { mutableStateOf(false) }
    var addPlayerTeamId by remember { mutableStateOf<Long?>(null) }
    var addPlayerPurpose by remember { mutableStateOf("") } // "BATTER" or "BOWLER"

    // Automatically open Next Batsman modal if a batter slot is empty and innings isn't complete
    LaunchedEffect(activeInnings.strikerPlayerId, activeInnings.nonStrikerPlayerId, activeInnings.isCompleted) {
        if (!activeInnings.isCompleted && (activeInnings.strikerPlayerId == null || activeInnings.nonStrikerPlayerId == null)) {
            showNextBatterDialog = true
        }
    }

    fun handleBallResult(result: CricketRepository.BallResult) {
        if (result.wicketFallenNeedsBatter) {
            showNextBatterDialog = true
        } else if (result.overCompleted) {
            showSelectBowlerDialog = true
        }
    }

    fun performBall(
        runsBat: Int,
        extraType: ExtraType,
        extraRuns: Int,
        isWicket: Boolean = false,
        dismissalType: DismissalType? = null,
        dismissedPlayerId: Long? = null,
        fielderId: Long? = null
    ) {
        scope.launch {
            val res = viewModel.repository.recordBall(
                matchId = match.id,
                inningsId = activeInnings.id,
                runsBat = runsBat,
                extraType = extraType,
                extraRuns = extraRuns,
                isWicket = isWicket,
                dismissalType = dismissalType,
                dismissedPlayerId = dismissedPlayerId,
                fielderId = fielderId
            )
            handleBallResult(res)
        }
    }

    fun performUndo() {
        scope.launch {
            viewModel.repository.undoLastBall(match.id, activeInnings.id)
        }
    }

    Scaffold(
        containerColor = BgDark,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ScorerTopBar(
                title = "${battingTeam?.shortCode ?: "BAT"} vs ${bowlingTeam?.shortCode ?: "BWL"}",
                subtitle = "${match.tournamentName} • Inn ${activeInnings.inningsNumber}",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = { onOpenScorecard(match.id) },
                        modifier = Modifier.testTag("live_open_scorecard_button")
                    ) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = "Full Scorecard", tint = SubtleGold)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Main Scoreboard Banner
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceCharcoal,
                        border = BorderStroke(1.dp, SubtleGold.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    TeamLogoBadge(
                                        isSuperShaheen = battingTeam?.isHomeTeam == true,
                                        logoPath = battingTeam?.logoPath,
                                        shortCode = battingTeam?.shortCode ?: "BAT",
                                        size = 44.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = battingTeam?.name ?: "Batting Team",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PureWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "vs ${bowlingTeam?.name ?: "Bowling Team"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MutedText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                TeamLogoBadge(
                                    isSuperShaheen = bowlingTeam?.isHomeTeam == true,
                                    logoPath = bowlingTeam?.logoPath,
                                    shortCode = bowlingTeam?.shortCode ?: "BWL",
                                    size = 36.dp
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "${scorecard.totalRuns}/${scorecard.wickets}",
                                        style = MaterialTheme.typography.displayLarge,
                                        color = PureWhite,
                                        modifier = Modifier.testTag("live_score_text")
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "(${scorecard.oversFormatted}/${scorecard.maxOvers} ov)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SubtleGold,
                                        modifier = Modifier
                                            .padding(bottom = 6.dp)
                                            .testTag("live_overs_text")
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "CRR ${scorecard.crrFormatted}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PureWhite
                                    )
                                    Text(
                                        text = "Extras ${scorecard.totalExtras}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedText
                                    )
                                }
                            }

                            if (scorecard.targetRuns != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = CricketGreenDark.copy(alpha = 0.5f),
                                    border = BorderStroke(1.dp, CricketGreen),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 7.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Target: ${scorecard.targetRuns}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = PureWhite
                                        )
                                        Text(
                                            text = "Need ${scorecard.runsRequired ?: 0} in ${scorecard.ballsRemaining}b",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SubtleGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "RRR ${scorecard.rrrFormatted ?: "-"}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = PureWhite
                                        )
                                    }
                                }
                            }

                            // Recent Balls
                            if (scorecard.recentBalls.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(scorecard.recentBalls) { chip ->
                                        val bg = when {
                                            chip.startsWith("W") && !chip.startsWith("Wd") -> WicketRed
                                            chip == "4" -> BoundaryBlue
                                            chip == "6" -> SixPurple
                                            chip.startsWith("Wd") || chip.startsWith("NB") || chip.startsWith("B") || chip.startsWith("LB") -> ExtraAmber
                                            else -> SurfaceInput
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = bg,
                                            border = BorderStroke(1.dp, SurfaceBorder)
                                        ) {
                                            Text(
                                                text = chip,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (bg == ExtraAmber) BgDark else PureWhite,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Match Completed or Innings Completed Banner
                if (match.status == "COMPLETED") {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CricketGreen,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = SubtleGold, modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("MATCH COMPLETED", style = MaterialTheme.typography.labelLarge, color = SubtleGold)
                                Text(
                                    text = match.resultSummary,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = { onOpenScorecard(match.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = SurfaceCharcoal, contentColor = PureWhite)
                                    ) {
                                        Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Scorecard")
                                    }
                                    Button(
                                        onClick = {
                                            viewModel.shareMatchPdf(currentBundle) { intent ->
                                                context.startActivity(android.content.Intent.createChooser(intent, "Share Scorecard PDF"))
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SubtleGold, contentColor = BgDark)
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Share PDF")
                                    }
                                }
                            }
                        }
                    }
                } else if (activeInnings.isCompleted && activeInnings.inningsNumber == 1) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceElevated,
                            border = BorderStroke(1.5.dp, SubtleGold),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("1ST INNINGS COMPLETE", style = MaterialTheme.typography.labelLarge, color = SubtleGold)
                                Text(
                                    text = "${scorecard.battingTeamName}: ${scorecard.totalRuns}/${scorecard.wickets} (${scorecard.oversFormatted} ov)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                                Text(
                                    text = "Target for ${bowlingTeam?.name ?: "Opponent"}: ${scorecard.totalRuns + 1} runs",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedText
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { showStartSecondInningsDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = CricketGreen, contentColor = PureWhite),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("start_2nd_innings_after_1st_button")
                                ) {
                                    Text("START 2ND INNINGS", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Active Batting Table
                item {
                    val activeBatters = scorecard.battingRows.filter { it.isStriker || it.isNonStriker }
                    val displayBatters = if (activeBatters.isNotEmpty()) activeBatters else scorecard.battingRows.takeLast(2)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceCharcoal,
                        border = BorderStroke(1.dp, SurfaceBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("BATTERS", style = MaterialTheme.typography.labelLarge, color = SubtleGold)
                                if (!activeInnings.isCompleted) {
                                    TextButton(
                                        onClick = { scope.launch { viewModel.repository.swapStrike(activeInnings.id) } },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.testTag("swap_strike_button")
                                    ) {
                                        Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp), tint = SubtleGold)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Swap Strike", color = PureWhite, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                            BattingTableHeader()
                            HorizontalDivider(color = SurfaceBorder)
                            displayBatters.forEach { row ->
                                BattingTableRow(row = row)
                            }
                        }
                    }
                }

                // Current Bowler Table
                item {
                    val currentBowler = scorecard.bowlingRows.firstOrNull { it.isCurrentBowler }
                        ?: scorecard.bowlingRows.lastOrNull()
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceCharcoal,
                        border = BorderStroke(1.dp, SurfaceBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("BOWLER", style = MaterialTheme.typography.labelLarge, color = SubtleGold)
                                if (!activeInnings.isCompleted) {
                                    TextButton(
                                        onClick = { showSelectBowlerDialog = true },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.testTag("change_bowler_button")
                                    ) {
                                        Text("Change Bowler", color = SubtleGold, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                            BowlingTableHeader()
                            HorizontalDivider(color = SurfaceBorder)
                            if (currentBowler != null) {
                                BowlingTableRow(row = currentBowler)
                            }
                        }
                    }
                }

                // Quick Match Controls (End Innings / Add Batter)
                if (!activeInnings.isCompleted) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showEndInningsConfirm = true },
                                border = BorderStroke(1.dp, SurfaceBorder),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("End Innings", color = MutedText)
                            }
                            OutlinedButton(
                                onClick = {
                                    addPlayerTeamId = activeInnings.battingTeamId
                                    addPlayerPurpose = "BATTER"
                                },
                                border = BorderStroke(1.dp, CricketGreen),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp), tint = SubtleGold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Player", color = PureWhite)
                            }
                        }
                    }
                }
            }

            // Bottom Scoring Keypad (always visible while innings is active)
            if (!activeInnings.isCompleted && match.status != "COMPLETED") {
                Surface(
                    color = SurfaceCharcoal,
                    border = BorderStroke(1.dp, SurfaceBorder),
                    tonalElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Primary Run Buttons: 0, 1, 2, 3, 4, 6
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(0, 1, 2, 3, 4, 6).forEach { run ->
                                val btnColor = when (run) {
                                    4 -> BoundaryBlue
                                    6 -> SixPurple
                                    else -> CricketGreen
                                }
                                Button(
                                    onClick = { performBall(runsBat = run, extraType = ExtraType.NONE, extraRuns = 0) },
                                    colors = ButtonDefaults.buttonColors(containerColor = btnColor, contentColor = PureWhite),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .testTag("score_btn_$run")
                                ) {
                                    Text(
                                        text = "$run",
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Extras, Wicket, Undo Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ExtraControlButton("WD", ExtraAmber, BgDark, Modifier.weight(1f).testTag("btn_wide")) {
                                activeExtraDialog = ExtraType.WIDE
                            }
                            ExtraControlButton("NB", ExtraAmber, BgDark, Modifier.weight(1f).testTag("btn_noball")) {
                                activeExtraDialog = ExtraType.NO_BALL
                            }
                            ExtraControlButton("BYE", SurfaceElevated, PureWhite, Modifier.weight(1f).testTag("btn_bye")) {
                                activeExtraDialog = ExtraType.BYE
                            }
                            ExtraControlButton("LB", SurfaceElevated, PureWhite, Modifier.weight(1f).testTag("btn_legbye")) {
                                activeExtraDialog = ExtraType.LEG_BYE
                            }
                            ExtraControlButton("OUT", WicketRed, PureWhite, Modifier.weight(1.1f).testTag("btn_wicket")) {
                                showWicketDialog = true
                            }
                            Button(
                                onClick = {
                                    if (settings.confirmUndo) showConfirmUndoDialog = true else performUndo()
                                },
                                enabled = inningsEvents.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SurfaceInput,
                                    contentColor = SubtleGold,
                                    disabledContainerColor = SurfaceInput.copy(alpha = 0.4f),
                                    disabledContentColor = MutedText.copy(alpha = 0.4f)
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("btn_undo")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo Last Ball", modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // Extra Run Dialog (Wide / No Ball / Bye / Leg Bye)
    activeExtraDialog?.let { extra ->
        ExtraRunDialog(
            extraType = extra,
            baseWideRuns = settings.wideRuns,
            baseNoBallRuns = settings.noBallRuns,
            onDismiss = { activeExtraDialog = null },
            onConfirm = { batRuns, totalExtraRuns ->
                performBall(runsBat = batRuns, extraType = extra, extraRuns = totalExtraRuns)
                activeExtraDialog = null
            }
        )
    }

    // Wicket Dialog
    if (showWicketDialog) {
        val striker = currentBundle.playersMap[activeInnings.strikerPlayerId]
        val nonStriker = currentBundle.playersMap[activeInnings.nonStrikerPlayerId]
        val fieldingPlayers = bowlingXi.mapNotNull { currentBundle.playersMap[it.playerId] }
            .ifEmpty { currentBundle.playersMap.values.filter { it.teamId == activeInnings.bowlingTeamId && it.isActive } }

        WicketEntryDialog(
            striker = striker,
            nonStriker = nonStriker,
            fielders = fieldingPlayers,
            onDismiss = { showWicketDialog = false },
            onConfirm = { dismissalType, dismissedId, fielderId, runsCompleted ->
                showWicketDialog = false
                performBall(
                    runsBat = runsCompleted,
                    extraType = ExtraType.NONE,
                    extraRuns = 0,
                    isWicket = true,
                    dismissalType = dismissalType,
                    dismissedPlayerId = dismissedId,
                    fielderId = fielderId
                )
            }
        )
    }

    // Next Batsman Selection Dialog (with inline Add New Player)
    if (showNextBatterDialog) {
        val usedOutOrActiveIds = buildSet {
            scorecard.battingRows.filter { it.isOut }.forEach { add(it.playerId) }
            activeInnings.strikerPlayerId?.let { add(it) }
            activeInnings.nonStrikerPlayerId?.let { add(it) }
        }
        val xiPlayers = battingXi.mapNotNull { currentBundle.playersMap[it.playerId] }
        val teamPlayers = currentBundle.playersMap.values.filter { it.teamId == activeInnings.battingTeamId && it.isActive }
        val candidates = (xiPlayers + teamPlayers).distinctBy { it.id }.filter { it.id !in usedOutOrActiveIds }

        SelectPlayerModal(
            title = "Select Next Batsman",
            players = candidates,
            onSelect = { pid ->
                scope.launch {
                    viewModel.repository.selectNextBatsman(activeInnings.id, pid)
                    showNextBatterDialog = false
                    // If wicket happened on 6th ball of over, prompt bowler right after
                    if (activeInnings.legalBalls > 0 && activeInnings.legalBalls % 6 == 0 && !activeInnings.isCompleted) {
                        val lastEv = inningsEvents.lastOrNull()
                        if (lastEv?.isLegalDelivery == true) {
                            showSelectBowlerDialog = true
                        }
                    }
                }
            },
            onAddNewPlayer = {
                addPlayerTeamId = activeInnings.battingTeamId
                addPlayerPurpose = "BATTER"
            },
            onDismiss = { if (activeInnings.strikerPlayerId != null && activeInnings.nonStrikerPlayerId != null) showNextBatterDialog = false }
        )
    }

    // Select Next Bowler Modal (with inline Add New Player)
    if (showSelectBowlerDialog) {
        val xiBowlers = bowlingXi.mapNotNull { currentBundle.playersMap[it.playerId] }
        val teamBowlers = currentBundle.playersMap.values.filter { it.teamId == activeInnings.bowlingTeamId && it.isActive }
        val candidates = (xiBowlers + teamBowlers).distinctBy { it.id }

        SelectPlayerModal(
            title = "Select Next Bowler",
            players = candidates,
            bowlingStats = scorecard.bowlingRows.associateBy { it.playerId },
            currentBowlerId = activeInnings.currentBowlerId,
            onSelect = { pid ->
                scope.launch {
                    viewModel.repository.changeBowler(activeInnings.id, pid)
                    showSelectBowlerDialog = false
                }
            },
            onAddNewPlayer = {
                addPlayerTeamId = activeInnings.bowlingTeamId
                addPlayerPurpose = "BOWLER"
            },
            onDismiss = { showSelectBowlerDialog = false }
        )
    }

    // Start 2nd Innings Dialog after 1st Innings completion
    if (showStartSecondInningsDialog) {
        val secondBattingPlayers = currentBundle.playingXi
            .filter { it.teamId == activeInnings.bowlingTeamId }
            .mapNotNull { currentBundle.playersMap[it.playerId] }
            .ifEmpty { currentBundle.playersMap.values.filter { it.teamId == activeInnings.bowlingTeamId && it.isActive } }
        val secondBowlingPlayers = currentBundle.playingXi
            .filter { it.teamId == activeInnings.battingTeamId }
            .mapNotNull { currentBundle.playersMap[it.playerId] }
            .ifEmpty { currentBundle.playersMap.values.filter { it.teamId == activeInnings.battingTeamId && it.isActive } }

        StartSecondInningsDialog(
            suggestedTarget = activeInnings.totalRuns + 1,
            battingTeamName = bowlingTeam?.name ?: "Chasing Team",
            bowlingTeamName = battingTeam?.name ?: "Defending Team",
            battingPlayers = secondBattingPlayers,
            bowlingPlayers = secondBowlingPlayers,
            onDismiss = { showStartSecondInningsDialog = false },
            onStart = { sId, nsId, bId, customTarget ->
                scope.launch {
                    viewModel.repository.startSecondInningsAfterFirst(
                        matchId = match.id,
                        strikerId = sId,
                        nonStrikerId = nsId,
                        bowlerId = bId,
                        manualTargetOverride = customTarget
                    )
                    showStartSecondInningsDialog = false
                }
            }
        )
    }

    if (showConfirmUndoDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmUndoDialog = false },
            containerColor = SurfaceCharcoal,
            title = { Text("Undo Last Ball?", color = PureWhite) },
            text = { Text("This reverts the last recorded delivery and restores the exact previous state.", color = MutedText) },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmUndoDialog = false
                        performUndo()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CricketGreen, contentColor = PureWhite)
                ) { Text("Undo") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmUndoDialog = false }) { Text("Cancel", color = MutedText) }
            }
        )
    }

    if (showEndInningsConfirm) {
        AlertDialog(
            onDismissRequest = { showEndInningsConfirm = false },
            containerColor = SurfaceCharcoal,
            title = { Text("End Innings Now?", color = PureWhite) },
            text = {
                Text(
                    if (activeInnings.inningsNumber == 1) "Close 1st Innings and prepare 2nd Innings chase?"
                    else "Close 2nd Innings and finalize the match result?",
                    color = MutedText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showEndInningsConfirm = false
                        scope.launch { viewModel.repository.endInningsManually(match.id, activeInnings.id) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WicketRed, contentColor = PureWhite)
                ) { Text("End Innings") }
            },
            dismissButton = {
                TextButton(onClick = { showEndInningsConfirm = false }) { Text("Cancel", color = MutedText) }
            }
        )
    }

    addPlayerTeamId?.let { tId ->
        val tName = teamsMap[tId]?.name ?: "Team"
        AddOrEditPlayerDialog(
            title = "Add Player to $tName",
            confirmLabel = "Add to Match",
            onDismiss = { addPlayerTeamId = null },
            onConfirm = { name, jersey, role, photoPath ->
                scope.launch {
                    val newId = viewModel.repository.addPlayerAndEnrollInMatch(
                        matchId = match.id,
                        teamId = tId,
                        fullName = name,
                        jerseyNumber = jersey,
                        role = role,
                        photoPath = photoPath
                    )
                    if (addPlayerPurpose == "BATTER" && showNextBatterDialog) {
                        viewModel.repository.selectNextBatsman(activeInnings.id, newId)
                        showNextBatterDialog = false
                    } else if (addPlayerPurpose == "BOWLER" && showSelectBowlerDialog) {
                        viewModel.repository.changeBowler(activeInnings.id, newId)
                        showSelectBowlerDialog = false
                    }
                    addPlayerTeamId = null
                }
            }
        )
    }
}

@Composable
private fun ExtraControlButton(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor),
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier.height(48.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BattingTableHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceInput)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("BATTER", style = MaterialTheme.typography.labelSmall, color = MutedText, modifier = Modifier.weight(2.4f))
        Text("R", style = MaterialTheme.typography.labelSmall, color = MutedText, textAlign = TextAlign.End, modifier = Modifier.weight(0.7f))
        Text("B", style = MaterialTheme.typography.labelSmall, color = MutedText, textAlign = TextAlign.End, modifier = Modifier.weight(0.7f))
        Text("4s", style = MaterialTheme.typography.labelSmall, color = MutedText, textAlign = TextAlign.End, modifier = Modifier.weight(0.6f))
        Text("6s", style = MaterialTheme.typography.labelSmall, color = MutedText, textAlign = TextAlign.End, modifier = Modifier.weight(0.6f))
        Text("SR", style = MaterialTheme.typography.labelSmall, color = MutedText, textAlign = TextAlign.End, modifier = Modifier.weight(1.0f))
    }
}

@Composable
fun BattingTableRow(row: com.example.data.model.BattingRow, showDismissal: Boolean = false) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 7.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (row.isStriker) "${row.playerName} *" else row.playerName,
                style = MaterialTheme.typography.bodyMedium,
                color = if (row.isStriker) SubtleGold else PureWhite,
                fontWeight = if (row.isStriker || row.isNonStriker) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(2.4f)
            )
            Text("${row.runs}", style = MaterialTheme.typography.labelMedium, color = PureWhite, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(0.7f))
            Text("${row.balls}", style = MaterialTheme.typography.labelMedium, color = MutedText, textAlign = TextAlign.End, modifier = Modifier.weight(0.7f))
            Text("${row.fours}", style = MaterialTheme.typography.labelMedium, color = MutedText, textAlign = TextAlign.End, modifier = Modifier.weight(0.6f))
            Text("${row.sixes}", style = MaterialTheme.typography.labelMedium, color = MutedText, textAlign = TextAlign.End, modifier = Modifier.weight(0.6f))
            Text(row.strikeRateFormatted, style = MaterialTheme.typography.labelMedium, color = MutedText, textAlign = TextAlign.End, modifier = Modifier.weight(1.0f))
        }
        if (showDismissal) {
            Text(
                text = row.dismissalText,
                style = MaterialTheme.typography.labelSmall,
                color = if (row.isOut) MutedText else CricketGreen
            )
        }
    }
}

@Composable
fun BowlingTableHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceInput)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("BOWLER", style = MaterialTheme.typography.labelSmall, color = MutedText, modifier = Modifier.weight(2.4f))
        Text("O", style = MaterialTheme.typography.labelSmall, color = MutedText, textAlign = TextAlign.End, modifier = Modifier.weight(0.8f))
        Text("M", style = MaterialTheme.typography.labelSmall, color = MutedText, textAlign = TextAlign.End, modifier = Modifier.weight(0.6f))
        Text("R", style = MaterialTheme.typography.labelSmall, color = MutedText, textAlign = TextAlign.End, modifier = Modifier.weight(0.7f))
        Text("W", style = MaterialTheme.typography.labelSmall, color = MutedText, textAlign = TextAlign.End, modifier = Modifier.weight(0.6f))
        Text("ECON", style = MaterialTheme.typography.labelSmall, color = MutedText, textAlign = TextAlign.End, modifier = Modifier.weight(1.0f))
    }
}

@Composable
fun BowlingTableRow(row: com.example.data.model.BowlingRow) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (row.isCurrentBowler) "${row.playerName} *" else row.playerName,
            style = MaterialTheme.typography.bodyMedium,
            color = if (row.isCurrentBowler) SubtleGold else PureWhite,
            fontWeight = if (row.isCurrentBowler) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(2.4f)
        )
        Text(row.oversFormatted, style = MaterialTheme.typography.labelMedium, color = PureWhite, textAlign = TextAlign.End, modifier = Modifier.weight(0.8f))
        Text("${row.maidens}", style = MaterialTheme.typography.labelMedium, color = MutedText, textAlign = TextAlign.End, modifier = Modifier.weight(0.6f))
        Text("${row.runsConceded}", style = MaterialTheme.typography.labelMedium, color = MutedText, textAlign = TextAlign.End, modifier = Modifier.weight(0.7f))
        Text("${row.wickets}", style = MaterialTheme.typography.labelMedium, color = SubtleGold, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(0.6f))
        Text(row.economyFormatted, style = MaterialTheme.typography.labelMedium, color = MutedText, textAlign = TextAlign.End, modifier = Modifier.weight(1.0f))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExtraRunDialog(
    extraType: ExtraType,
    baseWideRuns: Int,
    baseNoBallRuns: Int,
    onDismiss: () -> Unit,
    onConfirm: (batRuns: Int, totalExtraRuns: Int) -> Unit
) {
    var additionalRuns by remember { mutableIntStateOf(0) }
    var runsOffBat by remember { mutableStateOf(extraType == ExtraType.NO_BALL) }

    val title = when (extraType) {
        ExtraType.WIDE -> "Wide Ball (+$baseWideRuns extra)"
        ExtraType.NO_BALL -> "No Ball (+$baseNoBallRuns extra)"
        ExtraType.BYE -> "Bye Runs"
        ExtraType.LEG_BYE -> "Leg Bye Runs"
        ExtraType.NONE -> ""
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCharcoal,
        title = { Text(title, color = PureWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (extraType == ExtraType.NO_BALL) {
                    Text("Runs scored on No Ball:", color = MutedText, style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = runsOffBat,
                            onClick = { runsOffBat = true },
                            label = { Text("Off the Bat") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CricketGreen, selectedLabelColor = PureWhite)
                        )
                        FilterChip(
                            selected = !runsOffBat,
                            onClick = { runsOffBat = false },
                            label = { Text("Extra / Byes") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CricketGreen, selectedLabelColor = PureWhite)
                        )
                    }
                } else if (extraType == ExtraType.WIDE) {
                    Text("Additional runs taken on Wide:", color = MutedText, style = MaterialTheme.typography.bodyMedium)
                } else {
                    Text("Select runs completed:", color = MutedText, style = MaterialTheme.typography.bodyMedium)
                }

                val options = when (extraType) {
                    ExtraType.WIDE -> listOf(0, 1, 2, 3, 4)
                    ExtraType.NO_BALL -> listOf(0, 1, 2, 3, 4, 6)
                    ExtraType.BYE, ExtraType.LEG_BYE -> listOf(1, 2, 3, 4)
                    ExtraType.NONE -> emptyList()
                }
                if (extraType == ExtraType.BYE || extraType == ExtraType.LEG_BYE) {
                    if (additionalRuns == 0) additionalRuns = 1
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.forEach { r ->
                        FilterChip(
                            selected = additionalRuns == r,
                            onClick = { additionalRuns = r },
                            label = {
                                val text = when (extraType) {
                                    ExtraType.WIDE -> if (r == 0) "Wd ($baseWideRuns)" else "Wd + $r"
                                    ExtraType.NO_BALL -> if (r == 0) "NB ($baseNoBallRuns)" else "NB + $r"
                                    else -> "$r"
                                }
                                Text(text)
                            },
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
        },
        confirmButton = {
            Button(
                onClick = {
                    when (extraType) {
                        ExtraType.WIDE -> onConfirm(0, baseWideRuns + additionalRuns)
                        ExtraType.NO_BALL -> {
                            if (runsOffBat) onConfirm(additionalRuns, baseNoBallRuns)
                            else onConfirm(0, baseNoBallRuns + additionalRuns)
                        }
                        ExtraType.BYE, ExtraType.LEG_BYE -> onConfirm(0, additionalRuns.coerceAtLeast(1))
                        ExtraType.NONE -> {}
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CricketGreen, contentColor = PureWhite)
            ) {
                Text("Record")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = MutedText) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WicketEntryDialog(
    striker: PlayerEntity?,
    nonStriker: PlayerEntity?,
    fielders: List<PlayerEntity>,
    onDismiss: () -> Unit,
    onConfirm: (DismissalType, dismissedPlayerId: Long, fielderId: Long?, runsCompleted: Int) -> Unit
) {
    var dismissalType by remember { mutableStateOf(DismissalType.CAUGHT) }
    var dismissedId by remember { mutableLongStateOf(striker?.id ?: nonStriker?.id ?: -1L) }
    var fielderId by remember { mutableStateOf<Long?>(fielders.firstOrNull()?.id) }
    var runsCompleted by remember { mutableIntStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCharcoal,
        title = { Text("Wicket Details", color = PureWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Dismissal Type", style = MaterialTheme.typography.labelLarge, color = SubtleGold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    DismissalType.entries.forEach { dt ->
                        FilterChip(
                            selected = dismissalType == dt,
                            onClick = { dismissalType = dt },
                            label = { Text(dt.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WicketRed,
                                selectedLabelColor = PureWhite,
                                containerColor = SurfaceInput,
                                labelColor = MutedText
                            )
                        )
                    }
                }

                if (dismissalType == DismissalType.RUN_OUT || dismissalType == DismissalType.RETIRED_HURT) {
                    Text("Batter Out", style = MaterialTheme.typography.labelLarge, color = SubtleGold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOfNotNull(striker, nonStriker).forEach { b ->
                            FilterChip(
                                selected = dismissedId == b.id,
                                onClick = { dismissedId = b.id },
                                label = { Text(b.fullName) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CricketGreen, selectedLabelColor = PureWhite)
                            )
                        }
                    }
                    if (dismissalType == DismissalType.RUN_OUT) {
                        Text("Runs completed before run out:", style = MaterialTheme.typography.labelSmall, color = MutedText)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(0, 1, 2, 3).forEach { r ->
                                FilterChip(
                                    selected = runsCompleted == r,
                                    onClick = { runsCompleted = r },
                                    label = { Text("$r") },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CricketGreen, selectedLabelColor = PureWhite)
                                )
                            }
                        }
                    }
                } else {
                    dismissedId = striker?.id ?: -1L
                }

                if (dismissalType.needsFielder && fielders.isNotEmpty()) {
                    Text("Fielder / Keeper", style = MaterialTheme.typography.labelLarge, color = SubtleGold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(fielders, key = { it.id }) { f ->
                            FilterChip(
                                selected = fielderId == f.id,
                                onClick = { fielderId = f.id },
                                label = { Text(f.fullName) },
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
        },
        confirmButton = {
            Button(
                onClick = {
                    if (dismissedId > 0) {
                        onConfirm(
                            dismissalType,
                            dismissedId,
                            if (dismissalType.needsFielder) fielderId else null,
                            if (dismissalType == DismissalType.RUN_OUT) runsCompleted else 0
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = WicketRed, contentColor = PureWhite),
                modifier = Modifier.testTag("confirm_wicket_button")
            ) {
                Text("Confirm Wicket")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = MutedText) }
        }
    )
}

@Composable
private fun SelectPlayerModal(
    title: String,
    players: List<PlayerEntity>,
    bowlingStats: Map<Long, com.example.data.model.BowlingRow> = emptyMap(),
    currentBowlerId: Long? = null,
    onSelect: (Long) -> Unit,
    onAddNewPlayer: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCharcoal,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, color = PureWhite, style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onAddNewPlayer) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp), tint = SubtleGold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New", color = SubtleGold)
                }
            }
        },
        text = {
            if (players.isEmpty()) {
                Text(
                    "No remaining players available. Tap 'New' above to add a player to this match.",
                    color = MutedText
                )
            } else {
                LazyColumn(
                    modifier = Modifier.height(280.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(players, key = { it.id }) { p ->
                        val stats = bowlingStats[p.id]
                        val isLastBowler = currentBowlerId == p.id
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isLastBowler) WicketRedBg else SurfaceInput,
                            border = BorderStroke(1.dp, if (isLastBowler) WicketRed.copy(alpha = 0.5f) else SurfaceBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(p.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("#${p.jerseyNumber} ${p.fullName}", color = PureWhite, style = MaterialTheme.typography.titleMedium)
                                    if (isLastBowler) {
                                        Text("Bowled previous over", color = WicketRed, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                if (stats != null) {
                                    Text(
                                        text = "${stats.oversFormatted}-${stats.maidens}-${stats.runsConceded}-${stats.wickets}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SubtleGold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onAddNewPlayer) {
                Text("+ Add New Player", color = SubtleGold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = MutedText)
            }
        }
    )
}

@Composable
private fun StartSecondInningsDialog(
    suggestedTarget: Int,
    battingTeamName: String,
    bowlingTeamName: String,
    battingPlayers: List<PlayerEntity>,
    bowlingPlayers: List<PlayerEntity>,
    onDismiss: () -> Unit,
    onStart: (strikerId: Long, nonStrikerId: Long, bowlerId: Long, customTarget: Int?) -> Unit
) {
    var targetText by remember { mutableStateOf(suggestedTarget.toString()) }
    var strikerId by remember { mutableLongStateOf(battingPlayers.getOrNull(0)?.id ?: -1L) }
    var nonStrikerId by remember { mutableLongStateOf(battingPlayers.getOrNull(1)?.id ?: -1L) }
    var bowlerId by remember { mutableLongStateOf(bowlingPlayers.firstOrNull()?.id ?: -1L) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCharcoal,
        title = { Text("Start 2nd Innings", color = PureWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("$battingTeamName chasing vs $bowlingTeamName", color = SubtleGold, style = MaterialTheme.typography.labelLarge)
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it.filter { c -> c.isDigit() }.take(4) },
                    label = { Text("Target Runs") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = scorerTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Opening Striker", style = MaterialTheme.typography.labelSmall, color = MutedText)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(battingPlayers, key = { it.id }) { p ->
                        FilterChip(
                            selected = strikerId == p.id,
                            onClick = {
                                strikerId = p.id
                                if (nonStrikerId == p.id) nonStrikerId = battingPlayers.firstOrNull { it.id != p.id }?.id ?: -1L
                            },
                            label = { Text(p.fullName) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CricketGreen, selectedLabelColor = PureWhite)
                        )
                    }
                }
                Text("Non-Striker", style = MaterialTheme.typography.labelSmall, color = MutedText)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(battingPlayers.filter { it.id != strikerId }, key = { it.id }) { p ->
                        FilterChip(
                            selected = nonStrikerId == p.id,
                            onClick = { nonStrikerId = p.id },
                            label = { Text(p.fullName) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CricketGreen, selectedLabelColor = PureWhite)
                        )
                    }
                }
                Text("Opening Bowler", style = MaterialTheme.typography.labelSmall, color = MutedText)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(bowlingPlayers, key = { it.id }) { p ->
                        FilterChip(
                            selected = bowlerId == p.id,
                            onClick = { bowlerId = p.id },
                            label = { Text(p.fullName) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SubtleGold, selectedLabelColor = BgDark)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (strikerId > 0 && nonStrikerId > 0 && bowlerId > 0) {
                        onStart(strikerId, nonStrikerId, bowlerId, targetText.toIntOrNull())
                    }
                },
                enabled = strikerId > 0 && nonStrikerId > 0 && bowlerId > 0,
                colors = ButtonDefaults.buttonColors(containerColor = CricketGreen, contentColor = PureWhite)
            ) {
                Text("Start Chase")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = MutedText) }
        }
    )
}
