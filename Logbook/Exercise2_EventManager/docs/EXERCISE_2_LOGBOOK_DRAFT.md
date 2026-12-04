# COMP1786 Logbook – Exercise 2: Event Manager

> **Submission note:** Replace the student-information placeholders, insert screenshots captured from the running application, and confirm the completion statement after carrying out the Android Studio and emulator tests.

## 1. Basic Information

### 1.1 Student name
[Enter your full name]

### 1.2 Who did you work with?
Name: [Enter your partner's name, or write “None – completed individually”]  
Login ID: [Enter the partner's login ID, or write “N/A”]

### 1.3 Which Exercise is this?
**Exercise 2 – Create a simple Event Manager application.**

### 1.4 How well did you complete the exercise?
[After testing, select the statement that accurately reflects the submitted work:]

- [ ] I tried but couldn't complete it.
- [ ] I did it but I feel I should have done better.
- [ ] I did everything that was asked.
- [ ] I did more than was asked for.

### 1.5 Briefly explain your answer to question 1.4
The application was developed as a native Android project using Kotlin and XML layouts. It provides a dashboard that displays event entries and a separate form for adding a new event. Each entry contains the event name, date, location, organiser and event type. The date is selected through Android's DatePickerDialog and is displayed in DD/MM/YYYY format. The event type is selected from the five categories stated in the coursework specification: Conference, Workshop, Seminar, Social and Other. Input validation prevents incomplete or invalid entries from being added to the list. The implementation uses an in-memory collection rather than persistent storage, in accordance with the Exercise 2 specification. The completion option above should be confirmed after the final build and device tests have been completed.

## 2. Exercise answer

### 2.1 Screenshots demonstrating what you achieved

**Figure 1 – Event Manager dashboard (empty state)**  
[Insert a screenshot captured from the running application.]  
This screen shows the main dashboard, the application heading, the Add an event action and the empty-state message displayed before any event has been created.

**Figure 2 – Add Event form**  
[Insert a screenshot captured from the running application.]  
This screen demonstrates the separate data-entry form. It contains input controls for the event name, date, location, organiser and event type.

**Figure 3 – Date selection**  
[Insert a screenshot of the Android DatePickerDialog.]  
This demonstrates the native date-selection control. After a date is selected, the application formats it as DD/MM/YYYY.

**Figure 4 – Dashboard with an event entry**  
[Insert a screenshot captured after saving a complete event.]  
This screen demonstrates that the newly created event appears in the dashboard with its name, date, location, organiser and event type.

**Figure 5 – Input validation**  
[Insert a screenshot showing a validation message after an incomplete submission.]  
This demonstrates that the application prevents incomplete event details from being added and identifies the field that requires attention.

**Figure 6 – Multiple event entries (optional)**  
[Insert a screenshot after adding at least two events.]  
This demonstrates that the dashboard can display more than one event entry during the current application session.

### 2.2 Code that you wrote

The following extracts are from the project source code. The full implementation is included in the submitted source-code ZIP.

#### A. Event data model – `Event.kt`

```kotlin
data class Event(
    val name: String,
    val date: String,
    val location: String,
    val organiser: String,
    val type: String
)
```

This data class represents one event. It groups the five pieces of information required by the specification into a single object, which can then be passed to the list adapter and displayed on the dashboard.

#### B. Permitted event categories – `Event.kt`

```kotlin
object EventTypes {
    val allowed: List<String> = listOf(
        "Conference", "Workshop", "Seminar", "Social", "Other"
    )
}
```

The category list centralises the permitted event types. The same list is used by the input screen and the validation logic so that users cannot save a category outside the required set.

#### C. Input validation – `EventValidator.kt`

```kotlin
fun validate(
    name: String,
    date: String,
    location: String,
    organiser: String,
    type: String
): ValidationResult {
    if (name.isBlank()) return ValidationResult("name", "Enter an event name.")
    if (!isValidDate(date)) return ValidationResult("date", "Choose a valid date in DD/MM/YYYY format.")
    if (location.isBlank()) return ValidationResult("location", "Enter the event location.")
    if (organiser.isBlank()) return ValidationResult("organiser", "Enter the event organiser.")
    if (type !in EventTypes.allowed) return ValidationResult("type", "Choose one of the listed event types.")
    return ValidationResult.Valid
}
```

This function checks each required value before an event is added. It returns the first validation problem, allowing the interface to display a relevant error message rather than adding an incomplete event.

#### D. Date selection – `AddEventActivity.kt`

```kotlin
DatePickerDialog(
    this,
    { _, year, month, dayOfMonth ->
        selectedDate = String.format(
            Locale.UK, "%02d/%02d/%04d", dayOfMonth, month + 1, year
        )
        renderSelectedDate()
    },
    initial.get(Calendar.YEAR),
    initial.get(Calendar.MONTH),
    initial.get(Calendar.DAY_OF_MONTH)
).show()
```

The application uses Android's native DatePickerDialog instead of asking users to type a date. The month returned by the Android date picker is zero-based, so one is added before formatting. The selected value is displayed and stored in the required day/month/year format.

#### E. Temporary event storage – `EventStore.kt`

```kotlin
object EventStore {
    private val events = mutableListOf<Event>()

    fun add(event: Event) {
        events.add(event)
    }

    fun getAll(): List<Event> = events.toList()
}
```

This object stores event entries in memory while the application process is active. It deliberately does not use SQLite, Room, SharedPreferences or file storage because the specification states that persistence is for the next exercise.

#### F. Displaying the event list – `EventAdapter.kt`

```kotlin
override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
    holder.bind(items[position])
}

override fun getItemCount(): Int = items.size
```

The RecyclerView adapter connects the in-memory event list to the dashboard. Each item view presents the event name, date, location, organiser and type category.

## Final review before submission

- [ ] Replace all student-information placeholders.
- [ ] Confirm the selected completion statement reflects the tested result.
- [ ] Insert genuine screenshots from the running application.
- [ ] Ensure the screenshots show all five event fields and the validation behaviour.
- [ ] Run the JUnit tests and record any changes made after testing.
- [ ] Export the completed logbook to PDF and include the source-code ZIP as required.
