package com.example.eventmanager

import java.math.BigDecimal
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Locale

data class ValidationResult(
    val field: String? = null,
    val message: String? = null,
    val amount: Double? = null
) {
    val isValid: Boolean get() = this.field == null && this.message == null

    companion object {
        val Valid = ValidationResult()
    }
}

/** Validates event details before they are inserted into or updated in Room. */
object EventValidator {
    fun validate(
        name: String,
        date: String,
        location: String,
        organiser: String,
        type: String,
        status: String,
        amountText: String
    ): ValidationResult {
        if (name.isBlank()) return ValidationResult("name", "Enter an event name.")
        if (!isValidDate(date)) return ValidationResult("date", "Choose a valid date in DD/MM/YYYY format.")
        if (location.isBlank()) return ValidationResult("location", "Enter the event location.")
        if (organiser.isBlank()) return ValidationResult("organiser", "Enter the event organiser.")
        if (type !in EventTypes.allowed) return ValidationResult("type", "Choose one of the listed event types.")
        if (status !in EventStatuses.allowed) return ValidationResult("status", "Choose a valid event status.")

        val amount = if (amountText.isBlank()) {
            null
        } else {
            val parsed = amountText.trim().toBigDecimalOrNull()
                ?: return ValidationResult("amount", "Enter a valid numeric amount.")
            if (parsed < BigDecimal.ZERO) {
                return ValidationResult("amount", "Amount cannot be negative.")
            }
            val asDouble = parsed.toDouble()
            if (!asDouble.isFinite()) {
                return ValidationResult("amount", "Enter a realistic numeric amount.")
            }
            asDouble
        }

        return ValidationResult(amount = amount)
    }

    fun isValidDate(value: String): Boolean {
        if (!value.matches(Regex("\\d{2}/\\d{2}/\\d{4}"))) return false
        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.UK).apply { isLenient = false }
        val position = ParsePosition(0)
        val parsed = formatter.parse(value, position)
        return parsed != null && position.index == value.length
    }
}
