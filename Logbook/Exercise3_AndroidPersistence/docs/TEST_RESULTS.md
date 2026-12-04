# Exercise 3 – Test and Verification Record

## Checks completed in the preparation environment

| Check | Result | Notes |
|---|---|---|
| Kotlin validation smoke tests | 13 passed | Executed the validation logic directly with Kotlin/JVM. |
| XML well-formedness | Passed | All 18 XML files parsed successfully. |
| Duplicate string/plural resources | None found | Resource names were checked for duplicates. |
| View ID references | Passed | All 31 referenced view IDs were found in layouts. |
| String/layout/drawable references | Passed | No missing references were found in the static scan. |
| Full Android Gradle build | Not run | The preparation environment does not contain an Android SDK. |
| Emulator / device execution | Pending | Must be confirmed in Android Studio on the student's machine. |
| Room instrumented tests | Written, not executed | Run connectedDebugAndroidTest with an emulator/device. |

## Kotlin validation smoke tests executed

1. Valid event with Amount left blank.
2. Valid decimal Amount.
3. Zero Amount.
4. Non-numeric Amount rejected.
5. Negative Amount rejected.
6. Missing Event Name rejected.
7. Impossible calendar date rejected.
8. Wrong date format rejected.
9. Valid leap day accepted.
10. Invalid Event Type rejected.
11. Invalid Event Status rejected.
12. Missing Location rejected.
13. Missing Organiser rejected.

## Required student-side verification

Open the project in Android Studio, complete Gradle Sync, run the application, then execute:

- `gradlew.bat testDebugUnitTest`
- `gradlew.bat connectedDebugAndroidTest`

Record actual emulator/device results and capture genuine screenshots before submitting the Logbook.

## Build compatibility correction (3 December 2026)

- Replaced `android.app.Activity` with `androidx.activity.ComponentActivity` in `MainActivity` and `AddEventActivity`.
- Replaced both legacy-style `ViewModelProvider(this)[...]` expressions with `ViewModelProvider.create(this)[...]`.
- Added `androidx.activity:activity-ktx:1.13.0`.
- Static source checks confirm that no old `ViewModelProvider(this)` expression remains and both screens now implement the required lifecycle ownership through `ComponentActivity`.
- A full Android Gradle build and emulator run still need to be confirmed in Android Studio on the user's machine.
