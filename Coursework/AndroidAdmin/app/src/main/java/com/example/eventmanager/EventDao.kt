package com.example.eventmanager

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface EventDao {
    @Query("SELECT e.*, (SELECT COUNT(*) FROM sessions s WHERE s.event_id = e.id) AS session_count FROM events e ORDER BY e.event_date ASC, e.event_name COLLATE NOCASE ASC")
    fun observeSummaries(): LiveData<List<EventSummary>>

    @Query("SELECT * FROM events ORDER BY event_date ASC, event_name COLLATE NOCASE ASC")
    fun observeAll(): LiveData<List<EventEntity>>

    @Query("SELECT * FROM events WHERE id = :id LIMIT 1")
    fun findById(id: Long): EventEntity?

    @Query("SELECT * FROM events WHERE cloud_id = :cloudId LIMIT 1")
    fun findByCloudId(cloudId: String): EventEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM events WHERE lower(event_name) = lower(:name) AND event_date = :date AND id != :excludedId)")
    fun hasDuplicate(name: String, date: String, excludedId: Long): Boolean

    @Query("SELECT e.*, (SELECT COUNT(*) FROM sessions s WHERE s.event_id = e.id) AS session_count FROM events e WHERE lower(e.event_name) LIKE '%' || lower(:query) || '%' OR lower(coalesce(e.event_description,'')) LIKE '%' || lower(:query) || '%' ORDER BY e.event_date ASC")
    fun searchEvents(query: String): LiveData<List<EventSummary>>

    @Query("SELECT e.*, (SELECT COUNT(*) FROM sessions s WHERE s.event_id = e.id) AS session_count FROM events e WHERE (:date = '' OR e.event_date = :date) AND (:organiser = '' OR lower(e.event_organiser) LIKE '%' || lower(:organiser) || '%') ORDER BY e.event_date ASC")
    fun advancedSearch(date: String, organiser: String): LiveData<List<EventSummary>>

    @Insert(onConflict = OnConflictStrategy.ABORT) fun insert(event: EventEntity): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE) fun upsertFromCloud(event: EventEntity): Long
    @Update fun update(event: EventEntity): Int
    @Delete fun delete(event: EventEntity): Int
    @Query("SELECT * FROM events ORDER BY id") fun getAllSnapshot(): List<EventEntity>
}

@Dao
interface SessionDao {
    @Query("SELECT * FROM sessions WHERE event_id = :eventId ORDER BY session_time ASC")
    fun observeForEvent(eventId: Long): LiveData<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE event_id = :eventId AND (lower(session_name) LIKE '%' || lower(:query) || '%' OR lower(coalesce(description,'')) LIKE '%' || lower(:query) || '%') ORDER BY session_time ASC")
    fun searchForEvent(eventId: Long, query: String): LiveData<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE lower(session_name) LIKE '%' || lower(:query) || '%' OR lower(coalesce(description,'')) LIKE '%' || lower(:query) || '%' ORDER BY session_time ASC")
    fun searchAll(query: String): List<SessionEntity>

    @Query("SELECT * FROM sessions WHERE id = :sessionId LIMIT 1")
    fun findById(sessionId: String): SessionEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT) fun insert(session: SessionEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) fun upsertFromCloud(session: SessionEntity)
    @Update fun update(session: SessionEntity): Int
    @Delete fun delete(session: SessionEntity): Int
    @Query("SELECT * FROM sessions ORDER BY id") fun getAllSnapshot(): List<SessionEntity>
}
