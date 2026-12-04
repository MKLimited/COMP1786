# COMP1786 Event Manager - User App (React Native / Expo)

This is the separate cross-platform user app for coursework features G-H. It reads published events from the same Supabase project used by the native Android Admin app and stores favourite IDs locally with AsyncStorage.

## Required software
- Node.js 22.13+ (Expo SDK 58 requirement)
- Android Studio Emulator or an Android phone with Expo Go compatible with SDK 58
- Supabase project created from the supplied `../Supabase/schema.sql`

## Setup
1. Copy `.env.example` to `.env`.
2. Set `EXPO_PUBLIC_SUPABASE_URL` and `EXPO_PUBLIC_SUPABASE_PUBLISHABLE_KEY` from Supabase Dashboard -> Integrations/Data API and Settings/API Keys.
3. Install packages: `npm install`.
4. Align Expo-native dependency versions: `npx expo install --fix`.
5. Start: `npx expo start` and launch on Android.

## Features present in this starter
- G: Fetch published events from Supabase; search by name/description; filter by date; view details.
- H: Add/remove favourites; persist favourite IDs locally with AsyncStorage; filter to favourite events.

If the Supabase values are not configured, the application displays a setup message instead of silently showing an empty successful result.

## Security note
Only the Supabase publishable key belongs in the mobile app. Never use a service-role or secret key in a client. The supplied demo SQL permits anonymous reads and demo writes for coursework convenience; before live deployment, require Supabase Auth and restrict write policies to an authenticated admin role.
