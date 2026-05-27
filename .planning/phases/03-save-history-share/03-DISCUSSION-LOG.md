# Phase 3: Save, History & Share - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-05-27
**Phase:** 03-save-history-share
**Areas discussed:** Save trigger, History list entries

---

## Save Trigger

| Option | Description | Selected |
|--------|-------------|----------|
| FAB on calculator screen | Floating action button, only active when result valid, prominent one-thumb reach | |
| Button below result card | "Speichern" button added below result card, only shown/enabled when result valid | ✓ |
| TopAppBar save icon | Icon in TopAppBar, compact but less discoverable | |

**User's choice:** Button below result card

---

| Option | Description | Selected |
|--------|-------------|----------|
| AlertDialog with name field | Material3 AlertDialog with pre-focused TextField, standard dialog pattern | |
| Inline name input below button | TextField appears inline below the button in the content flow, no dialog overlay | ✓ |

**User's choice:** Inline name input below button

---

| Option | Description | Selected |
|--------|-------------|----------|
| Confirm + stay on calculator | Snackbar "Gespeichert", input disappears, user stays on calculator screen | ✓ |
| Confirm + navigate to history | Navigate to history list after saving | |

**User's choice:** Confirm + stay on calculator

---

## History List Entries

| Option | Description | Selected |
|--------|-------------|----------|
| Name + date only | Name bold on left, date on right. Clean, compact. | ✓ |
| Name + shares + date | Adds share count ("42 Anteile") for at-a-glance result | |
| Name + key inputs + date | Name, Kurs + Stop abbreviated, share count, date | |

**User's choice:** Name + date only

---

| Option | Description | Selected |
|--------|-------------|----------|
| Separate full screen | Dedicated NavGraph destination, TopAppBar back arrow | |
| Bottom sheet over calculator | ModalBottomSheet slides up over calculator, no navigation change | ✓ |

**User's choice:** Bottom sheet over calculator

---

| Option | Description | Selected |
|--------|-------------|----------|
| Icon in calculator TopAppBar | History icon button in TopAppBar | |
| Text button below result card | Text button below result card, alongside "Speichern" | ✓ |

**User's choice:** Text button below result card ("Verlauf" or similar)

---

| Option | Description | Selected |
|--------|-------------|----------|
| Detail = full screen | Full NavGraph destination for detail, back arrow returns to calculator | ✓ |
| Detail = expanded row in sheet | Row expands inline within the bottom sheet | |

**User's choice:** Detail = full screen

---

## the agent's Discretion

- Share text format (German labels, all inputs + results, exact wording/structure)
- Delete UX (swipe-to-delete vs button + confirmation dialog)
- Empty state for history
- History row date format
- Exact button layout below result card (side by side vs stacked)
- Keyboard type and max length for save name field

## Deferred Ideas

None mentioned during discussion.
