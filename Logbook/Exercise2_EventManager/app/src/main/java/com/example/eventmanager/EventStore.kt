package com.example.eventmanager

/**
 * Temporary in-memory collection for Exercise 2.
 * No file, SharedPreferences, SQLite or Room storage is used here.
 * Data is intentionally lost when the application process ends.
 */
object EventStore {
    private val events = mutableListOf<Event>()

    fun add(event: Event) {
        events.add(event)
    }

    fun getAll(): List<Event> = events.toList()

    fun count(): Int = events.size
}
