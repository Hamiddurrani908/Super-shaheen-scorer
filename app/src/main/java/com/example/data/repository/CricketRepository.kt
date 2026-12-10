package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.local.ScorerPreferences
import com.example.data.local.entity.BallEventEntity
import com.example.data.local.entity.InningsEntity
import com.example.data.local.entity.MatchEntity
import com.example.data.local.entity.MatchPlayingXiEntity
import com.example.data.local.entity.PlayerEntity
import com.example.data.local.entity.TeamEntity
import com.example.data.model.DismissalType
import com.example.data.model.ExtraType
import com.example.data.model.PlayerCareerStats
import com.example.data.model.PlayerRole
import com.example.data.model.ScorerSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class MatchBundle(
    val match: MatchEntity,
    val team1: TeamEntity?,
    val team2: TeamEntity?,
    val innings: List<InningsEntity>,
    val playingXi: List<MatchPlayingXiEntity>,
    val ballEvents: List<BallEventEntity>,
    val playersMap: Map<Long, PlayerEntity>
)

class CricketRepository(
    val database: AppDatabase,
    val preferences: ScorerPreferences
) {
    private val teamDao = database.teamDao()
    private val playerDao = database.playerDao()
    private val matchDao = database.matchDao()

    val settingsFlow: Flow<ScorerSettings> = preferences.settingsFlow
    val allTeamsFlow: Flow<List<TeamEntity>> = teamDao.observeAllTeams()
    val allActivePlayersFlow: Flow<List<PlayerEntity>> = playerDao.observeAllActivePlayers()
    val allMatchesFlow: Flow<List<MatchEntity>> = matchDao.observeAllMatches()
    val inProgressMatchesFlow: Flow<List<MatchEntity>> = matchDao.observeInProgressMatches()

    fun observePlayersByTeam(teamId: Long): Flow<List<PlayerEntity>> =
        playerDao.observeActivePlayersByTeam(teamId)

    fun observeMatchBundle(matchId: Long): Flow<MatchBundle?> = combine(
        matchDao.observeMatchById(matchId),
        teamDao.observeAllTeams(),
        matchDao.observeInningsForMatch(matchId),
        matchDao.observePlayingXiForMatch(matchId),
        matchDao.observeBallEventsForMatch(matchId),
        playerDao.observeAllPlayersIncludingArchived()
    ) { values ->
        val match = values[0] as MatchEntity? ?: return@combine null
        @Suppress("UNCHECKED_CAST")
        val teams = values[1] as List<TeamEntity>
        @Suppress("UNCHECKED_CAST")
        val innings = values[2] as List<InningsEntity>
        @Suppress("UNCHECKED_CAST")
        val xi = values[3] as List<MatchPlayingXiEntity>
        @Suppress("UNCHECKED_CAST")
        val events = values[4] as List<BallEventEntity>
        @Suppress("UNCHECKED_CAST")
        val players = values[5] as List<PlayerEntity>

        val teamsMap = teams.associateBy { it.id }
        MatchBundle(
            match = match,
            team1 = teamsMap[match.team1Id],
            team2 = teamsMap[match.team2Id],
            innings = innings.sortedBy { it.inningsNumber },
            playingXi = xi,
            ballEvents = events,
            playersMap = players.associateBy { it.id }
        )
    }

    val careerStatsFlow: Flow<List<PlayerCareerStats>> = combine(
        teamDao.observeAllTeams(),
        playerDao.observeAllPlayersIncludingArchived(),
        matchDao.observeAllMatches(),
        matchDao.observeAllInnings(),
        matchDao.observeAllBallEvents()
    ) { teams, players, matches, innings, events ->
        val xi = matchDao.getAllPlayingXi()
        ScorecardCalculator.computeCareerStats(
            teams = teams,
            players = players.filter { it.isActive },
            matches = matches,
            playingXi = xi,
            inningsList = innings,
            ballEvents = events
        )
    }

    suspend fun getHomeTeam(): TeamEntity {
        return teamDao.getHomeTeam() ?: run {
            AppDatabase.seedInitialSquad(database)
            teamDao.getHomeTeam()!!
        }
    }

    suspend fun addOpponentTeam(name: String, shortCode: String, logoPath: String?): Long {
        val code = shortCode.trim().uppercase().ifBlank {
            name.trim().split(" ").filter { it.isNotBlank() }.take(3)
                .joinToString("") { it.first().uppercase() }.ifBlank { "OPP" }
        }
        return teamDao.insertTeam(
            TeamEntity(
                name = name.trim(),
                shortCode = code,
                isHomeTeam = false,
                logoPath = logoPath
            )
        )
    }

    suspend fun updateOpponentTeam(team: TeamEntity) {
        if (!team.isHomeTeam) {
            teamDao.updateTeam(team)
        }
    }

    suspend fun deleteOpponentTeam(teamId: Long) {
        teamDao.deleteOpponentTeam(teamId)
    }

    suspend fun addPlayer(
        teamId: Long,
        fullName: String,
        jerseyNumber: Int,
        role: PlayerRole,
        photoPath: String?
    ): Long {
        return playerDao.insertPlayer(
            PlayerEntity(
                teamId = teamId,
                fullName = fullName.trim(),
                jerseyNumber = jerseyNumber,
                role = role.name,
                photoPath = photoPath,
                isActive = true
            )
        )
    }

    suspend fun addPlayerAndEnrollInMatch(
        matchId: Long,
        teamId: Long,
        fullName: String,
        jerseyNumber: Int,
        role: PlayerRole,
        photoPath: String? = null
    ): Long = database.withTransaction {
        val newPlayerId = playerDao.insertPlayer(
            PlayerEntity(
                teamId = teamId,
                fullName = fullName.trim(),
                jerseyNumber = jerseyNumber,
                role = role.name,
                photoPath = photoPath,
                isActive = true
            )
        )
        val currentXi = matchDao.getPlayingXiForTeam(matchId, teamId)
        matchDao.insertPlayingXi(
            MatchPlayingXiEntity(
                matchId = matchId,
                teamId = teamId,
                playerId = newPlayerId,
                battingOrder = (currentXi.maxOfOrNull { it.battingOrder } ?: 0) + 1
            )
        )
        newPlayerId
    }

    suspend fun updatePlayer(player: PlayerEntity) {
        playerDao.updatePlayer(player)
    }

    suspend fun replacePlayer(
        oldPlayer: PlayerEntity,
        newName: String,
        newJersey: Int,
        newRole: PlayerRole,
        newPhotoPath: String?
    ): Long = database.withTransaction {
        // Archive old player so historical scorecards remain intact, then add replacement
        playerDao.archivePlayer(oldPlayer.id)
        playerDao.insertPlayer(
            PlayerEntity(
                teamId = oldPlayer.teamId,
                fullName = newName.trim(),
                jerseyNumber = newJersey,
                role = newRole.name,
                photoPath = newPhotoPath,
                isActive = true
            )
        )
    }

    suspend fun deletePlayer(playerId: Long) {
        // Soft-archive if player appears in any historical match, otherwise hard delete
        val allEvents = matchDao.getAllBallEvents()
        val usedInHistory = allEvents.any {
            it.strikerId == playerId || it.nonStrikerId == playerId ||
                it.bowlerId == playerId || it.dismissedPlayerId == playerId ||
                it.fielderId == playerId
        }
        if (usedInHistory) {
            playerDao.archivePlayer(playerId)
        } else {
            playerDao.deletePlayerById(playerId)
        }
    }

    suspend fun saveTeamPlayingXi(matchId: Long, teamId: Long, orderedPlayerIds: List<Long>) {
        database.withTransaction {
            matchDao.clearPlayingXiForTeam(matchId, teamId)
            matchDao.insertPlayingXiList(
                orderedPlayerIds.mapIndexed { index, playerId ->
                    MatchPlayingXiEntity(
                        matchId = matchId,
                        teamId = teamId,
                        playerId = playerId,
                        battingOrder = index + 1
                    )
                }
            )
        }
    }

    suspend fun createFirstInningsMatch(
        team1Id: Long,
        team2Id: Long,
        tournamentName: String,
        matchStage: String,
        venue: String,
        matchType: String,
        totalOvers: Int,
        tossWinnerTeamId: Long,
        tossDecision: String,
        battingTeamId: Long,
        bowlingTeamId: Long,
        battingXiIds: List<Long>,
        bowlingXiIds: List<Long>,
        strikerId: Long,
        nonStrikerId: Long,
        bowlerId: Long
    ): Long = database.withTransaction {
        val now = System.currentTimeMillis()
        val matchId = matchDao.insertMatch(
            MatchEntity(
                team1Id = team1Id,
                team2Id = team2Id,
                tournamentName = tournamentName.ifBlank { "Club Series" },
                matchStage = matchStage.ifBlank { "League Match" },
                venue = venue.ifBlank { "Home Ground" },
                matchType = matchType,
                totalOvers = totalOvers,
                tossWinnerTeamId = tossWinnerTeamId,
                tossDecision = tossDecision,
                battingFirstTeamId = battingTeamId,
                bowlingFirstTeamId = bowlingTeamId,
                currentInnings = 1,
                status = "IN_PROGRESS",
                isSecondInningsDirectSetup = false,
                createdAt = now,
                updatedAt = now
            )
        )
        val xiList = buildList {
            battingXiIds.forEachIndexed { idx, pid ->
                add(MatchPlayingXiEntity(matchId = matchId, teamId = battingTeamId, playerId = pid, battingOrder = idx + 1))
            }
            bowlingXiIds.forEachIndexed { idx, pid ->
                add(MatchPlayingXiEntity(matchId = matchId, teamId = bowlingTeamId, playerId = pid, battingOrder = idx + 1))
            }
        }
        matchDao.insertPlayingXiList(xiList)
        matchDao.insertInnings(
            InningsEntity(
                matchId = matchId,
                inningsNumber = 1,
                battingTeamId = battingTeamId,
                bowlingTeamId = bowlingTeamId,
                strikerPlayerId = strikerId,
                nonStrikerPlayerId = nonStrikerId,
                currentBowlerId = bowlerId
            )
        )
        matchId
    }

    suspend fun createSecondInningsDirectMatch(
        battingTeamId: Long,
        bowlingTeamId: Long,
        tournamentName: String,
        matchStage: String,
        venue: String,
        matchType: String,
        totalOvers: Int,
        targetRuns: Int,
        startingScore: Int,
        startingWickets: Int,
        completedOvers: Int,
        completedBalls: Int,
        battingXiIds: List<Long>,
        bowlingXiIds: List<Long>,
        strikerId: Long,
        nonStrikerId: Long,
        bowlerId: Long
    ): Long = database.withTransaction {
        val now = System.currentTimeMillis()
        val legalBalls = completedOvers * 6 + completedBalls.coerceIn(0, 5)
        val matchId = matchDao.insertMatch(
            MatchEntity(
                team1Id = bowlingTeamId,
                team2Id = battingTeamId,
                tournamentName = tournamentName.ifBlank { "Club Series" },
                matchStage = matchStage.ifBlank { "2nd Innings Chase" },
                venue = venue.ifBlank { "Home Ground" },
                matchType = matchType,
                totalOvers = totalOvers,
                tossWinnerTeamId = bowlingTeamId,
                tossDecision = "BAT",
                battingFirstTeamId = bowlingTeamId,
                bowlingFirstTeamId = battingTeamId,
                currentInnings = 2,
                status = "IN_PROGRESS",
                isSecondInningsDirectSetup = true,
                createdAt = now,
                updatedAt = now
            )
        )
        val xiList = buildList {
            battingXiIds.forEachIndexed { idx, pid ->
                add(MatchPlayingXiEntity(matchId = matchId, teamId = battingTeamId, playerId = pid, battingOrder = idx + 1))
            }
            bowlingXiIds.forEachIndexed { idx, pid ->
                add(MatchPlayingXiEntity(matchId = matchId, teamId = bowlingTeamId, playerId = pid, battingOrder = idx + 1))
            }
        }
        matchDao.insertPlayingXiList(xiList)
        // Insert summary-only Innings 1 placeholder representing the target - 1
        matchDao.insertInnings(
            InningsEntity(
                matchId = matchId,
                inningsNumber = 1,
                battingTeamId = bowlingTeamId,
                bowlingTeamId = battingTeamId,
                totalRuns = (targetRuns - 1).coerceAtLeast(0),
                wickets = 0,
                legalBalls = totalOvers * 6,
                isCompleted = true
            )
        )
        // Insert live Innings 2
        matchDao.insertInnings(
            InningsEntity(
                matchId = matchId,
                inningsNumber = 2,
                battingTeamId = battingTeamId,
                bowlingTeamId = bowlingTeamId,
                totalRuns = startingScore,
                wickets = startingWickets,
                legalBalls = legalBalls,
                targetRuns = targetRuns,
                startingRuns = startingScore,
                startingWickets = startingWickets,
                startingLegalBalls = legalBalls,
                strikerPlayerId = strikerId,
                nonStrikerPlayerId = nonStrikerId,
                currentBowlerId = bowlerId,
                isCompleted = false
            )
        )
        matchId
    }

    suspend fun startSecondInningsAfterFirst(
        matchId: Long,
        strikerId: Long,
        nonStrikerId: Long,
        bowlerId: Long,
        manualTargetOverride: Int? = null
    ) = database.withTransaction {
        val match = matchDao.getMatchById(matchId) ?: return@withTransaction
        val inningsList = matchDao.getInningsForMatch(matchId)
        val firstInnings = inningsList.firstOrNull { it.inningsNumber == 1 } ?: return@withTransaction
        val target = manualTargetOverride ?: (firstInnings.totalRuns + 1)

        if (!firstInnings.isCompleted) {
            matchDao.updateInnings(firstInnings.copy(isCompleted = true))
        }

        val existingSecond = inningsList.firstOrNull { it.inningsNumber == 2 }
        if (existingSecond == null) {
            matchDao.insertInnings(
                InningsEntity(
                    matchId = matchId,
                    inningsNumber = 2,
                    battingTeamId = firstInnings.bowlingTeamId,
                    bowlingTeamId = firstInnings.battingTeamId,
                    targetRuns = target,
                    strikerPlayerId = strikerId,
                    nonStrikerPlayerId = nonStrikerId,
                    currentBowlerId = bowlerId
                )
            )
        }
        matchDao.updateMatch(
            match.copy(
                currentInnings = 2,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    data class BallResult(
        val overCompleted: Boolean = false,
        val wicketFallenNeedsBatter: Boolean = false,
        val inningsCompleted: Boolean = false,
        val matchCompleted: Boolean = false
    )

    suspend fun recordBall(
        matchId: Long,
        inningsId: Long,
        runsBat: Int,
        extraType: ExtraType,
        extraRuns: Int,
        isWicket: Boolean,
        dismissalType: DismissalType? = null,
        dismissedPlayerId: Long? = null,
        fielderId: Long? = null
    ): BallResult = database.withTransaction {
        val match = matchDao.getMatchById(matchId) ?: return@withTransaction BallResult()
        val innings = matchDao.getInningsById(inningsId) ?: return@withTransaction BallResult()
        if (innings.isCompleted) return@withTransaction BallResult(inningsCompleted = true)

        val strikerId = innings.strikerPlayerId ?: return@withTransaction BallResult()
        val nonStrikerId = innings.nonStrikerPlayerId ?: return@withTransaction BallResult()
        val bowlerId = innings.currentBowlerId ?: return@withTransaction BallResult()

        val lastEvent = matchDao.getLastBallEvent(inningsId)
        val seq = (lastEvent?.sequenceNumber ?: 0) + 1
        val currentOver = innings.legalBalls / 6
        val currentBallInOver = innings.legalBalls % 6

        val isLegalDelivery = extraType != ExtraType.WIDE && extraType != ExtraType.NO_BALL

        val newLegalBalls = innings.legalBalls + if (isLegalDelivery) 1 else 0
        val newTotalRuns = innings.totalRuns + runsBat + extraRuns

        val newWides = innings.extrasWide + if (extraType == ExtraType.WIDE) extraRuns else 0
        val newNoBalls = innings.extrasNoBall + if (extraType == ExtraType.NO_BALL) extraRuns else 0
        val newByes = innings.extrasBye + if (extraType == ExtraType.BYE) extraRuns else 0
        val newLegByes = innings.extrasLegBye + if (extraType == ExtraType.LEG_BYE) extraRuns else 0

        val wicketCounts = isWicket && dismissalType != DismissalType.RETIRED_HURT
        val newWickets = innings.wickets + if (wicketCounts) 1 else 0

        // Calculate strike rotation on runs taken
        val runningRuns = when (extraType) {
            ExtraType.NONE -> runsBat
            ExtraType.WIDE -> (extraRuns - 1).coerceAtLeast(0) // running runs taken beyond wide penalty
            ExtraType.NO_BALL -> runsBat + (extraRuns - 1).coerceAtLeast(0)
            ExtraType.BYE, ExtraType.LEG_BYE -> extraRuns
        }

        var nextStriker: Long? = strikerId
        var nextNonStriker: Long? = nonStrikerId
        if (runningRuns % 2 == 1) {
            val tmp = nextStriker
            nextStriker = nextNonStriker
            nextNonStriker = tmp
        }

        val overCompleted = isLegalDelivery && (newLegalBalls % 6 == 0)
        if (overCompleted) {
            val tmp = nextStriker
            nextStriker = nextNonStriker
            nextNonStriker = tmp
        }

        val actualDismissedId = if (isWicket) (dismissedPlayerId ?: strikerId) else null
        if (isWicket && actualDismissedId != null) {
            if (actualDismissedId == nextStriker) {
                nextStriker = null
            } else if (actualDismissedId == nextNonStriker) {
                nextNonStriker = null
            }
        }

        // Determine max wickets (10 for XI, or squadSize - 1 if smaller)
        val battingXiSize = matchDao.getPlayingXiForTeam(matchId, innings.battingTeamId).size
        val maxWickets = (if (battingXiSize >= 2) battingXiSize - 1 else 10).coerceAtMost(10)

        val maxLegalBalls = match.totalOvers * 6
        val targetReached = innings.targetRuns != null && newTotalRuns >= innings.targetRuns
        val allOut = newWickets >= maxWickets
        val oversFinished = newLegalBalls >= maxLegalBalls
        val inningsFinished = targetReached || allOut || oversFinished

        val event = BallEventEntity(
            inningsId = inningsId,
            sequenceNumber = seq,
            overNumber = currentOver,
            ballInOver = if (isLegalDelivery) currentBallInOver + 1 else currentBallInOver,
            strikerId = strikerId,
            nonStrikerId = nonStrikerId,
            bowlerId = bowlerId,
            runsBat = runsBat,
            extraType = extraType.name,
            extraRuns = extraRuns,
            isLegalDelivery = isLegalDelivery,
            isWicket = isWicket,
            dismissalType = if (isWicket) dismissalType?.name else null,
            dismissedPlayerId = actualDismissedId,
            fielderId = if (isWicket) fielderId else null,
            newBatsmanId = null,
            prevStrikerId = innings.strikerPlayerId,
            prevNonStrikerId = innings.nonStrikerPlayerId,
            prevBowlerId = innings.currentBowlerId,
            prevTotalRuns = innings.totalRuns,
            prevWickets = innings.wickets,
            prevLegalBalls = innings.legalBalls,
            prevExtrasWide = innings.extrasWide,
            prevExtrasNoBall = innings.extrasNoBall,
            prevExtrasBye = innings.extrasBye,
            prevExtrasLegBye = innings.extrasLegBye
        )
        matchDao.insertBallEvent(event)

        val updatedInnings = innings.copy(
            totalRuns = newTotalRuns,
            wickets = newWickets,
            legalBalls = newLegalBalls,
            extrasWide = newWides,
            extrasNoBall = newNoBalls,
            extrasBye = newByes,
            extrasLegBye = newLegByes,
            strikerPlayerId = nextStriker,
            nonStrikerPlayerId = nextNonStriker,
            isCompleted = inningsFinished
        )
        matchDao.updateInnings(updatedInnings)

        var matchCompleted = false
        if (inningsFinished && innings.inningsNumber == 2) {
            finalizeMatchResult(match, updatedInnings)
            matchCompleted = true
        } else {
            matchDao.updateMatch(match.copy(updatedAt = System.currentTimeMillis()))
        }

        BallResult(
            overCompleted = overCompleted && !inningsFinished,
            wicketFallenNeedsBatter = isWicket && !inningsFinished,
            inningsCompleted = inningsFinished,
            matchCompleted = matchCompleted
        )
    }

    private suspend fun finalizeMatchResult(match: MatchEntity, secondInnings: InningsEntity) {
        val teamsMap = teamDao.getAllTeams().associateBy { it.id }
        val battingTeamName = teamsMap[secondInnings.battingTeamId]?.name ?: "Chasing Team"
        val bowlingTeamName = teamsMap[secondInnings.bowlingTeamId]?.name ?: "Defending Team"

        val target = secondInnings.targetRuns ?: 0
        val firstInningsScore = (target - 1).coerceAtLeast(0)

        val battingXiSize = matchDao.getPlayingXiForTeam(match.id, secondInnings.battingTeamId).size
        val maxWickets = (if (battingXiSize >= 2) battingXiSize - 1 else 10).coerceAtMost(10)

        val (winnerId, resultText) = when {
            secondInnings.totalRuns >= target && target > 0 -> {
                val wicketsInHand = (maxWickets - secondInnings.wickets).coerceAtLeast(1)
                secondInnings.battingTeamId to "$battingTeamName won by $wicketsInHand wicket${if (wicketsInHand > 1) "s" else ""}"
            }
            secondInnings.totalRuns == firstInningsScore -> {
                null to "Match Tied"
            }
            else -> {
                val margin = (firstInningsScore - secondInnings.totalRuns).coerceAtLeast(1)
                secondInnings.bowlingTeamId to "$bowlingTeamName won by $margin run${if (margin > 1) "s" else ""}"
            }
        }

        matchDao.updateMatch(
            match.copy(
                status = "COMPLETED",
                winnerTeamId = winnerId,
                resultSummary = resultText,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun undoLastBall(matchId: Long, inningsId: Long): Boolean = database.withTransaction {
        val lastEvent = matchDao.getLastBallEvent(inningsId) ?: return@withTransaction false
        val innings = matchDao.getInningsById(inningsId) ?: return@withTransaction false
        val match = matchDao.getMatchById(matchId) ?: return@withTransaction false

        matchDao.deleteBallEventById(lastEvent.id)
        matchDao.updateInnings(
            innings.copy(
                totalRuns = lastEvent.prevTotalRuns,
                wickets = lastEvent.prevWickets,
                legalBalls = lastEvent.prevLegalBalls,
                extrasWide = lastEvent.prevExtrasWide,
                extrasNoBall = lastEvent.prevExtrasNoBall,
                extrasBye = lastEvent.prevExtrasBye,
                extrasLegBye = lastEvent.prevExtrasLegBye,
                strikerPlayerId = lastEvent.prevStrikerId,
                nonStrikerPlayerId = lastEvent.prevNonStrikerId,
                currentBowlerId = lastEvent.prevBowlerId,
                isCompleted = false
            )
        )
        matchDao.updateMatch(
            match.copy(
                status = "IN_PROGRESS",
                winnerTeamId = null,
                resultSummary = "",
                updatedAt = System.currentTimeMillis()
            )
        )
        true
    }

    suspend fun selectNextBatsman(inningsId: Long, newBatsmanId: Long) = database.withTransaction {
        val innings = matchDao.getInningsById(inningsId) ?: return@withTransaction
        val updated = if (innings.strikerPlayerId == null) {
            innings.copy(strikerPlayerId = newBatsmanId)
        } else {
            innings.copy(nonStrikerPlayerId = newBatsmanId)
        }
        matchDao.updateInnings(updated)
        val lastEvent = matchDao.getLastBallEvent(inningsId)
        if (lastEvent != null && lastEvent.isWicket && lastEvent.newBatsmanId == null) {
            matchDao.insertBallEvent(lastEvent.copy(newBatsmanId = newBatsmanId))
        }
    }

    suspend fun changeBowler(inningsId: Long, newBowlerId: Long) = database.withTransaction {
        val innings = matchDao.getInningsById(inningsId) ?: return@withTransaction
        matchDao.updateInnings(innings.copy(currentBowlerId = newBowlerId))
    }

    suspend fun swapStrike(inningsId: Long) = database.withTransaction {
        val innings = matchDao.getInningsById(inningsId) ?: return@withTransaction
        matchDao.updateInnings(
            innings.copy(
                strikerPlayerId = innings.nonStrikerPlayerId,
                nonStrikerPlayerId = innings.strikerPlayerId
            )
        )
    }

    suspend fun endInningsManually(matchId: Long, inningsId: Long) = database.withTransaction {
        val match = matchDao.getMatchById(matchId) ?: return@withTransaction
        val innings = matchDao.getInningsById(inningsId) ?: return@withTransaction
        val completed = innings.copy(isCompleted = true)
        matchDao.updateInnings(completed)
        if (innings.inningsNumber == 2) {
            finalizeMatchResult(match, completed)
        } else {
            matchDao.updateMatch(match.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun deleteMatch(matchId: Long) {
        matchDao.deleteMatchById(matchId)
    }
}
