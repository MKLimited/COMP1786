package com.example.eventmanager

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import java.util.concurrent.Executors

/**
 * Keeps database writes off the main thread. Room LiveData emits fresh rows after each write.
 */
class EventRepository(private val eventDao: EventDao) {
    val allEvents: LiveData<List<EventEntity>> = eventDao.observeAllEvents()

    private val databaseExecutor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun insert(event: EventEntity, onComplete: (Long) -> Unit) {
        databaseExecutor.execute {
            val newId = eventDao.insert(event)
            mainHandler.post { onComplete(newId) }
        }
    }

    fun update(event: EventEntity, onComplete: (Int) -> Unit) {
        databaseExecutor.execute {
            val updatedRows = eventDao.update(event)
            mainHandler.post { onComplete(updatedRows) }
        }
    }

    fun delete(event: EventEntity, onComplete: (Int) -> Unit) {
        databaseExecutor.execute {
            val deletedRows = eventDao.delete(event)
            mainHandler.post { onComplete(deletedRows) }
        }
    }
}
