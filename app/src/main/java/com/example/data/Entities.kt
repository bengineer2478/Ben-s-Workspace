package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_patterns")
data class FavoritePattern(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val inhale: Int,
    val hold: Int,
    val exhale: Int
)

@Entity(tableName = "breathing_sessions")
data class BreathingSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Int,
    val inhale: Int,
    val hold: Int,
    val exhale: Int,
    val roundsCompleted: Int
)
