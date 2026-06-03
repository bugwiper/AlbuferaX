# AlbuferaX

## What This Is

Eine Android App für aktive Trader, die schnell die optimale Positionsgröße für einen Kauf berechnen müssen. Der Nutzer gibt aktuellen Kurs, individuellen Stop, Depotgröße und Depotrisiko ein — die App errechnet die empfohlene Anzahl Anteile. Berechnungen können gespeichert, benannt und über die Android-Share-Funktion geteilt werden.

## Core Value

Blitzschnelle Positionsgrößenberechnung auf dem Smartphone — schneller und bequemer als Excel, direkt beim Trading nutzbar.

## Current Milestone: v4 Vereinfachung (Rückbau)

**Goal:** Die App auf den reinen, blitzschnellen Positionsgrößen-Rechner reduzieren — Speichern, Verlauf, Detail-Ansicht und Teilen werden vollständig entfernt.

**Target changes:**
- Speichern-Button + Speicher-Logik entfernen
- Verlauf-Button + Verlaufsliste (History-Screen) entfernen
- Detail-Screen entfernen (inkl. Inline-Bearbeitung & Kurs-Refresh im Detail)
- Teilen-Funktion (Android Share) entfernen
- Persistenz pro Berechnung entfernen (Symbol, Depot-Art je gespeicherter Berechnung)
- Room-Datenbank vollständig entfernen (Entity, DAO, DB, Migrationen, Dependency)

**Bleibt erhalten:** Calculator-Screen mit Wertpapiersuche + Kursübernahme, Preis-Status-Indikator, Depot-Dropdown (Risikoprofile), DataStore-Prefills (zuletzt genutzte Depotgröße/Risiko/Depot-Art).

## Requirements

### Validated (Milestone v1 — shipped 2026-05-27)

- [x] Nutzer kann aktuellen Kurs, individuellen Stop, Depotgröße und Depotrisiko (%) eingeben
- [x] App berechnet die empfohlene Anzahl Anteile (Formel: Risiko / Delta = Anteile)
- [x] Letzte Eingaben (Depotgröße, Depotrisiko) werden gespeichert und bei neuer Berechnung vorausgefüllt
- [x] Berechnungen können unter einem individuellen Namen abgespeichert werden
- [x] Liste aller gespeicherten Berechnungen ist einsehbar
- [x] Gespeicherte Berechnungen können über Android Share (WhatsApp, Mail, etc.) geteilt werden — als vollständige Detailansicht (alle Eingaben + Ergebnis)
- [x] Gespeicherte Berechnungen können gelöscht werden
- [x] Architektur ermöglicht einfaches Hinzufügen weiterer Berechnungsmethoden in der Zukunft

### Validated (Milestone v2 — shipped 2026-05-28)

- [x] Wertpapiersuche: Nutzer kann per Suche ein Wertpapier finden und den aktuellen Kurs ins Preisfeld übernehmen (QUOTE-01/02)
- [x] Preis-Status-Indikator: Manuell / Synchronisiert / Veraltet (>15 Min) mit Timestamp (QUOTE-03/04)
- [x] Symbol-Persistenz: Gespeicherte Berechnungen merken sich das verknüpfte Wertpapier (QUOTE-05)
- [x] Kurs aktualisieren: In der Detailansicht kann der Kurs einer gespeicherten Berechnung neu abgerufen werden (QUOTE-06)
- [x] Inline-Bearbeitung: Name, Stop, Depotgröße und Risiko einer gespeicherten Berechnung sind nachträglich editierbar (EDIT-01)

### Validated (Milestone v3 — Depot-Risikoprofile, shipped 2026-05/06)

- [x] Dropdown "Depot" im Calculator (zwischen Stop und Depotgröße) zur Auswahl eines Risikoprofils (DEPOT-01)
- [x] Vordefinierte Profile setzen Depotrisiko und sperren das Feld: Konservativ 2,0 % / Spekulativ 1,0 % / Hohes-Risiko 0,5 % (DEPOT-02)
- [x] Eintrag "Freie Eingabe" setzt Depotrisiko auf 0,0 und gibt das Feld zur manuellen Eingabe frei (DEPOT-03)
- [x] Zuletzt gewählte Depot-Art wird gemerkt (DataStore) und beim Öffnen vorausgefüllt (DEPOT-04)
- [x] Depot-Art wird mit der Berechnung gespeichert (Room v2→v3) und im Detail-Screen read-only angezeigt (DEPOT-05)

> Validated in Phase 6: Depot Risk Profiles. Shipped 2026-06-02 — unit suite 58/58 green, `assembleDebug` clean, Room v3 schema (`3.json`) committed and verified, all 6 HUMAN-UAT scenarios PASS.

### Validated (Milestone v4 Phase 7 — UI/Navigation-Rückbau, 2026-06-03)

- [x] Speichern-Button, Speicher-UI und Save-Logik im ViewModel vollständig entfernt (SIMP-01, SIMP-02)
- [x] Verlauf-Button und HistoryBottomSheet entfernt; ui/history/ gelöscht (SIMP-02)
- [x] Detail-Screen entfernt; ui/detail/ gelöscht; kein ACTION_SEND- oder Clipboard-Code mehr (SIMP-03, SIMP-04)
- [x] NavHost auf einziges Calculator-Ziel reduziert; kein DetailRoute, kein composable<DetailRoute> (SIMP-03)
- [x] CalculatorViewModel entkoppelt von ICalculationRepository; nur noch 3 Abhängigkeiten (strategy, prefsManager, quoteRepository) (SIMP-01)
- [x] ICalculationRepository + CalculationRepository vollständig gelöscht; data/repository/ entfernt (D-02)
- [x] Tote Save-Tests gelöscht; CalculatorViewModelTest auf 3-Arg-Konstruktor angepasst (D-08)
- [x] Calculator-Kern (Suche, Preis-Status, Depot-Dropdown, Berechnung) unverändert erhalten (KEEP-01..03)
- [x] Phase-8-Room-Artefakte (AppDatabase, DAO, Entity, Migrationen, Schemas) bewusst erhalten (D-04)

> Validated in Phase 7: Feature-Rückbau UI & Navigation. 2026-06-03 — 11/11 automated must-haves verified; 3 runtime items human-approved.

### Out of Scope

- Cloud-Sync / Konto-System — nicht benötigt, lokale Nutzung reicht
- Bearbeiten des Wertpapiersymbols per Freitext — Symbol nur per Suche wählbar
- Automatische Hintergrund-Synchronisierung von Kursen
- Echtzeit-Kurs-Streaming / Broker-Anbindung
- iOS-Version — nur Android
- Editierbares Depot-Dropdown im Detail-Screen — dort nur read-only Anzeige (v3)
- Nutzerdefinierte/eigene Depot-Profile anlegen — feste Presets reichen (v3)

## Context

- Nutzer verwendet aktiv Android Studio und möchte die App selbst testen und sideloaden
- Kein bestehendes Android-Projekt — Projekt wird neu im AlbuferaX-Ordner erstellt
- Bisherige Lösung: Excel-Datei, die auf dem Smartphone unkomfortabel ist
- Zielplattform: Android 12+ (minSdk ~31)
- Nutzer handelt aktiv, braucht die App "unterwegs" — Geschwindigkeit und Einfachheit sind kritisch

## Constraints

- **Tech Stack**: Android (Kotlin/Java) mit Android Studio — Sideloading gewünscht, kein Play Store nötig
- **Compatibility**: Android 12+ (minSdk 31)
- **Architecture**: Erweiterbar für weitere Berechnungsmethoden — Strategy Pattern oder ähnliches
- **Persistence**: Nur lokal (Room DB oder SharedPreferences) — kein Backend, kein Cloud

## Key Decisions

| Decision | Rationale | Outcome |
|----------|-----------|---------|
| Android-only (kein Flutter/React Native) | Nutzer hat Android Studio, will direkt testen und installieren | ✅ Confirmed |
| Android 12+ als Mindestversion | Moderne APIs, weniger Aufwand, Nutzer hat aktuelles Gerät | ✅ Confirmed |
| Lokal-only Persistenz | Kein Bedarf an Sync, einfachste Lösung | ✅ Confirmed |
| Yahoo Finance unofficial API (kein Key) | leeway.tech kostenpflichtig; Yahoo bietet Suche + Kurs ohne Registrierung, globale Abdeckung | ✅ Confirmed (v2 shipped) |
| Stale-Threshold: 15 Minuten | Typisch für intraday Trading; Nutzer will zeitnahe Daten | ✅ Confirmed (v2 shipped) |
| Depot-Risikoprofile als feste Presets (2,0 / 1,0 / 0,5 %) + "Freie Eingabe" | Schnellere, fehlerfreie Risiko-Eingabe; Profile sperren das Feld, Freie Eingabe gibt es frei | ✅ Confirmed (v3 shipped) |
| Depot-Dropdown nur im Calculator, im Detail-Screen read-only Anzeige | Dropdown ist Eingabehilfe beim Neu-Berechnen; gespeicherte Berechnung zeigt die Depot-Art nur zur Information | ✅ Confirmed (v3 shipped) |
| Depot-Art persistiert (DataStore für "zuletzt genutzt" + Room-Spalte je Berechnung) | Konsistent mit bestehender Persistenz von Depotgröße/Depotrisiko; Migration v2→v3 | ✅ Confirmed (v3 shipped) |

---

## Evolution

This document evolves at phase transitions and milestone boundaries.

**After each phase transition** (via `/gsd-transition`):
1. Requirements invalidated? → Move to Out of Scope with reason
2. Requirements validated? → Move to Validated with phase reference
3. New requirements emerged? → Add to Active
4. Decisions to log? → Add to Key Decisions
5. "What This Is" still accurate? → Update if drifted

**After each milestone** (via `/gsd-complete-milestone`):
1. Full review of all sections
2. Core Value check — still the right priority?
3. Audit Out of Scope — reasons still valid?
4. Update Context with current state

---
*Last updated: 2026-06-02 — milestone v4 (Vereinfachung / Rückbau) started*
