package com.example.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ScorerApplication
import com.example.data.local.entity.MatchEntity
import com.example.data.local.entity.PlayerEntity
import com.example.data.local.entity.TeamEntity
import com.example.data.model.PlayerCareerStats
import com.example.data.model.PlayerRole
import com.example.data.model.ScorerSettings
import com.example.data.repository.MatchBundle
import com.example.export.BackupRestoreManager
import com.example.export.PdfScorecardExporter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ScorerApplication
    val repository = app.repository
    val preferences = app.preferences
    val mediaManager = app.mediaManager
    val pdfExporter = PdfScorecardExporter(application)
    val backupManager = BackupRestoreManager(application, app.database, mediaManager)

    val teams: StateFlow<List<TeamEntity>> = repository.allTeamsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allActivePlayers: StateFlow<List<PlayerEntity>> = repository.allActivePlayersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMatches: StateFlow<List<MatchEntity>> = repository.allMatchesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inProgressMatches: StateFlow<List<MatchEntity>> = repository.inProgressMatchesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val careerStats: StateFlow<List<PlayerCareerStats>> = repository.careerStatsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<ScorerSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ScorerSettings())

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getHomeTeam()
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun postStatusMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun observeMatchBundle(matchId: Long): Flow<MatchBundle?> = repository.observeMatchBundle(matchId)

    fun addOpponentTeam(name: String, shortCode: String, logoPath: String?, onDone: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.addOpponentTeam(name, shortCode, logoPath)
            _statusMessage.value = "Team \"$name\" saved"
            onDone(id)
        }
    }

    fun updateOpponentTeam(team: TeamEntity) {
        viewModelScope.launch {
            repository.updateOpponentTeam(team)
            _statusMessage.value = "Updated ${team.name}"
        }
    }

    fun deleteOpponentTeam(teamId: Long) {
        viewModelScope.launch {
            repository.deleteOpponentTeam(teamId)
            _statusMessage.value = "Opponent team removed"
        }
    }

    fun addPlayer(teamId: Long, fullName: String, jerseyNumber: Int, role: PlayerRole, photoPath: String?, onDone: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.addPlayer(teamId, fullName, jerseyNumber, role, photoPath)
            _statusMessage.value = "Added $fullName"
            onDone(id)
        }
    }

    fun updatePlayer(player: PlayerEntity) {
        viewModelScope.launch {
            repository.updatePlayer(player)
            _statusMessage.value = "Updated ${player.fullName}"
        }
    }

    fun replacePlayer(oldPlayer: PlayerEntity, newName: String, newJersey: Int, newRole: PlayerRole, newPhotoPath: String?) {
        viewModelScope.launch {
            repository.replacePlayer(oldPlayer, newName, newJersey, newRole, newPhotoPath)
            _statusMessage.value = "Replaced ${oldPlayer.fullName} with $newName"
        }
    }

    fun deletePlayer(playerId: Long) {
        viewModelScope.launch {
            repository.deletePlayer(playerId)
            _statusMessage.value = "Player removed"
        }
    }

    fun savePlayingXiForMatch(matchId: Long, teamId: Long, playerIds: List<Long>) {
        viewModelScope.launch {
            repository.saveTeamPlayingXi(matchId, teamId, playerIds)
            _statusMessage.value = "Playing XI updated"
        }
    }

    fun deleteMatch(matchId: Long) {
        viewModelScope.launch {
            repository.deleteMatch(matchId)
            _statusMessage.value = "Match deleted"
        }
    }

    fun exportBackupToUri(uri: Uri) {
        viewModelScope.launch {
            val ok = backupManager.exportBackupToUri(uri)
            _statusMessage.value = if (ok) "Backup exported successfully" else "Failed to export backup"
        }
    }

    fun restoreBackupFromUri(uri: Uri) {
        viewModelScope.launch {
            val res = backupManager.restoreBackupFromUri(uri)
            _statusMessage.value = res.fold(
                onSuccess = { it },
                onFailure = { "Restore failed: ${it.message ?: "Invalid file"}" }
            )
        }
    }

    fun shareBackupFile(onIntentReady: (Intent) -> Unit) {
        viewModelScope.launch {
            val intent = backupManager.saveLocalSnapshotAndShareIntent()
            if (intent != null) {
                onIntentReady(intent)
            } else {
                _statusMessage.value = "Unable to prepare backup file"
            }
        }
    }

    fun shareMatchPdf(bundle: MatchBundle, onIntentReady: (Intent) -> Unit) {
        viewModelScope.launch {
            val intent = pdfExporter.exportToCacheAndShare(bundle)
            if (intent != null) {
                onIntentReady(intent)
            } else {
                _statusMessage.value = "Unable to generate PDF scorecard"
            }
        }
    }

    fun saveMatchPdfToUri(bundle: MatchBundle, uri: Uri) {
        viewModelScope.launch {
            val ok = pdfExporter.exportToUri(bundle, uri)
            _statusMessage.value = if (ok) "PDF scorecard saved" else "Failed to save PDF scorecard"
        }
    }

    fun updateDefaultOvers(overs: Int) = viewModelScope.launch { preferences.updateDefaultOvers(overs) }
    fun updateWideRuns(runs: Int) = viewModelScope.launch { preferences.updateWideRuns(runs) }
    fun updateNoBallRuns(runs: Int) = viewModelScope.launch { preferences.updateNoBallRuns(runs) }
    fun updateConfirmUndo(confirm: Boolean) = viewModelScope.launch { preferences.updateConfirmUndo(confirm) }
    fun updateKeepScreenOn(keep: Boolean) = viewModelScope.launch { preferences.updateKeepScreenOn(keep) }
    fun updateDefaultVenue(venue: String) = viewModelScope.launch { preferences.updateDefaultVenue(venue) }
}
