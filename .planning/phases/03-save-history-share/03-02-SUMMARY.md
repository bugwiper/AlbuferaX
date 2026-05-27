---
phase: "03-save-history-share"
plan: "03-02"
subsystem: "UI Layer"
tags: ["compose", "calculator-screen", "history", "bottom-sheet", "snackbar", "animated-visibility"]
dependency_graph:
  requires: ["03-01-viewmodel-layer"]
  provides: ["CalculatorScreen-save-ui", "HistoryBottomSheet"]
  affects: ["03-03-detail-screen"]
tech_stack:
  added: []
  patterns: ["AnimatedVisibility for progressive disclosure", "ModalBottomSheet with rememberModalBottomSheetState", "LaunchedEffect for one-shot Snackbar side effects"]
key_files:
  created:
    - app/src/main/java/com/albuferax/ui/history/HistoryBottomSheet.kt
  modified:
    - app/src/main/java/com/albuferax/ui/calculator/CalculatorScreen.kt
    - app/src/main/java/com/albuferax/MainActivity.kt
decisions:
  - "HistoryBottomSheet placed outside the Scaffold Column so it overlays correctly as a bottom sheet"
  - "Both Speichern and Verlauf buttons wrapped in AnimatedVisibility tied to isResultValid — consistent UX"
  - "skipPartiallyExpanded=true on sheetState for clean full-height history list"
  - "onNavigateToDetail stub (no-op) in MainActivity until 03-03 implements detail screen"
metrics:
  duration_minutes: 20
  completed_date: "2026-05-27"
  tasks_completed: 2
  files_changed: 3
---

# Phase 3 Plan 2: CalculatorScreen UI Additions + HistoryBottomSheet Summary

**One-liner:** Speichern/Verlauf buttons, inline AnimatedVisibility save field, Snackbar confirmation, and HistoryBottomSheet with empty state — all wired to Plan 01 ViewModels.

## What Was Built

### Task 1: CalculatorScreen additions
- Added `onNavigateToDetail: (Long) -> Unit` and `historyViewModel: HistoryViewModel` parameters
- `AnimatedVisibility(visible = isResultValid)` wrapping a `Row` with **Speichern** (`Button`) and **Verlauf** (`OutlinedButton`) side by side
- `AnimatedVisibility(visible = uiState.showSaveInput)` with `OutlinedTextField` (label "Name", `ImeAction.Done` → `viewModel.saveCurrentCalculation`)
- `LaunchedEffect(uiState.savedSnackbar)` — shows `SnackbarHost` message "Gespeichert ✓" then calls `onSnackbarShown()`
- `var showHistory by remember { mutableStateOf(false) }` local state; when true renders `HistoryBottomSheet`
- Existing field layout, result card style, and validation behavior unchanged

### Task 2: HistoryBottomSheet composable
- `ModalBottomSheet` with `rememberModalBottomSheetState(skipPartiallyExpanded = true)`
- Collects `historyViewModel.savedCalculations` via `collectAsStateWithLifecycle()`
- Empty state: centred `Text("Noch keine gespeicherten Berechnungen")`
- Non-empty: `LazyColumn` with `HorizontalDivider` between items; each row: bold name (left) + formatted date (right, `dd.MM.yyyy` Locale.GERMAN)
- Row tap calls `onNavigateToDetail(entity.id)` then `onDismiss()`

## Deviations from Plan

None — plan executed exactly as written.

## Self-Check: PASSED

Files exist:
- `HistoryBottomSheet.kt` ✓
- `CalculatorScreen.kt` (modified) ✓
- `MainActivity.kt` (modified) ✓

Commit: `96a3520` — feat(03-02): add Speichern/Verlauf buttons, inline save field, Snackbar to CalculatorScreen ✓

Build: `BUILD SUCCESSFUL` ✓
