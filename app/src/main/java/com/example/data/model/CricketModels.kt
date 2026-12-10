package com.example.data.model

import java.util.Locale

enum class PlayerRole(val label: String, val shortLabel: String) {
    BATSMAN("Batsman", "BAT"),
    BOWLER("Bowler", "BWL"),
    ALL_ROUNDER("All-Rounder", "AR"),
    WICKETKEEPER("Wicketkeeper", "WK");

    companion object {
        fun fromString(value: String): PlayerRole =
            entries.firstOrNull { it.name == value || it.label.equals(value, ignoreCase = true) } ?: ALL_ROUNDER
    }
}

enum class MatchStatus(val label: String) {
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed")
}

enum class MatchType(val label: String, val defaultOvers: Int) {
    T10("T10", 10),
    T20("T20", 20),
    ODI("One Day (50)", 50),
    CUSTOM("Custom Overs", 15)
}

enum class ExtraType {
    NONE,
    WIDE,
    NO_BALL,
    BYE,
    LEG_BYE;

    companion object {
        fun fromString(value: String): ExtraType =
            entries.firstOrNull { it.name == value } ?: NONE
    }
}

enum class DismissalType(val label: String, val needsFielder: Boolean, val creditsBowler: Boolean) {
    BOWLED("Bowled", false, true),
    CAUGHT("Caught", true, true),
    LBW("LBW", false, true),
    RUN_OUT("Run Out", true, false),
    STUMPED("Stumped", true, true),
    HIT_WICKET("Hit Wicket", false, true),
    RETIRED_HURT("Retired Hurt", false, false);

    companion object {
        fun fromString(value: String): DismissalType =
            entries.firstOrNull { it.name == value } ?: CAUGHT
    }
}

data class BattingRow(
    val playerId: Long,
    val playerName: String,
    val jerseyNumber: Int,
    val role: PlayerRole,
    val runs: Int,
    val balls: Int,
    val fours: Int,
    val sixes: Int,
    val isOut: Boolean,
    val dismissalText: String,
    val isStriker: Boolean = false,
    val isNonStriker: Boolean = false
) {
    val strikeRate: Double
        get() = if (balls > 0) (runs * 100.0) / balls else 0.0

    val strikeRateFormatted: String
        get() = String.format(Locale.US, "%.1f", strikeRate)
}

data class BowlingRow(
    val playerId: Long,
    val playerName: String,
    val jerseyNumber: Int,
    val legalBalls: Int,
    val maidens: Int,
    val runsConceded: Int,
    val wickets: Int,
    val wides: Int,
    val noBalls: Int,
    val isCurrentBowler: Boolean = false
) {
    val oversFormatted: String
        get() = "${legalBalls / 6}.${legalBalls % 6}"

    val economy: Double
        get() = if (legalBalls > 0) (runsConceded * 6.0) / legalBalls else 0.0

    val economyFormatted: String
        get() = String.format(Locale.US, "%.2f", economy)
}

data class FallOfWicket(
    val wicketNumber: Int,
    val scoreAtFall: Int,
    val oversFormatted: String,
    val batsmanName: String,
    val dismissalText: String
)

data class PartnershipSummary(
    val wicketNumber: Int,
    val batsman1Name: String,
    val batsman2Name: String,
    val runs: Int,
    val balls: Int,
    val isActive: Boolean
)

data class InningsScorecard(
    val inningsId: Long,
    val inningsNumber: Int,
    val battingTeamName: String,
    val battingTeamId: Long,
    val battingTeamIsHome: Boolean,
    val battingTeamLogoPath: String?,
    val bowlingTeamName: String,
    val totalRuns: Int,
    val wickets: Int,
    val legalBalls: Int,
    val maxOvers: Int,
    val extrasWide: Int,
    val extrasNoBall: Int,
    val extrasBye: Int,
    val extrasLegBye: Int,
    val targetRuns: Int?,
    val isCompleted: Boolean,
    val battingRows: List<BattingRow>,
    val didNotBatNames: List<String>,
    val bowlingRows: List<BowlingRow>,
    val fallOfWickets: List<FallOfWicket>,
    val partnerships: List<PartnershipSummary>,
    val recentBalls: List<String>
) {
    val totalExtras: Int
        get() = extrasWide + extrasNoBall + extrasBye + extrasLegBye

    val oversFormatted: String
        get() = "${legalBalls / 6}.${legalBalls % 6}"

    val crrFormatted: String
        get() {
            val crr = if (legalBalls > 0) (totalRuns * 6.0) / legalBalls else 0.0
            return String.format(Locale.US, "%.2f", crr)
        }

    val runsRequired: Int?
        get() = targetRuns?.let { maxOf(0, it - totalRuns) }

    val ballsRemaining: Int
        get() = maxOf(0, maxOvers * 6 - legalBalls)

    val rrrFormatted: String?
        get() {
            val req = runsRequired ?: return null
            if (req == 0) return "0.00"
            val rem = ballsRemaining
            if (rem <= 0) return "-"
            val rrr = (req * 6.0) / rem
            return String.format(Locale.US, "%.2f", rrr)
        }
}

data class PlayerCareerStats(
    val playerId: Long,
    val playerName: String,
    val jerseyNumber: Int,
    val role: PlayerRole,
    val photoPath: String?,
    val teamId: Long,
    val teamName: String,
    val isSuperShaheen: Boolean,
    // Batting
    val matchesPlayed: Int,
    val inningsBatted: Int,
    val totalRuns: Int,
    val highestScore: Int,
    val highestScoreNotOut: Boolean,
    val notOuts: Int,
    val ballsFaced: Int,
    val fours: Int,
    val sixes: Int,
    // Bowling
    val bowlingBalls: Int,
    val runsConceded: Int,
    val wickets: Int,
    val maidens: Int,
    val bestBowlingWickets: Int,
    val bestBowlingRuns: Int
) {
    val battingAverage: Double
        get() {
            val dismissals = inningsBatted - notOuts
            return if (dismissals > 0) totalRuns.toDouble() / dismissals else if (totalRuns > 0) totalRuns.toDouble() else 0.0
        }

    val battingAverageFormatted: String
        get() = String.format(Locale.US, "%.1f", battingAverage)

    val strikeRate: Double
        get() = if (ballsFaced > 0) (totalRuns * 100.0) / ballsFaced else 0.0

    val strikeRateFormatted: String
        get() = String.format(Locale.US, "%.1f", strikeRate)

    val oversBowledFormatted: String
        get() = "${bowlingBalls / 6}.${bowlingBalls % 6}"

    val bowlingAverage: Double
        get() = if (wickets > 0) runsConceded.toDouble() / wickets else 0.0

    val bowlingAverageFormatted: String
        get() = if (wickets > 0) String.format(Locale.US, "%.1f", bowlingAverage) else "-"

    val economyRate: Double
        get() = if (bowlingBalls > 0) (runsConceded * 6.0) / bowlingBalls else 0.0

    val economyFormatted: String
        get() = if (bowlingBalls > 0) String.format(Locale.US, "%.2f", economyRate) else "-"

    val bestBowlingFormatted: String
        get() = if (bestBowlingWickets > 0) "$bestBowlingWickets/$bestBowlingRuns" else "-"

    val highestScoreFormatted: String
        get() = if (inningsBatted == 0) "-" else if (highestScoreNotOut) "${highestScore}*" else "$highestScore"
}

data class ScorerSettings(
    val defaultOvers: Int = 20,
    val wideRuns: Int = 1,
    val noBallRuns: Int = 1,
    val confirmUndo: Boolean = false,
    val keepScreenOn: Boolean = true,
    val defaultVenue: String = "Super Shaheen Home Ground"
)
