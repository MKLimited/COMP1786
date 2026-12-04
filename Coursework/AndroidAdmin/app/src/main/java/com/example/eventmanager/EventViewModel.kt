package com.example.eventmanager

import android.app.Application
import androidx.lifecycle.AndroidViewModel

class EventViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = (application as EventManagerApplication).repository
    val events = repo.summaries
    fun insertEvent(e: EventEntity, done: (Long?, Throwable?) -> Unit) = repo.insertEvent(e, done)
    fun updateEvent(e: EventEntity, done: (Int, Throwable?) -> Unit) = repo.updateEvent(e, done)
    fun deleteEvent(e: EventEntity, done: (Int, Throwable?) -> Unit) = repo.deleteEvent(e, done)
    fun checkDuplicate(name: String, date: String, exclude: Long, done: (Boolean) -> Unit) = repo.checkDuplicate(name,date,exclude,done)
    fun eventById(id: Long, done: (EventEntity?) -> Unit) = repo.eventById(id,done)
    fun searchEvents(q: String) = repo.searchEvents(q)
    fun advancedSearch(date: String, organiser: String) = repo.advancedSearch(date,organiser)
    fun sessions(id: Long) = repo.sessions(id)
    fun insertSession(s: SessionEntity, done: (Throwable?) -> Unit) = repo.insertSession(s,done)
    fun updateSession(s: SessionEntity, done: (Int, Throwable?) -> Unit) = repo.updateSession(s,done)
    fun deleteSession(s: SessionEntity, done: (Int, Throwable?) -> Unit) = repo.deleteSession(s,done)
    fun searchSessions(q: String, done: (List<SessionEntity>) -> Unit) = repo.searchSessions(q,done)
}
