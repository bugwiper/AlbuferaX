# Phase 5: Quote in History & Inline Edit - Context

**Gathered:** 2026-05-28
**Status:** Ready for planning

<domain>
## Phase Boundary

The detail view becomes a live editing surface. A saved calculation with a linked symbol shows the symbol and price status badge; the user can tap "Kurs aktualisieren" to re-fetch the current price and recalculate. All input fields (Name, Kurs, Stop, Depotgröße, Depotrisiko) are editable inline with live recalculation; an explicit "Speichern" button persists changes to Room. Calculations without a linked symbol work exactly as before — no symbol row shown.

Symbol persistence in `SavedCalculationEntity` (columns `symbol` and `priceTimestamp`) was already added in Phase 4 — this phase builds the UI and ViewModel logic on top of it.

</domain>

<decisions>
## Implementation Decisions

### Inline Edit Mode
- **D-01:** All input fields in the detail view are **always editable** as `OutlinedTextField` — no read-only state, no edit-mode toggle. User taps directly into any field. Maximizes speed in a trading context.
- **D-02:** Fields that are editable: **Name**, **Kurs**, **Stop**, **Depotgröße**, **Depotrisiko**. This is all five — Kurs is manually editable too (not locked to API-only).
- **D-03:** If the user manually edits the Kurs field, the price status switches to **Manuell** and `linkedSymbol` is cleared — consistent with Phase 4 behavior in the calculator screen.

### Save & Confirm Flow
- **D-04:** An explicit **"Speichern"** button persists edits to Room DB. No auto-save on keystroke, no save-on-back-navigate. Consistent with the named-save approach from Phase 3.
- **D-05:** Result values (Anzahl Anteile, Risikobetrag, Positionswert) **recalculate live** in the UI while the user is typing — same live-feedback behavior as the calculator screen. The recalculated values are then saved when "Speichern" is tapped.

### Price Refresh UX
- **D-06:** "Kurs aktualisieren" button appears **inside the Eingaben card**, visible only when a symbol is linked (`entity.symbol != null`). Placement mirrors the refresh button pattern from the calculator screen (Phase 4).
- **D-07 (agent discretion):** Loading feedback during price fetch (e.g. spinner on button, disabled state) and exact button style (text vs icon+text) are left to agent discretion.

### Symbol & Price Status Display
- **D-08:** The price status badge (Manuell / Synchronisiert / Veraltet) uses the **same component and color coding** built for the calculator screen in Phase 4 — reused directly for consistency.
- **D-09:** The symbol row and price status badge are **only shown when a symbol is linked** (`entity.symbol != null`). Old calculations without a symbol show no symbol-related UI — no placeholder, no empty row.

### Agent's Discretion
- Loading/disabled state for "Kurs aktualisieren" during fetch
- Exact button widget type for the refresh button (text button vs icon+text)
- Whether "Speichern" is a bottom full-width button or a floating action button
- Keyboard type for each field (numeric with decimal for price/stop/depot/risk; text for name)
- Error feedback if price refresh fails (Snackbar vs inline error text)
- Room update strategy: `update()` call on existing entity vs insert-replace

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Phase requirements
- `.planning/REQUIREMENTS.md` — QUOTE-05, QUOTE-06, EDIT-01: exact requirement wording and acceptance criteria
- `.planning/ROADMAP.md` — Phase 5 success criteria (5 items: symbol+timestamp in detail, Kurs aktualisieren, name edit, stop/depot/risk edit with live recalc, price status badge in detail)

### Architecture & stack
- `CLAUDE.md` — Technology Stack: full versions (Kotlin 2.3.21, Compose BOM 2026.05.01, Hilt 2.55, Room 2.8.4, KSP 2.3.21-1.0.31); StrictMode constraints; Room migration rules
- `CLAUDE.md` — Project constraints: Android 12+, local-only

### Prior phase context
- `.planning/phases/04-stock-search-live-price/04-CONTEXT.md` — Price status badge design (D-06), Yahoo Finance API endpoints (D-08/D-10), PriceStatus sealed class, CalculatorUiState extensions
- `.planning/phases/03-save-history-share/03-CONTEXT.md` — DetailScreen layout patterns, Card with secondaryContainer, German labels
- `.planning/phases/02-core-calculator/02-CONTEXT.md` — Live recalculation pattern, locale decimal parsing, field order

### No external ADRs — all requirements captured above.

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `DetailScreen.kt` — existing two-card layout (Eingaben + Ergebnis), `DetailRow` composable, TopAppBar with Teilen/Kopieren actions, verticalScroll column. Phase 5 replaces static `DetailRow` text with `OutlinedTextField` for editable fields and adds symbol row + refresh button to Eingaben card.
- `DetailViewModel.kt` — `StateFlow<SavedCalculationEntity?>`, `deleteEntry()`, `buildShareText()`. Needs extension: edit state fields, `updateField()` functions, `saveEdits()`, `refreshPrice()`.
- `SavedCalculationEntity.kt` — already has `symbol: String?` and `priceTimestamp: Long?` (added in Phase 4). No DB migration needed for Phase 5 data model changes.
- `PriceStatus.kt` (domain model) — sealed class Manuell / Synchronisiert(timestamp) / Veraltet(timestamp) — reuse directly for price status logic in detail view.
- `QuoteRepository` / `IQuoteRepository` — HTTP client for Yahoo Finance price fetch already built in Phase 4. Inject into `DetailViewModel` for `refreshPrice()`.
- `CalculatorViewModel.kt` — live recalculation pattern: `viewModelScope` + `Dispatchers.IO` for async DB/API calls; derive results from input fields. Same pattern applies in `DetailViewModel`.

### Established Patterns
- `HiltViewModel + StateFlow<UiState> + collectAsStateWithLifecycle()` — Phase 5 extends `DetailViewModel` with edit state following this pattern
- German locale decimal parsing: `text.replace(',', '.').toDoubleOrNull()` — required for all numeric `OutlinedTextField` inputs
- `AnimatedVisibility` — used for conditional sections; reuse for symbol row / refresh button visibility
- `OutlinedTextField` with suffix slots — established style from Phase 2 and extended in Phase 4

### Integration Points
- `DetailViewModel.kt`: extend with mutable edit state (name, kurs, stop, depot, risk), live recalculation derived values, `saveEdits()` calling `repository.update()`, `refreshPrice()` calling `QuoteRepository`
- `DetailScreen.kt`: replace static `DetailRow` items with `OutlinedTextField`, add symbol row + badge + refresh button to Eingaben card, add "Speichern" button
- `AppModule.kt` / `NetworkModule.kt`: `QuoteRepository` already bound (Phase 4) — inject into `DetailViewModel` via Hilt constructor injection
- `CalculationRepository` / `SavedCalculationDao`: needs `update(entity: SavedCalculationEntity)` DAO method if not already present

</code_context>

<specifics>
## Specific Ideas

- All five fields editable always — no extra tap required. The user is a trader who wants to tweak a saved setup quickly; making them hit "Bearbeiten" first adds friction without benefit.
- Kurs manually editable in detail: consistent with the principle that manual price input is always allowed (Manuell status exists for exactly this case). The API refresh path is additive, not a replacement.
- Live recalculation in detail matches calculator screen behavior exactly — creates muscle memory: "editing numbers always shows live results."

</specifics>

<deferred>
## Deferred Ideas

None — discussion stayed within phase scope.

</deferred>

---

*Phase: 05-quote-history-edit*
*Context gathered: 2026-05-28*
