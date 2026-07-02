# ABUZYRiKvino

![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-Jetpack%20Compose-3DDC84?logo=android&logoColor=white)
![Build](https://img.shields.io/badge/Build-GitHub%20Actions-informational)
![Release](https://img.shields.io/badge/Release-v1.0.0-blue)
![License](https://img.shields.io/badge/License-MIT-green)

Wine catalog Android demo app with search, filters, favorites, reviews, and DataStore.

## Who This Project Is For

- UI/catalog demo scenarios;
- recruiters evaluating Compose navigation and screen design;
- clients who need a shopping or catalog app prototype with local state.

## Key Features

- home screen with featured wines and categories;
- searchable catalog with filters;
- wine details with reviews and descriptions;
- favorites with local persistence;
- profile and simple user-centric screens.

## Stack

- Kotlin
- Jetpack Compose
- Material 3
- Navigation Compose
- DataStore
- Coil

## Architecture

```text
UI -> ViewModel -> Repository -> DataStore / in-memory state
```

## Screenshots

Screenshot folder:

- [docs/screenshots](docs/screenshots/README.md)

Suggested captures:

- home
- catalog
- details
- favorites
- profile

## GIF Or Video Demo

- APK is available through GitHub Releases

## Installation And Run

```bash
git clone https://github.com/agaidarovdawlet-web/ABUZYRiKvino.git
cd ABUZYRiKvino
./gradlew assembleDebug
```

APK path:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Project Structure

```text
app/src/main/java/com/example/abuzyrikvino/
├── data/
├── model/
├── navigation/
├── ui/
└── viewmodel/
```

## What I Implemented Personally

- catalog UI and navigation flow;
- filter and favorites logic;
- wine details and review flow;
- DataStore-based local persistence;
- release workflow for APK publishing.

## Status

Portfolio/demo project focused on UI, navigation, catalog flows, and local state handling.

## Plans

- add screenshots and video demo;
- extend review management;
- add tests for filtering and favorites behavior.
