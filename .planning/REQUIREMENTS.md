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

- [ ] **PERSIST-01**: Nutzer kann eine abgeschlossene Berechnung unter einem individuellen Namen abspeichern
- [ ] **PERSIST-02**: Nutzer kann alle gespeicherten Berechnungen in einer scrollbaren Liste einsehen

### Share

- [ ] **SHARE-01**: Nutzer kann eine gespeicherte Berechnung über die Android-Share-Funktion teilen (WhatsApp, Mail, Telegram, etc.)
- [ ] **SHARE-02**: Geteilter Text enthält alle Eingaben und das Ergebnis in vollständig formatierter, lesbarer Form
- [ ] **SHARE-03**: Nutzer kann eine gespeicherte Berechnung direkt in die Zwischenablage kopieren

### Architecture

- [ ] **ARCH-01**: Kalkulationslogik ist hinter einem Strategy-Interface abstrahiert, sodass neue Berechnungsmethoden ohne Änderungen am bestehenden Code hinzugefügt werden können

## v2 Requirements

### Persistence

- **PERSIST-V2-01**: Nutzer kann gespeicherte Berechnungen löschen
- **PERSIST-V2-02**: Nutzer kann eine gespeicherte Berechnung in einer Detailansicht öffnen

### Calculation

- **CALC-V2-01**: Anteile werden auf ganze Zahlen gerundet (Toggle für Nutzer mit europäischen Brokern ohne Fractional Shares)
- **CALC-V2-02**: Risk/Reward-Ratio als optionales Eingabefeld (Zielkurs eingeben → R:R-Ratio wird angezeigt)
- **CALC-V2-03**: Fixbetrag-Modus: Nutzer gibt statt Depotgröße+Risiko% direkt einen absoluten Risikobetrag in € ein

### UX

- **UX-V2-01**: Dark Mode / Material You Dynamic Color
- **UX-V2-02**: Zweite Berechnungsmethode (z.B. Kelly-Criterion oder fixer €-Betrag)

## Out of Scope

| Feature | Reason |
|---------|--------|
| Cloud-Sync / Konto-System | Nicht benötigt — lokale Nutzung reicht; erhöht Komplexität massiv |
| Bearbeiten gespeicherter Berechnungen | Nur lesen & teilen gewünscht; Edit-Flow erhöht UI-Komplexität |
| Echtzeit-Kursdaten / Broker-Anbindung | Kurse werden manuell eingegeben; API-Integration ist anderer Scope |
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
| PERSIST-01 | Phase 3 | Pending |
| PERSIST-02 | Phase 3 | Pending |
| SHARE-01 | Phase 3 | Pending |
| SHARE-02 | Phase 3 | Pending |
| SHARE-03 | Phase 3 | Pending |
| ARCH-01 | Phase 1 | Pending |
