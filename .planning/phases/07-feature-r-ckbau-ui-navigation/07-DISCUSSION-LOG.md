# Phase 7: Feature-Rückbau (UI & Navigation) - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-06-02
**Phase:** 7-Feature-Rückbau (UI & Navigation)
**Areas discussed:** Persistenz-Kopplung kappen

---

## Bereichsauswahl

| Option | Beschreibung | Gewählt |
|--------|--------------|---------|
| Navigation-Schicht | NavHost behalten vs. Navigation Compose ausbauen | |
| Persistenz-Kopplung kappen | ICalculationRepository aus ViewModel + DI | ✓ |
| Platz unter Ergebnis | Ersatz für Save/Verlauf-Buttonzeile? | |
| Test-Rückbau-Umfang | History/Detail-Tests + Save-Fälle | |

**User's choice:** Nur „Persistenz-Kopplung kappen" zur Diskussion gewählt; die
übrigen drei Bereiche per Default übernommen.

---

## Persistenz-Kopplung kappen

### Frage 1 — Schnitttiefe im CalculatorViewModel

| Option | Beschreibung | Gewählt |
|--------|--------------|---------|
| Vollständig kappen | Repository-Injection + alle Save-Methoden/-States raus | ✓ |
| Minimal (tote Injection lassen) | Nur Save-UI/-Aufrufe raus, Injection bleibt bis Phase 8 | |

**User's choice:** Vollständig kappen.

### Frage 2 — Umgang mit der dann toten DI-Bindung

| Option | Beschreibung | Gewählt |
|--------|--------------|---------|
| Bis Phase 8 lassen | Bindung verwaist lassen, Phase 8 entfernt sie mit Room | |
| Jetzt mit entfernen | DI-Bindung schon in Phase 7 entfernen | ✓ |

**User's choice:** Jetzt mit entfernen.

### Frage 3 — Reichweite von „jetzt entfernen"

| Option | Beschreibung | Gewählt |
|--------|--------------|---------|
| Ganze Repository-Schicht | @Binds + ICalculationRepository + CalculationRepository in Phase 7 löschen; Room-Engine bleibt für Phase 8 | ✓ |
| Nur das @Binds | Nur die @Binds-Zeile raus, Klassen bleiben tot bis Phase 8 | |

**User's choice:** Ganze Repository-Schicht.
**Notes:** Verschiebt die Phasengrenze bewusst — Phase 7 = Repository-Abstraktion
weg, Phase 8 = Room-Engine weg. Phase-8-Scope (SIMP-06) schrumpft entsprechend
um das Repository-Paar + dessen DI-Verdrahtung. Der verwaiste
`providesSavedCalculationDao`-Provider in `AppModule` wird bewusst NICHT in
Phase 7 angefasst (bleibt für Phase 8).

---

## Claude's Discretion

- Reihenfolge der Löschungen (UI vs. ViewModel zuerst) und Aufteilung in
  Pläne/Commits.
- Signatur-Vereinfachung von `CalculatorScreen` nach Entfernen von
  `onNavigateToDetail`.

## Defaults (nicht einzeln besprochen, vom Nutzer akzeptiert)

- **Navigation:** minimaler Single-Destination-NavHost (Calculator only).
- **Platz unter Ergebnis:** kein Ersatz; Ergebniskarte ist der Abschluss.
- **Test-Rückbau:** HistoryViewModelTest + DetailViewModelTest löschen,
  Save-Fälle aus CalculatorViewModelTest entfernen.

## Deferred Ideas

- Reset-/Neu-Button unter der Ergebniskarte (neue Fähigkeit, späterer Milestone).
- Navigation Compose vollständig entfernen (optionaler künftiger Aufräumschritt).
