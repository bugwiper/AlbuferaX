<!-- GSD:project-start source:PROJECT.md -->
## Project

**AlbuferaX**

Eine Android App für aktive Trader, die schnell die optimale Positionsgröße für einen Kauf berechnen müssen. Der Nutzer gibt aktuellen Kurs, individuellen Stop, Depotgröße und Depotrisiko ein — die App errechnet die empfohlene Anzahl Anteile. Berechnungen können gespeichert, benannt und über die Android-Share-Funktion geteilt werden.

**Core Value:** Blitzschnelle Positionsgrößenberechnung auf dem Smartphone — schneller und bequemer als Excel, direkt beim Trading nutzbar.

### Constraints

- **Tech Stack**: Android (Kotlin/Java) mit Android Studio — Sideloading gewünscht, kein Play Store nötig
- **Compatibility**: Android 12+ (minSdk 31)
- **Architecture**: Erweiterbar für weitere Berechnungsmethoden — Strategy Pattern oder ähnliches
- **Persistence**: Nur lokal (Room DB oder SharedPreferences) — kein Backend, kein Cloud
<!-- GSD:project-end -->

<!-- GSD:stack-start source:research/STACK.md -->
## Technology Stack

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
## Gradle Setup (libs.versions.toml)
## Alternatives Considered
| Category | Recommended | Alternative | When to Use Alternative |
|----------|-------------|-------------|-------------------------|
| UI toolkit | Jetpack Compose | XML + View binding | Legacy code bases only; no reason to use XML for greenfield Android |
| Database | Room | SQLite direct / SQLDelight | SQLDelight if you need KMP (iOS too). Room is simpler for Android-only. |
| DI | Hilt | Koin / Manual DI | Koin for pure Kotlin / KMP projects. For Android-only Hilt integrates tighter with ViewModel + SavedState. Manual DI works for 1-2 ViewModels but doesn't scale. |
| Preferences | DataStore | SharedPreferences | Never choose SharedPreferences for new code — synchronous I/O on main thread, no type safety, no coroutine support. |
| Navigation | Navigation Compose | Manual composable routing | Only manual routing for ultra-trivial 1-screen apps. This app has 3 screens (Calculator, History, Detail), so Navigation Compose is warranted. |
| Language | Kotlin | Java | Never choose Java for greenfield Android in 2026. All new Jetpack APIs are Kotlin-first. |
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
## Stack Patterns for This Specific App
- Use DataStore Preferences (NOT Room) — these are 2 scalar values, not relational data.
- A `PreferencesRepository` reads/writes a `Flow<UserPreferences>`.
- Use Room with a `Calculation` entity and a `CalculationDao` returning `Flow<List<Calculation>>`.
- ViewModel collects the Flow; Compose renders the LazyColumn reactively.
- Use the platform `Intent.ACTION_SEND` with `type = "text/plain"`.
- Trigger from ViewModel via a `SharedFlow<String>` event (one-shot side effect pattern).
- No extra library needed — this is a pure Android API call.
- Define a `CalculationStrategy` interface in the domain layer.
- `PositionSizeStrategy` is the first implementation.
- ViewModel takes a `CalculationStrategy` parameter → new strategies injected without changing the ViewModel.
## Version Compatibility Matrix
| Package | Compatible With | Notes |
|---------|-----------------|-------|
| KSP `2.3.21-1.0.31` | Kotlin `2.3.21` | KSP version prefix MUST match Kotlin version exactly |
| Room `2.8.4` | KSP (not KAPT) | Room 2.7+ dropped KAPT support; must use KSP plugin |
| Hilt `2.55` | Kotlin `2.3.x`, AGP `8.x` | Verify Hilt release notes if AGP upgrades; usually 1-2 weeks lag |
| Compose BOM `2026.05.01` | AGP `8.x`, Kotlin `2.x` | BOM manages all `androidx.compose.*` versions; never pin individual Compose libs |
| Navigation Compose `2.9.8` | Compose BOM (override via BOM) | May already be included in BOM; check BOM mapping before pinning manually |
| DataStore `1.1.4` | Coroutines `1.9.x` | No special constraints |
## Sources
- **Kotlin release history** — https://kotlinlang.org/docs/releases.html — Kotlin 2.3.21 confirmed latest stable (April 2026) — HIGH confidence
- **Room group-index.xml** — https://dl.google.com/dl/android/maven2/androidx/room/group-index.xml — Room 2.8.4 confirmed latest stable — HIGH confidence
- **Lifecycle group-index.xml** — https://dl.google.com/dl/android/maven2/androidx/lifecycle/group-index.xml — Lifecycle 2.10.0 confirmed latest stable — HIGH confidence
- **Navigation group-index.xml** — https://dl.google.com/dl/android/maven2/androidx/navigation/group-index.xml — Navigation Compose 2.9.8 confirmed latest stable — HIGH confidence
- **Compose BOM maven-metadata.xml** — https://dl.google.com/dl/android/maven2/androidx/compose/compose-bom/maven-metadata.xml — BOM 2026.05.01 confirmed latest — HIGH confidence
- **Hilt, DataStore, Coroutines, kotlinx.serialization** — versions from training data cross-checked against known release cadences — MEDIUM confidence (verify in Android Studio when creating project)
<!-- GSD:stack-end -->

<!-- GSD:conventions-start source:CONVENTIONS.md -->
## Conventions

Conventions not yet established. Will populate as patterns emerge during development.
<!-- GSD:conventions-end -->

<!-- GSD:architecture-start source:ARCHITECTURE.md -->
## Architecture

Architecture not yet mapped. Follow existing patterns found in the codebase.
<!-- GSD:architecture-end -->

<!-- GSD:workflow-start source:GSD defaults -->
## GSD Workflow Enforcement

Before using Edit, Write, or other file-changing tools, start work through a GSD command so planning artifacts and execution context stay in sync.

Use these entry points:
- `/gsd:quick` for small fixes, doc updates, and ad-hoc tasks
- `/gsd:debug` for investigation and bug fixing
- `/gsd:execute-phase` for planned phase work

Do not make direct repo edits outside a GSD workflow unless the user explicitly asks to bypass it.
<!-- GSD:workflow-end -->



<!-- GSD:profile-start -->
## Developer Profile

> Profile not yet configured. Run `/gsd:profile-user` to generate your developer profile.
> This section is managed by `generate-claude-profile` -- do not edit manually.
<!-- GSD:profile-end -->
