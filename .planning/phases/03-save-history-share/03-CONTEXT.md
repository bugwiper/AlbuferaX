# Phase 3: Save, History & Share - Context

**Gathered:** 2026-05-27
**Status:** Ready for planning

<domain>
## Phase Boundary

Users can save a named calculation, browse all saved calculations in a history bottom sheet, open any entry in a full detail screen, share via the Android Share sheet or clipboard, and delete entries — completing the "replace Excel + share with peers" promise. The calculator screen from Phase 2 remains the home screen; this phase adds Save and History UX on top of it.

</domain>

<decisions>
## Implementation Decisions

### Save trigger
- **D-01:** "Speichern" button added below the result card on the calculator screen. Only active/shown when the result is valid (`CalculationResult.Success`).
- **D-02:** Save flow is inline — tapping "Speichern" reveals an inline TextField directly below the button. User types the name and confirms via IME Done (no AlertDialog, no full-screen overlay).
- **D-03:** After confirming the save (IME Done / confirm action), the inline input disappears and a brief Snackbar confirms "Gespeichert". User stays on the calculator screen — no navigation change. Optimized for fast back-to-back saves while trading.

### History access
- **D-04:** History is a bottom sheet (ModalBottomSheet), not a separate screen. Opened via a text button below the result card (alongside "Speichern").
- **D-05:** Each row in the history list shows: **name** (bold, primary) + **date** on the right. No share count or input values in the row — compact and clean.
- **D-06:** Tapping a history row navigates to a full **detail screen** (new NavGraph destination). Back arrow returns to calculator.

### Detail screen
- **D-07:** Detail screen shows all inputs (Kurs, Stop, Depotgröße, Depotrisiko) and all derived results (Anzahl Anteile, Risikobetrag, Positionswert), plus the save name and date.
- **D-08:** Detail screen has "Teilen" (Share) and "Kopieren" (clipboard copy) actions. Delete is also accessible from the detail screen.

### the agent's Discretion
- Share text format: German labels, all inputs + results in a structured plain-text block. Agent decides exact wording, line structure, and whether to include a header/app name.
- Delete UX: agent decides whether delete is a button + confirmation dialog or swipe-to-delete on the history list. A confirmation prompt is required per success criteria (SC-5).
- Empty state for history: agent decides illustration vs text-only message.
- History row date format: agent decides (e.g. "27. Mai 26" vs "27.05.2026").
- Exact button layout below result card (side by side vs stacked).
- Keyboard type and max length for save name field.

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Phase requirements
- `.planning/REQUIREMENTS.md` §Persistence and §Share — PERSIST-01, PERSIST-02, SHARE-01, SHARE-02, SHARE-03: exact requirement wording
- `.planning/ROADMAP.md` §Phase 3 — 5 success criteria (named save, history list, Share sheet, clipboard copy, delete with confirmation)

### Architecture & stack
- `CLAUDE.md` §Technology Stack — Full stack versions; ModalBottomSheet, Navigation Compose type-safe routes, Compose coroutine patterns
- `CLAUDE.md` §Project — Constraints and non-negotiables

### Prior phase context
- `.planning/phases/02-core-calculator/02-CONTEXT.md` — UI patterns established in Phase 2 (German labels, Card style, flat layout)
- `.planning/phases/01-foundation-architecture/01-CONTEXT.md` — Package structure (feature-based), DI patterns

No external ADRs or design docs — requirements are fully captured above.

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `CalculatorScreen.kt` — existing Card with `secondaryContainer` colors and `ResultRow` composable; reusable in detail screen for displaying results
- `SavedCalculationDao.kt` — `getAll()`, `getById()`, `insert()`, `deleteById()` — all Phase 3 DB operations already stubbed
- `CalculationRepository.kt` — `getAllSaved()`, `saveCalculation()`, `deleteById()` — ready to inject into Phase 3 ViewModels
- `MainActivity.kt` — NavHost with placeholder comment `// Phase 3 will add: composable(Screen.HISTORY) { ... }` — wiring point for detail screen

### Established Patterns
- Single-Activity Compose Navigation: new screens added as `composable()` destinations in `MainActivity.kt`
- HiltViewModel + `StateFlow<UiState>` + `collectAsStateWithLifecycle()` pattern (established in Phase 2)
- German locale decimal parsing: `text.replace(',', '.').toDoubleOrNull()` — not needed for save name, but share text formatting must handle decimal display consistently
- Card style: `MaterialTheme.colorScheme.secondaryContainer` for result display

### Integration Points
- `CalculatorViewModel` needs a `saveCurrentCalculation(name: String)` function — injects `CalculationRepository` (not yet in CalculatorViewModel, needs to be added)
- History bottom sheet reads from `CalculationRepository.getAllSaved()` — new `HistoryViewModel` or handled inline
- Detail screen receives a `calculationId: Long` via Navigation Compose typed route — reads from `CalculationRepository`

</code_context>

<specifics>
## Specific Ideas

- The save flow must be non-intrusive — user should be able to save quickly mid-session without leaving the calculator view. The inline name input + stay-on-screen approach serves the core value: "blitzschnell, direkt beim Trading nutzbar."
- History as a bottom sheet keeps the calculator always one swipe away — appropriate for an active trading context where the user needs to get back to calculating fast.

</specifics>

<deferred>
## Deferred Ideas

None — discussion stayed within phase scope.

</deferred>

---

*Phase: 03-save-history-share*
*Context gathered: 2026-05-27*
