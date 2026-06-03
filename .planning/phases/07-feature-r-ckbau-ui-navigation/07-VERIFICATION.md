---
phase: 07-feature-r-ckbau-ui-navigation
verified: 2026-06-02T17:30:00Z
status: human_needed
score: 11/11 must-haves verified
overrides_applied: 0
human_verification:
  - test: "App auf Gerät oder Emulator starten und Calculator-Kern prüfen: Kurs/Stop/Depotgröße/Depotrisiko eingeben, Live-Ergebnis (Anzahl Anteile, Risikobetrag, Positionswert) beobachten"
    expected: "Berechnung erscheint live in der Ergebniskarte; kein Absturz; kein 'Speichern'- oder 'Verlauf'-Button sichtbar"
    why_human: "Compose-Rendering und Hilt-DI-Verdrahtung sind zur Laufzeit zu prüfen; Grep kann keinen Laufzeitfehler durch verwaisten providesSavedCalculationDao-Provider ausschließen"
  - test: "Wertpapiersuche im Calculator testen: Symbol eingeben, Treffer auswählen, Preis-Status-Badge beobachten, Refresh-Button anklicken"
    expected: "Dropdown öffnet sich mit Suchergebnissen; Auswahl übernimmt Kurs; Badge zeigt 'Synchronisiert'; Refresh-Button aktualisiert den Kurs (KEEP-02)"
    why_human: "Netzwerkverhalten und Compose-Animationen (AnimatedVisibility) sind nur zur Laufzeit überprüfbar"
  - test: "Depot-Dropdown testen: Konservativ/Spekulativ/Hohes Risiko/Freie Eingabe auswählen"
    expected: "Depotrisiko-Feld wird bei Presets gesperrt und mit dem Preset-Wert befüllt; Freie Eingabe entsperrt das Feld; Werte überleben App-Neustart (KEEP-03)"
    why_human: "DataStore-Persistenz und UI-Sperr-/Freischaltlogik müssen auf einem echten Gerät oder Emulator verifiziert werden"
---

# Phase 07: Feature-Rückbau (UI & Navigation) — Verification Report

**Phase Goal:** Remove the Save/History/Share UI features and simplify navigation to a single Calculator screen, then decouple CalculatorViewModel from persistence.
**Verified:** 2026-06-02T17:30:00Z
**Status:** human_needed
**Re-verification:** No — initial verification

---

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | Im Calculator gibt es keinen Speichern- und keinen Verlauf-Button mehr (SIMP-01 UI, SIMP-02) | VERIFIED | `CalculatorScreen.kt` enthält weder "Speichern" noch "Verlauf" als Text; keine `AnimatedVisibility`-Buttonzeile; grep liefert null Treffer |
| 2 | Es gibt keine Navigation zu History- oder Detail-Screen; NavGraph kennt nur Calculator (SIMP-02, SIMP-03) | VERIFIED | `MainActivity.kt` hat exakt ein `composable(Screen.CALCULATOR)` mit `CalculatorScreen()` ohne Argumente; kein `DetailRoute`, kein `composable<`, kein `toRoute` |
| 3 | Kein ACTION_SEND-Intent und kein Clipboard-Code im Projekt (SIMP-04) | VERIFIED | `grep -r "ACTION_SEND" app/src` → 0 Treffer; `grep -r "LocalClipboardManager" app/src` → 0 Treffer; `ui/detail/` vollständig gelöscht |
| 4 | CalculatorViewModel injiziert nur noch strategy, prefsManager, quoteRepository (D-01) | VERIFIED | Konstruktor Zeile 31–35: exakt 3 Parameter; keine `ICalculationRepository`-Referenz; keine Save-Methoden |
| 5 | ICalculationRepository und CalculationRepository existieren nicht mehr (D-02) | VERIFIED | `data/repository/`-Verzeichnis fehlt vollständig; Direktsuche in `app/src/main` → 0 Treffer |
| 6 | CalculatorViewModelSaveTest.kt existiert nicht mehr (D-08) | VERIFIED | `app/src/test/java/com/albuferax/ui/calculator/` enthält nur `CalculatorViewModelTest.kt` |
| 7 | Suchfeld, Preis-Status-Badge, Refresh-Button und Depot-Dropdown im Calculator unverändert vorhanden (KEEP-01, KEEP-02, KEEP-03) | VERIFIED | `CalculatorScreen.kt`: `ExposedDropdownMenuBox` (Z. 226), `SuggestionChip` (Z. 182), `onRefreshClicked` (Z. 193), `onSearchQueryChanged` (Z. 96, 112), `onDepotProfileSelected` (Z. 252) |
| 8 | ResultRow und drei Ergebniszeilen (Anzahl Anteile, Risikobetrag, Positionswert) erhalten (KEEP-01) | VERIFIED | `CalculatorScreen.kt` Z. 313–315 und private `ResultRow` Z. 327–337 |
| 9 | CalculatorViewModelTest.kt KEEP-Tests erhalten; 3-Arg-Konstruktor (KEEP-01..03) | VERIFIED | Z. 52: `CalculatorViewModel(strategy, fakePrefsManager, fakeQuoteRepository)`; Tests "happy path", "selecting Konservativ", Depot-Profil-Tests alle vorhanden; kein `fakeRepository`, kein `SavedCalculationEntity` |
| 10 | StrategyModule ohne bindCalculationRepository; Strategy- und Prefs-Binding erhalten (D-02) | VERIFIED | `StrategyModule.kt` enthält nur `bindCalculationStrategy` und `bindUserPreferencesManager`; kein Repository-Binding |
| 11 | AppModule enthält providesSavedCalculationDao und provideAppDatabase mit addMigrations (D-04) | VERIFIED | `AppModule.kt` Z. 20–33: `provideAppDatabase` mit `addMigrations(MIGRATION_1_2, MIGRATION_2_3)` und `providesSavedCalculationDao` unverändert vorhanden |

**Score: 11/11 Truths verified**

---

### Deferred Items

Keine — alle durch Phase 7 adressierten Must-Haves sind erfüllt. SIMP-05, SIMP-06, KEEP-04 sind explizit Phase 8 zugewiesen (in REQUIREMENTS.md Traceability-Tabelle so dokumentiert).

---

### Required Artifacts

| Artifact | Expected | Status | Details |
|----------|----------|--------|---------|
| `app/src/main/java/com/albuferax/ui/calculator/CalculatorScreen.kt` | Calculator-only Screen ohne Save/History-Kopplung; mit ExposedDropdownMenuBox | VERIFIED | 338 Zeilen; alle Save-Elemente entfernt; KEEP-Block vollständig erhalten |
| `app/src/main/java/com/albuferax/MainActivity.kt` | Single-Destination NavHost; nur Calculator-Ziel | VERIFIED | 35 Zeilen; exakt ein composable-Block |
| `app/src/main/java/com/albuferax/ui/calculator/CalculatorViewModel.kt` | 3-Arg-Konstruktor; ohne Save-Methoden; KEEP-Logik erhalten | VERIFIED | 216 Zeilen; `onDepotProfileSelected`, `onSearchQueryChanged`, `onRefreshClicked`, `recalculate`, `persistPrefs` vorhanden |
| `app/src/main/java/com/albuferax/ui/calculator/CalculatorUiState.kt` | Ohne showSaveInput/saveNameInput/savedSnackbar; KEEP-Felder erhalten | VERIFIED | 24 Zeilen; alle KEEP-Felder vorhanden |
| `app/src/main/java/com/albuferax/di/StrategyModule.kt` | Ohne bindCalculationRepository; bindCalculationStrategy + bindUserPreferencesManager erhalten | VERIFIED | 24 Zeilen; nur 2 Bindings |
| `app/src/main/java/com/albuferax/di/AppModule.kt` | providesSavedCalculationDao + provideAppDatabase + addMigrations unverändert (D-04) | VERIFIED | Alle 3 Migrations-Provider vorhanden |
| `app/src/test/java/com/albuferax/ui/calculator/CalculatorViewModelTest.kt` | 3-Arg-Konstruktor; KEEP-Tests; FakeUserPreferencesManager + FakeCalcQuoteRepository | VERIFIED | 331 Zeilen; 12 Tests; alle KEEP-Tests erhalten |
| `app/src/main/java/com/albuferax/ui/history/` (FEHLT) | Muss nicht existieren (SIMP-02) | VERIFIED ABSENT | Verzeichnis existiert nicht; `ui/` enthält nur `calculator/` und `theme/` |
| `app/src/main/java/com/albuferax/ui/detail/` (FEHLT) | Muss nicht existieren (SIMP-03) | VERIFIED ABSENT | Verzeichnis existiert nicht |
| `app/src/main/java/com/albuferax/data/repository/` (FEHLT) | Muss nicht existieren (D-02) | VERIFIED ABSENT | Verzeichnis existiert nicht |
| `app/src/test/java/com/albuferax/ui/calculator/CalculatorViewModelSaveTest.kt` (FEHLT) | Muss nicht existieren (D-08) | VERIFIED ABSENT | Datei existiert nicht |

---

### Key Link Verification

| From | To | Via | Status | Details |
|------|----|-----|--------|---------|
| `MainActivity.kt` | `CalculatorScreen` | `composable(Screen.CALCULATOR) { CalculatorScreen() }` | WIRED | Z. 28–30: exakter Aufruf ohne Argumente bestätigt |
| `CalculatorViewModel` | `IUserPreferencesManager + IQuoteRepository + CalculationStrategy` | `@Inject constructor(strategy, prefsManager, quoteRepository)` | WIRED | Z. 31–35: Konstruktor mit genau 3 Parametern; Hilt versorgt alle drei |
| `StrategyModule` | `CalculationStrategy + IUserPreferencesManager` | `@Binds bindCalculationStrategy` + `@Binds bindUserPreferencesManager` | WIRED | Beide Bindings vorhanden; kein Repository-Binding |
| `AppModule` | `SavedCalculationDao + AppDatabase` | `@Provides providesSavedCalculationDao` | WIRED (verwaist, D-04) | Provider existiert; kein Verbraucher in Phase 7 — beabsichtigt bis Phase 8 |

---

### Data-Flow Trace (Level 4)

| Artifact | Data Variable | Source | Produces Real Data | Status |
|----------|---------------|--------|--------------------|--------|
| `CalculatorScreen.kt` | `uiState` (via `collectAsStateWithLifecycle`) | `CalculatorViewModel._uiState` (MutableStateFlow) | Ja — DataStore-Prefill im `init`-Block; recalculate() per Eingabe-Handler | FLOWING |
| `CalculatorViewModel` | `depotGroesse`, `depotRisiko`, `depotProfile` | `prefsManager.prefsFlow.first()` im `init` | Ja — DataStore liefert gespeicherte Werte | FLOWING |
| `CalculatorViewModel` | `searchResults` | `quoteRepository.searchSymbol(query)` via Coroutine | Ja — echter API-Aufruf (Netzwerk) | FLOWING |
| `CalculatorViewModelTest.kt` | `uiState` in Tests | `FakeUserPreferencesManager` / `FakeCalcQuoteRepository` | Ja — kontrollierte Test-Fake-Daten, kein Stub | FLOWING |

---

### Behavioral Spot-Checks

Step 7b: SKIPPED — Gradle kann in dieser Sandbox-Umgebung nicht ausgeführt werden (Memory-Constraint, dokumentiert in Projekt-Memory). Kein `kotlinc`-Build-Nachweis möglich. Kotlin-Unit-Tests (`./gradlew testDebugUnitTest`) sind als sekundäre Verifikation in Android Studio zu laufen (KEEP-01..03 Regressions-Nachweis).

---

### Probe Execution

Step 7c: SKIPPED — Keine `scripts/*/tests/probe-*.sh`-Dateien im Projekt gefunden. Keine Probes deklariert.

---

### Requirements Coverage

| Requirement | Source Plan | Beschreibung | Status | Evidence |
|-------------|-------------|--------------|--------|----------|
| SIMP-01 | 07-01, 07-02 | Speichern-Button und Speicher-Logik entfernt | SATISFIED | Keine Save-Methoden in ViewModel; kein "Speichern"-Text in Screen |
| SIMP-02 | 07-01 | Verlauf-Button und History-Screen entfernt | SATISFIED | `ui/history/` gelöscht; kein "Verlauf"-Text in Screen |
| SIMP-03 | 07-01 | Detail-Screen vollständig entfernt | SATISFIED | `ui/detail/` gelöscht; NavHost hat nur Calculator-Ziel |
| SIMP-04 | 07-01 | ACTION_SEND und Clipboard-Funktion entfernt | SATISFIED | 0 Treffer für `ACTION_SEND` + `LocalClipboardManager` in `app/src` |
| KEEP-01 | 07-01, 07-02 | Calculator-Kern voll funktionsfähig (Berechnung, Validierung, Ergebniskarte) | SATISFIED (Code) / NEEDS HUMAN (Runtime) | ResultRow + Ergebniszeilen im Screen; recalculate() im ViewModel; KEEP-Tests in Testdatei |
| KEEP-02 | 07-01, 07-02 | Wertpapiersuche, Kursübernahme, Preis-Status, Refresh-Button erhalten | SATISFIED (Code) / NEEDS HUMAN (Runtime) | SuggestionChip, onRefreshClicked, onSearchQueryChanged im Screen und ViewModel vorhanden |
| KEEP-03 | 07-01, 07-02 | Depot-Dropdown mit Presets und Freie Eingabe erhalten | SATISFIED (Code) / NEEDS HUMAN (Runtime) | ExposedDropdownMenuBox, onDepotProfileSelected; depotProfile-/isRisikoLocked-Logik im ViewModel |

**Nicht in Phase 7 abgedeckt (korrekt):**
| Requirement | Phase | Begründung |
|-------------|-------|-----------|
| SIMP-05 | Phase 8 | Symbol-/Depot-Art-Persistenz pro Berechnung entfällt erst mit Room-Rückbau |
| SIMP-06 | Phase 8 | Room-Datenbank-Entfernung ist explizit Phase 8 |
| KEEP-04 | Phase 8 | DataStore-Prefill-Verifikation nach Room-Rückbau |

---

### Anti-Patterns Found

| File | Line | Pattern | Severity | Impact |
|------|------|---------|----------|--------|
| `AppModule.kt` | 32–33 | `providesSavedCalculationDao` ohne Verbraucher (verwaister Provider) | Info | Beabsichtigt per D-04; Hilt erlaubt verwaiste `@Provides`-Provider ohne Build-Fehler; Phase 8 entfernt ihn |

Keine `TBD`, `FIXME`, `XXX`-Marker in den modifizierten Dateien gefunden. Keine Stub-Rückgaben in produktivem Code.

---

### Human Verification Required

#### 1. Calculator-Kern: Live-Berechnung und Kein-Speichern-UI

**Test:** App auf Gerät oder Emulator starten. Kurs, Stop, Depotgröße und Depotrisiko eingeben.
**Expected:** Ergebniskarte zeigt Anzahl Anteile, Risikobetrag und Positionswert live. Kein "Speichern"- oder "Verlauf"-Button sichtbar. Kein Absturz durch den verwaisten `providesSavedCalculationDao`-Provider (D-04).
**Why human:** Compose-Rendering und Hilt-DI-Laufzeitverdrahtung sind nicht statisch prüfbar; insbesondere der D-04-verwaiste Provider könnte je nach Hilt-Version einen Laufzeit-Fehler auslösen, obwohl der Build erfolgreich wäre.

#### 2. Wertpapiersuche und Preis-Status (KEEP-02)

**Test:** Im Calculator ein Ticker-Symbol eingeben (z.B. "AAPL"), aus dem Dropdown auswählen, dann den Refresh-Button anklicken.
**Expected:** Suchergebnisse erscheinen im Dropdown; Auswahl übernimmt den Kurs ins Kurs-Feld; `SuggestionChip` wechselt auf "Synchronisiert · HH:MM"; Refresh-Button aktualisiert den Kurs erneut.
**Why human:** Netzwerkverhalten, Compose-`AnimatedVisibility` und die `PriceStatus`-Zustandsmachine sind nur zur Laufzeit mit echter Netzwerkverbindung verifizierbar.

#### 3. Depot-Dropdown mit Preset-Sperr-Logik (KEEP-03)

**Test:** Depot-Dropdown öffnen; Konservativ, Hohes Risiko und Freie Eingabe nacheinander auswählen; App neu starten und letzten Zustand prüfen.
**Expected:** Presets sperren das Depotrisiko-Feld und setzen den Preset-Wert (Konservativ=2%, Hohes Risiko=0,5%); Freie Eingabe entsperrt das Feld; nach Neustart ist das zuletzt gewählte Profil vorausgewählt (DataStore-Prefill).
**Why human:** DataStore-Persistenz und `isRisikoLocked`-UI-Sperr-Verhalten sind Laufzeit-abhängig.

---

### Gaps Summary

Keine Gaps — alle 11 Must-Haves sind im Code verifiziert. Human Verification ist ausschließlich für Laufzeit-Verhalten (Compose-Rendering, Netzwerk, DataStore) erforderlich, nicht für Codebase-Defekte.

---

## Anhang: Commit-Verifikation

| Commit | Beschreibung | Status |
|--------|-------------|--------|
| `1708f00` | feat(07-01): History/Detail UI-Schicht und Test löschen | Vorhanden in git log |
| `9ab9158` | feat(07-01): CalculatorScreen von History/Save entkoppeln | Vorhanden |
| `458f733` | feat(07-01): NavHost auf Calculator-Ziel reduzieren | Vorhanden |
| `c85802f` | feat(07-02): CalculatorViewModel + UiState entkoppeln | Vorhanden |
| `fbb52fd` | feat(07-02): Repository-Abstraktion + @Binds löschen | Vorhanden |
| `7cd06b6` | feat(07-02): Tote Save-Tests entfernen, KEEP-Tests anpassen | Vorhanden |

---

_Verified: 2026-06-02T17:30:00Z_
_Verifier: Claude (gsd-verifier)_
