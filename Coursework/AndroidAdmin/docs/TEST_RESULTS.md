# Coursework Android Admin - Static and logic test record

## Checks completed in the preparation environment

| Check | Result | Notes |
|---|---|---|
| Event validation smoke checks | 13 passed | Executed the pure Kotlin validation logic with Kotlin/JVM. Covers strict dates, required values, optional email/phone and event status. |
| Android XML well-formedness | 22/22 parsed | All Android XML resources and manifest were parsed. |
| Kotlin-to-XML view ID scan | Passed | No app-owned `findViewById` reference was missing from the layouts. Android framework list/spinner layouts are platform resources. |
| Resource reference scan | Passed | No missing app-owned strings, styles, colours or drawables were found in the static scan. |
| React Native TSX syntax | Passed | `App.tsx` was transpiled with the TypeScript compiler for syntax validation. |
| Supabase schema review | Passed statically | Tables, UUID parent-child relationship, RLS policies and client grants are included. SQL has not yet been executed in a student Supabase project. |
| Full Android Gradle build | Not verified | Preparation environment cannot access the Gradle distribution/dependency servers and has no installed Android SDK. |
| Expo type-check / dependency install | Not verified | Run `npm install`, `npx expo install --fix` and `npm run typecheck` on the student computer. |
| Emulator / device execution | Pending | Run and inspect both applications on the student's devices. |
| Supabase end-to-end integration | Pending | Execute the SQL, configure URL/publishable key, upload from Admin and retrieve from User app. |

## Validation smoke checks

1. Accepts `04/12/2026`.
2. Rejects the impossible date `31/02/2026`.
3. Rejects ISO date input where `DD/MM/YYYY` is required.
4. Rejects a single-digit day that does not match the required format.
5. Accepts 29 February in a leap year.
6. Rejects 29 February in a non-leap year.
7. Accepts an event with all required values and blank optional contact fields.
8. Rejects a blank event name.
9. Accepts a blank optional contact email.
10. Rejects a malformed email when supplied.
11. Rejects a malformed phone number when supplied.
12. Accepts one of the predefined Event Status values.
13. Rejects an unknown Event Status value.

## Required student-side verification

In Android Studio, complete Gradle Sync and run the Admin app. Then execute:

- `gradlew.bat testDebugUnitTest`
- `gradlew.bat connectedDebugAndroidTest`

For the React Native app, run:

- `npm install`
- `npx expo install --fix`
- `npm run typecheck`
- `npx expo start`

Record actual outcomes. Do not replace the pending results above with Passed until the commands and device checks have been completed.
