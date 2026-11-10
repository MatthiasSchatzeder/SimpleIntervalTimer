# Simple Interval Timer

This demo project is a simple interval workout timer which lets you define, save and start time
intervals with work and rest durations.

The goal of this project was to follow the android app architecture guidelines and use cutting-edge
android frameworks, libraries and principles. Some of which are:

- Jetpack Compose
- Material 3
- Android Navigation Component (with Jetpack Compose)
- DataStore with Kotlin serialization
- Media3 ExoPlayer
- ViewModel (MVVM architecture)
- Single source of truth with Unidirectional Data Flow

## Building

Use JDK 17 or 21 and install Android SDK Platform 37. The Gradle wrapper supplies
Gradle 9.9.0; the Android Gradle plugin is 9.5.1. The project uses AGP's built-in
Kotlin support, with Kotlin 2.4.21 for the compiler and compiler plugins.

```sh
./gradlew :app:assembleDebug :app:lintDebug
```

## Local storage

Saved intervals are immutable, serializable records with UUID string identifiers.
They are stored in `datastore/stored-time-intervals.json` in the app's private files
directory. All screens share one DataStore instance, and inserts, edits and deletes
use atomic `updateData` operations so concurrent changes do not overwrite each other.

Existing quick-start settings continue to use `datastore/timer-settings.json`.
Realm is no longer used: legacy Realm files are ignored, and saved intervals start
empty after upgrading from a Realm-based version. There is no legacy-data import.

## Roadmap

Some improvements that are planned:

- Settings page to customize the timer's color and sound
- Timer controllable via notification center
- (Picture in Picture mode)
