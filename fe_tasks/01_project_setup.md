# Task 01: Project Setup — Next.js Frontend Foundation

## Objective

Set up the Next.js 15 project from scratch with TypeScript, Tailwind CSS, and all required dependencies. This is the foundation for all other tasks.

---

## Prerequisites

- Node.js 20+
- Run this task from `H:\SMC_WEBAPP\fe_tasks\..` (parent of fe_tasks)
- Backend must be running at `http://localhost:8082` (or configure `NEXT_PUBLIC_API_URL`)

---

## What to Do

### Step 1: Create Next.js App

```bash
npx create-next-app@latest frontend
# Options:
# - TypeScript: Yes
# - ESLint: Yes
# - Tailwind CSS: Yes
# - src/ directory: Yes
# - App Router: Yes
# - Import alias: @/* (default)
```

### Step 2: Install Dependencies

```bash
cd frontend
npm install @tanstack/react-query zustand react-hook-form @hookform/resolvers zod recharts lucide-react clsx tailwind-merge date-fns
npm install -D @types/node
```

### Step 3: Environment Variables

Create `frontend/.env.local`:

```env
NEXT_PUBLIC_API_URL=http://localhost:8082
NEXT_PUBLIC_APP_URL=http://localhost:3000
```

### Step 4: Configure `tailwind.config.ts`

Extend with the TradeJournal design system tokens:

```ts
import type { Config } from "tailwindcss";

const config: Config = {
  content: ["./src/**/*.{js,ts,jsx,tsx,mdx}"],
  theme: {
    extend: {
      colors: {
        primary: {
          DEFAULT: "#2563EB",
          50: "#EFF6FF",
          100: "#DBEAFE",
          500: "#2563EB",
          600: "#1D4ED8",
          700: "#1E40AF",
        },
        success: "#22C55E",
        danger: "#EF4444",
        warning: "#F59E0B",
        surface: "#FFFFFF",
        background: "#FAFBFC",
        "text-main": "#0F172A",
        "text-muted": "#64748B",
        border: "#E2E8F0",
        sidebar: "#0F172A",
      },
      borderRadius: {
        card: "16px",
        input: "8px",
        pill: "9999px",
      },
      boxShadow: {
        card: "0 1px 3px rgba(0,0,0,0.08), 0 4px 12px rgba(0,0,0,0.05)",
        "card-hover": "0 4px 12px rgba(0,0,0,0.1), 0 8px 24px rgba(0,0,0,0.08)",
      },
      fontFamily: {
        sans: ["var(--font-inter)", "system-ui", "sans-serif"],
      },
    },
  },
  plugins: [],
};
export default config;
```

### Step 5: Global CSS

Update `frontend/src/app/globals.css`:

```css
@tailwind base;
@tailwind components;
@tailwind utilities;

:root {
  --font-inter: "Inter", system-ui, sans-serif;
}

body {
  background-color: #FAFBFC;
  color: #0F172A;
  font-family: var(--font-inter);
}

/* Custom scrollbar */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}
::-webkit-scrollbar-track {
  background: #F1F5F9;
}
::-webkit-scrollbar-thumb {
  background: #CBD5E1;
  border-radius: 3px;
}
::-webkit-scrollbar-thumb:hover {
  background: #94A3B8;
}
```

### Step 6: API Client (`src/lib/api.ts`)

Create a typed fetch wrapper:

```ts
// src/lib/api.ts
const API_BASE = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8082";

function getToken(): string | null {
  if (typeof window === "undefined") return null;
  return localStorage.getItem("token");
}

export async function apiFetch<T = unknown>(
  path: string,
  options: RequestInit = {}
): Promise<T> {
  const token = getToken();
  const headers: Record<string, string> = {
    "Content-Type": "application/json",
    ...(options.headers as Record<string, string>),
  };
  if (token) {
    headers["Authorization"] = `Bearer ${token}`;
  }

  const res = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
  });

  if (!res.ok) {
    const body = await res.json().catch(() => ({ error: res.statusText }));
    throw new Error(body.error ?? `HTTP ${res.status}`);
  }

  return res.json() as Promise<T>;
}

// Auth
export const authApi = {
  login: (body: { username: string; password: string }) =>
    apiFetch<{ token: string; user: User }>("/api/auth/login", {
      method: "POST",
      body: JSON.stringify(body),
    }),
  register: (body: { username: string; email: string; password: string }) =>
    apiFetch<{ token: string; user: User }>("/api/auth/register", {
      method: "POST",
      body: JSON.stringify(body),
    }),
  me: () => apiFetch<User>("/api/auth/me"),
  logout: () => apiFetch("/api/auth/logout", { method: "POST" }),
};

// Add all other API groups here as you build each task:
// export const tradesApi = { ... }
// export const analyticsApi = { ... }
// etc.
```

### Step 7: Auth Store (`src/store/auth.ts`)

```ts
// src/store/auth.ts
import { create } from "zustand";
import { persist } from "zustand/middleware";

interface User {
  id: string;
  username: string;
  email: string;
  role: string;
  planType: string;
}

interface AuthState {
  token: string | null;
  user: User | null;
  setAuth: (token: string, user: User) => void;
  clearAuth: () => void;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      token: null,
      user: null,
      setAuth: (token, user) => set({ token, user }),
      clearAuth: () => set({ token: null, user: null }),
    }),
    { name: "auth" }
  )
);
```

### Step 8: React Query Client (`src/lib/queryClient.ts`)

```ts
// src/lib/queryClient.ts
import { QueryClient } from "@tanstack/react-query";

export const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 60 * 1000, // 1 minute
      retry: 1,
    },
  },
});
```

### Step 9: Providers (`src/app/providers.tsx`)

```tsx
"use client";
import { QueryClientProvider } from "@tanstack/react-query";
import { queryClient } from "@/lib/queryClient";

export function Providers({ children }: { children: React.ReactNode }) {
  return (
    <QueryClientProvider client={queryClient}>
      {children}
    </QueryClientProvider>
  );
}
```

Update `src/app/layout.tsx` to wrap with `<Providers>`.

### Step 10: Shared Layout Components

Create `src/components/layout/AppShell.tsx` — the authenticated layout wrapper:
- Collapsible sidebar (260px expanded, 72px collapsed)
- Top header bar with page title, user avatar, notifications
- Main content area with max-width 1280px
- Responsive: mobile sidebar as drawer

Create `src/components/layout/Sidebar.tsx`:
- Dark slate background (#0F172A)
- Logo at top
- Navigation links with active state
- User info section at bottom (avatar, name, role)
- Trade usage progress bar (Standard: X/Y, Pro: unlimited)
- Collapsible with smooth transition

### Step 11: Shared UI Components (`src/components/ui/`)

Create these base components that all other tasks will use:

| Component | Description |
|-----------|-------------|
| `Button.tsx` | Variants: primary, secondary, ghost, danger. Sizes: sm, md, lg |
| `Input.tsx` | Label + input + error message. Full width |
| `Select.tsx` | Custom styled select dropdown |
| `Card.tsx` | Surface card with border, radius 16px, shadow |
| `Badge.tsx` | Semantic badges: win (green), loss (red), BE (amber), partial (gray) |
| `DirectionBadge.tsx` | BUY (blue) / SELL (red) pill badges |
| `KpiCard.tsx` | Icon + large number + label + optional delta |
| `Modal.tsx` | Accessible modal dialog with backdrop |
| `Table.tsx` | Responsive table with sticky header, zebra optional |
| `Skeleton.tsx` | Loading skeleton matching content shape |
| `EmptyState.tsx` | Centered icon + title + description + optional CTA |
| `Toast.tsx` | Success/error toast notifications |
| `Tabs.tsx` | Tab group with content panels |
| `Toggle.tsx` | Yes/No binary toggle switch |
| `StarRating.tsx` | 5-star rating input/display |
| `DateRangePicker.tsx` | Dual date range picker |
| `FileUpload.tsx` | Drag-and-drop file upload zone |

### Step 12: Folder Structure

Create the full directory structure:

```
frontend/src/
├── app/
│   ├── (auth)/
│   │   ├── login/page.tsx
│   │   └── register/page.tsx
│   ├── (app)/
│   │   ├── layout.tsx          # Authenticated shell
│   │   ├── dashboard/page.tsx
│   │   ├── trades/
│   │   │   ├── page.tsx         # Trades list
│   │   │   ├── new/page.tsx     # Create trade
│   │   │   └── [id]/page.tsx    # Trade detail
│   │   ├── analytics/page.tsx
│   │   ├── reports/page.tsx
│   │   ├── weekly-report/page.tsx
│   │   ├── setups/page.tsx
│   │   ├── mistakes/page.tsx
│   │   ├── settings/page.tsx
│   │   ├── billing/page.tsx
│   │   └── admin/
│   │       ├── page.tsx
│   │       ├── analytics/page.tsx
│   │       ├── billing/page.tsx
│   │       ├── reports/page.tsx
│   │       ├── users/page.tsx
│   │       ├── users/[id]/page.tsx
│   │       └── settings/page.tsx
│   ├── (marketing)/
│   │   └── page.tsx             # Landing page
│   ├── layout.tsx
│   ├── page.tsx                 # Redirect: / → /dashboard or /
│   └── globals.css
├── components/
│   ├── layout/
│   │   ├── AppShell.tsx
│   │   └── Sidebar.tsx
│   ├── ui/                      # Base components (Task 22)
│   └── charts/                  # Recharts wrappers (Task 22)
├── lib/
│   ├── api.ts
│   └── queryClient.ts
├── store/
│   └── auth.ts
├── types/
│   └── index.ts                 # Shared TypeScript types for all entities
└── utils/
    ├── cn.ts                    # clsx + tailwind-merge helper
    └── formatters.ts             # formatCurrency, formatDate, etc.
```

### Step 13: TypeScript Types (`src/types/index.ts`)

Define all shared types:

```ts
// User
export interface User {
  id: string;
  username: string;
  email: string;
  role: "USER" | "ADMIN";
  planType: "STANDARD" | "PRO";
  timezone?: string;
  country?: string;
  avatarDataUrl?: string;
  defaultAccount?: string;
  preferredCurrency?: string;
  riskUnit?: "DOLLAR" | "PERCENT" | "R";
  chartTimezone?: string;
}

// Trade
export interface Trade {
  id: string;
  symbol: string;
  direction: "BUY" | "SELL";
  result: "WIN" | "LOSS" | "BREAKEVEN" | "PARTIAL";
  pnl: number;
  rMultiple: number;
  entryTime: string;
  exitTime: string;
  setup?: Setup;
  accountLabel?: string;
  session?: string;
  htf?: string;
  ltf?: string;
  entryPrice?: number;
  exitPrice?: number;
  stopLoss?: number;
  takeProfit?: number;
  positionSize?: number;
  note?: string;
  mistakes?: MistakeTag[];
  hasAiReview?: boolean;
}

// Setup
export interface Setup {
  id: string;
  name: string;
  description?: string;
  active: boolean;
}

// MistakeTag
export interface MistakeTag {
  id: string;
  code?: string;
  name: string;
  description?: string;
  active: boolean;
}

// TradeReview
export interface TradeReview {
  id: string;
  qualityScore?: number;
  followedPlan?: boolean;
  hadConfirmation?: boolean;
  alignedHtfBias?: boolean;
  correctSession?: boolean;
  correctSetup?: boolean;
  correctPoi?: boolean;
  respectedRisk?: boolean;
  wouldTakeAgain?: boolean;
  hadFomo?: boolean;
  enteredBeforeNews?: boolean;
  entryTimingRating?: number; // 0-5
  exitQualityRating?: number; // 0-5
  preTradeChecklist?: string;
  postTradeReview?: string;
  lessonLearned?: string;
  improvementNote?: string;
  aiSummary?: string;
  aiStrengths?: string[];
  aiWeaknesses?: string[];
  aiImprovements?: string[];
  aiSuggestedMistakeTags?: string[];
  aiConfidence?: string;
  aiModel?: string;
  aiProcessScore?: number;
  aiGeneratedAt?: string;
}

// TradeImage
export interface TradeImage {
  id: string;
  imageUrl: string;
  imageType: "ENTRY" | "EXIT" | "OVERVIEW";
  caption?: string;
  createdAt: string;
}

// Analytics
export interface AnalyticsReport {
  period: string;
  from: string;
  to: string;
  workspaceReport: {
    summary: {
      totalTrades: number;
      winTrades: number;
      lossTrades: number;
      netPnl: number;
      avgPnl: number;
      avgWinPnl: number;
      avgLossPnl: number;
      maxProfit: number;
      maxLoss: number;
    };
    aiReviewInsights: {
      reviewedTrades: number;
      avgProcessScore: number;
      goodProcessRate: number;
      badProcessGoodOutcomeCount: number;
      mostFrequentAiMistakeTag: string | null;
      mostFrequentAiMistakeTagCount: number;
    };
    strategyEdgeScore: {
      score: number;
      label: string;
      labelClass: string;
      expectancy: number;
      avgProcessScore: number;
      rStdDeviation: number;
      badProcessRate: number;
      reviewedTrades: number;
      knownRTrades: number;
    };
    expectancyBySetup: { label: string; trades: number; expectancy: number; totalPnl: number }[];
    mistakeImpact: { label: string; trades: number; winRate: number; avgR: number; totalPnl: number; avgProcessScore: number; sourceLabel: string; sourceClass: string }[];
    rDistribution: { label: string; count: number }[];
    processScoreDistribution: { label: string; count: number }[];
    holdingTimeDistribution: { label: string; trades: number; avgR: number }[];
  };
}

// Billing
export interface BillingInfo {
  hasProAccess: boolean;
  planName: string;
  billingStatus: string;
  limits: {
    tradesUsed: number;
    tradeLimit: number;
    storageUsedGb: number;
    storageLimitGb: number;
    imagesUsed: number;
    imagesLimit: number;
    exportsUsed: number;
    exportsLimit: number;
  };
  subscription: {
    monthlyPrice: number;
    renewalType: string;
    nextBillingDate: string;
    planStarted: string;
    inTrial: boolean;
    trialDaysRemaining: number;
    status: string;
    plan: string;
  };
  invoices: BillingInvoice[];
}

export interface BillingInvoice {
  id: string;
  amount: number;
  method: string;
  date: string;
  status: string;
}

// Admin
export interface AdminMetrics {
  totalUsers: number;
  activeUsers: number;
  totalTrades: number;
}
```

---

## Stitch MCP Prompt

**No Stitch needed for this task** — this is a pure scaffolding task. Move to Task 02.

---

## Verification

1. Run `cd frontend && npm run build` — must succeed with no errors
2. Run `npm run lint` — must pass
3. Start backend: `cd .. && ./mvnw.cmd spring-boot:run`
4. Start frontend: `cd frontend && npm run dev`
5. Navigate to `http://localhost:3000` — should redirect to login or landing page
6. Verify no console errors in browser devtools

---

## Notes

- This task is the foundation. If the setup is wrong, everything else breaks.
- Use `@/` alias for all imports (already configured by Next.js).
- All pages in `(app)` route group share the authenticated layout.
- Auth pages in `(auth)` route group have no sidebar.
- Marketing page in `(marketing)` route group has no sidebar.
