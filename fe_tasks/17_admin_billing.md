# Task 17: Admin Billing — Finance Operations

## Objective

Build the Admin Billing page — platform-wide billing and finance operations for administrators. Shows revenue metrics, subscription management, invoice history, and billing alerts.

---

## What to Do

### Step 1: Use Stitch to Generate Full Page Design

Call the Stitch MCP:

```
Prompt: "Generate a complete admin billing and finance operations page for TradeJournal — a trading journal SaaS app. Design requirements:

LAYOUT: Authenticated app shell with admin sidebar. Max-width 1280px.

PAGE STRUCTURE:

1. TOOLBAR
- 'Finance Operations' heading (28px bold)
- Period chips: 7D · 30D · 90D · ALL (active = blue fill pill)

2. FINANCE KPI GRID (8 cards, 4-column, 2 rows)
- Monthly Revenue: $X,XXX USD (large number, green color)
- MRR (Monthly Recurring Revenue): $X,XXX
- ARPU (Avg Revenue Per User): $X.XX
- Active Pro Users: count
- Trial Users: count (amber color)
- Conversion Rate: XX% (percentage, blue)
- Failed Payments: count (red)
- Churned Subscriptions: count (red)
- Style: white surface, 16px radius, 16px padding, gap 16px

3. REVENUE CHART (white card, full-width)
- Header: 'Revenue Trend' + same period chips
- Line chart: Recharts LineChart, revenue in USD per day/week/month
- Color: green line with gradient fill
- Y-axis: USD amount, X-axis: time period
- Reference area for target line (optional)

4. PLAN MIX + PAYMENT STATUS (2-column)

  4A. PLAN MIX (white card)
  - Header: 'Plan Mix'
  - Donut chart: Standard (gray) vs Pro (blue)
  - Center: total active users
  - Legend below

  4B. PAYMENT STATUS (white card)
  - Header: 'Payment Status'
  - Donut chart: Active (green) vs Trialing (blue) vs Past Due (red) vs Canceled (gray)
  - Legend below

5. BILLING ALERTS SECTION (3 cards, horizontal)

  5A. FAILED PAYMENTS (white card, red left border)
  - Header: 'Failed Payments' + count badge (red)
  - List of recent failures:
    · user@email.com · Mar 15, 2026 · $19.00 · Retry button
    · user2@email.com · Mar 14, 2026 · $19.00 · Retry button
  - Each row: email + date + amount + 'Retry Payment' button (small primary)
  - Empty state: 'No failed payments'

  5B. UPCOMING EXPIRATIONS (white card, amber left border)
  - Header: 'Upcoming Expirations' + count badge (amber)
  - List:
    · user@email.com · Expires Mar 20 · 5 days left
    · user2@email.com · Expires Mar 18 · 3 days left
  - Each row: email + expiry date + days remaining (amber if < 7 days)
  - 'Extend Trial' button per row

  5C. RECENT UPGRADES/DOWNGRADES (white card, blue left border)
  - Header: 'Recent Plan Changes'
  - List:
    · user@email.com · Standard → Pro · Mar 15, 2026
    · user2@email.com · Pro → Standard · Mar 14, 2026 (downgrade, red)
  - Upgrade: green arrow up icon
  - Downgrade: red arrow down icon

6. SUBSCRIPTIONS TABLE (white card, full-width)
- Header: 'Subscriptions'
- Columns: User | Plan | Status | Start Date | Billing Cycle | Next Billing | Amount | Payment Status | Actions
- Status badges: Active (green) · Trialing (blue) · Past Due (red) · Canceled (gray)
- Payment Status badges: Paid (green) · Pending (amber) · Failed (red)
- Actions dropdown (three-dot):
  · Retry Payment (if failed)
  · Extend Trial (if trialing)
  · Change Plan
  · Cancel Subscription (danger)
- Sortable columns: User, Plan, Amount, Status

7. INVOICE HISTORY TABLE (white card, full-width)
- Header: 'Invoice History'
- Columns: User | Invoice ID | Amount | Method | Currency | Date | Status | Reference | Download
- Status badges: Paid (green) · Pending (amber) · Failed (red) · Refunded (purple)
- Download: link icon button
- Search/filter: by user or invoice ID

DESIGN NOTES:
- Financial pages: clean, professional, numbers-forward
- Alert cards: left border color coding (red/amber/blue)
- Card radius: 16px, font: Inter, primary: #2563EB

Generate complete HTML/CSS that translates to Next.js + Tailwind CSS + Recharts."
```

### Step 2: Implement Admin Billing Page

**File:** `src/app/(app)/admin/billing/page.tsx`

**API Calls:**
```ts
// GET /api/admin/metrics
// Response: { totalUsers, activeUsers, totalTrades }

// GET /api/admin/analytics
// Response: { totalUsers, activeUsers, totalTrades, winTrades, lossTrades, winRate, totalPnl, topSymbols, topSetups, topMistakes }

// NOTE: GET /api/admin/billing — NOT YET IMPLEMENTED in backend.
// → Use /api/admin/analytics for platform-level metrics.
// → Use /api/admin/users for per-user subscription data.
// NOTE: POST retry-payment and POST extend-trial — NOT YET IMPLEMENTED.
// → Implement UI with toast: "This feature requires backend implementation."
```

**Components to build:**
- `AdminBillingPage` — main page
- `FinanceKpiGrid` — 8-metric grid
- `RevenueTrendChart` — line chart
- `PlanMixDonut` — donut chart
- `PaymentStatusDonut` — donut chart
- `FailedPaymentsCard` — alert card with retry buttons
- `UpcomingExpirationsCard` — alert card
- `RecentPlanChangesCard` — alert card
- `SubscriptionsTable` — full subscription table
- `InvoiceHistoryTable` — invoice table

---

## Stitch MCP Prompt

Use the prompt from Step 1 above.

---

## Verification

1. Navigate to `/admin/billing` as admin → page loads
2. All finance KPIs show correct values
3. Revenue chart renders
4. Both donut charts render
5. All 3 alert cards show data
6. Subscriptions table shows all data
7. Invoice history table with downloads works
8. Non-admin redirected
9. No console errors
