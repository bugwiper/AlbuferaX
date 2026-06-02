---
phase: 06-depot-risk-profiles
plan: 04
subsystem: detail-view
tags: [detail, depot-profile, read-only-label, ui, viewmodel, tdd]
requires:
  - "06-01: DepotProfile enum (fromId total, label, FREIE_EINGABE fallback)"
  - "06-02: SavedCalculationEntity.depotProfile String? column (NULL = legacy)"
provides:
  - "DetailUiState.depotProfileLabel (read-only save-time profile label)"
  - "Read-only profile header at top of detail Eingaben card"
affects:
  - "DEPOT-05 (detail half complete)"
tech-stack:
  added: []
  patterns:
    - "Save-time snapshot label: derived once in init, never re-classified on edit"
    - "Total mapping via DepotProfile.fromId for NULL/legacy safety (D-06, T-06-09)"
key-files:
  created: []
  modified:
    - app/src/main/java/com/albuferax/ui/detail/DetailViewModel.kt
    - app/src/main/java/com/albuferax/ui/detail/DetailScreen.kt
    - app/src/test/java/com/albuferax/ui/detail/DetailViewModelTest.kt
decisions:
  - "Label reflects the save-time stored profile only; editing Depotrisiko does NOT re-classify it (Claude's Discretion in CONTEXT)"
  - "NULL/legacy stored ids render as 'Freie Eingabe' via DepotProfile.fromId (D-06)"
  - "Header is a plain bold Text at the top of the Eingaben card — no dropdown, no DetailRow (D-05)"
metrics:
  duration: ~10m
  completed: 2026-06-02
  tasks_completed: 3
  tasks_total: 4
  files_changed: 3
---

# Phase 6 Plan 4: Read-only Depot Profile in Detail View Summary

Saved calculations now surface their stored depot profile as a read-only bold header at the top of the detail Eingaben card, with NULL/legacy rows shown as "Freie Eingabe" and no dropdown — completing the detail half of DEPOT-05 without disturbing the existing inline-edit behavior.

## What Was Built

- **`DetailUiState.depotProfileLabel: String = "Freie Eingabe"`** — a read-only field holding the label of the profile the calculation was saved with.
- **`DetailViewModel.init` population** — sets `depotProfileLabel = DepotProfile.fromId(entity.depotProfile).label`. `fromId` is total, so NULL (pre-migration rows) and any unknown/legacy id deterministically degrade to `FREIE_EINGABE` → `"Freie Eingabe"` (D-06, threat T-06-09).
- **No re-classification on edit** — the label is set only in `init`. `recalc`, `onRiskPercentChanged`, and `saveEdits` all flow through `state.copy(...)`, which preserves `depotProfileLabel` unchanged; the label therefore reflects the save-time profile, not the currently-edited risk value.
- **Detail header** — a bold `Text` (`titleSmall`, `FontWeight.Bold`, `onSecondaryContainer`) bound to `uiState.depotProfileLabel`, inserted at the very top of the Eingaben card's inner `Column`, above the "Eingaben" title, followed by an 8.dp spacer. It is a plain Text, not a `DetailRow` and not a dropdown (D-05). The Depotrisiko `OutlinedTextField` remains fully editable (no `enabled = false`).

## Tasks Completed

| Task | Name | Commit | Files |
| ---- | ---- | ------ | ----- |
| 1 | Failing tests for depotProfileLabel derivation (RED) | d38596f | DetailViewModelTest.kt |
| 2 | Add depotProfileLabel to DetailUiState + populate in init (GREEN) | e53e14a | DetailViewModel.kt |
| 3 | Render read-only profile header at top of Eingaben card | 8e2764f | DetailScreen.kt |
| 4 | Human-verify the header + NULL fallback in detail | — | (pending — see below) |

## Tests Added (Task 1)

- `init maps stored KONSERVATIV profile to its label` → `"Konservatives Depot (2,0 %)"`
- `init maps stored FREIE_EINGABE profile to Freie Eingabe label` → `"Freie Eingabe"`
- `init maps NULL stored profile to Freie Eingabe label` → `"Freie Eingabe"` (D-06)
- `onRiskPercentChanged does not re-classify the depotProfileLabel` → label stays `"Konservatives Depot (2,0 %)"` after editing risk

These reuse the existing `FakeDetailRepository` and `testEntity` via `.copy(depotProfile = ...)`. The `testEntity` default `depotProfile = null` covers the NULL case directly.

## Deviations from Plan

### Verification deferred — build tooling unavailable in this environment

- **Found during:** Tasks 1–3 verification steps (all specify `./gradlew`).
- **Issue:** Gradle cannot run in this execution environment ("Unable to establish loopback connection"), and `kotlinc` is not installed, so `testDebugUnitTest` (Tasks 1/2 RED→GREEN gate) and `assembleDebug` (Task 3) could not be executed here.
- **Resolution:** Performed a rigorous static review in place of automated verification:
  - **Task 1 RED:** Tests reference `state.depotProfileLabel`, which did not exist on `DetailUiState` at commit time → the suite would not compile against the pre-Task-2 ViewModel, the expected RED state for a new-field TDD cycle.
  - **Task 2 GREEN:** `DepotProfile.fromId(id: String?)` (from 06-01) is total and returns `FREIE_EINGABE` for null/unknown; `entity.depotProfile` is `String?` (06-02 column). All four tests map correctly (KONSERVATIV → label, FREIE_EINGABE → label, null → "Freie Eingabe", edit preserves label via `copy`). Existing `DetailUiState(...)` construction simply gains one more named arg with a default, so the other 11 tests are unaffected.
  - **Task 3 build:** The header uses only already-imported symbols (`Text`, `FontWeight`, `MaterialTheme`, `Spacer`, `height`, `dp`); `onSecondaryContainer` is a valid Material3 color slot paired with the card's `secondaryContainer`; no syntax or reference issues. The Depotrisiko field was left untouched.
- **Action required:** Full `./gradlew testDebugUnitTest` and `./gradlew assembleDebug` must be run by the user in Android Studio to confirm (see Pending Human Verification below). This is the only deviation; the planned code changes were implemented exactly as written.

## Pending Human Verification (Android Studio)

> Gradle and the emulator cannot run in this environment, so the following are pending the user's confirmation in Android Studio. Task 4 (`checkpoint:human-verify`) is NOT marked done — it awaits explicit approval.

**Automated checks to run first:**
- `cd app && ./gradlew testDebugUnitTest --tests "com.albuferax.ui.detail.DetailViewModelTest"` → expect GREEN (all 15 tests).
- `cd app && ./gradlew assembleDebug` → expect BUILD SUCCESSFUL.

**Manual verification steps (verbatim from plan Task 4):**
1. Install the debug app (`./gradlew installDebug` from the app module). Use a build that already has Plan 06-03's calculator changes so you can create profiled saves.
2. In the calculator, select "Konservatives Depot (2,0 %)", enter a valid Kurs > Stop and a Depotgröße, save it under a name. Open it from the history: CONFIRM the Eingaben card shows "Konservatives Depot (2,0 %)" as a bold header at the TOP of the card (above "Eingaben"), with NO dropdown.
3. Repeat saving one calculation under "Freie Eingabe": its detail header reads "Freie Eingabe".
4. If you have a calculation saved BEFORE this update (a pre-migration row), open it: CONFIRM it shows "Freie Eingabe" (NULL profile fallback, D-06). If none exists, this is covered by the unit test — note that.
5. In any detail view, edit the Depotrisiko field (it must still be editable) and CONFIRM the header label does NOT change in response to the edit, and that there is no profile dropdown anywhere in detail.

**Resume signal:** Type "approved" or describe what looked wrong (label missing, wrong position, a dropdown appeared, label changed on edit, NULL not mapped to Freie Eingabe).

## Threat Model Compliance

- **T-06-09 (Tampering — stored id → detail label):** Mitigated. `DepotProfile.fromId(entity.depotProfile)` is total; NULL/legacy/unknown ids resolve to `FREIE_EINGABE` → "Freie Eingabe" instead of crashing. Covered by the NULL-mapping unit test (Test 14).
- **T-06-10 (Information Disclosure — label shown in detail):** Accepted per plan. Non-sensitive preset name; detail view is local and already displays all inputs. No new disclosure surface.
- No new threat surface introduced (read-only display over already-persisted local data; no network, no auth, no new writes).

## Known Stubs

None. The label is wired to real persisted data via `DepotProfile.fromId(entity.depotProfile)`; no placeholder/mock values remain.

## Self-Check: PASSED

- DetailViewModel.kt — FOUND (modified, depotProfileLabel field + init population)
- DetailScreen.kt — FOUND (modified, header Text)
- DetailViewModelTest.kt — FOUND (modified, 4 new tests)
- Commit d38596f — FOUND
- Commit e53e14a — FOUND
- Commit 8e2764f — FOUND
