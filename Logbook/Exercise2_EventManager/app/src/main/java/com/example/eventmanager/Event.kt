package com.example.eventmanager

/** Represents one event shown in the dashboard. */
data class Event(
    val name: String,
    val date: String,
    val location: String,
    val organiser: String,
    val type: String
)

/** The five event categories specified in the COMP1786 logbook brief. */
object EventTypes {
    const val CONFERENCE = "Conference"
    const val WORKSHOP = "Workshop"
    const val SEMINAR = "Seminar"
    const val SOCIAL = "Social"
    const val OTHER = "Other"

    val allowed: List<String> = listOf(
        CONFERENCE,
        WORKSHOP,
        SEMINAR,
        SOCIAL,
        OTHER
    )

    const val PLACEHOLDER = "Choose an event type"
}
