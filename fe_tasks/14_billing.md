# Task 14: Billing & Subscription Page

## Objective

Build the Billing page — where users manage their subscription, view usage limits, payment methods, and billing history. Includes crypto payment flow with multi-step modal.

---

## What to Do

### Step 1: Use Stitch to Generate Full Page Design

Call the Stitch MCP:

```
Prompt: "Generate a complete billing and subscription management page for TradeJournal — a trading journal SaaS app. Design requirements:

LAYOUT: Authenticated app shell (sidebar + main content). Max-width 960px (centered).

PAGE STRUCTURE:

1. PAGE HEADER
- 'Billing' heading (28px bold)
- Current plan badge: 'Pro Plan' (blue pill) or 'Standard' (gray pill)
- Billing status badge: 'Active' (green) / 'Trialing' (amber) / 'Past Due' (red)

2. PLAN SUMMARY CARD (white card, 16px radius, full-width)
- Left side:
  - Plan name + price: 'Pro Plan · $19/month' (24px bold)
  - Billing cycle: 'Monthly' or 'Yearly'
  - Status badge + next billing date: 'Renews Apr 1, 2026'
  - If trialing: 'Trial ends in 7 days' (amber)
- Right side:
  - 'Manage Subscription' primary button (external Stripe link)
  - 'Cancel Plan' text button (muted, small)

3. USAGE TRACKING (white card, 16px radius, full-width)
- Header: 'Usage This Month'
- 4 progress meter rows:
  · Trades: '47 / 100' — progress bar (blue fill, 12px radius)
  · Storage: '2.3 GB / 5 GB' — progress bar
  · Screenshots: '18 / 50' — progress bar
  · Exports: '3 / 10' — progress bar
- Each row: label + count text + progress bar + percentage
- Progress bar colors: green < 70%, amber 70-90%, red > 90%

4. PAYMENT METHODS (white card, 16px radius)
- Header: 'Payment Methods'
- Card list (2 items shown):
  Card 1: Visa/Mastercard icon + '•••• •••• •••• 4242' + 'Expires 12/27' + 'Default' badge
  Card 2: Crypto section:
    · 'Crypto Payments' label + BTC/USDT/USDC icons
    · 'Add crypto payment method' link button
- 'Add Payment Method' ghost button (right-aligned)

5. PLAN COMPARISON TABLE (white card, 16px radius)
- Header: 'Compare Plans'
- 2-column table: Standard (free) vs Pro ($19/mo)
- Features list with check/cross:
  · Trade Logging: ✓ both
  · Monthly Trades: 100 vs Unlimited
  · Analytics: ✗ vs ✓
  · AI Trade Review: ✗ vs ✓
  · Weekly Coach Report: ✗ vs ✓
  · CSV Export: ✗ vs ✓
  · Screenshots: 50 vs 200
  · Priority Support: ✗ vs ✓
- Standard column: muted text, gray badge 'Free'
- Pro column: highlighted (blue left border, blue badge 'Pro')
- CTA buttons: 'Current Plan' (Standard) + 'Upgrade to Pro' (Pro, primary blue)

6. BILLING HISTORY (white card, 16px radius)
- Header: 'Billing History'
- Table: Invoice ID | Amount | Method | Date | Status | Download
- Rows:
  · INV-2026-001 · $19.00 · Visa · Mar 1, 2026 · Paid · Download icon
  · INV-2026-000 · $19.00 · Visa · Feb 1, 2026 · Paid · Download icon
- Status badges: Paid (green) · Pending (amber) · Failed (red)
- Download: link icon button, triggers file download
- Empty state: 'No invoices yet'

7. CRYPTO RENEWAL MODAL (multi-step)
Triggered by: 'Add crypto payment method'

Step 1 (Select Network):
- Overlay + centered modal (white, 16px radius, max-width 480px)
- Header: 'Crypto Payment'
- Network selector buttons (large, selectable):
  · USDT (TRC20) — recommended badge
  · USDT (ERC20)
  · Bitcoin (BTC)
  · Ethereum (ETH)
- Each button: coin icon + name + network label
- Selected: blue border + blue bg tint
- Continue button (primary) → Step 2

Step 2 (Payment Details):
- Header: 'Payment Details'
- Amount: '$19.00 USD' (large)
- Wallet address: 'TYASry5...dZ3f' (monospace) + Copy button
- QR code placeholder: gray square with crypto icon
- Warning: 'Send exact amount. 30 minute countdown starts now.'
- Timer: '29:45 remaining' (red when < 5 min)
- Continue button → Step 3

Step 3 (Submit TX Hash):
- Header: 'Confirm Payment'
- TX Hash input: text input + 'Submit' button
- Instructions: 'Paste your transaction hash from your wallet to confirm payment.'
- Status: 'Awaiting confirmation...' (spinner) or 'Payment confirmed!' (green)

Step 4 (Success):
- Header: 'Payment Initiated'
- Green checkmark icon (large)
- Message: 'Your payment is being processed. You will receive a confirmation email within 24 hours.'
- Close button

Timer: Countdown from 30:00, turns red at 5:00, expires = show "Expired — please start again"

DESIGN NOTES:
- Billing pages need trust signals — clean, professional, clear pricing
- Usage bars: clear visual of how close to limits
- Crypto modal: clear step-by-step flow with prominent timer
- Card radius: 16px, font: Inter, primary: #2563EB

Generate complete HTML/CSS that translates to Next.js + Tailwind CSS."
```

### Step 2: Implement Billing Page

**File:** `src/app/(app)/billing/page.tsx`

**API Call:**
```ts
// GET /api/billing
// Response: BillingInfo
```

**Components to build:**
- `BillingPage` — main page
- `PlanSummaryCard` — current plan + status
- `UsageTracking` — 4 progress meter rows
- `PaymentMethods` — card list
- `PlanComparison` — feature comparison table
- `BillingHistory` — invoice table with downloads
- `CryptoPaymentModal` — 4-step modal
- `CryptoNetworkSelector` — step 1 network selection
- `CryptoPaymentDetails` — step 2 address + QR
- `CryptoTxSubmit` — step 3 TX hash submit
- `CryptoCountdown` — 30-minute countdown timer
- `CryptoSuccess` — step 4 confirmation

**Crypto Modal State Machine:**
```tsx
type CryptoStep = "network" | "details" | "tx" | "success";
const [step, setStep] = useState<CryptoStep>("network");
const [network, setNetwork] = useState<string>("");
const [timeLeft, setTimeLeft] = useState<number>(30 * 60); // 30 minutes in seconds
```

---

## Stitch MCP Prompt

Use the prompt from Step 1 above.

---

## Verification

1. Navigate to `/billing` — shows billing info
2. Current plan card shows correct plan + status
3. Usage bars show correct fill percentages
4. Payment methods listed
5. Plan comparison table shows features
6. Invoice history table with download links
7. Crypto modal opens on "Add crypto payment"
8. Multi-step flow: network → details → TX submit → success
9. Countdown timer works, turns red when low
10. No console errors
