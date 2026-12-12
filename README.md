# Lithuania Hydro Map (`MapApp`)

An Android application built with Kotlin and Jetpack Compose that displays hydrological monitoring stations across Lithuania on an interactive Google Map, gated behind Firebase email/password authentication.

## Table of Contents

- [What the App Does](#what-the-app-does)
- [Screenshots](#screenshots)
- [Tech Stack](#tech-stack)
- [Setup](#setup)
  - [Prerequisites](#prerequisites)
  - [1. Clone & Open the Project](#1-clone--open-the-project)
  - [2. Firebase Setup](#2-firebase-setup)
  - [3. Google Maps Setup](#3-google-maps-setup)
  - [4. Build & Run](#4-build--run)
- [How to Use](#how-to-use)
  - [Sign In or Register](#sign-in-or-register)
  - [Explore Hydrological Stations](#explore-hydrological-stations)
  - [Search & Filter](#search--filter)
  - [View Station Details](#view-station-details)
- [Data Source & Attribution](#data-source--attribution)

---

## What the App Does

**Lithuania Hydro Map** (`com.example.mapapp`) lets authenticated users browse and inspect hydrological monitoring stations throughout Lithuania:

- **Authentication-gated access**: Users must sign in or register using Firebase Authentication (email and password) before the app fetches hydrological station data (`AuthGatedHydroStationsRepository` blocks API requests when no user is signed in).
- **Interactive map of Lithuania**: Displays all stations with valid coordinates as markers on Google Maps, initially centered over Lithuania (`55.1694, 23.8813`).
- **Live search & water-body filtering**: Filter stations in real time by station name, or narrow results to a specific river, lake, or water body using either the filter dropdown menu or horizontal filter chips.
- **Automatic camera framing**: Smoothly animates the map camera to fit all currently filtered markers (or zooms directly onto a single matching station).
- **Station detail cards**: Tapping any marker reveals a bottom card with the station's name, water body, station code, and geographic coordinates.
- **On-demand refresh & sign out**: Refresh the station list from the server at any time or log out to return to the authentication screen.

---

## Screenshots

> **Note:** Capture screenshots from an Android device or emulator and save them under `docs/screenshots/` using the filenames below so they render automatically here.

| Login Screen | Register Screen |
| :---: | :---: |
| ![Login screen](docs/screenshots/auth-login.png) | ![Register screen](docs/screenshots/auth-register.png) |
| *Email/password sign-in with mode toggle* | *Account creation with password confirmation* |

| Map Overview | Filtered Map & Station Details |
| :---: | :---: |
| ![Map overview](docs/screenshots/map-overview.png) | ![Station details](docs/screenshots/map-station-details.png) |
| *Hydrological station markers across Lithuania* | *Water-body filtering and bottom station details card* |

---

## Tech Stack

- **Language & UI**: Kotlin, Jetpack Compose, Material 3 (`androidx.compose.material3`, `material-icons-extended`)
- **Architecture**: MVVM (`AuthViewModel`, `MapViewModel`) with `StateFlow` and manual dependency injection via `AppContainer`
- **Authentication**: Firebase Authentication (`com.google.firebase:firebase-auth` via Firebase BoM)
- **Maps**: Google Maps Compose (`com.google.maps.android:maps-compose`) & Maps SDK for Android
- **Networking & JSON**: OkHttp (`com.squareup.okhttp3:okhttp`) & `kotlinx-serialization-json`
- **Android SDK**: `minSdk 24`, `compileSdk 37`, `targetSdk 37`, Java 11

---

## Setup

### Prerequisites

- **Android Studio** (latest stable version supporting AGP 9.x / Kotlin 2.2.x)
- **JDK 11** or higher
- An Android device or emulator with **Google Play Services** installed (required by Google Maps and Firebase Auth) and internet access
- A **Firebase project** and a **Google Cloud project** with Maps SDK for Android enabled

### 1. Clone & Open the Project

1. Clone the repository and open the `MapApp` directory in Android Studio.
2. Let Gradle sync the project dependencies.

### 2. Firebase Setup

The app uses **Firebase Authentication (Email/Password)** via `app/google-services.json` and the `com.google.gms.google-services` Gradle plugin.

If you are connecting the app to your own Firebase project:

1. Go to the [Firebase Console](https://console.firebase.google.com/) and create a new project (or select an existing one).
2. Add an **Android app** with the package name:
   ```text
   com.example.mapapp
   ```
   *(This matches `applicationId` in `app/build.gradle.kts`.)*
3. Download the `google-services.json` file and place it at:
   ```text
   app/google-services.json
   ```
4. In the Firebase Console, go to **Build → Authentication → Sign-in method**.
5. Enable the **Email/Password** sign-in provider and save your changes.

### 3. Google Maps Setup

The Google Maps API key is injected into `app/src/main/AndroidManifest.xml` (`com.google.android.geo.API_KEY`) using the `MAPS_API_KEY` property from `local.properties` (which is excluded from Git via `.gitignore`).

1. Open the [Google Cloud Console](https://console.cloud.google.com/) and select your project.
2. Navigate to **APIs & Services → Library**, search for **Maps SDK for Android**, and click **Enable**.
3. Go to **APIs & Services → Credentials** and create an **API key**.
   - *(Recommended)* Restrict the key to **Android apps** using package name `com.example.mapapp` and your debug/release SHA-1 signing certificate fingerprint.
4. Open (or create) `local.properties` in the root of the project (`MapApp/local.properties`) and add your key alongside `sdk.dir`:
   ```properties
   sdk.dir=C\:\\Users\\<your-username>\\AppData\\Local\\Android\\Sdk
   MAPS_API_KEY=YOUR_GOOGLE_MAPS_API_KEY
   ```
5. Sync Gradle (`File → Sync Project with Gradle Files`) so `app/build.gradle.kts` picks up `MAPS_API_KEY`.

> **Tip:** Without a valid `MAPS_API_KEY` in `local.properties`, the app will compile, but Google Maps tiles will appear blank.

### 4. Build & Run

From Android Studio, select a device/emulator and click **Run**, or use the Gradle wrapper from the project root:

```powershell
# Build debug APK
.\gradlew.bat assembleDebug

# Run unit tests
.\gradlew.bat test
```

*(On macOS/Linux, use `./gradlew` instead of `.\gradlew.bat`.)*

---

## How to Use

### Sign In or Register

When you launch the app without an active session, you are presented with the **Lithuania Hydro Map** authentication screen:

1. Choose **Log In** or **Register** using the segmented toggle at the top of the card.
2. Enter a valid **Email** address.
3. Enter a **Password** (minimum **6 characters**). Tap the eye icon on the right to show or hide the password.
4. If registering a new account, enter the same password in **Confirm password** and tap **Create Account**. Otherwise, tap **Log In**.
5. Once authenticated, the app automatically transitions to the map screen and loads hydrological stations.

### Explore Hydrological Stations

The top floating panel displays:
- **Title & Status**: `Hydrological Stations`, your signed-in email, and the number of stations currently shown on the map.
- **Refresh button** (circular arrow icon): Re-fetches the latest station list from the LHMT API.
- **Log out button** (exit icon): Signs out of Firebase Authentication and returns to the login screen.

Use standard Google Maps gestures (pinch to zoom, drag to pan) or the on-screen zoom controls and compass to navigate around Lithuania.

### Search & Filter

You can combine name search and water-body filtering:

- **Search by station name**: Type into the **Search station by name** field to filter markers in real time (case-insensitive). Tap the **×** button inside the field to clear the search text.
- **Filter by water body**:
  - Tap the **Filter** icon beside the search field to choose **All water bodies** or a specific water body from the dropdown menu, **or**
  - Scroll and tap a chip in the horizontal **water-body chip row** below the top card (`All (<count>)` or a specific river/lake/water body; tapping an active chip again clears the filter).
- **Camera auto-fit**: Whenever filters change, the map automatically adjusts to frame all matching stations (or zooms into a single station if only one matches).
- **Empty results**: If no stations match your search and filter combination, a banner appears with a **Clear** button to reset all filters.
- **Network errors**: If loading stations fails, an error banner appears with a **Retry** button.

### View Station Details

1. Tap any red marker on the map to select that station.
2. A **Station Details** card slides up from the bottom showing:
   - **Station name**
   - **Water body** (`Water body: <name>`)
   - **Station code & coordinates** (`Code: <code> · <latitude>, <longitude>`)
3. Tap the **×** button on the card or tap anywhere on the empty map to close the card.

---

## Data Source & Attribution

Hydrological station data is provided by the **Lithuanian Hydrometeorological Service (LHMT)** (*Lietuvos hidrometeorologijos tarnyba*):

- **Provider**: [Lithuanian Hydrometeorological Service (LHMT)](https://www.meteo.lt/)
- **API Endpoint**: [`https://api.meteo.lt/v1/hydro-stations`](https://api.meteo.lt/v1/hydro-stations) (`https://api.meteo.lt/`)
- **Fields used**: `code`, `name`, `waterBody` (defaults to `"Unknown"` if omitted/blank), and `coordinates` (`latitude`, `longitude`; stations missing coordinates are skipped).

Please credit **LHMT (Lietuvos hidrometeorologijos tarnyba)** when using or redistributing data retrieved from this service, in accordance with LHMT's open data terms.
