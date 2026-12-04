package com.example.eventmanager

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EventValidatorTest {
    private fun validate(
        name: String = "Greenwich Technology Forum",
        date: String = "15/12/2026",
        location: String = "London",
        organiser: String = "Computing Society",
        type: String = EventTypes.CONFERENCE
    ) = EventValidator.validate(name, date, location, organiser, type)

    @Test
    fun acceptsACompleteEvent() {
        assertTrue(validate().isValid)
    }

    @Test
    fun rejectsBlankEventName() {
        assertFalse(validate(name = "   ").isValid)
        assertTrue(validate(name = "   ").field == "name")
    }

    @Test
    fun rejectsMissingDate() {
        assertFalse(validate(date = "").isValid)
        assertTrue(validate(date = "").field == "date")
    }

    @Test
    fun acceptsValidLeapDay() {
        assertTrue(EventValidator.isValidDate("29/02/2024"))
    }

    @Test
    fun rejectsImpossibleCalendarDate() {
        assertFalse(EventValidator.isValidDate("31/02/2026"))
    }

    @Test
    fun rejectsDateThatDoesNotMatchDisplayFormat() {
        assertFalse(EventValidator.isValidDate("2026-12-15"))
        assertFalse(EventValidator.isValidDate("5/12/2026"))
    }

    @Test
    fun rejectsBlankLocation() {
        assertTrue(validate(location = " ").field == "location")
    }

    @Test
    fun rejectsBlankOrganiser() {
        assertTrue(validate(organiser = " ").field == "organiser")
    }

    @Test
    fun rejectsAnUnlistedEventType() {
        assertTrue(validate(type = "Concert").field == "type")
    }

    @Test
    fun exposesExactlyTheFiveSpecifiedEventTypes() {
        assertTrue(
            EventTypes.allowed == listOf(
                "Conference", "Workshop", "Seminar", "Social", "Other"
            )
        )
    }
}
