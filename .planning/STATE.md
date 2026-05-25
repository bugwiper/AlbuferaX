# STATE: AlbuferaX

**Last updated:** 2026-05-25
**Milestone:** v1

---

## Project Reference

**Core value:** Blitzschnelle Positionsgrößenberechnung auf dem Smartphone — schneller und bequemer als Excel, direkt beim Trading nutzbar.

**Current focus:** Phase 1 — Foundation & Architecture

---

## Current Position

| Field | Value |
|-------|-------|
| Phase | 1 |
| Plan | None started |
| Status | Not started |
| Progress | ░░░░░░░░░░ 0% |

**Phase goal:** The app compiles and runs with all architectural layers in place — domain models, Strategy pattern, DI wiring, and data layer stubs.

---

## Performance Metrics

| Metric | Value |
|--------|-------|
| Phases complete | 0 / 3 |
| Requirements mapped | 11 / 11 |
| Plans complete | 0 / ? |

---

## Accumulated Context

### Key Decisions

| Decision | Rationale |
|----------|-----------|
| Android-only, Kotlin + Jetpack Compose | User has Android Studio, wants direct sideload testing |
| minSdk 31 (Android 12+) | Modern APIs, user has current device |
| Local-only persistence (Room + DataStore) | No sync needed; avoids all backend complexity |
| Coarse granularity → 3 phases | Small, focused app; phases map to natural delivery boundaries |
| Merge Save+Share into single Phase 3 | Both depend on persistence; Share is low-complexity addition |

### Critical Pitfalls to Remember

- **KSP version must match Kotlin version exactly** (`2.3.21-1.0.31` ↔ `2.3.21`)
- **Room always on background thread** — use `suspend` DAOs or `Flow<List<>>`, never `runBlocking`
- **Decimal locale** — replace `text.toDouble()` with `text.replace(',', '.').toDoubleOrNull()` everywhere
- **Division-by-zero** — `price > stop` must be validated; model result as `sealed class CalculationResult`
- **Share intent crash** — always wrap in `Intent.createChooser()` + catch `ActivityNotFoundException`
- **`fallbackToDestructiveMigration()` dev-only** — replace with explicit `Migration` before first real device install (end Phase 3)

### Todos

- [ ] Create Android project in AlbuferaX folder via Android Studio (minSdk 31, Kotlin DSL, Compose)
- [ ] Verify library versions in `libs.versions.toml` against Google Maven at project creation time

### Blockers

None.

---

## Session Continuity

Next action: `/gsd-plan-phase 1`

**Resume instructions:** Roadmap created, no phases planned yet. Start with Phase 1 to scaffold the project and establish architecture before any feature work.
