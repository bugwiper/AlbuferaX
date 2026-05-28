# Phase 5: Quote in History & Inline Edit - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-05-28
**Phase:** 05-quote-history-edit
**Areas discussed:** Inline Edit Mode, Save & Confirm Flow, Price Refresh UX, Symbol & Price Status Display

---

## Inline Edit Mode

| Option | Description | Selected |
|--------|-------------|----------|
| Always editable (Recommended) | Fields render as OutlinedTextFields from the start — user taps and types immediately. Live recalculation. | ✓ |
| Read-only → Edit toggle | Screen starts static; pencil / 'Bearbeiten' button switches fields to OutlinedTextFields. | |
| Per-field tap to edit | Each DetailRow individually tappable to become an OutlinedTextField. | |

**User's choice:** Always editable

**Follow-up — which fields:**

| Option | Description | Selected |
|--------|-------------|----------|
| Name + Stop + Depot + Risiko editable | Kurs read-only, refreshed via API only. | |
| All fields including Kurs | All five fields (Name, Kurs, Stop, Depotgröße, Depotrisiko) editable. | ✓ |
| Agent decides | — | |

**User's choice:** All fields including Kurs — including Kurs manual edit switches price status to Manuell and clears linked symbol.

---

## Save & Confirm Flow

| Option | Description | Selected |
|--------|-------------|----------|
| Explicit Speichern button (Recommended) | User taps "Speichern" to persist. No accidental saves. Consistent with Phase 3. | ✓ |
| Auto-save on change | Every keystroke debounced and auto-saved. Risk: partial input saved mid-edit. | |
| Save on back-navigate | Changes persisted when user navigates back. Risk of data loss on kill. | |

**User's choice:** Explicit Speichern button

**Follow-up — live recalculation:**

| Option | Description | Selected |
|--------|-------------|----------|
| Live recalculation in UI (Recommended) | Results update instantly while typing; saved when Speichern tapped. | ✓ |
| Recalculate only on save | Results only update after tapping Speichern. | |

**User's choice:** Live recalculation in UI

---

## Price Refresh UX

| Option | Description | Selected |
|--------|-------------|----------|
| Button in Eingaben card (Recommended) | 'Kurs aktualisieren' inside Eingaben card, visible only when symbol linked. | ✓ |
| TopAppBar action | Refresh in TopAppBar actions row alongside Teilen/Kopieren. | |
| Agent decides placement | — | |

**User's choice:** Button in Eingaben card

**Notes:** Loading feedback and button style left to agent discretion.

---

## Symbol & Price Status Display

| Option | Description | Selected |
|--------|-------------|----------|
| Same badge as calculator screen (Recommended) | Reuse Phase 4 Manuell/Synchronisiert/Veraltet badge component exactly. | ✓ |
| Plain text in Eingaben card | Symbol + timestamp as DetailRow text, no colored badge. | |
| Agent decides | — | |

**User's choice:** Same badge as calculator screen

**Follow-up — visibility for old calculations:**

| Option | Description | Selected |
|--------|-------------|----------|
| Symbol row only when linked (Recommended) | Badge and symbol row shown only when entity.symbol != null. | ✓ |
| Always show with placeholder | Show '-' or 'kein Symbol' when no symbol linked. | |

**User's choice:** Symbol row only when linked

---

## Agent's Discretion

- Loading/disabled state for "Kurs aktualisieren" during fetch
- Exact button widget type for refresh button (text vs icon+text)
- "Speichern" widget placement (bottom button vs FAB)
- Keyboard type per field
- Error feedback on failed price refresh
- Room update strategy (update() vs insert-replace)

## Deferred Ideas

None mentioned during discussion.
