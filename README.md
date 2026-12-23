# FlixBus Departures

A one-screen timetable showing bus departures from **Berlin central bus station** for the next 2 hours.
Built with Kotlin Multiplatform and Compose Multiplatform: the UI and all logic are shared, so the same app runs on Android and iOS.

| Android | iOS | iOS in German |
|:---:|:---:|:---:|
| <img src="docs/screenshots/android-timetable.png" width="250" alt="Android: departures from Berlin central bus station with line codes, directions, times and expected times for delayed buses"> | <img src="docs/screenshots/ios-timetable.png" width="250" alt="iOS: the same departures list"> | <img src="docs/screenshots/ios-german.png" width="250" alt="iOS in German: interface and station names translated, for example Berlin ZOB and München ZOB"> |

| Loading | Error, with Retry | Dark mode (iOS) |
|:---:|:---:|:---:|
| <img src="docs/screenshots/android-loading.png" width="250" alt="Android: green header titled Departures with a loading spinner"> | <img src="docs/screenshots/android-error.png" width="250" alt="Android: message saying departures couldn't be loaded, with a green Retry button"> | <img src="docs/screenshots/ios-dark.png" width="250" alt="iOS in dark mode: the departures list in light text on a dark background under the green header"> |

## Features

- **Timetable**: line code, direction and departure time for every bus in the next 2 hours, earliest first.
- **Station time zone**: times are always shown in the station's time zone (`Europe/Berlin`), never the device's. A phone set to New York still shows Berlin times.
- **Delays**: when real-time data says a bus is at least a minute late, the row also shows the expected time ("Expected 15:10"). Late buses scheduled before the 2-hour window are still listed, because the API returns them.
- **Refresh**: pull to refresh. If a refresh fails, the current list stays on screen and a short message appears.
- **States**: loading, error with a Retry button, and "No departures in the next 2 hours".
- **Languages**: English, German, French, Polish, Ukrainian, Slovak and Spanish. Station and direction names come translated from the API too, because every request sends the device language.
- **Accessibility**:
  - Screen readers read each row as one sentence, e.g. "Line N3260 to Amsterdam Sloterdijk, departs 08:20, delayed, expected 15:10".
  - A "Refresh departures" accessibility action replaces the pull gesture for TalkBack, VoiceOver and Switch Access users.
  - Text scales with the system setting without being cut off.

## Setup

The timetable API key is kept out of git. Add it to `local.properties` in the project root (create the file if needed):

```properties
flixbus.apiKey=<your API key>
```

The build stops with a message naming this step if the key is missing. At build time, the `generateApiConfig` task in `shared/build.gradle.kts` turns it into a constant.

## Running the apps

- **Android**: use the `androidApp` run configuration in Android Studio, or `./gradlew :androidApp:installDebug`.
- **iOS**: open [`iosApp/iosApp.xcodeproj`](./iosApp) in Xcode and run the `iosApp` scheme.

Supported versions: **Android 11+** (API 30) and **iOS 18.2+**.

## Versioning

Version names follow [semantic versioning](https://semver.org) (`MAJOR.MINOR.PATCH`): `versionName` in `androidApp/build.gradle.kts` and `MARKETING_VERSION` in `iosApp/Configuration/Config.xcconfig`. The build numbers next to them (`versionCode`, `CURRENT_PROJECT_VERSION`) go up by one for every release.

## Tests

| Command | What runs |
|---|---|
| `./gradlew :shared:testAndroidHostTest` | Shared unit tests on the JVM |
| `./gradlew :shared:iosSimulatorArm64Test` | The same shared unit tests on the iOS simulator |
| `./gradlew :shared:connectedAndroidDeviceTest` | Compose UI tests plus the shared tests; needs a running emulator or device set to English |

- **Shared unit tests** (`shared/src/commonTest`):
  - **Repository:** request URL, parameters and language header; JSON parsing against a trimmed real response; HTTP errors.
  - **Use case:** the 2-hour window and sorting.
  - **ViewModel:** times formatted in the station's time zone (tested with a non-Berlin zone), the error and retry flow, and a failed refresh keeping the list.
- **UI tests** (`shared/src/androidDeviceTest`):
  - pull-to-refresh, including on an empty list;
  - the error screen and Retry;
  - the screen-reader description and the Refresh accessibility action.

## Architecture

MVVM with a single immutable UI state and one-way data flow. All code lives in `shared/src/commonMain/kotlin/com/flixbus/testapp/`:

| Package | Contents |
|---|---|
| `data/network` | Ktor client setup, response models (only the fields the app uses) |
| `data` | `TimetableRepositoryImpl` (API call) and `TimetableMapper` (response → domain) |
| `domain` | `Departure`, `StationTimetable`, the `TimetableRepository` interface and `GetUpcomingDeparturesUseCase` (2-hour window, sorting) |
| `presentation` | `TimetableViewModel` (exposes one `StateFlow<TimetableUiState>`), `TimetableUiMapper` (formats times in the station's zone), `TimetableScreen` (Compose UI) |
| `di` | Koin module |


## Things to improve

- **Contrast:** white text on the green header and Retry button has a contrast ratio of 1.7:1, below the WCAG 4.5:1 minimum.
- **API assumption:** a response without a `rides` list is treated as "no departures"; a real empty window hasn't been observed.
- **Modularization:** current implementation allows to keep it simple in separate directories, but with scale we might want to extract feature/layers to separate modules/libraries
- **App Icon:** add real product icon instead of template icon
- **Release signing:** add release builds signing for proper app/play-store release process
- **Caching/offline first:** could be useful, but users may prefer having accurate, up-to-date information - or no information at all - rather than relying on potentially outdated cached data. Ultimately, it depends on the business decision.
- **Periodic data fetch:** if user stays on the screen it may be useful to add periodic updates, so user has more accurate information
