package com.example.eventmanager

import android.app.Application

class EventManagerApplication : Application() {
    lateinit var repository: EventRepository
        private set
    lateinit var database: EventDatabase
        private set
    override fun onCreate() {
        super.onCreate()
        database = EventDatabase.getDatabase(this)
        repository = EventRepository(database.eventDao(), database.sessionDao())
    }
}
