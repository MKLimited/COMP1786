# COMP1786 Individual Coursework - Verification Plan

## Native Android Admin (Kotlin / XML)

### Feature A - Event management
- Save a valid Event with optional description/contact fields left blank.
- Reject each missing required field.
- Reject an impossible calendar date and malformed DD/MM/YYYY input.
- Accept valid optional email/phone values; reject malformed values when provided.
- Reject an Event with the same name and date, ignoring case.
- Confirm the review dialog shows the entered values; choose Go back and edit, then confirm save.
- Edit an Event and confirm its ID, cloud UUID and selected status are preserved.

### Features B-C - Sessions and relationships
- Add more than one Session to an Event.
- Verify Session name/time are required and the six allowed types are available.
- Edit and delete a Session.
- Confirm the dashboard session count changes after each operation.
- Delete an Event and confirm all child Sessions are deleted by the foreign key cascade.

### Feature D - Search
- Search Event by the first few characters of its name.
- Search Event by a word in its description.
- Search Session by name and description.
- Search by date only, organiser only and both criteria together.
- Open a search result and verify its full details or session details are shown.
- Test empty and no-match results.

### Feature E - Supabase upload
- With no network, verify the application reports that it cannot upload.
- With network but missing configuration, verify a configuration message is displayed.
- Execute the Supabase SQL and enter the project URL plus publishable key.
- Upload an Event with at least two Sessions.
- Verify corresponding rows exist in both Supabase tables and the Session foreign key equals the Event UUID.
- Repeat the upload after editing a record and verify the upsert updates rather than duplicates it.
- Confirm and document that local deletions are not yet propagated to the cloud.

### Feature F - Export
- Export an Event schedule containing multiple Sessions through the Android share chooser.
- Open the share content in another application and verify order, times, types, speaker and room.

## Cross-platform User app (React Native / Expo)
- Install dependencies with `npm install` and `npx expo install --fix`.
- Run `npm run typecheck`.
- Configure the same Supabase URL and publishable key as the Admin app.
- Verify upcoming Events load from the shared `events` table.
- Search by partial name/description and exact date.
- Open an Event detail view.
- Favourite/unfavourite an Event, enable favourites-only filter, close and reopen the app, and verify favourites persist.
- Test offline, empty, error, invalid date and no-match states.

## Device and accessibility coverage
- Test a compact phone and a larger phone/tablet-sized emulator.
- Test portrait and landscape orientation.
- Test larger system font size, keyboard visibility, long Event names and descriptions.
- Verify touch targets, labels, readable contrast and status cues that do not rely on colour alone.
