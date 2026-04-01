# Task 18: Admin Reports — Report Generation Center

## Objective

Build the Admin Reports page — a platform-wide reporting hub where admins generate and export 48 different report types across 4 categories (Performance, Risk, Process, Trading Behavior).

---

## What to Do

### Step 1: Use Stitch to Generate Full Page Design

Call the Stitch MCP:

```
Prompt: "Generate a complete admin reports generation page for TradeJournal — a trading journal SaaS app. Design requirements:

LAYOUT: Authenticated app shell with admin sidebar. Max-width 1280px.

PAGE STRUCTURE:

1. TOOLBAR
- 'Report Center' heading (28px bold)
- Filter form below (white card, compact):
  - From Date: date input
  - To Date: date input
  - User: dropdown (All Users, then user list)
  - Symbol: dropdown (All Symbols, then symbol list)
  - Setup: dropdown (All Setups)
  - Session: dropdown (All, Asia, London, NY)
  - Result: dropdown (All, Win, Loss, BE)
- Submit button: 'Apply Filters' primary

2. REPORT SECTIONS (4 sections, each with 12 report cards = 48 total)

SECTION 1: PERFORMANCE REPORTS
Header: 'Performance Reports' with chart-line icon
4 columns, gap 16px

12 report cards:
1. Equity Curve by User — Line chart of cumulative PnL per user
2. Win Rate Trends — Bar chart of win rate over time
3. R Multiple Distribution — Histogram of R multiples
4. Expectancy Analysis — Setup-by-setup expectancy table
5. Symbol Performance Ranking — Ranked table of symbols
6. Session Performance Breakdown — Session comparison
7. Day of Week Analysis — Weekday performance
8. Holding Time Analysis — Distribution of holding times
9. Timeframe Analysis — Performance by HTF
10. Consecutive Wins/Losses — Streak analysis
11. Time of Day Analysis — Performance by entry hour
12. Volume Analysis — Position size distribution

SECTION 2: RISK REPORTS
Header: 'Risk Reports' with shield-alert icon
12 cards, same layout:
1. Max Drawdown Analysis — Drawdown depth and duration
2. Risk/Reward Ratio Analysis — R distribution
3. Position Sizing Report — Lot size distribution
4. Loss Concentration — Which symbols/sessions cause biggest losses
5. Account Exposure — Per-symbol exposure limits
6. Risk-Adjusted Returns — Sharpe ratio equivalents
7. Loss Recovery Time — Avg time to recover from losses
8. Stop Loss Discipline — % trades with pre-set SL vs not
9. Trade Frequency Risk — Overtrading indicators
10. Correlation Analysis — Symbol correlation patterns
11. Account Risk Score — Composite risk score per user
12. Risk Events Log — Large drawdown events timeline

SECTION 3: PROCESS REPORTS
Header: 'Process Reports' with checklist icon
12 cards:
1. Process Score Distribution — Histogram of process scores
2. Pre-Trade Checklist Compliance — % trades with complete checklist
3. Setup Rule Adherence — % trades following setup rules
4. Mistake Frequency Report — Mistakes by type
5. Review Completion Rate — % trades with self-review
6. AI Review Insights — AI-generated observation summary
7. Psychology Score — Emotional discipline metrics
8. Entry Timing Quality — Entry vs plan rating
9. Exit Timing Quality — Exit vs plan rating
10. FOMO Trade Analysis — Trades taken without plan
11. Discipline Score — Composite discipline metrics
12. Improvement Trends — Process metrics over time

SECTION 4: TRADING BEHAVIOR
Header: 'Trading Behavior' with activity icon
12 cards:
1. Session Distribution — Trades per session pie
2. Trade Timing Patterns — Entry/exit hour heatmap
3. Overtrading Indicators — Users exceeding daily trade limits
4. Revenge Trading Patterns — Rapid re-entry after loss
5. Impulse vs Plan Trades — Ratio of planned vs impulse trades
6. Setup Diversity — Number of setups used per user
7. Symbol Diversity — Number of symbols traded per user
8. Win Rate Consistency — Win rate variance over time
9. Learning Velocity — Improvement rate in key metrics
10. Account Utilization — How much of available capital used
11. Trade Duration Trends — Avg holding time trends
12. Cross-Asset Correlation — Performance correlation with markets

REPORT CARD DESIGN (each card):
- White surface, 16px radius, subtle border
- Top: icon (small, muted color) + title (14px bold) in one line
- Below title: description (12px muted, 2 lines max)
- Bottom row (sticky):
  · 'Generate Report' button (full width, small, primary or ghost depending on state)
  · After generation: 'Export CSV' button (enabled, green tint) + 'Export Excel' button (enabled, green tint)
  · Before generation: both export buttons disabled (gray, cursor-not-allowed)
- Hover: subtle shadow lift
- Generated state: green checkmark badge top-right corner
- Error state: red warning icon if generation failed

GRID: 4 columns desktop, 2 columns tablet, 1 column mobile

DESIGN NOTES:
- Report cards are small but informative — pack info efficiently
- Use consistent icon set (Lucide React icons)
- Generated state clearly communicated with green badge
- Disabled export buttons until report is generated
- Card radius: 16px, font: Inter, primary: #2563EB

Generate complete HTML/CSS that translates to Next.js + Tailwind CSS."
```

### Step 2: Implement Admin Reports Page

**File:** `src/app/(app)/admin/reports/page.tsx`

**Components to build:**
- `AdminReportsPage` — main page
- `AdminReportsFilter` — filter form
- `ReportSection` — collapsible section with header
- `ReportCard` — individual report card with generate/export
- `ReportGrid` — responsive 4-column grid of cards

**Report Card State Machine:**
```tsx
type ReportState = "idle" | "generating" | "generated" | "error";

interface ReportCardData {
  id: string;
  title: string;
  description: string;
  icon: string;
  state: ReportState;
  data?: unknown;
}

// NOTE: "generating" state = client-side data processing, not an API call.
// Each report card transforms /api/admin/analytics data into its specific format.
```

**Behavior:**
- NOTE: The 48 report types are **client-side derivations** from `GET /api/admin/analytics` data.
  No separate report generation endpoints exist. "Generate Report" triggers client-side data processing.
- Click "Generate Report" → process data client-side → set state "generating" → on success set "generated"
- After "generated": Export CSV button becomes enabled, Export Excel shows "Coming soon" (no Excel generation endpoint)
- Export CSV → generate CSV client-side using the processed data
- Export Excel → downloads Excel file (if supported)
- Use React Query to manage report generation state

---

## Stitch MCP Prompt

Use the prompt from Step 1 above.

---

## Verification

1. Navigate to `/admin/reports` as admin → page loads with all 48 report cards
2. Filter form applies filters to all reports
3. Click "Generate Report" on a card → loading state → success state
4. After generation: Export CSV and Excel buttons enabled
5. Click Export CSV → file downloads
6. Click Export Excel → file downloads
7. Generated badge shows on success
8. 4 sections collapsible/expandable
9. Non-admin redirected
10. No console errors
