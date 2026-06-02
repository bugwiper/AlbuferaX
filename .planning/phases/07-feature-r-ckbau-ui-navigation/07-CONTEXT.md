# Phase 7: Feature-Rückbau (UI & Navigation) - Context

**Gathered:** 2026-06-02
**Status:** Ready for planning

<domain>
## Phase Boundary

Speichern, Verlauf, Detail-Ansicht und Teilen/Kopieren werden vollständig aus
UI **und** Navigation entfernt. Nach dieser Phase ist der Calculator der einzige
Screen, und **kein Code ruft mehr die Persistenz-/Share-Schicht auf** — während
der Rechner-Kern (Eingabe, Live-Berechnung, Wertpapiersuche, Preis-Status,
Depot-Dropdown, DataStore-Prefills) unverändert funktioniert.

Deckt ab: SIMP-01, SIMP-02, SIMP-03, SIMP-04 (Entfernen) + KEEP-01, KEEP-02,
KEEP-03 (Regressions-Gates).

**Bewusst NICHT in dieser Phase (→ Phase 8):** die Room-Engine selbst
(`AppDatabase`, `SavedCalculationDao` + dessen Provider, `SavedCalculationEntity`,
Migrationen, `app/schemas/*.json`, Room/KSP-Gradle-Dependency) und die
DataStore-Prefill-Verifikation (KEEP-04).

</domain>

<decisions>
## Implementation Decisions

### Persistenz-Kopplung (besprochen)
- **D-01:** `CalculatorViewModel` wird vollständig von der Persistenz entkoppelt.
  Entfernt werden: der `ICalculationRepository`-Konstruktor-Parameter sowie die
  Methoden `onSpeichernClicked`, `onSaveNameChanged`, `saveCurrentCalculation`,
  `onSnackbarShown`. In `CalculatorUiState` entfallen die Felder `showSaveInput`,
  `saveNameInput`, `savedSnackbar`. Das ViewModel injiziert danach nur noch
  `strategy`, `prefsManager`, `quoteRepository`.
- **D-02:** Die **gesamte Repository-Abstraktion** wird bereits in Phase 7
  gelöscht: das Interface `ICalculationRepository`, die Klasse
  `CalculationRepository` und das `@Binds bindCalculationRepository(...)` in
  `StrategyModule`. (Nach Löschen von History/Detail + dem ViewModel-Schnitt hat
  das Interface null Verbraucher.)
- **D-03:** **Phasengrenze bewusst verschoben.** Phase 7 = Repository-Abstraktion
  weg; Phase 8 = reine Room-Engine weg. Konsequenz: Der Phase-8-Scope (SIMP-06)
  schrumpft um „das CalculationRepository/ICalculationRepository-Paar und die
  zugehörige DI-Verdrahtung" — der Phase-8-Plan muss das berücksichtigen und sich
  auf `AppDatabase`/DAO/Entity/Migrationen/Schemas/Room-Dependency beschränken.
- **D-04:** Nach D-02 ist der `providesSavedCalculationDao`-Provider in
  `AppModule` ohne Verbraucher (verwaist). Das ist akzeptiert — die App baut
  weiter sauber; der Provider wird erst in Phase 8 zusammen mit der Room-Engine
  entfernt. **Nicht** schon in Phase 7 anfassen (sonst verschwimmt die Grenze
  weiter).

### UI-Entfernung (Default — nicht einzeln besprochen)
- **D-05:** Die „Speichern"/„Verlauf"-Buttonzeile unter der Ergebniskarte
  (`CalculatorScreen.kt` `AnimatedVisibility(visible = isResultValid)`), das
  Inline-Namensfeld und der „Gespeichert ✓"-Snackbar werden ersatzlos entfernt.
  **Nichts** tritt an ihre Stelle — die Ergebniskarte ist der Abschluss des
  Screens. (Ein Reset/Neu-Button wäre eine neue Fähigkeit → siehe Deferred.)
- **D-06:** `HistoryBottomSheet` + `HistoryViewModel` (Verzeichnis
  `ui/history/`) und `DetailScreen` + `DetailViewModel` (Verzeichnis
  `ui/detail/`) werden komplett gelöscht. Mit `DetailScreen.kt` verschwindet
  automatisch der **einzige** Share-/Clipboard-Code (`ACTION_SEND`,
  `LocalClipboardManager`) → erfüllt SIMP-04 ohne separate Suche.

### Navigation (Default — nicht einzeln besprochen)
- **D-07:** Minimaler Single-Destination-`NavHost` bleibt erhalten
  (`startDestination = Screen.CALCULATOR`, nur das Calculator-Ziel). Entfernt
  werden: die `composable<DetailRoute>`-Registrierung, `DetailRoute`, der
  `onNavigateToDetail`-Parameter von `CalculatorScreen` und die `historyViewModel`
  -Verdrahtung. Navigation Compose als Dependency **bleibt** (entspricht
  Erfolgskriterium 2: „der Navigationsgraph kennt nur noch den Calculator").
  *Hinweis: Die App fällt damit faktisch auf einen Screen zurück; ein späteres
  vollständiges Entfernen von Navigation Compose wäre möglich, ist hier aber
  bewusst nicht Scope.*

### Tests (Default — nicht einzeln besprochen)
- **D-08:** `HistoryViewModelTest` und `DetailViewModelTest` werden komplett
  gelöscht. Aus `CalculatorViewModelTest` werden ausschließlich die
  Save-bezogenen Fälle entfernt; Calc-, Suche-, Preis- und Depot-Tests bleiben
  grün (Regressions-Nachweis für KEEP-01..03).

### Claude's Discretion
- Genaue Reihenfolge der Löschungen (UI zuerst vs. ViewModel zuerst) und ob das
  in einem oder mehreren Plänen/Commits passiert.
- Ob `CalculatorScreen` nach Entfernen des `onNavigateToDetail`-Parameters seine
  Default-Argument-Signatur behält oder vereinfacht wird.

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Phasen-/Anforderungs-Definition
- `.planning/ROADMAP.md` § „Phase 7: Feature-Rückbau (UI & Navigation)" — Goal +
  5 Success Criteria (maßgeblich für den Plan).
- `.planning/ROADMAP.md` § „Phase 8: Daten- & Room-Rückbau" — definiert die
  bewusst NACH Phase 7 verbleibende Room-Arbeit; D-03 verschiebt das
  Repository-Paar von hier nach Phase 7.
- `.planning/REQUIREMENTS.md` — SIMP-01..04 (Entfernen), KEEP-01..03 (Erhalt),
  „Out of Scope"-Tabelle (kein Export als Teilen-Ersatz, vollständiger Rückbau
  inkl. Dependency).

### Betroffener Code (Pfade siehe Code Insights)
- Keine externen ADRs/Specs vorhanden — Anforderungen sind in ROADMAP.md +
  REQUIREMENTS.md vollständig erfasst.

</canonical_refs>

<code_context>
## Existing Code Insights

### Zu entfernen (Löschen)
- `app/src/main/java/com/albuferax/ui/history/HistoryBottomSheet.kt`
- `app/src/main/java/com/albuferax/ui/history/HistoryViewModel.kt`
- `app/src/main/java/com/albuferax/ui/detail/DetailScreen.kt` — **einziger** Ort
  von `ACTION_SEND` + Clipboard (Zeilen ~48, 69, 81-91).
- `app/src/main/java/com/albuferax/ui/detail/DetailViewModel.kt`
- `app/src/main/java/com/albuferax/data/repository/ICalculationRepository.kt`
- `app/src/main/java/com/albuferax/data/repository/CalculationRepository.kt`
- `app/src/test/java/com/albuferax/ui/detail/DetailViewModelTest.kt`
- `app/src/test/.../ui/history/HistoryViewModelTest.kt` (sofern vorhanden)

### Zu ändern (Edit)
- `app/src/main/java/com/albuferax/ui/calculator/CalculatorScreen.kt` —
  Action-Button-Block (`:343-382`), `showHistory`-State (`:89`),
  `HistoryBottomSheet`-Block (`:386-393`), `onNavigateToDetail`-Param (`:82`),
  `historyViewModel`-Param (`:84`), Snackbar-`LaunchedEffect` (`:92-97`) +
  zugehörige Imports (`ui.history.*`).
- `app/src/main/java/com/albuferax/ui/calculator/CalculatorViewModel.kt` —
  Repository-Param + Save-Methoden entfernen (siehe D-01).
- `app/src/main/java/com/albuferax/ui/calculator/CalculatorUiState.kt` —
  `showSaveInput`/`saveNameInput`/`savedSnackbar` entfernen.
- `app/src/main/java/com/albuferax/MainActivity.kt` — `DetailRoute`,
  `composable<DetailRoute>`, `onNavigateToDetail`-Lambda entfernen; NavHost auf
  das Calculator-Ziel reduzieren.
- `app/src/main/java/com/albuferax/di/StrategyModule.kt` — `@Binds
  bindCalculationRepository` (`:26-28`) + zugehöriger Import entfernen.
- `app/src/test/.../ui/calculator/CalculatorViewModelTest.kt` — Save-Fälle raus.

### Bleibt unangetastet (Regressions-Gate KEEP-01..03)
- Suchfeld + Dropdown, Kurs/Stop/Depot-Felder, Preis-Status-Badge +
  Refresh-Button, Depot-Dropdown (`CalculatorScreen.kt:112-315`) und die
  zugehörige ViewModel-Logik (Suche/Quote/Refresh/Depot/Recalc/Prefs).
- `IUserPreferencesManager`/`UserPreferencesManager` (DataStore) — unverändert.
- `IQuoteRepository`/`QuoteRepository`, `NetworkModule`, `StrategyModule`-Reste
  (Strategy-Binding) — unverändert.

### Etablierte Muster
- MVVM: `StateFlow<UiState>` + `collectAsStateWithLifecycle()`, Hilt
  `@HiltViewModel`/`@Binds`/`@Provides`. Beibehalten.
- Hilt erlaubt verwaiste Provider (z.B. `providesSavedCalculationDao` nach D-04)
  ohne Build-Fehler — bewusst genutzt, um die Phasengrenze sauber zu halten.

</code_context>

<specifics>
## Specific Ideas

Saubere Phasengrenze ist dem Nutzer wichtig: „Repository-Abstraktion in Phase 7,
Room-Engine in Phase 8" — keine halben Maßnahmen (keine verwaisten
Repository-Klassen), aber auch nicht den Room-Rückbau vorziehen.

</specifics>

<deferred>
## Deferred Ideas

- **Reset-/Neu-Button** unter der Ergebniskarte (statt der entfernten
  Save/Verlauf-Zeile) — wäre eine neue Fähigkeit, nicht Teil des Rückbaus.
  Kandidat für einen späteren Milestone, falls gewünscht.
- **Navigation Compose vollständig entfernen** (manuelles Rendering von
  `CalculatorScreen` direkt in `MainActivity`, Dependency raus) — laut
  CLAUDE.md-Stack-Guidance für 1-Screen-Apps vertretbar, hier aber bewusst nicht
  Scope. Optionaler künftiger Aufräumschritt.

</deferred>

---

*Phase: 7-Feature-Rückbau (UI & Navigation)*
*Context gathered: 2026-06-02*
