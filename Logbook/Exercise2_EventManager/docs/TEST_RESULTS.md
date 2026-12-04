# Exercise 2 – Preparation Test Record

## Automated checks completed

| Check | Result | Notes |
|---|---|---|
| Kotlin validator compilation | Passed | `Event.kt` and `EventValidator.kt` compiled with the local Kotlin compiler. |
| Validation assertions | 10 passed | Exercised valid event, blank required fields, missing date, leap day, impossible date, display format and allowed category set. |
| XML well-formedness | 18 passed | All project XML files parsed successfully. |
| XML resource references | Passed | Project-owned string, colour, style, plural, array, layout and drawable references were resolved. |
| Kotlin view IDs | 22 checked | Every `R.id` used by Kotlin was found in an XML layout. |
| Gradle bootstrap | Passed in a local harness | Bootstrap source compiled; a local mock Gradle distribution was downloaded, extracted and launched. The real Gradle 8.13 distribution was not downloaded in this offline environment. |

## Checks still required on the student's machine

1. Open the project root in Android Studio and allow Gradle Sync to complete.
2. Build and run the `app` configuration on an emulator or physical Android device.
3. Run `testDebugUnitTest` through the Gradle tool window.
4. Complete the manual test checklist in `README.md`.
5. Capture genuine screenshots from the running app and insert them into the logbook.

The wrapper harness validates the launcher's download/extract/execute flow against a mock distribution; it does not prove that the real Gradle distribution, Android Gradle Plugin or Android application builds successfully. The source-level checks above do not prove that the complete Android application has been run on a device.
