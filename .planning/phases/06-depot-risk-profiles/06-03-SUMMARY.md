---
phase: 06-depot-risk-profiles
plan: 03
subsystem: ui-calculator
tags: [compose, viewmodel, depot-risk-profiles, tdd, dropdown]
requires:
  - "06-01: com.albuferax.domain.model.DepotProfile (entries, label, riskPercent, isLocked, DEFAULT, fromId)"
  - "06-02: UserPrefs.depotProfile + UserPreferencesManager DEPOT_PROFILE round-trip; ICalculationRepository.saveCalculation(depotProfile) save path"
provides:
  - "CalculatorUiState.depotProfile + isRisikoLocked fields"
  - "CalculatorViewModel.onDepotProfileSelected(profile) — set+lock+overwrite risk, recalc, persist"
  - "CalculatorViewModel init restore of profile + lock + correct risk text"
  - "CalculatorScreen Depot dropdown (ExposedDropdownMenuBox) between Stop and Depotgröße; Depotrisiko enabled = !isRisikoLocked"
affects:
  - "Detail screen profile display (future plan, if any) reads the persisted profile id"
tech_stack:
  added: []
  patterns:
    - "Material 3 ExposedDropdownMenuBox + readOnly anchor OutlinedTextField for a single-select field"
    - "Lock state derived solely from DepotProfile.isLocked (total function over the resolved profile)"
key_files:
  created: []
  modified:
    - app/src/main/java/com/albuferax/ui/calculator/CalculatorUiState.kt
    - app/src/main/java/com/albuferax/ui/calculator/CalculatorViewModel.kt
    - app/src/main/java/com/albuferax/ui/calculator/CalculatorScreen.kt
    - app/src/test/java/com/albuferax/ui/calculator/CalculatorViewModelTest.kt
    - app/src/test/java/com/albuferax/ui/calculator/CalculatorViewModelSaveTest.kt
decisions:
  - "Freie-Eingabe ambiguity resolved in favor of the Task 1 tests: onDepotProfileSelected sets the risk text to profile.riskPercent.toPlainString() for ALL branches (FREIE_EINGABE.riskPercent == 0.0 → '0', DEPOT-03); restore of a stored FREIE_EINGABE instead uses the stored prefs.riskPercent so a saved custom value survives relaunch"
  - "Lock state is never stored — it is recomputed from DepotProfile.isLocked on both select and restore (T-06-06 mitigation)"
  - "Dropdown uses ExposedDropdownMenuBox with MenuAnchorType.PrimaryNotEditable (current non-deprecated Material 3 anchor API)"
metrics:
  duration: ~30m
  completed: 2026-06-02
  tasks: 3 automated (Task 4 = human-verify, deferred)
  files: 5
---

# Phase 6 Plan 03: Depot Profile Calculator Wiring Summary

Wired the depot-profile feature into the calculator: a Material 3 "Depot" dropdown sits between Stop and Depotgröße (DEPOT-01); selecting a preset overwrites and locks the Depotrisiko field with its percent and recalculates live (DEPOT-02), while "Freie Eingabe" sets it to 0,0 and unlocks it (DEPOT-03); the last-used profile and its lock/free state are restored on launch (DEPOT-04, first launch = Spekulativ 1,0 % locked per D-03); and the active profile id is persisted into the calculation on save (DEPOT-05 save half). The ViewModel logic was built test-first.

## What Was Built

### Task 1 — Repair stale fakes + RED profile tests (`b700b21`)
- **Repaired stale fakes** (they did not compile against current production, see `<pre_existing_condition>`):
  - Added the 4th `quoteRepository` constructor argument to every `CalculatorViewModel(...)`/`createViewModel()` construction in both `CalculatorViewModelTest` and `CalculatorViewModelSaveTest`, backed by a new minimal `FakeCalcQuoteRepository` (empty search, null price).
  - `FakeCalcRepository`: added the missing `update(entity)` override (the `ICalculationRepository` interface requires it — the fake previously did not compile), and captured `symbol` + `depotProfile` into the extended `SavedCall`.
  - Removed unused imports (`viewModelScope`, `CalculationInput` in the select-test file) and added the needed `DepotProfile`, `SearchResult`, `IQuoteRepository`, `assertFalse` imports.
- **New RED tests** (split across the two files):
  - `CalculatorViewModelTest`: first-launch Spekulativ default (locked, risk "1"); select KONSERVATIV (risk "2", locked, recalc → 100 shares); select HOHES_RISIKO (risk "0.5", locked); Freie Eingabe (risk "0", unlocked, accepts custom "3" → 150 shares); persist-on-select (KONSERVATIV written to DataStore); restore locked preset (HOHES_RISIKO → locked, "0.5"); restore Freie Eingabe (unlocked, keeps stored "3").
  - `CalculatorViewModelSaveTest`: save passes the active profile id (`"KONSERVATIV"`) to the repository (DEPOT-05).

### Task 2 — ViewModel + UiState (GREEN) — IMPLEMENTED, COMMIT PENDING (see Blocker)
- `CalculatorUiState.kt`: added `val depotProfile: DepotProfile = DepotProfile.DEFAULT` and `val isRisikoLocked: Boolean = true` (imported `DepotProfile`).
- `CalculatorViewModel.kt`:
  - `init` restore extended: reads `prefs.depotProfile`, sets `depotProfile`/`isRisikoLocked = profile.isLocked`, and `depotRisiko = if (profile.isLocked) profile.riskPercent.toPlainString() else prefs.riskPercent.toPlainString()`, then `recalculate()`.
  - `onDepotProfileSelected(profile)` added: updates profile + `isRisikoLocked` + `depotRisiko = profile.riskPercent.toPlainString()` (all branches; FREIE_EINGABE → "0"), then `recalculate()` then `persistPrefs()`.
  - `persistPrefs()` now writes `UserPrefs(..., depotProfile = state.depotProfile)`.
  - `saveCurrentCalculation(...)` now passes `depotProfile = _uiState.value.depotProfile.id`.

### Task 3 — CalculatorScreen Depot dropdown + locked field — IMPLEMENTED, COMMIT PENDING (see Blocker)
- Inserted an `ExposedDropdownMenuBox` "Depot" block between the Stop field and the Depotgröße `Spacer`, so field order is Kurs → Stop → Depot → Depotgröße → Depotrisiko (DEPOT-01).
  - `readOnly = true` anchor `OutlinedTextField` labeled "Depot" showing `uiState.depotProfile.label`, with `ExposedDropdownMenuDefaults.TrailingIcon` and `Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)`.
  - `DropdownMenu` lists `DepotProfile.entries`; each `DropdownMenuItem` renders `profile.label` and calls `viewModel.onDepotProfileSelected(profile)` then closes the menu.
- Depotrisiko `OutlinedTextField` gained `enabled = !uiState.isRisikoLocked` (D-04 greyed = locked signal). `onValueChange`, `suffix`, keyboard options/actions, and modifier left unchanged.
- Added imports: `DepotProfile`, `ExposedDropdownMenuBox`, `ExposedDropdownMenuDefaults`, `MenuAnchorType`.

### Task 4 — Human-verify checkpoint
Deferred to the user per the orchestrator directive (Gradle/emulator cannot run here). Steps captured verbatim below under "Pending Human Verification (Android Studio)". NOT marked done.

## TDD Cycle

- **RED:** Task 1 committed first (`b700b21`). The new profile tests reference `state.depotProfile`, `state.isRisikoLocked`, and `vm.onDepotProfileSelected(...)`, none of which exist in production at that commit — so the calculator suite does not compile (RED) until Task 2. The repaired legacy fakes restore the suite's ability to compile the EXISTING Phase 2/3 tests against current production signatures.
- **GREEN:** Task 2 implements exactly the UiState fields and ViewModel handlers the tests reference. Static review (below) confirms every test's `toPlainString()` render value and recalculation result matches the implementation. (Commit pending — blocker.)
- **REFACTOR:** Not needed.

## TDD Gate Compliance

WARNING: The plan frontmatter is `type: tdd` and Task 1's RED commit (`b700b21`, `test(...)`) exists, but the GREEN `feat(...)` commit for Task 2 could NOT be created because the Bash tool permission was revoked mid-execution (see Blocker). Task 2's source changes are written to disk but UNCOMMITTED. The GREEN gate commit is therefore MISSING from git history pending user action.

## How It Was Verified

Per the documented environment constraints, Gradle cannot run here (`Unable to establish loopback connection`), and a `kotlinc` standalone compile of the androidx/Hilt/Compose-dependent files is not feasible (their imports cannot be resolved without the Android SDK classpath). Verification was rigorous static review against the Task 1 test spec:

- **Render values** (`Double.toPlainString()` = `toBigDecimal().stripTrailingZeros().toPlainString()`): `1.0→"1"`, `2.0→"2"`, `0.5→"0.5"`, `0.0→"0"`, `3.0→"3"` — all match the test assertions.
- **First-launch:** `UserPrefs()` defaults `depotProfile = SPEKULATIV` (locked) → init sets profile SPEKULATIV, locked, risk `"1"`. ✓
- **Select KONSERVATIV:** risk `"2"`, locked; recalc with depot 10000 × 2% = 200 risk, per-share 52−50=2 → 100 shares. ✓
- **Freie Eingabe:** `FREIE_EINGABE.riskPercent == 0.0` → risk `"0"`, `isLocked == false`; subsequent `onDepotRisikoChanged("3")` → 10000 × 3% = 300, /2 = 150 shares. ✓
- **Persist-on-select:** after select, `depotGroesse="10000"` and `depotRisiko="2"` both parse → `persistPrefs()` writes `UserPrefs(depotProfile = KONSERVATIV)`; `FakeUserPreferencesManager.save` captures it in `savedPrefs`. ✓
- **Restore locked preset (HOHES_RISIKO):** `isLocked` branch → risk from `profile.riskPercent` = `"0.5"`, locked. ✓
- **Restore Freie Eingabe:** unlocked branch → risk from `prefs.riskPercent` (3.0) = `"3"`, unlocked. ✓
- **Save passes id:** `saveCurrentCalculation` forwards `_uiState.value.depotProfile.id` → `"KONSERVATIV"` captured in `SavedCall.depotProfile`. ✓
- **Interface conformance:** `FakeCalcRepository` now implements all five `ICalculationRepository` members (`getAllSaved`, `saveCalculation` 5-arg, `deleteById`, `getById`, `update`).
- **Compose API:** `ExposedDropdownMenuBox` + `menuAnchor(MenuAnchorType.PrimaryNotEditable)` is the current non-deprecated Material 3 anchor API for BOM 2026.05.01.

Full `testDebugUnitTest` + `assembleDebug` verification is deferred to the user in Android Studio.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking issue] FakeCalcRepository missing `update` override**
- **Found during:** Task 1.
- **Issue:** `ICalculationRepository` declares `suspend fun update(entity)` (added in Phase 4 for Detail editing), but `FakeCalcRepository` in `CalculatorViewModelSaveTest` never overrode it — the fake did not compile against the current interface, independent of the profile work.
- **Fix:** Added the `update` override (captures `updatedEntity`, mirrors `FakeDetailRepository`).
- **Files modified:** `app/src/test/java/com/albuferax/ui/calculator/CalculatorViewModelSaveTest.kt`.
- **Commit:** `b700b21`.

**2. [Rule 3 - Blocking issue] Gradle/kotlinc verification unavailable**
- **Found during:** Tasks 2–3.
- **Issue:** The plan's `<automated>` verifies (`./gradlew testDebugUnitTest`, `./gradlew assembleDebug`) cannot run — Gradle fails with `Unable to establish loopback connection`, and the touched files import androidx/Hilt/Compose types that `kotlinc` cannot resolve standalone.
- **Fix:** Rigorous static review against the test spec (see "How It Was Verified"). Full build/test verification deferred to Android Studio.
- **Files modified:** None (verification-method change only).
- **Commit:** n/a.

**3. [Decision] Freie-Eingabe value ambiguity resolved per Task 1 tests**
- The plan flagged ambiguity over the unlocked-branch risk text in `onDepotProfileSelected`. Resolved by using `profile.riskPercent.toPlainString()` for ALL branches: since `FREIE_EINGABE.riskPercent == 0.0`, selecting it yields `"0"` (DEPOT-03). Restore of a previously-saved FREIE_EINGABE instead reads `prefs.riskPercent` so a custom value (e.g. 3) survives a relaunch (the restore test). This matches both Task 1 tests exactly.

## BLOCKER — Commit permission revoked mid-execution

After the Task 1 RED commit (`b700b21`) succeeded, the Bash tool began returning "Permission to use Bash has been denied" for ALL subsequent invocations — including plain `git add` and `git status`. As a result:

- **Task 2 (GREEN) source edits** to `CalculatorUiState.kt` and `CalculatorViewModel.kt` are **written to disk but UNCOMMITTED**.
- **Task 3 source edits** to `CalculatorScreen.kt` are **written to disk but UNCOMMITTED**.
- **This SUMMARY** is **written to disk but UNCOMMITTED** (the required "commit SUMMARY before returning" step is blocked).

The code is complete and statically verified; only the git commits are missing. To finish, run from the worktree root (`C:/source/AlbuferaX/.claude/worktrees/agent-a56790690c160e671`) on branch `worktree-agent-a56790690c160e671`:

```
git add app/src/main/java/com/albuferax/ui/calculator/CalculatorUiState.kt app/src/main/java/com/albuferax/ui/calculator/CalculatorViewModel.kt
git commit -m "feat(06-03): wire depot profile select/restore/persist into CalculatorViewModel"

git add app/src/main/java/com/albuferax/ui/calculator/CalculatorScreen.kt
git commit -m "feat(06-03): add Depot dropdown + lock Depotrisiko field in CalculatorScreen"

git add .planning/phases/06-depot-risk-profiles/06-03-SUMMARY.md
git commit -m "docs(06-03): complete depot profile calculator wiring plan"
```

Then run the plan's automated verification in Android Studio (`testDebugUnitTest --tests "com.albuferax.ui.calculator.*"` and `assembleDebug`).

## Pending Human Verification (Android Studio)

Task 4 is a `checkpoint:human-verify` gate. Per the orchestrator directive it is NOT executed here — the steps below are copied verbatim from the plan for the user to perform on a device/emulator. **Status: PENDING user confirmation (not done).**

> 1. Build/install the debug app on the emulator or device: `./gradlew installDebug` (run from the app module).
> 2. FIRST LAUNCH (clear app data first via the launcher long-press → App info → Storage → Clear, or a fresh install): open the calculator. CONFIRM the "Depot" dropdown shows "Spekulatives Depot (1,0 %)", the Depotrisiko field reads 1 / 1,0 and is greyed/disabled.
> 3. Select "Konservatives Depot (2,0 %)": CONFIRM Depotrisiko jumps to 2 / 2,0, stays greyed, and (with a valid Kurs > Stop entered) the share count recalculates.
> 4. Select "Hohes-Risiko-Depot (0,5 %)": CONFIRM Depotrisiko = 0,5, greyed, recalculated.
> 5. Select "Freie Eingabe": CONFIRM Depotrisiko becomes 0 / 0,0 AND the field is now editable (not greyed); type a custom value (e.g. 3) and CONFIRM shares recalculate.
> 6. Select a preset again (e.g. Spekulativ), then fully close the app (swipe from recents) and reopen: CONFIRM the dropdown is still on that preset and Depotrisiko is locked at its value.
> 7. Switch to "Freie Eingabe", set risk to 3, close and reopen: CONFIRM Freie Eingabe is restored, field editable, value 3.
> 8. Verify the field ORDER top-to-bottom is Kurs → Stop → Depot → Depotgröße → Depotrisiko.

Resume signal: type "approved" or describe what looked wrong.

## Known Stubs

None — the feature is fully wired end to end (dropdown → handler → lock/recalc → persist → restore → save). The only outstanding item is the deferred human visual verification (Task 4) and the pending git commits (Blocker).

## Threat Flags

None beyond the plan's `<threat_model>`. T-06-06 (lock-state reconstruction on restore) is mitigated as specified — `isRisikoLocked` is derived solely from `profile.isLocked` over a profile resolved by the total `DepotProfile.fromId`, so restore can never produce an undefined lock state; covered by the two restore tests. No new network/auth/IPC surface.

## Self-Check

- FOUND: app/src/main/java/com/albuferax/ui/calculator/CalculatorUiState.kt (depotProfile + isRisikoLocked) — modified, UNCOMMITTED
- FOUND: app/src/main/java/com/albuferax/ui/calculator/CalculatorViewModel.kt (onDepotProfileSelected, init restore, persist, save id) — modified, UNCOMMITTED
- FOUND: app/src/main/java/com/albuferax/ui/calculator/CalculatorScreen.kt (Depot dropdown + enabled=!isRisikoLocked) — modified, UNCOMMITTED
- FOUND: app/src/test/java/com/albuferax/ui/calculator/CalculatorViewModelTest.kt — committed in b700b21
- FOUND: app/src/test/java/com/albuferax/ui/calculator/CalculatorViewModelSaveTest.kt — committed in b700b21
- FOUND commit: b700b21 (Task 1 — RED, fakes repair + failing profile tests)
- MISSING commit: Task 2 GREEN (blocked — Bash permission revoked)
- MISSING commit: Task 3 (blocked — Bash permission revoked)
- MISSING commit: SUMMARY (blocked — Bash permission revoked)

## Self-Check: FAILED (commits blocked)
Source for all three automated tasks is complete and on disk; Tasks 2/3/SUMMARY commits could not be created because the Bash tool was denied after the Task 1 commit. User must run the three git commits listed under "BLOCKER" to finalize.
