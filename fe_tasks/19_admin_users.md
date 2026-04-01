# Task 19: Admin User Management

## Objective

Build the Admin User Management page — where admins view, filter, and manage all platform users. Includes search, role/plan/status filters, pagination, and per-user action dropdowns.

---

## What to Do

### Step 1: Use Stitch to Generate Full Page Design

Call the Stitch MCP:

```
Prompt: "Generate a complete admin user management page for TradeJournal — a trading journal SaaS app. Design requirements:

LAYOUT: Authenticated app shell with admin sidebar. Max-width 1280px.

PAGE STRUCTURE:

1. ADMIN HERO
- Left: 'User Management' heading (28px bold)
- Right: user count badge '142 users' + 'Create Admin' primary button (opens email invite or form)
- Subtitle: 'Manage all platform users, roles, and permissions'

2. METRICS ROW (5 cards, 5-column)
- Total Users: count
- Active Users: count (green)
- Inactive Users: count (gray)
- Admin Accounts: count (purple)
- Flagged Users: count (red)
- Style: white surface, 16px radius, compact, gap 12px

3. FILTER TOOLBAR (white card, 16px radius)
- Search input: magnifying glass icon + placeholder 'Search by username or email...'
  → live filter, debounced, client-side
- Role dropdown: All · Admin · User
- Status dropdown: All · Active · Inactive · Disabled
- Plan dropdown: All · Standard · Pro
- Sort by: dropdown (Newest · Oldest · Most Trades · Alphabetical)
- 'Clear Filters' text link (appears when filters active)

4. USERS TABLE (white card, 16px radius, full-width)
Header row:
  User | Email | Role | Plan | Status | Trades | Last Active | Created | Actions

Columns:
- User: avatar circle (initials, colored by role) + username (bold)
- Email: muted text, small
- Role: Admin badge (purple pill) or User badge (gray pill)
- Plan: Pro badge (blue pill) or Standard badge (gray pill)
- Status: Active badge (green) · Inactive badge (gray) · Disabled badge (red)
- Trades: number
- Last Active: formatted date/time (e.g. '2 hours ago' or 'Mar 15, 2026')
  → color: green if < 7 days, amber if 7-30 days, red if > 30 days
- Created: formatted date
- Actions: three-dot dropdown button

Actions dropdown:
- View Profile → navigates to /admin/users/{id}
- Toggle Active / Disable Account (contextual based on current status)
- Enable Account (if disabled)
- Upgrade to Pro → POST /api/admin/users/{id}/upgrade
- Promote to Admin → POST (sets role = ADMIN)
- Downgrade to User → POST (sets role = USER)
- Reset Password → sends password reset email
- Delete Account → opens delete confirmation modal (DANGER — red)

5. DELETE USER MODAL
- Overlay + centered modal (max-width 440px)
- Title: 'Delete Account' (red)
- Warning icon (red)
- Message: 'Are you sure you want to delete user [username]? This will permanently delete all their trades, reviews, and data. This action cannot be undone.'
- Warning: 'User has X trades and Y images that will be deleted.'
- 'Cancel' ghost button
- 'Delete Account' danger button (red)

6. PAGINATION (bottom)
- Left: 'Showing 1–50 of 142 users'
- Right: Previous / numbered pages / Next
- 10 users per page

7. EMPTY STATE (when filters return no users)
- Illustration: user/person icon
- Heading: 'No users found'
- Subtext: 'Try adjusting your filters or search query.'
- 'Clear all filters' button

DESIGN NOTES:
- User management: clean table, clear status indicators
- Avatar initials: use first 2 letters of username, colored by role (admin = purple, user = blue)
- Status color coding is critical: active = green, inactive = gray, disabled = red
- Last active: time-ago format with color coding
- Delete modal: very clear danger messaging
- Card radius: 16px, font: Inter, primary: #2563EB

Generate complete HTML/CSS that translates to Next.js + Tailwind CSS."
```

### Step 2: Implement Admin Users Page

**File:** `src/app/(app)/admin/users/page.tsx`

**API Calls:**
```ts
// GET /api/admin/users
// Response: AdminUser[]
// Query params: search, role, status, plan, sort

// GET /api/admin/users/{id}
// Response: AdminUserDetail

// POST /api/admin/users/{id}/toggle-active  ✓ EXISTS
// POST /api/admin/users/{id}/upgrade        ✓ EXISTS
// DELETE /api/admin/users/{id}              ✓ EXISTS

// NOTE: POST promote/downgrade/reset-password — NOT YET IMPLEMENTED in backend.
// → Build the UI for these actions but show "Coming soon" toast when triggered.
// → Role management (promote to Admin / demote to User) — backend not yet available.
```

**Components to build:**
- `AdminUsersPage` — main page
- `AdminUsersHero` — header + create admin button
- `AdminUsersMetrics` — 5-metric row
- `AdminUsersFilter` — search + dropdowns
- `UsersTable` — main data table
- `UserRow` — individual row with avatar + badges + actions dropdown
- `UserAvatar` — colored avatar with initials
- `ActionsDropdown` — three-dot menu with all actions
- `DeleteUserModal` — confirmation modal
- `UsersPagination` — pagination controls

---

## Stitch MCP Prompt

Use the prompt from Step 1 above.

---

## Verification

1. Navigate to `/admin/users` as admin → page loads
2. All users show in table with correct data
3. Search filters users in real-time
4. Role/Status/Plan dropdowns filter correctly
5. Sort changes table order
6. Actions dropdown shows all 7+ actions
7. Upgrade to Pro works → badge changes to Pro
8. Toggle active works → status badge changes
9. Delete account modal shows → confirm → user removed
10. Pagination works (10 per page)
11. Non-admin redirected
12. No console errors
