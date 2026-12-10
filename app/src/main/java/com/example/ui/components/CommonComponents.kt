package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ScorerApplication
import com.example.data.local.entity.PlayerEntity
import com.example.data.model.PlayerRole
import com.example.ui.theme.BgDark
import com.example.ui.theme.CricketGreen
import com.example.ui.theme.MutedText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleGold
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCharcoal
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceInput
import kotlinx.coroutines.launch
import java.io.File

/**
 * Displays the official Super Shaheen logo preserving exact colors, shape, and proportions
 * (ContentScale.Fit, zero distortion or cropping), or the opponent's saved local logo/crest.
 */
@Composable
fun TeamLogoBadge(
    isSuperShaheen: Boolean,
    logoPath: String?,
    shortCode: String,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    if (isSuperShaheen) {
        Surface(
            modifier = modifier.size(size),
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFD6D6D6),
            border = BorderStroke(1.5.dp, SubtleGold)
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_super_shaheen),
                contentDescription = "Official Super Shaheen Logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp)
            )
        }
    } else if (!logoPath.isNullOrBlank() && File(logoPath).exists()) {
        Surface(
            modifier = modifier.size(size),
            shape = RoundedCornerShape(10.dp),
            color = SurfaceElevated,
            border = BorderStroke(1.dp, SurfaceBorder)
        ) {
            AsyncImage(
                model = File(logoPath),
                contentDescription = "$shortCode logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp)
            )
        }
    } else {
        Surface(
            modifier = modifier.size(size),
            shape = RoundedCornerShape(10.dp),
            color = SurfaceElevated,
            border = BorderStroke(1.dp, SurfaceBorder)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = SubtleGold,
                        modifier = Modifier.size(size * 0.42f)
                    )
                    Text(
                        text = shortCode.take(3).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerAvatar(
    fullName: String,
    jerseyNumber: Int,
    photoPath: String?,
    size: Dp = 44.dp,
    accentColor: Color = CricketGreen,
    modifier: Modifier = Modifier
) {
    if (!photoPath.isNullOrBlank() && File(photoPath).exists()) {
        AsyncImage(
            model = File(photoPath),
            contentDescription = "$fullName photo",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .border(1.5.dp, accentColor, CircleShape)
        )
    } else {
        Surface(
            modifier = modifier.size(size),
            shape = CircleShape,
            color = accentColor.copy(alpha = 0.22f),
            border = BorderStroke(1.5.dp, accentColor)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "#$jerseyNumber",
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScorerTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = SurfaceCharcoal,
            titleContentColor = PureWhite,
            navigationIconContentColor = PureWhite,
            actionIconContentColor = PureWhite
        ),
        navigationIcon = {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("top_bar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                TeamLogoBadge(
                    isSuperShaheen = true,
                    logoPath = null,
                    shortCode = "SS",
                    size = 32.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = SubtleGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        },
        actions = actions
    )
}

@Composable
fun scorerTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = PureWhite,
    unfocusedTextColor = PureWhite,
    focusedContainerColor = SurfaceInput,
    unfocusedContainerColor = SurfaceInput,
    focusedBorderColor = CricketGreen,
    unfocusedBorderColor = SurfaceBorder,
    focusedLabelColor = SubtleGold,
    unfocusedLabelColor = MutedText,
    cursorColor = SubtleGold
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddOrEditPlayerDialog(
    title: String,
    confirmLabel: String,
    initialPlayer: PlayerEntity? = null,
    onDismiss: () -> Unit,
    onConfirm: (fullName: String, jerseyNumber: Int, role: PlayerRole, photoPath: String?) -> Unit
) {
    val context = LocalContext.current
    val mediaManager = remember { (context.applicationContext as ScorerApplication).mediaManager }
    val scope = rememberCoroutineScope()

    var fullName by remember { mutableStateOf(initialPlayer?.fullName ?: "") }
    var jerseyText by remember { mutableStateOf(initialPlayer?.jerseyNumber?.toString() ?: "") }
    var selectedRole by remember {
        mutableStateOf(
            initialPlayer?.let { PlayerRole.fromString(it.role) } ?: PlayerRole.ALL_ROUNDER
        )
    }
    var photoPath by remember { mutableStateOf(initialPlayer?.photoPath) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri: Uri? ->
            if (uri != null) {
                scope.launch {
                    val saved = mediaManager.savePickedImage(uri, "player")
                    if (saved != null) photoPath = saved
                }
            }
        }
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCharcoal,
        titleContentColor = PureWhite,
        textContentColor = PureWhite,
        title = {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .clickable {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        PlayerAvatar(
                            fullName = fullName.ifBlank { "P" },
                            jerseyNumber = jerseyText.toIntOrNull() ?: 0,
                            photoPath = photoPath,
                            size = 64.dp
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Player Profile Photo",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        TextButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        ) {
                            Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (photoPath == null) "Select Photo" else "Change Photo", color = SubtleGold)
                        }
                    }
                }

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    colors = scorerTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("player_name_input")
                )

                OutlinedTextField(
                    value = jerseyText,
                    onValueChange = { input -> jerseyText = input.filter { it.isDigit() }.take(3) },
                    label = { Text("Jersey Number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = scorerTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("player_jersey_input")
                )

                Text("Player Role", style = MaterialTheme.typography.labelLarge, color = SubtleGold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PlayerRole.entries.forEach { role ->
                        FilterChip(
                            selected = selectedRole == role,
                            onClick = { selectedRole = role },
                            label = { Text(role.label) },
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
                    val trimmed = fullName.trim()
                    if (trimmed.isNotEmpty()) {
                        onConfirm(
                            trimmed,
                            jerseyText.toIntOrNull() ?: 0,
                            selectedRole,
                            photoPath
                        )
                    }
                },
                enabled = fullName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CricketGreen, contentColor = PureWhite),
                modifier = Modifier.testTag("confirm_player_dialog_button")
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MutedText)
            }
        }
    )
}
