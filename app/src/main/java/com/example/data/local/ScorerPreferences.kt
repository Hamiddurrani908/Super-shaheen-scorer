package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ScorerSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "scorer_settings")

class ScorerPreferences(private val context: Context) {

    private object Keys {
        val DEFAULT_OVERS = intPreferencesKey("default_overs")
        val WIDE_RUNS = intPreferencesKey("wide_runs")
        val NO_BALL_RUNS = intPreferencesKey("no_ball_runs")
        val CONFIRM_UNDO = booleanPreferencesKey("confirm_undo")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val DEFAULT_VENUE = stringPreferencesKey("default_venue")
    }

    val settingsFlow: Flow<ScorerSettings> = context.dataStore.data.map { prefs ->
        ScorerSettings(
            defaultOvers = prefs[Keys.DEFAULT_OVERS] ?: 20,
            wideRuns = prefs[Keys.WIDE_RUNS] ?: 1,
            noBallRuns = prefs[Keys.NO_BALL_RUNS] ?: 1,
            confirmUndo = prefs[Keys.CONFIRM_UNDO] ?: false,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            defaultVenue = prefs[Keys.DEFAULT_VENUE] ?: "Super Shaheen Home Ground"
        )
    }

    suspend fun updateDefaultOvers(overs: Int) {
        context.dataStore.edit { it[Keys.DEFAULT_OVERS] = overs.coerceIn(1, 90) }
    }

    suspend fun updateWideRuns(runs: Int) {
        context.dataStore.edit { it[Keys.WIDE_RUNS] = runs.coerceIn(1, 2) }
    }

    suspend fun updateNoBallRuns(runs: Int) {
        context.dataStore.edit { it[Keys.NO_BALL_RUNS] = runs.coerceIn(1, 2) }
    }

    suspend fun updateConfirmUndo(confirm: Boolean) {
        context.dataStore.edit { it[Keys.CONFIRM_UNDO] = confirm }
    }

    suspend fun updateKeepScreenOn(keepOn: Boolean) {
        context.dataStore.edit { it[Keys.KEEP_SCREEN_ON] = keepOn }
    }

    suspend fun updateDefaultVenue(venue: String) {
        context.dataStore.edit { it[Keys.DEFAULT_VENUE] = venue.trim() }
    }
}
