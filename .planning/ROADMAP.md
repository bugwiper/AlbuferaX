# ROADMAP: AlbuferaX

**Current Milestone:** — (none active; v3 shipped 2026-06-02)
**Previous Milestones:** v1 — Complete (2026-05-27) · v2 — Complete (2026-05-28) · v3 — Complete (2026-06-02)
**Granularity:** Coarse
**Requirements coverage (v3):** 5/5 ✓
**Updated:** 2026-06-02

---

## Milestone v1 — Complete

- [x] **Phase 1: Foundation & Architecture** - Project scaffold with domain models, Strategy pattern, DI, and data layer stubs
- [x] **Phase 2: Core Calculator** - Working calculator screen with live results, validation, and persistent settings
- [x] **Phase 3: Save, History & Share** - Named saves, scrollable history, detail view, delete, and Android Share/clipboard export (completed 2026-05-27)

---

## Milestone v2 — Live-Kurse & Wertpapiersuche — Complete (2026-05-28)

- [x] **Phase 4: Stock Search & Live Price** - Yahoo Finance API integration: symbol search, current price fetch, price status indicator, refresh button
- [x] **Phase 5: Quote in History & Edit** - Symbol persistence in saved calculations, price update from detail view, inline editing of saved calculation fields

---

## Milestone v3 — Depot-Risikoprofile — Complete (2026-06-02)

- [x] **Phase 6: Depot Risk Profiles** - "Depot" dropdown in calculator (preset profiles lock the risk field, "Freie Eingabe" frees it), last-used profile remembered via DataStore, and chosen profile saved per calculation (Room v2→v3) shown read-only in the detail view (completed 2026-06-02)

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

### Phase 4: Stock Search & Live Price

**Goal**: Users can search for any security by name or ticker and have the current price auto-filled into the calculator, with a clear visual indicator showing whether the price is manual, freshly synced, or stale — fully replacing the need to look up prices separately
**Depends on**: Phase 3
**Requirements**: QUOTE-01, QUOTE-02, QUOTE-03, QUOTE-04
**Success Criteria** (what must be TRUE):

  1. User types a company name or symbol into a search field and sees a result list with symbol, name, and exchange (Yahoo Finance API, no API key)
  2. Selecting a result fills the price field with the current market price; the symbol is stored internally
  3. The price field shows one of three status badges: **Manuell** (no symbol or modified after sync) | **Synchronisiert** (API price ≤ 15 min old, timestamp shown) | **Veraltet** (API price > 15 min old, timestamp + warning)
  4. A refresh button appears when a symbol is linked; tapping it re-fetches the price and updates the timestamp
  5. Manually editing the price field after a sync switches the status to **Manuell**

**Plans**: 3 plans
Plans:

- [x] 04-01-PLAN.md — Domain models + OkHttp + QuoteRepository + Hilt wiring
- [x] 04-02-PLAN.md — CalculatorViewModel + UiState extension (TDD: search, quote, refresh, clear)
- [x] 04-03-PLAN.md — Room migration v1→v2 + symbol persistence + CalculatorScreen UI + human-verify

**UI hint**: yes

### Phase 5: Quote in History & Inline Edit

**Goal**: Saved calculations remember their linked security, can be refreshed to the latest price from the detail view, and all editable fields (name, stop, depot size, risk) can be updated inline — making the history genuinely useful for live position management
**Depends on**: Phase 4
**Requirements**: QUOTE-05, QUOTE-06, EDIT-01
**Success Criteria** (what must be TRUE):

  1. A saved calculation with a linked symbol shows the symbol and last-sync timestamp in the detail view
  2. Tapping "Kurs aktualisieren" in the detail view fetches the current price, recalculates shares/risk/value, and persists the result
  3. User can edit the name of a saved calculation inline and save it
  4. User can edit stop, depot size, and risk % in the detail view; results recalculate live and are saved on confirm
  5. The price status indicator (Manuell / Synchronisiert / Veraltet) is also visible in the detail view

**Plans**: 2 plans
Plans:

- [x] 05-01-PLAN.md — DetailViewModel extension: DAO update(), repository update(), edit state + live recalc + saveEdits() + refreshPrice() (TDD)
- [x] 05-02-PLAN.md — DetailScreen rewrite: editable fields, symbol row, price badge, refresh + save buttons + human-verify

**UI hint**: yes

---

### Phase 6: Depot Risk Profiles

**Goal**: Users can pick a depot risk profile from a "Depot" dropdown in the calculator — presets auto-fill and lock the risk %, "Freie Eingabe" frees it for manual entry — with the last-used profile remembered across launches and the chosen profile saved alongside each calculation and shown read-only in its detail view
**Depends on**: Phase 5
**Requirements**: DEPOT-01, DEPOT-02, DEPOT-03, DEPOT-04, DEPOT-05
**Success Criteria** (what must be TRUE):

  1. A "Depot" dropdown appears in the calculator between the "Stop" field and the "Depotgröße" field, offering Konservativ (2,0 %), Spekulativ (1,0 %), Hohes-Risiko (0,5 %), and Freie Eingabe
  2. Selecting a preset sets the "Depotrisiko" field to its value (2,0 / 1,0 / 0,5) and locks it against manual editing; shares recalculate live from the new risk %
  3. Selecting "Freie Eingabe" sets "Depotrisiko" to 0,0 and unlocks the field for manual entry
  4. After closing and reopening the app, the last-selected depot profile is pre-selected and the risk field's locked/free state matches it
  5. Saving a calculation persists the chosen depot profile (Room migration v2→v3); opening that saved calculation's detail view shows the depot profile as a read-only label with no dropdown

**Plans**: 4 plansPlans:
**Wave 1**

- [x] 06-01-PLAN.md — DepotProfile domain enum (TDD): stable id <-> label <-> percent, isLocked, fromId, DEFAULT

**Wave 2** *(blocked on Wave 1 completion)*

- [x] 06-02-PLAN.md — Persistence: Room v2->v3 migration + entity column + DI registration + repository save param + DataStore profile key

**Wave 3** *(blocked on Wave 2 completion)*

- [x] 06-03-PLAN.md — Calculator wiring (TDD): Depot dropdown, set+lock/unlock risk, first-launch + restore, save with profile id + human-verify
- [x] 06-04-PLAN.md — Detail read-only profile header (TDD): depotProfileLabel, NULL -> Freie Eingabe + human-verify

**UI hint**: yes

---

## Progress

| Phase | Plans Complete | Status | Completed |
|-------|----------------|--------|-----------|
| 1. Foundation & Architecture | 3/3 | Complete | 2026-05-25 |
| 2. Core Calculator | 2/2 | Complete | 2026-05-27 |
| 3. Save, History & Share | 3/3 | Complete | 2026-05-27 |
| 4. Stock Search & Live Price | 3/3 | Complete | 2026-05-28 |
| 5. Quote in History & Inline Edit | 2/2 | Complete | 2026-05-28 |
| 6. Depot Risk Profiles | 4/4 | Complete    | 2026-06-02 |
