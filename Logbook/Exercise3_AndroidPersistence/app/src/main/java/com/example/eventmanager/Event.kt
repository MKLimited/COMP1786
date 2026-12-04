package com.example.eventmanager

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Room entity representing one event entry stored on the device. */
@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "event_name") val name: String,
    @ColumnInfo(name = "event_date") val date: String,
    @ColumnInfo(name = "event_location") val location: String,
    @ColumnInfo(name = "event_organiser") val organiser: String,
    @ColumnInfo(name = "event_type") val type: String,
    @ColumnInfo(name = "event_status") val status: String,
    @ColumnInfo(name = "event_amount") val amount: Double? = null
)

/** The five event categories specified in the Exercise 2 brief. */
object EventTypes {
    const val CONFERENCE = "Conference"
    const val WORKSHOP = "Workshop"
    const val SEMINAR = "Seminar"
    const val SOCIAL = "Social"
    const val OTHER = "Other"

    val allowed = listOf(CONFERENCE, WORKSHOP, SEMINAR, SOCIAL, OTHER)
    const val PLACEHOLDER = "Choose an event type"
}

/** The event statuses introduced by the Exercise 3 brief. */
object EventStatuses {
    const val UPCOMING = "Upcoming"
    const val COMPLETED = "Completed"
    const val CANCELLED = "Cancelled"

    val allowed = listOf(UPCOMING, COMPLETED, CANCELLED)
}
