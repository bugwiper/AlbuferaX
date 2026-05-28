# Phase 4: Stock Search & Live Price - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-05-28
**Phase:** 04-stock-search-live-price
**Areas discussed:** Search entry point, Search results UI

---

## Search entry point

| Option | Description | Selected |
|--------|-------------|----------|
| Icon in Kurs field → overlay | Search icon suffix in Kurs OutlinedTextField; tapping opens overlay | |
| Dedicated search field above Kurs | Standalone OutlinedTextField above Kurs, always visible | ✓ |
| Kurs field doubles as search | Non-numeric input triggers search mode in Kurs field | |

**User's choice:** Dedicated search field above Kurs

---

### Follow-up: What does the search field show after selection?

| Option | Description | Selected |
|--------|-------------|----------|
| Persistent field, shows selected symbol | Field stays, shows selected symbol/name as read-only display | ✓ |
| X button to clear linked symbol | Clear action removes symbol, reverts to search mode | (folded into chosen option) |
| Search field clears, no symbol label | Field clears after selection; status badge is only hint | |

**User's choice:** Persistent field showing selected symbol (X/clear action implicit)

---

## Search results UI

| Option | Description | Selected |
|--------|-------------|----------|
| Dropdown below search field | Results appear directly below field as user types; no screen transition | ✓ |
| Full-screen search overlay | Full screen with search bar at top; requires transition | |
| Bottom sheet (like History) | ModalBottomSheet, consistent with history pattern | |

**User's choice:** Dropdown below search field

---

### Follow-up: Info per result row

| Option | Description | Selected |
|--------|-------------|----------|
| Symbol + Name + Exchange | Three fields, exactly per QUOTE-01 | |
| Symbol + Name + Exchange + Type | Four fields; prevents stock/ETF confusion | ✓ |
| Symbol + Name only | Two fields; simpler but loses exchange disambiguation | |

**User's choice:** Symbol + Name + Exchange + Type

---

## Agent's Discretion

- Price status badge placement and color coding (Manuell / Synchronisiert / Veraltet)
- Refresh button widget type (text vs icon) and exact placement
- Search debounce delay and minimum query length
- Empty-state and error-state handling for dropdown
- HTTP client library choice (Retrofit+OkHttp vs Ktor)
- Room migration approach for new columns

## Deferred Ideas

- Price status badge and refresh button could be locked in a future context revision
- Symbol persistence in saved calculations → Phase 5
- Price refresh from detail view → Phase 5
- Inline editing of saved calculation fields → Phase 5
