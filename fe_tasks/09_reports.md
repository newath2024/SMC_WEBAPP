# Task 09: Reports Center [[changes]]

> **[[changes]]** Response shape for `GET /api/analytics/reports` now includes both `report` and `workspaceReport` keys (not `workspaceReport` directly at top level). See `fe_api_reference.md` for updated shape.

## Objective

Build the Reports Center page — the main reporting hub for traders. Shows equity curve, performance breakdowns, mistake analysis, and CSV export functionality.

---

## What to Do

### Step 1: Use Stitch to Generate Full Page Design

Call the Stitch MCP:

```
Prompt: "Generate a complete reports center page for TradeJournal — a trading journal SaaS app. This is the reporting hub. Design requirements:

LAYOUT: Authenticated app shell (sidebar + main content). Max-width 1280px.

PAGE STRUCTURE:

1. PAGE HEADER
- Left: 'Reports' heading (28px bold)
- Right: Period pills (7D · 30D · 90D · ALL · Custom) — active = blue fill pill

2. FILTER BAR (white card, 16px radius)
- Horizontal row:
  - Account: dropdown (All Accounts, then account labels)
  - Symbol: dropdown
  - Setup: dropdown
  - Date range: calendar icon button → opens date picker
- Below: applied filters as chips with X to remove
- Export button: 'Export CSV' (Pro feature, blue button) — if Standard: 'Export CSV (Pro)' locked button with lock icon
- 'Generate Report' primary button (re-fetches with filters)

3. KPI METRICS ROW (6 cards in grid)
- Total Trades: count
- Win Rate: percentage + WIN/LOSS/BE mini donut
- Net PnL in R: signed number with R suffix
- Avg R: signed number
- Profit Factor: number
- Max Drawdown: negative number in red
- Style: white surface, 16px radius, 12px padding, gap 12px

4. INSIGHT CARDS (2 cards side by side)
- Left card (green tint): 'Best Setup' — setup name, expectancy, win rate, total PnL, 'X trades'
- Right card (red tint): 'Worst Setup' — setup name, expectancy, win rate, total PnL
- Style: white surface, 16px radius, colored left border (green/red)

5. EQUITY CURVE HERO (white card, full-width)
- Header: 'Equity Curve' + metric toggle pills (P&L · R · Drawdown)
- Large Recharts AreaChart, cumulative R
- Gradient fill: green gradient above line, red gradient below
- Height: 280px
- X-axis: dates, Y-axis: R value
- Hover tooltip: date + R value + PnL

6. CHARTS ROW (3-column layout)

  6A. WIN VS LOSS DISTRIBUTION (white card)
  - Header: 'Win / Loss Distribution'
  - Donut chart: green wedge (wins), red wedge (losses), amber wedge (BE)
  - Center: total trade count
  - Legend below: WIN (green) · LOSS (red) · BE (amber)

  6B. R MULTIPLE DISTRIBUTION (white card)
  - Header: 'R Multiple Distribution'
  - Bar chart: histogram of R buckets
  - Color: negative = red, zero = gray, positive = green
  - Buckets: <-2R, -2R to -1R, -1R to 0, 0, 0 to 1R, 1R to 2R, 2R to 3R, >3R

  6C. MISTAKE ANALYSIS (white card)
  - Header: 'Mistake Analysis'
  - Horizontal bar chart: mistake name (Y-axis) vs count (X-axis)
  - Color: red bars
  - Top 5 mistakes shown

7. PERFORMANCE TABLES (3 tables, stacked)

  TABLE 1: SETUP PERFORMANCE
  - Columns: Setup | Trades | WinRate | AvgR | Expectancy
  - Compact rows, 40px
  - Row hover highlight

  TABLE 2: SYMBOL PERFORMANCE
  - Columns: Symbol | Trades | WinRate | AvgR | Expectancy

  TABLE 3: SESSION PERFORMANCE
  - Columns: Session | Trades | WinRate | AvgR | TotalPnL

8. CSV EXPORT (Pro feature)
- Export button in filter bar triggers download
- API: GET /api/analytics/reports/export?format=csv&period=30D&from=...&to=...
- Shows loading state on button during download
- If not Pro: shows locked state with upgrade prompt

DESIGN NOTES:
- Report-focused: clean, professional, data-forward
- Charts: Recharts throughout
- Card radius: 16px, white surfaces
- Primary: #2563EB, text: #0F172A, muted: #64748B
- Locked features: grayed out button + lock icon + tooltip 'Upgrade to Pro required'
- Responsive: charts stack to single column on mobile

Generate complete HTML/CSS that translates to Next.js + Tailwind CSS + Recharts."
```

### Step 2: Implement Reports Page

**File:** `src/app/(app)/reports/page.tsx`

**Components to build:**
- `ReportsPage` — main page
- `ReportsFilters` — filter bar with account/symbol/setup/date
- `ReportsKpis` — 6-metric summary row
- `InsightCards` — best/worst setup cards
- `EquityCurve` — large area chart with toggles
- `WinLossDonut` — donut chart
- `RMultipleHistogram` — histogram chart
- `MistakeAnalysisChart` — horizontal bar chart
- `SetupPerformanceTable` — setup table
- `SymbolPerformanceTable` — symbol table
- `SessionPerformanceTable` — session table
- `ExportButton` — CSV export with Pro check

**API Calls:**
```ts
// GET /api/analytics/reports?period=30D&from=...&to=...
// Response: { period, from, to, report: AnalyticsReport, workspaceReport: AnalyticsWorkspaceReport }
// Both 'report' and 'workspaceReport' keys are present — see fe_api_reference.md

// GET /api/analytics/reports/export?format=csv&period=30D
// Response: text/csv file download (Content-Type: text/csv)

// NOTE: CSV export requires Pro plan. Gate with: useAuthStore().user.planType !== "PRO"
```

**CSV Export Implementation:**
```tsx
const handleExport = async () => {
  const params = new URLSearchParams({ period, from, to, format: "csv" });
  const res = await fetch(`${API_BASE}/api/analytics/reports/export?${params}`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  const blob = await res.blob();
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = `tradejournal-report-${period}-${from}-to-${to}.csv`;
  a.click();
  URL.revokeObjectURL(url);
};
```

---

## Stitch MCP Prompt

Use the prompt from Step 1 above.

---

## Verification

1. Navigate to `/reports` — shows report with default period
2. Period pills switch data
3. Filters apply correctly
4. Equity curve renders with gradient
5. All 3 charts display
6. All 3 tables show data
7. CSV export downloads a valid CSV file
8. Export locked for Standard users
9. No console errors

---

## Notes

- CSV export is a file download — use `URL.createObjectURL(blob)` trick
- Pro feature check: use `useAuthStore().user.planType`
- Period pills match analytics page for consistency
- Insight cards: sort setups by expectancy to find best/worst
