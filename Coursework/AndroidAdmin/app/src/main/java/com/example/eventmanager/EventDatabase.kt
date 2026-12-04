package com.example.eventmanager

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [EventEntity::class, SessionEntity::class], version = 1, exportSchema = true)
abstract class EventDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
    abstract fun sessionDao(): SessionDao
    companion object {
        @Volatile private var INSTANCE: EventDatabase? = null
        fun getDatabase(context: Context): EventDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, EventDatabase::class.java, "coursework_event_manager.db")
                .build().also { INSTANCE = it }
        }
    }
}
