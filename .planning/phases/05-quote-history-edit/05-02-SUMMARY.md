---
plan: 05-02
phase: 05-quote-history-edit
status: complete
completed: 2026-05-28
---

# Plan 05-02 Summary: DetailScreen Editable UI

## What Was Built

Rewrote `DetailScreen.kt` to replace all static display rows with interactive `OutlinedTextField` widgets, add a symbol row + `PriceStatusBadge`, and wire the **Speichern** and **Kurs aktualisieren** buttons.

## Key Files

### Modified
- `app/src/main/java/com/albuferax/ui/detail/DetailScreen.kt` — full rewrite

## What the Screen Now Does

- **5 editable fields**: Name (text), Kurs (decimal/€), Stop (decimal/€), Depotgröße (decimal/€), Depotrisiko (decimal/%)
- **Live result card**: Anzahl Anteile, Risikobetrag, Positionswert update as fields change
- **Symbol row** (AnimatedVisibility): shows symbol + `PriceStatusBadge` (Manuell/Synchronisiert HH:mm/Veraltet HH:mm) only when `linkedSymbol != null`
- **Kurs aktualisieren button**: visible only when symbol linked; shows `CircularProgressIndicator` during fetch
- **Speichern button**: persists entity via `saveEdits()`, navigates back on success
- **Error text**: shown below Eingaben card when `uiState.error != null`
- All existing behaviour preserved: Teilen/Kopieren TopAppBar actions, Löschen confirmation dialog, navBackEvent/clipboardEvent LaunchedEffects

## Decisions

- `PriceStatusBadge` composable defined as private function in `DetailScreen.kt` (no separate file needed for this scope)
- Loading state falls back to CircularProgressIndicator only if both `detail == null` AND `uiState.kurs` is empty (avoids flash on re-open)

## Self-Check: PASSED
