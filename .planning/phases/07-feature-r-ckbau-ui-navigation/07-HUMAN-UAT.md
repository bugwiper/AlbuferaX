---
status: partial
phase: 07-feature-r-ckbau-ui-navigation
source: [07-VERIFICATION.md]
started: 2026-06-02T17:30:00Z
updated: 2026-06-02T17:30:00Z
---

## Current Test

[awaiting human testing]

## Tests

### 1. Calculator-Kern: Live-Berechnung und kein Speichern-UI
expected: Ergebniskarte zeigt Anzahl Anteile, Risikobetrag und Positionswert live. Kein "Speichern"- oder "Verlauf"-Button sichtbar. Kein Absturz durch den verwaisten providesSavedCalculationDao-Provider (D-04).
result: [pending]

### 2. Wertpapiersuche und Preis-Status (KEEP-02)
expected: Suchergebnisse erscheinen im Dropdown; Auswahl übernimmt den Kurs ins Kurs-Feld; SuggestionChip wechselt auf "Synchronisiert · HH:MM"; Refresh-Button aktualisiert den Kurs erneut.
result: [pending]

### 3. Depot-Dropdown mit Preset-Sperr-Logik (KEEP-03)
expected: Presets sperren das Depotrisiko-Feld und setzen den Preset-Wert; Freie Eingabe entsperrt das Feld; nach Neustart ist das zuletzt gewählte Profil vorausgewählt (DataStore-Prefill).
result: [pending]

## Summary

total: 3
passed: 0
issues: 0
pending: 3
skipped: 0
blocked: 0

## Gaps
