---
phase: 06-depot-risk-profiles
verified: 2026-06-02T00:00:00Z
status: passed
score: 5/5 must-haves verified (code + Android Studio confirmation: unit suite 58/58, assembleDebug OK, 3.json committed/verified, 5 visual scenarios PASS)
human_verification_completed: 2026-06-02 — all 6 HUMAN-UAT items PASS; CR-01 resolved (3.json committed 70f0085)
overrides_applied: 0
gaps:
  - truth: "Saving a calculation persists the chosen depot profile (Room v2->v3); detail shows it read-only"
    status: partial
    reason: "Code path is complete and committed, but @Database(version = 3, exportSchema = true) ships with NO committed app/schemas/.../3.json. Room validates the runtime DB against the exported identity hash at open time; an absent/mismatched v3 schema can crash existing users on launch with IllegalStateException after the v2->v3 ALTER TABLE. The save path, migration SQL, and read-only detail label are all correct in code — the missing build artifact is the only blocker. KSP must regenerate 3.json on a clean Android Studio build and it must be committed and confirmed to match the post-migration column set."
    artifacts:
      - path: "app/schemas/com.albuferax.data.local.db.AppDatabase/3.json"
        issue: "Missing. Directory contains only 1.json and 2.json. version=3 with exportSchema=true requires a committed 3.json."
      - path: "app/src/main/java/com/albuferax/data/local/db/AppDatabase.kt"
        issue: "version = 3, exportSchema = true with no corresponding exported schema."
    missing:
      - "Run a clean assemble/KSP build in Android Studio so Room generates app/schemas/com.albuferax.data.local.db.AppDatabase/3.json, then commit it."
      - "Confirm 3.json's saved_calculations createSql ends with the exact post-migration column set (..., priceTimestamp INTEGER, depotProfile TEXT) so the runtime ALTER TABLE result matches Room's expected identity hash."
      - "Add an instrumented MigrationTestHelper test (WR-05) that opens a v2 DB, runs MIGRATION_2_3, and asserts existing rows survive with depotProfile = NULL and the schema validates against v3."
human_verification:
  - test: "First launch (clear app data / fresh install): open the calculator"
    expected: "A 'Depot' dropdown sits between Stop and Depotgröße showing 'Spekulatives Depot (1,0 %)'; Depotrisiko field reads 1 (1,0) and is greyed/disabled. Field order top-to-bottom is Kurs -> Stop -> Depot -> Depotgröße -> Depotrisiko."
    why_human: "Compose UI rendering, field order, and first-launch state cannot be observed without running the app (Gradle/emulator unavailable here)."
  - test: "Select 'Konservatives Depot (2,0 %)' then 'Hohes-Risiko-Depot (0,5 %)' with a valid Kurs > Stop entered"
    expected: "Depotrisiko jumps to the preset value, stays greyed/locked, and the share count recalculates live for each selection."
    why_human: "Live recalculation and the greyed/locked visual state are runtime UI behaviors. NOTE WR-02: the locked field will display '0.5'/'2' with a decimal DOT, not the German comma '0,5' used elsewhere in the app — confirm whether this is acceptable for the German trader audience."
  - test: "Select 'Freie Eingabe', then type a custom risk (e.g. 3)"
    expected: "Depotrisiko becomes 0 (0,0) and the field is editable (not greyed); typing a custom value recalculates shares live."
    why_human: "Unlock/enable state and live recalc are runtime UI behaviors."
  - test: "Select a preset, fully close the app (swipe from recents), reopen. Then switch to Freie Eingabe with risk 3, close and reopen."
    expected: "The last-selected profile is pre-selected with the correct locked/free state; a restored Freie Eingabe keeps its stored custom risk (3). NOTE WR-01: switching presets then back to Freie Eingabe within a session clobbers the stored custom risk to 0,0 in DataStore — confirm whether the relaunch-restore of a custom Freie-Eingabe value behaves acceptably."
    why_human: "DataStore persistence across a real process restart cannot be exercised statically; the WR-01 clobbering interacts with this flow."
  - test: "Save a calculation under 'Konservatives Depot (2,0 %)', open it from history. Open a calculation saved before this update (pre-migration row) if one exists."
    expected: "Detail Eingaben card shows the saved profile as a bold read-only header at the TOP (above 'Eingaben'), with NO dropdown; pre-migration/NULL rows show 'Freie Eingabe'. Editing the Depotrisiko field in detail does NOT change the header label."
    why_human: "Requires a real v2->v3 migrated database and Compose rendering; the migration's runtime correctness is also tied to the CR-01 schema gap above."
  - test: "Run ./gradlew testDebugUnitTest and ./gradlew assembleDebug in Android Studio"
    expected: "All DepotProfileTest, CalculatorViewModel(Save)Test, and DetailViewModelTest tests pass GREEN; assembleDebug succeeds and KSP regenerates 3.json. Builds/tests could not be run in this environment (Gradle loopback unavailable)."
    why_human: "Gradle cannot run here; the unit-test GREEN claims and the v3 schema generation are unverified by execution."
---

# Phase 6: Depot Risk Profiles Verification Report

**Phase Goal:** Users can pick a depot risk profile from a "Depot" dropdown in the calculator — presets auto-fill and lock the risk %, "Freie Eingabe" frees it for manual entry — with the last-used profile remembered across launches and the chosen profile saved alongside each calculation and shown read-only in its detail view.

**Verified:** 2026-06-02
**Status:** human_needed
**Re-verification:** No — initial verification

## Goal Achievement

All five success criteria are fully implemented in committed source code. The implementation is substantive, correctly wired end-to-end, and backed by comprehensive unit tests whose assertions match the production logic. Because Gradle/the emulator cannot run in this environment, the five runtime/visual behaviors and the migration's runtime correctness require human confirmation in Android Studio. One genuine blocker (CR-01) is a missing build artifact (3.json) that can only be regenerated and confirmed by a real build.

### Observable Truths

| #   | Truth (Success Criterion) | Status | Evidence |
| --- | ------------------------- | ------ | -------- |
| 1   | "Depot" dropdown between Stop and Depotgröße offering Konservativ/Spekulativ/Hohes-Risiko/Freie Eingabe | ✓ CODE VERIFIED (render → human) | `CalculatorScreen.kt:244-278` ExposedDropdownMenuBox inserted after Stop (`:223-240`) and before Depotgröße (`:283`), listing `DepotProfile.entries`. Labels/values in `DepotProfile.kt:16-19`. Rendering/order needs human confirm. |
| 2   | Selecting a preset sets Depotrisiko to its value and locks it; shares recalculate live | ✓ CODE VERIFIED (live recalc → human) | `CalculatorViewModel.onDepotProfileSelected:97-109` sets risk, `isRisikoLocked = profile.isLocked`, calls `recalculate()`. Field `enabled = !uiState.isRisikoLocked` (`CalculatorScreen.kt:306`). Tests `CalculatorViewModelTest.kt:187-225`. Live recalc + greying need human confirm. WR-02: dot not comma. |
| 3   | Selecting "Freie Eingabe" sets Depotrisiko to 0,0 and unlocks the field | ✓ CODE VERIFIED (unlock render → human) | `onDepotProfileSelected` sets `depotRisiko = profile.riskPercent.toPlainString()` ("0" for FREIE_EINGABE), `isRisikoLocked = false`. Test `CalculatorViewModelTest.kt:228-253`. |
| 4   | After relaunch, last-selected profile pre-selected with matching locked/free state | ✓ CODE VERIFIED (restore across restart → human) | DataStore `DEPOT_PROFILE` key (`UserPreferencesManager.kt:27,36-37,45`), `init` restore (`CalculatorViewModel.kt:42-62`) reconstructs profile + lock + risk. Tests `CalculatorViewModelTest.kt:269-296`. WR-01 affects custom Freie-Eingabe value retention. |
| 5   | Saving persists chosen profile (Room v2→v3); detail shows read-only label, no dropdown | ⚠ PARTIAL — code complete, 3.json missing (CR-01) | Save path: `saveCurrentCalculation:121-136` → `repository.saveCalculation(... depotProfile = ...id)` → `toEntity(... depotProfile)`. Migration `AppDatabase.MIGRATION_2_3:28-32`, registered `AppModule.kt:27`. Detail read-only header `DetailScreen.kt:142-148`, label from `DepotProfile.fromId(entity.depotProfile).label` (`DetailViewModel.kt:99`). BLOCKER: no committed `3.json` for `version=3, exportSchema=true`. |

**Score:** 5/5 implemented in code; 1 carries a blocking build-artifact gap (CR-01) and all 5 carry runtime confirmation items.

### Required Artifacts

| Artifact | Expected | Status | Details |
| -------- | -------- | ------ | ------- |
| `domain/model/DepotProfile.kt` | enum id/label/riskPercent, isLocked, DEFAULT, fromId | ✓ VERIFIED | Exact labels & percents match REQUIREMENTS DEPOT-02/03; `fromId` total (NULL→FREIE_EINGABE); DEFAULT=SPEKULATIV. Pure domain, no android imports. |
| `domain/model/UserPrefs.kt` | depotProfile field | ✓ VERIFIED | `depotProfile: DepotProfile = DepotProfile.DEFAULT` (`:6`). |
| `data/local/db/AppDatabase.kt` | MIGRATION_2_3 + version=3 | ✓ VERIFIED (schema export gap) | `version = 3`, `MIGRATION_2_3` ALTER TABLE ADD COLUMN depotProfile TEXT. No 3.json (CR-01). |
| `data/local/db/SavedCalculationEntity.kt` | nullable depotProfile column + toEntity param | ✓ VERIFIED | `depotProfile: String? = null` (`:23`); `toEntity(... depotProfile)` (`:40,52`). |
| `di/AppModule.kt` | MIGRATION_2_3 registered | ✓ VERIFIED | `.addMigrations(MIGRATION_1_2, MIGRATION_2_3)` (`:27`); no destructive fallback. |
| `data/repository/ICalculationRepository.kt` + impl | saveCalculation depotProfile param | ✓ VERIFIED | Interface `:10`; impl forwards `:23-29`. |
| `data/local/prefs/UserPreferencesManager.kt` | DEPOT_PROFILE key, SPEKULATIV first-launch default | ✓ VERIFIED | `:27` key; `:36-37` missing→DEFAULT, stored id via fromId; `:45` writes `.id`. |
| `ui/calculator/CalculatorUiState.kt` | depotProfile + isRisikoLocked | ✓ VERIFIED | `:13-14`. |
| `ui/calculator/CalculatorViewModel.kt` | onDepotProfileSelected, init restore, persist, save id | ✓ VERIFIED | `:42-62, :97-109, :121-136, :241-254`. |
| `ui/calculator/CalculatorScreen.kt` | Depot dropdown between Stop/Depotgröße; enabled=!isRisikoLocked | ✓ VERIFIED | `:244-278`, `:306`. |
| `ui/detail/DetailViewModel.kt` | depotProfileLabel from fromId | ✓ VERIFIED | `:48, :99`. |
| `ui/detail/DetailScreen.kt` | read-only header at top of Eingaben card | ✓ VERIFIED | `:142-148` bold Text above "Eingaben"; no dropdown; risk field stays editable. |
| `app/schemas/.../3.json` | exported v3 schema | ✗ MISSING | Only 1.json, 2.json present (CR-01). |

### Key Link Verification

| From | To | Via | Status | Details |
| ---- | -- | --- | ------ | ------- |
| CalculatorScreen Depot dropdown | onDepotProfileSelected | DropdownMenuItem onClick | ✓ WIRED | `CalculatorScreen.kt:271-273`. |
| onDepotProfileSelected | isRisikoLocked | profile.isLocked | ✓ WIRED | `CalculatorViewModel.kt:101`. |
| saveCurrentCalculation | repository.saveCalculation depotProfile | active profile id | ✓ WIRED | `CalculatorViewModel.kt:130` → repo `:29` → `toEntity` `:52`. |
| AppModule.provideAppDatabase | MIGRATION_2_3 | .addMigrations(...) | ✓ WIRED | `AppModule.kt:27`. |
| UserPreferencesManager.prefsFlow | DepotProfile.DEFAULT | missing key → SPEKULATIV | ✓ WIRED | `UserPreferencesManager.kt:36-37`. |
| DetailViewModel init | DepotProfile.fromId | entity.depotProfile → label | ✓ WIRED | `DetailViewModel.kt:99`. |
| DetailScreen Eingaben card | DetailUiState.depotProfileLabel | header Text | ✓ WIRED | `DetailScreen.kt:143`. |

### Data-Flow Trace (Level 4)

| Artifact | Data Variable | Source | Produces Real Data | Status |
| -------- | ------------- | ------ | ------------------ | ------ |
| CalculatorScreen Depot dropdown | uiState.depotProfile | DataStore via init restore / onDepotProfileSelected | Yes (DepotProfile enum, persisted id) | ✓ FLOWING |
| CalculatorScreen Depotrisiko | uiState.depotRisiko / isRisikoLocked | derived from profile.riskPercent / prefs.riskPercent | Yes | ✓ FLOWING |
| DetailScreen profile header | uiState.depotProfileLabel | `DepotProfile.fromId(entity.depotProfile).label` over real Room entity | Yes (real persisted column) | ✓ FLOWING |

No hollow/hardcoded data sinks found. Defaults (`DepotProfile.DEFAULT`, `"Freie Eingabe"`) are overwritten by real persisted data on init.

### Behavioral Spot-Checks

SKIPPED — Gradle/emulator cannot run in this environment (loopback connection unavailable). All runnable verification (unit tests, assembleDebug, app interaction) is routed to the Human Verification section.

### Probe Execution

N/A — this project uses no `scripts/*/tests/probe-*.sh` probes; the phase declares no probe-based verification. Plan verification commands are `./gradlew` invocations, which are covered under Human Verification.

### Requirements Coverage

| Requirement | Source Plan(s) | Description | Status | Evidence |
| ----------- | -------------- | ----------- | ------ | -------- |
| DEPOT-01 | 06-01, 06-03 | Dropdown "Depot" between Stop and Depotgröße | ✓ SATISFIED (render → human) | `CalculatorScreen.kt:244-278` |
| DEPOT-02 | 06-01, 06-03 | Preset sets + locks Depotrisiko (2,0/1,0/0,5) | ✓ SATISFIED (live recalc → human; WR-02 comma) | `onDepotProfileSelected`, `DepotProfile.kt:16-18` |
| DEPOT-03 | 06-01, 06-03 | Freie Eingabe → 0,0 + unlock | ✓ SATISFIED (unlock → human) | `onDepotProfileSelected`, test `:228-253` |
| DEPOT-04 | 06-02, 06-03 | Last profile remembered (DataStore) + lock/free restore | ✓ SATISFIED (restart → human; WR-01) | DataStore key + init restore + tests `:269-296` |
| DEPOT-05 | 06-02, 06-03, 06-04 | Profile saved per calc (Room v2→v3) + read-only detail | ⚠ PARTIAL (CR-01 3.json missing) | Save path + migration + detail header all present; 3.json not committed |

No orphaned requirements: all five DEPOT IDs in REQUIREMENTS.md (Phase 6) are claimed across the plans and accounted for above.

### Anti-Patterns Found

| File | Line | Pattern | Severity | Impact |
| ---- | ---- | ------- | -------- | ------ |
| AppDatabase.kt | 8-12 | version=3 + exportSchema=true with no committed 3.json | 🛑 Blocker (CR-01) | Potential launch crash for migrated users; no checked-in v3 identity baseline. Verify via clean build in Android Studio. |
| CalculatorViewModel.kt | 26, 50-54, 104 | `toPlainString()` yields decimal dot ("0.5") not German comma ("0,5") | ⚠ Warning (WR-02) | German-locale UI inconsistency in the locked/preset risk field; test `:224` locks in "0.5". |
| CalculatorViewModel.kt | 241-254 | persistPrefs writes `riskPercent = state.depotRisiko.parsed` for all profiles | ⚠ Warning (WR-01) | Selecting a preset (or switching back to Freie Eingabe) overwrites the stored custom risk to the preset/0.0, silently losing the user's last custom Freie-Eingabe value across relaunch. |
| DetailViewModel.kt | 136-149, 164-172 | inline position-size formula duplicated, diverges from CalculationStrategy | ⚠ Warning (WR-03) | Calculation logic forked across 3 sites; future drift risk. Pre-existing from Phase 5, not introduced by Phase 6 logic but in a phase-6-touched file. |
| CalculatorScreen.kt | 246-278 | plain DropdownMenu nested in ExposedDropdownMenuBox instead of ExposedDropdownMenu | ⚠ Warning (WR-04) | Menu may not inherit anchor width/positioning contract; component-contract correctness. |
| AppDatabase.kt | (test gap) | no MigrationTestHelper test for v2→v3 | ⚠ Warning (WR-05) | The phase's highest-risk change is untested at the SQL/identity-hash level; unit tests cannot catch CR-01. |

No debt markers (TBD/FIXME/XXX/TODO) found in the phase-modified source files. No `fallbackToDestructiveMigration` present (correct).

### Human Verification Required

See the `human_verification` frontmatter list above. Six items, harvested from the deferred `checkpoint:human-verify` gates in plans 06-03 (Task 4) and 06-04 (Task 4) plus the Gradle/emulator-only checks, covering: first-launch state + field order, preset select + lock + live recalc, Freie Eingabe unlock, relaunch restore (incl. WR-01 interaction), read-only detail header + NULL fallback + migrated DB, and the `testDebugUnitTest`/`assembleDebug` run that also regenerates `3.json` (CR-01).

### Gaps Summary

The phase is **code-complete and well-tested**: every artifact named in the four plans' `must_haves` exists on disk and is committed (the 06-03 SUMMARY reported a commit blocker, but git log confirms commits `ecb8ec7`, `713c181`, `67d7e94` landed — the blocker was resolved). All key links are wired and real data flows through them. Unit-test coverage matches the documented behaviors (first-launch default, preset select+lock+recalc, Freie Eingabe unlock, persist-on-select, locked-preset restore, Freie-Eingabe restore keeps stored risk, save-persists-id, detail label derivation incl. NULL→"Freie Eingabe" and no-reclassification-on-edit).

One **blocking gap** prevents a clean PASS on Success Criterion 5: `@Database(version = 3, exportSchema = true)` ships with **no committed `3.json`**. Room validates the runtime database against the exported schema's identity hash at open time; without a correct, committed v3 schema, an existing user whose DB migrates v2→v3 can hit `IllegalStateException` at launch. This is a missing build artifact (KSP regenerates it on a clean Android Studio build), not a code-logic error — but it must be regenerated, committed, and confirmed to match the post-migration column set before the phase ships. WR-05 (absence of a migration test) compounds this by leaving the highest-risk change unexercised.

Two functional warnings (WR-01 custom-risk clobbering on profile switch; WR-02 dot-vs-German-comma in the locked field) affect the quality of SC2–SC4 and should be confirmed/decided by the user during human verification, but do not by themselves block the goal.

Because Gradle and the emulator cannot run here, all five runtime/visual success criteria — and the migration's actual on-device behavior — are unverifiable statically and are routed to Android Studio confirmation. Status is therefore **human_needed**, with the CR-01 schema gap and WR-01/WR-02 explicitly flagged for the user's build-and-test pass.

---

_Verified: 2026-06-02_
_Verifier: Claude (gsd-verifier)_
