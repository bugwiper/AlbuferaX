---
phase: 06-depot-risk-profiles
reviewed: 2026-06-02T00:00:00Z
depth: standard
files_reviewed: 13
files_reviewed_list:
  - app/src/main/java/com/albuferax/domain/model/DepotProfile.kt
  - app/src/main/java/com/albuferax/domain/model/UserPrefs.kt
  - app/src/main/java/com/albuferax/data/local/db/AppDatabase.kt
  - app/src/main/java/com/albuferax/data/local/db/SavedCalculationEntity.kt
  - app/src/main/java/com/albuferax/data/local/prefs/UserPreferencesManager.kt
  - app/src/main/java/com/albuferax/data/repository/CalculationRepository.kt
  - app/src/main/java/com/albuferax/data/repository/ICalculationRepository.kt
  - app/src/main/java/com/albuferax/di/AppModule.kt
  - app/src/main/java/com/albuferax/ui/calculator/CalculatorScreen.kt
  - app/src/main/java/com/albuferax/ui/calculator/CalculatorUiState.kt
  - app/src/main/java/com/albuferax/ui/calculator/CalculatorViewModel.kt
  - app/src/main/java/com/albuferax/ui/detail/DetailScreen.kt
  - app/src/main/java/com/albuferax/ui/detail/DetailViewModel.kt
findings:
  critical: 1
  warning: 6
  info: 4
  total: 11
status: issues_found
---

# Phase 6: Code Review Report

**Reviewed:** 2026-06-02
**Depth:** standard
**Files Reviewed:** 13
**Status:** issues_found

## Summary

Phase 06 adds depot risk profiles: a `DepotProfile` enum (single source of truth for id/label/riskPercent), a Room v2→v3 migration adding a nullable `depotProfile TEXT` column, DataStore persistence of the active profile, calculator dropdown wiring with lock/free risk field, and a read-only detail label.

The enum design is clean and well-tested. `fromId` is total and degrades NULL/unknown to `FREIE_EINGABE` (D-06) as intended. The `MIGRATION_2_3` SQL itself is correct and matches the entity's nullable `String?` / TEXT affinity, mirroring the proven `MIGRATION_1_2` pattern, and is registered in `AppModule`.

However, the review found one blocker around the v3 schema export contract, plus several correctness/consistency defects: silent loss of the user's custom Freie-Eingabe risk on profile switching, a German decimal-comma locale inconsistency in the locked-risk display, divergent/duplicated calculation logic in `DetailViewModel`, non-idiomatic `ExposedDropdownMenuBox` usage, and the absence of any Room migration test despite the migration being the highest-risk change in the phase.

## Critical Issues

### CR-01: Database bumped to version 3 with `exportSchema = true`, but no `3.json` schema is committed

**File:** `app/src/main/java/com/albuferax/data/local/db/AppDatabase.kt:8-12`, `app/build.gradle.kts:86-88`

**Issue:** `@Database(version = 3, exportSchema = true)` is configured with `ksp { arg("room.schemaLocation", "$projectDir/schemas") }`. The committed schema directory contains only `1.json` and `2.json` — there is no `3.json`. The exported schema is the authoritative artifact Room uses to (a) emit migration-correctness validation and (b) drive `MigrationTestHelper`-based migration tests. Shipping a v3 database with no committed v3 schema means:
- There is no checked-in record of the v3 identity hash, so a future v3→v4 migration cannot be validated against a known-good baseline.
- If `3.json` was never generated (e.g. KSP not re-run after the version bump), a real device that migrated v2→v3 via the runtime `ALTER TABLE` could still mismatch Room's expected identity hash and throw `IllegalStateException: Migration didn't properly handle ...` at open time — a hard crash on launch for existing users. This must be verified, since builds cannot be run in this environment.

**Fix:** Regenerate and commit the schema, and confirm it matches the runtime migration result:
```kotlin
// After a clean assemble/KSP run, confirm this file exists and is committed:
//   app/schemas/com.albuferax.data.local.db.AppDatabase/3.json
// Its createSql for saved_calculations MUST end with: ..., `priceTimestamp` INTEGER, `depotProfile` TEXT)
// i.e. the exact column set that MIGRATION_2_3's ALTER TABLE produces.
```
If `3.json` is absent because KSP was not re-run, run the build and commit the generated file. Do not ship until the exported v3 schema is present and its column set equals the post-migration table.

## Warnings

### WR-01: Switching profiles silently overwrites the user's saved custom (Freie Eingabe) risk in DataStore

**File:** `app/src/main/java/com/albuferax/ui/calculator/CalculatorViewModel.kt:97-109`, `241-254`

**Issue:** `onDepotProfileSelected` sets `depotRisiko = profile.riskPercent.toPlainString()` for every branch, then calls `persistPrefs()`, which writes `riskPercent = state.depotRisiko.parsed` into DataStore. For `FREIE_EINGABE` this writes `0.0`. Concretely: a user with a custom risk of `3 %` (Freie Eingabe) who taps `KONSERVATIV` and then taps back to `FREIE_EINGABE` has their stored `riskPercent` clobbered to `0.0`. On relaunch the restore path (`init`, lines 50-54) reads `prefs.riskPercent` for Freie Eingabe and shows `0`, silently losing the previously-entered custom value. The same overwrite happens whenever any preset is selected (stored `riskPercent` becomes the preset percent), so the "last custom risk" is never retained once a preset is touched.

**Fix:** Do not overwrite the persisted free-input risk when a *preset* is selected. Persist the profile id always, but only persist a new `riskPercent` when the active profile is `FREIE_EINGABE` and the value came from the user:
```kotlin
private fun persistPrefs() {
    val state = _uiState.value
    val depot = state.depotGroesse.parseLocaleDouble() ?: return
    viewModelScope.launch {
        val current = prefsManager.prefsFlow.first()
        prefsManager.save(
            current.copy(
                depotSize = depot,
                depotProfile = state.depotProfile,
                // Only Freie Eingabe contributes a user risk; presets keep the prior custom value.
                riskPercent = if (state.depotProfile.isLocked) current.riskPercent
                              else state.depotRisiko.parseLocaleDouble() ?: current.riskPercent
            )
        )
    }
}
```

### WR-02: Locked-preset and restored risk values render with a decimal dot, not the German comma used everywhere else

**File:** `app/src/main/java/com/albuferax/ui/calculator/CalculatorViewModel.kt:26`, `50-54`, `104`

**Issue:** `Double.toPlainString()` produces `"0.5"`, `"2"`, `"1"` (dot decimal separator). These strings are written directly into `uiState.depotRisiko`, which is rendered verbatim in the Depotrisiko `OutlinedTextField`. The rest of the app is German-locale and comma-based: `parseLocaleDouble` accepts commas, `DetailViewModel` explicitly does `.replace('.', ',')` for display, and the labels read "0,5 %". A user selecting "Hohes-Risiko-Depot (0,5 %)" sees the field populate with `0.5`, not `0,5` — inconsistent and confusing for the target German trader audience. The test at `CalculatorViewModelTest.kt:224` asserts `"0.5"`, locking in the wrong separator.

**Fix:** Format prefilled/preset risk and depot values with a comma, matching `DetailViewModel`:
```kotlin
private fun Double.toPlainString() =
    toBigDecimal().stripTrailingZeros().toPlainString().replace('.', ',')
```
Then update the affected assertions to expect `"0,5"` / `"5000"` etc.

### WR-03: `DetailViewModel` duplicates and diverges from the shared `CalculationStrategy`

**File:** `app/src/main/java/com/albuferax/ui/detail/DetailViewModel.kt:136-149`, `164-172`

**Issue:** The detail screen reimplements the position-size formula inline (`depot * risk / 100.0 / (kurs - stop)`) in both `recalc` and `saveEdits`, instead of reusing the injected `CalculationStrategy` that the calculator uses. This is duplicated logic across three call sites with subtly different guards: `recalc` uses strict `kurs > stop`, `saveEdits` uses `stop >= kurs`, and the calculator delegates to `strategy.calculate`. Any future change to the calculation (e.g. fees, rounding, validation messages) must be made in three places and will silently drift. It also bypasses any error semantics the strategy encodes (the calculator surfaces `CalculationResult.Error.message`; detail invents its own German strings).

**Fix:** Inject `CalculationStrategy` into `DetailViewModel` and route both `recalc` and `saveEdits` through `strategy.calculate(CalculationInput(...))`, mapping `Success`/`Error` to UI state. This restores a single source of truth for the math and the validation boundary.

### WR-04: `ExposedDropdownMenuBox` uses a plain `DropdownMenu` instead of `ExposedDropdownMenu`

**File:** `app/src/main/java/com/albuferax/ui/calculator/CalculatorScreen.kt:246-278`

**Issue:** Inside `ExposedDropdownMenuBox` the code nests a plain `androidx.compose.material3.DropdownMenu`. The documented Material 3 pattern is `ExposedDropdownMenuBox { TextField(...menuAnchor()); ExposedDropdownMenu(expanded, onDismissRequest) { items } }`. The plain `DropdownMenu` does not inherit the box's anchor width/positioning contract; combined with `Modifier.fillMaxWidth()` on the menu it can render at an unexpected width or position and does not get the exposed-dropdown sizing/scroll behavior. This is a correctness-of-component-contract issue, not just style.

**Fix:** Replace the inner `DropdownMenu(...)` with `ExposedDropdownMenu(expanded = depotMenuExpanded, onDismissRequest = { depotMenuExpanded = false }) { ... }` and drop the manual `Modifier.fillMaxWidth()` on the menu.

### WR-05: No Room migration test for the highest-risk change in the phase

**File:** `app/src/main/java/com/albuferax/data/local/db/AppDatabase.kt:28-32` (test gap)

**Issue:** The phase's stated highest risk (T-06-03) is the v2→v3 migration on real device data, yet there is no `MigrationTestHelper`-based test that opens a v2 database, runs `MIGRATION_2_3`, and asserts existing rows survive with `depotProfile = NULL` and that the resulting schema validates against v3. `DepotProfileTest` covers the enum and `DetailViewModelTest` covers NULL→label rendering, but nothing exercises the actual SQL or the Room identity-hash validation that would catch CR-01. Pure unit tests cannot detect a migration/schema mismatch.

**Fix:** Add an instrumented (androidTest) migration test:
```kotlin
@Test fun migrate2To3_keepsRows_andAddsNullableColumn() {
    helper.createDatabase(TEST_DB, 2).apply {
        execSQL("INSERT INTO saved_calculations (name, currentPrice, stopPrice, depotSize, riskPercent, shares, riskAmount, positionValue, savedAt) VALUES ('x',1,1,1,1,1,1,1,1)")
        close()
    }
    val db = helper.runMigrationsAndValidate(TEST_DB, 3, true, AppDatabase.MIGRATION_2_3)
    db.query("SELECT depotProfile FROM saved_calculations").use {
        assertTrue(it.moveToFirst()); assertTrue(it.isNull(0))
    }
}
```

### WR-06: Search-result `DropdownMenu` dismiss clears the user's typed query

**File:** `app/src/main/java/com/albuferax/ui/calculator/CalculatorScreen.kt:130-133`

**Issue:** `onDismissRequest = { viewModel.onSearchQueryChanged("") }` — tapping outside the suggestions list (a normal dismiss gesture) wipes the search text the user just typed and cancels the debounce. Dismissing a suggestion popup should not destroy input. (Adjacent to phase scope but in a reviewed file and a clear UX defect.)

**Fix:** On dismiss, only collapse the suggestions (e.g. clear `searchResults`) without resetting `searchQuery`. Add a dedicated `onSearchDismissed()` that sets `searchResults = emptyList()` and leaves `searchQuery` intact.

## Info

### IN-01: `FREIE_EINGABE` selection forces the risk field to "0", forcing an immediate re-type

**File:** `app/src/main/java/com/albuferax/ui/calculator/CalculatorViewModel.kt:97-106`

**Issue:** Selecting Freie Eingabe sets `depotRisiko = "0"` (riskPercent 0.0). This zeroes the result until the user types a value, rather than carrying over the last meaningful risk for editing. Matches the documented DEPOT-03 intent, but consider seeding the field with the previously stored custom risk to reduce friction.

**Fix:** When unlocking, prefill from the persisted `riskPercent` instead of `0` (depends on WR-01 being fixed first).

### IN-02: Unused public surface on `CalculationRepository`

**File:** `app/src/main/java/com/albuferax/data/repository/CalculationRepository.kt:39-41`

**Issue:** `userPrefsFlow` and `saveUserPrefs` are public members not declared on `ICalculationRepository`. The ViewModels inject `IUserPreferencesManager` directly and never use these, so they are dead public API on the concrete class (and not mockable via the interface). Confirm no other caller depends on them; otherwise remove or move behind the interface.

**Fix:** Delete the two members or add them to `ICalculationRepository` if a caller genuinely needs repository-mediated prefs access.

### IN-03: `MenuAnchorType` import ordering / unused-import risk

**File:** `app/src/main/java/com/albuferax/ui/calculator/CalculatorScreen.kt:32-33`

**Issue:** `import androidx.compose.material3.MenuAnchorType` is placed before `Icon`, breaking alphabetical import grouping. Minor, but if WR-04 is applied and `menuAnchor`/`MenuAnchorType` usage changes, verify no import is left dangling (lint will flag unused imports as warnings).

**Fix:** Re-run IDE "Optimize Imports" after applying WR-04.

### IN-04: Calculator locked-risk display depends on `Double` formatting of preset percents

**File:** `app/src/main/java/com/albuferax/domain/model/DepotProfile.kt:16-19`

**Issue:** The label string ("... (2,0 %)") and the numeric `riskPercent` (2.0) are maintained as two independent literals. They agree today, but a future edit to one without the other would desync the dropdown label from the value applied to the field. Not a current bug — flagged so the dual-literal coupling is intentional and tested (it is, in `DepotProfileTest`).

**Fix:** No change required; keep the `DepotProfileTest` label/percent assertions as the guard against drift.

---

_Reviewed: 2026-06-02_
_Reviewer: Claude (gsd-code-reviewer)_
_Depth: standard_
