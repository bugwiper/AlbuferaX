---
phase: "03-save-history-share"
plan: "03-03"
subsystem: "UI Layer"
tags: ["compose", "detail-screen", "navigation", "share-intent", "clipboard", "delete-dialog"]
dependency_graph:
  requires: ["03-02-calculator-screen-ui"]
  provides: ["DetailScreen", "DetailRoute", "NavGraph-complete"]
  affects: []
tech_stack:
  added: ["compose-material-icons-extended"]
  patterns: ["LaunchedEffect(shareText) for one-shot share intent", "SharedFlow collectors for navBack+clipboard side effects", "composable<DetailRoute> type-safe navigation"]
key_files:
  created:
    - app/src/main/java/com/albuferax/ui/detail/DetailScreen.kt
  modified:
    - app/src/main/java/com/albuferax/MainActivity.kt
    - app/build.gradle.kts
    - gradle/libs.versions.toml
decisions:
  - "Added compose-material-icons-extended (BOM-managed) for ArrowBack/Share/ContentCopy icons"
  - "DetailRoute as top-level @Serializable data class in MainActivity.kt matching existing file structure"
  - "Two separate LaunchedEffect(Unit) collectors for navBackEvent and clipboardEvent to avoid missing emissions"
  - "shareText state var drives LaunchedEffect(shareText) for one-shot share Intent — resets to null after dispatch"
metrics:
  duration_minutes: 15
  completed_date: "2026-05-27"
  tasks_completed: 2
  files_changed: 4
---

# Phase 3 Plan 3: DetailScreen + NavGraph Wiring Summary

**One-liner:** DetailScreen with Scaffold/TopAppBar, share intent, clipboard copy, delete confirmation dialog — wired via type-safe `DetailRoute` in NavGraph.

## What Was Built

### Task 1: DetailScreen composable
- `DetailScreen(onNavigateBack, viewModel)` with `hiltViewModel()`
- Collects `viewModel.detail` via `collectAsStateWithLifecycle()`
- `LaunchedEffect(Unit)` for `navBackEvent` → calls `onNavigateBack()`
- `LaunchedEffect(Unit)` for `clipboardEvent` → writes to `LocalClipboardManager`
- `var shareText` + `LaunchedEffect(shareText)` → fires `Intent.ACTION_SEND`, resets to null
- `var showDeleteDialog` → `AlertDialog` with error-colored confirm button → `viewModel.deleteEntry()`
- Scaffold with `TopAppBar`: title = entity.name or "Detail"; back arrow; Share + ContentCopy `IconButton`s
- Two `Card`s (secondaryContainer): **Eingaben** (Kurs, Stop, Depotgröße, Depotrisiko) and **Ergebnis** (Anteile, Risikobetrag, Positionswert)
- Error-colored `OutlinedButton("Löschen")` below cards
- Loading state: centered `CircularProgressIndicator` while detail == null

### Task 2: NavGraph wiring in MainActivity
- Added `@Serializable data class DetailRoute(val calculationId: Long)` as top-level class
- `composable<DetailRoute>` destination with `backStackEntry.toRoute<DetailRoute>()`
- `CalculatorScreen(onNavigateToDetail = { id -> navController.navigate(DetailRoute(id)) })`

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Missing Dependency] Added compose-material-icons-extended**
- **Found during:** Task 1 compilation
- **Issue:** `Icons.AutoMirrored.Filled.ArrowBack`, `Icons.Filled.Share`, `Icons.Filled.ContentCopy` unresolved — Material Icons not in project dependencies
- **Fix:** Added `compose-material-icons-extended` entry to `libs.versions.toml` and `implementation` to `app/build.gradle.kts` (version managed by existing Compose BOM)
- **Files modified:** `gradle/libs.versions.toml`, `app/build.gradle.kts`
- **Commit:** 8766f32

## Self-Check: PASSED

Files exist:
- `DetailScreen.kt` ✓
- `MainActivity.kt` (modified with DetailRoute) ✓

Commit: `8766f32` — feat(03-03): add DetailScreen composable and wire DetailRoute into NavGraph ✓

Build: `BUILD SUCCESSFUL` ✓
