package com.example.data.repository

import com.example.data.local.entity.BallEventEntity
import com.example.data.local.entity.InningsEntity
import com.example.data.local.entity.MatchEntity
import com.example.data.local.entity.MatchPlayingXiEntity
import com.example.data.local.entity.PlayerEntity
import com.example.data.local.entity.TeamEntity
import com.example.data.model.BattingRow
import com.example.data.model.BowlingRow
import com.example.data.model.DismissalType
import com.example.data.model.ExtraType
import com.example.data.model.FallOfWicket
import com.example.data.model.InningsScorecard
import com.example.data.model.PartnershipSummary
import com.example.data.model.PlayerCareerStats
import com.example.data.model.PlayerRole

object ScorecardCalculator {

    fun buildInningsScorecard(
        match: MatchEntity,
        innings: InningsEntity,
        battingTeam: TeamEntity?,
        bowlingTeam: TeamEntity?,
        allPlayersMap: Map<Long, PlayerEntity>,
        playingXiForBattingTeam: List<MatchPlayingXiEntity>,
        events: List<BallEventEntity>
    ): InningsScorecard {
        val sortedEvents = events.sortedBy { it.sequenceNumber }

        // Determine batting appearance order from events + active crease + XI
        val battingOrderIds = LinkedHashSet<Long>()
        sortedEvents.forEach { ev ->
            if (ev.strikerId > 0) battingOrderIds.add(ev.strikerId)
            if (ev.nonStrikerId > 0) battingOrderIds.add(ev.nonStrikerId)
            if (ev.isWicket && ev.dismissedPlayerId != null && ev.dismissedPlayerId > 0) {
                battingOrderIds.add(ev.dismissedPlayerId)
            }
            if (ev.newBatsmanId != null && ev.newBatsmanId > 0) {
                battingOrderIds.add(ev.newBatsmanId)
            }
        }
        innings.strikerPlayerId?.takeIf { it > 0 }?.let { battingOrderIds.add(it) }
        innings.nonStrikerPlayerId?.takeIf { it > 0 }?.let { battingOrderIds.add(it) }

        val runsMap = mutableMapOf<Long, Int>()
        val ballsMap = mutableMapOf<Long, Int>()
        val foursMap = mutableMapOf<Long, Int>()
        val sixesMap = mutableMapOf<Long, Int>()
        val outMap = mutableMapOf<Long, Boolean>()
        val dismissalMap = mutableMapOf<Long, String>()

        sortedEvents.forEach { ev ->
            val extra = ExtraType.fromString(ev.extraType)
            val sId = ev.strikerId
            if (sId > 0) {
                runsMap[sId] = (runsMap[sId] ?: 0) + ev.runsBat
                if (extra != ExtraType.WIDE) {
                    ballsMap[sId] = (ballsMap[sId] ?: 0) + 1
                }
                if (ev.runsBat == 4) foursMap[sId] = (foursMap[sId] ?: 0) + 1
                if (ev.runsBat == 6) sixesMap[sId] = (sixesMap[sId] ?: 0) + 1
            }
            if (ev.isWicket) {
                val outId = ev.dismissedPlayerId ?: ev.strikerId
                val dType = DismissalType.fromString(ev.dismissalType ?: "CAUGHT")
                val bowlerName = allPlayersMap[ev.bowlerId]?.fullName ?: "Bowler"
                val fielderName = ev.fielderId?.let { allPlayersMap[it]?.fullName }
                val text = formatDismissal(dType, bowlerName, fielderName)
                if (dType != DismissalType.RETIRED_HURT) {
                    outMap[outId] = true
                }
                dismissalMap[outId] = text
            }
        }

        val battingRows = battingOrderIds.map { pid ->
            val player = allPlayersMap[pid]
            val isOut = outMap[pid] == true
            val isStriker = innings.strikerPlayerId == pid && !innings.isCompleted && !isOut
            val isNonStriker = innings.nonStrikerPlayerId == pid && !innings.isCompleted && !isOut
            BattingRow(
                playerId = pid,
                playerName = player?.fullName ?: "Player #$pid",
                jerseyNumber = player?.jerseyNumber ?: 0,
                role = PlayerRole.fromString(player?.role ?: "BATSMAN"),
                runs = runsMap[pid] ?: 0,
                balls = ballsMap[pid] ?: 0,
                fours = foursMap[pid] ?: 0,
                sixes = sixesMap[pid] ?: 0,
                isOut = isOut,
                dismissalText = dismissalMap[pid] ?: if (isOut) "out" else "not out",
                isStriker = isStriker,
                isNonStriker = isNonStriker
            )
        }

        val didNotBatNames = playingXiForBattingTeam
            .sortedBy { it.battingOrder }
            .map { it.playerId }
            .filter { it !in battingOrderIds }
            .mapNotNull { allPlayersMap[it]?.fullName }

        // Bowling figures
        val bowlerOrderIds = LinkedHashSet<Long>()
        sortedEvents.forEach { if (it.bowlerId > 0) bowlerOrderIds.add(it.bowlerId) }
        innings.currentBowlerId?.takeIf { it > 0 }?.let { bowlerOrderIds.add(it) }

        val bLegalBalls = mutableMapOf<Long, Int>()
        val bRuns = mutableMapOf<Long, Int>()
        val bWickets = mutableMapOf<Long, Int>()
        val bWides = mutableMapOf<Long, Int>()
        val bNoBalls = mutableMapOf<Long, Int>()
        // Per-over tracking for maidens: Pair(bowlerId, overNumber) -> Pair(legalBallsInOver, runsConcededInOver)
        val overSummary = mutableMapOf<Pair<Long, Int>, Pair<Int, Int>>()

        sortedEvents.forEach { ev ->
            val bId = ev.bowlerId
            if (bId <= 0) return@forEach
            val extra = ExtraType.fromString(ev.extraType)
            if (ev.isLegalDelivery) {
                bLegalBalls[bId] = (bLegalBalls[bId] ?: 0) + 1
            }
            val bowlerChargedRuns = ev.runsBat + when (extra) {
                ExtraType.WIDE, ExtraType.NO_BALL -> ev.extraRuns
                else -> 0
            }
            bRuns[bId] = (bRuns[bId] ?: 0) + bowlerChargedRuns
            if (extra == ExtraType.WIDE) {
                bWides[bId] = (bWides[bId] ?: 0) + ev.extraRuns
            }
            if (extra == ExtraType.NO_BALL) {
                bNoBalls[bId] = (bNoBalls[bId] ?: 0) + 1
            }
            if (ev.isWicket) {
                val dType = DismissalType.fromString(ev.dismissalType ?: "CAUGHT")
                if (dType.creditsBowler) {
                    bWickets[bId] = (bWickets[bId] ?: 0) + 1
                }
            }
            val key = bId to ev.overNumber
            val prev = overSummary[key] ?: (0 to 0)
            overSummary[key] = (prev.first + if (ev.isLegalDelivery) 1 else 0) to (prev.second + bowlerChargedRuns)
        }

        val bMaidens = mutableMapOf<Long, Int>()
        overSummary.forEach { (key, stats) ->
            if (stats.first >= 6 && stats.second == 0) {
                bMaidens[key.first] = (bMaidens[key.first] ?: 0) + 1
            }
        }

        val bowlingRows = bowlerOrderIds.map { bId ->
            val player = allPlayersMap[bId]
            BowlingRow(
                playerId = bId,
                playerName = player?.fullName ?: "Bowler #$bId",
                jerseyNumber = player?.jerseyNumber ?: 0,
                legalBalls = bLegalBalls[bId] ?: 0,
                maidens = bMaidens[bId] ?: 0,
                runsConceded = bRuns[bId] ?: 0,
                wickets = bWickets[bId] ?: 0,
                wides = bWides[bId] ?: 0,
                noBalls = bNoBalls[bId] ?: 0,
                isCurrentBowler = !innings.isCompleted && innings.currentBowlerId == bId
            )
        }

        // Fall of wickets & Partnerships
        val fowList = mutableListOf<FallOfWicket>()
        val partnerships = mutableListOf<PartnershipSummary>()

        var runningScore = innings.startingRuns
        var runningWickets = innings.startingWickets
        var runningLegalBalls = innings.startingLegalBalls

        var partnerRuns = 0
        var partnerBalls = 0
        var partnerWicketNo = innings.startingWickets + 1
        var currentPairIds: Pair<Long, Long>? = null

        sortedEvents.forEach { ev ->
            if (currentPairIds == null && ev.strikerId > 0 && ev.nonStrikerId > 0) {
                currentPairIds = ev.strikerId to ev.nonStrikerId
            }
            val totalBallRuns = ev.runsBat + ev.extraRuns
            runningScore += totalBallRuns
            if (ev.isLegalDelivery) {
                runningLegalBalls += 1
            }
            partnerRuns += totalBallRuns
            if (ExtraType.fromString(ev.extraType) != ExtraType.WIDE) {
                partnerBalls += 1
            }

            if (ev.isWicket) {
                val outId = ev.dismissedPlayerId ?: ev.strikerId
                val dType = DismissalType.fromString(ev.dismissalType ?: "CAUGHT")
                if (dType != DismissalType.RETIRED_HURT) {
                    runningWickets += 1
                    fowList.add(
                        FallOfWicket(
                            wicketNumber = runningWickets,
                            scoreAtFall = runningScore,
                            oversFormatted = "${runningLegalBalls / 6}.${runningLegalBalls % 6}",
                            batsmanName = allPlayersMap[outId]?.fullName ?: "Batter",
                            dismissalText = dismissalMap[outId] ?: dType.label
                        )
                    )
                }
                val p1 = currentPairIds?.first ?: ev.strikerId
                val p2 = currentPairIds?.second ?: ev.nonStrikerId
                partnerships.add(
                    PartnershipSummary(
                        wicketNumber = partnerWicketNo,
                        batsman1Name = allPlayersMap[p1]?.fullName ?: "Batter 1",
                        batsman2Name = allPlayersMap[p2]?.fullName ?: "Batter 2",
                        runs = partnerRuns,
                        balls = partnerBalls,
                        isActive = false
                    )
                )
                partnerWicketNo += 1
                partnerRuns = 0
                partnerBalls = 0
                val survivorId = if (outId == ev.strikerId) ev.nonStrikerId else ev.strikerId
                val incoming = ev.newBatsmanId ?: 0L
                currentPairIds = if (incoming > 0 && survivorId > 0) {
                    survivorId to incoming
                } else null
            }
        }

        if (!innings.isCompleted && (innings.strikerPlayerId != null || innings.nonStrikerPlayerId != null)) {
            val sId = innings.strikerPlayerId ?: currentPairIds?.first ?: 0L
            val nsId = innings.nonStrikerPlayerId ?: currentPairIds?.second ?: 0L
            if (sId > 0 || nsId > 0) {
                partnerships.add(
                    PartnershipSummary(
                        wicketNumber = partnerWicketNo,
                        batsman1Name = allPlayersMap[sId]?.fullName ?: "Striker",
                        batsman2Name = allPlayersMap[nsId]?.fullName ?: "Non-Striker",
                        runs = partnerRuns,
                        balls = partnerBalls,
                        isActive = true
                    )
                )
            }
        } else if (partnerRuns > 0 || partnerBalls > 0) {
            val sId = currentPairIds?.first ?: innings.strikerPlayerId ?: 0L
            val nsId = currentPairIds?.second ?: innings.nonStrikerPlayerId ?: 0L
            if (sId > 0 && nsId > 0) {
                partnerships.add(
                    PartnershipSummary(
                        wicketNumber = partnerWicketNo,
                        batsman1Name = allPlayersMap[sId]?.fullName ?: "Batter 1",
                        batsman2Name = allPlayersMap[nsId]?.fullName ?: "Batter 2",
                        runs = partnerRuns,
                        balls = partnerBalls,
                        isActive = false
                    )
                )
            }
        }

        val recentBalls = sortedEvents.takeLast(12).map { formatBallChip(it) }

        return InningsScorecard(
            inningsId = innings.id,
            inningsNumber = innings.inningsNumber,
            battingTeamName = battingTeam?.name ?: "Batting Team",
            battingTeamId = innings.battingTeamId,
            battingTeamIsHome = battingTeam?.isHomeTeam ?: false,
            battingTeamLogoPath = battingTeam?.logoPath,
            bowlingTeamName = bowlingTeam?.name ?: "Bowling Team",
            totalRuns = innings.totalRuns,
            wickets = innings.wickets,
            legalBalls = innings.legalBalls,
            maxOvers = match.totalOvers,
            extrasWide = innings.extrasWide,
            extrasNoBall = innings.extrasNoBall,
            extrasBye = innings.extrasBye,
            extrasLegBye = innings.extrasLegBye,
            targetRuns = innings.targetRuns,
            isCompleted = innings.isCompleted,
            battingRows = battingRows,
            didNotBatNames = didNotBatNames,
            bowlingRows = bowlingRows,
            fallOfWickets = fowList,
            partnerships = partnerships,
            recentBalls = recentBalls
        )
    }

    fun formatDismissal(type: DismissalType, bowlerName: String, fielderName: String?): String {
        val f = fielderName?.takeIf { it.isNotBlank() } ?: "Fielder"
        return when (type) {
            DismissalType.BOWLED -> "b $bowlerName"
            DismissalType.CAUGHT -> "c $f b $bowlerName"
            DismissalType.LBW -> "lbw b $bowlerName"
            DismissalType.RUN_OUT -> "run out ($f)"
            DismissalType.STUMPED -> "st $f b $bowlerName"
            DismissalType.HIT_WICKET -> "hit wicket b $bowlerName"
            DismissalType.RETIRED_HURT -> "retired hurt"
        }
    }

    fun formatBallChip(ev: BallEventEntity): String {
        val extra = ExtraType.fromString(ev.extraType)
        if (ev.isWicket) {
            return if (ev.runsBat > 0) "W+${ev.runsBat}" else "W"
        }
        return when (extra) {
            ExtraType.WIDE -> if (ev.extraRuns > 1) "Wd+${ev.extraRuns - 1}" else "Wd"
            ExtraType.NO_BALL -> {
                val extraOffBat = ev.runsBat + (ev.extraRuns - 1).coerceAtLeast(0)
                if (extraOffBat > 0) "NB+$extraOffBat" else "NB"
            }
            ExtraType.BYE -> "B${ev.extraRuns}"
            ExtraType.LEG_BYE -> "LB${ev.extraRuns}"
            ExtraType.NONE -> ev.runsBat.toString()
        }
    }

    fun computeCareerStats(
        teams: List<TeamEntity>,
        players: List<PlayerEntity>,
        matches: List<MatchEntity>,
        playingXi: List<MatchPlayingXiEntity>,
        inningsList: List<InningsEntity>,
        ballEvents: List<BallEventEntity>
    ): List<PlayerCareerStats> {
        val teamsMap = teams.associateBy { it.id }
        val completedMatchIds = matches.filter { it.status == "COMPLETED" }.map { it.id }.toSet()
        val completedInnings = inningsList.filter { it.matchId in completedMatchIds || it.isCompleted }
        val inningsById = completedInnings.associateBy { it.id }
        val eventsByInnings = ballEvents.filter { it.inningsId in inningsById }.groupBy { it.inningsId }

        val xiByMatch = playingXi.filter { it.matchId in completedMatchIds }.groupBy { it.playerId }

        return players.map { player ->
            val team = teamsMap[player.teamId]
            val pId = player.id

            // Matches played = distinct completed matches where player was in XI or appeared in ball events
            val matchIdsFromXi = xiByMatch[pId]?.map { it.matchId }?.toSet() ?: emptySet()
            val matchIdsFromEvents = mutableSetOf<Long>()

            var inningsBatted = 0
            var totalRuns = 0
            var highestScore = 0
            var highestScoreNotOut = false
            var notOuts = 0
            var ballsFaced = 0
            var fours = 0
            var sixes = 0

            var bowlingBalls = 0
            var runsConceded = 0
            var wickets = 0
            var maidens = 0
            var bestBowlingWickets = 0
            var bestBowlingRuns = Int.MAX_VALUE

            completedInnings.forEach { inn ->
                val evs = eventsByInnings[inn.id].orEmpty()
                val battedInInn = evs.any {
                    it.strikerId == pId || it.nonStrikerId == pId ||
                        it.dismissedPlayerId == pId || it.newBatsmanId == pId
                } || (inn.strikerPlayerId == pId || inn.nonStrikerPlayerId == pId)

                if (battedInInn) {
                    matchIdsFromEvents.add(inn.matchId)
                    inningsBatted += 1
                    var innRuns = 0
                    var innBalls = 0
                    var innOut = false
                    evs.forEach { ev ->
                        val extra = ExtraType.fromString(ev.extraType)
                        if (ev.strikerId == pId) {
                            innRuns += ev.runsBat
                            if (extra != ExtraType.WIDE) innBalls += 1
                            if (ev.runsBat == 4) fours += 1
                            if (ev.runsBat == 6) sixes += 1
                        }
                        if (ev.isWicket && (ev.dismissedPlayerId ?: ev.strikerId) == pId) {
                            val dType = DismissalType.fromString(ev.dismissalType ?: "CAUGHT")
                            if (dType != DismissalType.RETIRED_HURT) {
                                innOut = true
                            }
                        }
                    }
                    totalRuns += innRuns
                    ballsFaced += innBalls
                    if (!innOut) notOuts += 1

                    if (innRuns > highestScore || (innRuns == highestScore && !innOut && !highestScoreNotOut)) {
                        highestScore = innRuns
                        highestScoreNotOut = !innOut
                    }
                }

                val bowledEvents = evs.filter { it.bowlerId == pId }
                if (bowledEvents.isNotEmpty()) {
                    matchIdsFromEvents.add(inn.matchId)
                    var innBowlingBalls = 0
                    var innRunsConceded = 0
                    var innWickets = 0
                    val overMap = mutableMapOf<Int, Pair<Int, Int>>()

                    bowledEvents.forEach { ev ->
                        val extra = ExtraType.fromString(ev.extraType)
                        if (ev.isLegalDelivery) innBowlingBalls += 1
                        val charged = ev.runsBat + if (extra == ExtraType.WIDE || extra == ExtraType.NO_BALL) ev.extraRuns else 0
                        innRunsConceded += charged
                        if (ev.isWicket && DismissalType.fromString(ev.dismissalType ?: "CAUGHT").creditsBowler) {
                            innWickets += 1
                        }
                        val prev = overMap[ev.overNumber] ?: (0 to 0)
                        overMap[ev.overNumber] = (prev.first + if (ev.isLegalDelivery) 1 else 0) to (prev.second + charged)
                    }
                    overMap.values.forEach { (legal, runs) ->
                        if (legal >= 6 && runs == 0) maidens += 1
                    }
                    bowlingBalls += innBowlingBalls
                    runsConceded += innRunsConceded
                    wickets += innWickets

                    if (innWickets > bestBowlingWickets || (innWickets == bestBowlingWickets && innWickets > 0 && innRunsConceded < bestBowlingRuns)) {
                        bestBowlingWickets = innWickets
                        bestBowlingRuns = innRunsConceded
                    }
                }
            }

            val totalMatches = (matchIdsFromXi + matchIdsFromEvents).size
            PlayerCareerStats(
                playerId = pId,
                playerName = player.fullName,
                jerseyNumber = player.jerseyNumber,
                role = PlayerRole.fromString(player.role),
                photoPath = player.photoPath,
                teamId = player.teamId,
                teamName = team?.name ?: "Team",
                isSuperShaheen = team?.isHomeTeam == true,
                matchesPlayed = totalMatches,
                inningsBatted = inningsBatted,
                totalRuns = totalRuns,
                highestScore = highestScore,
                highestScoreNotOut = highestScoreNotOut,
                notOuts = notOuts,
                ballsFaced = ballsFaced,
                fours = fours,
                sixes = sixes,
                bowlingBalls = bowlingBalls,
                runsConceded = runsConceded,
                wickets = wickets,
                maidens = maidens,
                bestBowlingWickets = bestBowlingWickets,
                bestBowlingRuns = if (bestBowlingRuns == Int.MAX_VALUE) 0 else bestBowlingRuns
            )
        }
    }
}
