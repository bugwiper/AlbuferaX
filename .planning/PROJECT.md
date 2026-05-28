# AlbuferaX

## What This Is

Eine Android App für aktive Trader, die schnell die optimale Positionsgröße für einen Kauf berechnen müssen. Der Nutzer gibt aktuellen Kurs, individuellen Stop, Depotgröße und Depotrisiko ein — die App errechnet die empfohlene Anzahl Anteile. Berechnungen können gespeichert, benannt und über die Android-Share-Funktion geteilt werden.

## Core Value

Blitzschnelle Positionsgrößenberechnung auf dem Smartphone — schneller und bequemer als Excel, direkt beim Trading nutzbar.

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

### Active (Milestone v2)

- [ ] Wertpapiersuche: Nutzer kann per Suche ein Wertpapier finden und den aktuellen Kurs ins Preisfeld übernehmen (QUOTE-01/02)
- [ ] Preis-Status-Indikator: Manuell / Synchronisiert / Veraltet (>15 Min) mit Timestamp (QUOTE-03/04)
- [ ] Symbol-Persistenz: Gespeicherte Berechnungen merken sich das verknüpfte Wertpapier (QUOTE-05)
- [ ] Kurs aktualisieren: In der Detailansicht kann der Kurs einer gespeicherten Berechnung neu abgerufen werden (QUOTE-06)
- [ ] Inline-Bearbeitung: Name, Stop, Depotgröße und Risiko einer gespeicherten Berechnung sind nachträglich editierbar (EDIT-01)

### Out of Scope

- Cloud-Sync / Konto-System — nicht benötigt, lokale Nutzung reicht
- Bearbeiten des Wertpapiersymbols per Freitext — Symbol nur per Suche wählbar
- Automatische Hintergrund-Synchronisierung von Kursen
- Echtzeit-Kurs-Streaming / Broker-Anbindung
- iOS-Version — nur Android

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
| Yahoo Finance unofficial API (kein Key) | leeway.tech kostenpflichtig; Yahoo bietet Suche + Kurs ohne Registrierung, globale Abdeckung | — Pending |
| Stale-Threshold: 15 Minuten | Typisch für intraday Trading; Nutzer will zeitnahe Daten | — Pending |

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
*Last updated: 2026-05-28 — Milestone v2 started (Live-Kurse & Wertpapiersuche)*
