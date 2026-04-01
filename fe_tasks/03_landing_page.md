# Task 03: Landing Page (Marketing)

## Objective

Build a high-quality marketing landing page for TradeJournal — the public-facing page for non-authenticated visitors. This should communicate value clearly, look professional, and drive sign-ups.

---

## What to Do

### Step 1: Use Stitch to Generate Full Page Design

Call the Stitch MCP:

```
Prompt: "Generate a modern, minimalist marketing landing page for TradeJournal — a trading journal SaaS application. Design requirements:

LAYOUT: Full-page scroll landing, no sidebar, no header navigation (except logo top-left + 'Sign in' / 'Get started' buttons top-right)

SECTIONS (top to bottom):

1. NAVIGATION BAR (sticky, white with blur backdrop)
- Left: 'TradeJournal' logo text (navy, bold)
- Right: 'Sign in' (ghost button) + 'Get started free' (primary blue button)

2. HERO SECTION
- Centered layout, max-width 900px, generous vertical padding (120px top)
- Headline: 'Track Every Trade. <br/> Improve Every Outcome.' (48px desktop, 36px mobile, font-weight 800, #0F172A, tight letter-spacing)
- Subheadline: 'The trading journal built for serious traders. Log trades, analyze performance, and accelerate your edge with AI-powered insights.' (18px, #64748B, max-width 600px, centered)
- Two CTAs: 'Start tracking for free' (primary blue button, large) + 'See how it works' (ghost button with down arrow icon)
- Below CTAs: 'No credit card required · Free forever plan available' (small muted text)
- Hero visual: Abstract floating chart/equity curve illustration on the right (desktop) or below (mobile) — use a clean SVG with green upward trending line on dark navy background

3. FEATURES GRID (3 cards, equal width)
- Card 1: 'Trade Logging' — Lightning-fast trade entry with manual input, MT5 import, or AI screenshot analysis
- Card 2: 'Analytics & Reports' — Equity curves, win rates, R multiples, and weekly coaching reports
- Card 3: 'AI Trade Review' — Let AI analyze your chart and provide objective execution feedback
- Card style: White surface, 16px radius, subtle border, light shadow. Icon circle (48px, primary blue bg, white icon), title (20px bold), description (15px muted)
- Grid: 3 columns desktop, 1 column mobile, gap 24px

4. HOW IT WORKS (3-step horizontal flow)
- Step 1: Log your trade (icon: clipboard list)
- Step 2: Review your execution (icon: magnifying glass / chart)
- Step 3: Learn and improve (icon: lightbulb / trending up)
- Each step: numbered circle (primary blue), title, description
- Connected with a subtle horizontal line on desktop

5. SOCIAL PROOF / METRICS BAR
- Full-width dark navy background (#0F172A)
- 4 metrics in a row: '10,000+ Trades Logged' · '85% Win Rate Avg' · '4.2R Average R' · '500+ Active Traders'
- Numbers in white bold 32px, labels in muted 14px

6. PRICING SECTION
- 2-column: Standard (free) vs Pro ($19/month)
- Standard card: white surface, 'Standard' title, feature checklist (✓ Trade logging, ✗ Analytics, ✗ AI Review, ✗ Export, ✓ 100 trades/mo), 'Get started free' button
- Pro card: primary blue surface, 'Pro' badge, feature checklist (✓ Everything in Standard, ✓ Full analytics, ✓ AI review, ✓ CSV export, ✓ Unlimited trades), 'Upgrade to Pro' button
- Cards: 16px radius, prominent shadow

7. CTA SECTION
- Centered, dark navy background
- Headline: 'Ready to improve your trading?' (32px white bold)
- Subtext: 'Join traders who track, review, and refine their edge every day.' (16px muted)
- Button: 'Start for free — no credit card' (large white button on navy)

8. FOOTER
- Dark navy background
- 3 columns: Product links, Company links, Legal links
- Bottom row: copyright '© 2026 TradeJournal', social icons (Twitter/X, GitHub)
- Max-width 1280px centered

DESIGN TOKENS:
- Primary: #2563EB, Background: #FAFBFC, Surface: #FFFFFF
- Text: #0F172A, Muted: #64748B
- Border: #E2E8F0, Card radius: 16px
- Dark sections: #0F172A
- Font: Inter throughout
- Smooth scroll, hover transitions on all interactive elements
- Fully responsive: all sections stack on mobile

Generate complete HTML/CSS structure that translates directly to Next.js + Tailwind CSS."
```

### Step 2: Implement Landing Page (`src/app/(marketing)/page.tsx`)

Use the Stitch-generated design as the source of truth. Translate the HTML/CSS into Next.js components.

**Components to build:**
- `Navbar` — sticky top, logo + nav buttons
- `HeroSection` — headline + CTAs + illustration
- `FeaturesSection` — 3-card feature grid
- `HowItWorksSection` — 3-step flow
- `MetricsBar` — dark band with 4 stats
- `PricingSection` — 2-column pricing cards
- `CtaSection` — dark CTA banner
- `Footer` — links + copyright

**Behavior:**
- "Sign in" button → `/login`
- "Get started free" button → `/register`
- "Start for free" CTA → `/register`
- Smooth scroll on anchor links
- Navbar becomes opaque on scroll (add background on scroll)

### Step 3: Marketing Layout (`src/app/(marketing)/layout.tsx`)

```tsx
export default function MarketingLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
```

### Step 4: Update Root Page

Update `src/app/page.tsx` to render the landing page for non-authenticated users:

```tsx
import LandingPage from "./(marketing)/page";

export default function HomePage() {
  return <LandingPage />;
}
```

Or keep the redirect logic — landing page shows at `/` for logged-out users, dashboard at `/dashboard` for logged-in users.

---

## Stitch MCP Prompt

Use the prompt from Step 1. Translate the generated HTML/CSS into Next.js + Tailwind CSS components.

---

## Verification

1. Navigate to `http://localhost:3000/` — landing page loads
2. All sections visible and styled correctly
3. "Get started free" button → `/register`
4. "Sign in" button → `/login`
5. Responsive: check on mobile viewport (375px wide)
6. Smooth scroll works on anchor links
7. No console errors

---

## Notes

- This is the public face of the product — make it look polished
- No authentication required to view this page
- Use `next/image` for any images
- Keep all content realistic and professional
- Pricing section is illustrative — Stripe integration is out of scope for this task
