# Task 07: Trade Create/Edit Form — 3-Mode Entry

## Objective

Build the trade creation and editing form. This is the most complex form in the app with 3 entry modes: (1) Screenshot Import (AI), (2) MT5 History Import, (3) Manual Entry. The form must auto-calculate PnL and R multiples from price fields, manage image uploads, and handle validation.

---

## What to Do

### Step 1: Use Stitch to Generate Full Page Design

Call the Stitch MCP:

```
Prompt: "Generate a complete trade creation/editing form page for TradeJournal — a trading journal SaaS app. This is a complex multi-mode form with 3 entry methods. Design requirements:

LAYOUT: Authenticated app shell (sidebar + main content). Single-column centered form layout. Max-width 800px.

PAGE STRUCTURE:

1. PAGE HEADER
- Left: Breadcrumb 'Trades > New Trade' or 'Trades > XAUUSD BUY > Edit'
- Center/Left-aligned: 'New Trade' heading (28px bold)
- Right: 'Cancel' ghost button (→ /trades)

2. MODE SELECTOR TABS (full-width white card, 16px radius)
- 3 tabs in a row, pill-style active indicator:
  - Tab 1: Screenshot Import (camera icon) — 'AI chart analysis'
  - Tab 2: MT5 Import (file-import icon) — 'Import from MT5'
  - Tab 3: Manual Entry (pencil icon) — 'Fill in manually'
- Active tab: primary blue bg (#2563EB), white text, 9999px radius
- Inactive tab: white bg, muted text, hover = slight bg tint
- Tabs are <button> elements, not links

--- MODE 1: SCREENSHOT IMPORT ---
3A. SCREENSHOT UPLOAD CARD
- Large drop zone (dashed border 2px #E2E8F0, rounded 16px, 200px height, centered)
- Icon: Upload cloud icon (64px, muted)
- Text: 'Drop TradingView screenshots here or click to browse'
- Subtext: 'Supports PNG, JPG, WEBP. Max 5 files, 10MB each.'
- File input (hidden, triggered by clicking zone)
- Below: Selected files list (each row: filename, size, remove X button)
- 'Analyze Screenshots' primary blue button (disabled until files selected)
- Loading state: spinner + 'Analyzing screenshots... this takes ~30 seconds'

3B. AI ANALYSIS RESULT (appears after analysis, green-tinted card)
- Header: 'Analysis Complete' + green checkmark badge
- Grid of read-only fields (2 columns, label + value):
  - Symbol: XAUUSD (large, bold)
  - Direction: BUY (green badge)
  - Entry Zone: $2,041 – $2,043
  - Stop Loss: $2,038.00
  - Take Profit: $2,055.00
  - Timeframe: H4 / M15
  - Session: London (London badge)
  - Confidence: High (green badge)
  - Setup Guess: SMC BOS
- Note: 'Review and adjust values before saving'
- 'Continue to Form' or auto-fill button

3C. AUTO-FILLED MANUAL FORM (same as Mode 3 below, pre-populated)

--- MODE 2: MT5 IMPORT ---
3A. MT5 FILE UPLOAD
- Drop zone + file input
- 'Select MT5 History Export (.xlsx)'
- After file selected: 'Import MT5 History' button

3B. MT5 PREVIEW TABLE (appears after import)
- White card, 16px radius
- Header: 'Import Preview' + count badge '47 trades found'
- Warning banner if duplicates detected: '5 duplicate trades will be skipped'
- Table columns: # | Status | Type | Symbol | Entry Time | Exit Time | Entry Price | Exit Price | Volume | PnL | Warnings
- Row status badges: NEW (green) | DUPLICATE (amber) | SKIPPED (gray)
- Warning column: ⚠️ icon with tooltip
- Footer: 'Confirm Import' primary button + 'Cancel' ghost button
- After confirm: success message + redirect to trades list

3C. IMPORT SETTINGS (above preview)
- Setup name: dropdown select (existing setups)
- Default HTF: dropdown (H1/H4/D1/W1/MN)
- Default LTF: dropdown (M1/M5/M15/M30/H1/H4)
- 'Session auto-detect' checkbox (checked by default)
- 'Account label' text input

--- MODE 3: MANUAL ENTRY ---

4A. CORE SETUP (white card, 16px radius)
- Section header: 'Trade Setup' with number badge '1'
- 2-column grid:
  - Account: text input
  - Symbol: dropdown (XAUUSD, EURUSD, GBPUSD, USDJPY, BTCUSD, ETHUSD, Other)
  - Direction: two large toggle buttons (BUY | SELL) — full width each, colored when selected
  - Setup: dropdown (list of user's setups, with 'Create new' option)
  - Session: dropdown (Asia, London, New York, Other)
  - Result: dropdown (Win, Loss, Breakeven, Partial)
  - Higher TF: dropdown (M15, M30, H1, H4, D1, W1)
  - Lower TF: dropdown (M1, M5, M15, M30, H1)

4B. EXECUTION (white card, 16px radius)
- Section header: 'Trade Execution' with number badge '2'
- 2x3 grid (6 fields):
  - Entry Time: datetime-local input
  - Exit Time: datetime-local input
  - Position Size: number input (lots)
  - Entry Price: number input
  - Stop Loss: number input
  - Take Profit: number input
  - Current Stop Loss: number input (separate row)
  - Exit Price: number input
- Below: Calculated PnL field (read-only, styled as result display, green/red)
- Below: Calculated R Multiple field (read-only, green/red, shows as '+2.4R')

4C. CALCULATION ENGINE (live, JS-powered)
- Direction-aware R calculation: (Entry-SL) or (SL-Entry) based on direction
- R Multiple = (Exit-Entry) / (Entry-SL) [for BUY]
- PnL = positionSize * priceChange * pipValue [symbol-aware: XAUUSD = $10/lot/pip, EURUSD = $10/lot/pip/10]
- Display: 'R = +2.4R · PnL = +$680.00'
- Color: green if positive, red if negative
- Show warning if values seem unreasonable

4D. REVIEW NOTES (white card, 16px radius)
- Section header: 'Review & Notes' with number badge '3'
- Mistake tags: checkbox list of all user's mistake tags
- 'Custom mistakes' textarea
- 'Notes' textarea (full-width, 4 rows)

4E. SETUP IMAGES (white card, 16px radius)
- Header: 'Chart Screenshots'
- Existing images grid (if editing)
- Each image: thumbnail + delete X button
- Drop zone: 'Drop images here or click to add'
- Image type selector: ENTRY / EXIT / OVERVIEW / Other

5. FORM FOOTER (sticky bottom bar, white surface, border-top)
- Left: breadcrumb or back button
- Right: 'Save Trade' primary blue button + 'Cancel' ghost button
- Sticky: stays visible when scrolling long forms
- Loading state: button shows spinner, form disabled

FORM VALIDATION (zod):
- symbol: required
- direction: required (BUY | SELL)
- result: required
- entryTime: required, valid ISO datetime
- exitTime: required, must be after entryTime
- pnl: number (auto-calculated, can be overridden)
- rMultiple: number (auto-calculated)
- entryPrice: positive number, required
- exitPrice: positive number, required
- stopLoss: positive number, required
- At least one of: setupId OR customMistakes OR notes

DESIGN NOTES:
- Mode tabs are prominent, well-spaced, clearly indicate the method
- Calculated fields (PnL, R) are visually distinct: monospace font, different bg tint (#F8FAFC)
- Direction toggle: large, prominent, colored (BUY = blue, SELL = red)
- AI analysis result: green-tinted card to indicate success
- MT5 preview table: colored row for duplicates
- Form footer sticky: important for long forms
- Error state: red border + error message below field
- Font: Inter, primary: #2563EB, radius: 16px cards, 8px inputs

Generate complete HTML/CSS that translates to Next.js + Tailwind CSS + React Hook Form."
```

### Step 2: Implement Trade Form Page

**File:** `src/app/(app)/trades/new/page.tsx` (create)
**File:** `src/app/(app)/trades/[id]/edit/page.tsx` (edit)

**Components to build:**
- `TradeFormPage` — handles both create and edit
- `ModeSelector` — 3-tab mode switcher
- `ScreenshotImportMode` — AI screenshot upload + analysis
- `AiAnalysisResult` — display AI-analyzed trade data
- `Mt5ImportMode` — MT5 file upload + preview table
- `Mt5PreviewTable` — preview trades before import
- `ManualEntryMode` — full manual form
- `TradeFormCore` — core setup fields
- `TradeFormExecution` — execution fields + live calculator
- `TradeFormReview` — mistake tags + notes
- `TradeFormImages` — image upload grid
- `SymbolCalculator` — live PnL/R calculation
- `DirectionToggle` — BUY/SELL large toggle
- `StickyFormFooter` — save/cancel sticky bar
- `FileUploadZone` — reusable drag-drop zone
- `SelectedFilesList` — uploaded files with remove

**API Calls:**
```ts
// POST /api/trades (create)
// GET /api/trades/{id} (edit — fetch existing data)
// PUT /api/trades/{id} (edit — update)
// GET /api/trades/form-data (fetch setups + mistake tags for form)

// POST /api/trades/import/tradingview-image (multipart/form-data)
// Body: FormData with files
// Response: { analysis: { symbol, direction, entry, stopLoss, takeProfit, timeframe, session, result, holdingTimeMinutes, setupGuess } }

// POST /api/trades/import/mt5/preview (multipart/form-data)
// Body: file + setupName + defaultHtf + defaultLtf + sessionMode
// Response: { previewId, trades[], duplicateCount, skippedCount, accountLabel, setupName }

// POST /api/trades/import/mt5/confirm
// Body: { previewId }
// Response: { importedCount, duplicateCount, skippedCount }

// POST /api/trades/import/mt5/cancel
// Body: { previewId }
```

### Step 3: PnL / R Calculator

Implement the calculator in `SymbolCalculator`:

```ts
// DISCLAIMER: These values are approximate estimates only.
// The backend computes the authoritative PnL and R values.
// Allow users to override PnL manually if needed.
const PIP_VALUES: Record<string, number> = {
  XAUUSD: 10,    // $10 per lot per pip (approx — varies by broker)
  EURUSD: 10,
  GBPUSD: 10,
  USDJPY: 9.5,   // approx
  BTCUSD: 1,     // $1 per lot per dollar
  ETHUSD: 0.1,
};

// For BUY: R = (exitPrice - entryPrice) / (entryPrice - stopLoss)
// For SELL: R = (entryPrice - exitPrice) / (stopLoss - entryPrice)
// PnL depends on symbol — for XAUUSD: pnl = positionSize * (exit - entry) * 100 * 10
// (Gold: 100oz per lot, pip = 0.01 for XAUUSD)
```

### Step 4: Share Form Logic

Both create and edit pages use the same form component. Create `src/components/trades/TradeForm.tsx` that accepts a `tradeId?: string` prop. Create pages wrap it:

```tsx
// src/app/(app)/trades/new/page.tsx
export default function NewTradePage() {
  return <TradeForm />;
}

// src/app/(app)/trades/[id]/edit/page.tsx
export default function EditTradePage({ params }: { params: { id: string } }) {
  return <TradeForm tradeId={params.id} />;
}
```

---

## Stitch MCP Prompt

Use the prompt from Step 1 above.

---

## Verification

1. Navigate to `/trades/new` — empty form with 3 tabs
2. Tab 1: Upload screenshot → "Analyze" → shows AI result → form auto-fills
3. Tab 2: Upload MT5 file → shows preview table → confirm → trades imported
4. Tab 3: Fill manually → PnL/R auto-calculates → save succeeds → redirect to trades
5. Edit existing trade → all fields pre-populated → save updates → redirect
6. Validation: required fields show errors on submit
7. Image upload: drag-drop works, images appear in form
8. Mistake tags: checklist renders, selections saved
9. PnL calculator: updates live when price fields change
10. Cancel: redirects to `/trades`
11. No console errors

---

## Notes

- Use `react-hook-form` with `zod` resolver for validation
- PnL/R calculator must be direction-aware
- MT5 preview uses a `previewId` returned by the preview API and sent to confirm/cancel. No `credentials: 'include'` needed — JWT auth header handles it.
  ```
  1. POST /api/trades/import/mt5/preview → get previewId
  2. Store previewId in component state
  3. POST /api/trades/import/mt5/confirm { previewId }
  ```
- Image upload on the form: use separate POST to `/images` endpoint, attach returned images to trade on save
- Edit mode: fetch existing trade + existing images, pre-populate form
- Loading states on all async operations
- Form footer sticky is important UX — don't make users scroll back up to save
- `credentials: 'same-origin'` not needed with JWT auth (already handled by apiFetch helper)

### Step 5: PnL Calculator Disclaimer

The JavaScript PnL/R calculator is an **estimate only**. Backend computes the actual values.
- Pip values vary by symbol and broker; use approximate defaults
- XAUUSD: pip = $0.01 per oz, standard lot = 100 oz → pip value ≈ $1/lot/point
- EUR/USD: pip = $0.0001, standard lot = 100,000 units → pip value = $10/lot/pip
- When in doubt, let users override PnL manually
