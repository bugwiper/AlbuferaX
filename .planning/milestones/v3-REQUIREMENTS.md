# Requirements Archive: v3 Depot-Risikoprofile

**Archived:** 2026-06-02
**Status:** SHIPPED

For current requirements, see `.planning/REQUIREMENTS.md`.

---

# Requirements: AlbuferaX

**Defined:** 2026-05-25
**Core Value:** Blitzschnelle Positionsgrößenberechnung auf dem Smartphone — schneller und bequemer als Excel, direkt beim Trading nutzbar.

## v1 Requirements

### Calculation

- [x] **CALC-01**: Nutzer kann aktuellen Kurs, individuellen Stop, Depotgröße (€) und Depotrisiko (%) eingeben
- [x] **CALC-02**: App berechnet live (während der Eingabe) die empfohlene Anzahl Anteile: `shares = (depot × risiko%) / (kurs − stop)`
- [x] **CALC-03**: App zeigt zusätzlich abgeleitete Werte an: Risikobetrag in € und Positionswert (Kurs × Anteile)
- [x] **CALC-04**: App validiert Eingaben: Stop ≥ Kurs wird blockiert mit verständlicher Fehlermeldung; Division-by-zero wird abgefangen

### Settings

- [x] **SET-01**: App merkt sich die zuletzt verwendete Depotgröße und das zuletzt verwendete Depotrisiko und füllt sie beim nächsten Start automatisch vor

### Persistence

- [x] **PERSIST-01**: Nutzer kann eine abgeschlossene Berechnung unter einem individuellen Namen abspeichern
- [x] **PERSIST-02**: Nutzer kann alle gespeicherten Berechnungen in einer scrollbaren Liste einsehen

### Share

- [x] **SHARE-01**: Nutzer kann eine gespeicherte Berechnung über die Android-Share-Funktion teilen (WhatsApp, Mail, Telegram, etc.)
- [x] **SHARE-02**: Geteilter Text enthält alle Eingaben und das Ergebnis in vollständig formatierter, lesbarer Form
- [x] **SHARE-03**: Nutzer kann eine gespeicherte Berechnung direkt in die Zwischenablage kopieren

### Architecture

- [x] **ARCH-01**: Kalkulationslogik ist hinter einem Strategy-Interface abstrahiert, sodass neue Berechnungsmethoden ohne Änderungen am bestehenden Code hinzugefügt werden können

## v2 Requirements

**Milestone:** v2 — Live-Kurse & Wertpapiersuche
**Defined:** 2026-05-28

### Quote / Kurslookup

- [x] **QUOTE-01**: Nutzer kann im Kalkulator-Screen nach einem Wertpapier suchen (Name oder Symbol, z.B. "Apple" oder "AAPL") und erhält eine Trefferliste mit Symbol, Name und Börsenplatz — via Yahoo Finance API (keine Registrierung)
- [x] **QUOTE-02**: Nutzer kann ein Suchergebnis auswählen; der aktuelle Kurs wird in das Preisfeld übernommen, das interne Symbol (z.B. `SAP.DE`) wird gespeichert. Das Preisfeld bleibt manuell editierbar.
- [x] **QUOTE-03**: Das Preisfeld zeigt einen Status-Indikator an: **Manuell** (kein Symbol / Wert nach Sync geändert) | **Synchronisiert** (Kurs aus API, ≤ 15 Min alt, Timestamp sichtbar) | **Veraltet** (Kurs aus API, > 15 Min alt, Timestamp + Warnung)
- [x] **QUOTE-04**: Ist ein Symbol im Kalkulator verknüpft, erscheint ein Refresh-Button um den Kurs erneut abzurufen und den Timestamp zu aktualisieren
- [x] **QUOTE-05**: Wird eine Berechnung gespeichert während ein Symbol verknüpft ist, wird das Symbol mit der Berechnung persistiert
- [x] **QUOTE-06**: In der Detailansicht einer gespeicherten Berechnung mit verknüpftem Symbol gibt es einen "Kurs aktualisieren"-Button, der den aktuellen Kurs abruft und die Berechnung aktualisiert

### Edit / Nachträgliche Bearbeitung

- [x] **EDIT-01**: Nutzer kann in der Detailansicht einer gespeicherten Berechnung Name, Stop, Depotgröße und Depotrisiko nachträglich bearbeiten; die Ergebnisse werden live neu berechnet und gespeichert

## v3 Requirements

**Milestone:** v3 — Depot-Risikoprofile
**Defined:** 2026-06-02

### Depot / Risikoprofil

- [x] **DEPOT-01**: Im Kalkulator-Screen gibt es zwischen dem Feld "Stop" und dem Feld "Depotgröße" eine Dropdown-Box "Depot", über die der Nutzer ein Risikoprofil auswählt
- [x] **DEPOT-02**: Auswahl eines vordefinierten Profils setzt das Feld "Depotrisiko" auf den zugehörigen Wert und sperrt es gegen manuelle Eingabe: "Konservatives Depot (2,0 %)" → 2,0 | "Spekulatives Depot (1,0 %)" → 1,0 | "Hohes-Risiko-Depot (0,5 %)" → 0,5
- [x] **DEPOT-03**: Auswahl des Eintrags "Freie Eingabe" setzt "Depotrisiko" auf 0,0 und gibt das Feld zur manuellen Bearbeitung frei
- [x] **DEPOT-04**: Die zuletzt gewählte Depot-Art wird gemerkt (DataStore) und ist beim nächsten Öffnen des Kalkulators wieder vorausgewählt (inkl. korrekter Sperr-/Frei-Logik des Depotrisiko-Felds)
- [x] **DEPOT-05**: Die gewählte Depot-Art wird mit der Berechnung gespeichert (Room-Migration v2→v3) und in der Detailansicht einer gespeicherten Berechnung read-only angezeigt

### Backlog (noch kein Milestone)

- **PERSIST-V2-01**: ✅ Implementiert in Phase 3 (Lösch-Funktion mit Bestätigung)
- **PERSIST-V2-02**: ✅ Implementiert in Phase 3 (Detailansicht)
- **CALC-V2-01**: Anteile auf ganze Zahlen runden (Toggle für Broker ohne Fractional Shares)
- **CALC-V2-02**: Risk/Reward-Ratio (Zielkurs eingeben → R:R-Ratio)
- **CALC-V2-03**: Fixbetrag-Modus (absoluter Risikobetrag in € statt Depot+Risiko%)
- **UX-V2-01**: Dark Mode / Material You Dynamic Color
- **UX-V2-02**: Zweite Berechnungsmethode (z.B. Kelly-Criterion)

## Out of Scope

| Feature | Reason |
|---------|--------|
| Cloud-Sync / Konto-System | Nicht benötigt — lokale Nutzung reicht; erhöht Komplexität massiv |
| Bearbeiten des Wertpapiersymbols per Freitext | Symbol nur per Suche wählbar — Tippfehler-Schutz und saubere API-Verknüpfung |
| Automatische Hintergrund-Synchronisierung | Kein Background-Service; Nutzer triggert Kurs-Abruf manuell |
| Kurs-Charts / historische Daten | Trading-App, kein Charting-Tool |
| Portfolio-Tracking (mehrere Positionen gleichzeitig) | Außerhalb des Core Value |
| Echtzeit-Streaming (WebSocket) | HTTP-Polling reicht für die Nutzungsfrequenz |
| iOS-Version | Nur Android |
| Play Store Veröffentlichung | Sideloading via Android Studio reicht für den Nutzer |

## Traceability

Which phases cover which requirements. Updated during roadmap creation.

| Requirement | Phase | Status |
|-------------|-------|--------|
| CALC-01 | Phase 2 | Complete |
| CALC-02 | Phase 2 | Complete |
| CALC-03 | Phase 2 | Complete |
| CALC-04 | Phase 2 | Complete |
| SET-01 | Phase 2 | Complete |
| PERSIST-01 | Phase 3 | Complete |
| PERSIST-02 | Phase 3 | Complete |
| SHARE-01 | Phase 3 | Complete |
| SHARE-02 | Phase 3 | Complete |
| SHARE-03 | Phase 3 | Complete |
| ARCH-01 | Phase 1 | Complete |
| QUOTE-01 | Phase 4 | Complete |
| QUOTE-02 | Phase 4 | Complete |
| QUOTE-03 | Phase 4 | Complete |
| QUOTE-04 | Phase 4 | Complete |
| QUOTE-05 | Phase 4 | Complete |
| QUOTE-06 | Phase 5 | Complete |
| EDIT-01 | Phase 5 | Complete |
| DEPOT-01 | Phase 6 | Complete |
| DEPOT-02 | Phase 6 | Complete |
| DEPOT-03 | Phase 6 | Complete |
| DEPOT-04 | Phase 6 | Complete |
| DEPOT-05 | Phase 6 | Complete |
