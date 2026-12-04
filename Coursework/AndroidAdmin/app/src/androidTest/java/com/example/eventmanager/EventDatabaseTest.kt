package com.example.eventmanager

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EventDatabaseTest {
    private lateinit var context: Context
    private lateinit var databaseName: String
    private lateinit var database: EventDatabase

    @Before fun createDatabase() {
        context = ApplicationProvider.getApplicationContext()
        databaseName = "coursework-event-test-${System.currentTimeMillis()}.db"
        database = Room.databaseBuilder(context, EventDatabase::class.java, databaseName)
            .allowMainThreadQueries()
            .build()
    }

    @After fun closeDatabase() {
        if (::database.isInitialized) database.close()
        if (::context.isInitialized && ::databaseName.isInitialized) context.deleteDatabase(databaseName)
    }

    @Test fun insertUpdateAndDeleteEvent() {
        val dao = database.eventDao()
        val insertedId = dao.insert(sampleEvent())
        assertEquals(1, dao.getAllSnapshot().size)
        val original = dao.getAllSnapshot().first()
        val updated = original.copy(name = "Updated Greenwich Forum", status = EventStatuses.COMPLETED)
        assertEquals(1, dao.update(updated))
        assertEquals("Updated Greenwich Forum", dao.getAllSnapshot().first().name)
        assertEquals(EventStatuses.COMPLETED, dao.getAllSnapshot().first().status)
        assertEquals(1, dao.delete(updated))
        assertTrue(dao.getAllSnapshot().isEmpty())
        assertTrue(insertedId > 0)
    }

    @Test fun eventAndSessionPersistAfterDatabaseReopens() {
        val eventId = database.eventDao().insert(sampleEvent())
        database.sessionDao().insert(
            SessionEntity(eventId = eventId, name = "Opening Keynote", time = "09:00", type = "Keynote")
        )
        database.close()
        database = Room.databaseBuilder(context, EventDatabase::class.java, databaseName)
            .allowMainThreadQueries()
            .build()
        assertEquals(1, database.eventDao().getAllSnapshot().size)
        assertEquals("Greenwich Tech Forum", database.eventDao().getAllSnapshot().first().name)
        assertEquals(1, database.sessionDao().getAllSnapshot().size)
        assertEquals("Opening Keynote", database.sessionDao().getAllSnapshot().first().name)
    }

    @Test fun deletingEventCascadesToItsSessions() {
        val eventId = database.eventDao().insert(sampleEvent())
        database.sessionDao().insert(
            SessionEntity(eventId = eventId, name = "AI Workshop", time = "10:00", type = "Workshop")
        )
        assertEquals(1, database.sessionDao().getAllSnapshot().size)
        database.eventDao().delete(database.eventDao().getAllSnapshot().first())
        assertTrue(database.sessionDao().getAllSnapshot().isEmpty())
    }

    private fun sampleEvent() = EventEntity(
        name = "Greenwich Tech Forum",
        date = "18/12/2026",
        location = "London",
        organiser = "Computing Society",
        type = EventTypes.CONFERENCE,
        status = EventStatuses.UPCOMING,
        description = "A student technology conference"
    )
}
