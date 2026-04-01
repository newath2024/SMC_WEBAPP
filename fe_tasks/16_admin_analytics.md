# Task 16: Admin Analytics — Platform Deep Dive

## Objective

Build the Admin Analytics page — platform-wide analytical view with user retention cohort table, user activity monitoring, suspicious account flags, and trading behavior analysis.

---

## What to Do

### Step 1: Use Stitch to Generate Full Page Design

Call the Stitch MCP:

```
Prompt: "Generate a complete admin analytics page for TradeJournal — a trading journal SaaS app. Design requirements:

LAYOUT: Authenticated app shell with admin sidebar. Max-width 1400px.

PAGE STRUCTURE:

1. TOOLBAR
- 'Platform Analytics' heading (28px bold)
- Period chips: 30D · 60D · 90D · ALL (active = blue fill pill)
- Right: refresh icon button

2. HERO INSIGHTS ROW (4 cards, 4-column)
- DAU: X daily active users (today)
- WAU: X weekly active users
- MAU: X monthly active users
- Top User Volume: 'UserX · 142 trades this month'
- Style: white surface, 16px radius, compact

3. CHARTS GRID (2-column)

  3A. ACTIVE USERS TREND (white card)
  - Header: 'Active Users Trend'
  - Line chart: DAU/WAU/MAU lines over time (3 lines, 3 colors)
  - Legend: ● DAU (blue) · ● WAU (green) · ● MAU (purple)

  3B. TRADES PER USER (white card)
  - Header: 'Trades Per User'
  - Bar chart (histogram): X-axis = trade count buckets (1-5, 6-10, 11-20, 21-50, 50+), Y-axis = number of users
  - Color: primary blue bars

  3C. SYMBOL POPULARITY (white card)
  - Header: 'Symbol Popularity'
  - Horizontal bar chart: symbol name on Y, trade count on X
  - Top 8 symbols

  3D. SETUP POPULARITY (white card)
  - Header: 'Setup Popularity'
  - Horizontal bar chart: setup name on Y, count on X
  - Top 8 setups

  3E. MISTAKE POPULARITY (white card)
  - Header: 'Mistake Frequency'
  - Horizontal bar chart: mistake name on Y, count on X

  3F. RESULT DISTRIBUTION (white card)
  - Header: 'Result Distribution'
  - Donut chart: WIN (green) · LOSS (red) · BE (amber)
  - Legend below

  3G. R MULTIPLE DISTRIBUTION (white card)
  - Header: 'R Multiple Distribution'
  - Bar chart histogram: R buckets

  3H. SESSION PERFORMANCE (white card)
  - Header: 'Session Performance' + toggle pills (AvgR · TotalPnL)
  - Bar chart: 3 sessions on X-axis

4. COHORT RETENTION TABLE (white card, full-width)
- Header: 'User Retention Cohort'
- Subtitle: 'Weekly cohort retention % — darker blue = higher retention'
- Table: rows = weekly cohorts (Week 0, Week 1, Week 2...), columns = Week 0 through Week 12
- Each cell: percentage value with blue heatmap coloring
  · 100% = darkest blue (#1E40AF)
  · 75% = medium blue (#3B82F6)
  · 50% = light blue (#93C5FD)
  · 25% = very light blue (#DBEAFE)
  · 0% = white
- Cell text: white when dark, dark when light
- Row hover: highlight entire row

5. TOP ACTIVE USERS TABLE (white card)
- Header: 'Top Active Users'
- Columns: User (avatar+name) | Email | Role | Plan | Trades | Last Active | Actions
- Actions: 'View Profile' link → /admin/users/{id}
- Max 20 rows

6. INACTIVE USERS TABLE (white card)
- Header: 'Inactive Users' + warning count badge
- Columns: User | Email | Role | Plan | Last Active | Days Inactive
- Days Inactive: colored (amber >30 days, red >60 days)
- Actions: 'View Profile' link

7. ABNORMAL ACTIVITY TABLE (white card)
- Header: 'Abnormal Activity' + red count badge
- Columns: User | Activity | Count | Severity | Date
- Severity: Low (yellow) · Medium (orange) · High (red) badges
- Rows: excessive daily trades, unusual hours, rapid-fire entries
- 'Jump to user' action link

8. SUSPICIOUS ACCOUNTS TABLE (white card)
- Header: 'Flagged Accounts' + red badge
- Columns: User | Reason | Flagged Date | Actions
- Actions: 'Review' button → admin user detail page
- Empty state if none: 'No suspicious accounts'

DESIGN NOTES:
- Data-heavy admin page — use smaller fonts (13px) for tables
- Cohort heatmap: use CSS background-color based on percentage value
- Severity badges: yellow/orange/red for Low/Medium/High
- Card radius: 16px, font: Inter, primary: #2563EB

Generate complete HTML/CSS that translates to Next.js + Tailwind CSS + Recharts."
```

### Step 2: Implement Admin Analytics Page

**File:** `src/app/(app)/admin/analytics/page.tsx`

**API Call:**
```ts
// GET /api/admin/analytics
// Response: AdminAnalytics (includes all platform-wide analytics)

// NOTE: Cohort retention table — if data not available from API, show "Insufficient data for cohort analysis" placeholder.
// NOTE: Active Users Trend (DAU/WAU/MAU lines) — derive from /api/admin/users if no dedicated endpoint exists.
```

---

## Stitch MCP Prompt

Use the prompt from Step 1 above.

---

## Verification

1. Navigate to `/admin/analytics` as admin → page loads
2. All charts render correctly
3. Cohort table heatmap renders with correct colors
4. All monitoring tables show data
5. Period chips work
6. "View Profile" links to correct user detail page
7. Non-admin users redirected
8. No console errors
