# Task 13: Settings Page — 4-Section SPA [[changes]]

> **[[changes]]** Backend REST endpoints newly created:
> - `POST /api/settings/password` — change password (was page-only before)
> - `POST /api/settings/notifications` — update notification preferences (was page-only before)
> - `GET /api/settings/export/all` — export all data as JSON (was page-only before)
> - `GET /api/settings/export/trades` — export trades as CSV (was page-only before)
> Backend file: `src/main/java/com/tradejournal/settings/controller/ApiUserSettingsController.java`

## Objective

Build the Settings page as a client-side SPA with 4 sections: Profile, Security, Trading Preferences, and Notifications. This was already partially SPA-like in the Thymeleaf version — now rebuild it as a proper Next.js client component with clean edit/view mode toggling and a global save bar.

---

## What to Do

### Step 1: Use Stitch to Generate Full Page Design

Call the Stitch MCP:

```
Prompt: "Generate a complete settings page for TradeJournal — a trading journal SaaS app. This is a settings/preferences page with 4 tabbed sections. Design requirements:

LAYOUT: Authenticated app shell (sidebar + main content). Custom settings layout — left sidebar (280px) + right content (flexible). NO standard page header.

PAGE STRUCTURE:

1. SETTINGS LAYOUT SHELL
- Left sidebar (280px, white surface, border-right):
  - Header: 'Settings' title (20px bold)
  - Section nav (vertical, full-height):
    · Profile (user icon) — active by default
    · Security (shield icon)
    · Trading Preferences (sliders icon)
    · Notifications (bell icon)
  - Active section: blue bg tint (#EFF6FF), blue left border (3px), blue text
  - Inactive: muted text, hover = slight bg tint
- Right content area: scrollable, max-width 700px, centered with padding

2. SECTION: PROFILE (default active)

  2A. PROFILE HEADER CARD
  - Top: large avatar circle (80px, user initials or avatar image)
  - Below avatar: username (bold 24px) + email (muted) + plan badge ('Pro' or 'Standard')
  - Member since date below
  - Edit button top-right: pencil icon, opens edit mode

  2B. IDENTITY CARD (view mode — white card, 16px radius)
  - Info rows (2-column: label + value):
    · Full Name: John Smith
    · Email: john@example.com
    · Timezone: America/New_York
    · Country: United States
  - Each row: label (14px muted, uppercase) + value (15px main)
  - Bottom: 'Edit profile' secondary button

  2C. EDIT MODE (shown when editing, slide-in)
  - Card: white surface, 16px radius
  - Avatar section: current avatar + 'Upload new photo' button + 'Remove photo' text button
  - Form fields:
    · Full Name: text input
    · Email: email input (with validation)
    · Timezone: select dropdown (all IANA timezones)
    · Country: select dropdown (all countries)
  - Footer: 'Cancel' ghost + 'Save changes' primary button

  2D. DATA EXPORT CARD
  - Header: 'Export Your Data'
  - 'Export all data as JSON' text button (download icon)
  - 'Download trade history CSV' text button (download icon)

3. SECTION: SECURITY

  3A. PASSWORD CARD (view mode)
  - Header: 'Password'
  - Display: '••••••••••••••' (masked)
  - 'Change Password' secondary button

  3B. CHANGE PASSWORD FORM (shown when editing)
  - Card: white surface, 16px radius
  - Current Password: password input with show/hide toggle
  - New Password: password input + strength indicator bar (red→amber→green)
  - Confirm New Password: password input (must match)
  - Password requirements note: 'Min 8 characters'
  - Footer: 'Cancel' + 'Update password' primary button

  3C. DANGER ZONE CARD
  - Header: 'Danger Zone' with warning icon
  - Background: very subtle red tint (#FEF2F2)
  - Left border: 4px red
  - 'Delete Account' text button in red
  - Note: 'This permanently deletes all your data. This action cannot be undone.'

4. SECTION: TRADING PREFERENCES

  4A. PREFERENCES CARD (view mode)
  - Info rows:
    · Default Account: 'Main Account'
    · Preferred Currency: 'USD'
    · Risk Unit: 'R Multiple'
    · Chart Timezone: 'Broker (GMT+2)'
  - 'Edit preferences' secondary button

  4B. EDIT PREFERENCES FORM
  - Card: white surface, 16px radius
  - Default Account: text input
  - Preferred Currency: select (USD, EUR, GBP, JPY, etc.)
  - Risk Unit: radio buttons ('R Multiple' / 'Currency')
  - Chart Timezone: select dropdown
  - Footer: 'Cancel' + 'Save preferences' primary button

5. SECTION: NOTIFICATIONS

  5A. NOTIFICATION TOGGLES (view mode, card list)
  - Each item: icon + title + description + toggle switch
    · Email Notifications: 'Receive email alerts for trade updates'
      (Switch: on = green track, off = gray track)
    · Weekly Summary: 'Receive a weekly performance summary email'
    · Billing Notifications: 'Get notified about billing events'
  - Toggle switches: CSS-only, no JS library, uses checkbox + label + CSS
  - Active state: primary blue track
  - Save button at bottom: 'Save notification preferences'

6. GLOBAL SAVE BAR (shown when editing any section)
- Sticky bottom bar (white surface, border-top, shadow-lg)
- Left: 'You have unsaved changes' text
- Right: 'Cancel' ghost + 'Save changes' primary button
- Animates in from bottom (slide up) when any form is dirty
- Auto-hides on save or cancel

DESIGN NOTES:
- Settings pages need clear visual hierarchy — label/value pairs are key
- Avatar: circular, initials fallback, image upload with preview
- Password strength: visual indicator (red/amber/green bar + text)
- Toggle switches: custom CSS — no external library
- Edit/view mode transition: fade in/out, 200ms
- Global save bar: slide-up animation when dirty
- Card radius: 16px, font: Inter, primary: #2563EB

Generate complete HTML/CSS that translates to Next.js + Tailwind CSS."
```

### Step 2: Implement Settings Page

**File:** `src/app/(app)/settings/page.tsx`

**Components to build:**
- `SettingsPage` — main SPA container with section nav
- `SettingsNav` — left sidebar navigation
- `ProfileSection` — profile view/edit
- `AvatarUpload` — avatar display + upload/preview
- `SecuritySection` — password change + danger zone
- `PasswordStrengthMeter` — visual password strength indicator
- `DangerZoneCard` — delete account section
- `PreferencesSection` — trading preferences view/edit
- `NotificationsSection` — notification toggles
- `SettingsToggle` — custom CSS toggle switch
- `GlobalSaveBar` — sticky save bar
- `SectionCard` — reusable card wrapper for settings sections

**API Calls:**
```ts
// GET /api/settings
// Response: { user: User, preferences: Preferences }

// POST /api/settings/profile (multipart/form-data)
// Fields: name, email, timezone, country, avatarFile (optional), removeAvatar (bool)

// POST /api/settings/preferences (JSON)
// Body: { defaultAccount, preferredCurrency, riskUnit, chartTimezone }

// POST /api/settings/password (JSON) [[newly_created]]
// Body: { currentPassword, newPassword, confirmPassword }
// Response: { status: "success", message: "Password updated successfully." }
// Errors: 400 with { error: "..." } on validation failure

// POST /api/settings/notifications (JSON) [[newly_created]]
// Body: { emailNotificationsEnabled: boolean, weeklySummaryEnabled: boolean, billingNotificationsEnabled: boolean }
// Response: { status: "success", message: "Notification preferences updated." }

// GET /api/settings/export/all [[newly_created]]
// Response: file download (application/json)

// GET /api/settings/export/trades [[newly_created]]
// Response: file download (text/csv)
```

**State Management:**
- Active section (useState: "profile" | "security" | "preferences" | "notifications")
- Per-section dirty state (isSectionDirty: boolean)
- Per-section edit mode (isEditing: boolean)
- Global save bar visibility (show when any section is dirty)

### Step 3: Avatar Upload

```tsx
// Avatar preview on file select
const handleAvatarChange = (e: ChangeEvent<HTMLInputElement>) => {
  const file = e.target.files?.[0];
  if (!file) return;
  const reader = new FileReader();
  reader.onload = () => setPreviewUrl(reader.result as string);
  reader.readAsDataURL(file);
};
```

---

## Stitch MCP Prompt

Use the prompt from Step 1 above.

---

## Verification

1. Navigate to `/settings` — shows Profile section
2. Section nav switches sections (no page reload)
3. Profile view/edit mode toggle works
4. Avatar upload: select file → preview shows → save uploads
5. Email/timezone/country update on save
6. Security: password change form validates + submits
7. Danger zone: delete account confirmation works
8. Trading preferences: save updates values
9. Notifications: toggles animate + save works
10. Global save bar shows on dirty state, hides on save/cancel
11. No console errors

---

## Notes

- Settings page is fully client-side — no page navigation, just section switching
- Use `react-hook-form` for each section's form
- Dirty state tracking: compare initial values with current form values
- Global save bar: `position: fixed; bottom: 0; left: 0; right: 0` with z-index
- Avatar removal: `removeAvatar: true` boolean field
- Use `multipart/form-data` for profile update (avatar file), `application/json` for preferences
- Password change: Backend implemented at `POST /api/settings/password`. Build the form with react-hook-form validation. Password strength indicator: red < 4 chars, amber 4-7, green ≥ 8.
