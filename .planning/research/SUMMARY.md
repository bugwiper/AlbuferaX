# Project Research Summary

**Project:** AlbuferaX
**Domain:** Android native position-sizing / trading risk calculator (local-only, Kotlin, Jetpack Compose)
**Researched:** 2026-05-25
**Confidence:** HIGH

## Executive Summary

AlbuferaX is a local-only Android calculator that replaces an Excel workflow for pre-trade stock position sizing. The product is well-understood, the domain formula is simple (`shares = (account × risk%) / (entry − stop)`), and every required building block has mature, well-documented Android Jetpack support. The recommended approach is a clean MVVM architecture built bottom-up: domain models and the Strategy pattern first, Room + DataStore persistence next, then UI with Jetpack Compose. This order ensures each layer is independently testable and that the extensibility requirement (multiple calculation methods in future) is met without later rewrites.

The key risks are architectural shortcuts that are tempting because the formula is trivial: embedding calculation logic directly in the ViewModel, skipping a migration strategy for Room, and using synchronous SharedPreferences instead of DataStore. None of these are hard to avoid if addressed at project setup. A second class of risks is UX-level: locale-sensitive decimal parsing crashes on German-locale devices, and division-by-zero on `price == stop` inputs must be guarded with a sealed `CalculationResult` type from day one.

Scope is well-defined: the user explicitly chose local-only, no cloud sync, no broker API, no editing of saved calculations. Anti-feature discipline is the most important non-technical decision — the path to a bloated, never-shipped app is well-signposted in the competitor analysis.

---

## Key Findings

### Recommended Stack

The project uses a modern, all-Kotlin, all-Jetpack stack targeting Android 12+ (minSdk 31). All versions have been verified against Google Maven. Jetpack Compose (BOM 2026.05.01) replaces XML views entirely; Room 2.8.4 + KSP handles persistence; DataStore Preferences handles the two scalar "last used" values; Navigation Compose 2.9.8 manages 3-screen routing; Hilt 2.55 wires DI. The KSP version (`2.3.21-1.0.31`) must match Kotlin (`2.3.21`) exactly — this is the single most likely build-time gotcha.

**Core technologies:**
- **Kotlin 2.3.21**: Primary language — K2 compiler, Google-preferred for all new Android work
- **Jetpack Compose (BOM 2026.05.01)**: Declarative UI — replaces XML + Views, first-class Material 3
- **Room 2.8.4 + KSP**: Saved calculations persistence — type-safe queries, Flow integration, KSP (not KAPT)
- **DataStore Preferences 1.1.4**: Last-used depot size + risk % — coroutine-native, replaces SharedPreferences
- **ViewModel + StateFlow (Lifecycle 2.10.0)**: MVVM state management — survives rotation, scopes coroutines
- **Navigation Compose 2.9.8**: Calculator → History → Detail screen routing — type-safe routes
- **Hilt 2.55**: Dependency injection — scopes AppDatabase to application, makes ViewModels testable
- **Kotlin Coroutines + Flow 1.9.0**: Async DB ops + reactive UI — Room emits `Flow<List<T>>` natively

**What NOT to use:** KAPT (replaced by KSP), SharedPreferences (replaced by DataStore), LiveData (replaced by StateFlow), XML layouts, Fragments, AsyncTask, RxJava.

### Expected Features

The v1 MVP needs to fully replace the user's Excel workflow. Every feature below has a clear dependency chain: persistent settings enable fast calculation, saves enable history, history enables share.

**Must have (v1 — table stakes):**
- Core 4-input calculation (entry, stop, account size, risk %) → shares — *this is the product*
- Live result as user types (no button tap) + derived outputs (risk in €, total position value)
- Persistent last-used depot size + risk % (pre-filled on every launch)
- Input validation — block stop ≥ entry; show friendly error
- Named save of calculations (custom label like "AAPL breakout Jun-26")
- Calculation list (scrollable history of saved entries)
- Delete saved calculations
- Share via Android Share sheet (formatted text → WhatsApp, Telegram, email, clipboard)
- Rounding to whole shares (required for European brokers with no fractional shares)

**Should have (v1.x — after validation):**
- R:R ratio display (optional take-profit field + derived R:R)
- Fixed-€ risk mode (toggle between % of account and fixed amount)
- Copy result to clipboard (one-tap)
- Dark mode (Material You system theme follow)

**Defer (v2+):**
- Quick-edit ± nudge controls (complex touch widget)
- Additional calculation methods — Forex pip-based, Kelly criterion (architecture ready from day 1)
- JSON export/import
- Home screen widget

**Hard anti-features (never build):** Real-time price fetching, cloud sync, account system, edit-saved-calculations, push notifications, in-app charting.

### Architecture Approach

The app uses a strict 3-layer MVVM architecture: **UI layer** (Compose screens + ViewModels), **Domain layer** (Strategy pattern for calculations, pure Kotlin, no Android deps), **Data layer** (CalculationRepository abstracts Room + DataStore). The domain layer has no Android imports and is unit-testable in isolation. ViewModels never touch Room or DataStore directly — only the Repository. The build order is deliberately bottom-up: domain models first, strategy + registry second, data layer third, UI last.

**Major components:**
1. **CalculationStrategy (interface) + PositionSizingStrategy** — pure Kotlin formula abstraction; new methods add zero ViewModel/UI changes
2. **CalculationRepository** — single data access boundary; combines Room DAO (saved calculations) + DataStore (last-used prefs)
3. **CalculatorViewModel** — holds `StateFlow<CalculationResult>` + `StateFlow<UserPrefs>`; drives calculator screen reactively
4. **SavedCalculationsViewModel** — exposes `Flow<List<CalculationResult>>` from Repository; handles delete
5. **AppDatabase (Room singleton)** — scoped to `applicationContext` via Hilt; never recreated on rotation
6. **Navigation graph + MainActivity** — single-Activity host; NavCompose manages Calculator → History → Detail back stack

### Critical Pitfalls

1. **Room on the main thread** — Always use `suspend` DAO functions inside `viewModelScope.launch {}` or return `Flow<List<T>>`; never `runBlocking`. *Phase: Persistence setup.*
2. **No Room migration strategy** — Increment `@Database(version = N)` on every schema change; use `fallbackToDestructiveMigration()` during dev only, replace with explicit `Migration` objects before any real device install. *Phase: Persistence setup.*
3. **Calculation logic hardcoded in ViewModel** — Create `CalculationStrategy` interface and `StrategyRegistry` before writing the first formula. Costs 10 minutes; prevents a full ViewModel rewrite when a second method is added. *Phase: Foundation.*
4. **Decimal parsing crashes on German locale** — Replace all `text.toDouble()` with `text.replace(',', '.').toDoubleOrNull()`; test on a German-locale emulator. *Phase: Calculator UI.*
5. **Division-by-zero when stop == entry** — Model result as a `sealed class CalculationResult { Success / Error }`; validate `price > stop` before dividing. *Phase: Calculator UI.*
6. **State lost on rotation** — Input state must live in ViewModel (not Composable `remember {}`); use `rememberSaveable` only for truly transient UI state. *Phase: Calculator UI.*
7. **Share intent crash on AOSP/ROM devices** — Always wrap in `Intent.createChooser()` + catch `ActivityNotFoundException`. *Phase: Share feature.*

---

## Implications for Roadmap

Based on combined research, the architecture's build order and the feature dependency chain suggest **4 phases**:

### Phase 1: Foundation & Architecture Scaffold
**Rationale:** Domain models, Strategy pattern, and Room singleton must exist before any feature can be built. Establishing these early prevents the #1 pitfall (logic hardcoded in ViewModel) and ensures every subsequent phase builds on a testable foundation.
**Delivers:** Compilable project skeleton with domain models, `CalculationStrategy` interface, `PositionSizingStrategy`, `StrategyRegistry`, `AppDatabase` singleton (Hilt-scoped), `CalculationRepository` stub, `UserPreferencesManager` (DataStore)
**Addresses:** Extensibility requirement; Room singleton pitfall; no-DI-framework pitfall
**Avoids:** Pitfalls 3 (logic in VM), 1 (Room on main thread), 9 (SharedPreferences)
**Research flag:** None — patterns are canonical Google Architecture Guide

### Phase 2: Core Calculator (Input → Live Result)
**Rationale:** This is the product's reason for existence. Everything else depends on a working, validated calculation screen. Build it early so the core workflow can be tested with real trading data.
**Delivers:** Calculator screen with 4 inputs (entry, stop, account size, risk %), live result (shares + risk € + position value), input validation (stop ≥ entry error, division-by-zero guard), pre-filled last-used preferences from DataStore, state-survives-rotation guarantee
**Addresses:** Core 4-input calculation, instant live result, derived outputs, persistent last-used settings, input validation, rounding to whole shares
**Avoids:** Pitfalls 5 (division-by-zero), 6 (decimal locale crash), 8 (state lost on rotation), 10 (excessive recomposition)
**Research flag:** None — well-documented Compose + ViewModel patterns

### Phase 3: Save, History & Delete
**Rationale:** Named saves unlock the "replace Excel" promise — without persistence, the calculator is no better than a browser tab. This phase also completes the data layer (Room migrations established here).
**Delivers:** Save dialog (pre-filled name suggestion), Room persistence of full `CalculationResult`, History screen (LazyColumn of saved calculations), Detail screen (all inputs + derived values), delete with confirmation dialog, reactive list updates via `Flow<List<>>`
**Addresses:** Named save, calculation list, delete, calculation detail view
**Avoids:** Pitfalls 1 (Room on main thread), 2 (no migration strategy)
**Research flag:** None — standard Room + Navigation Compose patterns

### Phase 4: Share & Polish
**Rationale:** Share via Android Share sheet is a high-value, low-complexity feature that completes the "share trade plan with peers" workflow. Polish (dark mode, copy-to-clipboard, UX refinements) rounds out v1 for release.
**Delivers:** Android Share sheet integration (formatted labeled text), copy-to-clipboard, Material You dark/light theme follow, keyboard type fixes (`KeyboardType.Decimal`), delete confirmation UX, save dialog name pre-fill
**Addresses:** Share via Android Share sheet, copy to clipboard, dark mode
**Avoids:** Pitfall 7 (share intent crash — `createChooser` + `ActivityNotFoundException` catch)
**Research flag:** None — standard Android Share Intent API

### Phase Ordering Rationale

- **Bottom-up build order** mirrors the architecture research's explicit build-order table: domain → data → UI → integration
- **Calculator before persistence** because the formula + UI is the core product; saves are valuable only once calculation is verified correct with real inputs
- **Share last** because it depends on Detail view content (share text mirrors detail view layout per feature dependency graph)
- **No "big bang" integration** — each phase delivers a runnable app slice; rotation-safe state and migration strategy are baked in from their respective first phases, not retrofitted

### Research Flags

Phases with standard, well-documented patterns — **no additional phase research needed:**
- **Phase 1:** Google Architecture Guide is canonical; Hilt setup is boilerplate
- **Phase 2:** Compose + ViewModel + StateFlow patterns are official and stable
- **Phase 3:** Room + Navigation Compose patterns are official and stable
- **Phase 4:** Android Share Intent is a well-known API; Material You theming is straightforward

---

## Confidence Assessment

| Area | Confidence | Notes |
|------|------------|-------|
| Stack | **HIGH** | All library versions verified against Google Maven XML indexes; Kotlin version confirmed from kotlinlang.org |
| Features | **MEDIUM** | Core domain requirements from PROJECT.md are HIGH; competitor feature analysis is MEDIUM (Play Store scraping unavailable, training data ~12 months stale) |
| Architecture | **HIGH** | Google's official Android Architecture Guide; patterns are canonical and stable since 2022 |
| Pitfalls | **HIGH** | Room/Compose pitfalls from official Android Developers docs; Share Intent from official training docs |

**Overall confidence: HIGH**

### Gaps to Address

- **Hilt, DataStore, Coroutines, kotlinx.serialization versions** — STACK.md notes these are from training data cross-checked against known release cadences (MEDIUM confidence). Verify in Android Studio's dependency management when creating the project; update `libs.versions.toml` if newer stable versions are available.
- **Competitor feature parity** — Play Store scraping was unavailable; competitor analysis is inferred. Validate after v1 release by reviewing user feedback and top-ranked Play Store alternatives manually.
- **Room migration path** — `fallbackToDestructiveMigration()` is acceptable during Phase 1–2 development only. Before first real device install (end of Phase 3), replace with an explicit `Migration` object and document schema changes in code comments.

---

## Sources

### Primary (HIGH confidence)
- `https://kotlinlang.org/docs/releases.html` — Kotlin 2.3.21 confirmed latest stable
- `https://dl.google.com/dl/android/maven2/androidx/room/group-index.xml` — Room 2.8.4 latest stable
- `https://dl.google.com/dl/android/maven2/androidx/lifecycle/group-index.xml` — Lifecycle 2.10.0 latest stable
- `https://dl.google.com/dl/android/maven2/androidx/navigation/group-index.xml` — Navigation Compose 2.9.8 latest stable
- `https://dl.google.com/dl/android/maven2/androidx/compose/compose-bom/maven-metadata.xml` — Compose BOM 2026.05.01 latest
- `https://developer.android.com/topic/architecture` — Google Android Architecture Guide (canonical MVVM patterns)
- `https://developer.android.com/training/sharing/send` — Android Share Intent (`createChooser` pattern)
- Jetpack Compose Official Docs — State, Recomposition, `@Stable`/`@Immutable`, `rememberSaveable`
- Android DataStore Official Docs — DataStore as SharedPreferences replacement

### Secondary (MEDIUM confidence)
- `https://www.myfxbook.com/forex-calculators/position-size` — Verified standard inputs/outputs for position-sizing domain
- `https://www.investopedia.com/articles/trading/09/risk-management.asp` — Confirms 1% rule, R:R as standard planning steps
- Android Developers Medium (Florina Muntenescu) — Room singleton, migration, observable query patterns
- `.planning/PROJECT.md` — User's explicit requirements and out-of-scope decisions (local-only, no cloud, no editing saves)

### Tertiary (MEDIUM — verify at project creation)
- Hilt 2.55, DataStore 1.1.4, Coroutines 1.9.0, kotlinx.serialization 1.8.1 — from training data cross-checked against known release cadences; confirm in Android Studio

---
*Research completed: 2026-05-25*
*Ready for roadmap: yes*
