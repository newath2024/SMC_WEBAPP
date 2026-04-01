# Task 12: Mistake Tag Manager

## Objective

Build the Mistake Tag Manager — where traders create and manage their mistake tracking categories. Features a searchable list, usage stats, per-session/symbol breakdown, and full CRUD operations.

---

## What to Do

### Step 1: Use Stitch to Generate Full Page Design

Call the Stitch MCP:

```
Prompt: "Generate a complete mistake tag manager page for TradeJournal — a trading journal SaaS app. Design requirements:

LAYOUT: Authenticated app shell (sidebar + main content). Max-width 1280px.

PAGE STRUCTURE:

1. PAGE HEADER
- Left: 'Mistake Tags' heading + count badge ('12 tags')
- Right: 'Add Mistake Tag' primary blue button (PlusIcon)

2. STATS ROW (4 cards)
- Total Tags: count
- Active: count (green)
- Disabled: count (red/gray)
- Most Frequent: name + count (e.g. 'FOMO: 23 times')
- Style: white surface, 16px radius, compact

3. SEARCH + FILTER BAR (white card, 16px radius)
- Search input with magnifying glass icon prefix (live filter)
- Status filter: dropdown (All · Active · Disabled)
- 'X tags found' muted text on right

4. MISTAKE TAGS TABLE (white card, 16px radius, full-width)
Header row:
  Name | Code | Description | Status | Usage Count | Created | Actions

Rows:
- Name: bold text
- Code: monospace, small, muted (e.g. 'FOMO')
- Description: truncated to 2 lines, muted
- Status: Active = green pill badge, Disabled = gray pill badge
- Usage Count: number + small bar showing relative frequency
- Created: formatted date
- Actions: three-dot dropdown (Edit, Toggle Active, Delete)

Dropdown items:
- Edit → opens edit modal
- Toggle Active → toggles active/disabled (if active: 'Disable', if disabled: 'Enable')
- Delete → opens delete confirmation

5. ADD/EDIT MISTAKE MODAL
- Overlay + centered modal (white surface, 16px radius, max-width 480px)
- Header: 'Add Mistake Tag' or 'Edit Mistake Tag'
- Form fields:
  · Code: text input (optional), monospace placeholder 'e.g. FOMO', help text 'Short code for quick reference'
  · Name: text input, required, placeholder 'e.g. Fear of Missing Out'
  · Description: textarea (3 rows), placeholder 'Describe what this mistake looks like...'
  · Status: radio buttons 'Active' / 'Disabled' (edit mode only)
- Footer: 'Cancel' ghost + 'Save' primary button

6. DELETE MISTAKE MODAL
- Overlay + centered modal (max-width 400px)
- Header: 'Delete Mistake Tag'
- Warning text: 'Deleting "FOMO" will remove it from all trades. This cannot be undone.'
- Note: 'X trades use this tag' (count)
- Footer: 'Cancel' ghost + 'Delete' danger button

7. PER-SESSION BREAKDOWN (white card, below table)
- Header: 'By Session' + chart icon
- Horizontal bar list:
  · London: ████████████░░░░ 12 mistakes
  · New York: ██████░░░░░░░░░ 6 mistakes
  · Asia: ████░░░░░░░░░░░░ 4 mistakes
- Style: label + colored progress bar + count

8. PER-SYMBOL BREAKDOWN (white card, next to session)
- Header: 'By Symbol' + chart icon
- Same style as session breakdown:
  · XAUUSD: ████████████████ 18
  · EURUSD: ██████░░░░░░░░░ 6
  · GBPUSD: ████░░░░░░░░░░░ 4

9. RECENT MISTAKE LOG (white card, below breakdowns)
- Header: 'Recent Occurrences'
- Card-style list of recent trades with mistake tags:
  Each row: Date | Symbol | Trade link | Mistake tags (pills)
  e.g. 'Mar 15 · XAUUSD BUY · [FOMO] [No Pre-Market] → View Trade'
- 'View Trade' is a text link
- Max 10 rows

DESIGN NOTES:
- Mistake tags are discipline tools — give them a serious, focused feel
- Status toggle is important: active vs disabled
- Usage count + frequency bar shows which mistakes are most costly
- Card radius: 16px, font: Inter, primary: #2563EB

Generate complete HTML/CSS that translates to Next.js + Tailwind CSS."
```

### Step 2: Implement Mistakes Page

**File:** `src/app/(app)/mistakes/page.tsx`

**API Calls:**
```ts
// GET /api/settings/mistakes
// Response: MistakeTag[]

// POST /api/settings/mistakes
// Body: { name: string, description?: string, code?: string }
// Response: MistakeTag

// DELETE /api/settings/mistakes/{id}
// Note: MistakeTag doesn't have an active/inactive toggle in current backend — if needed, use archive behavior
```

**Components to build:**
- `MistakesPage` — main page
- `MistakesStats` — 4-stat summary row
- `MistakesSearch` — search + status filter
- `MistakesTable` — main data table
- `MistakeRow` — individual row with actions dropdown
- `AddMistakeModal` — create modal
- `EditMistakeModal` — edit modal
- `DeleteMistakeModal` — delete confirmation
- `SessionBreakdown` — horizontal bars by session
- `SymbolBreakdown` — horizontal bars by symbol
- `RecentMistakeLog` — recent trades with mistakes

**State:**
- Mistakes list
- Search filter (client-side)
- Status filter (All/Active/Disabled)
- Modal state (add/edit/delete)
- Editing mistake ID

---

## Stitch MCP Prompt

Use the prompt from Step 1 above.

---

## Verification

1. Navigate to `/mistakes` — shows mistakes list
2. Stats row shows correct counts
3. Search filters list in real-time
4. Status filter works
5. "Add Mistake Tag" opens modal → save creates tag
6. Edit opens modal with data → save updates
7. Delete shows confirmation → confirm deletes
8. Session and symbol breakdowns display
9. Recent mistake log shows correct trades
10. No console errors
