package com.example.eventmanager

import android.app.Application

class EventManagerApplication : Application() {
    val repository: EventRepository by lazy {
        EventRepository(EventDatabase.getDatabase(this).eventDao())
    }
}
