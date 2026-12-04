# COMP1786 Logbook – Exercise 2: Event Manager

**Platform:** Native Android  
**Language:** Kotlin  
**UI:** Android Views with XML layouts  
**Design direction:** Modern Conference  
**Package:** `com.example.eventmanager`

## 1. Specification coverage

This project is based on Exercise 2 in the supplied `CW2_COMP1786_Logbook_26-27.pdf` (page 2). The brief asks for a simple Android application that allows users to view all event entries and add new entries. Each event contains:

- Event name
- Event date
- Event location
- Event organiser
- Event type: Conference, Workshop, Seminar, Social or Other

The implementation provides:

- A dashboard that displays all event entries and their details.
- A separate Add Event screen opened from the dashboard.
- A native `DatePickerDialog`; the selected date is displayed and stored in `DD/MM/YYYY` format.
- A dropdown containing the five event types specified in the brief.
- Validation for blank name, date, location and organiser fields, invalid date strings and event types outside the permitted list.
- Field-level error messages so the user can correct the relevant input.
- An in-memory event collection. No database, SharedPreferences or file persistence is used, because the brief explicitly reserves persistence for Exercise 3.
- XML layouts, reusable styles, colour resources, shape drawables and a native Android theme.

## 2. Scope decisions

The brief does not ask for event editing, event deletion, search, cloud services, authentication or database storage in Exercise 2. These have deliberately not been added. The event list is held in `EventStore` while the app process is alive; it is expected to be empty after the process is terminated. This is intentional and distinguishes Exercise 2 from Exercise 3.

The date is chosen with Android's date picker rather than typed manually. The app formats the selected calendar date as `DD/MM/YYYY` and the validator independently checks that the stored string is both correctly formatted and a real calendar date. The brief does not specify a rule that event dates must be in the future, so past dates are not rejected.

## 3. Design

The selected **Modern Conference** direction uses a navy and white palette with restrained blue accents. The dashboard presents the event list as cards, with the event type shown as a category chip. The Add Event screen separates data entry from browsing to keep the main dashboard uncluttered.

## 4. Project structure

```text
COMP1786_Logbook_Exercise2_EventManager/
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/com/example/eventmanager/
│       │   │   ├── MainActivity.kt
│       │   │   ├── AddEventActivity.kt
│       │   │   ├── Event.kt
│       │   │   ├── EventStore.kt
│       │   │   ├── EventValidator.kt
│       │   │   └── EventAdapter.kt
│       │   ├── res/layout/
│       │   ├── res/drawable/
│       │   ├── res/values/
│       │   └── AndroidManifest.xml
│       └── test/java/com/example/eventmanager/
│           └── EventValidatorTest.kt
├── docs/EXERCISE_2_LOGBOOK_DRAFT.md
├── gradle/wrapper/gradle-wrapper.properties
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## 5. Open and run in Android Studio

1. Extract the ZIP to a normal working folder, for example `D:\AndroidProjects\`.
2. Open Android Studio and select **File > Open**.
3. Select the extracted `COMP1786_Logbook_Exercise2_EventManager` project root. Do not select the `app` subfolder. The root contains `settings.gradle.kts` and `build.gradle.kts`.
4. Allow Gradle Sync to finish. If prompted, use **JDK 17** as the Gradle JDK.
5. Install **Android SDK Platform 36** from **Tools > SDK Manager** if it is not already installed.
6. Create or select an Android Emulator in **Tools > Device Manager**, or connect an Android phone with USB debugging enabled.
7. Select the `app` run configuration and press **Run**.

### Gradle configuration

- Android Gradle Plugin: 8.11.1
- Gradle distribution: 8.13
- Kotlin Gradle plugin: 2.2.21
- Compile SDK: 36
- Minimum SDK: 23
- Target SDK: 36
- JDK target: 17

The project bundle includes `gradlew`, `gradlew.bat` and a small bootstrap JAR for the configured Gradle 8.13 distribution. On first use, the launcher downloads that Gradle distribution from `services.gradle.org`; Android Studio also needs access to Google Maven and Maven Central to resolve the Android and RecyclerView dependencies.

## 6. Run unit tests

In Android Studio, open `EventValidatorTest.kt` and use the run icon beside the test class. Alternatively, open the Gradle tool window and run:

`app > Tasks > verification > testDebugUnitTest`

The JUnit tests cover a valid event, blank required fields, missing and malformed dates, impossible calendar dates, leap-day handling and the five allowed event types.

## 7. Manual test checklist

| Test | Action | Expected result |
|---|---|---|
| Empty dashboard | Launch the app without adding an event | Empty-state message is visible and count is zero |
| Open form | Tap **Add an event** | Separate Add Event screen opens |
| Date selection | Tap **Choose date** and select a date | Date appears in `DD/MM/YYYY` format |
| Event type | Open the event type dropdown | Five allowed categories are available, plus an unselected prompt |
| Required fields | Leave name blank and save | Name field displays an error and no event is added |
| Date required | Do not choose a date and save | Date error is displayed and no event is added |
| Other required fields | Leave location or organiser blank and save | Relevant field displays an error |
| Successful add | Complete all five fields and save | Returns to dashboard and displays the new event with all details |
| Multiple events | Add two or more events | All entries appear in the dashboard list |
| In-memory scope | Force-stop or terminate the app and relaunch | Events are not retained; this is intentional for Exercise 2 |

## 8. Evidence to capture for the logbook

Capture genuine screenshots from the running emulator or device. Recommended evidence:

1. Dashboard in its empty state.
2. Add Event form before entry.
3. Android date picker open.
4. Dashboard after adding at least one complete event, showing all five event fields.
5. Validation message after attempting to save an incomplete form.
6. Dashboard after adding multiple events.

Do not use concept images or design mock-ups as evidence of a running application.

## 9. Verification status

Source files and XML resources are included in the project. The pure Kotlin validator is also checked independently with local test cases during preparation. A full Android Gradle build, JUnit execution through Gradle, and emulator/device run must still be confirmed in Android Studio on the target machine. Update the logbook completion statement only after those checks have been performed.
