# AlbuferaX

## What This Is

Eine Android App für aktive Trader, die schnell die optimale Positionsgröße für einen Kauf berechnen müssen. Der Nutzer gibt aktuellen Kurs, individuellen Stop, Depotgröße und Depotrisiko ein — die App errechnet die empfohlene Anzahl Anteile. Berechnungen können gespeichert, benannt und über die Android-Share-Funktion geteilt werden.

## Core Value

Blitzschnelle Positionsgrößenberechnung auf dem Smartphone — schneller und bequemer als Excel, direkt beim Trading nutzbar.

## Requirements

### Validated

(None yet — ship to validate)

### Active

- [ ] Nutzer kann aktuellen Kurs, individuellen Stop, Depotgröße und Depotrisiko (%) eingeben
- [ ] App berechnet die empfohlene Anzahl Anteile (Formel: Risiko / Delta = Anteile)
- [ ] Letzte Eingaben (Depotgröße, Depotrisiko) werden gespeichert und bei neuer Berechnung vorausgefüllt
- [ ] Berechnungen können unter einem individuellen Namen abgespeichert werden
- [ ] Liste aller gespeicherten Berechnungen ist einsehbar
- [ ] Gespeicherte Berechnungen können über Android Share (WhatsApp, Mail, etc.) geteilt werden — als vollständige Detailansicht (alle Eingaben + Ergebnis)
- [ ] Gespeicherte Berechnungen können gelöscht werden
- [ ] Architektur ermöglicht einfaches Hinzufügen weiterer Berechnungsmethoden in der Zukunft

### Out of Scope

- Cloud-Sync / Konto-System — nicht benötigt, lokale Nutzung reicht
- Bearbeiten gespeicherter Berechnungen — nur lesen, teilen und löschen
- Echtzeit-Kursdaten / Broker-Anbindung — Kurse werden manuell eingegeben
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
| Android-only (kein Flutter/React Native) | Nutzer hat Android Studio, will direkt testen und installieren | — Pending |
| Android 12+ als Mindestversion | Moderne APIs, weniger Aufwand, Nutzer hat aktuelles Gerät | — Pending |
| Lokal-only Persistenz | Kein Bedarf an Sync, einfachste Lösung | — Pending |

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
*Last updated: 2026-05-25 after initialization*
