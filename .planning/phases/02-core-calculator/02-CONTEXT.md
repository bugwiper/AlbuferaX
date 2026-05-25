# Phase 2: Core Calculator - Context

**Gathered:** 2026-05-25
**Status:** Ready for planning

<domain>
## Phase Boundary

Users can perform the full position-sizing calculation on their phone with live feedback, input validation, and pre-filled last-used settings — fully replacing the Excel workflow. Saving calculations, history, and sharing are Phase 3.

</domain>

<decisions>
## Implementation Decisions

### Results layout
- **D-01:** Result card is always visible on the same screen, positioned below the input fields. Updates live with every keystroke — no submit button.
- **D-02:** All 3 result values shown equally in the card: Anzahl Anteile, Risikobetrag (€), Positionswert (€). No hierarchy between them.
- **D-03:** When inputs are incomplete or a validation error exists, the result card is greyed out / empty (not hidden, not dashes). Once all inputs are valid, results appear normally.

### Input field design
- **D-04:** Field order: Kurs → Stop → Depotgröße → Depotrisiko. Trade-specific inputs first (change per trade), portfolio settings last (pre-filled, rarely change).
- **D-05:** All labels and placeholder text in German: "Kurs", "Stop", "Depotgröße", "Depotrisiko".
- **D-06:** Unit suffixes shown inside/next to each field: € for Kurs, Stop, Depotgröße; % for Depotrisiko.
- **D-07:** All 4 fields in a single flat list — no visual grouping or section cards.

### Locale & validation (locked from project-level decisions)
- **D-08:** German locale decimal handling: replace `,` with `.` before parsing everywhere (`text.replace(',', '.').toDoubleOrNull()`).
- **D-09:** Stop ≥ Kurs is blocked with a clear error. Calculation result modeled as `sealed class CalculationResult` (from STACK.md / STATE.md critical pitfalls).
- **D-10:** Depotgröße and Depotrisiko are persisted via DataStore and pre-filled automatically on next app start (SET-01).

### the agent's Discretion
- Exact error message wording for stop ≥ price validation
- Whether validation triggers on every keystroke or on focus-loss (both valid; inline live is preferred for a calculator feel but agent can decide)
- Keyboard auto-advance behavior between fields (IME action = Next, last field = Done)
- Loading/empty state animation style for the result card
- Typography scale and spacing within the result card
- Color of the greyed-out result card state

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Project requirements
- `.planning/REQUIREMENTS.md` — CALC-01 through CALC-04, SET-01: exact requirement wording and acceptance criteria
- `.planning/ROADMAP.md` §Phase 2 — Success criteria (5 items) including German-locale device requirement

### Architecture & stack
- `CLAUDE.md` §Technology Stack — Full stack versions (Compose BOM, Lifecycle, DataStore, KSP); version compatibility matrix; patterns for DataStore preferences and CalculationStrategy
- `CLAUDE.md` §Project — Constraints and non-negotiables

No external ADRs or design docs — all requirements are captured above.

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- Phase 1 will deliver: `CalculationStrategy` interface + `PositionSizingStrategy` implementation, `AppDatabase`, `CalculationRepository`, `UserPreferencesManager` (DataStore), Hilt wiring — Phase 2 builds directly on top of these.
- Phase 1 will deliver a ViewModel scaffold — Phase 2's `CalculatorViewModel` extends the pattern established there.

### Established Patterns
- Strategy pattern: `CalculationStrategy` interface injected into ViewModel — Phase 2 uses `PositionSizingStrategy` without modifying the interface.
- DataStore via `UserPreferencesManager`: read/write `Flow<UserPreferences>` for account size + risk %. Phase 2 reads on init (pre-fill) and writes on each change (persist).
- Single-Activity + Compose Navigation from Phase 1 — Phase 2 adds the Calculator composable as a destination.

### Integration Points
- ViewModel receives `CalculationStrategy` via Hilt injection.
- `UserPreferencesManager` injected into ViewModel for reading/writing Depotgröße + Depotrisiko.
- Calculator screen is a Compose destination in the NavGraph set up in Phase 1.

</code_context>

<specifics>
## Specific Ideas

- The calculator should feel instantly responsive — live calculation on every keystroke, no "Calculate" button. This is the core UX differentiator vs Excel.
- German-locale device support is explicitly a success criterion (ROADMAP.md Phase 2, criterion 5).

</specifics>

<deferred>
## Deferred Ideas

None — discussion stayed within phase scope.

</deferred>

---

*Phase: 02-core-calculator*
*Context gathered: 2026-05-25*
