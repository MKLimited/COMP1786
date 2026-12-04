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
        databaseName = "event-manager-test-${System.currentTimeMillis()}.db"
        database = Room.databaseBuilder(context, EventDatabase::class.java, databaseName)
            .allowMainThreadQueries()
            .build()
    }

    @After fun closeDatabase() {
        if (::database.isInitialized) database.close()
        if (::context.isInitialized && ::databaseName.isInitialized) context.deleteDatabase(databaseName)
    }

    @Test fun insertUpdateAndDeleteAreReflectedInRoom() {
        val dao = database.eventDao()
        val insertedId = dao.insert(sampleEvent())
        assertEquals(1, dao.getAllSnapshot().size)

        val original = dao.getAllSnapshot().first()
        val updated = original.copy(name = "Updated Forum", status = EventStatuses.COMPLETED)
        assertEquals(1, dao.update(updated))
        assertEquals("Updated Forum", dao.getAllSnapshot().first().name)
        assertEquals(EventStatuses.COMPLETED, dao.getAllSnapshot().first().status)

        assertEquals(1, dao.delete(updated))
        assertTrue(dao.getAllSnapshot().isEmpty())
        assertTrue(insertedId > 0)
    }

    @Test fun eventRemainsAvailableAfterDatabaseIsReopened() {
        database.eventDao().insert(sampleEvent())
        database.close()
        database = Room.databaseBuilder(context, EventDatabase::class.java, databaseName)
            .allowMainThreadQueries()
            .build()

        val restored = database.eventDao().getAllSnapshot()
        assertEquals(1, restored.size)
        assertEquals("Greenwich Tech Forum", restored.first().name)
        assertEquals(EventStatuses.UPCOMING, restored.first().status)
    }

    private fun sampleEvent() = EventEntity(
        name = "Greenwich Tech Forum",
        date = "18/12/2026",
        location = "London",
        organiser = "Computing Society",
        type = EventTypes.CONFERENCE,
        status = EventStatuses.UPCOMING,
        amount = 250.0
    )
}
