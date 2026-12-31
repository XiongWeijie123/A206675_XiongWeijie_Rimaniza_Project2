# EcoTrack — Project 2: Advanced Data, APIs & Sensor Integration (SDG 12)

**A206675_XiongWeijie_Rimaniza_Project2**
TM2213 Mobile Application Programming · Individual work

**Live e-Portfolio:** <https://xiongweijie123.github.io/A206675_XiongWeijie_Rimaniza_Project2/>

EcoTrack continues the SDG 12 (Responsible Consumption) theme from Project 1:
one logged water-saving action becomes a visible number on every screen. Project 2
adds the four technical pillars the brief asks for — **Room**, **Firestore**,
**REST API (Retrofit)** and a **hardware sensor (GPS)** — and two new screens.

---

## 1. Features (all four pillars)

| Pillar | Implementation | Where to see it |
|---|---|---|
| **Local persistence (Room)** | `EcoEntryEntity` / `ProfileEntity`, DAOs, `EcoTrackDatabase` (singleton), `EcoRepository` | Add an entry → kill the app → reopen: the entry, name and goal are still there |
| **Cloud (Firebase Firestore)** | `CommunityRepository` + `FirebaseConfig`, collection `community_bank`, `SnapshotListener` live feed | Community screen → **SHARE TO COMMUNITY BANK** → record appears in the feed |
| **Internet data (REST API)** | Retrofit `WeatherApi` → `https://api.open-meteo.com/v1/forecast`, Gson parsing, `WeatherRepository` | Live & Location screen → temperature, rain now/today, chance of rain |
| **Hardware sensor (GPS)** | `LocationProvider` using `LocationManager` (GPS provider preferred, network only when GPS is off, permission request in the screen) | Live & Location screen → **USE MY LOCATION** → coordinates shown, weather fetched for them |

The weather is used for a water decision: rain today → "let the garden get its
own water and skip watering".

## 2. Screens (9 — the brief asks for at least 7)

| # | Screen | Route | Role |
|---|---|---|---|
| 1 | Home menu | `home` | Dashboard + menu to all screens |
| 2 | Log an action | `log` | Form input — creates an entry (Room insert) |
| 3 | My history | `entries` | Summary list (Room Flow) with activity filters |
| 4 | Entry detail | `entry/{entryId}` | Item detail, delete (Room) |
| 5 | Statistics | `stats` | Calculation: totals, m³, CO₂ estimate, breakdown |
| 6 | Daily goal | `goals` | Editable target (Room `profile` row) |
| 7 | Profile | `profile` | Name (Room), submission details, reset |
| 8 | **Live & Location** | `weather` | **GPS sensor + Open-Meteo REST API** |
| 9 | **Community Water Bank** | `community` | **Firestore** share + live community feed |

The five bottom tabs stay Home / Log / History / Stats / Profile; Goals,
entry detail, Live & Location and Community are pushed screens from Home.

## 3. Architecture

```
                 ┌────────────────────────────────────────────┐
                 │            Compose screens (9)              │
                 └───────────────┬────────────────────────────┘
                                 │ collectAsStateWithLifecycle() / read state
                 ┌───────────────▼────────────────────────────┐
                 │            EcoViewModel (AndroidViewModel)   │
                 │  entries / profile  (StateFlow, Room)       │
                 │  weatherState, communityItems (mutableStateOf)│
                 └───┬────────────┬──────────────┬─────────────┘
                     │            │              │
        ┌────────────▼──┐  ┌──────▼───────┐  ┌───▼───────────────┐
        │ EcoRepository │  │WeatherRepository│ │CommunityRepository│
        │   (Room)      │  │  (Retrofit)  │  │   (Firestore)     │
        └───┬───────┬───┘  └──────┬───────┘  └───┬───────────────┘
            │       │             │              │
     EcoEntryDao ProfileDao  WeatherApi     FirebaseFirestore
        (entities: EcoEntryEntity, ProfileEntity)   │
            │                                  LocationProvider (GPS)
            └──────── Room: ecotrack.db ───────┘
```

The project root also contains `firebase.json` and `firestore.rules` for the
local Firestore emulator described below. All dependencies are created once in
`EcoTrackApplication` and reached by the ViewModel — no DI framework.

## 4. Setup and run

```bash
./gradlew :app:assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Verified with AGP 9.4.1, Kotlin 2.2.10, Compose BOM 2026.02.01, Room 2.8.5,
KSP 2.2.10-2.0.2, Retrofit 2.11.0, Firebase BoM 35.3.0, compileSdk 37, minSdk 24.

### Emulator GPS (for the sensor demo)

The emulator has no real GPS. After starting the app:

```bash
adb emu geo fix 101.6869 3.1390        # longitude latitude → Kuala Lumpur
```

Then on **Live & Location** tap **USE MY LOCATION** and allow the permission.
The app accepts a cached fix only for about one minute, so the fresh emulator
fix above is what gets sent to Open-Meteo. If there is still no fix, the
**USE KUALA LUMPUR (FALLBACK)** button fetches the same weather without
location permission.

### Firebase (the Community screen)

This snapshot is already configured for the real Firebase project
`ecotrack-a206675`:

- Android package name: `com.example.ecotrack`
- Firestore database: `(default)`, region `asia-southeast1`, test mode
- `USE_EMULATOR = false`
- Project id, Android app id and API key are in
  `app/src/main/java/com/example/ecotrack/data/cloud/FirebaseConfig.kt`

The Community screen now shows the shared total, the **SHARE TO COMMUNITY
BANK** button and the live feed. If you want to use a different Firebase
project:

1. Create a free project at <https://console.firebase.google.com>.
2. Add an Android app with package name `com.example.ecotrack`.
3. In **Project settings → General → Your apps** copy the `projectId`, `appId`
   (`mobilesdk_app_id`) and `apiKey` (`current_key`).
4. **Firestore Database → Create database**, start in **test mode**.
5. Paste the three values into `FirebaseConfig.kt` and rebuild.

### Firestore emulator (credential-free testing)

The same Firestore code can be tested without a cloud project. This is useful
while marking the code, but it is a local emulator, not the submitted cloud
backend. In `data/cloud/FirebaseConfig.kt` set `USE_EMULATOR = true`, then run
from this project folder:

```bash
firebase emulators:start --only firestore --project demo-ecotrack
```

The Android emulator reaches the host through `10.0.2.2:8080`. Set
`USE_EMULATOR = false` before recording the final VSR so the demo uses the real
Firebase project.

Demo rules (test mode, for the lab only — not production):

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /community_bank/{docId} {
      allow read, create, update: if true;
    }
  }
}
```

> No `google-services.json` is needed because Firebase is initialised manually
> from these three constants in `CommunityRepository`. That keeps the project
> buildable out of the box.

## 5. File map

```
app/src/main/java/com/example/ecotrack/
├── EcoTrackApplication.kt        Room + Retrofit + Firestore + LocationProvider
├── EcoTrackApp.kt                Scaffold: top bar, 5 tabs, NavHost
├── MainActivity.kt
├── data/
│   ├── EcoEntry.kt, EcoChallenge.kt, LogDraft.kt, ActivityTotal.kt, ProfileSettings.kt
│   ├── local/                    Room: EcoEntryEntity, ProfileEntity, DAOs, EcoTrackDatabase
│   ├── remote/                   WeatherModels.kt (DTOs), WeatherApi.kt (Retrofit)
│   └── cloud/                    FirebaseConfig.kt, CommunityItem.kt
├── location/LocationProvider.kt  GPS sensor (LocationManager)
├── repository/
│   ├── EcoRepository.kt          Room repository
│   ├── WeatherRepository.kt      Open-Meteo repository
│   └── CommunityRepository.kt    Firestore repository
├── navigation/                   EcoDestinations.kt, EcoNavHost.kt
├── data/cloud/                   FirebaseConfig.kt, CommunityItem.kt

├── ui/screens/                   9 screens (Home, LogEntry, Entries, EntryDetail,
│                                  Stats, Goals, Profile, Weather, Community)
├── ui/components/EcoComponents.kt
├── ui/theme/
└── viewmodel/EcoViewModel.kt
```

## 6. Rubric check (12 marks)

| Component | How it is covered |
|---|---|
| Live Q&A (8) — explain + modify Room, Retrofit/API, Sensor, Firebase, ViewModel | see README sections 1–4 and "Ten live-edit questions" below |
| e-Portfolio (4) — 7 mandatory elements | `eportfolio/` folder in the submission |

## 7. Ten live-edit questions the marker can ask

1. **Where is the Retrofit interface?** `data/remote/WeatherApi.kt` — `@GET("v1/forecast")` + `@Query` params.
2. **Where is the JSON parsed?** Gson converter → `WeatherResponse` → `WeatherRepository.forecast()` builds `WeatherInfo`.
3. **How does the sensor work?** `LocationProvider.currentLocation()`: permission check, a fix less than one minute old, else `requestLocationUpdates` with a 10 s latch. It prefers the GPS provider and only falls back to network when GPS is disabled.
4. **Where is the permission requested?** `WeatherScreen` — `rememberLauncherForActivityResult(RequestMultiplePermissions)` for FINE/COARSE location.
5. **How does Room persist data?** `EcoEntryEntity` + `EcoEntryDao` + `EcoTrackDatabase`; `EcoViewModel` collects `repository.entries`.
6. **How does Firestore work?** `CommunityRepository.share()` writes to `community_bank`; `observeLatest()` is a SnapshotListener returning the newest 30 records.
7. **What happens without internet?** Retrofit throws; `runCatching` → `WeatherUiState.Error`; Room still works offline.
8. **What happens without Firebase config?** `FirebaseConfig.isConfigured == false` → the Community screen shows the setup steps; no crash.
9. **Why `StateFlow` for entries and `mutableStateOf` for weather?** Room data is a long-lived stream shared across screens; weather is a one-shot request result owned by the ViewModel.
10. **Live edit drills:** change `WeatherApi.BASE_URL` / the `daily` fields; change `FEED_LIMIT` in `CommunityRepository`; change `ORDER BY id ASC` in `EcoEntryDao`; change the rain threshold in `WeatherRepository.adviceFor`; change `startDestination` in `EcoNavHost`.

## 8. AI assistance acknowledgement

Written with AI assistance for scaffolding and explanations; the student is
responsible for understanding and live-modifying all four pillars.
