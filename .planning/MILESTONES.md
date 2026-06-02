# Milestones

## v3 Depot-Risikoprofile (Shipped: 2026-06-02)

**Scope:** 1 phase (Phase 6: Depot Risk Profiles), 4 plans, 12 tasks.

**Delivered:** A "Depot" risk-profile dropdown in the calculator — presets auto-fill and lock the risk %, "Freie Eingabe" frees it — with the last-used profile remembered across launches and saved per calculation, shown read-only in the detail view.

**Key accomplishments:**

- `DepotProfile` domain enum as the single source of truth: stable id ↔ German label ↔ risk % (Konservativ 2,0 / Spekulativ 1,0 / Hohes-Risiko 0,5 / Freie Eingabe), `isLocked`, total `fromId` (NULL/legacy → Freie Eingabe), `DEFAULT = SPEKULATIV`.
- Persistence: Room v2→v3 migration adding a nullable `depotProfile TEXT` column (no destructive fallback), repository/entity threading, and a DataStore `DEPOT_PROFILE` key — all storing the stable id, never a label.
- Calculator wiring (DEPOT-01..04): Depot dropdown between Stop and Depotgröße; presets set + lock Depotrisiko with live recalc; Freie Eingabe unlocks at 0,0; last-used profile + lock/free state restored on launch; active profile persisted on save.
- Detail read-only profile header (DEPOT-05): save-time label at the top of the Eingaben card, NULL → "Freie Eingabe", no dropdown, no re-classification on edit.
- Verification: full unit suite green (58/58), `assembleDebug` clean, Room v3 schema (`3.json`) committed and verified against the migration, all 6 HUMAN-UAT scenarios PASS.

**Requirements:** DEPOT-01..05 — all Complete.

**Known deferred items at close:** 1 — Phase 05 `05-VERIFICATION.md [gaps_found]` carried over from the already-shipped v2 milestone (out of v3 scope; see STATE.md Deferred Items). Optional hardening: WR-05 (a `MigrationTestHelper` androidTest for v2→v3) not added.

---
