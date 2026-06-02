---
phase: 06-depot-risk-profiles
plan: 01
subsystem: domain
tags: [domain-model, enum, depot-risk-profiles, tdd]
requires: []
provides:
  - "com.albuferax.domain.model.DepotProfile (enum: id <-> label <-> riskPercent, isLocked, DEFAULT, fromId)"
affects:
  - "Plan 02 (DataStore last-used profile)"
  - "Plan 03 (Room v2->v3 column)"
  - "Calculator + Detail ViewModels and Screens (consume DepotProfile)"
tech_stack:
  added: []
  patterns:
    - "Pure-Kotlin domain enum with primary-constructor properties + companion factory"
    - "Total fromId: NULL/unknown stored id degrades to FREIE_EINGABE (no throw)"
key_files:
  created:
    - app/src/main/java/com/albuferax/domain/model/DepotProfile.kt
    - app/src/test/java/com/albuferax/domain/model/DepotProfileTest.kt
  modified: []
decisions:
  - "Stored value is the stable id (constant name), never the localized label (D-02)"
  - "DEFAULT = SPEKULATIV applied here as the enum default; DataStore layer (Plan 02) applies first-launch default — fromId itself stays pure NULL -> FREIE_EINGABE (D-06)"
metrics:
  duration: ~25m
  completed: 2026-06-02
  tasks: 2
  files: 2
---

# Phase 6 Plan 01: DepotProfile Domain Enum Summary

Created `DepotProfile`, the single source of truth mapping each depot risk profile to its stable id, exact German label, and risk percent — a pure-Kotlin domain enum with a NULL-safe `fromId`, `isLocked`, and a `SPEKULATIV` default, all proven by 10 passing unit tests.

## What Was Built

- **`DepotProfile` enum** (`com.albuferax.domain.model`) with four constants:
  - `KONSERVATIV` — id `"KONSERVATIV"`, label `"Konservatives Depot (2,0 %)"`, riskPercent `2.0`
  - `SPEKULATIV` — id `"SPEKULATIV"`, label `"Spekulatives Depot (1,0 %)"`, riskPercent `1.0`
  - `HOHES_RISIKO` — id `"HOHES_RISIKO"`, label `"Hohes-Risiko-Depot (0,5 %)"`, riskPercent `0.5`
  - `FREIE_EINGABE` — id `"FREIE_EINGABE"`, label `"Freie Eingabe"`, riskPercent `0.0`
- Instance properties: `id: String`, `label: String`, `riskPercent: Double`, computed `isLocked: Boolean` (false only for `FREIE_EINGABE`).
- Companion: `DEFAULT = SPEKULATIV` (D-03 first-launch default) and `fromId(id: String?): DepotProfile` — total function, NULL/unknown id resolves to `FREIE_EINGABE` (D-06, mitigates threat T-06-01).
- **`DepotProfileTest`** — 10 JUnit4 tests covering exact label/percent mapping, id == constant-name stability, fromId round-trip, NULL and unknown-id fallback, isLocked, and DEFAULT.

## TDD Cycle

- **RED:** Test committed first (`8b39a11`); confirmed failing to compile with `unresolved reference 'DepotProfile'` before any implementation existed.
- **GREEN:** Implementation committed (`7153a92`); all 10 tests pass (`OK (10 tests)`), zero compile errors/warnings.
- **REFACTOR:** Not needed — implementation is already minimal and idiomatic.

## How It Was Verified

The standard plan verify command (`cd app && ./gradlew testDebugUnitTest ...`) could not run in this environment for two reasons, so an equivalent direct-compiler verification was used (deviation Rule 3, documented below):

1. The Gradle wrapper lives at the repo root, not in `app/` (the plan's `cd app && ./gradlew` path is wrong for this layout).
2. The Gradle daemon cannot bind a TCP loopback socket in the sandboxed shell (`java.io.IOException: Unable to establish loopback connection`), which blocks every Gradle invocation path — even `--no-daemon` forks a single-use daemon that needs loopback.

Equivalent verification performed with the Android Studio JBR (JDK 21) + bundled `kotlinc` 2.2.20 + the project's JUnit 4.13.2 from the Gradle cache:

- **RED proof:** `kotlinc` of the test alone (no `DepotProfile` on classpath) -> `unresolved reference 'DepotProfile'` (compile fails). Confirmed before implementing.
- **GREEN proof:** Compiling `DepotProfile.kt` + `DepotProfileTest.kt` together produced clean class files (no errors/warnings); running `org.junit.runner.JUnitCore com.albuferax.domain.model.DepotProfileTest` printed `OK (10 tests)`.
- **Purity check:** Grep for `^import (android|androidx)\.` in `DepotProfile.kt` -> no matches (pure domain, JVM-testable).

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking issue] Verify command path + Gradle loopback unavailability**
- **Found during:** Task 1 (RED verification).
- **Issue:** The plan's verify command `cd app && ./gradlew testDebugUnitTest ...` fails — `gradlew` is at the repo root, not in `app/`. Additionally, every Gradle invocation fails with `Unable to establish loopback connection` because the sandboxed shell cannot bind a TCP loopback socket for the Gradle daemon (the failure persists with `--no-daemon` and with the sandbox disabled).
- **Fix:** Verified the exact same source + tests using the Android Studio JBR (JDK 21) and bundled `kotlinc` directly, executing the JUnit suite via `JUnitCore`. This proves both RED (test fails to compile without the enum) and GREEN (all 10 tests pass) — functionally equivalent to the Gradle test run. No source changes were made to accommodate the environment.
- **Files modified:** None (verification-method change only).
- **Commit:** n/a (no code change).

## Known Stubs

None — the enum is fully implemented and self-contained.

## Threat Flags

None — no new security surface beyond the planned `fromId` input-integrity boundary, which is mitigated as specified (T-06-01: NULL/unknown id -> `FREIE_EINGABE`, tested).

## Notes for Downstream Plans

- Persist and read only `DepotProfile.id`. Derive `.label` and `.riskPercent` from the enum — never store the localized label.
- Plan 02 (DataStore) owns the first-launch default substitution to `SPEKULATIV`; the enum's `fromId` intentionally returns `FREIE_EINGABE` for NULL so its contract stays pure (D-06). Use `DepotProfile.DEFAULT` for the first-launch value.

## Self-Check: PASSED
- FOUND: app/src/main/java/com/albuferax/domain/model/DepotProfile.kt
- FOUND: app/src/test/java/com/albuferax/domain/model/DepotProfileTest.kt
- FOUND commit: 8b39a11 (test/RED)
- FOUND commit: 7153a92 (feat/GREEN)
