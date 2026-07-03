package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BreathingDao {
    // Favorite Patterns
    @Query("SELECT * FROM favorite_patterns ORDER BY id DESC")
    fun getAllFavoritePatterns(): Flow<List<FavoritePattern>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoritePattern(pattern: FavoritePattern)

    @Delete
    suspend fun deleteFavoritePattern(pattern: FavoritePattern)

    // Breathing Sessions
    @Query("SELECT * FROM breathing_sessions ORDER BY timestamp DESC")
    fun getAllSessions(): Flow<List<BreathingSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: BreathingSession)

    @Query("DELETE FROM breathing_sessions")
    suspend fun clearAllSessions()
}
