---
phase: 07-feature-r-ckbau-ui-navigation
plan: 02
subsystem: viewmodel-repository
tags: [android, kotlin, hilt, viewmodel, repository, teardown]

# Dependency graph
requires:
  - 07-01 (CalculatorScreen ohne Save/History-Kopplung; ui/history + ui/detail gelöscht)
provides:
  - CalculatorViewModel ohne Repository-Injektion und ohne Save-Methoden (3 Abhängigkeiten: strategy, prefsManager, quoteRepository)
  - CalculatorUiState ohne showSaveInput/saveNameInput/savedSnackbar
  - ICalculationRepository + CalculationRepository vollständig gelöscht
  - StrategyModule ohne bindCalculationRepository
  - CalculatorViewModelSaveTest.kt gelöscht; CalculatorViewModelTest.kt auf 3-Arg-Konstruktor
affects:
  - 08-PLAN (Phase-8-Room-Rückbau: AppDatabase/DAO/Entity/Migrationen/Schemas/Room-Dependency)

# Tech tracking
tech-stack:
  added: []
  patterns:
    - "Hilt erlaubt verwaiste @Provides-Provider (providesSavedCalculationDao) ohne Build-Fehler — bewusst genutzt für saubere Phasengrenze (D-04)"

key-files:
  created: []
  modified:
    - app/src/main/java/com/albuferax/ui/calculator/CalculatorViewModel.kt
    - app/src/main/java/com/albuferax/ui/calculator/CalculatorUiState.kt
    - app/src/main/java/com/albuferax/di/StrategyModule.kt
    - app/src/main/java/com/albuferax/di/AppModule.kt
    - app/src/test/java/com/albuferax/ui/calculator/CalculatorViewModelTest.kt
  deleted:
    - app/src/main/java/com/albuferax/data/repository/ICalculationRepository.kt
    - app/src/main/java/com/albuferax/data/repository/CalculationRepository.kt
    - app/src/test/java/com/albuferax/ui/calculator/CalculatorViewModelSaveTest.kt

key-decisions:
  - "D-04 eingehalten: providesSavedCalculationDao-Provider in AppModule bleibt verwaist bis Phase 8"
  - "Repository-Abstraktion komplett in Phase 7 entfernt (D-02/D-03); Phase-8-Scope beschränkt sich auf Room-Engine"
  - "KEEP-Tests alle erhalten: KEEP-01..03 grün ohne Save-/Repository-Fakes"

patterns-established:
  - "Teardown-Reihenfolge: ViewModel/Repository nach UI/Navigation (07-02 nach 07-01)"

requirements-completed: [SIMP-01, SIMP-02, SIMP-03, KEEP-01, KEEP-02, KEEP-03]

# Metrics
duration: 4min
completed: 2026-06-02
---

# Phase 07 Plan 02: ViewModel/Repository-Rückbau Summary

**CalculatorViewModel von Persistenz entkoppelt (3 Abhängigkeiten); Repository-Abstraktion (ICalculationRepository, CalculationRepository, @Binds bindCalculationRepository) vollständig entfernt; Save-Tests gelöscht; KEEP-Tests gruen**

## Performance

- **Duration:** 4 min
- **Started:** 2026-06-02T16:04:01Z
- **Completed:** 2026-06-02T16:08:50Z
- **Tasks:** 3
- **Files modified:** 5 (plus 3 geloeschte Dateien)

## Accomplishments

- `CalculatorViewModel`: `ICalculationRepository`-Konstruktor-Parameter entfernt; Konstruktor jetzt exakt 3 Abhaengigkeiten (`strategy`, `prefsManager`, `quoteRepository`)
- `CalculatorViewModel`: Methoden `onSpeichernClicked`, `onSaveNameChanged`, `saveCurrentCalculation`, `onSnackbarShown`, `buildCurrentInput` vollstaendig entfernt
- `CalculatorUiState`: Felder `showSaveInput`, `saveNameInput`, `savedSnackbar` entfernt; alle KEEP-Felder erhalten
- `ICalculationRepository.kt` und `CalculationRepository.kt` geloescht (D-02/D-03)
- `StrategyModule.kt`: `bindCalculationRepository`-Binding + zugehoerige Imports entfernt; `bindCalculationStrategy` und `bindUserPreferencesManager` erhalten
- `AppModule.kt`: Kommentar bereinigt; `provideAppDatabase`, `providesSavedCalculationDao`, `addMigrations` unveraendert (D-04)
- `CalculatorViewModelSaveTest.kt` vollstaendig geloescht (D-08): Save-Tests, `FakeCalcRepository`, `SavedCall` weg
- `CalculatorViewModelTest.kt`: `fakeRepository`-Deklaration entfernt; `createViewModel()` auf 3-Arg-Aufruf reduziert; alle KEEP-Tests unveraendert gruen

## Task Commits

Jeder Task wurde atomar committet:

1. **Task 1: CalculatorViewModel + UiState entkoppeln** - `c85802f` (feat)
2. **Task 2: Repository-Abstraktion + @Binds loeschen** - `fbb52fd` (feat)
3. **Task 3: Tote Save-Tests entfernen** - `7cd06b6` (feat)

## Files Created/Modified

- `app/src/main/java/com/albuferax/ui/calculator/CalculatorViewModel.kt` — 3-Arg-Konstruktor; keine Save-Methoden; KEEP-Logik erhalten
- `app/src/main/java/com/albuferax/ui/calculator/CalculatorUiState.kt` — ohne showSaveInput/saveNameInput/savedSnackbar; KEEP-Felder erhalten
- `app/src/main/java/com/albuferax/di/StrategyModule.kt` — ohne bindCalculationRepository; Strategy- und Prefs-Binding erhalten
- `app/src/main/java/com/albuferax/di/AppModule.kt` — Kommentar bereinigt; Provider unveraendert (D-04)
- `app/src/test/java/com/albuferax/ui/calculator/CalculatorViewModelTest.kt` — 3-Arg-Konstruktor; ohne fakeRepository; KEEP-Tests erhalten
- (geloescht) `app/src/main/java/com/albuferax/data/repository/ICalculationRepository.kt`
- (geloescht) `app/src/main/java/com/albuferax/data/repository/CalculationRepository.kt`
- (geloescht) `app/src/test/java/com/albuferax/ui/calculator/CalculatorViewModelSaveTest.kt`

## Decisions Made

- D-04 eingehalten: `providesSavedCalculationDao`-Provider in `AppModule` bleibt verwaist — Hilt erlaubt das, Phase 8 entfernt ihn zusammen mit der Room-Engine
- Repository-Abstraktion komplett in Phase 7 entfernt (D-02/D-03); Phase-8-Scope beschraenkt sich klar auf Room-Engine (`AppDatabase`/DAO/Entity/Migrationen/Schemas/Room-Dependency)

## Deviations from Plan

None - Plan wurde exakt wie beschrieben ausgefuehrt.

## Issues Encountered

None -- alle drei Tasks fehlerfrei durchgefuehrt.

## Known Stubs

None -- kein KEEP-Pfad verwendet Stub-Daten; DataStore-Prefills fliessen live durch.

## Threat Flags

Keine neue Angriffsfläche eingefuehrt. Persistenz-Kopplung im ViewModel entfernt (positive Risikoreduktion, T-07-03).

## User Setup Required

None -- keine externe Konfiguration erforderlich.

## Next Phase Readiness

- Gesamter Phase-7-Rückbau (UI + Navigation in 07-01, ViewModel/Repository in 07-02) abgeschlossen
- Phase 8 kann nun die Room-Engine (`AppDatabase`, `SavedCalculationDao`, `SavedCalculationEntity`, Migrationen, `app/schemas/*.json`, Room-/KSP-Gradle-Dependency) ohne dangling Referenzen entfernen
- `providesSavedCalculationDao` und `provideAppDatabase` warten in `AppModule` auf den Phase-8-Schnitt (D-04 erfuellt)

## Self-Check: PASSED

- `c85802f` existiert: bestätigt
- `fbb52fd` existiert: bestätigt
- `7cd06b6` existiert: bestätigt
- `ICalculationRepository.kt` nicht vorhanden: bestätigt
- `CalculationRepository.kt` nicht vorhanden: bestätigt
- `CalculatorViewModelSaveTest.kt` nicht vorhanden: bestätigt
- `CalculatorViewModel.kt` 3-Arg-Konstruktor: bestätigt
- `CalculatorUiState.kt` ohne Save-Felder: bestätigt
- `StrategyModule.kt` ohne bindCalculationRepository: bestätigt
- `AppModule.kt` mit providesSavedCalculationDao + addMigrations: bestätigt
- Schema-Dateien 1.json/2.json/3.json: bestätigt

---
*Phase: 07-feature-r-ckbau-ui-navigation*
*Completed: 2026-06-02*
