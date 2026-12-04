package com.example.eventmanager

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import java.util.concurrent.Executors

class EventRepository(private val eventDao: EventDao, private val sessionDao: SessionDao) {
    val summaries: LiveData<List<EventSummary>> = eventDao.observeSummaries()
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    fun insertEvent(event: EventEntity, done: (Long?, Throwable?) -> Unit) = executor.execute {
        try { val id = eventDao.insert(event); main.post { done(id, null) } }
        catch (t: Throwable) { main.post { done(null, t) } }
    }
    fun updateEvent(event: EventEntity, done: (Int, Throwable?) -> Unit) = executor.execute {
        try { val rows = eventDao.update(event); main.post { done(rows, null) } }
        catch (t: Throwable) { main.post { done(0, t) } }
    }
    fun deleteEvent(event: EventEntity, done: (Int, Throwable?) -> Unit) = executor.execute {
        try { val rows = eventDao.delete(event); main.post { done(rows, null) } }
        catch (t: Throwable) { main.post { done(0, t) } }
    }
    fun checkDuplicate(name: String, date: String, excludedId: Long, done: (Boolean) -> Unit) = executor.execute {
        try { val result = eventDao.hasDuplicate(name, date, excludedId); main.post { done(result) } }
        catch (_: Throwable) { main.post { done(false) } }
    }
    fun eventById(id: Long, done: (EventEntity?) -> Unit) = executor.execute {
        try { val item = eventDao.findById(id); main.post { done(item) } }
        catch (_: Throwable) { main.post { done(null) } }
    }
    fun searchEvents(q: String) = eventDao.searchEvents(q)
    fun advancedSearch(date: String, organiser: String) = eventDao.advancedSearch(date, organiser)
    fun sessions(eventId: Long) = sessionDao.observeForEvent(eventId)
    fun insertSession(session: SessionEntity, done: (Throwable?) -> Unit) = executor.execute {
        try { sessionDao.insert(session); main.post { done(null) } } catch (t: Throwable) { main.post { done(t) } }
    }
    fun updateSession(session: SessionEntity, done: (Int, Throwable?) -> Unit) = executor.execute {
        try { val rows = sessionDao.update(session); main.post { done(rows, null) } }
        catch (t: Throwable) { main.post { done(0, t) } }
    }
    fun deleteSession(session: SessionEntity, done: (Int, Throwable?) -> Unit) = executor.execute {
        try { val rows = sessionDao.delete(session); main.post { done(rows, null) } }
        catch (t: Throwable) { main.post { done(0, t) } }
    }
    fun searchSessions(q: String, done: (List<SessionEntity>) -> Unit) = executor.execute {
        try { val items = sessionDao.searchAll(q); main.post { done(items) } }
        catch (_: Throwable) { main.post { done(emptyList()) } }
    }
}
