package com.example.eventmanager

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface EventDao {
    @Query("SELECT * FROM events ORDER BY id DESC")
    fun observeAllEvents(): LiveData<List<EventEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insert(event: EventEntity): Long

    @Update
    fun update(event: EventEntity): Int

    @Delete
    fun delete(event: EventEntity): Int

    /** Synchronous snapshot used by instrumentation tests; repository calls stay off the UI thread. */
    @Query("SELECT * FROM events ORDER BY id DESC")
    fun getAllSnapshot(): List<EventEntity>
}
