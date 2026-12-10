package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.BallEventEntity
import com.example.data.local.entity.InningsEntity
import com.example.data.local.entity.MatchEntity
import com.example.data.local.entity.MatchPlayingXiEntity
import com.example.data.local.entity.PlayerEntity
import com.example.data.local.entity.TeamEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TeamDao {
    @Query("SELECT * FROM teams ORDER BY isHomeTeam DESC, name ASC")
    fun observeAllTeams(): Flow<List<TeamEntity>>

    @Query("SELECT * FROM teams ORDER BY isHomeTeam DESC, name ASC")
    suspend fun getAllTeams(): List<TeamEntity>

    @Query("SELECT * FROM teams WHERE id = :teamId")
    suspend fun getTeamById(teamId: Long): TeamEntity?

    @Query("SELECT * FROM teams WHERE isHomeTeam = 1 LIMIT 1")
    suspend fun getHomeTeam(): TeamEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeam(team: TeamEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTeams(teams: List<TeamEntity>)

    @Update
    suspend fun updateTeam(team: TeamEntity)

    @Query("DELETE FROM teams WHERE id = :teamId AND isHomeTeam = 0")
    suspend fun deleteOpponentTeam(teamId: Long)

    @Query("DELETE FROM teams")
    suspend fun deleteAllTeams()
}

@Dao
interface PlayerDao {
    @Query("SELECT * FROM players WHERE teamId = :teamId AND isActive = 1 ORDER BY jerseyNumber ASC, fullName ASC")
    fun observeActivePlayersByTeam(teamId: Long): Flow<List<PlayerEntity>>

    @Query("SELECT * FROM players WHERE isActive = 1 ORDER BY teamId ASC, jerseyNumber ASC, fullName ASC")
    fun observeAllActivePlayers(): Flow<List<PlayerEntity>>

    @Query("SELECT * FROM players")
    fun observeAllPlayersIncludingArchived(): Flow<List<PlayerEntity>>

    @Query("SELECT * FROM players")
    suspend fun getAllPlayers(): List<PlayerEntity>

    @Query("SELECT * FROM players WHERE teamId = :teamId AND isActive = 1 ORDER BY jerseyNumber ASC, fullName ASC")
    suspend fun getActivePlayersByTeam(teamId: Long): List<PlayerEntity>

    @Query("SELECT * FROM players WHERE id = :playerId")
    suspend fun getPlayerById(playerId: Long): PlayerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayer(player: PlayerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllPlayers(players: List<PlayerEntity>)

    @Update
    suspend fun updatePlayer(player: PlayerEntity)

    @Query("UPDATE players SET isActive = 0 WHERE id = :playerId")
    suspend fun archivePlayer(playerId: Long)

    @Query("DELETE FROM players WHERE id = :playerId")
    suspend fun deletePlayerById(playerId: Long)

    @Query("DELETE FROM players")
    suspend fun deleteAllPlayers()
}

@Dao
interface MatchDao {
    @Query("SELECT * FROM matches ORDER BY updatedAt DESC")
    fun observeAllMatches(): Flow<List<MatchEntity>>

    @Query("SELECT * FROM matches WHERE status = 'IN_PROGRESS' ORDER BY updatedAt DESC")
    fun observeInProgressMatches(): Flow<List<MatchEntity>>

    @Query("SELECT * FROM matches WHERE id = :matchId")
    fun observeMatchById(matchId: Long): Flow<MatchEntity?>

    @Query("SELECT * FROM matches WHERE id = :matchId")
    suspend fun getMatchById(matchId: Long): MatchEntity?

    @Query("SELECT * FROM matches ORDER BY updatedAt DESC")
    suspend fun getAllMatches(): List<MatchEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: MatchEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllMatches(matches: List<MatchEntity>)

    @Update
    suspend fun updateMatch(match: MatchEntity)

    @Query("DELETE FROM matches WHERE id = :matchId")
    suspend fun deleteMatchById(matchId: Long)

    @Query("DELETE FROM matches")
    suspend fun deleteAllMatches()

    // Playing XI
    @Query("SELECT * FROM match_playing_xi WHERE matchId = :matchId ORDER BY battingOrder ASC")
    fun observePlayingXiForMatch(matchId: Long): Flow<List<MatchPlayingXiEntity>>

    @Query("SELECT * FROM match_playing_xi WHERE matchId = :matchId AND teamId = :teamId ORDER BY battingOrder ASC")
    suspend fun getPlayingXiForTeam(matchId: Long, teamId: Long): List<MatchPlayingXiEntity>

    @Query("SELECT * FROM match_playing_xi")
    suspend fun getAllPlayingXi(): List<MatchPlayingXiEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayingXiList(items: List<MatchPlayingXiEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayingXi(item: MatchPlayingXiEntity): Long

    @Query("DELETE FROM match_playing_xi WHERE matchId = :matchId AND teamId = :teamId")
    suspend fun clearPlayingXiForTeam(matchId: Long, teamId: Long)

    // Innings
    @Query("SELECT * FROM innings WHERE matchId = :matchId ORDER BY inningsNumber ASC")
    fun observeInningsForMatch(matchId: Long): Flow<List<InningsEntity>>

    @Query("SELECT * FROM innings WHERE matchId = :matchId ORDER BY inningsNumber ASC")
    suspend fun getInningsForMatch(matchId: Long): List<InningsEntity>

    @Query("SELECT * FROM innings WHERE id = :inningsId")
    suspend fun getInningsById(inningsId: Long): InningsEntity?

    @Query("SELECT * FROM innings")
    fun observeAllInnings(): Flow<List<InningsEntity>>

    @Query("SELECT * FROM innings")
    suspend fun getAllInnings(): List<InningsEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInnings(innings: InningsEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllInnings(inningsList: List<InningsEntity>)

    @Update
    suspend fun updateInnings(innings: InningsEntity)

    // Ball Events
    @Query("SELECT * FROM ball_events WHERE inningsId = :inningsId ORDER BY sequenceNumber ASC")
    fun observeBallEventsForInnings(inningsId: Long): Flow<List<BallEventEntity>>

    @Query("SELECT * FROM ball_events WHERE inningsId IN (SELECT id FROM innings WHERE matchId = :matchId) ORDER BY inningsId ASC, sequenceNumber ASC")
    fun observeBallEventsForMatch(matchId: Long): Flow<List<BallEventEntity>>

    @Query("SELECT * FROM ball_events WHERE inningsId = :inningsId ORDER BY sequenceNumber ASC")
    suspend fun getBallEventsForInnings(inningsId: Long): List<BallEventEntity>

    @Query("SELECT * FROM ball_events")
    fun observeAllBallEvents(): Flow<List<BallEventEntity>>

    @Query("SELECT * FROM ball_events")
    suspend fun getAllBallEvents(): List<BallEventEntity>

    @Query("SELECT * FROM ball_events WHERE inningsId = :inningsId ORDER BY sequenceNumber DESC LIMIT 1")
    suspend fun getLastBallEvent(inningsId: Long): BallEventEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBallEvent(event: BallEventEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllBallEvents(events: List<BallEventEntity>)

    @Query("DELETE FROM ball_events WHERE id = :eventId")
    suspend fun deleteBallEventById(eventId: Long)
}
