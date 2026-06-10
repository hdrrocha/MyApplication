# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

**KMP Task List Cloud** — a Kotlin Multiplatform to-do app targeting **Android, iOS and
Desktop (JVM)**, with shared UI in **Compose Multiplatform**. Two screens: task list and
task detail. Local persistence is **Room (KMP)**; DI is **Koin**. Sync to **Firebase
Firestore** (Android/iOS) is *cloud-ready but not yet wired* — see "Cloud" below. Today the
app runs **local-only** on all three targets (Room is the source of truth).

### Modules

```
:shared      KMP module — domain, data (Room-KMP), ui (Compose Multiplatform), di (Koin).
             Targets: androidLibrary, jvm("desktop"), iosArm64, iosSimulatorArm64.
:app         Android application — thin host: MainActivity (setContent { App() }) +
             TodoApplication (initKoin { androidContext }). Depends on :shared.
:desktopApp  Compose Desktop app (KMP jvm target) — Main.kt: initKoin() + Window { App() }.
iosApp/      Swift glue (iOSApp.swift, ContentView.swift) — the Xcode project must be
             created once; see iosApp/README.md. Entry point is shared's MainViewController().
```

## Build & run

Always export the Android Studio JDK first — the build fails on other JDKs:

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"

# Shared (all targets compile) + common unit tests
./gradlew :shared:assemble
./gradlew :shared:desktopTest              # JVM unit tests (commonTest runs here)

# Android
./gradlew :app:assembleDebug
./gradlew :app:installDebug                # on a running emulator/device

# Desktop
./gradlew :desktopApp:run

# iOS — needs Xcode + network for the Kotlin/Native (konan) toolchain
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
```

Run a single shared unit test:

```bash
./gradlew :shared:desktopTest --tests "com.example.myapplication.data.TaskRepositoryImplTest"
```

> **iOS / konan note:** the first native build downloads the Kotlin/Native toolchain
> (~300 MB). On a constrained network this times out — build iOS on a machine with Xcode
> and a normal connection.

## Build toolchain gotchas (AGP 9 + built-in Kotlin + KMP)

This project uses **AGP 9.0.1 / Gradle 9.4.1**, which ships **Kotlin built in (KGP 2.2.10)**.
This breaks several normally-routine setup steps:

- **Built-in Kotlin/AGP plugins are already on the classpath → apply them WITHOUT a version.**
  `kotlin-multiplatform` and `android-kotlin-multiplatform-library` are declared version-less
  in `libs.versions.toml`; requesting a version fails with *"already on the classpath with an
  unknown version, so compatibility cannot be checked."*
- **Android target in a KMP module is NOT `com.android.library` + `androidTarget()`.** Since
  AGP 9, that combo is rejected (*"not compatible with org.jetbrains.kotlin.multiplatform"*).
  Use the **`com.android.kotlin.multiplatform.library`** plugin with the **`androidLibrary { }`**
  DSL (namespace/compileSdk/minSdk) inside the `kotlin { }` block instead.
- **Do NOT apply `org.jetbrains.kotlin.android`** (same `kotlin` extension clash as above).
- External (non-built-in) plugins are applied **with** a version: `org.jetbrains.compose`
  (Compose Multiplatform), `com.google.devtools.ksp` (`2.2.10-2.0.2`), `androidx.room`.
- `gradle.properties` keeps `android.disallowKotlinSourceSets=false` (KSP registers generated
  sources via `kotlin.sourceSets`, blocked by default under built-in Kotlin).
- **Hilt is gone** — replaced by Koin (multiplatform). Do not reintroduce Hilt.

All versions live in `gradle/libs.versions.toml`. Several KMP/CMP/Room-KMP/Koin versions are
on the bleeding edge for AGP 9 — if a version fails to resolve, bump it (Studio usually
suggests the compatible one).

## Architecture

Clean Architecture + MVI, all in `:shared` under `com.example.myapplication`. Dependency
rule: **`domain` depends on nothing** (pure Kotlin + coroutines + kotlinx-datetime — no
Android/Room/Compose imports); `data` and `ui` depend on `domain`.

```
shared/commonMain/
  domain/   model/Task (pure), repository/TaskRepository (interface), usecase/* (plain
            constructors, invoked via operator fun invoke — no annotations)
  data/     Room-KMP: TaskEntity / TaskDao / TodoDatabase (@ConstructedBy +
            expect object TodoDatabaseConstructor); buildTodoDatabase() (BundledSQLiteDriver);
            repository/TaskRepositoryImpl; mapper/TaskMappers; remote/RemoteTaskDataSource
  ui/       App() root; list/ and detail/ features; nav/; theme/ (Compose Multiplatform)
  di/       Koin: dataModule, domainModule, viewModelModule, initKoin(); expect val platformModule
shared/{androidMain,desktopMain,iosMain}/   actual platformModule (per-platform Room builder)
```

Key rule enforced by code review: **`TaskEntity` (Room) never leaves the `data` layer.**
ViewModels and Composables only see `domain.model.Task`. `TaskRepositoryImpl` maps between
them and assigns `createdAt` (via `kotlinx.datetime.Clock`) for new tasks (a domain `Task`
with `createdAt == 0L` is treated as new), then push-throughs each write to the
`RemoteTaskDataSource`.

### MVI per screen

Each feature (`ui/list`, `ui/detail`) has a `*Contract.kt` defining:
- **`*UiState`** — one immutable data class, exposed as a single `StateFlow` from the ViewModel.
- **`*Intent`** (sealed) — every UI action enters through `viewModel.onEvent(intent)`.
- **`*Effect`** (sealed, list screen only) — one-shot side effects (navigation, snackbar) sent
  over a `Channel` and collected in the stateful Composable via `repeatOnLifecycle`. Not part
  of `UiState`.

Each screen splits into a **stateful** wrapper (`TaskListScreen` — wires `koinViewModel()`,
collects state + effects) and a **stateless** `*Content(uiState, onEvent, ...)` Composable.
Keep new screens to this shape. Strings come from **Compose Resources**
(`shared/src/commonMain/composeResources/values/strings.xml`, accessed via
`stringResource(Res.string.x)`).

### Koin wiring

- `initKoin(config)` (in `di/DiModules.kt`) starts Koin with `platformModule, dataModule,
  domainModule, viewModelModule`. Android passes `androidContext(...)` via the config lambda;
  Desktop/iOS call `initKoin()` with no config.
- `dataModule` provides `TaskDao` (from `TodoDatabase`), binds `TaskRepositoryImpl` →
  `TaskRepository`, provides the app-scoped `CoroutineScope` behind `applicationScopeQualifier`,
  and the `RemoteTaskDataSource` (currently `LocalOnlyRemoteTaskDataSource`).
- `expect val platformModule` provides the per-platform `TodoDatabase` (Android needs Context;
  Desktop uses `~/.kmptasklistcloud/todo.db`; iOS uses the Documents dir).
- ViewModels are plain classes provided via Koin's `viewModel { }` DSL and obtained with
  `koinViewModel()`. `SavedStateHandle` is resolved by Koin inside the `viewModel { }` block.
- No manual DI / factory / service locator — do not reintroduce one.

### Detail screen specifics

`TaskDetailViewModel` keeps the edit draft in `SavedStateHandle` (survives rotation + process
death) and derives `uiState` by `combine`-ing the title/description state flows. There is **no
save button**: persistence happens in `onCleared()` via the app-scoped `CoroutineScope` (so it
completes after the ViewModel is gone), and a draft blank in both title and description is
discarded (deleting the existing task if any).

## Cloud (Firestore) — pending Phase 6

The data layer is cloud-ready: `data/remote/RemoteTaskDataSource` is the backend-agnostic
sync interface, wired into `TaskRepositoryImpl` (push-through on every write). Today it's the
no-op `LocalOnlyRemoteTaskDataSource`. To wire Firestore: add the GitLive Firebase SDK
(`dev.gitlive:firebase-firestore`/`firebase-auth`, already in the catalog), implement
`RemoteTaskDataSource` in `androidMain`/`iosMain`, bind it in `platformModule`, and add
`google-services.json` (Android) / `GoogleService-Info.plist` (iOS). **Desktop stays
local-only** (GitLive Firestore has no solid JVM target).
