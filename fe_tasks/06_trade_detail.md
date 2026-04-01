# Task 06: Trade Detail Page

## Objective

Build the single trade detail page — the most information-dense page in the app. Shows all trade metadata, self-review form, AI review display, chart images with lightbox, and mistake tagging. Users spend the most time on this page when analyzing their trades.

---

## What to Do

### Step 1: Use Stitch to Generate Full Page Design

Call the Stitch MCP:

```
Prompt: "Generate a complete single trade detail page for TradeJournal — a trading journal SaaS app. This is where traders view and review individual trades. Design requirements:

LAYOUT: Authenticated app shell (sidebar + main content). Uses a 2-column layout below the hero.

PAGE STRUCTURE (top to bottom):

1. HERO SECTION (full-width dark navy #0F172A)
- Background: dark navy gradient
- Left side:
  - Symbol + Direction badge (BUY = blue, SELL = red) — large, e.g. 'XAUUSD BUY'
  - Result badge below (WIN = green, LOSS = red, BE = amber)
  - 'Mar 15, 2026 · 14:32 → 16:45' entry/exit time
  - 'London Session' session badge (colored)
  - 'H4 / M15' timeframe (htf / ltf)
- Right side (stats grid, 2x3):
  - Entry: $2,041.50
  - Exit: $2,048.20
  - Stop Loss: $2,038.00
  - Take Profit: $2,055.00
  - Position Size: 1.0 lots
  - R Multiple: +2.4R (large green number)
- Bottom left: PnL: +$680.00 (large white number)
- Bottom right: 'Edit Trade' ghost button (white border) + '← Back to Trades' ghost button
- Rounded bottom corners (24px radius), generous padding (32px)

2. TRADE SUMMARY CARDS (below hero, full-width white card)
- 3 columns: Execution | Context | Time
- Execution column: Entry Quality (4/5 stars) · Exit Quality (4/5 stars) · Risk Respected (✓ Yes) · Entry Timing (4/5)
- Context column: Setup Name · HTF Bias · LTF Trigger · Session Confidence
- Time column: Holding Time (2h 13m) · LTF Candles Held (8) · Day of Week (Saturday) · Session (London)
- Card style: white surface, 16px radius, 24px padding, 2px border-top with accent color

3. TWO-COLUMN LAYOUT (below summary)
LEFT COLUMN (65%):

  3A. SELF-REVIEW SECTION (white card)
  - Header: 'Self-Review' + quality score badge (if reviewed) + 'Edit Review' button if already reviewed
  - If NOT reviewed: 'Write your review' heading + red 'Not reviewed yet' indicator + 'Start Review' button
  - Review form (expandable):

    SETUP VALIDATION:
    - 6 Yes/No toggle rows (CSS toggle, not checkbox):
      · Pre-market analysis done?
      · Setup criteria met?
      · Appropriate position size?
      · Risk/Reward ratio acceptable?
      · News/event awareness confirmed?
      · Trade plan documented?
    - 'Pre-trade checklist notes' textarea (optional)

    EXECUTION QUALITY:
    - Entry followed the plan? (Yes/No toggle)
    - Exit followed the plan? (Yes/No toggle)
    - Entry timing (5 stars — clickable)
    - Exit quality (5 stars — clickable)
    - 'Post-trade notes' textarea
    - 'What to improve' textarea

    PSYCHOLOGY:
    - Emotional state controlled? (Yes/No toggle)
    - Discipline maintained? (Yes/No toggle)
    - 'Lesson learned' textarea

    BOTTOM: 'Save Review' primary button + 'Cancel' ghost button

  3B. CHART IMAGES SECTION (white card)
  - Header: 'Chart Screenshots' + count badge (e.g. '4 images')
  - 4 tabs: 'Entry' | 'Exit' | 'Overview' | 'Other'
  - Each tab shows grid of uploaded images (2 per row on desktop)
  - Each image: rounded 12px, hover = slight scale up + shadow, click = lightbox
  - Below images: 'Drop files here or click to upload' drag-drop zone (dashed border, upload icon, 'Max 5MB per image')
  - Image type selector below upload zone: dropdown (ENTRY / EXIT / OVERVIEW / Other)
  - Upload button: 'Upload' primary small button

  3C. LIGHTBOX OVERLAY
  - Full-screen dark overlay (rgba(0,0,0,0.9))
  - Image centered, max 90vw/90vh
  - Close button (X) top right, white
  - Previous/Next arrows if multiple images
  - Caption below image (if provided)
  - Keyboard: ESC to close, arrow keys to navigate

RIGHT COLUMN (35%, sticky):

  4A. AI REVIEW CARD (white card, blue left border accent)
  - Header: 'AI Trade Review' + sparkle icon + confidence badge (High/Medium/Low)
  - Model: 'gpt-4.1 · Generated Mar 15, 2026'
  - Summary paragraph (bold intro sentence)
  - 'Strengths' section: bullet list with green checkmark icons
  - 'Areas to Improve' section: bullet list with red X icons
  - 'Suggested Focus' section: bullet list with amber lightbulb icons
  - If NOT generated: 'Generate AI Review' primary button → POST /api/trades/{id}/ai-review/generate
  - If generating: loading spinner + 'Analyzing your trade...' message
  - If FAILED: error message + 'Retry' button

  4B. MISTAKE TAGS (white card)
  - Header: 'Mistake Tags'
  - List of attached tags: each tag = colored pill badge (amber/red/gray)
  - If none: muted text 'No mistakes tagged'
  - Edit mode: click 'Add Mistakes' → checkbox list of all mistake tags
  - On save: PATCH or re-submit review

  4C. TRADE NOTES (white card)
  - Header: 'Notes'
  - Plain text display of trade.note
  - If empty: muted 'No notes' text

  4D. QUICK ACTIONS (white card)
  - 'View in MT4/MT5' link (external, display only)
  - 'Duplicate Trade' button (opens trade form pre-filled with this trade's data)
  - 'Delete Trade' danger button → confirmation modal

DESIGN NOTES:
- Hero dark section contrasts with white cards below
- Star ratings: 5 stars, filled = gold/amber, empty = gray outline, hover = yellow fill
- Yes/No toggles: pill shape, selected side fills with blue
- Card radius: 16px throughout
- Font: Inter, primary blue: #2563EB, success: #22C55E, danger: #EF4444, warning: #F59E0B
- Responsive: 2-column → 1 column on tablet/mobile, sidebar content stacks below main content
- Lightbox: fixed overlay, z-50

Generate complete HTML/CSS that translates to Next.js + Tailwind CSS."
```

### Step 2: Implement Trade Detail Page

**File:** `src/app/(app)/trades/[id]/page.tsx`

**Components to build:**
- `TradeDetailPage` — main page, fetches trade + review + images
- `TradeHero` — dark banner with trade key info
- `TradeSummary` — 3-column execution/context/time cards
- `SelfReviewForm` — full review form with all sections
- `YesNoToggle` — binary toggle component
- `StarRating` — 5-star interactive rating
- `ChartImageGallery` — 4-tab image gallery
- `ImageLightbox` — full-screen image viewer
- `FileDropZone` — drag-and-drop upload area
- `AiReviewCard` — AI review display + generate button
- `MistakeTagEditor` — tag display and edit
- `TradeNotes` — notes card
- `QuickActions` — duplicate/delete buttons

**API Calls:**
```ts
// GET /api/trades/{id}
// Response: { trade: Trade, images: TradeImage[], review: TradeReview | null }

// POST /api/trades/{id}/review
// Body: full TradeReview object

// GET /api/trades/{id}/images
// Response: TradeImage[]

// POST /api/trades/{id}/images (multipart/form-data)
// Body: FormData with files + imageType field (values: "ENTRY" | "EXIT" | "OVERVIEW")

// DELETE /api/trades/{id}/images/{imageId}

// POST /api/trades/{id}/ai-review/generate
// Response: { message: string, review: AiReviewView }

// NOTE: Mistake tag editing — include mistakeIds in the trade body via PUT /api/trades/{id}.
// Mistake tags are NOT updated via a separate PATCH endpoint.
// To update: PUT /api/trades/{id} { ..., mistakeIds: ["uuid1", "uuid2"] }
```

**State Management:**
- Review form state (useState or react-hook-form)
- Image lightbox (image index, open/close)
- Review section expanded/collapsed
- Edit mode for review
- Tag editor open/close
- AI review loading/generating state

**Behavior:**
- On "Edit Trade" → navigate to `/trades/{id}/edit`
- On "Back to Trades" → navigate to `/trades`
- On "Save Review" → POST to review API → show success toast
- On star rating click → update form state
- On Yes/No toggle click → toggle value
- On image tab click → switch visible images
- On image upload → POST to images API → add to gallery
- On image click → open lightbox
- On lightbox close/arrow → keyboard support (ESC, ←, →)
- On "Generate AI Review" → POST to generate API → show loading → display result
- On "Delete Trade" → confirmation modal → DELETE → redirect to `/trades`

### Step 3: Self-Review Form Sections

Organize the review form into collapsible sections:

```tsx
// Section 1: Setup Validation (6 toggles + notes)
// Section 2: Execution Quality (4 toggles + 2 ratings + 2 textareas)
// Section 3: Psychology (2 toggles + 1 textarea)
```

Use accordion/collapsible pattern for each section.

### Step 4: Image Upload

- Max 5MB per image
- Show file size feedback
- Preview uploaded images before submitting
- Upload on form change (debounced) or explicit "Upload" button
- Image types: ENTRY, EXIT, OVERVIEW, Other

### Step 5: AI Review

- On mount, check if `trade.hasAiReview` → if yes, show existing AI review
- If no, show "Generate AI Review" button
- On click: show loading state (spinner + "Analyzing your trade...")
- POST to `/api/trades/{id}/ai-review/generate`
- On success: display AI review data
- Parse `aiStrengthsJson`, `aiWeaknessesJson`, `aiImprovementsJson` from JSON strings

---

## Stitch MCP Prompt

Use the prompt from Step 1 above.

---

## Verification

1. Navigate to `/trades/{id}` — trade detail loads
2. Hero shows correct symbol, direction, result, PnL
3. Summary cards show all trade metadata
4. Self-review form: toggles work, ratings work, textareas work, save succeeds
5. Review edits: "Edit Review" button shows form with existing data
6. Images: all 4 tabs show correct images
7. Image upload: drag-drop works, upload succeeds, image appears in gallery
8. Lightbox: opens on click, closes on ESC/click outside, arrow keys navigate
9. AI Review: "Generate" button works, loading state shows, result displays
10. Mistakes: tags display, edit mode shows checklist, save works
11. "Delete Trade" → modal → confirm → redirects to `/trades`
12. No console errors

---

## Notes

- Use `react-hook-form` for the self-review form
- Images use multipart/form-data — not JSON
- Lightbox must handle keyboard events (ESC, arrows)
- Star rating: reverse-display trick (0 = all filled to indicate 0 rating for the display)
- Yes/No toggles are CSS-only interactive (no JS library needed)
- AI review data: `aiStrengthsJson`, `aiWeaknessesJson`, `aiImprovementsJson` are JSON string arrays — parse with `JSON.parse()`
- 401 errors: redirect to login
- Handle missing review (null) gracefully — show "Not reviewed yet" state
