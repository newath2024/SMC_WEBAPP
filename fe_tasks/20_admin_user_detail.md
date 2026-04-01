# Task 20: Admin User Detail — Full User Inspection

## Objective

Build the Admin User Detail page — where admins inspect a single user's full profile, trading activity, behavior summary, moderation actions, and admin notes.

---

## What to Do

### Step 1: Use Stitch to Generate Full Page Design

Call the Stitch MCP:

```
Prompt: "Generate a complete admin user inspection detail page for TradeJournal — a trading journal SaaS app. Design requirements:

LAYOUT: Authenticated app shell with admin sidebar. Max-width 1280px.

PAGE STRUCTURE:

1. PAGE HEADER (dark navy hero)
- Left: '← Back to Users' ghost link (white)
- Center: 'User Inspection' label
- Right: 'Jump to Trades →' primary ghost button (white border)

2. PROFILE CARD (white surface, 16px radius, full-width)
- Layout: avatar left + info center + badges right
- Avatar: large circle (80px), initials, colored by role
- Info:
  · Username: 'johntrader' (24px bold)
  · Email: john@example.com
  · Member since: 'Jan 15, 2024'
  · Last active: '2 hours ago' (green)
- Right side: badges:
  · Role: Admin (purple) or User (gray)
  · Plan: Pro (blue) or Standard (gray)
  · Status: Active (green) or Disabled (red)

3. MODERATION ACTIONS (white card, full-width)
- 6 action buttons in a row:
  · 'Disable Account' (red outlined button) [or 'Enable Account' if disabled]
  · 'Change Role' (dropdown button: User ↔ Admin)
  · 'Reset Password' (secondary outlined)
  · 'Upgrade to Pro' (primary blue) [if Standard]
  · 'Extend Trial' (amber outlined) [if trialing]
  · 'Delete Account' (red text button)
- Separator line between general actions and destructive ones
- Confirmation inline: each destructive action shows inline confirm (replace button text with 'Confirm?' + 'Yes' + 'No')

4. USAGE METRICS (6 cards, 3-column, 2 rows)
- Total Trades: count
- Win Rate: percentage + small chart sparkline
- Avg R Multiple: signed number
- Total PnL: signed (green/red)
- Last Trade: relative date
- Mistakes Logged: count
- Style: white surface, 16px radius, compact, gap 12px

5. BEHAVIOR SUMMARY (4 cards, 4-column)
- Most Traded Symbol: 'XAUUSD' + count badge
- Most Used Setup: 'SMC BOS' + count badge
- Most Common Mistake: 'FOMO' + count badge
- Preferred Session: 'London' + badge
- Style: white surface, 16px radius, compact

6. RECENT TRADES TABLE (white card, full-width)
- Header: 'Recent Trades' + count badge
- Columns: Symbol | Direction | Result | PnL | R Multiple | Entry Time | Actions
- Direction badges: BUY (blue) / SELL (red)
- Result badges: WIN (green) / LOSS (red) / BE (amber)
- PnL: signed, colored
- Actions: 'View Trade' link → opens trade detail (could be modal or new tab)
- Max 10 rows, compact

7. ACTIVITY TIMELINE (white card, full-width)
- Header: 'Activity Timeline'
- Vertical timeline:
  · Mar 15, 2026 — Logged trade XAUUSD BUY (Win +1.2R)
  · Mar 14, 2026 — Updated profile settings
  · Mar 12, 2026 — Generated AI review for trade EURUSD SELL
  · Mar 10, 2026 — Imported 15 trades from MT5
  · Mar 8, 2026 — Created setup 'ICT OB'
  · Feb 28, 2026 — Password changed
  · Jan 15, 2024 — Account created
- Each entry: date (bold) + activity description + optional icon
- Icon per type: trade (chart icon) · profile (user icon) · AI (sparkle) · import (upload) · setup (flag)
- Vertical line connecting entries

8. ADMIN NOTES (white card, full-width)
- Header: 'Admin Notes' + note count badge
- Textarea: 'Add internal notes about this user...'
- Notes are internal — not visible to the user
- 'Save Note' primary button
- Below: saved notes displayed as list (timestamp + text, newest first)
- Each saved note: timestamp + text + 'Edit' / 'Delete' small text buttons
- Edit: inline textarea replaces text
- Delete: removes note with confirmation

DESIGN NOTES:
- Admin inspection: thorough, organized, clear hierarchy
- Hero header is dark for authority
- Behavior summary cards give quick identity of user
- Timeline is a great visualization of user journey
- Admin notes are private — clearly marked as internal
- Card radius: 16px, font: Inter, primary: #2563EB

Generate complete HTML/CSS that translates to Next.js + Tailwind CSS."
```

### Step 2: Implement Admin User Detail Page

**File:** `src/app/(app)/admin/users/[id]/page.tsx`

**API Calls:**
```ts
// GET /api/admin/users/{id}
// Response: AdminUserDetail

// GET /api/admin/users/{id}/trades
// Response: Trade[] (recent trades for this user) — NOTE: endpoint may not exist; show "No trades" if 404

// POST /api/admin/users/{id}/toggle-active  ✓ EXISTS
// POST /api/admin/users/{id}/upgrade        ✓ EXISTS
// DELETE /api/admin/users/{id}              ✓ EXISTS

// NOTE: POST /api/admin/users/{id}/change-role — NOT YET IMPLEMENTED.
// Show "Coming soon" toast for role change action.
// NOTE: Admin notes — store in React state (component-local) for now.
// No dedicated endpoint exists yet. Will need /api/admin/users/{id}/notes endpoint in future.
```

**Components to build:**
- `AdminUserDetailPage` — main page
- `UserProfileCard` — avatar + info + badges
- `ModerationActions` — 6 action buttons
- `InlineConfirm` — inline confirmation for destructive actions
- `UsageMetrics` — 6-metric grid
- `BehaviorSummary` — 4-metric grid
- `RecentTradesTable` — user's recent trades
- `ActivityTimeline` — vertical timeline
- `AdminNotes` — notes section with CRUD

**Activity Timeline:**
```tsx
// Derive timeline from recent events:
// - Recent trades: API response
// - Profile updates: if available from API
// - AI reviews: if available from API
// - Account creation: user.createdAt
// Order by date descending
```

---

## Stitch MCP Prompt

Use the prompt from Step 1 above.

---

## Verification

1. Navigate to `/admin/users/{id}` as admin → user detail loads
2. Profile card shows correct user info
3. All moderation action buttons work
4. Disable/Enable toggles correctly
5. Role change works
6. Usage metrics show correct values
7. Behavior summary shows most traded symbol/setup/mistake/session
8. Recent trades table shows trades
9. Activity timeline renders correctly
10. Admin notes: add → appears in list → edit → updates → delete → removes
11. "Jump to Trades" links to filtered trades
12. Non-admin redirected
13. No console errors
