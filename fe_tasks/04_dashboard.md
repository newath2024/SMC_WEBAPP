# Task 04: Main Dashboard — Trader Overview

## Objective

Build the main trader dashboard — the first page users see after login. It shows key performance metrics, equity curve, setup/session/symbol breakdowns, and quick access to recent activity. This is the highest-traffic page in the app.

---

## What to Do

### Step 1: Use Stitch to Generate Full Page Design

Call the Stitch MCP:

```
Prompt: "Generate a complete trader dashboard page for TradeJournal — a trading journal SaaS app. This is the main page traders see after logging in. Design requirements:

LAYOUT: Standard authenticated app shell (sidebar left 260px + main content area). Main content: max-width 1280px, 24px padding.

PAGE STRUCTURE (top to bottom):

1. PAGE HEADER
- Left: Page title 'Dashboard' (28px bold #0F172A)
- Right: Period pill selector (ALL · 7D · 30D · 90D · Custom Range) — pill buttons, active = blue fill, inactive = white surface + border
- Below title: Current period description 'Showing results for: Mar 1 – Mar 31, 2026'

2. KPI CARDS ROW (4 cards in a grid)
- Card 1: Net PnL — large number ($2,450 or -$340 in red), small delta badge (+12.5% vs last period in green, -5.2% in red), icon: TrendingUp (green) or TrendingDown (red)
- Card 2: Win Rate — large percentage (68.5%), delta, icon: Target
- Card 3: Profit Factor — large number (2.1x), delta, icon: BarChart
- Card 4: Max Drawdown — large number (-$340 in red), delta, icon: AlertTriangle
- Card style: White surface, 16px radius, 1px border #E2E8F0, 20px padding, subtle shadow. Large number: 32px bold. Label: 14px muted. Delta: small pill badge.
- Grid: 4 columns desktop, 2 columns tablet, 1 column mobile, gap 16px

3. EQUITY CURVE SECTION
- Full-width white card, 16px radius, 24px padding
- Header row: 'Equity Curve' title + metric toggle pills (P&L · R · Drawdown)
- Chart: Recharts AreaChart, cumulative PnL line, gradient fill below line (green tint for positive, red tint for negative regions)
- X-axis: dates, Y-axis: PnL values, no gridlines except horizontal
- Tooltip on hover: date + PnL value + R value
- Empty state if no trades: centered illustration + 'Log your first trade to see your equity curve'
- Height: 300px

4. TWO-COLUMN SECTION (below equity curve)
Left column (60%): PERFORMANCE BY SETUP
- Card with header 'Performance by Setup'
- Bar chart: Recharts BarChart, each bar = one setup, togglable (PnL / Win Rate / Avg R)
- Below chart: table with Setup | Trades | WinRate | TotalPnL | AvgR columns
- Max 10 rows, horizontal scroll on overflow

Right column (40%): RESULT BREAKDOWN
- Card with header 'Win/Loss Breakdown'
- Donut chart: Recharts PieChart — green wedge (wins), red wedge (losses), amber wedge (BE)
- Center text: total trades count
- Legend below: ● WIN (green, count + %) · ● LOSS (red, count + %) · ● BE (amber, count + %)

5. PROCESS QUALITY SECTION
- Full-width card
- Header: 'Process Quality' + 'Good process rate: 72%' badge
- 4 mini KPI cards in a row: 'Reviewed Trades' (85%) · 'Bad Wins' (3 trades) · 'Rule Violations' (2) · 'HQ Trades' (18)
- Below: Mistake frequency horizontal bar chart (Recharts BarChart, horizontal, mistake name on Y-axis, count on X-axis)
- Color code: red bars

6. SESSION PERFORMANCE SECTION
- Full-width card
- Header: 'Session Performance'
- Bar chart: Session (Asia/London/New York) on X-axis, toggleable (PnL / Win Rate / Avg R)
- 3 bars side by side

7. WEEKLY COACH COMPACT CARD (Pro users only, Standard shows locked placeholder)
- Card: white surface, blue left border accent, 'Weekly Trading Coach' badge top-right
- Content: compact 2-column grid — Left: window dates, trade count, avg process score, Right: top issue in bold, 3 focus bullets
- 'View Full Report' link button
- Locked state: gray card with lock icon + 'Upgrade to Pro' button

8. BOTTOM SECTION: RECENT TRADES (quick list)
- Header: 'Recent Trades' + 'View all trades →' link
- Table/list showing last 5 trades: Date | Symbol | Direction | Result | PnL | R
- Each row links to /trades/{id}
- Compact row height (48px)

SIDEBAR (separate — part of AppShell):
- Dark slate (#0F172A), 260px expanded
- Nav items: Dashboard (active), Trades, Analytics, Reports, Weekly Report, Setups, Mistakes, Settings, Billing
- Bottom: user avatar circle with initials, username, plan badge

DESIGN TOKENS:
- Primary: #2563EB, Success: #22C55E, Danger: #EF4444, Warning: #F59E0B
- Background: #FAFBFC, Surface: #FFFFFF, Border: #E2E8F0
- Text: #0F172A, Muted: #64748B
- Card radius: 16px, Input radius: 8px
- Font: Inter
- Smooth transitions on all hover states

Generate complete HTML/CSS that translates to Next.js + Tailwind CSS + Recharts."
```

### Step 2: Implement Dashboard Page

**File:** `src/app/(app)/dashboard/page.tsx`

**Components to build:**
- `DashboardPage` — main page component, fetches analytics data
- `KpiCard` — reusable KPI metric card
- `EquityCurveChart` — Recharts AreaChart wrapper
- `SetupPerformanceChart` — Recharts BarChart
- `ResultBreakdownChart` — Recharts PieChart donut
- `SessionPerformanceChart` — Recharts BarChart
- `MistakeFrequencyChart` — Recharts horizontal BarChart
- `WeeklyCoachCard` — compact weekly summary
- `RecentTradesList` — compact trade list
- `PeriodSelector` — pill toggle for date ranges

**API Call:**
```ts
// GET /api/analytics?period=THIS_MONTH
// Response: { period, from, to, workspaceReport: { summary, aiReviewInsights, strategyEdgeScore, expectancyBySetup, mistakeImpact, rDistribution, processScoreDistribution, holdingTimeDistribution } }
// See "API Response Shape" section below for full type details.
// NOTE: from/to added for CUSTOM range. Equity curve: derive client-side from /api/trades list.
```

**State Management:**
- Period selector state (useState: "ALL" | "THIS_WEEK" | "THIS_MONTH" | "LAST_MONTH" | "CUSTOM")
- Chart metric toggle state (useState: "PNL" | "R" | "DRAWDOWN")
- Custom date range state (startDate, endDate)
- Use React Query to fetch and cache analytics data

**Behavior:**
- On period change: refetch analytics with new params
- On chart metric toggle: switch displayed metric
- On "View all trades" click: navigate to `/trades`
- On trade row click: navigate to `/trades/{id}`
- On "View Full Report": navigate to `/reports`
- On "Upgrade to Pro": navigate to `/billing`

### Step 3: Sidebar Navigation

Update `src/components/layout/Sidebar.tsx` to highlight active route.

```tsx
// Use usePathname() from next/navigation to determine active item
const pathname = usePathname();
// Active item: bg-primary/10 text-primary border-l-2 border-primary
```

### Step 4: App Layout with Sidebar

Implement `src/app/(app)/layout.tsx`:
- Renders `<Sidebar>` on the left
- Renders `<main>` with page content
- Handles sidebar collapse state (store in Zustand)

---

## Component Inventory

| Component | File | Description |
|-----------|------|-------------|
| `DashboardPage` | `dashboard/page.tsx` | Main dashboard, data fetching |
| `KpiCard` | `components/dashboard/KpiCard.tsx` | Single metric card with delta |
| `EquityCurveChart` | `components/charts/EquityCurveChart.tsx` | Area chart with gradient |
| `SetupPerformanceChart` | `components/charts/SetupPerformanceChart.tsx` | Bar chart for setups |
| `ResultBreakdownChart` | `components/charts/ResultBreakdownChart.tsx` | Donut chart (wins/losses/BE) |
| `SessionPerformanceChart` | `components/charts/SessionPerformanceChart.tsx` | Bar chart by session |
| `MistakeFrequencyChart` | `components/charts/MistakeFrequencyChart.tsx` | Horizontal bar chart |
| `WeeklyCoachCard` | `components/dashboard/WeeklyCoachCard.tsx` | Weekly summary compact |
| `RecentTradesList` | `components/dashboard/RecentTradesList.tsx` | Last 5 trades |
| `PeriodSelector` | `components/dashboard/PeriodSelector.tsx` | Date range pill toggle |
| `AppShell` | `components/layout/AppShell.tsx` | Sidebar + main layout |

---

## API Response Shape

```ts
// GET /api/analytics?period=THIS_MONTH
// Response matches actual backend shape from fe_api_reference.md:

interface AnalyticsResponse {
  period: string;       // e.g. "THIS_MONTH"
  from: string;         // e.g. "2025-06-01"
  to: string;           // e.g. "2025-06-30"
  workspaceReport: {
    summary: {
      totalTrades: number;
      winTrades: number;
      lossTrades: number;
      netPnl: number;
      avgPnl: number;
      avgWinPnl: number;
      avgLossPnl: number;
      maxProfit: number;
      maxLoss: number;
    };
    aiReviewInsights: {
      reviewedTrades: number;
      avgProcessScore: number;
      goodProcessRate: number;
      badProcessGoodOutcomeCount: number;
      mostFrequentAiMistakeTag: string | null;
      mostFrequentAiMistakeTagCount: number;
    };
    strategyEdgeScore: {
      score: number;
      label: string;          // e.g. "Moderate"
      labelClass: string;     // e.g. "edge-moderate"
      expectancy: number;
      avgProcessScore: number;
      rStdDeviation: number;
      badProcessRate: number;
      reviewedTrades: number;
      knownRTrades: number;
    };
    expectancyBySetup: { label: string; trades: number; expectancy: number; totalPnl: number }[];
    mistakeImpact: { label: string; trades: number; winRate: number; avgR: number; totalPnl: number; avgProcessScore: number; sourceLabel: string; sourceClass: string }[];
    rDistribution: { label: string; count: number }[];
    processScoreDistribution: { label: string; count: number }[];
    holdingTimeDistribution: { label: string; trades: number; avgR: number }[];
  };
}

// NOTE: Equity curve data is NOT returned by the analytics API.
// Derive it client-side by fetching trades list and computing cumulative PnL per day:
//   fetch(`/api/trades?from=${from}&to=${to}`) → sort by date → cumulative sum of pnl.

// NOTE: Weekly Coach Card uses workspaceReport.aiReviewInsights data.
// Pro access gate: use useAuthStore().user.planType === "PRO"
```

---

## Stitch MCP Prompt

Use the prompt from Step 1 above. After getting the design, translate to Next.js + Tailwind CSS + Recharts.

---

## Verification

1. Login as existing user → lands on `/dashboard`
2. All KPI cards show correct values from API
3. Equity curve renders with gradient fill
4. Period pills switch data (re-fetch API)
5. Chart metric toggles work
6. "View all trades" links to trades page
7. Trade row clicks navigate to trade detail
8. Sidebar highlights Dashboard as active
9. Responsive: sidebar collapses on tablet, drawer on mobile
10. No console errors

---

## Notes

- Recharts is the chart library — it integrates well with React and Next.js
- Use `useQuery` from `@tanstack/react-query` for data fetching
- Chart data can be derived from the analytics response — no separate API call needed
- Loading state: show skeleton cards matching the KPI card shape
- Empty state: show friendly message + "Log your first trade" CTA
- Delta calculation: compare current period vs previous period
