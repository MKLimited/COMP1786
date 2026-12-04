package com.example.eventmanager

import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Locale

data class ValidationResult(val field: String? = null, val message: String? = null) {
    val isValid: Boolean get() = this.field == null
}

object EventValidator {
    private val emailPattern = Regex("^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)+$")
    private val phonePattern = Regex("^[+0-9() .-]{7,25}$")

    fun validate(
        name: String,
        date: String,
        location: String,
        organiser: String,
        type: String,
        email: String,
        phone: String,
        status: String = EventStatuses.UPCOMING
    ): ValidationResult {
        if (name.isBlank()) return ValidationResult("name", "Please enter the event name.")
        if (!isValidDate(date)) return ValidationResult("date", "Choose a valid date in DD/MM/YYYY format.")
        if (location.isBlank()) return ValidationResult("location", "Please enter the event location.")
        if (organiser.isBlank()) return ValidationResult("organiser", "Please enter the event organiser.")
        if (type !in EventTypes.allowed) return ValidationResult("type", "Choose a valid event type.")
        if (status !in EventStatuses.allowed) return ValidationResult("status", "Choose a valid event status.")
        if (email.isNotBlank() && !emailPattern.matches(email)) return ValidationResult("email", "Enter a valid contact email.")
        if (phone.isNotBlank() && !phonePattern.matches(phone)) return ValidationResult("phone", "Enter a valid contact phone number.")
        return ValidationResult()
    }

    fun isValidDate(value: String): Boolean {
        if (!value.matches(Regex("\\d{2}/\\d{2}/\\d{4}"))) return false
        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.UK).apply { isLenient = false }
        val position = ParsePosition(0)
        val parsed = formatter.parse(value, position)
        return parsed != null && position.index == value.length
    }

}
