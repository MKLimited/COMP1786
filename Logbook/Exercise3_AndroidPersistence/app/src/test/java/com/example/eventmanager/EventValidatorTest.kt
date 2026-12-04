package com.example.eventmanager

import org.junit.Assert.*
import org.junit.Test

class EventValidatorTest {
    private fun validate(
        name: String = "Greenwich Tech Forum",
        date: String = "18/12/2026",
        location: String = "London",
        organiser: String = "Computing Society",
        type: String = EventTypes.CONFERENCE,
        status: String = EventStatuses.UPCOMING,
        amount: String = ""
    ) = EventValidator.validate(name, date, location, organiser, type, status, amount)

    @Test fun validEventWithoutOptionalAmountPasses() {
        assertTrue(validate().isValid)
        assertNull(validate().amount)
    }

    @Test fun validDecimalAmountIsParsed() {
        val result = validate(amount = "250.75")
        assertTrue(result.isValid)
        assertEquals(250.75, result.amount!!, 0.0001)
    }

    @Test fun zeroAmountIsAccepted() {
        assertTrue(validate(amount = "0").isValid)
    }

    @Test fun nonNumericAmountIsRejected() {
        assertEquals("amount", validate(amount = "two hundred").field)
    }

    @Test fun negativeAmountIsRejected() {
        assertEquals("amount", validate(amount = "-10").field)
    }

    @Test fun blankNameIsRejected() {
        assertEquals("name", validate(name = " ").field)
    }

    @Test fun impossibleDateIsRejected() {
        assertFalse(EventValidator.isValidDate("31/02/2026"))
    }

    @Test fun wrongDateFormatIsRejected() {
        assertFalse(EventValidator.isValidDate("2026-12-18"))
    }

    @Test fun validLeapDayIsAccepted() {
        assertTrue(EventValidator.isValidDate("29/02/2028"))
    }

    @Test fun invalidEventTypeIsRejected() {
        assertEquals("type", validate(type = "Concert").field)
    }

    @Test fun invalidStatusIsRejected() {
        assertEquals("status", validate(status = "Postponed").field)
    }

    @Test fun blankLocationAndOrganiserAreRejected() {
        assertEquals("location", validate(location = "").field)
        assertEquals("organiser", validate(organiser = "").field)
    }
}
