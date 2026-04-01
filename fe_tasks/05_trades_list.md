# Task 05: Trades List Page

## Objective

Build the main trade journal list — the most frequently used page in the app. Users log trades, filter them by symbol/session/result/setup/mistake, sort by date/PnL/R, and bulk-delete. This page needs to be fast, clear, and data-dense without being cluttered.

---

## What to Do

### Step 1: Use Stitch to Generate Full Page Design

Call the Stitch MCP:

```
Prompt: "Generate a complete trades journal list page for TradeJournal — a trading journal SaaS app. This is the primary page where traders manage their trade history. Design requirements:

LAYOUT: Authenticated app shell (sidebar left + main content). Main content: max-width 1280px, 24px padding.

PAGE STRUCTURE (top to bottom):

1. PAGE HEADER
- Left: 'Trades' title (28px bold) + trade count badge ('142 trades')
- Right: 'New Trade' primary blue button (links to /trades/new, PlusIcon)
- Subtitle: context 'Showing 142 trades · Net PnL: +$2,450 · Win Rate: 68.5% · Avg R: 1.8R'

2. STATS ROW (5 cards, compact)
- Card 1: Trades in view (142)
- Card 2: Win rate (68.5% with small green up arrow)
- Card 3: Net PnL (+$2,450 green or -$340 red)
- Card 4: Avg R (1.8R)
- Card 5: Expectancy (0.85R)
- Style: small KpiCard variant, white surface, compact padding (12px), gap 12px
- Row scrolls horizontally on mobile

3. FILTER BAR (white card, 16px radius)
- Left side (flex row, gap 8px, flex-wrap):
  - Symbol: text input with search icon prefix, placeholder 'Search symbol...'
  - Setup: dropdown select (All Setups, then each setup name)
  - Session: dropdown (All, Asia, London, New York, Other)
  - Result: dropdown (All, Win, Loss, Breakeven, Partial)
  - Mistake: dropdown (All Mistakes, then each mistake tag)
- Right side:
  - Date range button: calendar icon + 'Mar 1 – Mar 31' → opens date picker
  - 'Reset' link button (appears only when filters are active)
- Below filter inputs: Active filter chips (each applied filter shown as pill with X to remove)
- Example: [XAUUSD ×] [WIN ×] [London ×] [Mar 1–Mar 31 ×] → 'Clear all'

4. ACTION BAR (appears when trades are selected)
- Blue info bar: '5 trades selected'
- Actions: 'Delete Selected' danger button + 'Clear Selection' ghost button
- Uses a sticky position so it's always visible when selections exist

5. TRADE TABLE (main content)
- Full-width, white card, 16px radius, overflow-x: auto
- Header row (sticky, bg-white, border-bottom border-border):
  - Checkbox (select all) | Date | Symbol | Direction | Setup | Session | Result | Review | PnL | R | Actions
- Column widths: Date 120px | Symbol 100px | Direction 80px | Setup 130px | Session 100px | Result 80px | Review 100px | PnL 100px | R 80px | Actions 60px
- Sortable columns: Date (click header), PnL (click header), R (click header) — show sort arrow icon
- Body rows (48px height, border-bottom border-border/50):
  - Checkbox (individual select)
  - Date: formatted 'Mar 15, 2026 · 14:32' (14px muted)
  - Symbol: bold text
  - Direction: BUY badge (blue bg #DBEAFE, #1D4ED8 text, 6px radius) or SELL badge (red bg #FEE2E2, #DC2626 text)
  - Setup: muted text or '—' if none
  - Session: Asia badge (amber) / London badge (green) / NY badge (blue) / Other badge (gray)
  - Result: WIN badge (green) / LOSS badge (red) / BE badge (amber) / PARTIAL badge (gray)
  - Review: filled checkmark icon (green, reviewed) or empty circle (gray, not reviewed) + if AI-reviewed: sparkle icon
  - PnL: signed number, green if positive, red if negative, monospace font, right-aligned
  - R: signed number with R suffix, color coded, right-aligned
  - Actions: '...' three-dot button → opens dropdown (View, Edit, Delete)
- Row hover: bg-slate-50 background
- Row click (except checkbox/actions): navigates to /trades/{id}
- Alternating row colors: even rows slightly off-white

6. BULK DELETE MODAL
- Modal overlay with backdrop blur
- Title: 'Delete Trades'
- Message: 'Are you sure you want to delete 5 trades? This action cannot be undone.'
- Cancel button (secondary)
- Delete button (danger red)
- On confirm: DELETE /api/trades with body { tradeIds: [...] }
- Success: remove rows from table, update stats

7. EMPTY STATE
- Centered, vertically middle of page
- Illustration: clipboard with chart icon (simple SVG or Lucide icon)
- Heading: 'No trades yet'
- Subtext: 'Log your first trade to start tracking your performance.'
- 'Log your first trade' primary button → /trades/new

8. PAGINATION (bottom)
- Left: 'Showing 1–50 of 142 trades' muted text
- Right: Previous / page numbers / Next buttons
- Style: secondary ghost buttons, current page = primary filled

DESIGN NOTES:
- Table must be horizontally scrollable on small screens
- All filter state kept in URL search params (for shareable links)
- Zebra striping on table (bg-slate-50 on even rows)
- Responsive: on mobile, table scrolls horizontally, action buttons in dropdown
- Font: Inter, Text: #0F172A, Muted: #64748B, Border: #E2E8F0
- Card radius: 16px, Badge radius: 6px

Generate complete HTML/CSS that translates to Next.js + Tailwind CSS."
```

### Step 2: Implement Trades List Page

**File:** `src/app/(app)/trades/page.tsx`

**Components to build:**
- `TradesListPage` — main page component
- `TradeFilters` — filter bar with all dropdowns and search
- `ActiveFilterChips` — shows applied filters as removable chips
- `TradeTable` — sortable table with all columns
- `TradeRow` — single row component
- `TradeCheckbox` — individual + select-all checkbox
- `TradeActions` — dropdown menu (View, Edit, Delete)
- `BulkDeleteModal` — confirmation modal for bulk delete
- `TradesStats` — 5-stat summary row
- `TradePagination` — bottom pagination controls
- `EmptyTradesState` — empty state with CTA

**API Calls:**
```ts
// GET /api/trades?symbol=XAUUSD&setup=xxx&session=LONDON&result=WIN&from=2026-03-01&to=2026-03-31&page=1
// Response: { trades: Trade[], stats: { tradeCount, winRate, totalPnl, averageR } }

// DELETE /api/trades/{id}
// DELETE /api/trades (bulk) with body { tradeIds: string[] }

// NOTE: The `view` query param ("ai-reviewed", "table") may not be supported by backend.
// Use client-side filtering on the trades array if backend doesn't filter by view.
// NOTE: `stats.averageR` not `stats.avgR` — match actual API field name.
```

**State Management:**
- URL search params for all filter state (use `useSearchParams` + `useRouter`)
- Selected trade IDs (useState Set<string>)
- Bulk delete modal open state
- Sort state (column + direction)

**Behavior:**
- On filter change: update URL params → refetch (URL params drive the API call)
- On trade row click: navigate to `/trades/{id}`
- On Edit action: navigate to `/trades/{id}/edit`
- On Delete action: single delete with confirmation
- On Select All: select all current page trades
- On Bulk Delete: open modal → confirm → delete all selected
- On pagination: update page param in URL
- On sort click: toggle sort direction, refetch

### Step 3: Table Column Sorting

Add sortable column headers to Date, PnL, R columns:
- Click header → sort ascending
- Click again → sort descending
- Show ▲ / ▼ arrow icon in header
- Sort state in URL: `?sort=pnl&order=desc`

### Step 4: Date Range Picker

Integrate a simple date range picker:
- Use a library like `react-datepicker` or build a simple dual-input
- On select: update `from` and `to` URL params
- Display selected range as chip in filter bar

### Step 5: View Toggle (Table/Card/Calendar)

Add a view mode toggle (Table / Card view) — Card view is a grid of trade cards (alternative layout, same data). Calendar view is out of scope.

```tsx
const [viewMode, setViewMode] = useState<"table" | "cards">("table");
```

---

## API Response Shape

```ts
interface TradesListResponse {
  trades: Trade[];
  stats: {
    tradeCount: number;
    winRate: number;
    totalPnl: number;
    averageR: number;  // NOTE: field is `averageR`, not `avgR`
  };
  // NOTE: Pagination not confirmed in actual API — may need client-side pagination
}

interface Trade {
  id: string;
  symbol: string;
  direction: "BUY" | "SELL";
  result: "WIN" | "LOSS" | "BREAKEVEN" | "PARTIAL";
  pnl: number;
  rMultiple: number;
  entryTime: string;
  exitTime: string;
  setup?: { id: string; name: string };
  accountLabel?: string;
  session?: string;
  note?: string;
  hasReview?: boolean;
  hasAiReview?: boolean;
  mistakes?: { id: string; name: string }[];
}
```

---

## Stitch MCP Prompt

Use the prompt from Step 1 above.

---

## Verification

1. Navigate to `/trades` — shows trade list or empty state
2. Filter by symbol → table filters correctly
3. Filter by result → shows only WIN/LOSS/etc.
4. Date range picker → updates results
5. Sort by Date/PnL/R → table reorders
6. Select a trade → bulk action bar appears
7. Select multiple → bulk delete works
8. Click trade row → navigates to detail
9. Click "New Trade" → navigates to `/trades/new`
10. Pagination works
11. Stats row updates when filters change
12. Empty state shows when no trades
13. URL params are updated on filter change (shareable links work)
14. No console errors

---

## Notes

- **URL params are the source of truth for filters** — this makes filters shareable and browser-back compatible
- Use `useSearchParams()` to read filters, `router.push()` to update
- Debounce symbol text search (300ms) before updating URL
- Checkbox state does NOT go in URL (ephemeral selection state)
- Bulk delete should show count in modal: "Delete 5 trades"
- Handle 401 (session expired) → redirect to login
- Handle API errors → show toast notification
- Table rows should be `cursor-pointer` except checkbox and actions columns
