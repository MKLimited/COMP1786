package com.example.eventmanager

import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Locale

data class ValidationResult(
    val field: String? = null,
    val message: String? = null
) {
    val isValid: Boolean
        get() = this.field == null && this.message == null

    companion object {
        val Valid = ValidationResult()
    }
}

/** Validates user-entered event details before they enter the in-memory list. */
object EventValidator {
    fun validate(
        name: String,
        date: String,
        location: String,
        organiser: String,
        type: String
    ): ValidationResult {
        if (name.isBlank()) {
            return ValidationResult("name", "Enter an event name.")
        }
        if (!isValidDate(date)) {
            return ValidationResult("date", "Choose a valid date in DD/MM/YYYY format.")
        }
        if (location.isBlank()) {
            return ValidationResult("location", "Enter the event location.")
        }
        if (organiser.isBlank()) {
            return ValidationResult("organiser", "Enter the event organiser.")
        }
        if (type !in EventTypes.allowed) {
            return ValidationResult("type", "Choose one of the listed event types.")
        }
        return ValidationResult.Valid
    }

    /** Enforces both the requested display format and a real calendar date. */
    fun isValidDate(value: String): Boolean {
        if (!value.matches(Regex("""\d{2}/\d{2}/\d{4}"""))) return false

        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.UK).apply {
            isLenient = false
        }
        val position = ParsePosition(0)
        val parsed = formatter.parse(value, position)
        return parsed != null && position.index == value.length
    }
}
