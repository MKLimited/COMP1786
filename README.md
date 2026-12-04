# COMP1786 - Mobile Application Design and Development

This repository contains the coursework applications and three Kotlin
native Android projects developed for the COMP1786 module.

## Repository Structure

- `Coursework/AndroidAdmin` - Native Android Admin application using Kotlin and XML.
- `Coursework/ReactNativeUser` - Cross-platform User application using React Native and Expo.
- `Coursework/Supabase` - Shared Supabase PostgreSQL schema and setup documentation.
- `Logbook/Exercise1_BMI_Kotlin` - BMI Calculator Android application.
- `Logbook/Exercise2_EventManager` - Event Manager Android application.
- `Logbook/Exercise3_AndroidPersistence` - Android Persistence application.
- `Reports` - Individual Coursework Report and CW2 Logbook.

## Main Coursework Architecture

The Admin application uses Kotlin, XML Views and Room.
The User application uses React Native with Expo.
Supabase PostgreSQL provides the shared cloud event database.

## Configuration

Do not commit private environment files or secret keys.
For React Native, copy `.env.example` to `.env` and configure
the Supabase Project URL and publishable key.

Never place a Supabase service-role key in a mobile application.

## Running the Applications

Open each Android project folder separately in Android Studio.
For the React Native application, install dependencies and run it
using the Expo development server.

Refer to the README file inside each project for detailed setup instructions.
