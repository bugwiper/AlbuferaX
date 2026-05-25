# Feature Research

**Domain:** Android position-sizing / trading risk calculator app
**Researched:** 2026-05-25
**Confidence:** MEDIUM (domain knowledge + competitor analysis from web sources; no direct Play Store scraping available)

---

## Feature Landscape

### Table Stakes (Users Expect These)

Features users assume exist. Missing these = product feels incomplete.

| Feature | Why Expected | Complexity | Notes |
|---------|--------------|------------|-------|
| Core 4-input calculation | Every position-sizer must accept: entry price, stop-loss price, account size, risk % → output shares | LOW | Formula: `shares = (account × risk%) / (entry − stop)`. This IS the product. |
| Instant / live result | Result updates as user types — no "Calculate" button tap required | LOW | Users filling inputs quickly on mobile expect immediate feedback. Requiring a button tap feels clunky. |
| Derived outputs alongside share count | Alongside share count, show: risk amount in €/$, total position value, % of account used | LOW | Single output (just "shares") feels incomplete; traders always verify risk amount in absolute terms. |
| Input validation & error prevention | Prevent negative stop / entry inversions; show friendly error if stop ≥ entry | LOW | Without this the app silently produces negative or nonsensical share counts. Users lose trust immediately. |
| Persistent last-used settings | Account size and risk % remembered across app restarts, pre-filled on next launch | LOW | These change rarely; re-entering them every session is the #1 UX frustration in this category. |
| Named save / recall of calculations | User can name and save a complete calculation (symbol, all inputs, result) for later reference | MEDIUM | Traders regularly re-check their sizing before placing orders; they also share trade ideas with peers. |
| Calculation list (history view) | Scrollable list of all saved calculations, sortable or at least chronological | LOW | Required once saving exists — without list view, saves are unretrievable. |
| Delete saved calculations | Remove unwanted entries individually | LOW | Without delete, list fills with junk; users feel trapped. |
| Share via Android Share sheet | Export a calculation as formatted text to WhatsApp, Telegram, email, clipboard, etc. | LOW | Traders share setups with mentors, groups. Android Share API is standard and low-effort to implement. |
| Decimal input support | Entry / stop prices can be fractional (e.g., 42.35) | LOW | Stocks and ETFs trade in fractional prices — integer-only input breaks real-world use. |
| Landscape / portrait usability | App works correctly in both orientations without layout breaks | LOW | Android default — failing this signals poor quality. |

---

### Differentiators (Competitive Advantage)

Features that set the product apart. Not required, but valued.

| Feature | Value Proposition | Complexity | Notes |
|---------|-------------------|------------|-------|
| Risk/Reward display | Automatically compute and show R:R ratio if user optionally enters take-profit price | LOW | Traders evaluate trades by R:R; seeing "1:3" alongside position size makes the app a full trade-plan tool, not just a calculator. Very fast to add (one extra optional field + derived value). |
| Multiple risk methods | Offer both "% of account" and "fixed € amount" as risk input modes | LOW | Some traders set fixed-$ risk per trade rather than %. Toggling between modes without re-entering account size is valued. |
| Rounding options | Option to round calculated shares to nearest lot / whole share / no rounding | LOW | Fractional shares are unavailable on many European brokers; rounding down to whole shares is required for the position to be executable. |
| Total cost of position | Show `shares × entry price` = capital required | LOW | Traders need to know if their broker account can fund the position (may have less than full account value liquid). |
| Quick-edit / bump controls | ± buttons or swipe nudge for entry/stop to adjust in small increments and see result change | MEDIUM | Traders model scenarios by adjusting stop placement by a few cents — fast nudge UX beats re-typing. |
| Calculation detail view | Dedicated full-screen view of a saved calculation showing all inputs + all derived values | LOW | Needed for sharing (shared text should include full context). Also good for reviewing before executing. |
| Dark mode | AMOLED-friendly dark theme | LOW | Android 12 system theme support; traders often work in low-light (evening setups). Material You dynamic color already provides this path. |
| Extensible method architecture (internal) | Strategy pattern for calculation methods visible as "calculation type" picker | MEDIUM | Allows future methods (Forex pip-based, options delta sizing, Kelly criterion) to be added without rewriting UI. Valuable for user as the app grows. |
| Copy result to clipboard | One-tap copy of calculated share count (and optionally full summary) | LOW | Fast operator action — trader copies number, switches to broker app, pastes. |

---

### Anti-Features (Commonly Requested, Often Problematic)

Features that seem good but create problems.

| Feature | Why Requested | Why Problematic | Alternative |
|---------|---------------|-----------------|-------------|
| Real-time price fetching | "Why can't the app auto-fill the current price?" | Requires API key management, rate limits, internet dependency, and market-hours logic. Completely breaks offline use. The user already has their broker app open with the price — manual entry takes 3 seconds. | Manual entry with large, easy-to-tap number input field. Keep app offline-first. |
| Cloud sync / account system | "I want my calculations on multiple devices" | Adds auth, backend, privacy concerns, GDPR considerations, massive complexity increase. The user explicitly said local-only is sufficient. | Local Room DB. If export is needed, use Android's backup API or a simple JSON export/import in a future version. |
| Portfolio tracker / open positions | "Track my active trades and P&L" | Different product category. Conflates the calculator role (pre-trade planning) with portfolio management. Scope creep that bloats the UI. | Keep AlbuferaX as a pre-trade planner. If portfolio tracking is needed later, build it as a separate section with a clear navigation boundary. |
| Edit saved calculations | "I want to tweak a saved trade and re-save" | Mutable history creates confusion: "what did I actually plan vs. what did I change after?" Breaks the audit-trail value of a history list. | Load a saved calculation into the input form as a starting point for a *new* calculation. The original stays untouched. |
| Push notifications / price alerts | "Alert me when stock X hits my entry price" | Needs background services, battery impact, and real-time data feed. Disproportionate complexity for a calculator app. | Out of scope. Broker apps already do this. |
| Social / sharing feed | "Show me what other traders are sizing" | Privacy concerns, moderation, server costs. | Android Share to existing social channels (WhatsApp, Telegram) is sufficient. |
| In-app charting / technical analysis | "Show me the chart of the stock" | The user has a broker / charting app. Embedding charts duplicates existing tools and bloats scope massively. | Deep-link or "open in browser" button pointing to e.g. TradingView could be a lightweight v2 feature. |

---

## Feature Dependencies

```
[Persistent Settings (account size, risk %)]
    └──enables──> [Core Calculation]
                      └──enables──> [Named Save]
                                        └──enables──> [Calculation List]
                                                          ├──enables──> [Delete]
                                                          └──enables──> [Detail View]
                                                                            └──enables──> [Share via Android]

[Core Calculation]
    └──enhances──> [R:R Display] (requires optional take-profit input)
    └──enhances──> [Multiple Risk Methods] (same form, extra mode toggle)
    └──enhances──> [Rounding Options] (post-calc transform)
    └──enhances──> [Copy to Clipboard] (copies core result)

[Detail View] ──enhances──> [Share via Android]
    (share text is generated from detail view content)

[Extensible Architecture (internal)]
    └──enables──> [Future: Forex pip-based sizing]
    └──enables──> [Future: Kelly criterion method]
```

### Dependency Notes

- **Persistent Settings enables Core Calculation:** Without remembered account size / risk %, the user must re-enter on every launch — the core fast-workflow promise is broken.
- **Named Save requires Core Calculation:** Can't save what hasn't been calculated.
- **Calculation List requires Named Save:** Saving without a list is a black hole — data exists but is unretrievable.
- **Detail View enhances Share:** The share text format should mirror the detail view layout so users get consistent formatting everywhere.
- **Extensible Architecture is an internal constraint, not a user-visible feature:** Implement Strategy pattern for calculation methods from day one so adding Forex / Kelly later doesn't require rewiring the whole UI.

---

## MVP Definition

### Launch With (v1)

Minimum viable product — what's needed to replace the user's Excel workflow.

- [x] **Core 4-input calculation** — this is the entire reason the app exists
- [x] **Instant / live result with derived outputs** — share count + risk amount in € + total position value
- [x] **Persistent last-used settings** — account size and risk % pre-filled on every launch
- [x] **Input validation** — block nonsensical inputs (stop ≥ entry), friendly error messages
- [x] **Named save of calculations** — save with custom name (e.g., "AAPL breakout Jun-26")
- [x] **Calculation list** — scrollable history of saved calculations
- [x] **Delete saved calculations** — clean up the list
- [x] **Share via Android Share sheet** — formatted text to WhatsApp / email / clipboard
- [x] **Rounding to whole shares** — needed for most European brokers (no fractional shares)

### Add After Validation (v1.x)

Features to add once core workflow is validated with real trading sessions.

- [ ] **R:R ratio display** — add optional take-profit field; show R:R alongside result. Trigger: user feedback that they want to evaluate trade quality in-app.
- [ ] **Fixed-€ risk mode** — risk input toggle between "% of account" and "fixed amount". Trigger: user switches between strategies or trades accounts with fixed per-trade limits.
- [ ] **Copy result to clipboard** — one-tap copy of share count. Trigger: friction report when switching to broker app.
- [ ] **Dark mode** — system theme follow. Trigger: first evening use session.

### Future Consideration (v2+)

Features to defer until product-market fit is established.

- [ ] **Quick-edit ± nudge controls** — bump entry/stop in small increments. Why defer: requires custom touch widget; validate core workflow first.
- [ ] **Additional calculation methods (Forex pip-based, Kelly)** — architectural groundwork laid in v1, UI surfaced later. Why defer: the user's current need is pure stock sizing; expanding scope pre-launch risks feature bloat.
- [ ] **JSON export/import** — portable backup of saved calculations. Why defer: single-device use is sufficient for now per explicit project constraints.
- [ ] **Home screen widget** — quick-entry widget for account balance / risk. Why defer: complex Android widget development; validate that the app is used frequently enough to warrant it.

---

## Feature Prioritization Matrix

| Feature | User Value | Implementation Cost | Priority |
|---------|------------|---------------------|----------|
| Core 4-input calculation | HIGH | LOW | P1 |
| Instant live result | HIGH | LOW | P1 |
| Derived outputs (risk €, position value) | HIGH | LOW | P1 |
| Persistent last-used settings | HIGH | LOW | P1 |
| Input validation | HIGH | LOW | P1 |
| Named save | HIGH | MEDIUM | P1 |
| Calculation list | HIGH | LOW | P1 |
| Delete saved calculation | MEDIUM | LOW | P1 |
| Share via Android Share sheet | HIGH | LOW | P1 |
| Rounding to whole shares | HIGH | LOW | P1 |
| R:R ratio display | MEDIUM | LOW | P2 |
| Fixed-€ risk mode | MEDIUM | LOW | P2 |
| Copy to clipboard | MEDIUM | LOW | P2 |
| Dark mode (Material You) | MEDIUM | LOW | P2 |
| Quick-edit ± nudge controls | LOW | MEDIUM | P3 |
| Additional calc methods (Forex/Kelly) | LOW | HIGH | P3 |
| JSON export/import | LOW | MEDIUM | P3 |
| Home screen widget | LOW | HIGH | P3 |

**Priority key:**
- P1: Must have for launch (replaces Excel, complete core workflow)
- P2: Should have, add when core is validated
- P3: Nice to have, future consideration

---

## Competitor Feature Analysis

*Note: Direct Play Store scraping was unavailable during research. Analysis based on known apps in category (MEDIUM confidence).*

| Feature | Typical competitor apps (e.g., "Stock Position Size Calculator", Myfxbook mobile) | AlbuferaX Approach |
|---------|---|---|
| Core position sizing | Present in all; usually requires "Calculate" button tap | Live calculation (no tap needed) — faster UX |
| Saving calculations | Most lack it or bury it | First-class feature: named saves + list + share |
| R:R display | Present in ~50% of apps | Optional field in v1.x |
| Multiple asset types (Forex/stocks/crypto) | Many apps cram all into one complex form | Start with stocks only; extendable via strategy pattern |
| Share output | Rare or clipboard-only | Full Android Share sheet with formatted text |
| Dark mode | Inconsistent support | Material You system theme follow |
| Offline-first | Most web-based calculators require connectivity | Fully offline, no internet required |
| UX speed | Most require 5+ taps to reach the calculator | Single-screen focus, inputs pre-filled — 2-3 taps to result |

---

## Sources

- **Myfxbook Position Size Calculator** (https://www.myfxbook.com/forex-calculators/position-size) — verified inputs/outputs standard in the domain: account size, risk %, stop-loss → lot/share size. Also reveals full calculator ecosystem (pip calc, R:R, drawdown, compounding) — informing v2 roadmap.
- **Investopedia: Risk Management Techniques for Active Traders** (https://www.investopedia.com/articles/trading/09/risk-management.asp) — confirms 1% rule as de-facto standard, R:R calculation as standard planning step, stop-loss as core concept. HIGH confidence on domain fundamentals.
- **AlbuferaX PROJECT.md** — explicit user requirements and out-of-scope decisions directly inform anti-feature list (cloud sync, broker integration, editing saves, iOS).
- Domain training knowledge on Play Store position-sizing apps (MEDIUM confidence — training data ~12 months stale, used for competitor feature analysis only).

---
*Feature research for: Android position-sizing / trading risk calculator*
*Researched: 2026-05-25*
