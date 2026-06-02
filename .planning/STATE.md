---
gsd_state_version: 1.0
milestone: v3
milestone_name: — Depot-Risikoprofile
status: Awaiting next milestone
last_updated: "2026-06-02T14:35:40.904Z"
last_activity: 2026-06-02 — Milestone v3 completed and archived
progress:
  total_phases: 6
  completed_phases: 6
  total_plans: 17
  completed_plans: 17
  percent: 100
---

# STATE: AlbuferaX

**Last updated:** 2026-06-02
**Milestone:** v3 — Depot-Risikoprofile

---

## Project Reference

**Core value:** Blitzschnelle Positionsgrößenberechnung auf dem Smartphone — schneller und bequemer als Excel, direkt beim Trading nutzbar.

**Current focus:** Planning next milestone (v3 Depot-Risikoprofile shipped 2026-06-02)

---

## Current Position

Phase: Milestone v3 complete
Plan: —
Status: Awaiting next milestone
Last activity: 2026-06-02 — Milestone v3 completed and archived

## Next Steps

Run `/gsd-new-milestone` to start the next milestone (questioning → research → requirements → roadmap).

## Performance Metrics

| Metric | Value |
|--------|-------|
| Phases complete (v3) | 1 / 1 |
| Requirements mapped (v3) | 5 / 5 |
| Plans complete (v3) | 4 / 4 |

## Deferred Items

Items acknowledged and deferred at milestone close on 2026-06-02:

| Category | Item | Status |
|----------|------|--------|
| verification | Phase 05 (05-VERIFICATION.md) | gaps_found — carried over from shipped v2 milestone; out of v3 scope |
| hardening | WR-05 v2→v3 MigrationTestHelper test | not added (optional; androidTest, requires emulator) |

---

## Accumulated Context

### Key Decisions

| Decision | Rationale |
|----------|-----------|
| Android-only, Kotlin + Jetpack Compose | User has Android Studio, wants direct sideload testing |
| minSdk 31 (Android 12+) | Modern APIs, user has current device |
| Local-only persistence (Room + DataStore) | No sync needed; avoids all backend complexity |
| Coarse granularity → 1 phase (v3) | Single cohesive UI/state feature: one DataStore key + one Room migration, no clean seam to split |
| Depot profiles as fixed presets (2,0 / 1,0 / 0,5 %) + "Freie Eingabe" | Faster, error-free risk entry; presets lock the field, Freie Eingabe frees it |
| Depot dropdown only in Calculator; Detail shows it read-only | Dropdown is an input aid for new calculations; saved calculations display the depot profile for information only |
| Depot-Art persisted (DataStore "last used" + Room column per calculation) | Consistent with existing persistence of Depotgröße/Depotrisiko; requires migration v2→v3 |
| Yahoo Finance unofficial API (no key) | leeway.tech requires paid subscription; Yahoo covers search + quotes globally with no registration |
| Stale threshold: 15 minutes | Standard for intraday trading; balances freshness vs. API call frequency |

### Critical Pitfalls to Remember

- **KSP version must match Kotlin version exactly** (`2.3.21-1.0.31` ↔ `2.3.21`)
- **Room always on background thread** — use `suspend` DAOs or `Flow<List<>>`, never `runBlocking`
- **Decimal locale** — replace `text.toDouble()` with `text.replace(',', '.').toDoubleOrNull()` everywhere
- **Division-by-zero** — `price > stop` must be validated; model result as `sealed class CalculationResult`
- **Room migration v2→v3** — adding the depot-profile column requires a real `Migration(2, 3)` (follow the existing `MIGRATION_1_2` pattern in `AppDatabase`); never rely on `fallbackToDestructiveMigration()` for shipped data
- **DataStore key for depot profile** — add a new key to `UserPreferencesManager`; persist a stable enum/string identifier, not a localized label, so it survives translation changes
- **Lock/free logic on restore** — when the last-used profile is restored from DataStore, the Depotrisiko field's locked/free state and value must be reconstructed (DEPOT-04), not just the dropdown selection
- **Detail screen stays read-only** — no dropdown in Detail; render the saved depot profile as an informational label only (DEPOT-05)
- **Share intent crash** — always wrap in `Intent.createChooser()` + catch `ActivityNotFoundException`
- **Network on main thread** — all API calls must be in `viewModelScope` with `Dispatchers.IO`

### Todos

None.

### Blockers

None.

---

## Session Continuity

Next action: `/gsd-plan-phase 6`

**Resume instructions:** v2 complete and shipped. v3 roadmap created as a single phase (Phase 6: Depot Risk Profiles). The phase covers the "Depot" dropdown in the calculator (between Stop and Depotgröße), preset profiles that set + lock the Depotrisiko field, "Freie Eingabe" that frees it, DataStore persistence of the last-used profile, and per-calculation persistence via Room migration v2→v3 plus a read-only label in the Detail screen. Existing base: `CalculatorViewModel` / `CalculatorScreen` with live recalc and DataStore-backed Depotgröße/Depotrisiko (`UserPreferencesManager`); Room DB at version 2 (`SavedCalculationEntity` has `symbol` + `priceTimestamp`); `DetailScreen` / `DetailViewModel` support inline editing; decimal-comma parsing solved project-wide.

## Milestone History

| Milestone | Status | Phases | Completed |
|-----------|--------|--------|-----------|
| v1 | Complete | 3 (Foundation, Calculator, Save+Share) | 2026-05-27 |
| v2 | Complete | 2 (Stock Search, History+Edit) | 2026-05-28 |
| v3 | In Progress | 1 (Depot Risk Profiles) | — |

## Operator Next Steps

- Start the next milestone with /gsd-new-milestone
