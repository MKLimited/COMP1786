# Exercise 3 Test Plan

## Unit tests
Run `gradlew.bat testDebugUnitTest`.

- Valid event with blank optional Amount.
- Valid decimal Amount.
- Zero Amount.
- Non-numeric Amount rejection.
- Negative Amount rejection.
- Missing Event Name / Location / Organiser rejection.
- Strict date format and impossible-date rejection.
- Leap-day acceptance for a leap year.
- Unknown Event Type and Event Status rejection.

## Instrumented Room tests
Run `gradlew.bat connectedDebugAndroidTest` with an emulator/device connected.

- Insert a row and confirm it is returned from the database.
- Update a row and confirm the changed values are stored.
- Delete a row and confirm it is absent.
- Close and reopen the same database file and confirm the row is still present.

## Manual UI checks
- Dashboard shows empty state when the database is empty.
- Add Event opens the form.
- Status defaults to Upcoming and can be changed.
- Edit pre-fills all saved values.
- Delete asks for confirmation.
- Changes are reflected in the dashboard through LiveData.
- Force-stop and reopen the app: data remains available.
