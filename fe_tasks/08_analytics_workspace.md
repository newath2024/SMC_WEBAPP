# Task 08: Analytics Workspace

## Objective

Build the deep-dive analytics workspace — the page traders use to analyze their trading patterns in detail. Features multiple chart types, setup/symbol/mistake breakdowns, process quality analysis, and filtering.

---

## What to Do

### Step 1: Use Stitch to Generate Full Page Design

Call the Stitch MCP:

```
Prompt: "Generate a complete analytics workspace page for TradeJournal — a trading journal SaaS app. This is a data-dense analytical dashboard. Design requirements:

LAYOUT: Authenticated app shell (sidebar + main content). Max-width 1400px (wider than standard pages for data-heavy content).

PAGE STRUCTURE:

1. TOOLBAR
- Left: 'Analytics' heading
- Right: Date range chips: 7D · 30D · 90D · ALL · Custom (active = blue fill pill, inactive = white surface pill)
- Below toolbar: advanced filter row (collapsible 'Filters' button):
  - Symbol: multi-select dropdown
  - Setup: multi-select dropdown
  - Session: multi-select dropdown
  - Result: multi-select dropdown
  - Process Score: range slider (0–100) or min/max inputs
  - Classification: dropdown (All, Good Process, Bad Process, etc.)
  - Mistake Tags: multi-select
  - 'Apply Filters' button + 'Reset' link

2. SUMMARY KPI GRID (6 cards, 6-column grid)
- Net PnL: $X,XXX
- Avg PnL / Trade: $XXX
- Avg Win USD: $X,XXX
- Avg Loss USD: -$XXX
- Max Profit: $X,XXX
- Max Loss: -$XXX
- Style: white surface, 16px radius, compact (12px padding), large number, small label, gap 12px

3. STRATEGY EDGE SCORE (wide card, full-width)
- Left: large score number (0–100), label 'Strategy Edge Score', sub-label 'Composite of expectancy, win rate, and process quality'
- Right: 3 sub-metrics: Expectancy (0.85R) · R Std Dev (1.2R) · Bad Process Rate (18%)
- Bottom: progress bar (0–100) colored from red (0) to green (100)
- Card style: white surface, 16px radius, blue left border accent, 24px padding

4. CHARTS GRID (2-column layout)

LEFT COLUMN:
  4A. R MULTIPLE DISTRIBUTION (white card)
  - Header: 'R Multiple Distribution'
  - Bar chart: Recharts BarChart, X-axis = R buckets (-3R, -2R, -1R, 0R, +1R, +2R, +3R, +4R+), Y-axis = count
  - Color: bars below 0R in red shades, 0R in gray, above 0R in green shades
  - Tooltip: '1R–2R: 12 trades'

  4B. SESSION PERFORMANCE (white card)
  - Header: 'Session Performance' + toggle pills (Avg R · Total PnL)
  - Bar chart: 3 sessions (Asia, London, New York) on X-axis, metric on Y-axis
  - Color: blue bars
  - Table below chart: Session | Trades | WinRate | AvgR | TotalPnL

  4C. DAY OF WEEK PERFORMANCE (white card)
  - Header: 'Day of Week'
  - Horizontal bar chart: Mon–Sun on Y-axis, trades count on X-axis
  - Color: blue bars

RIGHT COLUMN:
  4D. EXPECTANCY BY SETUP (white card)
  - Header: 'Expectancy by Setup'
  - Bar chart: Recharts BarChart, each bar = one setup, sorted descending by expectancy
  - Color: green if positive, red if negative
  - Reference line at 0

  4E. PROCESS VS OUTCOME (white card)
  - Header: 'Process vs Outcome'
  - 2×2 grid (CSS grid, no chart library):
    Top-Left cell (green): 'Good Process · Win' — count + percentage, green bg tint
    Top-Right cell (amber): 'Good Process · Loss' — red bg tint (bad outcome)
    Bottom-Left (amber): 'Bad Process · Win' — amber bg tint (lucky)
    Bottom-Right (red): 'Bad Process · Loss' — red bg tint
  - Label: 'X-axis: Process Quality (below/above median), Y-axis: Outcome'
  - Each cell: large number, small label

  4F. HOLDING TIME DISTRIBUTION (white card)
  - Header: 'Holding Time'
  - Bar chart: X-axis = time buckets (<30m, 30m–1h, 1–2h, 2–4h, 4–8h, 8h–1d, >1d), Y-axis = count

5. DETAIL TABLES SECTION (full-width, 3 tables stacked)

  TABLE 1: SETUP PERFORMANCE
  - Header: 'Setup Performance'
  - Columns: Setup | Trades | WinRate | AvgR | Expectancy | Avg Process | Bad Process Rate | TotalPnL
  - Sortable columns: click header to sort
  - Row hover: highlight
  - Compact rows (40px)

  TABLE 2: SYMBOL PERFORMANCE
  - Columns: Symbol | Trades | WinRate | AvgR | TotalPnL | Avg Process
  - Same style as Setup table

  TABLE 3: MISTAKE IMPACT ANALYSIS
  - Header: 'Mistake Impact' + warning icon
  - Columns: Mistake | Trades with Mistake | WinRate | AvgR | TotalPnL | Avg Process
  - Sorted by impact (most damaging first)
  - Red accent on negative AvgR rows
  - Expandable rows: click to see which trades had this mistake

6. AI REVIEW INSIGHTS (Pro users only, Standard shows locked card)
- Card: white surface, 16px radius
- Header: 'AI Review Insights' + sparkle icon + 'Pro' badge
- Content: 4 insight cards in a row:
  - Avg Process Score (large number)
  - Good Process Rate (percentage)
  - Bad Process Good Outcome (count — lucky wins)
  - Most Frequent Mistake (name + count)
- Locked state: gray overlay + 'Upgrade to Pro' button

7. WHAT TO FIX NEXT (coaching card)
- Header: 'What to Fix Next' + lightbulb icon
- 3 cards in a row:
  1. Top Mistake: name + avg impact + '3 trades affected'
  2. Weakest Setup: setup name + lowest expectancy
  3. Process Gap: process score trend direction
- Action: 'View Mistakes Page →' link

DESIGN NOTES:
- Data-dense but clean — use small fonts (13–14px) in charts and tables
- Charts: use Recharts, theme with brand colors
- Card radius: 16px, background: white
- Border separators between major sections
- Collapsible filter bar keeps page clean when filters not needed
- Sticky toolbar on scroll
- Font: Inter, primary: #2563EB, text: #0F172A, muted: #64748B

Generate complete HTML/CSS that translates to Next.js + Tailwind CSS + Recharts."
```

### Step 2: Implement Analytics Workspace

**File:** `src/app/(app)/analytics/page.tsx`

**Components to build:**
- `AnalyticsPage` — main page, fetches analytics data
- `AnalyticsToolbar` — date range chips + advanced filter toggle
- `AdvancedFilters` — collapsible filter panel
- `KpiGrid` — 6-card summary grid
- `StrategyEdgeScore` — large score card with progress bar
- `RMultipleDistributionChart` — bar chart for R buckets
- `ExpectancyBySetupChart` — horizontal bar chart
- `ProcessVsOutcome` — 2×2 CSS grid
- `SessionPerformanceChart` — bar chart with toggle
- `DayOfWeekChart` — horizontal bar chart
- `HoldingTimeChart` — bar chart
- `SetupPerformanceTable` — sortable data table
- `SymbolPerformanceTable` — sortable data table
- `MistakeImpactTable` — expandable mistake analysis
- `AiReviewInsights` — Pro-only insights section
- `WhatToFixNext` — coaching recommendation card

**API Call:**
```ts
// GET /api/analytics?period=THIS_MONTH&from=2026-03-01&to=2026-03-31&symbol=XAUUSD&setup=xxx
// Response: { period, from, to, workspaceReport: { summary, aiReviewInsights, strategyEdgeScore, expectancyBySetup, mistakeImpact, rDistribution, processScoreDistribution, holdingTimeDistribution } }
// See Task 04 for full interface. Use workspaceReport.expectancyBySetup for setup chart, workspaceReport.mistakeImpact for mistake table.

// NOTE: AI Review Insights section (Pro-only) uses workspaceReport.aiReviewInsights.
// NOTE: If strategyEdgeScore fields are null, show "Insufficient data" placeholder.
// NOTE: Color mistake rows in Mistake Impact table by negative avgR value.
```

**State:**
- Period selection (7D/30D/90D/ALL/CUSTOM)
- Active filters (from advanced panel)
- Chart metric toggles
- Table sort state

---

## Stitch MCP Prompt

Use the prompt from Step 1 above.

---

## Verification

1. Navigate to `/analytics` — page loads with default period (30D)
2. Date range chips switch data
3. Advanced filters panel opens/closes
4. All charts render correctly with data
5. Chart toggles switch metric (AvgR ↔ TotalPnL)
6. All 3 tables display data and are sortable
7. Mistake Impact table rows are expandable
8. AI Review Insights shows Pro content or locked state
9. What To Fix Next section shows recommendations
10. No console errors

---

## Notes

- Analytics page has wider content area — set `max-w-[1400px]`
- Recharts is the chart library
- Use React Query to cache analytics data
- Advanced filters default to collapsed — fewer options for casual users
- Table sorting: use URL params `?sort=winRate&order=desc`
- Process Score breakdown: good process = review score ≥ 70, bad = < 70 (backend handles)
- Sticky toolbar: use `position: sticky; top: 0; z-index: 10`
