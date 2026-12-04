package com.example.eventmanager

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import java.util.UUID

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "cloud_id") val cloudId: String = UUID.randomUUID().toString(),
    @ColumnInfo(name = "event_name") val name: String,
    @ColumnInfo(name = "event_date") val date: String,
    @ColumnInfo(name = "event_location") val location: String,
    @ColumnInfo(name = "event_organiser") val organiser: String,
    @ColumnInfo(name = "event_type") val type: String,
    @ColumnInfo(name = "event_status") val status: String = EventStatuses.UPCOMING,
    @ColumnInfo(name = "event_description") val description: String? = null,
    @ColumnInfo(name = "contact_email") val contactEmail: String? = null,
    @ColumnInfo(name = "contact_phone") val contactPhone: String? = null,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "sessions",
    foreignKeys = [ForeignKey(
        entity = EventEntity::class,
        parentColumns = ["id"],
        childColumns = ["event_id"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("event_id")]
)
data class SessionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    @ColumnInfo(name = "event_id") val eventId: Long,
    @ColumnInfo(name = "session_name") val name: String,
    @ColumnInfo(name = "session_time") val time: String,
    val speaker: String? = null,
    val room: String? = null,
    @ColumnInfo(name = "session_type") val type: String,
    val description: String? = null,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)

data class EventSummary(
    @Embedded val event: EventEntity,
    @ColumnInfo(name = "session_count") val sessionCount: Int
)

data class EventWithSessions(
    @Embedded val event: EventEntity,
    @Relation(parentColumn = "id", entityColumn = "event_id")
    val sessions: List<SessionEntity>
)

object EventTypes {
    const val CONFERENCE = "Conference"
    const val WORKSHOP = "Workshop"
    const val SEMINAR = "Seminar"
    const val SOCIAL = "Social"
    const val OTHER = "Other"
    val allowed = listOf(CONFERENCE, WORKSHOP, SEMINAR, SOCIAL, OTHER)
    const val PLACEHOLDER = "Choose an event type"
}

object EventStatuses {
    const val UPCOMING = "Upcoming"
    const val COMPLETED = "Completed"
    const val CANCELLED = "Cancelled"
    val allowed = listOf(UPCOMING, COMPLETED, CANCELLED)
}

object SessionTypes {
    val allowed = listOf("Workshop", "Presentation", "Panel Discussion", "Networking", "Keynote", "Others")
}
