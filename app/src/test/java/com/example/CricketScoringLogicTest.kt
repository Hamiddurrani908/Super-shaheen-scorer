package com.example

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.ScorerPreferences
import com.example.data.local.entity.PlayerEntity
import com.example.data.local.entity.TeamEntity
import com.example.data.model.DismissalType
import com.example.data.model.ExtraType
import com.example.data.repository.CricketRepository
import com.example.data.repository.ScorecardCalculator
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CricketScoringLogicTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: CricketRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = CricketRepository(database, ScorerPreferences(context))
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun scoringEngine_handlesLegalIllegalDeliveries_strikeRotation_undo_and_matchResult() = runBlocking {
        val shaheenId = database.teamDao().insertTeam(
            TeamEntity(name = "SUPER SHAHEEN", shortCode = "SS", isHomeTeam = true)
        )
        val oppId = database.teamDao().insertTeam(
            TeamEntity(name = "Rival XI", shortCode = "RIV", isHomeTeam = false)
        )

        val s1 = database.playerDao().insertPlayer(PlayerEntity(teamId = shaheenId, fullName = "Opener One", jerseyNumber = 1, role = "BATSMAN"))
        val s2 = database.playerDao().insertPlayer(PlayerEntity(teamId = shaheenId, fullName = "Opener Two", jerseyNumber = 2, role = "BATSMAN"))
        val s3 = database.playerDao().insertPlayer(PlayerEntity(teamId = shaheenId, fullName = "Batter Three", jerseyNumber = 3, role = "BATSMAN"))

        val b1 = database.playerDao().insertPlayer(PlayerEntity(teamId = oppId, fullName = "Rival Bowler 1", jerseyNumber = 10, role = "BOWLER"))
        val b2 = database.playerDao().insertPlayer(PlayerEntity(teamId = oppId, fullName = "Rival Bowler 2", jerseyNumber = 11, role = "BOWLER"))

        val matchId = repository.createFirstInningsMatch(
            team1Id = shaheenId,
            team2Id = oppId,
            tournamentName = "Test Cup",
            matchStage = "Final",
            venue = "Home Ground",
            matchType = "T10",
            totalOvers = 2,
            tossWinnerTeamId = shaheenId,
            tossDecision = "BAT",
            battingTeamId = shaheenId,
            bowlingTeamId = oppId,
            battingXiIds = listOf(s1, s2, s3),
            bowlingXiIds = listOf(b1, b2),
            strikerId = s1,
            nonStrikerId = s2,
            bowlerId = b1
        )

        val inn1 = database.matchDao().getInningsForMatch(matchId).first()

        // Ball 1: 1 run -> strike rotates to s2
        repository.recordBall(matchId, inn1.id, runsBat = 1, ExtraType.NONE, 0, false)
        var updated = database.matchDao().getInningsById(inn1.id)!!
        assertEquals(1, updated.totalRuns)
        assertEquals(1, updated.legalBalls)
        assertEquals(s2, updated.strikerPlayerId)

        // Illegal ball: Wide (+1) -> legalBalls stays 1, totalRuns = 2, striker stays s2
        repository.recordBall(matchId, inn1.id, runsBat = 0, ExtraType.WIDE, 1, false)
        updated = database.matchDao().getInningsById(inn1.id)!!
        assertEquals(2, updated.totalRuns)
        assertEquals(1, updated.legalBalls)
        assertEquals(1, updated.extrasWide)
        assertEquals(s2, updated.strikerPlayerId)

        // Illegal ball: No Ball + 4 off bat -> totalRuns = 7, legalBalls stays 1, striker stays s2
        repository.recordBall(matchId, inn1.id, runsBat = 4, ExtraType.NO_BALL, 1, false)
        updated = database.matchDao().getInningsById(inn1.id)!!
        assertEquals(7, updated.totalRuns)
        assertEquals(1, updated.legalBalls)
        assertEquals(1, updated.extrasNoBall)

        // Undo No Ball -> restores exact score=2, extrasNoBall=0, legalBalls=1
        assertTrue(repository.undoLastBall(matchId, inn1.id))
        updated = database.matchDao().getInningsById(inn1.id)!!
        assertEquals(2, updated.totalRuns)
        assertEquals(1, updated.legalBalls)
        assertEquals(0, updated.extrasNoBall)

        // Complete the remaining 5 legal deliveries of over 1 (0, 4, 0, 2, 0)
        repository.recordBall(matchId, inn1.id, 0, ExtraType.NONE, 0, false) // ball 2
        repository.recordBall(matchId, inn1.id, 4, ExtraType.NONE, 0, false) // ball 3
        repository.recordBall(matchId, inn1.id, 0, ExtraType.NONE, 0, false) // ball 4
        repository.recordBall(matchId, inn1.id, 2, ExtraType.NONE, 0, false) // ball 5
        val endOverRes = repository.recordBall(matchId, inn1.id, 0, ExtraType.NONE, 0, false) // ball 6
        assertTrue(endOverRes.overCompleted)

        // After even runs on ball 6 + over end, strike swapped from s2 -> s1
        updated = database.matchDao().getInningsById(inn1.id)!!
        assertEquals(6, updated.legalBalls)
        assertEquals(s1, updated.strikerPlayerId)

        // Wicket on first ball of over 2
        repository.changeBowler(inn1.id, b2)
        val wicketRes = repository.recordBall(
            matchId, inn1.id, 0, ExtraType.NONE, 0,
            isWicket = true,
            dismissalType = DismissalType.BOWLED,
            dismissedPlayerId = s1
        )
        assertTrue(wicketRes.wicketFallenNeedsBatter)
        repository.selectNextBatsman(inn1.id, s3)

        // Check Scorecard calculations
        val events = database.matchDao().getBallEventsForInnings(inn1.id)
        val allPlayers = database.playerDao().getAllPlayers().associateBy { it.id }
        val xi = database.matchDao().getPlayingXiForTeam(matchId, shaheenId)
        val match = database.matchDao().getMatchById(matchId)!!
        updated = database.matchDao().getInningsById(inn1.id)!!

        val sc = ScorecardCalculator.buildInningsScorecard(
            match = match,
            innings = updated,
            battingTeam = database.teamDao().getTeamById(shaheenId),
            bowlingTeam = database.teamDao().getTeamById(oppId),
            allPlayersMap = allPlayers,
            playingXiForBattingTeam = xi,
            events = events
        )
        assertEquals(8, sc.totalRuns)
        assertEquals(1, sc.wickets)
        assertEquals(1, sc.fallOfWickets.size)
        assertFalse(sc.battingRows.isEmpty())
    }
}
