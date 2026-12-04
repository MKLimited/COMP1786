# Supabase setup for COMP1786 Event Manager

1. Create a Supabase project.
2. Open SQL Editor and run `schema.sql`.
3. Copy the Project URL and publishable key from the project API settings.
4. Place the URL and publishable key in AndroidAdmin `SupabaseConfig.kt` and ReactNativeUser `.env`.
5. Do not copy a `service_role` or secret key into either mobile app.

## Table mapping

- `public.events`: UUID `id`, name, date, location, organiser, type, status, optional description and contact fields, updated timestamp.
- `public.sessions`: UUID `id`, UUID `event_id` referencing `events.id` with `ON DELETE CASCADE`, name, time, optional speaker/room/description, session type and updated timestamp.

## Demonstration access policy warning

The supplied SQL enables RLS and grants the mobile clients SELECT, INSERT and UPDATE for a coursework demonstration. Anonymous write policies are intentionally permissive so the Admin uploader can be demonstrated without a separate authentication flow. This configuration is not suitable for public production. For deployment, require Supabase Auth, create admin-specific policies, minimise public columns, and add automated RLS allow/deny tests.
