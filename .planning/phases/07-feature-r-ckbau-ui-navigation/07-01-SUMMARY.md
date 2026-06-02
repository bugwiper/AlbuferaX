---
phase: 07-feature-r-ckbau-ui-navigation
plan: 01
subsystem: ui
tags: [android, compose, navigation, history, detail, calculator]

# Dependency graph
requires: []
provides:
  - Calculator als einziger Screen (NavHost Single-Destination)
  - ui/history/ und ui/detail/ Verzeichnisse gelöscht (HistoryBottomSheet, HistoryViewModel, DetailScreen, DetailViewModel)
  - DetailViewModelTest gelöscht
  - CalculatorScreen ohne Save/History/Share-UI-Kopplung
  - MainActivity NavHost auf Calculator-Ziel reduziert
affects:
  - 07-02-PLAN (ViewModel/Repository-Schicht — kann jetzt ohne dangling UI-Referenzen geschnitten werden)

# Tech tracking
tech-stack:
  added: []
  patterns:
    - Single-Destination NavHost (Screen.CALCULATOR only); Navigation Compose bleibt als Dependency

key-files:
  created: []
  modified:
    - app/src/main/java/com/albuferax/ui/calculator/CalculatorScreen.kt
    - app/src/main/java/com/albuferax/MainActivity.kt
  deleted:
    - app/src/main/java/com/albuferax/ui/history/HistoryBottomSheet.kt
    - app/src/main/java/com/albuferax/ui/history/HistoryViewModel.kt
    - app/src/main/java/com/albuferax/ui/detail/DetailScreen.kt
    - app/src/main/java/com/albuferax/ui/detail/DetailViewModel.kt
    - app/src/test/java/com/albuferax/ui/detail/DetailViewModelTest.kt

key-decisions:
  - "Navigation Compose als Dependency erhalten (D-07) — vollständiges Entfernen ist Deferred"
  - "CalculatorScreen-Signatur vereinfacht: kein onNavigateToDetail, kein historyViewModel (Claude's Discretion aus CONTEXT.md)"
  - "Kein Reset/Neu-Button als Ersatz für entfernte Save/Verlauf-Zeile — bewusst Deferred (D-05)"

patterns-established:
  - "Rückbau-Reihenfolge: UI/Navigation zuerst (07-01), dann ViewModel/Repository (07-02)"

requirements-completed: [SIMP-02, SIMP-03, SIMP-04, KEEP-01, KEEP-02, KEEP-03]

# Metrics
duration: 4min
completed: 2026-06-02
---

# Phase 07 Plan 01: UI/Navigation-Rückbau (History, Detail, Share) Summary

**History/Detail-Screen-Schicht und Share-/Clipboard-Code entfernt; CalculatorScreen und NavHost auf Single-Destination-Betrieb ohne Save/Verlauf-Kopplung reduziert**

## Performance

- **Duration:** 4 min
- **Started:** 2026-06-02T15:55:38Z
- **Completed:** 2026-06-02T16:00:22Z
- **Tasks:** 3
- **Files modified:** 2 (plus 5 gelöschte Dateien)

## Accomplishments
- 5 Dateien vollständig gelöscht: `HistoryBottomSheet.kt`, `HistoryViewModel.kt`, `DetailScreen.kt`, `DetailViewModel.kt`, `DetailViewModelTest.kt` — damit ist der gesamte `ui/history/`- und `ui/detail/`-Code entfernt
- `ACTION_SEND`- und `LocalClipboardManager`-Code aus dem Projekt entfernt (SIMP-04: war ausschließlich in `DetailScreen.kt`)
- `CalculatorScreen.kt` von Save/History-Kopplung befreit: Parameter `onNavigateToDetail`, `historyViewModel`, State `showHistory`, Snackbar-Effekt, Speichern/Verlauf-Buttonzeile, Inline-Namensfeld und `HistoryBottomSheet`-Aufruf entfernt; KEEP-Block (Suche, Kurs, Stop, Preis-Status, Refresh, Depot-Dropdown, Depotgröße, Depotrisiko, Ergebniskarte) unverändert
- `MainActivity.kt` auf Single-Destination NavHost reduziert: `DetailRoute`, `composable<DetailRoute>` und `onNavigateToDetail`-Lambda entfernt; `CalculatorScreen()` ohne Argumente aufgerufen

## Task Commits

Jeder Task wurde atomar committet:

1. **Task 1: History- und Detail-Schicht löschen** - `1708f00` (feat)
2. **Task 2: CalculatorScreen entkoppeln** - `9ab9158` (feat)
3. **Task 3: NavHost auf Calculator-Ziel reduzieren** - `458f733` (feat)

## Files Created/Modified
- `app/src/main/java/com/albuferax/ui/calculator/CalculatorScreen.kt` — Save/History-Kopplung entfernt; KEEP-Block erhalten
- `app/src/main/java/com/albuferax/MainActivity.kt` — Single-Destination NavHost; CalculatorScreen() ohne Argumente
- (gelöscht) `app/src/main/java/com/albuferax/ui/history/HistoryBottomSheet.kt`
- (gelöscht) `app/src/main/java/com/albuferax/ui/history/HistoryViewModel.kt`
- (gelöscht) `app/src/main/java/com/albuferax/ui/detail/DetailScreen.kt`
- (gelöscht) `app/src/main/java/com/albuferax/ui/detail/DetailViewModel.kt`
- (gelöscht) `app/src/test/java/com/albuferax/ui/detail/DetailViewModelTest.kt`

## Decisions Made
- `CalculatorScreen`-Signatur vereinfacht (kein Default-Argument-Wrapper), da kein Aufrufer mehr Argumente übergibt — entspricht "Claude's Discretion" aus CONTEXT.md
- Navigation Compose Dependency bleibt (D-07); vollständiges Entfernen ist bewusst Deferred
- Kein Ersatz-Button (Reset/Neu) eingefügt — Ergebniskarte ist Abschluss des Screens (D-05)

## Deviations from Plan

None - Plan wurde exakt wie beschrieben ausgeführt.

## Issues Encountered

None — alle drei Tasks fehlerfrei durchgeführt; Reihenfolge (Löschen → CalculatorScreen → MainActivity) wie geplant.

## User Setup Required

None - keine externe Konfiguration erforderlich.

## Next Phase Readiness

- UI- und Navigationsebene vollständig bereinigt
- Plan 07-02 kann nun `CalculatorViewModel`, `CalculatorUiState` und die Repository-Abstraktion ohne transiente dangling UI-Referenzen schneiden
- `CalculatorViewModel.onSpeichernClicked`, `onSaveNameChanged`, `saveCurrentCalculation`, `onSnackbarShown` und `CalculatorUiState.showSaveInput`, `saveNameInput`, `savedSnackbar` sind noch vorhanden (bewusst, für 07-02)

---
*Phase: 07-feature-r-ckbau-ui-navigation*
*Completed: 2026-06-02*
