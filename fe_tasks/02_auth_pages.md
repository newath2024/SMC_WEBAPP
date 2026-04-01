# Task 02: Authentication Pages — Login & Register

## Objective

Build the Login and Register pages for the TradeJournal frontend. These are unauthenticated pages — no sidebar, no header. They should feel modern, clean, and trustworthy.

---

## What to Do

### Step 1: Use Stitch to Generate Full Page Designs

Call the Stitch MCP to generate both auth pages:

```
Prompt: "Generate a modern minimalist login page and register page for a trading journal SaaS app called TradeJournal. Design requirements:

LAYOUT:
- Split screen: left panel (40%) = branding/illustration, right panel (60%) = form
- Left panel: dark navy background (#0F172A), centered TradeJournal logo (text-based 'TradeJournal' in white, bold), a short tagline 'Track your trades. Improve your edge.', and a decorative abstract chart line SVG graphic
- Right panel: white background, vertically centered form, max-width 400px
- Fully responsive: on mobile, left panel hides and full-width form takes over

LOGIN PAGE (right panel content):
- 'Welcome back' heading (24px, font-weight 700, #0F172A)
- 'Sign in to continue trading' subtitle (#64748B)
- Username or email text input (label above, placeholder 'Username or email')
- Password input with show/hide toggle (eye icon)
- 'Remember me' checkbox + 'Forgot password?' link (right-aligned)
- Primary blue button 'Sign in' (full width, #2563EB, white text, 12px radius)
- Divider: 'or continue with'
- Link: 'Create an account' → registers page
- Form validation: red border + error message below field

REGISTER PAGE (right panel content):
- 'Create your account' heading
- 'Start tracking your trades today' subtitle
- Username input (placeholder 'Username')
- Email input (placeholder 'Email address')
- Password input with show/hide toggle
- Confirm password input with show/hide toggle
- Terms checkbox + label ('I agree to the Terms of Service and Privacy Policy')
- Primary blue button 'Create account' (full width)
- Link: 'Already have an account? Sign in' → login page
- Form validation same as login

DESIGN TOKENS:
- Primary blue: #2563EB
- Background: #FAFBFC
- Surface: #FFFFFF
- Text main: #0F172A
- Text muted: #64748B
- Border: #E2E8F0
- Radius cards: 16px, inputs: 8px, pills: 9999px
- Font: Inter (Google Fonts)
- Shadows: subtle (0 2px 8px rgba(0,0,0,0.08))
- Error color: #EF4444
- Success color: #22C55E

ANIMATIONS:
- Smooth page transitions
- Form field focus: subtle blue border glow
- Button hover: slight darken + subtle lift shadow
- Left panel illustration: subtle floating animation on the chart SVG

Generate both pages with full HTML/CSS structure that can be implemented in Next.js with Tailwind CSS."
```

### Step 2: Implement Login Page (`src/app/(auth)/login/page.tsx`)

**UI Elements:**
- Split layout container (flex, full height 100vh)
- Left branding panel (hidden on mobile)
- Right form panel with:
  - Logo at top (text logo, links to home)
  - `<h1>Welcome back</h1>`
  - `<p>Sign in to continue trading</p>`
  - Form with `react-hook-form` + `zod` validation:
    - `usernameOrEmail`: string, min 1, required
    - `password`: string, min 6, required
  - Remember me checkbox
  - Forgot password link (display only for now)
  - Submit button with loading state (spinner icon)
  - "Create an account" link
- Error banner if API returns error
- Success: redirect to `/dashboard`

**Behavior:**
- On submit: call `authApi.login(values)` → store token + user in `useAuthStore` → redirect to `/dashboard`
- On error: show error message below form
- Auto-redirect if already logged in (check `useAuthStore` on mount)
- Show/hide password toggle

**States to handle:**
- Default: empty form
- Loading: button shows spinner, form disabled
- Error: red error banner above submit button
- Success: redirect

### Step 3: Implement Register Page (`src/app/(auth)/register/page.tsx`)

**UI Elements:**
- Same split layout as login
- Form with `zod` validation:
  - `username`: string, min 3, max 30, alphanumeric + underscore only
  - `email`: valid email format, required
  - `password`: string, min 8, required
  - `confirmPassword`: must match `password`
- Terms checkbox (required)
- Submit button with loading state
- "Already have an account? Sign in" link
- Error handling same as login
- Success: auto-login → redirect to `/dashboard`

**Behavior:**
- Same as login but with register API call
- Validation runs on blur and on submit

### Step 4: Shared Auth Layout (`src/app/(auth)/layout.tsx`)

```tsx
export default function AuthLayout({ children }: { children: React.ReactNode }) {
  return (
    <div className="min-h-screen bg-background flex">
      {children}
    </div>
  );
}
```

### Step 5: Root Redirect (`src/app/page.tsx`)

```tsx
import { redirect } from "next/navigation";
import { useAuthStore } from "@/store/auth";

export default function HomePage() {
  const { user } = useAuthStore();
  if (user) redirect("/dashboard");
  redirect("/login");
}
```

### Step 6: Auth Redirect Helper

Create `src/components/auth/AuthRedirect.tsx`:

```tsx
"use client";
import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useAuthStore } from "@/store/auth";

export function AuthRedirect({ children }: { children: React.ReactNode }) {
  const { user } = useAuthStore();
  const router = useRouter();

  useEffect(() => {
    if (!user) router.push("/login");
  }, [user, router]);

  if (!user) return null;
  return <>{children}</>;
}
```

---

## API Calls

```ts
// POST /api/auth/login
// Request: { username: string, password: string }
// Response: { token: string, user: User }
// Error: { error: string }

// POST /api/auth/register
// Request: { username: string, email: string, password: string }
// Response: { token: string, user: User }
// Error: { error: string }
```

---

## Component Breakdown

| Component | File | Description |
|-----------|------|-------------|
| `LoginPage` | `login/page.tsx` | Full login page with form |
| `RegisterPage` | `register/page.tsx` | Full register page with form |
| `AuthLayout` | `(auth)/layout.tsx` | Shared layout for auth pages |
| `BrandingPanel` | `components/auth/BrandingPanel.tsx` | Left panel with logo + illustration |
| `PasswordInput` | `components/ui/PasswordInput.tsx` | Input with show/hide toggle |
| `FormField` | `components/ui/FormField.tsx` | Reusable label + input + error |

---

## Stitch MCP Prompt

Use the prompt provided in Step 1 above. After getting the design, translate the generated HTML/CSS into Next.js TSX components with Tailwind CSS classes.

---

## Verification

1. Navigate to `http://localhost:3000/login` — shows login page
2. Navigate to `http://localhost:3000/register` — shows register page
3. Try registering a new user → should succeed and redirect to `/dashboard`
4. Log out → navigate to `/login` → sign back in → redirect works
5. Try invalid credentials → error message shown
6. Verify responsive: on mobile, left panel hidden, form full-width
7. No console errors in browser

---

## Notes

- No sidebar on auth pages — full screen is available
- Use `zod` schemas for validation — reuse across client and server
- Password field should use `type="password"` with eye icon toggle
- Loading states must prevent double-submission
- On success, update `useAuthStore` BEFORE redirecting
