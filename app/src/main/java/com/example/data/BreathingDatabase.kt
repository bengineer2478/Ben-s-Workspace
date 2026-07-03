package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [FavoritePattern::class, BreathingSession::class], version = 1, exportSchema = false)
abstract class BreathingDatabase : RoomDatabase() {
    abstract fun breathingDao(): BreathingDao

    companion object {
        @Volatile
        private var INSTANCE: BreathingDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): BreathingDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BreathingDatabase::class.java,
                    "breathing_database"
                )
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Seed default custom patterns
                        INSTANCE?.let { database ->
                            scope.launch(Dispatchers.IO) {
                                val dao = database.breathingDao()
                                dao.insertFavoritePattern(FavoritePattern(name = "4-7-8 Relax", inhale = 4, hold = 7, exhale = 8))
                                dao.insertFavoritePattern(FavoritePattern(name = "Equal Box", inhale = 4, hold = 4, exhale = 4))
                                dao.insertFavoritePattern(FavoritePattern(name = "Deep Calm", inhale = 6, hold = 2, exhale = 8))
                            }
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
