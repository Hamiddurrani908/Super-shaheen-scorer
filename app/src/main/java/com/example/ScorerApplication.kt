package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.local.LocalMediaManager
import com.example.data.local.ScorerPreferences
import com.example.data.repository.CricketRepository

class ScorerApplication : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val preferences by lazy { ScorerPreferences(this) }
    val mediaManager by lazy { LocalMediaManager(this) }
    val repository by lazy { CricketRepository(database, preferences) }
}
