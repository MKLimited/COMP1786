# COMP1786 Individual Coursework - Native Android Admin App

## Purpose and technologies
This is the native Android Admin application for coursework features **A-F**. It uses Android Studio, Kotlin, XML Views, Room/SQLite, LiveData, ViewModel and Supabase REST. It is based on the Event Manager work from Logbook Exercises 2 and 3 and extends it with description/contact fields, sessions, search and cloud upload.

## Feature mapping
- **A:** Add/edit Event; optional description, contact email and phone; required-field, date, email and phone validation; duplicate name+date check; review-and-confirm dialog; status selection.
- **B:** Add/edit/delete multiple sessions. Session ID is generated as a UUID. Name and time are required; speaker, room and description are optional; the six specified session types are supported.
- **C:** Session rows reference their parent Event through a Room foreign key with `ON DELETE CASCADE`. The dashboard displays a session count per Event.
- **D:** Partial Event search by name/description, Session search by name/description, and advanced Event filtering by date and organiser. Search results can be opened for details.
- **E:** The Upload action checks connectivity, uploads all local Events first, then related Sessions, using Supabase REST upserts.
- **F:** Export a selected Event's session schedule through the Android share chooser.

## Local setup
1. Extract this project and open the folder containing `settings.gradle.kts` in Android Studio.
2. Select Gradle JDK 17 and install Android SDK Platform 36.
3. Sync Gradle and run the `app` module on an emulator/device.
4. Before testing cloud upload, create a Supabase project and execute `../Supabase/schema.sql` in its SQL Editor.
5. Set `PROJECT_URL` and `PUBLISHABLE_KEY` in `app/src/main/java/com/example/eventmanager/SupabaseConfig.kt`. Use only the publishable key; never embed a secret/service-role key in a mobile application.

## Build and tests (Windows)
```bat
gradlew.bat testDebugUnitTest
gradlew.bat connectedDebugAndroidTest
gradlew.bat assembleDebug
```
The instrumented database tests require an Android emulator or device. The local unit tests cover the Event validation rules. The source was statically checked during preparation, but the full Android Gradle build and cloud integration must be confirmed on the student's computer.

## Synchronisation and security limitations
The current uploader upserts local Event and Session records. It does not yet propagate local deletions to the cloud, resolve simultaneous edits from multiple devices, or provide per-row retry/conflict handling. The SQL policies permit anonymous demonstration writes so the coursework flow can be tested without an authentication UI. This is not a production security configuration. A live deployment should introduce Supabase Auth, administrator roles, least-privilege RLS policies, and public read access only to fields intended for attendees.
