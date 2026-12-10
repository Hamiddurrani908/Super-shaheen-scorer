package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.InningsScorecard
import com.example.data.repository.ScorecardCalculator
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ScorecardScreen(
    matchId: Long,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val bundle by viewModel.observeMatchBundle(matchId).collectAsStateWithLifecycle(initialValue = null)

    val pdfSaveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val b = bundle
        if (uri != null && b != null) {
            viewModel.saveMatchPdfToUri(b, uri)
        }
    }

    val currentBundle = bundle
    if (currentBundle == null) {
        Scaffold(
            containerColor = BgDark,
            topBar = { ScorerTopBar(title = "Scorecard", onBack = onBack) }
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Loading scorecard...", color = MutedText)
            }
        }
        return
    }

    val match = currentBundle.match
    val teamsMap = listOfNotNull(currentBundle.team1, currentBundle.team2).associateBy { it.id }

    val scorecards: List<InningsScorecard> = remember(currentBundle) {
        currentBundle.innings.map { inn ->
            val events = currentBundle.ballEvents.filter { it.inningsId == inn.id }
            val xi = currentBundle.playingXi.filter { it.teamId == inn.battingTeamId }
            ScorecardCalculator.buildInningsScorecard(
                match = match,
                innings = inn,
                battingTeam = teamsMap[inn.battingTeamId],
                bowlingTeam = teamsMap[inn.bowlingTeamId],
                allPlayersMap = currentBundle.playersMap,
                playingXiForBattingTeam = xi,
                events = events
            )
        }
    }

    var selectedTabIndex by remember(scorecards.size) {
        mutableIntStateOf((scorecards.size - 1).coerceAtLeast(0))
    }

    Scaffold(
        containerColor = BgDark,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ScorerTopBar(
                title = "Match Scorecard",
                subtitle = match.tournamentName,
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = {
                            pdfSaveLauncher.launch("SuperShaheen_Match_${match.id}.pdf")
                        },
                        modifier = Modifier.testTag("save_pdf_button")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = "Save PDF", tint = PureWhite)
                    }
                    IconButton(
                        onClick = {
                            viewModel.shareMatchPdf(currentBundle) { intent ->
                                context.startActivity(Intent.createChooser(intent, "Share Match Scorecard PDF"))
                            }
                        },
                        modifier = Modifier.testTag("share_pdf_button")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "Share PDF", tint = SubtleGold)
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
            // Match Summary Card with Team Logos
            Surface(
                color = SurfaceElevated,
                border = BorderStroke(1.dp, SurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            val t1 = currentBundle.team1
                            TeamLogoBadge(t1?.isHomeTeam == true, t1?.logoPath, t1?.shortCode ?: "T1", 40.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(t1?.name ?: "Team 1", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        }
                        Text("vs", style = MaterialTheme.typography.labelLarge, color = SubtleGold, modifier = Modifier.padding(horizontal = 6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End, modifier = Modifier.weight(1f)) {
                            val t2 = currentBundle.team2
                            Text(t2?.name ?: "Team 2", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                            Spacer(modifier = Modifier.width(8.dp))
                            TeamLogoBadge(t2?.isHomeTeam == true, t2?.logoPath, t2?.shortCode ?: "T2", 40.dp)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(match.createdAt))
                    Text(
                        text = "${match.matchStage} • ${match.venue} • $dateStr",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedText
                    )

                    if (match.resultSummary.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CricketGreen
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = SubtleGold, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(match.resultSummary, style = MaterialTheme.typography.labelLarge, color = PureWhite, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (scorecards.isNotEmpty()) {
                TabRow(
                    selectedTabIndex = selectedTabIndex.coerceIn(0, scorecards.lastIndex),
                    containerColor = SurfaceCharcoal,
                    contentColor = PureWhite,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex.coerceIn(0, scorecards.lastIndex)]),
                            color = SubtleGold
                        )
                    }
                ) {
                    scorecards.forEachIndexed { index, sc ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = {
                                Text(
                                    text = "${sc.battingTeamName} (${sc.totalRuns}/${sc.wickets})",
                                    color = if (selectedTabIndex == index) SubtleGold else MutedText,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        )
                    }
                }

                val activeSc = scorecards[selectedTabIndex.coerceIn(0, scorecards.lastIndex)]
                InningsScorecardBody(sc = activeSc, modifier = Modifier.weight(1f))
            }

            // Export Footer
            Surface(
                color = SurfaceCharcoal,
                border = BorderStroke(1.dp, SurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { pdfSaveLauncher.launch("SuperShaheen_Match_${match.id}.pdf") },
                        colors = ButtonDefaults.buttonColors(containerColor = SurfaceElevated, contentColor = PureWhite),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save PDF")
                    }
                    Button(
                        onClick = {
                            viewModel.shareMatchPdf(currentBundle) { intent ->
                                context.startActivity(Intent.createChooser(intent, "Share Scorecard PDF"))
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CricketGreen, contentColor = PureWhite),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share PDF")
                    }
                }
            }
        }
    }
}

@Composable
private fun InningsScorecardBody(sc: InningsScorecard, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Innings Summary Header
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceCharcoal,
                border = BorderStroke(1.dp, CricketGreen)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TeamLogoBadge(sc.battingTeamIsHome, sc.battingTeamLogoPath, sc.battingTeamName.take(3), 42.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(sc.battingTeamName, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                            Text("Innings ${sc.inningsNumber} • CRR ${sc.crrFormatted}", style = MaterialTheme.typography.labelSmall, color = MutedText)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${sc.totalRuns}/${sc.wickets}", style = MaterialTheme.typography.headlineLarge, color = SubtleGold)
                        Text("${sc.oversFormatted}/${sc.maxOvers} ov", style = MaterialTheme.typography.labelMedium, color = PureWhite)
                    }
                }
            }
        }

        // Batting Table
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceCharcoal,
                border = BorderStroke(1.dp, SurfaceBorder)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("BATTING", style = MaterialTheme.typography.labelLarge, color = SubtleGold, modifier = Modifier.padding(bottom = 6.dp))
                    BattingTableHeader()
                    HorizontalDivider(color = SurfaceBorder)
                    if (sc.battingRows.isEmpty()) {
                        Text("No batting entries recorded.", color = MutedText, modifier = Modifier.padding(10.dp))
                    } else {
                        sc.battingRows.forEach { row ->
                            BattingTableRow(row = row, showDismissal = true)
                            HorizontalDivider(color = SurfaceBorder.copy(alpha = 0.45f))
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Extras: ${sc.totalExtras} (Wd ${sc.extrasWide}, NB ${sc.extrasNoBall}, B ${sc.extrasBye}, LB ${sc.extrasLegBye})",
                        style = MaterialTheme.typography.labelMedium,
                        color = PureWhite
                    )
                    if (sc.didNotBatNames.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Did not bat: ${sc.didNotBatNames.joinToString(", ")}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedText
                        )
                    }
                }
            }
        }

        // Bowling Table
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceCharcoal,
                border = BorderStroke(1.dp, SurfaceBorder)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("BOWLING", style = MaterialTheme.typography.labelLarge, color = SubtleGold, modifier = Modifier.padding(bottom = 6.dp))
                    BowlingTableHeader()
                    HorizontalDivider(color = SurfaceBorder)
                    if (sc.bowlingRows.isEmpty()) {
                        Text("No bowling entries recorded.", color = MutedText, modifier = Modifier.padding(10.dp))
                    } else {
                        sc.bowlingRows.forEach { bRow ->
                            BowlingTableRow(row = bRow)
                            HorizontalDivider(color = SurfaceBorder.copy(alpha = 0.45f))
                        }
                    }
                }
            }
        }

        // Fall of Wickets
        if (sc.fallOfWickets.isNotEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceCharcoal,
                    border = BorderStroke(1.dp, SurfaceBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("FALL OF WICKETS", style = MaterialTheme.typography.labelLarge, color = SubtleGold)
                        sc.fallOfWickets.forEach { fow ->
                            Text(
                                text = "${fow.wicketNumber}-${fow.scoreAtFall} (${fow.batsmanName}, ${fow.oversFormatted} ov) • ${fow.dismissalText}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PureWhite
                            )
                        }
                    }
                }
            }
        }

        // Partnerships
        if (sc.partnerships.isNotEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceCharcoal,
                    border = BorderStroke(1.dp, SurfaceBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("PARTNERSHIPS", style = MaterialTheme.typography.labelLarge, color = SubtleGold)
                        sc.partnerships.forEach { p ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${p.wicketNumber}th: ${p.batsman1Name} & ${p.batsman2Name}" + if (p.isActive) " *" else "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PureWhite,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${p.runs} (${p.balls}b)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SubtleGold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
