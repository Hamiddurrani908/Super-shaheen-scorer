package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "teams")
data class TeamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val shortCode: String,
    val isHomeTeam: Boolean = false,
    val logoPath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "players",
    foreignKeys = [
        ForeignKey(
            entity = TeamEntity::class,
            parentColumns = ["id"],
            childColumns = ["teamId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("teamId")]
)
data class PlayerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val teamId: Long,
    val fullName: String,
    val jerseyNumber: Int,
    val role: String,
    val photoPath: String? = null,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val team1Id: Long,
    val team2Id: Long,
    val tournamentName: String,
    val matchStage: String,
    val venue: String,
    val matchType: String,
    val totalOvers: Int,
    val tossWinnerTeamId: Long,
    val tossDecision: String, // "BAT" or "BOWL"
    val battingFirstTeamId: Long,
    val bowlingFirstTeamId: Long,
    val currentInnings: Int = 1,
    val status: String = "IN_PROGRESS", // "IN_PROGRESS" or "COMPLETED"
    val resultSummary: String = "",
    val winnerTeamId: Long? = null,
    val isSecondInningsDirectSetup: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "match_playing_xi",
    foreignKeys = [
        ForeignKey(
            entity = MatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["matchId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("matchId"), Index("teamId"), Index("playerId")]
)
data class MatchPlayingXiEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchId: Long,
    val teamId: Long,
    val playerId: Long,
    val battingOrder: Int
)

@Entity(
    tableName = "innings",
    foreignKeys = [
        ForeignKey(
            entity = MatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["matchId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("matchId")]
)
data class InningsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchId: Long,
    val inningsNumber: Int, // 1 or 2
    val battingTeamId: Long,
    val bowlingTeamId: Long,
    val totalRuns: Int = 0,
    val wickets: Int = 0,
    val legalBalls: Int = 0,
    val extrasWide: Int = 0,
    val extrasNoBall: Int = 0,
    val extrasBye: Int = 0,
    val extrasLegBye: Int = 0,
    val targetRuns: Int? = null,
    val startingRuns: Int = 0,
    val startingWickets: Int = 0,
    val startingLegalBalls: Int = 0,
    val strikerPlayerId: Long? = null,
    val nonStrikerPlayerId: Long? = null,
    val currentBowlerId: Long? = null,
    val isCompleted: Boolean = false
)

@Entity(
    tableName = "ball_events",
    foreignKeys = [
        ForeignKey(
            entity = InningsEntity::class,
            parentColumns = ["id"],
            childColumns = ["inningsId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("inningsId"), Index("sequenceNumber")]
)
data class BallEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val inningsId: Long,
    val sequenceNumber: Int,
    val overNumber: Int,
    val ballInOver: Int,
    val strikerId: Long,
    val nonStrikerId: Long,
    val bowlerId: Long,
    val runsBat: Int = 0,
    val extraType: String = "NONE",
    val extraRuns: Int = 0,
    val isLegalDelivery: Boolean = true,
    val isWicket: Boolean = false,
    val dismissalType: String? = null,
    val dismissedPlayerId: Long? = null,
    val fielderId: Long? = null,
    val newBatsmanId: Long? = null,
    // Exact pre-ball state snapshot for deterministic Undo Last Ball
    val prevStrikerId: Long? = null,
    val prevNonStrikerId: Long? = null,
    val prevBowlerId: Long? = null,
    val prevTotalRuns: Int = 0,
    val prevWickets: Int = 0,
    val prevLegalBalls: Int = 0,
    val prevExtrasWide: Int = 0,
    val prevExtrasNoBall: Int = 0,
    val prevExtrasBye: Int = 0,
    val prevExtrasLegBye: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)
