package com.kabaddi.arena.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.kabaddi.arena.data.dao.MatchDao
import com.kabaddi.arena.data.dao.MatchEventDao
import com.kabaddi.arena.data.entity.Match
import com.kabaddi.arena.data.entity.MatchEvent

@Database(entities = [Match::class, MatchEvent::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun matchDao(): MatchDao
    abstract fun matchEventDao(): MatchEventDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kabaddi_arena_db"
                )
                .fallbackToDestructiveMigration()  // Recreate DB on version change
                .build().also { INSTANCE = it }
            }
        }
    }
}
