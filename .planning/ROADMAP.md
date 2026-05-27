# ROADMAP: AlbuferaX

**Milestone:** v1
**Granularity:** Coarse
**Requirements coverage:** 11/11 ✓
**Created:** 2026-05-25

---

## Phases

- [x] **Phase 1: Foundation & Architecture** - Project scaffold with domain models, Strategy pattern, DI, and data layer stubs
- [x] **Phase 2: Core Calculator** - Working calculator screen with live results, validation, and persistent settings
- [x] **Phase 3: Save, History & Share** - Named saves, scrollable history, and Android Share/clipboard export (completed 2026-05-27)

---

## Phase Details

### Phase 1: Foundation & Architecture
**Goal**: The app compiles and runs with all architectural layers in place — domain models, Strategy pattern, DI wiring, and data layer stubs — so every subsequent phase builds on a testable, extensible base
**Depends on**: Nothing
**Requirements**: ARCH-01
**Success Criteria** (what must be TRUE):
  1. App opens in Android Studio and installs on a device/emulator without errors
  2. `CalculationStrategy` interface and `PositionSizingStrategy` implementation exist as pure-Kotlin domain objects with no Android dependencies
  3. `AppDatabase` (Room), `CalculationRepository`, and `UserPreferencesManager` (DataStore) are wired via Hilt and injectable into ViewModels
  4. Adding a second calculation strategy requires zero changes to existing ViewModel or UI code
**Plans**: 3 plans
Plans:
- [x] 01-01-PLAN.md — Project scaffold: Gradle version catalog, Hilt app entry point, verify build
- [x] 01-02-PLAN.md — Domain layer: data models, CalculationStrategy interface, PositionSizingStrategy (TDD)
- [x] 01-03-PLAN.md — Data layer + DI: Room, DataStore, CalculationRepository, Hilt AppModule

**UI hint**: yes

### Phase 2: Core Calculator
**Goal**: Users can perform the full position-sizing calculation on their phone, with live feedback, input validation, and pre-filled last-used settings — fully replacing the Excel workflow
**Depends on**: Phase 1
**Requirements**: CALC-01, CALC-02, CALC-03, CALC-04, SET-01
**Success Criteria** (what must be TRUE):
  1. User enters entry price, stop, account size, and risk % — shares update instantly with each keystroke (no submit button needed)
  2. User sees risk amount (€) and total position value alongside the share count
  3. When stop is equal to or above entry price, the app shows a clear error and blocks calculation
  4. After closing and reopening the app, last-used account size and risk % are pre-filled automatically
  5. App behaves correctly on a German-locale device (comma decimals parsed without crash)
**Plans**: 2 plans
Plans:
- [x] 02-01-PLAN.md — CalculatorViewModel + UiState (TDD): live calculation, validation, locale parsing, DataStore persistence
- [x] 02-02-PLAN.md — CalculatorScreen composable + NavGraph wiring, human-verify checkpoint

**UI hint**: yes

### Phase 3: Save, History & Share
**Goal**: Users can save a calculation by name, browse all saved calculations, and share any entry via the Android Share sheet or clipboard — completing the "replace Excel + share with peers" promise
**Depends on**: Phase 2
**Requirements**: PERSIST-01, PERSIST-02, SHARE-01, SHARE-02, SHARE-03
**Success Criteria** (what must be TRUE):
  1. User can tap "Save", enter a custom name (e.g. "AAPL breakout Jun-26"), and the calculation appears in a scrollable history list immediately
  2. Tapping a saved entry opens a detail view showing all inputs and derived results
  3. User can tap "Share" from the detail view and the Android Share sheet opens with a fully formatted, human-readable text containing all inputs and the result
  4. User can copy the formatted calculation text to clipboard with one tap
  5. User can delete a saved calculation (with a confirmation prompt) and it disappears from the list
**Plans**: 3 plans
Plans:
- [x] 03-01-PLAN.md — ViewModel layer: CalculatorViewModel save extension + HistoryViewModel + DetailViewModel (TDD)
- [x] 03-02-PLAN.md — CalculatorScreen additions + HistoryBottomSheet composable
- [x] 03-03-PLAN.md — DetailScreen + NavGraph wiring + human-verify checkpoint

**UI hint**: yes

---

## Progress

| Phase | Plans Complete | Status | Completed |
|-------|----------------|--------|-----------|
| 1. Foundation & Architecture | 3/3 | Complete | 2026-05-25 |
| 2. Core Calculator | 2/2 | Complete | 2026-05-27 |
| 3. Save, History & Share | 3/3 | Complete   | 2026-05-27 |
