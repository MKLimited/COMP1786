# COMP1786 Logbook Exercise 3 – Android Persistence

## Project overview
This project extends the Exercise 2 Event Manager using **Kotlin, Android XML Views, Room Database, LiveData and ViewModel**. It keeps the Modern Conference visual direction and the Dashboard + Add/Edit Event screen structure.

## Implemented features
- Create new event entries and persist them in the local Room database (`event_manager.db`).
- Read and observe all saved events through `LiveData<List<EventEntity>>`.
- Edit existing entries.
- Delete entries after a confirmation dialog.
- Store one of the three statuses: Upcoming, Completed or Cancelled.
- Keep the five event types from Exercise 2: Conference, Workshop, Seminar, Social and Other.
- Validate required text fields and strict `DD/MM/YYYY` calendar dates.
- Optional numeric Amount field: blank is allowed; if supplied it must be a non-negative finite decimal. This field is included because the Exercise 3 specification explicitly mentions validating an amount, although the earlier Event description does not define its meaning. The app therefore treats it as an optional generic amount and does not assume a currency.
- Database operations run on a single background executor; UI changes are delivered on the main thread.

## Architecture
- `EventEntity.kt` (in `Event.kt`): Room entity.
- `EventDao.kt`: insert, update, delete and observable query.
- `EventDatabase.kt`: singleton Room database.
- `EventRepository.kt`: background database operations.
- `EventViewModel.kt`: exposes LiveData to Activities.
- `MainActivity.kt`: observes database records and hosts the dashboard.
- `AddEventActivity.kt`: create/update form.
- `EventAdapter.kt`: RecyclerView list with Edit and Delete actions.
- `EventValidator.kt`: input and date validation.

## Technology versions
- Android Gradle Plugin 8.11.1
- Kotlin 2.2.21
- Gradle 8.13
- KSP 2.2.21-2.0.5
- Room 2.8.5
- Lifecycle 2.11.1
- RecyclerView 1.4.0
- JDK 17; compile/target SDK 36; minimum SDK 23

## Open and run
1. Extract the ZIP archive.
2. Open the project root in Android Studio (the folder containing `settings.gradle.kts`).
3. Use Gradle JDK 17.
4. Install Android SDK Platform 36 if it is not already installed.
5. Allow Gradle Sync to download Room, Lifecycle, KSP and test dependencies. Internet access is required for the first sync.
6. Select the `app` run configuration and an Android emulator/device, then press Run.

## Tests
- Local unit tests: `./gradlew testDebugUnitTest` (Windows: `gradlew.bat testDebugUnitTest`).
- Instrumented database tests: `./gradlew connectedDebugAndroidTest` (Windows: `gradlew.bat connectedDebugAndroidTest`) with an emulator/device connected.

The unit tests cover valid/invalid amounts, required values, Event Type, Event Status and strict date validation. Instrumented tests exercise Room insert/update/delete and reopening the same database file to verify persistence.

## Scope and interpretation note
The brief lists the original Event fields and separately asks for amount validation without defining an amount field. To address that explicit validation sentence without changing the original fields into a mandatory new requirement, the app provides an **optional Amount**. An empty value is accepted; a supplied value must be numeric and non-negative. No currency is assumed.

## Important verification note
The source has been statically checked for XML well-formedness, resource references and implementation consistency. Full Android Gradle compilation and emulator execution must still be confirmed in Android Studio on the student's machine because the build environment used to prepare this archive does not include the Android SDK/emulator or a networked Gradle dependency cache.

## Build fix (3 December 2026)

The project now uses `ComponentActivity` for both `MainActivity` and `AddEventActivity`, and creates the shared screen ViewModel with `ViewModelProvider.create(this)[EventViewModel::class.java]`. This matches the current Lifecycle ViewModelProvider API and ensures both screens are `ViewModelStoreOwner` and `LifecycleOwner` instances. The app module includes `androidx.activity:activity-ktx:1.13.0`. If Android Studio has the previous project state open, use **File > Sync Project with Gradle Files**, then **Build > Clean Project**, followed by **Build > Rebuild Project**.
