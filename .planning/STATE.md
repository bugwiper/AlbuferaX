---
gsd_state_version: 1.0
milestone: v2.0
milestone_name: Live-Kurse & Wertpapiersuche
status: planning
last_updated: "2026-05-28T00:00:00.000Z"
progress:
  total_phases: 2
  completed_phases: 0
  total_plans: 0
  completed_plans: 0
---

# STATE: AlbuferaX

**Last updated:** 2026-05-28
**Milestone:** v2 — Live-Kurse & Wertpapiersuche

---

## Project Reference

**Core value:** Blitzschnelle Positionsgrößenberechnung auf dem Smartphone — schneller und bequemer als Excel, direkt beim Trading nutzbar.

**Current focus:** Phase 4 — Stock Search & Live Price (not yet planned)

---

## Current Position

Phase: 4 — Pending planning
Plan: None yet

## Next Steps

Run `/gsd-plan-phase 4` to plan Phase 4: Stock Search & Live Price

## Performance Metrics

| Metric | Value |
|--------|-------|
| Phases complete | 0 / 2 |
| Requirements mapped | 7 / 7 |
| Plans complete | 0 / TBD |

---

## Accumulated Context

### Key Decisions

| Decision | Rationale |
|----------|-----------|
| Android-only, Kotlin + Jetpack Compose | User has Android Studio, wants direct sideload testing |
| minSdk 31 (Android 12+) | Modern APIs, user has current device |
| Local-only persistence (Room + DataStore) | No sync needed; avoids all backend complexity |
| Coarse granularity → 2 phases (v2) | Clear split: API layer (Phase 4) vs. History integration + Edit (Phase 5) |
| Yahoo Finance unofficial API (no key) | leeway.tech requires paid subscription; Yahoo covers search + quotes globally with no registration |
| Stale threshold: 15 minutes | Standard for intraday trading; balances freshness vs. API call frequency |
| Stooq as fallback for price quotes | Yahoo /v8/chart endpoint most reliable; Stooq CSV as backup if Yahoo returns non-2xx |
| Symbol stored with saved calculation | Enables future price refresh without re-searching |
| Price field always editable | User may want to "play" with values; manual edit switches status to Manuell |

### Critical Pitfalls to Remember

- **KSP version must match Kotlin version exactly** (`2.3.21-1.0.31` ↔ `2.3.21`)
- **Room always on background thread** — use `suspend` DAOs or `Flow<List<>>`, never `runBlocking`
- **Decimal locale** — replace `text.toDouble()` with `text.replace(',', '.').toDoubleOrNull()` everywhere
- **Division-by-zero** — `price > stop` must be validated; model result as `sealed class CalculationResult`
- **Share intent crash** — always wrap in `Intent.createChooser()` + catch `ActivityNotFoundException`
- **Yahoo Finance User-Agent** — must send `User-Agent: Mozilla/5.0` header or some endpoints return 403
- **Yahoo v7/quote endpoint requires auth** — use `/v8/finance/chart/{symbol}` instead
- **Yahoo ToS** — unofficial API; no SLA; app is private/sideloaded so practical risk is low, but not for commercial redistribution
- **Network on main thread** — all API calls must be in `viewModelScope` with `Dispatchers.IO`; enforce `StrictMode` in debug builds
- **`fallbackToDestructiveMigration()` dev-only** — must add a Room Migration when adding `symbol` and `priceTimestamp` columns to the `Calculation` entity

### Todos

None.

### Blockers

None.

---

## Session Continuity

Next action: `/gsd-plan-phase 4`

**Resume instructions:** Milestone v2 freshly started. Phase 4 (Stock Search & Live Price) needs planning. Uses Yahoo Finance unofficial API — no registration. Key endpoints: search `https://query1.finance.yahoo.com/v1/finance/search?q={q}`, quote `https://query1.finance.yahoo.com/v8/finance/chart/{symbol}?interval=1d&range=1d`. Must set `User-Agent: Mozilla/5.0`. Stale threshold = 15 minutes. Phase 5 handles symbol persistence in saved calculations, price-refresh from detail view, and inline editing of calculation fields.

## Milestone History

| Milestone | Status | Phases | Completed |
|-----------|--------|--------|-----------|
| v1 | Complete | 3 (Foundation, Calculator, Save+Share) | 2026-05-27 |
| v2 | In Progress | 4 (Stock Search), 5 (History+Edit) | — |
