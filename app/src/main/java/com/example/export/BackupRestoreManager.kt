package com.example.export

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import androidx.core.content.FileProvider
import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.local.LocalMediaManager
import com.example.data.local.entity.BallEventEntity
import com.example.data.local.entity.InningsEntity
import com.example.data.local.entity.MatchEntity
import com.example.data.local.entity.MatchPlayingXiEntity
import com.example.data.local.entity.PlayerEntity
import com.example.data.local.entity.TeamEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

class BackupRestoreManager(
    private val context: Context,
    private val database: AppDatabase,
    private val mediaManager: LocalMediaManager
) {

    suspend fun createBackupJson(): String = withContext(Dispatchers.IO) {
        val teamDao = database.teamDao()
        val playerDao = database.playerDao()
        val matchDao = database.matchDao()

        val teams = teamDao.getAllTeams()
        val players = playerDao.getAllPlayers()
        val matches = matchDao.getAllMatches()
        val playingXi = matchDao.getAllPlayingXi()
        val innings = matchDao.getAllInnings()
        val events = matchDao.getAllBallEvents()

        val mediaMap = JSONObject()
        fun encodeFileIfExists(path: String?) {
            if (path.isNullOrBlank() || mediaMap.has(path)) return
            val file = File(path)
            if (file.exists() && file.length() > 0 && file.length() < 2_000_000) {
                val b64 = Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
                mediaMap.put(path, b64)
            }
        }

        teams.forEach { encodeFileIfExists(it.logoPath) }
        players.forEach { encodeFileIfExists(it.photoPath) }

        val root = JSONObject().apply {
            put("app", "TEAM_SCORER_SUPER_SHAHEEN")
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())

            put("teams", JSONArray().apply {
                teams.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("name", t.name)
                        put("shortCode", t.shortCode)
                        put("isHomeTeam", t.isHomeTeam)
                        put("logoPath", t.logoPath ?: JSONObject.NULL)
                        put("createdAt", t.createdAt)
                    })
                }
            })

            put("players", JSONArray().apply {
                players.forEach { p ->
                    put(JSONObject().apply {
                        put("id", p.id)
                        put("teamId", p.teamId)
                        put("fullName", p.fullName)
                        put("jerseyNumber", p.jerseyNumber)
                        put("role", p.role)
                        put("photoPath", p.photoPath ?: JSONObject.NULL)
                        put("isActive", p.isActive)
                        put("createdAt", p.createdAt)
                    })
                }
            })

            put("matches", JSONArray().apply {
                matches.forEach { m ->
                    put(JSONObject().apply {
                        put("id", m.id)
                        put("team1Id", m.team1Id)
                        put("team2Id", m.team2Id)
                        put("tournamentName", m.tournamentName)
                        put("matchStage", m.matchStage)
                        put("venue", m.venue)
                        put("matchType", m.matchType)
                        put("totalOvers", m.totalOvers)
                        put("tossWinnerTeamId", m.tossWinnerTeamId)
                        put("tossDecision", m.tossDecision)
                        put("battingFirstTeamId", m.battingFirstTeamId)
                        put("bowlingFirstTeamId", m.bowlingFirstTeamId)
                        put("currentInnings", m.currentInnings)
                        put("status", m.status)
                        put("resultSummary", m.resultSummary)
                        put("winnerTeamId", m.winnerTeamId ?: JSONObject.NULL)
                        put("isSecondInningsDirectSetup", m.isSecondInningsDirectSetup)
                        put("createdAt", m.createdAt)
                        put("updatedAt", m.updatedAt)
                    })
                }
            })

            put("playingXi", JSONArray().apply {
                playingXi.forEach { x ->
                    put(JSONObject().apply {
                        put("id", x.id)
                        put("matchId", x.matchId)
                        put("teamId", x.teamId)
                        put("playerId", x.playerId)
                        put("battingOrder", x.battingOrder)
                    })
                }
            })

            put("innings", JSONArray().apply {
                innings.forEach { i ->
                    put(JSONObject().apply {
                        put("id", i.id)
                        put("matchId", i.matchId)
                        put("inningsNumber", i.inningsNumber)
                        put("battingTeamId", i.battingTeamId)
                        put("bowlingTeamId", i.bowlingTeamId)
                        put("totalRuns", i.totalRuns)
                        put("wickets", i.wickets)
                        put("legalBalls", i.legalBalls)
                        put("extrasWide", i.extrasWide)
                        put("extrasNoBall", i.extrasNoBall)
                        put("extrasBye", i.extrasBye)
                        put("extrasLegBye", i.extrasLegBye)
                        put("targetRuns", i.targetRuns ?: JSONObject.NULL)
                        put("startingRuns", i.startingRuns)
                        put("startingWickets", i.startingWickets)
                        put("startingLegalBalls", i.startingLegalBalls)
                        put("strikerPlayerId", i.strikerPlayerId ?: JSONObject.NULL)
                        put("nonStrikerPlayerId", i.nonStrikerPlayerId ?: JSONObject.NULL)
                        put("currentBowlerId", i.currentBowlerId ?: JSONObject.NULL)
                        put("isCompleted", i.isCompleted)
                    })
                }
            })

            put("ballEvents", JSONArray().apply {
                events.forEach { e ->
                    put(JSONObject().apply {
                        put("id", e.id)
                        put("inningsId", e.inningsId)
                        put("sequenceNumber", e.sequenceNumber)
                        put("overNumber", e.overNumber)
                        put("ballInOver", e.ballInOver)
                        put("strikerId", e.strikerId)
                        put("nonStrikerId", e.nonStrikerId)
                        put("bowlerId", e.bowlerId)
                        put("runsBat", e.runsBat)
                        put("extraType", e.extraType)
                        put("extraRuns", e.extraRuns)
                        put("isLegalDelivery", e.isLegalDelivery)
                        put("isWicket", e.isWicket)
                        put("dismissalType", e.dismissalType ?: JSONObject.NULL)
                        put("dismissedPlayerId", e.dismissedPlayerId ?: JSONObject.NULL)
                        put("fielderId", e.fielderId ?: JSONObject.NULL)
                        put("newBatsmanId", e.newBatsmanId ?: JSONObject.NULL)
                        put("prevStrikerId", e.prevStrikerId ?: JSONObject.NULL)
                        put("prevNonStrikerId", e.prevNonStrikerId ?: JSONObject.NULL)
                        put("prevBowlerId", e.prevBowlerId ?: JSONObject.NULL)
                        put("prevTotalRuns", e.prevTotalRuns)
                        put("prevWickets", e.prevWickets)
                        put("prevLegalBalls", e.prevLegalBalls)
                        put("prevExtrasWide", e.prevExtrasWide)
                        put("prevExtrasNoBall", e.prevExtrasNoBall)
                        put("prevExtrasBye", e.prevExtrasBye)
                        put("prevExtrasLegBye", e.prevExtrasLegBye)
                        put("timestamp", e.timestamp)
                    })
                }
            })

            put("embeddedMedia", mediaMap)
        }
        root.toString(2)
    }

    suspend fun exportBackupToUri(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val json = createBackupJson()
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun saveLocalSnapshotAndShareIntent(): Intent? = withContext(Dispatchers.IO) {
        try {
            val json = createBackupJson()
            val exportDir = File(context.filesDir, "exports").apply { if (!exists()) mkdirs() }
            val file = File(exportDir, "SuperShaheen_Backup_${System.currentTimeMillis()}.json")
            FileOutputStream(file).use { it.write(json.toByteArray(Charsets.UTF_8)) }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Super Shaheen Cricket Scorer Backup")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun restoreBackupFromUri(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val raw = context.contentResolver.openInputStream(uri)?.use {
                it.bufferedReader(Charsets.UTF_8).readText()
            } ?: return@withContext Result.failure(IllegalStateException("Unable to read backup file."))

            val root = JSONObject(raw)
            if (root.optString("app") != "TEAM_SCORER_SUPER_SHAHEEN") {
                return@withContext Result.failure(IllegalArgumentException("Invalid Super Shaheen backup file."))
            }

            // Restore embedded media files
            val restoredPathMap = mutableMapOf<String, String>()
            val mediaObj = root.optJSONObject("embeddedMedia")
            mediaObj?.keys()?.forEach { oldPath ->
                val b64 = mediaObj.optString(oldPath)
                if (b64.isNotBlank()) {
                    val bytes = Base64.decode(b64, Base64.DEFAULT)
                    val newPath = mediaManager.saveBytes(bytes, "restored_${File(oldPath).name}")
                    if (newPath != null) {
                        restoredPathMap[oldPath] = newPath
                    }
                }
            }

            fun JSONObject.optLongOrNull(key: String): Long? =
                if (isNull(key)) null else optLong(key)

            fun JSONObject.optIntOrNull(key: String): Int? =
                if (isNull(key)) null else optInt(key)

            fun JSONObject.optStrOrNull(key: String): String? =
                if (isNull(key)) null else optString(key)

            val teams = mutableListOf<TeamEntity>()
            val teamsArr = root.getJSONArray("teams")
            for (i in 0 until teamsArr.length()) {
                val o = teamsArr.getJSONObject(i)
                val oldLogo = o.optStrOrNull("logoPath")
                teams.add(
                    TeamEntity(
                        id = o.getLong("id"),
                        name = o.getString("name"),
                        shortCode = o.getString("shortCode"),
                        isHomeTeam = o.getBoolean("isHomeTeam"),
                        logoPath = oldLogo?.let { restoredPathMap[it] ?: it },
                        createdAt = o.getLong("createdAt")
                    )
                )
            }

            val players = mutableListOf<PlayerEntity>()
            val playersArr = root.getJSONArray("players")
            for (i in 0 until playersArr.length()) {
                val o = playersArr.getJSONObject(i)
                val oldPhoto = o.optStrOrNull("photoPath")
                players.add(
                    PlayerEntity(
                        id = o.getLong("id"),
                        teamId = o.getLong("teamId"),
                        fullName = o.getString("fullName"),
                        jerseyNumber = o.getInt("jerseyNumber"),
                        role = o.getString("role"),
                        photoPath = oldPhoto?.let { restoredPathMap[it] ?: it },
                        isActive = o.getBoolean("isActive"),
                        createdAt = o.getLong("createdAt")
                    )
                )
            }

            val matches = mutableListOf<MatchEntity>()
            val matchesArr = root.getJSONArray("matches")
            for (i in 0 until matchesArr.length()) {
                val o = matchesArr.getJSONObject(i)
                matches.add(
                    MatchEntity(
                        id = o.getLong("id"),
                        team1Id = o.getLong("team1Id"),
                        team2Id = o.getLong("team2Id"),
                        tournamentName = o.getString("tournamentName"),
                        matchStage = o.getString("matchStage"),
                        venue = o.getString("venue"),
                        matchType = o.getString("matchType"),
                        totalOvers = o.getInt("totalOvers"),
                        tossWinnerTeamId = o.getLong("tossWinnerTeamId"),
                        tossDecision = o.getString("tossDecision"),
                        battingFirstTeamId = o.getLong("battingFirstTeamId"),
                        bowlingFirstTeamId = o.getLong("bowlingFirstTeamId"),
                        currentInnings = o.getInt("currentInnings"),
                        status = o.getString("status"),
                        resultSummary = o.getString("resultSummary"),
                        winnerTeamId = o.optLongOrNull("winnerTeamId"),
                        isSecondInningsDirectSetup = o.optBoolean("isSecondInningsDirectSetup", false),
                        createdAt = o.getLong("createdAt"),
                        updatedAt = o.getLong("updatedAt")
                    )
                )
            }

            val xiList = mutableListOf<MatchPlayingXiEntity>()
            val xiArr = root.getJSONArray("playingXi")
            for (i in 0 until xiArr.length()) {
                val o = xiArr.getJSONObject(i)
                xiList.add(
                    MatchPlayingXiEntity(
                        id = o.getLong("id"),
                        matchId = o.getLong("matchId"),
                        teamId = o.getLong("teamId"),
                        playerId = o.getLong("playerId"),
                        battingOrder = o.getInt("battingOrder")
                    )
                )
            }

            val inningsList = mutableListOf<InningsEntity>()
            val innArr = root.getJSONArray("innings")
            for (i in 0 until innArr.length()) {
                val o = innArr.getJSONObject(i)
                inningsList.add(
                    InningsEntity(
                        id = o.getLong("id"),
                        matchId = o.getLong("matchId"),
                        inningsNumber = o.getInt("inningsNumber"),
                        battingTeamId = o.getLong("battingTeamId"),
                        bowlingTeamId = o.getLong("bowlingTeamId"),
                        totalRuns = o.getInt("totalRuns"),
                        wickets = o.getInt("wickets"),
                        legalBalls = o.getInt("legalBalls"),
                        extrasWide = o.getInt("extrasWide"),
                        extrasNoBall = o.getInt("extrasNoBall"),
                        extrasBye = o.getInt("extrasBye"),
                        extrasLegBye = o.getInt("extrasLegBye"),
                        targetRuns = o.optIntOrNull("targetRuns"),
                        startingRuns = o.optInt("startingRuns", 0),
                        startingWickets = o.optInt("startingWickets", 0),
                        startingLegalBalls = o.optInt("startingLegalBalls", 0),
                        strikerPlayerId = o.optLongOrNull("strikerPlayerId"),
                        nonStrikerPlayerId = o.optLongOrNull("nonStrikerPlayerId"),
                        currentBowlerId = o.optLongOrNull("currentBowlerId"),
                        isCompleted = o.getBoolean("isCompleted")
                    )
                )
            }

            val eventsList = mutableListOf<BallEventEntity>()
            val evArr = root.getJSONArray("ballEvents")
            for (i in 0 until evArr.length()) {
                val o = evArr.getJSONObject(i)
                eventsList.add(
                    BallEventEntity(
                        id = o.getLong("id"),
                        inningsId = o.getLong("inningsId"),
                        sequenceNumber = o.getInt("sequenceNumber"),
                        overNumber = o.getInt("overNumber"),
                        ballInOver = o.getInt("ballInOver"),
                        strikerId = o.getLong("strikerId"),
                        nonStrikerId = o.getLong("nonStrikerId"),
                        bowlerId = o.getLong("bowlerId"),
                        runsBat = o.getInt("runsBat"),
                        extraType = o.getString("extraType"),
                        extraRuns = o.getInt("extraRuns"),
                        isLegalDelivery = o.getBoolean("isLegalDelivery"),
                        isWicket = o.getBoolean("isWicket"),
                        dismissalType = o.optStrOrNull("dismissalType"),
                        dismissedPlayerId = o.optLongOrNull("dismissedPlayerId"),
                        fielderId = o.optLongOrNull("fielderId"),
                        newBatsmanId = o.optLongOrNull("newBatsmanId"),
                        prevStrikerId = o.optLongOrNull("prevStrikerId"),
                        prevNonStrikerId = o.optLongOrNull("prevNonStrikerId"),
                        prevBowlerId = o.optLongOrNull("prevBowlerId"),
                        prevTotalRuns = o.getInt("prevTotalRuns"),
                        prevWickets = o.getInt("prevWickets"),
                        prevLegalBalls = o.getInt("prevLegalBalls"),
                        prevExtrasWide = o.getInt("prevExtrasWide"),
                        prevExtrasNoBall = o.getInt("prevExtrasNoBall"),
                        prevExtrasBye = o.getInt("prevExtrasBye"),
                        prevExtrasLegBye = o.getInt("prevExtrasLegBye"),
                        timestamp = o.getLong("timestamp")
                    )
                )
            }

            database.withTransaction {
                database.matchDao().deleteAllMatches()
                database.playerDao().deleteAllPlayers()
                database.teamDao().deleteAllTeams()

                database.teamDao().insertAllTeams(teams)
                database.playerDao().insertAllPlayers(players)
                database.matchDao().insertAllMatches(matches)
                database.matchDao().insertPlayingXiList(xiList)
                database.matchDao().insertAllInnings(inningsList)
                database.matchDao().insertAllBallEvents(eventsList)
            }

            Result.success("Restored ${teams.size} teams, ${players.size} players, and ${matches.size} matches.")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
