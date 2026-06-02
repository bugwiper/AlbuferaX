# Phase 6: Depot Risk Profiles - Context

**Gathered:** 2026-06-02
**Status:** Ready for planning

<domain>
## Phase Boundary

A "Depot" dropdown is added to the calculator screen, positioned **between the Stop field and the Depotgröße field**. It offers four entries:

- **Konservatives Depot (2,0 %)** → sets Depotrisiko to 2,0 and locks the field
- **Spekulatives Depot (1,0 %)** → sets Depotrisiko to 1,0 and locks the field
- **Hohes-Risiko-Depot (0,5 %)** → sets Depotrisiko to 0,5 and locks the field
- **Freie Eingabe** → sets Depotrisiko to 0,0 and unlocks the field for manual entry

Selecting a preset sets + locks the Depotrisiko field and triggers live recalculation. The last-selected profile is remembered via DataStore and restored on next launch (including the correct locked/free state of the risk field). The chosen profile is persisted per calculation via a Room v2→v3 migration and shown **read-only** in the detail view (no dropdown in detail).

This phase only adds the depot-profile input aid and its persistence. It does not change the calculation formula, the existing fields, or any other screen behavior.

</domain>

<decisions>
## Implementation Decisions

### Profile Set & Model
- **D-01:** Four fixed profiles, exactly as in DEPOT-02/03: Konservativ (2,0 %), Spekulativ (1,0 %), Hohes-Risiko (0,5 %), Freie Eingabe. No user-defined profiles in this phase.
- **D-02:** Persist a **stable identifier** (enum constant / stable string such as `KONSERVATIV`, `SPEKULATIV`, `HOHES_RISIKO`, `FREIE_EINGABE`) in both DataStore and the Room column — never the localized label. Labels and percent values are derived from the identifier at render time so translation/label changes don't corrupt stored data. (Modeling the profiles as a domain enum/sealed type is agent discretion — see below.)

### First-Launch Default (DEPOT-04 edge)
- **D-03:** On the very first launch — when no last-used profile exists in DataStore yet — the dropdown defaults to **Spekulatives Depot (1,0 %)**, with the Depotrisiko field locked at 1,0 %. Rationale: 1,0 % equals the app's current effective default risk (`UserPreferencesManager` defaults `riskPercent` to 1.0), so the starting risk is unchanged, but now expressed as a defined, locked preset.

### Locked Field Treatment
- **D-04:** When a preset profile is active, the Depotrisiko `OutlinedTextField` is rendered **disabled / greyed out** (Material `enabled = false`). This is the strongest visual "locked" signal. The field reverts to a normal enabled field only under "Freie Eingabe".

### Detail View Display (DEPOT-05)
- **D-05:** The saved Depot profile is shown as a **read-only header-like label at the top of the Eingaben card** in the detail view (above the symbol/name rows). No dropdown in the detail view.
- **D-06:** Calculations with **no stored profile** (pre-existing rows, NULL after the v2→v3 migration) are displayed as **"Freie Eingabe"**. The migration leaves the column **NULL** for existing rows (history is not rewritten); the UI maps NULL → "Freie Eingabe" at render time. New calculations saved under "Freie Eingabe" store the explicit `FREIE_EINGABE` identifier.

### Claude's Discretion
- **Detail-edit interaction (not separately discussed):** In the detail view the Depotrisiko field remains freely editable (Phase 5 behavior, D-01/D-02). The read-only profile label reflects the **profile stored at save time** and does NOT re-classify when the user edits the risk field in detail. Editing risk in detail does not change or clear the displayed profile label. No lock behavior is introduced in the detail view.
- **Dropdown widget:** Choice of Material 3 `ExposedDropdownMenuBox` vs. the existing `Box + DropdownMenu` pattern used for search results — agent discretion, favoring the standard exposed-dropdown for a selection field.
- **Domain modeling** of the profile set (enum vs. sealed class, where label/percent mapping lives) — agent discretion, consistent with existing `domain/model` patterns.
- **Exact label strings** in the dropdown (e.g. "Konservatives Depot (2,0 %)") and German formatting of the percent — follow REQUIREMENTS DEPOT-02 wording.
- **DataStore key naming** for the new profile preference within `UserPreferencesManager`.

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Phase requirements
- `.planning/REQUIREMENTS.md` — DEPOT-01 … DEPOT-05: exact requirement wording, profile values, lock/free logic, persistence, and detail display
- `.planning/ROADMAP.md` — Phase 6 goal + 5 success criteria (dropdown position, set+lock, Freie Eingabe = 0,0, last-used restore with lock state, Room v2→v3 + read-only detail label)
- `.planning/STATE.md` — Accumulated "Key Decisions" + "Critical Pitfalls to Remember" for this phase (stable identifier, migration v2→v3, lock/free restore, detail read-only)

### Architecture & stack
- `CLAUDE.md` — Technology Stack: Kotlin 2.3.21, Compose BOM 2026.05.01, Hilt 2.55, Room 2.8.4, KSP 2.3.21-1.0.31; "Stack Patterns" (DataStore for scalar prefs, Room migration rules, StateFlow + collectAsStateWithLifecycle)

### Prior phase context (patterns to reuse)
- `.planning/phases/05-quote-history-edit/05-CONTEXT.md` — DetailScreen Eingaben/Ergebnis card layout, all-fields-editable detail behavior (D-01/D-02), live recalc pattern
- `.planning/phases/04-stock-search-live-price/04-CONTEXT.md` — Room migration v1→v2 precedent, badge/Surface styling
- `.planning/phases/02-core-calculator/02-CONTEXT.md` — live recalculation, locale decimal parsing, field order, DataStore persistence pattern

### No external ADRs — all requirements captured above and in REQUIREMENTS.md.

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `ui/calculator/CalculatorScreen.kt` — Field layout (Kurs → Stop → Depotgröße → Depotrisiko). The Depot dropdown goes **between the Stop field (`:219`) and the Depotgröße field (`:241`)**. The Depotrisiko `OutlinedTextField` (`:259`) gets the `enabled = false` locked state. An existing `Box + DropdownMenu` pattern (`:109–151`, search results) can be referenced for dropdown rendering.
- `ui/calculator/CalculatorUiState.kt` — Add fields for selected depot profile + locked state of the risk field (currently has `kurs/stop/depotGroesse/depotRisiko`).
- `ui/calculator/CalculatorViewModel.kt` — Live-recalc + DataStore persistence pattern; add an `onDepotProfileSelected(...)` handler that sets/locks `depotRisiko` and recalculates.
- `data/local/prefs/UserPreferencesManager.kt` — `Keys` object + `prefsFlow` map + `save()`. Add a new `stringPreferencesKey` for the depot profile identifier, following the existing `DEPOT_SIZE` / `RISK_PERCENT` pattern. `domain/model/UserPrefs.kt` gains a profile field.
- `data/local/db/AppDatabase.kt` — Currently `version = 2` with `MIGRATION_1_2` (ALTER TABLE ADD COLUMN). Add `MIGRATION_2_3` adding a `depotProfile TEXT` column, bump to `version = 3`, register the migration where the DB is built (DI module).
- `data/local/db/SavedCalculationEntity.kt` — Add `depotProfile: String? = null` column; extend the `toEntity(...)` mapper to accept + store the profile identifier.
- `ui/detail/DetailScreen.kt` — Eingaben `Card` (`:132`); add the read-only profile label at the **top** of its inner `Column` (`:138`). Reuse `DetailRow` / label styling. `DetailViewModel.kt` exposes the stored profile for display.

### Established Patterns
- `HiltViewModel + StateFlow<UiState> + collectAsStateWithLifecycle()` — extend `CalculatorUiState` and `DetailViewModel` state.
- German decimal handling: `text.replace(',', '.').toDoubleOrNull()` — the preset percent values (2,0 / 1,0 / 0,5) must format/parse via German locale.
- Room migration precedent: `MIGRATION_1_2` in `AppDatabase.kt` (plain `ALTER TABLE … ADD COLUMN`). Mirror it for `MIGRATION_2_3`; never use `fallbackToDestructiveMigration()` on shipped data.
- DataStore scalar prefs via `UserPreferencesManager` (the CLAUDE.md-mandated home for "remembered input" values).

### Integration Points
- `CalculatorViewModel`: depot-profile selection → set + lock/unlock `depotRisiko` → recalc → persist last-used profile to DataStore (alongside existing depotSize/riskPercent persistence). On init, restore the profile from `prefsFlow` and reconstruct the locked/free state (DEPOT-04).
- Save path (`saveCurrentCalculation` / repository `toEntity`): include the active profile identifier so it lands in the new `depotProfile` column.
- DI module that builds `AppDatabase` (`di/AppModule.kt` or similar): register `MIGRATION_2_3`.
- `DetailViewModel` / `DetailScreen`: surface the stored `depotProfile` (NULL → "Freie Eingabe") as the read-only top label.

</code_context>

<specifics>
## Specific Ideas

- Default to **Spekulativ (1,0 %)** on first run specifically because it preserves the app's current 1,0 % starting risk — an update to the app should not silently change a user's effective default risk, just reframe it as a labeled profile.
- "Disabled/greyed" locked field chosen over subtle lock-icon/helper-text variants: the user wants the locked state to be unmistakable, accepting the lower-contrast number as the cost.
- Detail profile label sits at the **top** of the Eingaben card as a header for the whole calculation, not inline next to the (still-editable) risk field — keeps the informational profile visually separate from the editable inputs.

</specifics>

<deferred>
## Deferred Ideas

None — discussion stayed within phase scope.

</deferred>

---

*Phase: 06-depot-risk-profiles*
*Context gathered: 2026-06-02*
