# Task 11: Setup Library (CRUD)

## Objective

Build the Setup Library page — where traders manage their trading setups. Display setups as cards with key metrics, allow creating/editing setups, and archive them.

---

## What to Do

### Step 1: Use Stitch to Generate Full Page Design

Call the Stitch MCP:

```
Prompt: "Generate a complete setup library page for TradeJournal — a trading journal SaaS app. Design requirements:

LAYOUT: Authenticated app shell (sidebar + main content). Max-width 1280px.

PAGE STRUCTURE:

1. PAGE HEADER
- Left: 'Trading Setups' heading + count badge ('8 setups')
- Right: 'Create Setup' primary blue button (PlusIcon)

2. SEARCH BAR (white card, compact)
- Search input with magnifying glass icon prefix
- Placeholder: 'Search setups...'
- Live filter (debounced, client-side)
- Right side: 'X setups found' muted text (updates on filter)

3. SETUP CARDS GRID (responsive, 3 columns desktop, 2 tablet, 1 mobile)
Each card (white surface, 16px radius, subtle border, hover shadow):
- Top: Icon circle (primary blue bg, white chart/flag icon) + Setup name (18px bold) + Active/Archived badge
  - Active badge: green pill 'Active'
  - Archived badge: gray pill 'Archived'
- Description: 2–3 lines of text, muted color, truncated
- Divider line
- Metrics row (4 items in a row):
  · Trades: count
  · Win Rate: percentage (colored: green ≥60%, amber ≥40%, red <40%)
  · Avg R: signed number
  · PnL: signed number (green/red)
- Bottom row (2 buttons):
  · 'View Trades' ghost button (→ filtered trades page)
  · 'Edit Setup' icon button (pencil icon, opens edit modal)
- Card hover: lift shadow effect (translateY(-2px) + stronger shadow)

4. CREATE/EDIT SETUP MODAL (centered modal)
- Overlay: backdrop blur
- Modal card: white surface, 16px radius, max-width 500px
- Header: 'Create Setup' or 'Edit Setup' + X close button
- Form fields:
  · Setup Name: text input, required, placeholder 'e.g. SMC BOS, ICT Fair Value Gap'
  · Description: textarea (4 rows), placeholder 'Describe your setup rules...'
  · Status: radio buttons 'Active' / 'Archived' (shown in edit mode only)
- Footer: 'Cancel' ghost button + 'Save Setup' primary blue button
- Validation: name required, max 100 chars

5. ARCHIVE/RESTORE SETUP
- Edit modal: 'Archive Setup' danger text button at bottom
- Confirm: inline message 'Archive this setup? It will be hidden from trade entry forms.'
- 'Archived' button state changes to 'Restore' (green)

6. EMPTY STATE
- Centered illustration (book/setup icon)
- Heading: 'No setups yet'
- Subtext: 'Create your first trading setup to categorize your trades.'
- 'Create your first setup' primary button

7. SETUPS FROM TRADES TABLE (below grid)
- Small header: 'Active setups' (not a separate table — the cards serve this purpose)

DESIGN NOTES:
- Card-based layout — visually interesting, scannable
- Status badges are important — active setups are green, archived are gray
- Edit modal is inline (not a separate page)
- Responsive: 3→2→1 column grid
- Card radius: 16px, hover transition: 200ms ease
- Font: Inter, primary: #2563EB, text: #0F172A, muted: #64748B

Generate complete HTML/CSS that translates to Next.js + Tailwind CSS."
```

### Step 2: Implement Setups Page

**File:** `src/app/(app)/setups/page.tsx`

**API Calls:**
```ts
// GET /api/settings/setups
// Response: Setup[] (all setups, including archived)

// POST /api/settings/setups
// Body: { name: string, description?: string }
// Response: Setup

// DELETE /api/settings/setups/{id}
// Backend archives the setup (soft delete)
```

**Components to build:**
- `SetupsPage` — main page
- `SetupsSearch` — search input with live filter
- `SetupsGrid` — responsive card grid
- `SetupCard` — individual setup card with metrics
- `SetupModal` — create/edit modal form
- `SetupMetrics` — metrics row in card
- `EmptySetupsState` — empty state with CTA
- `ArchiveConfirm` — inline archive confirmation

**State:**
- Setups list (fetched from API)
- Search filter (client-side string match)
- Modal open/close state
- Editing setup ID
- Form state (name, description, status)

**"View Trades" behavior:**
```tsx
// Navigate to /trades?setup={setupId} to filter trades by this setup
<Link href={`/trades?setup=${setup.id}`}>
  View Trades
</Link>
```

---

## Stitch MCP Prompt

Use the prompt from Step 1 above.

---

## Verification

1. Navigate to `/setups` — shows setup cards or empty state
2. "Create Setup" opens modal → form validates → save succeeds → card appears
3. Search filters cards in real-time
4. "Edit Setup" opens modal with pre-filled data → save updates card
5. "Archive Setup" archives the setup → card shows 'Archived' badge
6. "View Trades" navigates to filtered trades page
7. Empty state shows when no setups
8. No console errors

---

## Notes

- Setups are soft-deleted (archived) — not permanently deleted
- No pagination needed for setups (rarely more than 20)
- Search is client-side filter — no API call needed for filtering
- Setup metrics (trades, win rate, avg R, PnL) — if not available from setups endpoint, derive from trades list filtered by setup
- Use `useQuery` to cache setups data
- Modal form uses `react-hook-form` + `zod`
