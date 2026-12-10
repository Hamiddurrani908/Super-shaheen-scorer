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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.ScorerSettings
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
import com.example.ui.viewmodel.MainViewModel

@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    settings: ScorerSettings,
    onBack: () -> Unit
) {
    var venueDraft by remember(settings.defaultVenue) { mutableStateOf(settings.defaultVenue) }

    Scaffold(
        containerColor = BgDark,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ScorerTopBar(
                title = "Settings",
                subtitle = "Scoring Rules & Preferences",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
                    border = BorderStroke(1.dp, SurfaceBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("DEFAULT MATCH OVERS", style = MaterialTheme.typography.labelLarge, color = SubtleGold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(10, 15, 20, 50).forEach { overs ->
                                FilterChip(
                                    selected = settings.defaultOvers == overs,
                                    onClick = { viewModel.updateDefaultOvers(overs) },
                                    label = { Text("$overs ov") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CricketGreen,
                                        selectedLabelColor = PureWhite,
                                        containerColor = SurfaceInput,
                                        labelColor = MutedText
                                    )
                                )
                            }
                        }

                        Text("WIDE BALL RUNS", style = MaterialTheme.typography.labelLarge, color = SubtleGold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1, 2).forEach { r ->
                                FilterChip(
                                    selected = settings.wideRuns == r,
                                    onClick = { viewModel.updateWideRuns(r) },
                                    label = { Text("$r Run${if (r > 1) "s" else ""}") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CricketGreen,
                                        selectedLabelColor = PureWhite,
                                        containerColor = SurfaceInput,
                                        labelColor = MutedText
                                    )
                                )
                            }
                        }

                        Text("NO BALL RUNS", style = MaterialTheme.typography.labelLarge, color = SubtleGold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1, 2).forEach { r ->
                                FilterChip(
                                    selected = settings.noBallRuns == r,
                                    onClick = { viewModel.updateNoBallRuns(r) },
                                    label = { Text("$r Run${if (r > 1) "s" else ""}") },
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
            }

            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
                    border = BorderStroke(1.dp, SurfaceBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("SCORING BEHAVIOR", style = MaterialTheme.typography.labelLarge, color = SubtleGold)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Confirm Before Undo", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                Text("Ask before reverting the last recorded ball", style = MaterialTheme.typography.bodyMedium, color = MutedText)
                            }
                            Switch(
                                checked = settings.confirmUndo,
                                onCheckedChange = { viewModel.updateConfirmUndo(it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = CricketGreen)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Keep Screen On", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                Text("Prevent screen sleep during live scoring", style = MaterialTheme.typography.bodyMedium, color = MutedText)
                            }
                            Switch(
                                checked = settings.keepScreenOn,
                                onCheckedChange = { viewModel.updateKeepScreenOn(it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = CricketGreen)
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
                    border = BorderStroke(1.dp, SurfaceBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("DEFAULT VENUE", style = MaterialTheme.typography.labelLarge, color = SubtleGold)
                        OutlinedTextField(
                            value = venueDraft,
                            onValueChange = { venueDraft = it },
                            label = { Text("Home Ground / Stadium") },
                            singleLine = true,
                            colors = scorerTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                viewModel.updateDefaultVenue(venueDraft)
                                viewModel.postStatusMessage("Default venue saved")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CricketGreen, contentColor = PureWhite),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Save Venue")
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "TEAM SCORER – SUPER SHAHEEN • 100% Offline Native Android Edition",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedText
                )
            }
        }
    }
}
