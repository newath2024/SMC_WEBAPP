# Task 15: Admin Dashboard — Platform Overview

## Objective

Build the Admin Dashboard — the platform-wide overview for admin users. Shows user metrics, trade activity, user growth, plan distribution, and system health.

---

## What to Do

### Step 1: Use Stitch to Generate Full Page Design

Call the Stitch MCP:

```
Prompt: "Generate a complete admin platform dashboard page for TradeJournal — a trading journal SaaS app. Design requirements:

LAYOUT: Authenticated app shell with admin sidebar (sidebar + main content). Admin sidebar has different nav: Dashboard, Analytics, Users, Billing, Reports, Settings. Max-width 1400px.

PAGE STRUCTURE:

1. ADMIN HERO HEADER (dark navy background)
- Left: 'Admin Dashboard' title (28px bold white)
- Right: signed-in admin info + avatar + 'Platform Overview' scope label
- Subtitle: 'Platform-wide metrics and activity'

2. PLATFORM KPI GRID (6 cards, 6-column)
- Total Users: count + '↑ X this week' delta badge (green)
- Active Users: count + percentage
- Total Trades: count across all users
- Trades Today: count + date
- Avg Trades/User: number + ratio
- New Users (7d): count + trend
- Style: white surface, 16px radius, compact, 12px padding

3. ACTIVITY CHARTS (2-column, full-width)

  3A. USER GROWTH (white card)
  - Header: 'User Growth' + period chips (7D · 30D · 90D · ALL)
  - Line chart: Recharts LineChart, new users per day
  - Color: primary blue line
  - Y-axis: user count, X-axis: dates

  3B. TRADE VOLUME (white card)
  - Header: 'Trade Volume' + same period chips
  - Line chart: trades per day, primary blue line
  - Y-axis: trade count

4. DISTRIBUTION CHARTS (2-column)

  4A. USER STATUS (white card)
  - Header: 'User Status'
  - Donut chart: Active (green) vs Inactive (gray) vs Disabled (red)
  - Legend: ● Active (X) · ● Inactive (X) · ● Disabled (X)
  - Center: total users count

  4B. PLAN DISTRIBUTION (white card)
  - Header: 'Plan Distribution'
  - Donut chart: Standard (gray) vs Pro (blue) vs Admin (purple)
  - Legend: ● Standard (X) · ● Pro (X) · ● Admin (X)
  - Center: total users count

5. TOP SYMBOLS + TOP SETUPS + TOP MISTAKES (3-column)

  Each: white card, horizontal bar chart (Recharts BarChart)
  - Top Symbols: top 5 symbols by trade count
  - Top Setups: top 5 setups by trade count
  - Top Mistakes: top 5 mistakes by frequency

6. RECENT ACTIVITY (2-column)

  6A. RECENT TRADES TABLE (white card)
  - Header: 'Recent Trades'
  - Columns: User | Symbol | Direction | Result | PnL | Date
  - Direction badges: BUY (blue) / SELL (red)
  - Result badges: WIN (green) / LOSS (red) / BE (amber)
  - Max 10 rows, compact (40px rows)

  6B. RECENT REGISTRATIONS (white card)
  - Header: 'Recent Registrations'
  - Columns: User | Email | Plan | Joined | Status
  - Status badges: Active (green) · Pending (amber) · Disabled (red)
  - Max 10 rows

7. SYSTEM HEALTH GRID (3×3 grid, white cards)
- Header: 'System Health'
- 9 metric cards in a 3×3 grid:
  · API Latency: '42ms' + 'Healthy' badge (green)
  · Database: 'Healthy' (green)
  · File Storage: 'Healthy' (green)
  · Email Service: 'Healthy' (green)
  · AI Service: 'Operational' (green)
  · Webhook Processing: '42 queued' (amber)
  · API Uptime: '99.9%' (green)
  · Last Backup: '2 hours ago' (green)
  · Active Sessions: '147' (blue)
- Each card: metric name (muted, 12px) + value (bold, 18px) + status dot (green/amber/red)

DESIGN NOTES:
- Admin pages: slightly darker feel (more navy, more contrast)
- Hero header: dark navy for authority
- Period chips on charts for dynamic filtering
- Charts: Recharts throughout
- Card radius: 16px, font: Inter, primary: #2563EB

Generate complete HTML/CSS that translates to Next.js + Tailwind CSS + Recharts."
```

### Step 2: Implement Admin Dashboard

**File:** `src/app/(app)/admin/page.tsx`

**API Calls:**
```ts
// GET /api/admin/metrics
// Response: { totalUsers, activeUsers, totalTrades }

// GET /api/admin/analytics
// Response: { totalUsers, activeUsers, totalTrades, winTrades, lossTrades, winRate, totalPnl, topSymbols: [...], topSetups: [...], topMistakes: [...] }
```

**Components to build:**
- `AdminDashboardPage` — main page
- `AdminHero` — dark header
- `AdminKpiGrid` — 6-metric grid
- `UserGrowthChart` — line chart
- `TradeVolumeChart` — line chart
- `UserStatusDonut` — donut chart
- `PlanDistributionDonut` — donut chart
- `TopSymbolsChart` — horizontal bar chart
- `TopSetupsChart` — horizontal bar chart
- `TopMistakesChart` — horizontal bar chart
- `RecentTradesTable` — latest trades
- `RecentRegistrationsTable` — latest users
- `SystemHealthGrid` — 9-metric grid

**Admin Access Guard:**
```tsx
// src/components/auth/AdminGuard.tsx
"use client";
export function AdminGuard({ children }: { children: React.ReactNode }) {
  const { user } = useAuthStore();
  if (user?.role !== "ADMIN") {
    redirect("/dashboard");
  }
  return <>{children}</>;
}
```

---

## Stitch MCP Prompt

Use the prompt from Step 1 above.

---

## Verification

1. Navigate to `/admin` as ADMIN → dashboard loads
2. Navigate to `/admin` as regular USER → redirects to `/dashboard`
3. All KPI cards show correct values
4. All 7 charts render with data
5. Period chips switch chart data
6. Recent trades + registrations tables show data
7. System health grid shows metrics
8. Admin sidebar navigation works
9. No console errors

---

## Notes

- Admin routes must be protected — check `user.role === "ADMIN"` on every admin page
- Create `AdminGuard` wrapper component
- Use React Query to fetch admin data
- Period chips update the API request params
- System health data may be hardcoded or fetched — if not available from API, show placeholder "Operational" status
