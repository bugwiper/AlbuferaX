---
status: partial
phase: 06-depot-risk-profiles
source: [06-VERIFICATION.md]
started: 2026-06-02T00:00:00Z
updated: 2026-06-02T00:00:00Z
---

## Current Test

[awaiting human testing in Android Studio — Gradle/emulator unavailable in the agent environment]

## Tests

### 1. First launch (clear app data / fresh install): open the calculator
expected: A "Depot" dropdown sits between Stop and Depotgröße showing "Spekulatives Depot (1,0 %)"; Depotrisiko reads 1 (1,0) and is greyed/disabled. Field order: Kurs → Stop → Depot → Depotgröße → Depotrisiko.
result: [pending]

### 2. Select "Konservatives Depot (2,0 %)" then "Hohes-Risiko-Depot (0,5 %)" with a valid Kurs > Stop
expected: Depotrisiko jumps to the preset value, stays greyed/locked, share count recalculates live for each selection. NOTE WR-02: locked field currently shows a decimal DOT ("0.5"/"2") not the German comma ("0,5") used elsewhere — confirm acceptability.
result: [pending]

### 3. Select "Freie Eingabe", then type a custom risk (e.g. 3)
expected: Depotrisiko becomes 0 (0,0) and the field is editable (not greyed); typing recalculates shares live.
result: [pending]

### 4. Select a preset, fully close the app (swipe from recents), reopen. Then switch to Freie Eingabe with risk 3, close and reopen.
expected: Last-selected profile pre-selected with correct locked/free state; a restored Freie Eingabe keeps its stored custom risk (3). NOTE WR-01: switching presets then back to Freie Eingabe within a session clobbers the stored custom risk to 0,0 in DataStore — confirm acceptability.
result: [pending]

### 5. Save a calculation under "Konservatives Depot (2,0 %)", open from history. Also open a pre-update (pre-migration) calculation if one exists.
expected: Detail Eingaben card shows the saved profile as a bold read-only header at the TOP (above "Eingaben"), no dropdown; pre-migration/NULL rows show "Freie Eingabe". Editing Depotrisiko in detail does NOT change the header label.
result: [pending]

### 6. Run `./gradlew testDebugUnitTest` and `./gradlew assembleDebug` in Android Studio
expected: All DepotProfileTest, CalculatorViewModel(Save)Test, DetailViewModelTest pass GREEN; assembleDebug succeeds and KSP regenerates `app/schemas/com.albuferax.data.local.db.AppDatabase/3.json`. CR-01 BLOCKER: commit the generated 3.json. Confirm its saved_calculations createSql ends with `..., \`priceTimestamp\` INTEGER, \`depotProfile\` TEXT)`.
result: testDebugUnitTest PASSED — 58/58 green (2026-06-02, after fixes 31ed859/e33161b/7ec55bf). assembleDebug + commit of 3.json (CR-01) still pending.

## Summary

total: 6
passed: 1
issues: 0
pending: 5
skipped: 0
blocked: 0

(Item 6 unit-test half PASSED — 58/58 green. Items 1–5 visual + assembleDebug/3.json still pending.)

## Gaps

- CR-01 (blocking): `app/schemas/.../3.json` not committed (version=3, exportSchema=true). Regenerate via clean AS build and commit.
- WR-01 (warning): preset switch clobbers stored custom Freie-Eingabe risk to 0,0 in DataStore.
- WR-02 (warning): locked preset risk renders with a dot ("0.5") not German comma ("0,5"); test `CalculatorViewModelTest.kt:224` locks in the dot.
- WR-05 (warning): no MigrationTestHelper test for v2→v3 (highest-risk change unexercised).
