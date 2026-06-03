# Requirements: AlbuferaX

**Defined:** 2026-06-02
**Core Value:** Blitzschnelle Positionsgrößenberechnung auf dem Smartphone — schneller und bequemer als Excel, direkt beim Trading nutzbar.

## Milestone v4 — Vereinfachung (Rückbau)

Dieser Milestone ist ein **reiner Rückbau**: bestehende Features werden entfernt, um die App auf den schnellen Kern-Use-Case (Positionsgröße rechnen) zu reduzieren. Es kommt keine neue Funktionalität hinzu.

### Feature-Entfernung

- [x] **SIMP-01**: Der "Speichern"-Button und die Speicher-Logik sind aus dem Calculator entfernt — eine Berechnung kann nicht mehr benannt/abgespeichert werden (ersetzt PERSIST-01).
- [x] **SIMP-02**: Der "Verlauf"-Button und der Verlaufs-/History-Screen (Liste gespeicherter Berechnungen) existieren nicht mehr; es gibt keine Navigation mehr dorthin (ersetzt PERSIST-02).
- [x] **SIMP-03**: Der Detail-Screen ist vollständig entfernt — inklusive Inline-Bearbeitung (ersetzt EDIT-01), "Kurs aktualisieren" im Detail (ersetzt QUOTE-06) und der Lösch-Funktion gespeicherter Berechnungen.
- [x] **SIMP-04**: Die Teilen-Funktion (Android Share via `ACTION_SEND`) und die "In Zwischenablage kopieren"-Funktion sind entfernt (ersetzt SHARE-01, SHARE-02, SHARE-03).

### Daten- & Code-Rückbau

- [ ] **SIMP-05**: Es wird keine Berechnung mehr persistiert — die Symbol-Persistenz pro Berechnung (ersetzt QUOTE-05) und die Depot-Art-Persistenz pro Berechnung (ersetzt DEPOT-05) entfallen.
- [ ] **SIMP-06**: Die Room-Datenbank ist vollständig entfernt: Entity (`SavedCalculationEntity`), DAO, `AppDatabase`, alle Migrationen und die Room-/KSP-Room-Dependency. Die App baut, startet und rechnet ohne Room.

### Erhalt / Regression

Diese Fähigkeiten müssen nach dem Rückbau unverändert funktionieren (Regressions-Kriterien).

- [x] **KEEP-01**: Calculator-Kern bleibt voll funktionsfähig: Eingabe von Kurs/Stop/Depotgröße/Depotrisiko, Live-Berechnung der Anteile sowie Risikobetrag/Positionswert und Eingabe-Validierung (CALC-01..04).
- [x] **KEEP-02**: Wertpapiersuche + Kursübernahme, Preis-Status-Indikator (Manuell/Synchronisiert/Veraltet) und der Kurs-Refresh-Button **im Calculator** bleiben funktionsfähig (QUOTE-01..04).
- [x] **KEEP-03**: Das Depot-Dropdown mit Presets (Konservativ/Spekulativ/Hohes-Risiko) und "Freie Eingabe" inkl. Sperr-/Frei-Logik bleibt funktionsfähig (DEPOT-01..04).
- [ ] **KEEP-04**: DataStore-Prefills (zuletzt genutzte Depotgröße, Depotrisiko und Depot-Art) funktionieren weiterhin und werden beim Start vorausgefüllt (SET-01, DEPOT-04).

## Future Requirements

Aus v3-Backlog übernommen, nicht in diesem Milestone:

- **CALC-V2-01**: Anteile auf ganze Zahlen runden (Toggle für Broker ohne Fractional Shares)
- **CALC-V2-02**: Risk/Reward-Ratio (Zielkurs eingeben → R:R-Ratio)
- **CALC-V2-03**: Fixbetrag-Modus (absoluter Risikobetrag in € statt Depot+Risiko%)
- **UX-V2-01**: Dark Mode / Material You Dynamic Color
- **UX-V2-02**: Zweite Berechnungsmethode (z.B. Kelly-Criterion)

## Out of Scope

| Feature | Reason |
|---------|--------|
| Speichern/Wiederherstellen einer einzelnen Berechnung ohne Liste | Bewusster Rückbau in v4 — Kern ist der schnelle Einmal-Rechner |
| "Soft-Delete" / DB-Code im Projekt belassen | Nutzer wünscht vollständigen Rückbau inkl. Room-Dependency |
| Export (CSV/PDF) als Ersatz für Teilen | Teilen wird ersatzlos entfernt, kein Export gewünscht |
| Cloud-Sync / Konto-System | Nicht benötigt — lokale Nutzung reicht |
| iOS-Version | Nur Android |

## Traceability

Which phases cover which requirements. Updated during roadmap creation.

| Requirement | Phase | Status |
|-------------|-------|--------|
| SIMP-01 | Phase 7 | Complete |
| SIMP-02 | Phase 7 | Complete |
| SIMP-03 | Phase 7 | Complete |
| SIMP-04 | Phase 7 | Complete |
| SIMP-05 | Phase 8 | Pending |
| SIMP-06 | Phase 8 | Pending |
| KEEP-01 | Phase 7 | Complete |
| KEEP-02 | Phase 7 | Complete |
| KEEP-03 | Phase 7 | Complete |
| KEEP-04 | Phase 8 | Pending |

**Coverage:**

- v4 requirements: 10 total
- Mapped to phases: 10 ✓
- Unmapped: 0

Notes:

- KEEP-01..03 are anchored to Phase 7 (UI/feature removal is what most threatens the calculator core, search, price status and depot dropdown). KEEP-04 is anchored to Phase 8 (DataStore prefills must survive the Room teardown). All four KEEP criteria are full-app regression gates and should be re-verified at the end of Phase 8 as well.

---
*Requirements defined: 2026-06-02*
*Last updated: 2026-06-02 — roadmap created (v4 mapped to Phases 7–8)*
