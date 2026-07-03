package com.example.data

import kotlinx.coroutines.flow.Flow

class BreathingRepository(private val dao: BreathingDao) {
    val favoritePatterns: Flow<List<FavoritePattern>> = dao.getAllFavoritePatterns()
    val allSessions: Flow<List<BreathingSession>> = dao.getAllSessions()

    suspend fun insertFavorite(pattern: FavoritePattern) {
        dao.insertFavoritePattern(pattern)
    }

    suspend fun deleteFavorite(pattern: FavoritePattern) {
        dao.deleteFavoritePattern(pattern)
    }

    suspend fun insertSession(session: BreathingSession) {
        dao.insertSession(session)
    }

    suspend fun clearSessions() {
        dao.clearAllSessions()
    }
}
