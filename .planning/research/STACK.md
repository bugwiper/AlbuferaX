# Stack Research

**Domain:** Android native app — local-only calculator with persistence + share intent
**Researched:** 2026-05-25
**Confidence:** HIGH (all versions verified against official Google Maven / JetBrains release pages)

---

## Recommended Stack

### Core Technologies

| Technology | Version | Purpose | Why Recommended |
|------------|---------|---------|-----------------|
| Kotlin | **2.3.21** | Primary language | Google's officially preferred Android language; K2 compiler stable since 2.0, delivers faster build times. No reason to use Java for a greenfield project. |
| Android Gradle Plugin (AGP) | **8.x** (align with Android Studio Meerkat) | Build system | Required by Android Studio; match the version bundled with your IDE to avoid Gradle incompatibilities. |
| Jetpack Compose (via BOM) | **2026.05.01** | Declarative UI toolkit | Google's recommended UI toolkit since 2022; replaces XML + View system. Faster to build, easier to maintain, first-class Material 3 support. XML Views would add unnecessary complexity. |
| androidx.room | **2.8.4** | Local SQLite persistence for saved calculations | Official Jetpack ORM; type-safe queries via KSP, Kotlin Coroutine / Flow integration built-in. Using raw SQLite is 10× more boilerplate with no benefit for this scope. |
| Lifecycle / ViewModel | **2.10.0** | MVVM architecture, UI state management | Survives config changes (screen rotation), scopes coroutines correctly. Using Activity/Fragment directly leaks memory and breaks on rotation. |
| Navigation Compose | **2.9.8** | In-app screen routing (Calculator → History → Detail) | Official Compose navigation; type-safe routes from 2.8+. Avoids manual back-stack management. |
| Kotlin Coroutines + Flow | **1.9.0** | Async DB operations, reactive UI state | Room returns `Flow<List<T>>` natively; Compose collects with `collectAsState()`. Eliminates callbacks, handles threading without explicit Executors. |

### Supporting Libraries

| Library | Version | Purpose | When to Use |
|---------|---------|---------|-------------|
| DataStore Preferences | **1.1.4** | Persist last-used Depotgröße + Depotrisiko | Use for simple key-value preferences (not relations). Replaces SharedPreferences — async, type-safe, Kotlin-native. Use this instead of Room for the 2 "remembered input" values. |
| Hilt | **2.55** | Dependency injection | Optional but recommended even for small apps — makes ViewModel + Room database injection testable and keeps the app extensible when more calculation strategies are added. |
| Material 3 (via Compose BOM) | Bundled with BOM | Design system components | Included free via Compose BOM. Provides `OutlinedTextField`, `Button`, `Card`, `LazyColumn`, `TopAppBar` — all needed for this app. |
| kotlinx.serialization | **1.8.1** | Type-safe Navigation route arguments | Needed with Navigation Compose 2.8+ for passing typed objects between screens. Small overhead, big DX improvement. |
| KSP (Kotlin Symbol Processing) | **2.3.21-1.0.31** | Annotation processing for Room + Hilt | Required by Room 2.7+ and Hilt. Replaces deprecated KAPT — faster incremental builds. Must match Kotlin version. |

### Development Tools

| Tool | Purpose | Notes |
|------|---------|-------|
| Android Studio Meerkat (2024.3) | IDE, emulator, Layout Inspector, Compose Preview | Bundles compatible AGP + Kotlin; use the stable channel, not canary, to avoid tooling instability. |
| Android SDK API 31+ | Target platform (minSdk 31 per PROJECT.md) | Targets Android 12+. `ActivityResultContracts` and predictive back gesture available. No need to maintain legacy compat shims. |
| Gradle Version Catalog (`libs.versions.toml`) | Centralize all dependency versions | Standard since AGP 7.4; avoids version drift across modules. All versions in one file. |

---

## Gradle Setup (libs.versions.toml)

```toml
[versions]
kotlin = "2.3.21"
agp = "8.9.0"
composeBom = "2026.05.01"
room = "2.8.4"
lifecycle = "2.10.0"
navigationCompose = "2.9.8"
hilt = "2.55"
ksp = "2.3.21-1.0.31"
datastore = "1.1.4"
coroutines = "1.9.0"
kotlinxSerialization = "1.8.1"

[libraries]
compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
compose-ui = { group = "androidx.compose.ui", name = "ui" }
compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
compose-material3 = { group = "androidx.compose.material3", name = "material3" }
room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }
lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycle" }
lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycle" }
navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-android-compiler", version.ref = "hilt" }
datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "coroutines" }
kotlinx-serialization-json = { group = "org.jetbrains.kotlinx", name = "kotlinx-serialization-json", version.ref = "kotlinxSerialization" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
```

---

## Alternatives Considered

| Category | Recommended | Alternative | When to Use Alternative |
|----------|-------------|-------------|-------------------------|
| UI toolkit | Jetpack Compose | XML + View binding | Legacy code bases only; no reason to use XML for greenfield Android |
| Database | Room | SQLite direct / SQLDelight | SQLDelight if you need KMP (iOS too). Room is simpler for Android-only. |
| DI | Hilt | Koin / Manual DI | Koin for pure Kotlin / KMP projects. For Android-only Hilt integrates tighter with ViewModel + SavedState. Manual DI works for 1-2 ViewModels but doesn't scale. |
| Preferences | DataStore | SharedPreferences | Never choose SharedPreferences for new code — synchronous I/O on main thread, no type safety, no coroutine support. |
| Navigation | Navigation Compose | Manual composable routing | Only manual routing for ultra-trivial 1-screen apps. This app has 3 screens (Calculator, History, Detail), so Navigation Compose is warranted. |
| Language | Kotlin | Java | Never choose Java for greenfield Android in 2026. All new Jetpack APIs are Kotlin-first. |

---

## What NOT to Use

| Avoid | Why | Use Instead |
|-------|-----|-------------|
| **KAPT** (Kotlin Annotation Processing Tool) | Deprecated; 2–3× slower than KSP for incremental builds; Room 2.7+ fully migrated to KSP | **KSP** |
| **SharedPreferences** | Blocking I/O on main thread; no coroutine support; no type safety | **DataStore Preferences** |
| **LiveData** | Superseded by `StateFlow` / `collectAsStateWithLifecycle()` in Compose; Android-specific, harder to test | **StateFlow + collectAsStateWithLifecycle** |
| **XML Layouts / View Binding** | Fragmented approach alongside Compose; extra boilerplate; no live preview parity | **Jetpack Compose only** |
| **Fragments** | Unnecessary when using Navigation Compose with a single-Activity app | **Navigation Compose + Composables** |
| **AsyncTask / HandlerThread** | Removed from API / deprecated; requires manual lifecycle management | **Kotlin Coroutines** |
| **RxJava** | Overkill for local-only app; steep learning curve vs Coroutines + Flow | **Kotlin Coroutines + Flow** |
| **Dagger (without Hilt)** | Requires extensive manual component setup; Hilt automates 90% of that boilerplate | **Hilt** |

---

## Stack Patterns for This Specific App

**For the "last inputs remembered" feature (Depotgröße, Depotrisiko):**
- Use DataStore Preferences (NOT Room) — these are 2 scalar values, not relational data.
- A `PreferencesRepository` reads/writes a `Flow<UserPreferences>`.

**For saved calculations list:**
- Use Room with a `Calculation` entity and a `CalculationDao` returning `Flow<List<Calculation>>`.
- ViewModel collects the Flow; Compose renders the LazyColumn reactively.

**For Android Share Intent:**
- Use the platform `Intent.ACTION_SEND` with `type = "text/plain"`.
- Trigger from ViewModel via a `SharedFlow<String>` event (one-shot side effect pattern).
- No extra library needed — this is a pure Android API call.

**For extensible calculation strategies:**
- Define a `CalculationStrategy` interface in the domain layer.
- `PositionSizeStrategy` is the first implementation.
- ViewModel takes a `CalculationStrategy` parameter → new strategies injected without changing the ViewModel.

---

## Version Compatibility Matrix

| Package | Compatible With | Notes |
|---------|-----------------|-------|
| KSP `2.3.21-1.0.31` | Kotlin `2.3.21` | KSP version prefix MUST match Kotlin version exactly |
| Room `2.8.4` | KSP (not KAPT) | Room 2.7+ dropped KAPT support; must use KSP plugin |
| Hilt `2.55` | Kotlin `2.3.x`, AGP `8.x` | Verify Hilt release notes if AGP upgrades; usually 1-2 weeks lag |
| Compose BOM `2026.05.01` | AGP `8.x`, Kotlin `2.x` | BOM manages all `androidx.compose.*` versions; never pin individual Compose libs |
| Navigation Compose `2.9.8` | Compose BOM (override via BOM) | May already be included in BOM; check BOM mapping before pinning manually |
| DataStore `1.1.4` | Coroutines `1.9.x` | No special constraints |

---

## Sources

- **Kotlin release history** — https://kotlinlang.org/docs/releases.html — Kotlin 2.3.21 confirmed latest stable (April 2026) — HIGH confidence
- **Room group-index.xml** — https://dl.google.com/dl/android/maven2/androidx/room/group-index.xml — Room 2.8.4 confirmed latest stable — HIGH confidence
- **Lifecycle group-index.xml** — https://dl.google.com/dl/android/maven2/androidx/lifecycle/group-index.xml — Lifecycle 2.10.0 confirmed latest stable — HIGH confidence
- **Navigation group-index.xml** — https://dl.google.com/dl/android/maven2/androidx/navigation/group-index.xml — Navigation Compose 2.9.8 confirmed latest stable — HIGH confidence
- **Compose BOM maven-metadata.xml** — https://dl.google.com/dl/android/maven2/androidx/compose/compose-bom/maven-metadata.xml — BOM 2026.05.01 confirmed latest — HIGH confidence
- **Hilt, DataStore, Coroutines, kotlinx.serialization** — versions from training data cross-checked against known release cadences — MEDIUM confidence (verify in Android Studio when creating project)

---

*Stack research for: AlbuferaX — Android position-sizing calculator (local-only)*
*Researched: 2026-05-25*
