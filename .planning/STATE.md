---
gsd_state_version: 1.0
milestone: v4
milestone_name: — Vereinfachung
status: executing
last_updated: "2026-06-03T07:11:21.230Z"
last_activity: 2026-06-03
progress:
  total_phases: 8
  completed_phases: 1
  total_plans: 2
  completed_plans: 2
  percent: 13
---

# STATE: AlbuferaX

**Last updated:** 2026-06-02
**Milestone:** v4 — Vereinfachung (Rückbau)

---

## Project Reference

**Core value:** Blitzschnelle Positionsgrößenberechnung auf dem Smartphone — schneller und bequemer als Excel, direkt beim Trading nutzbar.

**Current focus:** Phase 07 — feature-r-ckbau-ui-navigation

---

## Current Position

Phase: 8
Plan: Not started
Status: Executing Phase 07
Last activity: 2026-06-03 - Completed quick task 260603-e2v: Branding-Iteration finalisieren (assets/ gelöscht, Branding committed)

## Next Steps

Run `/gsd-plan-phase 7` to plan the first teardown phase (Feature-Rückbau: UI & Navigation).

## Performance Metrics

| Metric | Value |
|--------|-------|
| Phases planned (v4) | 2 |
| Phases complete (v4) | 0 / 2 |
| Requirements mapped (v4) | 10 / 10 |
| Plans complete (v4) | 0 / TBD |

## Deferred Items

Items acknowledged and deferred at v3 milestone close on 2026-06-02:

| Category | Item | Status |
|----------|------|--------|
| verification | Phase 05 (05-VERIFICATION.md) | gaps_found — carried over from shipped v2 milestone; out of v3 scope |
| hardening | WR-05 v2→v3 MigrationTestHelper test | not added (optional; androidTest, requires emulator) |

> Note: the WR-05 MigrationTestHelper hardening item becomes moot once Phase 8 removes Room entirely.

---

## Accumulated Context

### Key Decisions

| Decision | Rationale |
|----------|-----------|
| Android-only, Kotlin + Jetpack Compose | User has Android Studio, wants direct sideload testing |
| minSdk 31 (Android 12+) | Modern APIs, user has current device |
| v4 is a pure teardown (no new features) | Reduce the app to its fast core use-case: one-shot position-size calculation |
| Coarse granularity → 2 phases for v4 | Clean top-down seam: remove UI/feature consumers first (Phase 7), then the now-orphaned Room layer (Phase 8) — splitting avoids one giant teardown plan while staying within "few phases" |
| Remove UI consumers before deleting Room | After Phase 7 removes every caller of the persistence/share layer, the Room stack is dead code that Phase 8 can delete with a confirming build — lower risk of dangling references |
| Calculator + DataStore prefills stay | Calculator core, stock search, price status, depot dropdown and last-used Depotgröße/Risiko/Depot-Art prefills are explicitly preserved (KEEP-01..04) |
| Local-only persistence (DataStore only after v4) | Room removed entirely; DataStore remains for the 3 scalar prefill values |

### Critical Pitfalls to Remember

- **Teardown means observable absence** — verify the Speichern/Verlauf/Teilen/Kopieren buttons are GONE from the UI and that no `ACTION_SEND` intent or clipboard code remains, not just that they are hidden
- **Remove navigation routes too** — deleting History/Detail composables without cleaning the Navigation Compose graph leaves broken routes; the graph should know only the Calculator after Phase 7
- **DataStore must NOT be removed** — only Room goes; `UserPreferencesManager` (Depotgröße/Depotrisiko/Depot-Art prefills) stays fully functional (KEEP-04)
- **Room removal is total** — `SavedCalculationEntity`, `SavedCalculationDao`, `AppDatabase`, every `Migration`, `CalculationRepository`/`ICalculationRepository`, the DI wiring, the `app/schemas/` JSONs (1/2/3.json), and the Room + `room-compiler` (KSP) entries in `libs.versions.toml` + module `build.gradle`
- **KSP may still be needed for Hilt** — remove the Room-compiler KSP dependency, but do NOT remove the KSP plugin itself if Hilt still uses it; verify before deleting
- **DepotProfile enum stays** — it drives the live calculator dropdown (KEEP-03); only its per-calculation Room persistence is removed, not the enum or the dropdown
- **Build verification** — `assembleDebug` must compile cleanly with no Room dependency and no dangling references to removed symbols (SIMP-06)
- **Gradle sandbox** — Gradle cannot run in this environment; build verification happens via kotlinc + Android Studio on the user's machine (see MEMORY: gradle-sandbox-loopback)
- **Decimal locale** — keep using `text.replace(',', '.').toDoubleOrNull()` in the calculator after teardown
- **Network on main thread** — remaining quote API calls stay in `viewModelScope` with `Dispatchers.IO`

### Todos

None.

### Blockers

None.

### Quick Tasks Completed

| # | Description | Date | Commit | Directory |
|---|-------------|------|--------|-----------|
| 260603-e2v | Branding-Iteration finalisieren: assets/ löschen + Branding committen | 2026-06-03 | 67306b2 | [260603-e2v-branding-iteration-finalisieren-assets-l](./quick/260603-e2v-branding-iteration-finalisieren-assets-l/) |

---

## Session Continuity

Next action: `/gsd-plan-phase 7`

**Resume instructions:** v3 shipped 2026-06-02. v4 ("Vereinfachung / Rückbau") roadmap created as TWO phases. **Phase 7 — Feature-Rückbau (UI & Navigation):** remove the Speichern button + save logic (SIMP-01), the Verlauf button + History screen (`HistoryBottomSheet`/`HistoryViewModel`, SIMP-02), the entire Detail screen incl. inline edit + detail price refresh + delete (`DetailScreen`/`DetailViewModel`, SIMP-03), and the Share (`ACTION_SEND`) + clipboard functions (SIMP-04); collapse navigation to the Calculator only; keep the calculator core, stock search, price status, depot dropdown working (KEEP-01..03). **Phase 8 — Daten- & Room-Rückbau:** drop per-calculation persistence (symbol + depot profile, SIMP-05) and remove the entire Room stack — `SavedCalculationEntity`, `SavedCalculationDao`, `AppDatabase`, all migrations, `CalculationRepository`/`ICalculationRepository`, DI wiring, `app/schemas/*.json`, and the Room + room-compiler (KSP) Gradle deps (SIMP-06) — while DataStore prefills keep working (KEEP-04). Relevant existing files: `app/src/main/java/com/albuferax/ui/history/`, `ui/detail/`, `ui/calculator/`, `data/local/db/` (SavedCalculationDao, SavedCalculationEntity, AppDatabase), `data/repository/CalculationRepository`, `di/AppModule.kt`, `app/schemas/com.albuferax.data.local.db.AppDatabase/{1,2,3}.json`. DataStore (`UserPreferencesManager`) and `DepotProfile` enum stay.

## Milestone History

| Milestone | Status | Phases | Completed |
|-----------|--------|--------|-----------|
| v1 | Complete | 3 (Foundation, Calculator, Save+Share) | 2026-05-27 |
| v2 | Complete | 2 (Stock Search, History+Edit) | 2026-05-28 |
| v3 | Complete | 1 (Depot Risk Profiles) | 2026-06-02 |
| v4 | In Progress | 2 (Feature-Rückbau, Daten- & Room-Rückbau) | — |

## Operator Next Steps

- Plan the first teardown phase with `/gsd-plan-phase 7`
