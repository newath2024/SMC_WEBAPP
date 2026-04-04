# Task 10: Weekly Trading Coach Report [[newly_created]]

> **[[newly_created]]** Backend REST endpoint implemented: `GET /api/reports/weekly`
> Backend file: `src/main/java/com/tradejournal/analytics/controller/ApiWeeklyReportController.java`

## Objective

Build the Weekly Trading Coach Report page — a dedicated weekly performance review page with AI-generated insights, ranked mistake analysis, and actionable improvement plan.

---

## What to Do

### Step 1: Use Stitch to Generate Full Page Design

Call the Stitch MCP:

```
Prompt: "Generate a complete weekly trading coach report page for TradeJournal — a trading journal SaaS app. This is a coaching/insights page, not a data-heavy dashboard. Design requirements:

LAYOUT: Authenticated app shell (sidebar + main content). Centered single-column, max-width 900px.

PAGE STRUCTURE:

1. PAGE HEADER (centered)
- Heading: 'Weekly Trading Coach' (32px bold)
- Subtitle: 'Mar 10 – Mar 16, 2026' (period dates, muted text)
- Badge: 'Week 11 · 2026' (small pill)

2. METRICS ROW (4 chips in a horizontal row, centered)
- Window: 'Mar 10–16'
- Trades: '23 trades'
- Avg Process: '74/100' (with color: green ≥70, amber ≥40, red <40)
- Reviewed: '19/23' (reviewed count / total)

3. SUMMARY CARD (white card, 16px radius, full-width)
- Header: 'Summary' with a green checkmark icon
- Paragraph: Bold opening sentence summarizing the week, e.g. 'A solid week overall — your process improved but revenge trading remains a concern.'
- Below: Confidence note in amber banner: 'Based on 19 reviewed trades · High confidence'

4. 2×2 INSIGHT GRID (2 columns, 2 rows, full-width)

  CARD 1: KEY FINDINGS (top-left, white surface, blue left border)
  - Header: 'Key Findings' with target icon
  - Bullet list (3–4 items):
    · London session continues to be your strongest — 78% win rate
    · 3 trades taken without pre-market analysis, all resulted in losses
    · Position sizing was consistent across 85% of trades
    · R multiples improved vs previous week (+0.3R avg)
  - Style: white surface, 16px radius, blue left border (4px)

  CARD 2: TOP MISTAKES (top-right, white surface, red left border)
  - Header: 'Top Mistakes This Week' with alert icon
  - Ranked list with number badges:
    1. Revenge Trading — 3 trades, -2.1R total impact
    2. No Pre-Market Plan — 3 trades, -1.8R total impact
    3. FOMO Entry — 2 trades, -0.9R total impact
    4. Overtrading — 1 trade, -0.4R total impact
  - Each row: rank circle (number, colored), mistake name (bold), trade count + impact
  - Style: white surface, red left border (4px)

  CARD 3: IMPROVEMENTS (bottom-left, white surface, green left border)
  - Header: 'What Went Well' with thumbs-up icon
  - Bullet list with green checkmark icons:
    · Entry timing improved — avg entry rating 4.1/5
    · HTF bias alignment at 82% (up from 74%)
    · All London trades followed the setup rules
    · Risk management consistent — no outsized losses
  - Style: white surface, green left border (4px)

  CARD 4: NEXT WEEK PLAN (bottom-right, white surface, amber left border)
  - Header: 'Next Week Focus' with lightbulb icon
  - Numbered action items:
    1. Write pre-market analysis before every trading session
    2. Add 5-minute cooldown rule after any loss
    3. Focus on London session setups only (skip Asia noise)
    4. Review 3 revenge trading examples from this week
  - Below items: 'Success criteria: Reduce revenge trades to 0 next week'
  - Style: white surface, amber left border (4px)

5. PROCESS SCORE TREND (white card, full-width)
- Header: 'Process Score Trend'
- Small Recharts LineChart showing daily or weekly process score over last 8 weeks
- Reference line at 70 (good threshold)
- Dots on each data point with tooltips
- Below chart: 'Avg: 74 · Trend: ↗ Improving (+3 vs last week)'

6. BOTTOM NAV
- Left: '← Back to Dashboard' ghost link
- Right: '← Back to Reports' ghost link

DESIGN NOTES:
- Coaching feel: clear, actionable, supportive tone
- 2×2 grid is the hero of the page — make it visually prominent
- Numbered ranks: circle badges with number inside (1, 2, 3...)
- Left border accent on each card gives color coding without being overwhelming
- Confident spacing — generous padding inside cards (24px)
- Card radius: 16px
- Background: #FAFBFC, Surface: #FFFFFF
- Font: Inter

Generate complete HTML/CSS that translates to Next.js + Tailwind CSS + Recharts."
```

### Step 2: Implement Weekly Report Page

**File:** `src/app/(app)/weekly-report/page.tsx`

**API Call:**
```ts
// GET /api/reports/weekly
// Response: WeeklyCoachReport object (see below)
// Requires Pro plan — returns 403 for non-Pro users.
// Optional: ?userId=<uuid> (admin-only, to view another user's report)
// Optional: ?periodEnd=2026-03-15 (defaults to today)

interface WeeklyCoachReport {
  startDate: string;         // e.g. "2026-03-10"
  endDate: string;           // e.g. "2026-03-16"
  totalTrades: number;
  avgProcessScore: number | null;
  reviewedTrades: number;
  manualReviewedTrades: number;
  symbolCount: number;
  sessionCount: number;
  empty: boolean;
  summary: string;
  keyFindings: string[];
  topMistakes: { rank: number; title: string; detail: string }[];
  improvements: string[];
  nextWeekPlan: string[];
  confidenceNote: string;
}
```

**Components to build:**
- `WeeklyReportPage` — main page
- `WeeklyReportHeader` — page title + period info
- `WeeklyMetricsRow` — 4 metric chips
- `WeeklySummaryCard` — summary paragraph + confidence note
- `KeyFindingsCard` — findings list with icon
- `TopMistakesCard` — ranked mistake list with badges
- `ImprovementsCard` — positive findings list
- `NextWeekPlanCard` — action items list
- `ProcessScoreTrend` — line chart of weekly scores
- `WeeklyReportNav` — back navigation

**Data Derivation:**
The backend now provides a dedicated `/api/reports/weekly` endpoint that returns the full coaching report.
No client-side derivation needed — use the response fields directly:
- `keyFindings` → render as bullet list
- `topMistakes` → render as ranked list with number badges
- `improvements` → render as bullet list
- `nextWeekPlan` → render as numbered action items
- `confidenceNote` → render below summary card

---

## Stitch MCP Prompt

Use the prompt from Step 1 above.

---

## Verification

1. Navigate to `/weekly-report` — shows current week report
2. All 4 insight cards display correctly
3. Ranked mistakes show correct order and data
4. Process score trend chart renders
5. "Back to Dashboard" links work
6. "Back to Reports" links work
7. No console errors
