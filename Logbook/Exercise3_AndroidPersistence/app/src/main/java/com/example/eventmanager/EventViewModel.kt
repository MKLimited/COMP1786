package com.example.eventmanager

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData

class EventViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as EventManagerApplication).repository

    val allEvents: LiveData<List<EventEntity>> = repository.allEvents

    fun insert(event: EventEntity, onComplete: (Long) -> Unit) {
        repository.insert(event, onComplete)
    }

    fun update(event: EventEntity, onComplete: (Int) -> Unit) {
        repository.update(event, onComplete)
    }

    fun delete(event: EventEntity, onComplete: (Int) -> Unit) {
        repository.delete(event, onComplete)
    }
}
