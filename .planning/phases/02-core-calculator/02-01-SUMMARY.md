---
plan: 02-01
phase: 02-core-calculator
status: complete
completed: 2026-05-25
subsystem: ui/calculator
tags: [viewmodel, calculator, datastore, hilt, tdd, coroutines]

dependency-graph:
  requires:
    - 01-03 (AppModule, UserPreferencesManager, CalculationRepository, Room)
    - 01-02 (PositionSizingStrategy, CalculationResult, CalculationInput)
    - 01-01 (Hilt setup, Application class)
  provides:
    - CalculatorUiState (consumed by CalculatorScreen in 02-02)
    - CalculatorViewModel (injected into CalculatorScreen via hiltViewModel())
  affects:
    - app/src/main/java/com/albuferax/di/ (new StrategyModule)
    - app/src/main/java/com/albuferax/domain/strategy/ (added @Inject to PositionSizingStrategy)

tech-stack:
  added:
    - kotlinx-coroutines-test 1.9.0 (unit test dispatcher control)
  patterns:
    - IUserPreferencesManager interface for test-double injection without Android context
    - StandardTestDispatcher + advanceUntilIdle() for deterministic coroutine testing
    - FakeUserPreferencesManager in-memory implementation (no Mockito)
    - @Binds in abstract StrategyModule for CalculationStrategy + IUserPreferencesManager

key-files:
  created:
    - app/src/main/java/com/albuferax/ui/calculator/CalculatorUiState.kt
    - app/src/main/java/com/albuferax/ui/calculator/CalculatorViewModel.kt
    - app/src/test/java/com/albuferax/ui/calculator/CalculatorViewModelTest.kt
    - app/src/main/java/com/albuferax/data/local/prefs/IUserPreferencesManager.kt
    - app/src/main/java/com/albuferax/di/StrategyModule.kt
  modified:
    - app/src/main/java/com/albuferax/data/local/prefs/UserPreferencesManager.kt (implements IUserPreferencesManager)
    - app/src/main/java/com/albuferax/domain/strategy/PositionSizingStrategy.kt (added @Inject constructor)
    - app/build.gradle.kts (added test dependencies)
    - gradle/libs.versions.toml (added kotlinx-coroutines-test entry)

decisions:
  - Extracted IUserPreferencesManager interface so ViewModel can be unit-tested without Android Context/DataStore
  - Used StrategyModule (abstract class) separate from AppModule (object) to allow @Binds alongside @Provides
  - shares field kept as Double (matching actual CalculationResult.Success) rather than Int shown in plan interfaces block

metrics:
  duration: ~25 min
  tasks: 1
  files: 9 changed/created
---

# Phase 02 Plan 01: CalculatorViewModel with live calculation, validation, and DataStore persistence — Summary

TDD-built `CalculatorViewModel` and `CalculatorUiState` forming the pure logic layer for Phase 2: live position-size calculation on every keystroke, German comma-decimal parsing, and DataStore persistence of depot size and risk percent — all 7 unit tests passing.

## Files Created

- `app/src/main/java/com/albuferax/ui/calculator/CalculatorUiState.kt` — UI state data class with `result: CalculationResult?` (null when inputs incomplete) and `stopError: String?`
- `app/src/main/java/com/albuferax/ui/calculator/CalculatorViewModel.kt` — `@HiltViewModel` with live `recalculate()`, locale-safe `parseLocaleDouble()`, and `persistPrefs()` on depot/risk changes
- `app/src/test/java/com/albuferax/ui/calculator/CalculatorViewModelTest.kt` — 7 unit tests covering happy path, stop validation, German decimals, incomplete inputs, DataStore pre-fill, and write-back
- `app/src/main/java/com/albuferax/data/local/prefs/IUserPreferencesManager.kt` — Interface enabling test doubles without Android context
- `app/src/main/java/com/albuferax/di/StrategyModule.kt` — Hilt `@Binds` for `CalculationStrategy` → `PositionSizingStrategy` and `IUserPreferencesManager` → `UserPreferencesManager`

## Files Modified

- `UserPreferencesManager.kt` — Now implements `IUserPreferencesManager`; renamed flow from `userPrefs` to `prefsFlow` (was already `prefsFlow` in Phase 1 implementation)
- `PositionSizingStrategy.kt` — Added `@Inject constructor()` so Hilt can provide it for `@Binds` binding
- `app/build.gradle.kts` — Added `testImplementation(libs.junit)` and `testImplementation(libs.kotlinx.coroutines.test)`
- `gradle/libs.versions.toml` — Added `kotlinx-coroutines-test` library entry

## Verification

- `./gradlew :app:testDebugUnitTest --tests "com.albuferax.ui.calculator.CalculatorViewModelTest"` → **7/7 PASSED** ✓
- `./gradlew assembleDebug` → **BUILD SUCCESSFUL** ✓
- No `runBlocking` in ViewModel ✓
- `replace(',', '.')` in parseLocaleDouble ✓
- `prefsManager.save()` called on depotGroesse/depotRisiko change ✓
- `result: CalculationResult?` — null when any input is blank ✓

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 2 - Missing Critical Functionality] Added IUserPreferencesManager interface**
- **Found during:** Task 1 (writing CalculatorViewModelTest)
- **Issue:** `UserPreferencesManager` is a concrete class requiring Android `Context`; unit tests can't instantiate it without Robolectric (not in the project)
- **Fix:** Extracted `IUserPreferencesManager` interface with `prefsFlow` + `save()`; `UserPreferencesManager` implements it; `CalculatorViewModel` injects the interface; `StrategyModule` binds it via `@Binds`
- **Files modified:** `IUserPreferencesManager.kt` (new), `UserPreferencesManager.kt`, `CalculatorViewModel.kt`, `StrategyModule.kt`
- **Commit:** f8d769a

**2. [Rule 1 - Bug] Added @Inject constructor to PositionSizingStrategy**
- **Found during:** Hilt compilation
- **Issue:** `StrategyModule.bindCalculationStrategy(impl: PositionSizingStrategy)` failed with `[Dagger/MissingBinding]` because Hilt couldn't provide `PositionSizingStrategy` without an `@Inject constructor`
- **Fix:** Added `@Inject constructor()` to `PositionSizingStrategy`
- **Files modified:** `PositionSizingStrategy.kt`
- **Commit:** f8d769a

**3. [Rule 1 - Bug] shares field is Double, not Int**
- **Found during:** Writing tests
- **Issue:** Plan's `<interfaces>` block showed `shares: Int` but actual `CalculationResult.Success` uses `shares: Double` (matches `PositionSizingStrategy` which returns `riskAmount / delta`)
- **Fix:** Test assertions use `Double` comparisons (`assertEquals(50.0, success.shares, 0.001)`)
- **Files modified:** `CalculatorViewModelTest.kt`

## Known Stubs

None — no placeholder data or hardcoded empty values in the ViewModel or UiState.

## Self-Check: PASSED

- `CalculatorUiState.kt` exists ✓
- `CalculatorViewModel.kt` exists ✓
- `CalculatorViewModelTest.kt` exists ✓
- `IUserPreferencesManager.kt` exists ✓
- `StrategyModule.kt` exists ✓
- Commit f8d769a exists ✓
- 7/7 tests passed (TEST-*.xml: tests="7" failures="0" errors="0") ✓
- assembleDebug BUILD SUCCESSFUL ✓
