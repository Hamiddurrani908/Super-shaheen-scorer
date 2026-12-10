package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.MatchDao
import com.example.data.local.dao.PlayerDao
import com.example.data.local.dao.TeamDao
import com.example.data.local.entity.BallEventEntity
import com.example.data.local.entity.InningsEntity
import com.example.data.local.entity.MatchEntity
import com.example.data.local.entity.MatchPlayingXiEntity
import com.example.data.local.entity.PlayerEntity
import com.example.data.local.entity.TeamEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        TeamEntity::class,
        PlayerEntity::class,
        MatchEntity::class,
        MatchPlayingXiEntity::class,
        InningsEntity::class,
        BallEventEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun teamDao(): TeamDao
    abstract fun playerDao(): PlayerDao
    abstract fun matchDao(): MatchDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "super_shaheen_scorer.db"
                )
                    .addCallback(SeedCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class SeedCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        seedInitialSquad(database)
                    }
                }
            }
        }

        suspend fun seedInitialSquad(database: AppDatabase) {
            val teamDao = database.teamDao()
            val playerDao = database.playerDao()
            if (teamDao.getHomeTeam() != null) return

            val homeTeamId = teamDao.insertTeam(
                TeamEntity(
                    name = "SUPER SHAHEEN",
                    shortCode = "SS",
                    isHomeTeam = true
                )
            )

            // Seed 15 initial permanent squad slots for SUPER SHAHEEN (all editable/replaceable)
            val initialPlayers = listOf(
                PlayerEntity(teamId = homeTeamId, fullName = "Shaheen Opener 1", jerseyNumber = 1, role = "BATSMAN"),
                PlayerEntity(teamId = homeTeamId, fullName = "Shaheen Opener 2", jerseyNumber = 7, role = "WICKETKEEPER"),
                PlayerEntity(teamId = homeTeamId, fullName = "Shaheen Batter 3", jerseyNumber = 18, role = "BATSMAN"),
                PlayerEntity(teamId = homeTeamId, fullName = "Shaheen Batter 4", jerseyNumber = 45, role = "BATSMAN"),
                PlayerEntity(teamId = homeTeamId, fullName = "Shaheen Batter 5", jerseyNumber = 56, role = "BATSMAN"),
                PlayerEntity(teamId = homeTeamId, fullName = "Shaheen All-Rounder 6", jerseyNumber = 12, role = "ALL_ROUNDER"),
                PlayerEntity(teamId = homeTeamId, fullName = "Shaheen All-Rounder 7", jerseyNumber = 33, role = "ALL_ROUNDER"),
                PlayerEntity(teamId = homeTeamId, fullName = "Shaheen All-Rounder 8", jerseyNumber = 93, role = "ALL_ROUNDER"),
                PlayerEntity(teamId = homeTeamId, fullName = "Shaheen Bowler 9", jerseyNumber = 10, role = "BOWLER"),
                PlayerEntity(teamId = homeTeamId, fullName = "Shaheen Bowler 10", jerseyNumber = 19, role = "BOWLER"),
                PlayerEntity(teamId = homeTeamId, fullName = "Shaheen Bowler 11", jerseyNumber = 99, role = "BOWLER"),
                PlayerEntity(teamId = homeTeamId, fullName = "Shaheen Squad 12", jerseyNumber = 14, role = "BATSMAN"),
                PlayerEntity(teamId = homeTeamId, fullName = "Shaheen Squad 13", jerseyNumber = 21, role = "ALL_ROUNDER"),
                PlayerEntity(teamId = homeTeamId, fullName = "Shaheen Squad 14", jerseyNumber = 27, role = "BOWLER"),
                PlayerEntity(teamId = homeTeamId, fullName = "Shaheen Squad 15", jerseyNumber = 77, role = "WICKETKEEPER")
            )
            playerDao.insertAllPlayers(initialPlayers)
        }
    }
}
