# Phase 4: Stock Search & Live Price - Context

**Gathered:** 2026-05-28
**Status:** Ready for planning

<domain>
## Phase Boundary

Users can search for any security by name or ticker from the calculator screen, select a result to auto-fill the current price, and see a freshness status badge on the price field (Manuell / Synchronisiert / Veraltet) with a refresh button when a symbol is linked. This fully replaces manual price lookup. Saving or displaying symbol data in history/detail is Phase 5 scope.

</domain>

<decisions>
## Implementation Decisions

### Search entry point
- **D-01:** A dedicated search field ("Wertpapier suchen") is added **above** the Kurs field on the calculator screen — always visible, not hidden behind an icon.
- **D-02:** Once a symbol is selected, the search field switches to a persistent read-only display showing the selected symbol/name (not cleared). This is the only UI hint a symbol is linked.
- **D-03:** A clear/X action is available in the search field when a symbol is linked. Tapping it clears the symbol, reverts price status to Manuell, and puts the search field back into search mode.

### Search results UI
- **D-04:** Search results appear as a **dropdown directly below the search field** — no screen transition, no bottom sheet. Appears while typing, dismissed on selection or tap-outside.
- **D-05:** Each result row shows: **Symbol** (bold) + **Name** + **Exchange** + **Asset type** (Aktie / ETF / Index / etc.) — four fields per row, matching Yahoo Finance search response fields.

### Price status badge
- **D-06 (agent discretion):** The status badge (Manuell / Synchronisiert / Veraltet) is displayed as a small chip/label below the Kurs OutlinedTextField. The agent decides exact color coding (e.g., neutral / green / amber) and timestamp formatting (time-only for same-day, date+time otherwise).

### Refresh button
- **D-07 (agent discretion):** Refresh button appears below the Kurs field (alongside or near the status badge) when a symbol is linked. The agent decides whether it is a text button ("Aktualisieren") or an icon button.

### API & networking
- **D-08 (locked from STATE.md):** Yahoo Finance, no API key. Search: `https://query1.finance.yahoo.com/v1/finance/search?q={q}`. Quote: `https://query1.finance.yahoo.com/v8/finance/chart/{symbol}?interval=1d&range=1d`. Must send `User-Agent: Mozilla/5.0`.
- **D-09 (locked from STATE.md):** Stale threshold: 15 minutes.
- **D-10 (locked from STATE.md):** Stooq CSV (`https://stooq.com/q/l/?s={symbol}&f=sd2t2ohlcv&h&e=csv`) as fallback if Yahoo /v8/chart returns non-2xx.
- **D-11:** All network calls in `viewModelScope` + `Dispatchers.IO`. No background service, no auto-refresh — user triggers refresh manually.

### State model
- **D-12:** `CalculatorUiState` needs new fields: `linkedSymbol: String?`, `priceStatus: PriceStatus` (sealed class: Manuell / Synchronisiert(timestamp) / Veraltet(timestamp)), `searchQuery: String`, `searchResults: List<SearchResult>`, `isSearching: Boolean`.
- **D-13:** Manually editing the Kurs field after a sync immediately switches `priceStatus` to `Manuell` and clears `linkedSymbol`.

### the agent's Discretion
- Exact color coding for the three status states
- Timestamp formatting (time-only vs date+time)
- Refresh button widget type (text vs icon)
- Debounce delay for search-as-you-type (typically 300–500 ms)
- Minimum query length before triggering search (e.g., 2 characters)
- Empty-state and error-state handling for the search dropdown (no results found, network error)
- Whether to use Retrofit+OkHttp or Ktor for the HTTP client (agent picks based on existing stack patterns)
- Room migration strategy for adding `symbol` and `priceTimestamp` columns (required per STATE.md pitfalls — `fallbackToDestructiveMigration` dev-only; proper migration for release build)

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Phase requirements
- `.planning/REQUIREMENTS.md` — QUOTE-01 through QUOTE-04: exact requirement wording and acceptance criteria
- `.planning/ROADMAP.md` — Phase 4 success criteria (5 items incl. three-state badge, refresh button, manual-edit revert)

### Architecture & stack
- `CLAUDE.md` — Technology Stack: full versions (Kotlin 2.3.21, Compose BOM 2026.05.01, Hilt 2.55, Room 2.8.4, KSP 2.3.21-1.0.31); KSP-Kotlin version lock; StrictMode for network enforcement; `fallbackToDestructiveMigration` warning
- `CLAUDE.md` — Project: constraints, Android 12+ (minSdk 31), local-only

### Prior phase context
- `.planning/phases/03-save-history-share/03-CONTEXT.md` — UI patterns: OutlinedTextField style, Card with secondaryContainer, German labels, flat layout
- `.planning/phases/02-core-calculator/02-CONTEXT.md` — CalculatorUiState shape, field order (Kurs → Stop → Depotgröße → Depotrisiko), locale parsing pattern

### No external ADRs — all requirements captured above.

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `CalculatorScreen.kt` — existing `OutlinedTextField` pattern with suffix slots; new search field follows same style
- `CalculatorUiState.kt` — needs extension: add `linkedSymbol`, `priceStatus`, `searchQuery`, `searchResults`, `isSearching`
- `SavedCalculationEntity.kt` — needs Room migration to add `symbol: String?` and `priceTimestamp: Long?` columns (Phase 5 uses these; Phase 4 may already add them for consistency)
- `CalculatorViewModel.kt` — `viewModelScope` + `Dispatchers.IO` pattern for DB ops; same pattern for API calls
- `AppModule.kt` (Hilt) — integration point for new HTTP client / repository bindings

### Established Patterns
- `HiltViewModel + StateFlow<UiState> + collectAsStateWithLifecycle()` — Phase 4 QuoteViewModel follows this
- German locale decimal parsing (`replace(',', '.')`) — price returned from Yahoo is already a Double; display formatting must still use locale-aware formatting
- `AnimatedVisibility` for conditional UI sections (used for action buttons in Phase 3) — reusable for refresh button / status badge

### Integration Points
- `CalculatorScreen.kt`: new search field added above Kurs; status badge + refresh button added below Kurs field
- `CalculatorViewModel.kt` or new `QuoteViewModel`: handles search query, API calls, priceStatus transitions
- `AppModule.kt`: new Hilt bindings for HTTP client and `QuoteRepository`
- `SavedCalculationEntity.kt`: Room schema migration (symbol + timestamp columns)

</code_context>

<specifics>
## Specific Ideas

- The search field is always visible — not hidden behind an icon — because the user identified "entering price quickly" as the core workflow. Having the search entry always reachable reduces friction.
- Symbol + Name + Exchange + Type in result rows: prevents confusion between a stock and ETFs/indices with the same symbol prefix on different exchanges. The extra "Type" column is worth the row height for a trading app where selecting the wrong instrument has real consequences.
- Dropdown (not bottom sheet or overlay) for results: keeps the user on the calculator screen, consistent with the "stay in context" philosophy established in Phase 3 (inline save, bottom sheet history).

</specifics>

<deferred>
## Deferred Ideas

- Price status badge and refresh button placement were left to agent discretion — if a future review session wants to lock these down, they can be revisited before planning.
- Symbol persistence in `SavedCalculationEntity` + price refresh from detail view → Phase 5 scope (QUOTE-05, QUOTE-06).
- Inline editing of saved calculation fields → Phase 5 scope (EDIT-01).

</deferred>

---

*Phase: 04-stock-search-live-price*
*Context gathered: 2026-05-28*
