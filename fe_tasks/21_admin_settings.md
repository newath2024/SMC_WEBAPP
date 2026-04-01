# Task 21: Admin Settings — Platform Configuration

## Objective

Build the Admin Settings page — where platform admins configure system-wide settings across 6 tabs: Platform, Trading Controls, Subscription, Security, Maintenance, and Feature Flags.

---

## What to Do

### Step 1: Use Stitch to Generate Full Page Design

Call the Stitch MCP:

```
Prompt: "Generate a complete admin platform settings page for TradeJournal — a trading journal SaaS app. Design requirements:

LAYOUT: Authenticated app shell with admin sidebar. Custom settings layout — horizontal tab bar at top + content area below. Max-width 900px (centered).

PAGE STRUCTURE:

1. PAGE HEADER
- 'Platform Settings' heading (28px bold)
- Subtitle: 'Configure platform-wide settings and features'

2. TAB NAVIGATION (horizontal pills, sticky below header)
- 6 tabs in a row:
  · Platform (building icon)
  · Trading Controls (sliders icon)
  · Subscription (credit-card icon)
  · Security (shield icon)
  · Maintenance (wrench icon)
  · Feature Flags (toggle icon)
- Active tab: primary blue bottom border (3px) + blue text
- Inactive tab: muted text, hover = slight blue tint
- Sticky: position sticky, white surface, border-bottom, z-index 5

--- TAB 1: PLATFORM ---
Card: white surface, 16px radius, full-width
Fields:
- Platform Name: text input (default: 'TradeJournal')
- Support Email: email input
- Support URL: url input
- Timezone: select dropdown (IANA timezones)
- Default Currency: select (USD, EUR, GBP, JPY, AUD)
- Max Upload Size (MB): number input (default: 10)
- Logo URL: url input
- Favicon URL: url input
Footer: 'Save Platform Settings' primary button

--- TAB 2: TRADING CONTROLS ---
Card: white surface, 16px radius, full-width
Fields:
- Default Risk Percent: number input (default: 1)
- Default Account Size: number input (default: 10000)
- Risk Calculation Mode: radio (Fixed % · Fixed $)
- Auto-calculate R Multiple: checkbox toggle (default: on)
- Allow Manual PnL Edit: checkbox toggle
- Max Trades Per Day: number input (default: 10)
- Enforce Stop Loss Required: checkbox toggle
Footer: 'Save Trading Controls' primary button

--- TAB 3: SUBSCRIPTION ---
Card: white surface, 16px radius, full-width
Two sub-sections:

STANDARD PLAN LIMITS:
- Max Trades per Month: number input (default: 100)
- Max Setups: number input (default: 10)
- Max Screenshots: number input (default: 50)
- Analytics Access: checkbox toggle

PRO PLAN LIMITS:
- Max Trades per Month: number input (default: unlimited)
- Max Setups: number input (default: 50)
- Max Screenshots: number input (default: 200)
- Analytics Access: checkbox toggle (default: on)
- AI Reviews per Month: number input
Footer: 'Save Subscription Limits' primary button

--- TAB 4: SECURITY ---
Card: white surface, 16px radius, full-width
Fields:
- Enable Registration: checkbox toggle (default: on)
- Require Email Verification: checkbox toggle
- Max Login Attempts: number input (default: 5)
- Session Timeout (minutes): number input (default: 60)
- Password Min Length: number input (default: 8)
- Enable Two-Factor Auth: checkbox toggle (default: off)
- Enable IP Blocklist: checkbox toggle
Footer: 'Save Security Settings' primary button

--- TAB 5: MAINTENANCE ---
Card: white surface, 16px radius, full-width
3 job cards in a row:

Job Card 1: 'Rebuild Analytics Cache'
- Description: 'Recalculate all analytics data from trade history'
- Last run: 'Mar 15, 2026 · 14:32'
- Status badge: 'Healthy' (green) or 'Running' (blue) or 'Failed' (red)
- 'Run Now' primary button (shows spinner while running)

Job Card 2: 'Clean Unused Images'
- Description: 'Remove orphaned images not attached to any trade'
- Last run: 'Mar 10, 2026 · 09:15'
- Space saved: '2.3 GB freed'
- 'Run Now' button

Job Card 3: 'Database Backup'
- Description: 'Create a full database snapshot'
- Last run: 'Mar 15, 2026 · 02:00'
- Backup size: '145 MB'
- 'Run Now' button

--- TAB 6: FEATURE FLAGS ---
Card: white surface, 16px radius, full-width
5 feature toggle rows (each: icon + name + description + toggle switch):

1. AI Analytics (sparkle icon)
   'Enable AI-powered chart analysis and trade review generation'
   [Toggle ON/OFF]

2. Trade Image Upload (image icon)
   'Allow users to upload chart screenshots to trades'
   [Toggle ON/OFF]

3. Mistake Tagging (tag icon)
   'Enable mistake tracking and discipline analysis'
   [Toggle ON/OFF]

4. Public Profile (globe icon)
   'Allow users to have public trading profiles'
   [Toggle ON/OFF]

5. Community Leaderboard (trophy icon)
   'Show public performance leaderboard'
   [Toggle ON/OFF]

Toggle style: pill switch, blue when on, gray when off
Footer: 'Save Feature Flags' primary button

FORM SUBMISSION:
- Each tab save button: POST to appropriate endpoint
- Show inline success toast on save
- Show inline error message on failure
- Button shows loading state during save

DESIGN NOTES:
- Tab layout: horizontal tabs at top, clean form below
- Feature flags are important: clear toggle switches with descriptions
- Maintenance jobs: clear status + last run time
- Card radius: 16px, font: Inter, primary: #2563EB

Generate complete HTML/CSS that translates to Next.js + Tailwind CSS."
```

### Step 2: Implement Admin Settings Page

**File:** `src/app/(app)/admin/settings/page.tsx`

**Components to build:**
- `AdminSettingsPage` — main page with tab navigation
- `SettingsTabs` — horizontal tab bar
- `PlatformTab` — platform configuration form
- `TradingControlsTab` — trading settings form
- `SubscriptionTab` — plan limits form
- `SecurityTab` — security settings form
- `MaintenanceTab` — job cards with run buttons
- `FeatureFlagsTab` — toggle switches with descriptions
- `MaintenanceJobCard` — individual job card
- `FeatureToggle` — icon + name + description + toggle switch

**State:**
- Active tab (useState: 0-5)
- Per-tab form state
- Per-tab dirty state
- Save loading state per tab

---

## Stitch MCP Prompt

Use the prompt from Step 1 above.

---

## Verification

1. Navigate to `/admin/settings` as admin → page loads with Platform tab
2. All 6 tabs switch content (no page reload)
3. Each tab's form saves successfully
4. Feature toggles animate and save state
5. Maintenance "Run Now" buttons trigger job + show loading + update status
6. Non-admin redirected
7. No console errors
